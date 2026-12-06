package com.madii.app.ui.auth

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.madii.app.ui.components.ButtonStyle
import com.madii.app.ui.components.IiMark
import com.madii.app.ui.components.MadiiButton
import com.madii.app.ui.components.fadeUp
import com.madii.app.ui.theme.madii

@Composable
fun WelcomeScreen(onCreateAccount: () -> Unit, onSignIn: () -> Unit) {
    val c = MaterialTheme.madii
    Column(Modifier.fillMaxSize().systemBarsPadding().padding(horizontal = 28.dp, vertical = 16.dp)) {
        Spacer(Modifier.weight(1f))
        IiMark(Modifier.fadeUp(0), markSize = 44.dp)
        Spacer(Modifier.height(20.dp))
        Text(
            "Madii",
            style = MaterialTheme.typography.displayLarge.copy(fontSize = 76.sp, lineHeight = 80.sp, letterSpacing = (-3).sp),
            color = c.textPrimary,
            modifier = Modifier.fadeUp(120),
        )
        Spacer(Modifier.height(12.dp))
        Text(
            "Say it softly.\nShare it beautifully.",
            style = MaterialTheme.typography.headlineLarge,
            color = c.textSecondary,
            modifier = Modifier.fadeUp(240),
        )
        Spacer(Modifier.weight(1.2f))
        MadiiButton("Create account", onCreateAccount, Modifier.fadeUp(420))
        Spacer(Modifier.height(12.dp))
        MadiiButton("Sign in", onSignIn, Modifier.fadeUp(500), style = ButtonStyle.Glass)
        Spacer(Modifier.height(20.dp))
        Text(
            "By continuing you agree to our Terms and Privacy Policy.",
            style = MaterialTheme.typography.bodySmall,
            color = c.textSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().fadeUp(580),
        )
    }
}
