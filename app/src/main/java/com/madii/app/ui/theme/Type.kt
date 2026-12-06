package com.madii.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * System sans keeps the project buildable out of the box. To use Plus Jakarta Sans, add TTFs to res/font and
 * replace this with FontFamily(Font(R.font.plus_jakarta_sans_light, FontWeight.Light), ...).
 */
val PlusJakarta: FontFamily = FontFamily.SansSerif

private fun style(weight: FontWeight, size: Int, line: Int, tracking: Double = 0.0) = TextStyle(
    fontFamily = PlusJakarta,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = line.sp,
    letterSpacing = tracking.sp,
)

/** Light, large display type; confident semibold for actions. */
val MadiiTypography = Typography(
    displayLarge = style(FontWeight.Light, 48, 52, -1.5),
    displayMedium = style(FontWeight.Light, 36, 40, -1.0),
    headlineLarge = style(FontWeight.Light, 30, 36, -0.6),
    headlineMedium = style(FontWeight.SemiBold, 24, 30, -0.3),
    titleLarge = style(FontWeight.SemiBold, 20, 26, -0.2),
    titleMedium = style(FontWeight.SemiBold, 16, 22),
    titleSmall = style(FontWeight.Medium, 14, 20),
    bodyLarge = style(FontWeight.Normal, 16, 24),
    bodyMedium = style(FontWeight.Normal, 14, 21),
    bodySmall = style(FontWeight.Normal, 12, 18),
    labelLarge = style(FontWeight.SemiBold, 15, 20, 0.1),
    labelMedium = style(FontWeight.Medium, 12, 16, 0.3),
    labelSmall = style(FontWeight.Medium, 11, 14, 0.5),
)
