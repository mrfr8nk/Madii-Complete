package com.madii.app.data.notifications

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.WriteBatch
import com.madii.app.data.auth.AuthRepository
import com.madii.app.data.auth.perUser
import com.madii.app.data.remote.listFlow
import com.madii.app.data.remote.toNotification
import com.madii.app.di.ApplicationScope
import com.madii.app.domain.AppNotification
import com.madii.app.domain.NotificationType
import com.madii.app.domain.User
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

interface NotificationRepository {
    val notifications: Flow<List<AppNotification>>
    val unreadCount: Flow<Int>
    suspend fun markAllRead()

    /** Adds the "someone did X" write to a batch the caller is already committing. No-op for self-actions. */
    fun push(batch: WriteBatch, target: String, id: String, type: NotificationType, actor: User, refId: String?, preview: String?)
    fun retract(batch: WriteBatch, target: String, id: String)
}

@Singleton
class FirestoreNotificationRepository @Inject constructor(
    private val db: FirebaseFirestore,
    private val auth: AuthRepository,
    @ApplicationScope scope: CoroutineScope,
) : NotificationRepository {

    private fun col(uid: String) = db.collection("users").document(uid).collection("notifications")

    override val notifications: Flow<List<AppNotification>> = auth
        .perUser(emptyList()) { uid -> col(uid).orderBy("createdAt", Query.Direction.DESCENDING).limit(50).listFlow { it.toNotification() } }
        .shareIn(scope, SharingStarted.WhileSubscribed(5_000), replay = 1)

    override val unreadCount: Flow<Int> = notifications.map { list -> list.count { !it.read } }

    override suspend fun markAllRead() {
        val uid = auth.currentUid ?: return
        val unread = col(uid).whereEqualTo("read", false).limit(50).get().await()
        if (unread.isEmpty) return
        db.batch().apply { unread.documents.forEach { update(it.reference, "read", true) } }.commit().await()
    }

    override fun push(batch: WriteBatch, target: String, id: String, type: NotificationType, actor: User, refId: String?, preview: String?) {
        if (target == actor.uid) return
        batch.set(
            col(target).document(id),
            mapOf(
                "type" to type.name,
                "actorId" to actor.uid,
                "actorName" to actor.displayName,
                "actorUsername" to actor.username,
                "actorPhoto" to (actor.photoUrl ?: ""),
                "refId" to (refId ?: ""),
                "preview" to (preview ?: ""),
                "createdAt" to FieldValue.serverTimestamp(),
                "read" to false,
            ),
        )
    }

    override fun retract(batch: WriteBatch, target: String, id: String) {
        batch.delete(col(target).document(id))
    }
}
