package com.kokouliss.closetanything.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kokouliss.closetanything.core.ui.R

// The family's pair: Literata for headings, like the label written on a drawer, and Inter for
// everything read at a glance. Both have Greek, both are OFL (core/ui/licenses), and both ship as
// fixed-weight files: an adjustable font takes its own weight on some phones (FontFilesTest).
private val Literata = FontFamily(Font(R.font.core_ui_literata_semibold, FontWeight.SemiBold))
private val Inter = FontFamily(
    Font(R.font.core_ui_inter_regular, FontWeight.Normal),
    Font(R.font.core_ui_inter_medium, FontWeight.Medium),
    Font(R.font.core_ui_inter_semibold, FontWeight.SemiBold),
)

private val AppTypography = Typography().run {
    copy(
        displayLarge = displayLarge.copy(fontFamily = Literata, fontWeight = FontWeight.SemiBold),
        displayMedium = displayMedium.copy(fontFamily = Literata, fontWeight = FontWeight.SemiBold),
        displaySmall = displaySmall.copy(fontFamily = Literata, fontWeight = FontWeight.SemiBold),
        headlineLarge = headlineLarge.copy(fontFamily = Literata, fontWeight = FontWeight.SemiBold),
        headlineMedium = headlineMedium.copy(fontFamily = Literata, fontWeight = FontWeight.SemiBold),
        headlineSmall = headlineSmall.copy(fontFamily = Literata, fontWeight = FontWeight.SemiBold),
        titleLarge = titleLarge.copy(fontFamily = Literata, fontWeight = FontWeight.SemiBold),
        titleMedium = titleMedium.copy(fontFamily = Inter, fontWeight = FontWeight.SemiBold),
        titleSmall = titleSmall.copy(fontFamily = Inter, fontWeight = FontWeight.SemiBold),
        bodyLarge = bodyLarge.copy(fontFamily = Inter),
        bodyMedium = bodyMedium.copy(fontFamily = Inter),
        bodySmall = bodySmall.copy(fontFamily = Inter),
        labelLarge = labelLarge.copy(fontFamily = Inter, fontWeight = FontWeight.SemiBold),
        labelMedium = labelMedium.copy(fontFamily = Inter),
        labelSmall = labelSmall.copy(fontFamily = Inter),
    )
}

/** Corners like a drawer front: a little rounded, never a pill. The icon's drawers are 4 of 80. */
private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

/** Always these colours: the wallpaper colours of Android 12 would replace the family's. */
@Composable
fun ClosetAnythingTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}

/** For numbers that change in place (counts, "3 of 12"): every digit is as wide as the next, so nothing jumps. */
fun TextStyle.tabularFigures(): TextStyle = copy(fontFeatureSettings = "tnum")
