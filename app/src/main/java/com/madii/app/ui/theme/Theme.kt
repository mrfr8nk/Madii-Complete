package com.madii.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.dp

private val MadiiShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

@Composable
fun MadiiTheme(darkTheme: Boolean = true, content: @Composable () -> Unit) {
    val m = if (darkTheme) DarkMadiiColors else LightMadiiColors
    val scheme = if (darkTheme) {
        darkColorScheme(
            primary = m.accent, onPrimary = m.onAccent,
            background = m.base, onBackground = m.textPrimary,
            surface = m.base, onSurface = m.textPrimary, onSurfaceVariant = m.textSecondary,
            error = m.danger,
        )
    } else {
        lightColorScheme(
            primary = m.accent, onPrimary = m.onAccent,
            background = m.base, onBackground = m.textPrimary,
            surface = m.base, onSurface = m.textPrimary, onSurfaceVariant = m.textSecondary,
            error = m.danger,
        )
    }
    CompositionLocalProvider(LocalMadiiColors provides m) {
        MaterialTheme(colorScheme = scheme, typography = MadiiTypography, shapes = MadiiShapes, content = content)
    }
}
