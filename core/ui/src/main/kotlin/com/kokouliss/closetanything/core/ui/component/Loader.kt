package com.kokouliss.closetanything.core.ui.component

import androidx.compose.animation.core.EaseOutBack
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.graphics.vector.VectorGroup
import androidx.compose.ui.graphics.vector.VectorPath
import androidx.compose.ui.res.vectorResource
import com.kokouliss.closetanything.core.ui.R
import com.kokouliss.closetanything.core.ui.theme.Motion
import com.kokouliss.closetanything.core.ui.theme.rememberEndlessMillis
import com.kokouliss.closetanything.core.ui.theme.rememberReducedMotion

// One loop, in parts of 1: the six knobs are put on one after the other, rest there, then fade together.
private const val STEP = 0.09f
private const val ARRIVE = 0.22f
private const val LEAVE_AT = 0.82f
private const val LEAVE = 0.12f

/** The knobs of the logo, in the order they are drawn: drawer by drawer, left then right. */
internal const val PIECES = 6

/** A moment of the loop with everything in place: what a phone with animations off shows. */
internal const val LOADER_AT_REST = 0.75f

/** How far knob [index] has come at [t] of the loop: 0 not yet there, 1 on its drawer. */
internal fun arrival(t: Float, index: Int): Float = ((t - index * STEP) / ARRIVE).coerceIn(0f, 1f)

/** How far the knobs have faded at the end of the loop. */
internal fun leaving(t: Float): Float = ((t - LEAVE_AT) / LEAVE).coerceIn(0f, 1f)

/** The paths of the logo with their fills, in the order they are drawn: the chest, then the six pieces. */
@Composable
internal fun logoParts(logo: ImageVector): List<Pair<Path, Brush>> = remember(logo) {
    (logo.root.first() as VectorGroup).map { it as VectorPath }
        .map { PathParser().addPathNodes(it.pathData).toPath() to checkNotNull(it.fill) }
}

/**
 * The app logo on its tile while something loads. The chest of drawers never moves; the six pieces
 * of the family are put on as its knobs, one after the other, top drawer first, left then right.
 * Each grows from the middle of its place with a little give, and all fade to come again. Its last
 * frame before the fade is the app icon. One loop is [Motion.LOADER_LOOP]. Decoration: the caller
 * says "Loading".
 */
@Composable
fun AppLoader(modifier: Modifier = Modifier, once: Boolean = false) {
    val logo = ImageVector.vectorResource(R.drawable.core_ui_logo_closet)
    // The art of the logo itself, so nothing is drawn a second time: the chest, then the six knobs.
    val group = logo.root.first() as VectorGroup
    val parts = logoParts(logo)
    val still = rememberReducedMotion()
    val millis = rememberEndlessMillis(moving = !still && !once)
    // Played once, the knobs are put on and stay: a job done, not a wait.
    val played = remember { Animatable(0f) }
    if (once && !still) {
        LaunchedEffect(Unit) {
            played.animateTo(LOADER_AT_REST, tween((Motion.LOADER_LOOP * LOADER_AT_REST).toInt(), easing = LinearEasing))
        }
    }
    Canvas(modifier.clip(LogoTileShape).background(LogoTile)) {
        val t = when {
            still -> LOADER_AT_REST
            once -> played.value
            else -> millis.longValue % Motion.LOADER_LOOP / Motion.LOADER_LOOP.toFloat()
        }
        withTransform({
            scale(size.width / logo.viewportWidth, size.height / logo.viewportHeight, Offset.Zero)
            translate(group.translationX, group.translationY)
            scale(group.scaleX, group.scaleY, Offset.Zero)
        }) {
            val (chest, white) = parts.first()
            drawPath(chest, white)
            val alpha = 1f - leaving(t)
            parts.drop(1).forEachIndexed { index, (knob, fill) ->
                // Past 1 for a moment: the knob comes a little too big, then settles.
                val grown = EaseOutBack.transform(arrival(t, index))
                if (grown > 0f) scale(grown, knob.getBounds().center) { drawPath(knob, fill, alpha = alpha) }
            }
        }
    }
}
