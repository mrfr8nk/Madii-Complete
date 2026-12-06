package com.madii.app.ui.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.toRoute
import com.madii.app.ui.compose.ComposerScreen
import com.madii.app.ui.messages.ChatScreen
import com.madii.app.ui.messages.NewChatScreen
import com.madii.app.ui.notifications.NotificationsScreen
import com.madii.app.ui.post.PostDetailScreen
import com.madii.app.ui.profile.EditProfileScreen
import com.madii.app.ui.profile.ProfileScreen
import com.madii.app.ui.profile.UserListScreen
import com.madii.app.ui.settings.SettingsScreen
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.madii.app.ui.auth.LoginScreen
import com.madii.app.ui.auth.RegisterScreen
import com.madii.app.ui.auth.WelcomeScreen
import com.madii.app.ui.main.MainScaffold
import com.madii.app.ui.theme.Motion

private const val D = 450
private val enter: () -> EnterTransition = { fadeIn(tween(D)) + slideInHorizontally(tween(D, easing = Motion.Emphasized)) { it / 10 } }
private val exit: () -> ExitTransition = { fadeOut(tween(D / 2)) }
private val popEnter: () -> EnterTransition = { fadeIn(tween(D)) + slideInHorizontally(tween(D, easing = Motion.Emphasized)) { -it / 10 } }
private val popExit: () -> ExitTransition = { fadeOut(tween(D / 2)) + slideOutHorizontally(tween(D, easing = Motion.Emphasized)) { it / 10 } }

/** Separate graphs for signed-out and signed-in keep the back stack clean when the session changes. */
@Composable
fun AuthNavHost() {
    val nav = rememberNavController()
    NavHost(
        navController = nav,
        startDestination = Welcome,
        enterTransition = { enter() }, exitTransition = { exit() },
        popEnterTransition = { popEnter() }, popExitTransition = { popExit() },
    ) {
        composable<Welcome> {
            WelcomeScreen(onCreateAccount = { nav.navigate(Register) }, onSignIn = { nav.navigate(Login) })
        }
        composable<Login> {
            LoginScreen(onBack = nav::popBackStack, onCreateAccount = { nav.navigate(Register) { popUpTo<Welcome>() } })
        }
        composable<Register> {
            RegisterScreen(onBack = nav::popBackStack, onSignIn = { nav.navigate(Login) { popUpTo<Welcome>() } })
        }
    }
}

@Composable
fun MainNavHost(uid: String) {
    val controller = rememberNavController()
    val nav = remember(controller) { Navigator(controller) }
    NavHost(
        navController = controller,
        startDestination = MainRoute,
        enterTransition = { enter() }, exitTransition = { exit() },
        popEnterTransition = { popEnter() }, popExitTransition = { popExit() },
    ) {
        composable<MainRoute> { MainScaffold(uid, nav) }
        composable<ComposeRoute>(
            enterTransition = { slideInVertically(tween(D, easing = Motion.Emphasized)) { it / 3 } + fadeIn(tween(D)) },
            popExitTransition = { slideOutVertically(tween(D, easing = Motion.Emphasized)) { it / 3 } + fadeOut(tween(D)) },
        ) { ComposerScreen(nav) }
        composable<PostDetailRoute> { PostDetailScreen(nav) }
        composable<UserProfileRoute> { entry -> ProfileScreen(entry.toRoute<UserProfileRoute>().uid, nav, standalone = true) }
        composable<UserListRoute> { UserListScreen(nav) }
        composable<EditProfileRoute> { EditProfileScreen(nav) }
        composable<SettingsRoute> { SettingsScreen(nav) }
        composable<NotificationsRoute> { NotificationsScreen(nav) }
        composable<NewChatRoute> { NewChatScreen(nav) }
        composable<ChatRoute> { ChatScreen(nav) }
    }
}
