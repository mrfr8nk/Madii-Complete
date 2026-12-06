package com.madii.app.ui.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.madii.app.ui.components.MadiiButton
import com.madii.app.ui.components.MadiiTextField
import com.madii.app.ui.theme.madii

@Composable
fun LoginScreen(onBack: () -> Unit, onCreateAccount: () -> Unit, viewModel: LoginViewModel = hiltViewModel()) {
    val s by viewModel.state.collectAsStateWithLifecycle()
    val c = MaterialTheme.madii

    AuthScaffold(title = "Welcome\nback.", subtitle = "Sign in to pick up where you left off.", onBack = onBack) {
        MadiiTextField(s.email, viewModel::onEmail, "Email", error = s.emailError, keyboardType = KeyboardType.Email)
        MadiiTextField(
            s.password, viewModel::onPassword, "Password", error = s.passwordError,
            isPassword = true, imeAction = ImeAction.Done, onImeAction = viewModel::submit,
        )
        Text(
            "Forgot password?",
            style = MaterialTheme.typography.labelMedium,
            color = c.accent,
            modifier = Modifier
                .clickable(role = Role.Button, onClick = viewModel::forgotPassword)
                .padding(vertical = 4.dp),
        )
        AnimatedVisibility(visible = s.banner != null) { s.banner?.let { BannerPill(it) } }
        MadiiButton("Sign in", viewModel::submit, loading = s.isLoading)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            Text("New to Madii? ", style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
            Text(
                "Create an account",
                style = MaterialTheme.typography.titleSmall,
                color = c.accent,
                modifier = Modifier.clickable(role = Role.Button, onClick = onCreateAccount),
            )
        }
    }
}
