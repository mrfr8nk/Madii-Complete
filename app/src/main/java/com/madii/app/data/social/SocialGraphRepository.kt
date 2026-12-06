package com.madii.app.data.social

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.madii.app.data.auth.AuthRepository
import com.madii.app.data.auth.perUser
import com.madii.app.data.notifications.NotificationRepository
import com.madii.app.data.remote.idsFlow
import com.madii.app.data.user.UserRepository
import com.madii.app.di.ApplicationScope
import com.madii.app.domain.NotificationType
import com.madii.app.domain.User
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

interface SocialGraphRepository {
    /** Uids the signed-in user follows. Live, and reflects local writes instantly. */
    val followingIds: Flow<Set<String>>
    suspend fun setFollowing(targetUid: String, follow: Boolean): Result<Unit>
    suspend fun followers(uid: String): List<User>
    suspend fun following(uid: String): List<User>
}

@Singleton
class FirestoreSocialGraphRepository @Inject constructor(
    private val db: FirebaseFirestore,
    private val auth: AuthRepository,
    private val users: UserRepository,
    private val notifications: NotificationRepository,
    @ApplicationScope scope: CoroutineScope,
) : SocialGraphRepository {

    override val followingIds: Flow<Set<String>> = auth
        .perUser(emptySet()) { uid -> db.collection("users").document(uid).collection("following").idsFlow() }
        .shareIn(scope, SharingStarted.WhileSubscribed(5_000), replay = 1)

    override suspend fun setFollowing(targetUid: String, follow: Boolean): Result<Unit> = runCatching {
        val me = auth.currentUid ?: error("Not signed in")
        require(me != targetUid)
        val myDoc = db.collection("users").document(me)
        val theirDoc = db.collection("users").document(targetUid)
        val batch = db.batch()
        val delta = if (follow) 1L else -1L
        if (follow) {
            batch.set(myDoc.collection("following").document(targetUid), mapOf("createdAt" to FieldValue.serverTimestamp()))
            batch.set(theirDoc.collection("followers").document(me), mapOf("createdAt" to FieldValue.serverTimestamp()))
            users.getUser(me)?.let { notifications.push(batch, targetUid, "follow_$me", NotificationType.Follow, it, null, null) }
        } else {
            batch.delete(myDoc.collection("following").document(targetUid))
            batch.delete(theirDoc.collection("followers").document(me))
            notifications.retract(batch, targetUid, "follow_$me")
        }
        batch.update(myDoc, "followingCount", FieldValue.increment(delta))
        batch.update(theirDoc, "followersCount", FieldValue.increment(delta))
        batch.commit().await()
        Unit
    }

    override suspend fun followers(uid: String): List<User> = idsOf(uid, "followers")
    override suspend fun following(uid: String): List<User> = idsOf(uid, "following")

    private suspend fun idsOf(uid: String, sub: String): List<User> {
        val ids = runCatching {
            db.collection("users").document(uid).collection(sub).limit(100).get().await().documents.map { it.id }
        }.getOrDefault(emptyList())
        return users.getUsers(ids)
    }
}
