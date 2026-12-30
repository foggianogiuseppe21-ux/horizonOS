package com.horizonos.launcher

import androidx.compose.animation.core.*
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.*
import androidx.compose.ui.unit.Dp
import kotlin.math.*
import androidx.compose.foundation.interaction.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.unit.dp

/** Layered glass: tint, a specular pool that moves with [light], and a lit rim. */
fun Modifier.glass(shape: Shape, light: () -> Float = { .15f }) = clip(shape).drawBehind {
    drawRect(Brush.verticalGradient(listOf(Color.White.copy(.085f), Color.White.copy(.03f))))
    if (size.width > 0f) {
        val at = Offset(size.width * light(), 0f)
        drawRect(Brush.radialGradient(listOf(Color.White.copy(.13f), Color.Transparent), at, size.width * .9f))
    }
}.border(1.dp, Brush.linearGradient(listOf(Color.White.copy(.34f), Color.White.copy(.04f), Color.White.copy(.14f))), shape)

/** Compress on touch, spring back on release. */
@Composable
fun Modifier.flex(source: InteractionSource, depth: Float = .045f): Modifier {
    val pressed by source.collectIsPressedAsState()
    val s by animateFloatAsState(if (pressed) 1f - depth else 1f,
        if (pressed) spring(1f, 1400f) else spring(.55f, 480f), label = "flex")
    return graphicsLayer { scaleX = s; scaleY = s }
}

/** A flexible glass surface: a pronounced, smooth dent follows the finger and springs back on release. */
@Composable
fun Modifier.elasticGlass(accent: Color, warm: Color, selected: () -> Float = { 0f }, radius: Dp = 20.dp): Modifier {
    var down by remember { mutableStateOf(false) }
    var touch by remember { mutableStateOf(Offset(.5f, .5f)) }
    var target by remember { mutableStateOf(Offset.Zero) }
    val pull = animateOffsetAsState(
        target,
        if (down) spring(dampingRatio = .82f, stiffness = 520f) else spring(dampingRatio = .48f, stiffness = 260f),
        label = "pull"
    )
    val press = animateFloatAsState(
        if (down) 1f else 0f,
        if (down) spring(dampingRatio = .82f, stiffness = 560f) else spring(dampingRatio = .52f, stiffness = 260f),
        label = "press"
    )
    val path = remember { Path() }
    return pointerInput(Unit) {
        awaitEachGesture {
            val first = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            val width = size.width.coerceAtLeast(1)
            val height = size.height.coerceAtLeast(1)
            touch = Offset((first.position.x / width).coerceIn(.08f, .92f),
                (first.position.y / height).coerceIn(.08f, .92f))
            down = true
            // A wider elastic travel makes the deformation visible without letting the card tear at its corners.
            val maxPull = 48.dp.toPx()
            fun rubber(v: Float): Float = maxPull * v / (abs(v) + maxPull * .75f)
            do {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                val change = event.changes.firstOrNull { it.id == first.id } ?: break
                val delta = change.position - first.position
                target = Offset(rubber(delta.x), rubber(delta.y))
            } while (change.pressed)
            down = false
            target = Offset.Zero
        }
    }.drawBehind {
        if (size.minDimension <= 0f) return@drawBehind
        val w = size.width
        val h = size.height
        val p = pull.value
        val k = press.value
        val l = min(0f, p.x * .82f)
        val r = w + max(0f, p.x * .82f)
        val t = min(0f, p.y * .82f)
        val b = h + max(0f, p.y * .82f)
        val c = min(radius.toPx(), min(w, h) * .46f)

        // The finger creates a broad concavity; the opposite edge stretches gently to balance it.
        val dent = 8.dp.toPx() * k
        val horizontalPull = abs(p.x)
        val verticalPull = abs(p.y)
        val top = dent * (1f - touch.y) + horizontalPull * .42f
        val bottom = dent * touch.y + horizontalPull * .42f
        val left = dent * (1f - touch.x) + verticalPull * .42f
        val right = dent * touch.x + verticalPull * .42f
        val x = l + (r - l) * touch.x
        val y = t + (b - t) * touch.y

        path.reset()
        path.moveTo(l + c, t)
        path.cubicTo(x - w * .22f, t + top, x + w * .22f, t + top, r - c, t)
        path.quadraticTo(r, t, r, t + c)
        path.cubicTo(r - right, y - h * .22f, r - right, y + h * .22f, r, b - c)
        path.quadraticTo(r, b, r - c, b)
        path.cubicTo(x + w * .22f, b - bottom, x - w * .22f, b - bottom, l + c, b)
        path.quadraticTo(l, b, l, b - c)
        path.cubicTo(l + left, y + h * .22f, l + left, y - h * .22f, l, t + c)
        path.quadraticTo(l, t, l + c, t)
        path.close()

        val v = selected().coerceIn(0f, 1f)
        drawPath(path, Brush.verticalGradient(listOf(Color.White.copy(.12f), Color.White.copy(.035f))))
        if (v > 0f) drawPath(path, Brush.linearGradient(listOf(accent.copy(.55f * v), accent.copy(.16f * v), warm.copy(.3f * v))))
        val light = Offset(w * touch.x, h * touch.y) + p * 1.8f
        drawPath(path, Brush.radialGradient(listOf(Color.White.copy(.12f + .2f * k), Color.Transparent), light, size.maxDimension * .72f))
        // A soft wide rim plus a crisp highlight makes the changing silhouette readable.
        drawPath(path, Brush.linearGradient(listOf(accent.copy(.26f), Color.Transparent, warm.copy(.22f))), style = Stroke(5.dp.toPx()))
        drawPath(path, Brush.linearGradient(listOf(Color.White.copy(.56f), Color.White.copy(.06f), warm.copy(.4f)),
            p * 2f, Offset(w, h) + p * 2f), style = Stroke(1.35.dp.toPx()))
    }.graphicsLayer {
        translationX = pull.value.x * .48f
        translationY = pull.value.y * .48f
    }
}
