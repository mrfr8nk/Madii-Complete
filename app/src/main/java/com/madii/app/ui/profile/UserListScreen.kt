package com.madii.app.ui.profile

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.madii.app.ui.components.EmptyState
import com.madii.app.ui.components.FollowChip
import com.madii.app.ui.components.LoadingBox
import com.madii.app.ui.components.ScreenHeader
import com.madii.app.ui.components.UserRow
import com.madii.app.ui.navigation.Navigator

@Composable
fun UserListScreen(nav: Navigator, vm: UserListViewModel = hiltViewModel()) {
    val users by vm.users.collectAsStateWithLifecycle()
    val following by vm.following.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize()) {
        ScreenHeader(vm.title, onBack = nav::back)
        val list = users
        when {
            list == null -> LoadingBox()
            list.isEmpty() -> EmptyState("Nobody here yet", "People will show up here as connections grow.")
            else -> LazyColumn {
                items(list, key = { it.uid }) { u ->
                    UserRow(u, onClick = { nav.profile(u.uid) }) {
                        if (u.uid != vm.myUid) {
                            val isFollowing = u.uid in following
                            FollowChip(if (isFollowing) "Following" else "Follow", filled = !isFollowing, onClick = { vm.toggle(u.uid) })
                        }
                    }
                }
            }
        }
    }
}
