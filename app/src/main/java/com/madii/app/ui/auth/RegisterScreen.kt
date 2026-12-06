package com.madii.app.ui.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.madii.app.ui.components.MadiiButton
import com.madii.app.ui.components.MadiiTextField
import com.madii.app.ui.theme.madii

@Composable
fun RegisterScreen(onBack: () -> Unit, onSignIn: () -> Unit, viewModel: RegisterViewModel = hiltViewModel()) {
    val s by viewModel.state.collectAsStateWithLifecycle()
    val c = MaterialTheme.madii

    AuthScaffold(title = "Make it\nyours.", subtitle = "Create your Madii in under a minute.", onBack = onBack) {
        MadiiTextField(s.displayName, viewModel::onDisplayName, "Name", error = s.displayNameError)
        MadiiTextField(s.username, viewModel::onUsername, "Username", error = s.usernameError, prefix = "@")
        MadiiTextField(s.email, viewModel::onEmail, "Email", error = s.emailError, keyboardType = KeyboardType.Email)
        MadiiTextField(
            s.password, viewModel::onPassword, "Password", error = s.passwordError,
            isPassword = true, imeAction = ImeAction.Done, onImeAction = viewModel::submit,
        )
        AnimatedVisibility(visible = s.banner != null) { s.banner?.let { BannerPill(it) } }
        MadiiButton("Create account", viewModel::submit, loading = s.isLoading)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            Text("Already have an account? ", style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
            Text(
                "Sign in",
                style = MaterialTheme.typography.titleSmall,
                color = c.accent,
                modifier = Modifier.clickable(role = Role.Button, onClick = onSignIn),
            )
        }
    }
}
