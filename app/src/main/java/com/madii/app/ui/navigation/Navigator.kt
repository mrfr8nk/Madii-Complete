package com.madii.app.ui.navigation

import androidx.compose.runtime.Stable
import androidx.navigation.NavHostController

/** The only thing screens know about navigation. Keeps screens testable and routes in one place. */
@Stable
class Navigator(private val nav: NavHostController) {
    fun back() { nav.popBackStack() }
    fun compose() = nav.navigate(ComposeRoute)
    fun post(id: String) = nav.navigate(PostDetailRoute(id))
    fun profile(uid: String) = nav.navigate(UserProfileRoute(uid))
    fun userList(uid: String, followers: Boolean) = nav.navigate(UserListRoute(uid, followers))
    fun editProfile() = nav.navigate(EditProfileRoute)
    fun settings() = nav.navigate(SettingsRoute)
    fun notifications() = nav.navigate(NotificationsRoute)
    fun newChat() = nav.navigate(NewChatRoute)
    fun chat(otherUid: String) = nav.navigate(ChatRoute(otherUid))
    fun replaceWithChat(otherUid: String) = nav.navigate(ChatRoute(otherUid)) { popUpTo<NewChatRoute> { inclusive = true } }
}
