package com.kokouliss.closetanything.core.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.material3.MaterialTheme
import com.kokouliss.closetanything.core.domain.design.Palette.Dark
import com.kokouliss.closetanything.core.domain.design.Palette.Light

// Graphite paper and ink with green, the colour of this app's piece, as the lead: the green of the
// logo as a fill under white text (the add button, the tick, the active chip), and a darker step of
// it by day, a lighter one by night, for text, links and the main button. Fixed colours on purpose,
// so the app keeps the family look instead of following the wallpaper. The values and their
// contrast test live in core/domain.
val LightColors = lightColorScheme(
    primary = Color(Light.LEAD_TEXT),
    onPrimary = Color(Light.SURFACE),
    primaryContainer = Color(Light.LEAD),
    onPrimaryContainer = Color(Light.ON_LEAD),
    secondary = Color(Light.MUTED),
    onSecondary = Color(Light.SURFACE),
    secondaryContainer = Color(Light.LEAD_SOFT),
    onSecondaryContainer = Color(Light.LEAD_TEXT),
    tertiary = Color(Light.LEAD_TEXT),
    onTertiary = Color(Light.SURFACE),
    tertiaryContainer = Color(Light.LEAD_SOFT),
    onTertiaryContainer = Color(Light.LEAD_TEXT),
    error = Color(Light.DANGER),
    onError = Color(Light.SURFACE),
    errorContainer = Color(Light.DANGER_SOFT),
    onErrorContainer = Color(Light.DANGER),
    background = Color(Light.BACKGROUND),
    onBackground = Color(Light.INK),
    surface = Color(Light.BACKGROUND),
    onSurface = Color(Light.INK),
    surfaceVariant = Color(Light.SURFACE_2),
    onSurfaceVariant = Color(Light.MUTED),
    outline = Color(Light.OUTLINE),
    outlineVariant = Color(Light.LINE),
    surfaceDim = Color(Light.LINE),
    surfaceBright = Color(Light.SURFACE),
    // Cards are white, so they stand out from the paper under them.
    surfaceContainerLowest = Color(Light.SURFACE),
    surfaceContainerLow = Color(Light.SURFACE),
    surfaceContainer = Color(Light.SURFACE_2),
    // Dialogs stand on this with muted text, which needs at least 4.5 to 1: white, like the cards.
    surfaceContainerHigh = Color(Light.SURFACE),
    surfaceContainerHighest = Color(Light.SURFACE_2),
    inverseSurface = Color(Dark.SURFACE),
    inverseOnSurface = Color(Dark.INK),
    inversePrimary = Color(Dark.LEAD_TEXT),
)

val DarkColors = darkColorScheme(
    primary = Color(Dark.LEAD_TEXT),
    onPrimary = Color(Dark.BACKGROUND),
    primaryContainer = Color(Dark.LEAD),
    onPrimaryContainer = Color(Dark.ON_LEAD),
    secondary = Color(Dark.MUTED),
    onSecondary = Color(Dark.BACKGROUND),
    secondaryContainer = Color(Dark.LEAD_SOFT),
    onSecondaryContainer = Color(Dark.LEAD_TEXT),
    tertiary = Color(Dark.LEAD_TEXT),
    onTertiary = Color(Dark.BACKGROUND),
    tertiaryContainer = Color(Dark.LEAD_SOFT),
    onTertiaryContainer = Color(Dark.LEAD_TEXT),
    error = Color(Dark.DANGER),
    onError = Color(Dark.BACKGROUND),
    errorContainer = Color(Dark.DANGER_SOFT),
    onErrorContainer = Color(Dark.DANGER),
    background = Color(Dark.BACKGROUND),
    onBackground = Color(Dark.INK),
    surface = Color(Dark.BACKGROUND),
    onSurface = Color(Dark.INK),
    surfaceVariant = Color(Dark.SURFACE_2),
    onSurfaceVariant = Color(Dark.MUTED),
    outline = Color(Dark.OUTLINE),
    outlineVariant = Color(Dark.LINE),
    surfaceDim = Color(Dark.BACKGROUND),
    surfaceBright = Color(Dark.SURFACE_2),
    surfaceContainerLowest = Color(Dark.BACKGROUND),
    surfaceContainerLow = Color(Dark.SURFACE),
    surfaceContainer = Color(Dark.SURFACE_2),
    // Dialogs stand on this with muted text; one step lighter would drop that text under 4.5 to 1.
    surfaceContainerHigh = Color(Dark.SURFACE_2),
    surfaceContainerHighest = Color(Dark.SURFACE_2),
    inverseSurface = Color(Light.SURFACE_2),
    inverseOnSurface = Color(Light.INK),
    inversePrimary = Color(Light.LEAD_TEXT),
)

/**
 * The colour of piece [index] of the six (pill, circle, square, diamond, plus, triangle) for the
 * theme in use: a person's own mark in a household. For drawings only, never for text.
 */
@Composable
@ReadOnlyComposable
fun pieceColor(index: Int): Color {
    val pieces = if (MaterialTheme.colorScheme.background.luminance() < 0.5f) Dark.PIECES else Light.PIECES
    return Color(pieces[index.mod(pieces.size)])
}
