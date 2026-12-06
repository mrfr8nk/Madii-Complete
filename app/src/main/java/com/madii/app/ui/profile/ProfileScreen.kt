package com.madii.app.ui.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.madii.app.domain.User
import com.madii.app.ui.components.Avatar
import com.madii.app.ui.components.ButtonStyle
import com.madii.app.ui.components.EmptyState
import com.madii.app.ui.components.GlassIconButton
import com.madii.app.ui.components.GlassSurface
import com.madii.app.ui.components.LoadingBox
import com.madii.app.ui.components.MadiiButton
import com.madii.app.ui.components.ScreenHeader
import com.madii.app.ui.components.fadeUp
import com.madii.app.ui.components.tappable
import com.madii.app.ui.navigation.Navigator
import com.madii.app.ui.post.PostActionsViewModel
import com.madii.app.ui.post.postItems
import com.madii.app.ui.theme.madii
import com.madii.app.ui.util.compact

/** Used for the Profile tab ([standalone] = false) and for any profile opened from the feed, search or notifications. */
@Composable
fun ProfileScreen(
    uid: String, nav: Navigator, standalone: Boolean,
    vm: ProfileViewModel = hiltViewModel(), actions: PostActionsViewModel = hiltViewModel(),
) {
    LaunchedEffect(uid) { vm.load(uid) }
    val ui by vm.state.collectAsStateWithLifecycle()
    val liked by actions.liked.collectAsStateWithLifecycle()
    val reposted by actions.reposted.collectAsStateWithLifecycle()
    val u = ui.user

    Column(Modifier.fillMaxSize()) {
        ScreenHeader(
            title = if (u != null) "@${u.username}" else "Profile",
            onBack = if (standalone) nav::back else null,
        ) {
            if (ui.isSelf) GlassIconButton(Icons.Outlined.Settings, "Settings", nav::settings)
        }
        if (u == null) {
            LoadingBox()
        } else {
            LazyColumn(contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 140.dp)) {
                item { ProfileHeader(u, ui, nav, vm) }
                when {
                    ui.locked -> item {
                        EmptyState("This account is private", "Follow ${u.displayName} to see their posts.", icon = Icons.Outlined.Lock)
                    }
                    ui.posts == null -> item { LoadingBox() }
                    ui.posts!!.isEmpty() -> item {
                        EmptyState(
                            "No posts yet",
                            if (ui.isSelf) "Tap + to share your first moment." else "${u.displayName} hasn't posted anything.",
                        )
                    }
                    else -> postItems(ui.posts!!, liked, reposted, actions, nav)
                }
            }
        }
    }
}

@Composable
private fun ProfileHeader(u: User, ui: ProfileUi, nav: Navigator, vm: ProfileViewModel) {
    val c = MaterialTheme.madii
    Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Avatar(u.photoUrl, u.displayName, 104.dp, Modifier.fadeUp(0))
        Spacer(Modifier.height(18.dp))
        Text(u.displayName, style = MaterialTheme.typography.headlineLarge, color = c.textPrimary, modifier = Modifier.fadeUp(60))
        if (u.bio.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            Text(u.bio, style = MaterialTheme.typography.bodyLarge, color = c.textPrimary, textAlign = TextAlign.Center, modifier = Modifier.fadeUp(120))
        }
        Spacer(Modifier.height(22.dp))
        GlassSurface(Modifier.fillMaxWidth().fadeUp(180)) {
            Row(Modifier.fillMaxWidth().padding(vertical = 18.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                Stat(u.postsCount, "Posts", null)
                Stat(u.followersCount, "Followers") { nav.userList(u.uid, true) }
                Stat(u.followingCount, "Following") { nav.userList(u.uid, false) }
            }
        }
        Spacer(Modifier.height(18.dp))
        if (ui.isSelf) {
            MadiiButton("Edit profile", nav::editProfile, Modifier.fadeUp(240))
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fadeUp(240)) {
                MadiiButton(if (ui.isFollowing) "Following" else "Follow", vm::toggleFollow, Modifier.weight(1f), style = if (ui.isFollowing) ButtonStyle.Glass else ButtonStyle.Primary)
                MadiiButton("Message", { nav.chat(u.uid) }, Modifier.weight(1f), style = ButtonStyle.Glass)
            }
        }
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun Stat(value: Int, label: String, onClick: (() -> Unit)?) {
    val c = MaterialTheme.madii
    Column(
        Modifier.then(if (onClick != null) Modifier.tappable(Role.Button, onClick) else Modifier).padding(horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(value.compact(), style = MaterialTheme.typography.headlineMedium, color = c.textPrimary)
        Text(label, style = MaterialTheme.typography.labelMedium, color = c.textSecondary)
    }
}
