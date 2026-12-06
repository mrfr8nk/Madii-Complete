package com.madii.app.domain

data class User(
    val uid: String,
    val username: String,
    val displayName: String,
    val bio: String,
    val photoUrl: String?,
    val followersCount: Int,
    val followingCount: Int,
    val postsCount: Int,
    val privateAccount: Boolean,
    val discoverable: Boolean = true,
    val openMessages: Boolean = true,
)

enum class MediaType { None, Image, Video }

/**
 * [authorId] is who wrote the content; [ownerId] is whose timeline it sits on
 * (the same, unless this is a repost — then [repostOfId] and [reposterName] are set).
 */
data class Post(
    val id: String,
    val ownerId: String,
    val authorId: String,
    val authorName: String,
    val authorUsername: String,
    val authorPhoto: String?,
    val text: String,
    val mediaUrl: String?,
    val mediaType: MediaType,
    val createdAt: Long,
    val likeCount: Int,
    val commentCount: Int,
    val repostCount: Int,
    val repostOfId: String? = null,
    val reposterName: String? = null,
    val isPrivate: Boolean = false,
) {
    /** Likes, comments and reposts always target the original post. */
    val originalId: String get() = repostOfId ?: id
}

data class Comment(
    val id: String,
    val authorId: String,
    val authorName: String,
    val authorUsername: String,
    val authorPhoto: String?,
    val text: String,
    val createdAt: Long,
)

enum class NotificationType { Like, Comment, Follow, Repost, Message }

data class AppNotification(
    val id: String,
    val type: NotificationType,
    val actorId: String,
    val actorName: String,
    val actorUsername: String,
    val actorPhoto: String?,
    val refId: String?,
    val preview: String?,
    val createdAt: Long,
    val read: Boolean,
)

data class Chat(
    val id: String,
    val otherUid: String,
    val otherName: String,
    val otherUsername: String,
    val otherPhoto: String?,
    val lastMessage: String,
    val lastMessageAt: Long,
    val hasUnread: Boolean,
)

data class Message(val id: String, val senderId: String, val text: String, val createdAt: Long)

enum class ThemeMode { System, Dark, Light }

data class AppPrefs(
    val theme: ThemeMode = ThemeMode.Dark,
    val notifyLikes: Boolean = true,
    val notifyComments: Boolean = true,
    val notifyFollows: Boolean = true,
    val notifyMessages: Boolean = true,
)
