package com.madii.app.data.posts

import android.net.Uri
import android.util.Log
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.madii.app.data.auth.AuthException
import com.madii.app.data.auth.AuthRepository
import com.madii.app.data.auth.perUser
import com.madii.app.data.local.PostDao
import com.madii.app.data.local.toDomain
import com.madii.app.data.local.toEntity
import com.madii.app.data.media.MediaRepository
import com.madii.app.data.media.UploadEvent
import com.madii.app.data.notifications.NotificationRepository
import com.madii.app.data.remote.docFlow
import com.madii.app.data.remote.idsFlow
import com.madii.app.data.remote.listFlow
import com.madii.app.data.remote.mediaTypeName
import com.madii.app.data.remote.toComment
import com.madii.app.data.remote.toPost
import com.madii.app.data.social.SocialGraphRepository
import com.madii.app.data.user.UserRepository
import com.madii.app.di.ApplicationScope
import com.madii.app.domain.Comment
import com.madii.app.domain.MediaType
import com.madii.app.domain.NotificationType
import com.madii.app.domain.Post
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

enum class FeedMode { ForYou, Following }

sealed interface PostUpload {
    data class Progress(val fraction: Float) : PostUpload
    data object Done : PostUpload
    data class Failed(val message: String) : PostUpload
}

interface PostRepository {
    fun feed(mode: FeedMode, limit: Int): Flow<List<Post>>
    fun userPosts(uid: String): Flow<List<Post>>
    fun trending(): Flow<List<Post>>
    fun post(id: String): Flow<Post?>
    val likedIds: Flow<Set<String>>
    val repostedIds: Flow<Set<String>>

    fun create(text: String, media: Uri?, mediaType: MediaType): Flow<PostUpload>
    suspend fun setLiked(post: Post, liked: Boolean): Result<Unit>
    suspend fun setReposted(post: Post, reposted: Boolean): Result<Unit>
    suspend fun delete(post: Post): Result<Unit>

    fun comments(postId: String): Flow<List<Comment>>
    suspend fun addComment(post: Post, text: String): Result<Unit>
}

const val FEED_PAGE = 20

@OptIn(ExperimentalCoroutinesApi::class)
@Singleton
class FirestorePostRepository @Inject constructor(
    private val db: FirebaseFirestore,
    private val auth: AuthRepository,
    private val users: UserRepository,
    private val graph: SocialGraphRepository,
    private val media: MediaRepository,
    private val notifications: NotificationRepository,
    private val dao: PostDao,
    @ApplicationScope scope: CoroutineScope,
) : PostRepository {

    private val posts get() = db.collection("posts")
    private fun userCol(uid: String, name: String) = db.collection("users").document(uid).collection(name)

    // ───── reading ─────

    override fun feed(mode: FeedMode, limit: Int): Flow<List<Post>> = when (mode) {
        FeedMode.ForYou -> flow {
            // Cached first page paints instantly (and offline); Firestore then takes over.
            if (limit <= FEED_PAGE) dao.all().takeIf { it.isNotEmpty() }?.let { emit(it.map { e -> e.toDomain() }) }
            emitAll(
                posts.whereEqualTo("isPrivate", false)
                    .orderBy("createdAt", Query.Direction.DESCENDING).limit(limit.toLong())
                    .listFlow { it.toPost() }
                    .map { resolveReposts(it) }
                    .onEach { list -> if (limit <= FEED_PAGE) dao.replaceAll(list.take(FEED_PAGE).mapIndexed { i, p -> p.toEntity(i) }) },
            )
        }
        FeedMode.Following -> graph.followingIds.flatMapLatest { ids ->
            val me = auth.currentUid ?: return@flatMapLatest flowOf(emptyList())
            // Firestore `in` accepts 30 values; fan-out via Cloud Functions lifts this when you outgrow it.
            val owners = (listOf(me) + ids).take(30)
            posts.whereIn("ownerId", owners).orderBy("createdAt", Query.Direction.DESCENDING).limit(limit.toLong())
                .listFlow { it.toPost() }.map { resolveReposts(it) }
        }
    }

    override fun userPosts(uid: String): Flow<List<Post>> =
        posts.whereEqualTo("ownerId", uid).orderBy("createdAt", Query.Direction.DESCENDING).limit(50)
            .listFlow { it.toPost() }.map { resolveReposts(it) }

    override fun trending(): Flow<List<Post>> =
        posts.whereEqualTo("isPrivate", false).orderBy("likeCount", Query.Direction.DESCENDING).limit(10).listFlow { it.toPost() }

    override fun post(id: String): Flow<Post?> = posts.document(id).docFlow { it.toPost() }

    override val likedIds: Flow<Set<String>> = auth
        .perUser(emptySet()) { userCol(it, "likes").idsFlow() }
        .shareIn(scope, SharingStarted.WhileSubscribed(5_000), replay = 1)

    override val repostedIds: Flow<Set<String>> = auth
        .perUser(emptySet()) { userCol(it, "reposts").idsFlow() }
        .shareIn(scope, SharingStarted.WhileSubscribed(5_000), replay = 1)

    /** A repost document stores only a pointer; swap in the live original and keep the reposter's slot in the timeline. */
    private suspend fun resolveReposts(list: List<Post>): List<Post> {
        val ids = list.mapNotNull { it.repostOfId }.distinct()
        if (ids.isEmpty()) return list
        return try {
            val originals = ids.chunked(30).flatMap { chunk ->
                posts.whereIn(FieldPath.documentId(), chunk).get().await().documents.mapNotNull { it.toPost() }
            }.associateBy { it.id }
            list.mapNotNull { p ->
                val originalId = p.repostOfId ?: return@mapNotNull p
                val o = originals[originalId] ?: return@mapNotNull null
                o.copy(id = p.id, ownerId = p.ownerId, createdAt = p.createdAt, repostOfId = originalId, reposterName = p.reposterName, isPrivate = p.isPrivate)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Madii", "Repost resolve failed: ${e.message}")
            list.filter { it.repostOfId == null }
        }
    }

    // ───── writing ─────

    override fun create(text: String, media: Uri?, mediaType: MediaType): Flow<PostUpload> = flow {
        emit(PostUpload.Progress(0f))
        val me = auth.currentUid ?: throw AuthException("You're not signed in.")
        val author = users.getUser(me) ?: throw AuthException("Couldn't load your profile.")
        var url: String? = null
        if (media != null) {
            this@FirestorePostRepository.media
                .upload(media, "posts/$me/${UUID.randomUUID()}", isVideo = mediaType == MediaType.Video)
                .collect { event ->
                    when (event) {
                        is UploadEvent.Progress -> emit(PostUpload.Progress(event.fraction * 0.95f))
                        is UploadEvent.Done -> url = event.url
                    }
                }
        }
        val ref = posts.document()
        db.batch().apply {
            set(
                ref,
                buildMap<String, Any> {
                    put("ownerId", me)
                    put("authorId", me)
                    put("authorName", author.displayName)
                    put("authorUsername", author.username)
                    put("authorPhoto", author.photoUrl ?: "")
                    put("text", text.trim())
                    url?.let { put("mediaUrl", it) }
                    put("mediaType", mediaTypeName(if (url == null) MediaType.None else mediaType))
                    put("createdAt", FieldValue.serverTimestamp())
                    put("likeCount", 0L)
                    put("commentCount", 0L)
                    put("repostCount", 0L)
                    put("isPrivate", author.privateAccount)
                },
            )
            update(db.collection("users").document(me), "postsCount", FieldValue.increment(1))
        }.commit().await()
        emit(PostUpload.Done)
    }.catch { e ->
        if (e is CancellationException) throw e
        emit(PostUpload.Failed((e as? AuthException)?.message ?: "Couldn't publish. Check your connection and try again."))
    }

    override suspend fun setLiked(post: Post, liked: Boolean) = write {
        val me = auth.currentUid ?: error("Not signed in")
        val original = post.originalId
        val batch = db.batch()
        val marker = userCol(me, "likes").document(original)
        val target = posts.document(original)
        if (liked) {
            batch.set(marker, mapOf("createdAt" to FieldValue.serverTimestamp()))
            batch.update(target, "likeCount", FieldValue.increment(1))
            users.getUser(me)?.let { notifications.push(batch, post.authorId, "like_${me}_$original", NotificationType.Like, it, original, post.text.take(80)) }
        } else {
            batch.delete(marker)
            batch.update(target, "likeCount", FieldValue.increment(-1))
            notifications.retract(batch, post.authorId, "like_${me}_$original")
        }
        batch.commit().await()
    }

    override suspend fun setReposted(post: Post, reposted: Boolean) = write {
        val me = auth.currentUid ?: error("Not signed in")
        val original = post.originalId
        val repostDoc = posts.document("${me}_$original")
        val marker = userCol(me, "reposts").document(original)
        val batch = db.batch()
        if (reposted) {
            val self = users.getUser(me) ?: error("No profile")
            batch.set(
                repostDoc,
                mapOf(
                    "ownerId" to me, "repostOfId" to original, "reposterName" to self.displayName,
                    "createdAt" to FieldValue.serverTimestamp(), "isPrivate" to self.privateAccount,
                    "likeCount" to 0L, "commentCount" to 0L, "repostCount" to 0L,
                ),
            )
            batch.set(marker, mapOf("createdAt" to FieldValue.serverTimestamp()))
            batch.update(posts.document(original), "repostCount", FieldValue.increment(1))
            notifications.push(batch, post.authorId, "repost_${me}_$original", NotificationType.Repost, self, original, post.text.take(80))
        } else {
            batch.delete(repostDoc)
            batch.delete(marker)
            batch.update(posts.document(original), "repostCount", FieldValue.increment(-1))
            notifications.retract(batch, post.authorId, "repost_${me}_$original")
        }
        batch.commit().await()
    }

    override suspend fun delete(post: Post): Result<Unit> {
        val me = auth.currentUid ?: return Result.failure(AuthException("You're not signed in."))
        if (post.repostOfId != null) return setReposted(post, false)
        if (post.authorId != me) return Result.failure(AuthException("You can only delete your own posts."))
        return write {
            db.batch().apply {
                delete(posts.document(post.id))
                update(db.collection("users").document(me), "postsCount", FieldValue.increment(-1))
            }.commit().await()
        }
    }

    override fun comments(postId: String): Flow<List<Comment>> =
        posts.document(postId).collection("comments").orderBy("createdAt", Query.Direction.ASCENDING).limit(200).listFlow { it.toComment() }

    override suspend fun addComment(post: Post, text: String) = write {
        val me = auth.currentUid ?: error("Not signed in")
        val self = users.getUser(me) ?: error("No profile")
        val original = post.originalId
        val batch = db.batch()
        batch.set(
            posts.document(original).collection("comments").document(),
            mapOf(
                "authorId" to me, "authorName" to self.displayName, "authorUsername" to self.username,
                "authorPhoto" to (self.photoUrl ?: ""), "text" to text.trim().take(500),
                "createdAt" to FieldValue.serverTimestamp(),
            ),
        )
        batch.update(posts.document(original), "commentCount", FieldValue.increment(1))
        notifications.push(batch, post.authorId, "comment_${me}_${UUID.randomUUID()}", NotificationType.Comment, self, original, text.trim().take(80))
        batch.commit().await()
    }

    private suspend fun write(block: suspend () -> Unit): Result<Unit> = try {
        block()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(AuthException((e as? AuthException)?.message ?: "Something went wrong. Please try again."))
    }
}
