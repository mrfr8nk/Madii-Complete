package com.madii.app.ui.auth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.madii.app.ui.components.GlassSurface
import com.madii.app.ui.components.fadeUp
import com.madii.app.ui.theme.madii

/** Shared frame for Login and Register: back button, light display title, staggered content. */
@Composable
fun AuthScaffold(
    title: String,
    subtitle: String,
    onBack: () -> Unit,
    content: @Composable () -> Unit,
) {
    val c = MaterialTheme.madii
    Column(
        Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 12.dp),
    ) {
        GlassSurface(Modifier.size(44.dp).clickable(role = Role.Button, onClick = onBack), shape = CircleShape) {
            Icon(
                Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back",
                tint = c.textPrimary, modifier = Modifier.align(Alignment.Center).size(22.dp),
            )
        }
        Spacer(Modifier.height(36.dp))
        Text(title, style = MaterialTheme.typography.displayMedium, color = c.textPrimary, modifier = Modifier.fadeUp(0))
        Spacer(Modifier.height(8.dp))
        Text(subtitle, style = MaterialTheme.typography.bodyLarge, color = c.textSecondary, modifier = Modifier.fadeUp(80))
        Spacer(Modifier.height(32.dp))
        Column(Modifier.fadeUp(160), verticalArrangement = Arrangement.spacedBy(18.dp)) { content() }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun BannerPill(banner: Banner) {
    val c = MaterialTheme.madii
    GlassSurface(shape = MaterialTheme.shapes.medium) {
        Text(
            banner.text,
            style = MaterialTheme.typography.bodyMedium,
            color = if (banner.isError) c.danger else c.accent,
            textAlign = TextAlign.Start,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        )
    }
}
