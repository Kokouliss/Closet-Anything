package com.kokouliss.closetanything.core.ui.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kokouliss.closetanything.core.ui.R
import com.kokouliss.closetanything.core.ui.theme.Motion
import com.kokouliss.closetanything.core.ui.theme.pieceColor
import com.kokouliss.closetanything.core.ui.theme.rememberReducedMotion
import kotlin.math.min

/**
 * One of the six pieces of the logo (pill, circle, square, diamond, plus, triangle) in its colour:
 * the knob on a drawer, or a person's own mark in a household. Decoration: the name stands next to it.
 */
@Composable
fun PieceMark(index: Int, modifier: Modifier = Modifier, size: Dp = 20.dp) {
    val logo = ImageVector.vectorResource(R.drawable.core_ui_logo_closet)
    // The logo's own art: its first path is the chest, the next six are the pieces.
    val piece = logoParts(logo)[1 + index.mod(PIECES)].first
    val color = pieceColor(index)
    Canvas(modifier.size(size).clearAndSetSemantics { }) {
        val bounds = piece.getBounds()
        val fit = min(this.size.width / bounds.width, this.size.height / bounds.height)
        withTransform({
            translate(center.x - bounds.center.x * fit, center.y - bounds.center.y * fit)
            scale(fit, fit, Offset.Zero)
        }) { drawPath(piece, color) }
    }
}

/**
 * The drawing of an empty page: a chest whose middle drawer opens once and is empty. On a phone
 * with animations off it stands open. Decoration only.
 */
@Composable
fun EmptyDrawer(modifier: Modifier = Modifier) {
    val still = rememberReducedMotion()
    val open = remember { Animatable(if (still) 1f else 0f) }
    LaunchedEffect(Unit) { open.animateTo(1f, tween(Motion.LONG * 2, delayMillis = Motion.SHORT, easing = Motion.Enter)) }
    val line = MaterialTheme.colorScheme.outline
    val front = MaterialTheme.colorScheme.surfaceContainerLow
    val inside = MaterialTheme.colorScheme.surfaceContainerHighest
    val knob = MaterialTheme.colorScheme.primaryContainer
    Canvas(modifier.size(width = 132.dp, height = 104.dp).clearAndSetSemantics { }) {
        val stroke = Stroke(2.dp.toPx())
        val corner = CornerRadius(6.dp.toPx())
        val drawer = Size(size.width * 0.8f, size.height * 0.26f)
        val left = (size.width - drawer.width) / 2
        val gap = size.height * 0.05f
        // How far the middle drawer has come out: down the page, towards the person.
        val out = drawer.height * 0.55f * open.value
        fun front(top: Float, fill: Boolean) {
            if (fill) drawRoundRect(front, Offset(left, top), drawer, corner)
            drawRoundRect(line, Offset(left, top), drawer, corner, style = stroke)
            drawCircle(knob, 5.dp.toPx(), Offset(size.width / 2, top + drawer.height / 2))
        }
        val middle = gap + drawer.height + gap
        front(gap, fill = true)
        front(middle + drawer.height + gap, fill = true)
        // The empty inside of the open drawer, then its front, lower than where it closes.
        drawRoundRect(inside, Offset(left, middle), Size(drawer.width, drawer.height), corner)
        drawRoundRect(line, Offset(left, middle), Size(drawer.width, drawer.height), corner, style = stroke)
        front(middle + out, fill = true)
    }
}
