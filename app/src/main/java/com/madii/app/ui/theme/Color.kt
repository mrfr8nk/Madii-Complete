package com.madii.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Raw Dusk palette. */
object Dusk {
    val Midnight = Color(0xFF0E0B1A)
    val Plum = Color(0xFF2A1B4A)
    val Indigo = Color(0xFF3A3FBF)
    val Peach = Color(0xFFFFB38A)
    val PeachDeep = Color(0xFFFF8F5E)
    val Pearl = Color(0xFFF4F1FF)
    val Lavender = Color(0xFFDCD6FF)
    val Mist = Color(0xFFA9A3C7)
}

/** Semantic tokens that Material's ColorScheme can't express (glass, mesh, accent gradient). */
@Immutable
data class MadiiColors(
    val base: Color,
    val meshA: Color,
    val meshB: Color,
    val meshC: Color,
    val meshD: Color,
    val sheen: Color,
    val glassTop: Color,
    val glassBottom: Color,
    val borderHigh: Color,
    val borderLow: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accent: Color,
    val accentEnd: Color,
    val onAccent: Color,
    val danger: Color,
)

val DarkMadiiColors = MadiiColors(
    base = Dusk.Midnight,
    meshA = Dusk.Plum,
    meshB = Dusk.Indigo.copy(alpha = 0.70f),
    meshC = Dusk.Peach.copy(alpha = 0.26f),
    meshD = Color(0xFF7B5CFF).copy(alpha = 0.38f),
    sheen = Color.White.copy(alpha = 0.16f),
    glassTop = Color.White.copy(alpha = 0.10f),
    glassBottom = Color.White.copy(alpha = 0.04f),
    borderHigh = Color.White.copy(alpha = 0.30f),
    borderLow = Color.White.copy(alpha = 0.06f),
    textPrimary = Dusk.Pearl,
    textSecondary = Dusk.Mist,
    accent = Dusk.Peach,
    accentEnd = Dusk.PeachDeep,
    onAccent = Color(0xFF2A1208),
    danger = Color(0xFFFF7A7A),
)

val LightMadiiColors = MadiiColors(
    base = Color(0xFFF6F3FF),
    meshA = Dusk.Lavender,
    meshB = Color(0xFFBFC4FF).copy(alpha = 0.6f),
    meshC = Dusk.Peach.copy(alpha = 0.40f),
    meshD = Color(0xFFA99BFF).copy(alpha = 0.45f),
    sheen = Color.White.copy(alpha = 0.65f),
    glassTop = Color.White.copy(alpha = 0.70f),
    glassBottom = Color.White.copy(alpha = 0.40f),
    borderHigh = Color.White,
    borderLow = Color.White.copy(alpha = 0.40f),
    textPrimary = Color(0xFF17132B),
    textSecondary = Color(0xFF635E80),
    accent = Color(0xFFE9733F),
    accentEnd = Color(0xFFF2915F),
    onAccent = Color.White,
    danger = Color(0xFFD64545),
)

val LocalMadiiColors = staticCompositionLocalOf { DarkMadiiColors }

/** Usage: `MaterialTheme.madii.glassTop` */
val MaterialTheme.madii: MadiiColors
    @Composable @ReadOnlyComposable get() = LocalMadiiColors.current
