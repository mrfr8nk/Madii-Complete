package com.madii.app.data.chat

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.madii.app.data.auth.AuthException
import com.madii.app.data.auth.AuthRepository
import com.madii.app.data.auth.perUser
import com.madii.app.data.notifications.NotificationRepository
import com.madii.app.data.remote.listFlow
import com.madii.app.data.remote.toMessage
import com.madii.app.data.user.UserRepository
import com.madii.app.di.ApplicationScope
import com.madii.app.domain.Chat
import com.madii.app.domain.Message
import com.madii.app.domain.NotificationType
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

interface ChatRepository {
    val chats: Flow<List<Chat>>
    /** Newest first. */
    fun messages(chatId: String): Flow<List<Message>>
    /** Opens (creating if needed) the conversation with [otherUid], honouring their message privacy setting. */
    suspend fun open(otherUid: String): Result<String>
    suspend fun send(chatId: String, otherUid: String, text: String): Result<Unit>
    suspend fun markRead(chatId: String)
}

@Singleton
class FirestoreChatRepository @Inject constructor(
    private val db: FirebaseFirestore,
    private val auth: AuthRepository,
    private val users: UserRepository,
    private val notifications: NotificationRepository,
    @ApplicationScope scope: CoroutineScope,
) : ChatRepository {

    private val chatCol get() = db.collection("chats")

    override val chats: Flow<List<Chat>> = auth
        .perUser(emptyList()) { me ->
            chatCol.whereArrayContains("participants", me).listFlow { it.toChat(me) }
                // Sorted client-side: avoids a composite index and keeps the query rules-friendly.
                .map { list -> list.filter { it.lastMessage.isNotBlank() }.sortedByDescending { it.lastMessageAt } }
        }
        .shareIn(scope, SharingStarted.WhileSubscribed(5_000), replay = 1)

    override fun messages(chatId: String): Flow<List<Message>> =
        chatCol.document(chatId).collection("messages").orderBy("createdAt", Query.Direction.DESCENDING).limit(80).listFlow { it.toMessage() }

    override suspend fun open(otherUid: String): Result<String> = try {
        val me = auth.currentUid ?: throw AuthException("You're not signed in.")
        val chatId = listOf(me, otherUid).sorted().joinToString("_")
        val ref = chatCol.document(chatId)
        if (!ref.get().await().exists()) {
            val other = users.getUser(otherUid) ?: throw AuthException("That person couldn't be found.")
            if (!other.openMessages && !db.collection("users").document(otherUid).collection("following").document(me).get().await().exists()) {
                throw AuthException("${other.displayName} only accepts messages from people they follow.")
            }
            val self = users.getUser(me) ?: throw AuthException("Couldn't load your profile.")
            ref.set(
                mapOf(
                    "participants" to listOf(me, otherUid),
                    "names" to mapOf(me to self.displayName, otherUid to other.displayName),
                    "usernames" to mapOf(me to self.username, otherUid to other.username),
                    "photos" to mapOf(me to (self.photoUrl ?: ""), otherUid to (other.photoUrl ?: "")),
                    "lastMessage" to "", "lastSenderId" to "", "lastMessageAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
        }
        Result.success(chatId)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(AuthException((e as? AuthException)?.message ?: "Couldn't open this conversation."))
    }

    override suspend fun send(chatId: String, otherUid: String, text: String): Result<Unit> = try {
        val me = auth.currentUid ?: throw AuthException("You're not signed in.")
        val body = text.trim().take(1000)
        val batch = db.batch()
        val chat = chatCol.document(chatId)
        batch.set(chat.collection("messages").document(), mapOf("senderId" to me, "text" to body, "createdAt" to FieldValue.serverTimestamp()))
        batch.update(
            chat,
            mapOf(
                "lastMessage" to body, "lastSenderId" to me,
                "lastMessageAt" to FieldValue.serverTimestamp(), "readAt.$me" to FieldValue.serverTimestamp(),
            ),
        )
        users.getUser(me)?.let { notifications.push(batch, otherUid, "msg_${me}", NotificationType.Message, it, chatId, body.take(80)) }
        batch.commit().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(AuthException("Message not sent. Check your connection."))
    }

    override suspend fun markRead(chatId: String) {
        val me = auth.currentUid ?: return
        runCatching { chatCol.document(chatId).update("readAt.$me", FieldValue.serverTimestamp()).await() }
    }
}

private fun DocumentSnapshot.toChat(me: String): Chat? {
    val other = (get("participants") as? List<*>)?.filterIsInstance<String>()?.firstOrNull { it != me } ?: return null
    fun field(name: String) = (get(name) as? Map<*, *>)?.get(other) as? String
    val lastAt = getTimestamp("lastMessageAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.toDate()?.time ?: 0L
    val readAt = ((get("readAt") as? Map<*, *>)?.get(me) as? Timestamp)?.toDate()?.time ?: 0L
    val lastSender = getString("lastSenderId").orEmpty()
    return Chat(
        id = id, otherUid = other,
        otherName = field("names").orEmpty(), otherUsername = field("usernames").orEmpty(),
        otherPhoto = field("photos")?.ifBlank { null },
        lastMessage = getString("lastMessage").orEmpty(), lastMessageAt = lastAt,
        hasUnread = lastSender.isNotBlank() && lastSender != me && lastAt > readAt,
    )
}
