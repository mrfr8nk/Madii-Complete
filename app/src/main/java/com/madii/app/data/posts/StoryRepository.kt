package com.madii.app.data.posts

import android.net.Uri
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.madii.app.data.auth.AuthException
import com.madii.app.data.auth.AuthRepository
import com.madii.app.data.media.MediaRepository
import com.madii.app.data.media.UploadEvent
import com.madii.app.data.remote.listFlow
import com.madii.app.data.remote.mediaTypeName
import com.madii.app.data.remote.toStory
import com.madii.app.data.social.SocialGraphRepository
import com.madii.app.data.user.UserRepository
import com.madii.app.domain.MediaType
import com.madii.app.domain.Story
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

interface StoryRepository {
    val activeStories: Flow<List<Story>>
    fun uploadStory(uri: Uri, mediaType: MediaType): Flow<PostUpload>
    suspend fun markAsViewed(storyId: String): Result<Unit>
}

@OptIn(ExperimentalCoroutinesApi::class)
@Singleton
class FirestoreStoryRepository @Inject constructor(
    private val db: FirebaseFirestore,
    private val auth: AuthRepository,
    private val users: UserRepository,
    private val graph: SocialGraphRepository,
    private val media: MediaRepository,
) : StoryRepository {

    private val stories get() = db.collection("stories")

    override val activeStories: Flow<List<Story>> = graph.followingIds.flatMapLatest { following ->
        val me = auth.currentUid ?: return@flatMapLatest flowOf(emptyList())
        val ids = (listOf(me) + following).take(30)
        val now = System.currentTimeMillis()
        stories.whereIn("authorId", ids)
            .whereGreaterThan("expiresAt", now)
            .orderBy("expiresAt", Query.Direction.ASCENDING)
            .listFlow { it.toStory() }
    }

    override fun uploadStory(uri: Uri, mediaType: MediaType): Flow<PostUpload> = flow {
        emit(PostUpload.Progress(0f))
        val me = auth.currentUid ?: throw AuthException("Not signed in")
        val user = users.getUser(me) ?: throw AuthException("Profile not found")
        
        var url: String? = null
        media.upload(uri, "stories/$me/${UUID.randomUUID()}", isVideo = mediaType == MediaType.Video)
            .collect { event ->
                when (event) {
                    is UploadEvent.Progress -> emit(PostUpload.Progress(event.fraction * 0.9f))
                    is UploadEvent.Done -> url = event.url
                }
            }

        val ref = stories.document()
        val now = System.currentTimeMillis()
        stories.document(ref.id).set(mapOf(
            "authorId" to me,
            "authorName" to user.displayName,
            "authorUsername" to user.username,
            "authorPhoto" to (user.photoUrl ?: ""),
            "mediaUrl" to (url ?: ""),
            "mediaType" to mediaTypeName(mediaType),
            "createdAt" to FieldValue.serverTimestamp(),
            "expiresAt" to now + (24 * 60 * 60 * 1000), // 24 hours
            "viewedBy" to emptyList<String>()
        )).await()
        emit(PostUpload.Done)
    }

    override suspend fun markAsViewed(storyId: String): Result<Unit> = runCatching {
        val me = auth.currentUid ?: return@runCatching
        stories.document(storyId).update("viewedBy", FieldValue.arrayUnion(me)).await()
    }
}
