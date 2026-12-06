package com.madii.app.ui.navigation

import kotlinx.serialization.Serializable

// Signed-out graph
@Serializable data object Welcome
@Serializable data object Login
@Serializable data object Register

// Signed-in graph
@Serializable data object MainRoute
@Serializable data object ComposeRoute
@Serializable data class PostDetailRoute(val postId: String)
@Serializable data class UserProfileRoute(val uid: String)
@Serializable data class UserListRoute(val uid: String, val followers: Boolean)
@Serializable data object EditProfileRoute
@Serializable data object SettingsRoute
@Serializable data object NotificationsRoute
@Serializable data object NewChatRoute
@Serializable data class ChatRoute(val otherUid: String)
