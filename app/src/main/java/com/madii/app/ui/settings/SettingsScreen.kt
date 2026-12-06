package com.madii.app.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.madii.app.BuildConfig
import com.madii.app.domain.ThemeMode
import com.madii.app.ui.components.ButtonStyle
import com.madii.app.ui.components.GlassSurface
import com.madii.app.ui.components.MadiiButton
import com.madii.app.ui.components.MadiiTextField
import com.madii.app.ui.components.ScreenHeader
import com.madii.app.ui.components.SectionLabel
import com.madii.app.ui.components.SegmentedControl
import com.madii.app.ui.components.ToggleRow
import com.madii.app.ui.components.tappable
import com.madii.app.ui.navigation.Navigator
import com.madii.app.ui.theme.Dusk
import com.madii.app.ui.theme.madii

@Composable
fun SettingsScreen(nav: Navigator, vm: SettingsViewModel = hiltViewModel()) {
    val user by vm.user.collectAsStateWithLifecycle()
    val prefs by vm.prefs.collectAsStateWithLifecycle()
    val delete by vm.delete.collectAsStateWithLifecycle()
    val c = MaterialTheme.madii

    Column(Modifier.fillMaxSize()) {
        ScreenHeader("Settings", onBack = nav::back)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(bottom = 40.dp)) {

            SectionLabel("Appearance")
            SegmentedControl(
                ThemeMode.entries.map { it.name }, prefs.theme.ordinal, { vm.setTheme(ThemeMode.entries[it]) },
                Modifier.padding(horizontal = 20.dp),
            )

            SectionLabel("Privacy")
            Group {
                val u = user
                ToggleRow("Private account", "Your posts stay out of For you and Trending. Followers still see them.", u?.privateAccount == true, vm::setPrivate)
                ToggleRow("Appear in search", "Let people find you by name or username.", u?.discoverable != false, vm::setDiscoverable)
                ToggleRow("Anyone can message me", "Turn off to only hear from people you follow.", u?.openMessages != false, vm::setOpenMessages)
            }

            SectionLabel("Notifications")
            Group {
                ToggleRow("Likes and reposts", null, prefs.notifyLikes, vm::setNotifyLikes)
                ToggleRow("Comments", null, prefs.notifyComments, vm::setNotifyComments)
                ToggleRow("New followers", null, prefs.notifyFollows, vm::setNotifyFollows)
                ToggleRow("Messages", null, prefs.notifyMessages, vm::setNotifyMessages)
            }
            Text(
                "Alerts appear while Madii is running in the background.",
                style = MaterialTheme.typography.bodySmall, color = c.textSecondary, modifier = Modifier.padding(horizontal = 28.dp, vertical = 8.dp),
            )

            SectionLabel("Account")
            Column(Modifier.padding(horizontal = 20.dp)) {
                MadiiButton("Sign out", vm::signOut, style = ButtonStyle.Glass)
                Spacer(Modifier.height(12.dp))
                Text(
                    "Delete account", style = MaterialTheme.typography.labelLarge, color = c.danger,
                    modifier = Modifier.fillMaxWidth().tappable(Role.Button, vm::showDelete).padding(vertical = 14.dp),
                )
            }
            Text(
                "Madii ${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.labelMedium, color = c.textSecondary,
                modifier = Modifier.padding(horizontal = 28.dp, vertical = 16.dp),
            )
        }
    }

    if (delete.visible) {
        AlertDialog(
            onDismissRequest = vm::hideDelete,
            containerColor = Dusk.Plum,
            title = { Text("Delete your account?", color = Dusk.Pearl) },
            text = {
                Column {
                    Text("This permanently removes your profile and username. Confirm with your password.", color = Dusk.Mist)
                    Spacer(Modifier.height(16.dp))
                    MadiiTextField(delete.password, vm::onDeletePassword, "Password", error = delete.error, isPassword = true, imeAction = ImeAction.Done, onImeAction = vm::confirmDelete)
                }
            },
            confirmButton = { TextButton(onClick = vm::confirmDelete, enabled = !delete.busy) { Text(if (delete.busy) "Deleting…" else "Delete", color = c.danger) } },
            dismissButton = { TextButton(onClick = vm::hideDelete) { Text("Cancel", color = Dusk.Pearl) } },
        )
    }
}

@Composable
private fun Group(content: @Composable () -> Unit) {
    GlassSurface(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) { Column { content() } }
}
