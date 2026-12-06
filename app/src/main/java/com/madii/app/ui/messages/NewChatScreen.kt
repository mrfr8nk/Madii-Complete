package com.madii.app.ui.messages

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PersonSearch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.madii.app.ui.components.EmptyState
import com.madii.app.ui.components.LoadingBox
import com.madii.app.ui.components.ScreenHeader
import com.madii.app.ui.components.SectionLabel
import com.madii.app.ui.components.UserRow
import com.madii.app.ui.discover.SearchField
import com.madii.app.ui.discover.UserSearchViewModel
import com.madii.app.ui.navigation.Navigator

@Composable
fun NewChatScreen(nav: Navigator, vm: UserSearchViewModel = hiltViewModel()) {
    val ui by vm.state.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize()) {
        ScreenHeader("New message", onBack = nav::back)
        SearchField(ui.query, vm::onQuery, "Search people", Modifier.padding(horizontal = 20.dp))
        Spacer(Modifier.height(8.dp))
        val list = if (ui.query.isBlank()) ui.suggested else ui.results
        when {
            ui.searching -> LoadingBox()
            list.isEmpty() && ui.query.isNotBlank() -> EmptyState("No one found", "Try a different name or username.", icon = Icons.Outlined.PersonSearch)
            else -> LazyColumn {
                if (ui.query.isBlank()) item { SectionLabel("Suggested") }
                items(list, key = { it.uid }) { u -> UserRow(u, onClick = { nav.replaceWithChat(u.uid) }) }
            }
        }
    }
}
