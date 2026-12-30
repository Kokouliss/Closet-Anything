package com.kokouliss.closetanything.core.ui.theme

import android.animation.ValueAnimator
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.withInfiniteAnimationFrameMillis
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.LongState
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.kokouliss.closetanything.core.ui.settings.animationsOff

/** How things move: three durations cover the app, and one easing per movement. */
object Motion {
    /** A press, a tick. */
    const val SHORT = 150

    /** One screen or part giving way to the next. */
    const val LONG = 250

    /** One loop of the loader, and how long a fresh start shows it: one second, Panos's rule for every AnyKind app. */
    const val LOADER_LOOP = 1000

    /** Fast at first, then settling. */
    val Enter = CubicBezierEasing(0.23f, 1f, 0.32f, 1f)

    /** What a pressed drawer or row shrinks to. */
    const val PRESS_SCALE = 0.97f

    /** A spring with a little give, for things that follow a finger. */
    fun <T> momentum(): FiniteAnimationSpec<T> = spring(dampingRatio = 0.8f, stiffness = 246.7f)
}

/**
 * One page giving way to the next: the new one comes in a little from the side it lies on,
 * [forward] or back, while the old one fades. Without [slide], for a phone with animations off,
 * it only fades.
 */
fun pageChange(forward: Boolean, slide: Boolean = true): ContentTransform {
    val fade = fadeIn(tween(Motion.LONG)) togetherWith fadeOut(tween(Motion.SHORT))
    if (!slide) return fade
    return slideInHorizontally(tween(Motion.LONG, easing = Motion.Enter)) { if (forward) it / 8 else -it / 8 } + fade.targetContentEnter togetherWith fade.initialContentExit
}

/**
 * True when the phone, or this app's own setting, is set to remove animations. Motion that never
 * ends stays still then. The app's switch applies at once; the phone's is read once per screen.
 */
@Composable
fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    val phoneStill = remember { !ValueAnimator.areAnimatorsEnabled() }
    return phoneStill || animationsOff(context)
}

/** The time of the frame being drawn, for motion that never ends. Stays 0 while [moving] is false. */
@Composable
fun rememberEndlessMillis(moving: Boolean): LongState {
    val millis = remember { mutableLongStateOf(0L) }
    // Counted from its own first frame, so a loader always starts at the start of its loop: on a
    // fresh start the one second shows the pieces arriving, not a slice from the middle.
    if (moving) LaunchedEffect(Unit) {
        val start = withInfiniteAnimationFrameMillis { it }
        while (true) withInfiniteAnimationFrameMillis { millis.longValue = it - start }
    }
    return millis
}
