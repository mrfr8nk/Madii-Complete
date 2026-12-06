package com.madii.app.data.remote

import android.util.Log
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
import com.google.firebase.firestore.Query
import com.madii.app.domain.AppNotification
import com.madii.app.domain.Comment
import com.madii.app.domain.MediaType
import com.madii.app.domain.Message
import com.madii.app.domain.NotificationType
import com.madii.app.domain.Post
import com.madii.app.domain.User
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private const val TAG = "Madii"

/** Live query as a Flow. A failing query (missing index, rules) is logged and degrades to an empty list. */
fun <T> Query.listFlow(map: (DocumentSnapshot) -> T?): Flow<List<T>> = callbackFlow {
    val reg = addSnapshotListener { snap, err ->
        if (err != null) {
            Log.e(TAG, "Query failed: ${err.message}")
            close(err)
        } else if (snap != null) {
            trySend(snap.documents.mapNotNull(map))
        }
    }
    awaitClose { reg.remove() }
}.catch { emit(emptyList()) }

fun <T> DocumentReference.docFlow(map: (DocumentSnapshot) -> T?): Flow<T?> = callbackFlow {
    val reg = addSnapshotListener { snap, err ->
        if (err != null) {
            Log.e(TAG, "Doc failed: ${err.message}")
            close(err)
        } else if (snap != null) {
            trySend(map(snap))
        }
    }
    awaitClose { reg.remove() }
}.catch { emit(null) }

fun Query.idsFlow(): Flow<Set<String>> = listFlow { it.id }.map { it.toSet() }

private fun DocumentSnapshot.millis(field: String): Long =
    getTimestamp(field, ESTIMATE)?.toDate()?.time ?: System.currentTimeMillis()

private fun DocumentSnapshot.int(field: String): Int = getLong(field)?.toInt() ?: 0
private fun DocumentSnapshot.str(field: String): String = getString(field).orEmpty()
private fun DocumentSnapshot.url(field: String): String? = getString(field)?.ifBlank { null }

fun DocumentSnapshot.toUser(): User? = if (!exists()) null else User(
    uid = id, username = str("username"), displayName = str("displayName"), bio = str("bio"),
    photoUrl = url("photoUrl"),
    followersCount = int("followersCount"), followingCount = int("followingCount"), postsCount = int("postsCount"),
    privateAccount = getBoolean("privateAccount") == true,
    discoverable = getBoolean("discoverable") != false,
    openMessages = getBoolean("openMessages") != false,
)

fun DocumentSnapshot.toPost(): Post? {
    if (!exists()) return null
    val owner = getString("ownerId") ?: return null
    return Post(
        id = id, ownerId = owner, authorId = getString("authorId") ?: owner,
        authorName = str("authorName"), authorUsername = str("authorUsername"), authorPhoto = url("authorPhoto"),
        text = str("text"), mediaUrl = url("mediaUrl"),
        mediaType = when (getString("mediaType")) { "image" -> MediaType.Image; "video" -> MediaType.Video; else -> MediaType.None },
        createdAt = millis("createdAt"),
        likeCount = int("likeCount"), commentCount = int("commentCount"), repostCount = int("repostCount"),
        repostOfId = url("repostOfId"), reposterName = url("reposterName"),
        isPrivate = getBoolean("isPrivate") == true,
    )
}

fun DocumentSnapshot.toComment(): Comment? = if (!exists()) null else Comment(
    id, str("authorId"), str("authorName"), str("authorUsername"), url("authorPhoto"), str("text"), millis("createdAt"),
)

fun DocumentSnapshot.toNotification(): AppNotification? {
    if (!exists()) return null
    val type = runCatching { NotificationType.valueOf(str("type")) }.getOrNull() ?: return null
    return AppNotification(
        id, type, str("actorId"), str("actorName"), str("actorUsername"), url("actorPhoto"),
        url("refId"), url("preview"), millis("createdAt"), getBoolean("read") == true,
    )
}

fun DocumentSnapshot.toMessage(): Message? = if (!exists()) null else Message(id, str("senderId"), str("text"), millis("createdAt"))

fun mediaTypeName(t: MediaType) = when (t) { MediaType.Image -> "image"; MediaType.Video -> "video"; MediaType.None -> "none" }

@Suppress("unused") private val keepTimestamp: Timestamp? = null
