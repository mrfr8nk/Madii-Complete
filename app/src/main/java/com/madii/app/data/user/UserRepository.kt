package com.madii.app.data.user

import android.net.Uri
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.madii.app.data.auth.AuthException
import com.madii.app.data.local.UserDao
import com.madii.app.data.local.toDomain
import com.madii.app.data.local.toEntity
import com.madii.app.data.media.MediaRepository
import com.madii.app.data.media.UploadEvent
import com.madii.app.data.remote.toUser
import com.madii.app.domain.User
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

interface UserRepository {
    /** Emits the cached user immediately and keeps the cache in sync with Firestore while collected. */
    fun observeUser(uid: String): Flow<User?>
    suspend fun getUser(uid: String): User?
    suspend fun getUsers(uids: List<String>): List<User>
    suspend fun updateProfile(uid: String, displayName: String, bio: String, newPhoto: Uri?): Result<Unit>
    suspend fun updateSettings(uid: String, privateAccount: Boolean? = null, discoverable: Boolean? = null, openMessages: Boolean? = null): Result<Unit>
    suspend fun search(query: String): List<User>
    suspend fun suggested(limit: Int = 12): List<User>
}

@Singleton
class FirestoreUserRepository @Inject constructor(
    private val db: FirebaseFirestore,
    private val dao: UserDao,
    private val media: MediaRepository,
) : UserRepository {
    private val users get() = db.collection("users")

    override fun observeUser(uid: String): Flow<User?> = channelFlow {
        val registration = users.document(uid).addSnapshotListener { snap, _ ->
            snap?.toUser()?.let { launch { dao.upsert(it.toEntity()) } }
        }
        launch { dao.observe(uid).map { it?.toDomain() }.collect { send(it) } }
        awaitClose { registration.remove() }
    }

    override suspend fun getUser(uid: String): User? = runCatching { users.document(uid).get().await().toUser() }.getOrNull()

    override suspend fun getUsers(uids: List<String>): List<User> = runCatching {
        val order = uids.withIndex().associate { it.value to it.index }
        uids.distinct().chunked(30).flatMap { chunk ->
            users.whereIn(FieldPath.documentId(), chunk).get().await().documents.mapNotNull { it.toUser() }
        }.sortedBy { order[it.uid] }
    }.getOrDefault(emptyList())

    override suspend fun updateProfile(uid: String, displayName: String, bio: String, newPhoto: Uri?) = try {
        val updates = mutableMapOf<String, Any>(
            "displayName" to displayName.trim(),
            "displayNameLower" to displayName.trim().lowercase(),
            "bio" to bio.trim(),
        )
        if (newPhoto != null) {
            val done = media.upload(newPhoto, "avatars/$uid/avatar.jpg", isVideo = false).filterIsInstance<UploadEvent.Done>().first()
            updates["photoUrl"] = done.url
        }
        users.document(uid).update(updates).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(AuthException((e as? AuthException)?.message ?: "Couldn't save your profile. Please try again."))
    }

    override suspend fun updateSettings(uid: String, privateAccount: Boolean?, discoverable: Boolean?, openMessages: Boolean?) = runCatching {
        val updates = buildMap<String, Any> {
            privateAccount?.let { put("privateAccount", it) }
            discoverable?.let { put("discoverable", it) }
            openMessages?.let { put("openMessages", it) }
        }
        if (updates.isNotEmpty()) users.document(uid).update(updates).await()
        Unit
    }

    override suspend fun search(query: String): List<User> = runCatching {
        val q = query.trim().lowercase().removePrefix("@")
        if (q.isEmpty()) return emptyList()
        val byUsername = users.whereGreaterThanOrEqualTo("username", q).whereLessThanOrEqualTo("username", q + "\uf8ff").limit(15).get().await()
        val byName = users.whereGreaterThanOrEqualTo("displayNameLower", q).whereLessThanOrEqualTo("displayNameLower", q + "\uf8ff").limit(15).get().await()
        (byUsername.documents + byName.documents).mapNotNull { it.toUser() }.distinctBy { it.uid }.filter { it.discoverable }
    }.getOrDefault(emptyList())

    override suspend fun suggested(limit: Int): List<User> = runCatching {
        users.orderBy("followersCount", Query.Direction.DESCENDING).limit(limit.toLong()).get().await()
            .documents.mapNotNull { it.toUser() }.filter { it.discoverable }
    }.getOrDefault(emptyList())
}
