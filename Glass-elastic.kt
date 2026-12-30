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

/** A flexible glass surface with restrained, shape-preserving pull deformation. */
@Composable
fun Modifier.elasticGlass(accent: Color, warm: Color, selected: () -> Float = { 0f }, radius: Dp = 20.dp): Modifier {
    var down by remember { mutableStateOf(false) }
    var touch by remember { mutableStateOf(Offset(.5f, .5f)) }
    var target by remember { mutableStateOf(Offset.Zero) }
    val pull = animateOffsetAsState(
        target,
        if (down) spring(dampingRatio = .78f, stiffness = 430f)
        else spring(dampingRatio = .62f, stiffness = 300f),
        label = "pull"
    )
    val press = animateFloatAsState(
        if (down) 1f else 0f,
        if (down) spring(dampingRatio = .8f, stiffness = 480f)
        else spring(dampingRatio = .58f, stiffness = 300f),
        label = "press"
    )
    val path = remember { Path() }
    val gesture = pointerInput(Unit) {
        awaitEachGesture {
            val first = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            val width = size.width.coerceAtLeast(1)
            val height = size.height.coerceAtLeast(1)
            touch = Offset(
                (first.position.x / width).coerceIn(.12f, .88f),
                (first.position.y / height).coerceIn(.12f, .88f)
            )
            down = true
            val travel = 34.dp.toPx()
            fun rubber(v: Float): Float = (travel * v / (abs(v) + travel * 1.15f)).coerceIn(-travel * .48f, travel * .48f)
            do {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                val change = event.changes.firstOrNull { it.id == first.id } ?: break
                val delta = change.position - first.position
                target = Offset(rubber(delta.x), rubber(delta.y))
            } while (change.pressed)
            down = false
            target = Offset.Zero
        }
    }
    return gesture.drawWithContent {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) {
            drawContent()
            return@drawWithContent
        }
        val p = pull.value
        val k = press.value
        val corner = min(radius.toPx(), min(w, h) * .28f)
        // Pull is translated into a smooth, visible inward bow on the edge facing the finger.
        val bowX = (abs(p.x) * .48f + 3.dp.toPx() * k).coerceAtMost(12.dp.toPx())
        val bowY = (abs(p.y) * .48f + 3.dp.toPx() * k).coerceAtMost(12.dp.toPx())
        val cx = touch.x * w
        val cy = touch.y * h
        val leftBow = if (p.x > 0f) bowX else 0f
        val rightBow = if (p.x < 0f) bowX else 0f
        val topBow = if (p.y > 0f) bowY else 0f
        val bottomBow = if (p.y < 0f) bowY else 0f
        val reachX = (h * .24f).coerceAtLeast(1f)
        val reachY = (w * .24f).coerceAtLeast(1f)

        path.reset()
        path.moveTo(corner, 0f)
        path.lineTo(w - corner, 0f)
        path.quadraticTo(w, 0f, w, corner)
        path.lineTo(w, h - corner)
        path.quadraticTo(w, h, w - corner, h)
        path.lineTo(corner, h)
        path.quadraticTo(0f, h, 0f, h - corner)
        path.lineTo(0f, corner)
        path.quadraticTo(0f, 0f, corner, 0f)
        path.close()

        // Keep the card body coherent while the silhouette flexes without sharp spikes.
        val rim = Path().apply {
            moveTo(corner, 0f)
            cubicTo(cx - reachX, topBow, cx + reachX, topBow, w - corner, 0f)
            quadraticTo(w, 0f, w, corner)
            cubicTo(w - rightBow, cy - reachY, w - rightBow, cy + reachY, w, h - corner)
            quadraticTo(w, h, w - corner, h)
            cubicTo(cx + reachX, h - bottomBow, cx - reachX, h - bottomBow, corner, h)
            quadraticTo(0f, h, 0f, h - corner)
            cubicTo(leftBow, cy + reachY, leftBow, cy - reachY, 0f, corner)
            quadraticTo(0f, 0f, corner, 0f)
            close()
        }
        val v = selected().coerceIn(0f, 1f)
        drawPath(rim, Brush.verticalGradient(listOf(Color.White.copy(.105f), Color.White.copy(.035f))))
        val light = Offset(cx, cy) + p * 1.1f
        drawPath(rim, Brush.radialGradient(
            listOf(Color.White.copy(.12f + .12f * k), Color.Transparent),
            light, size.maxDimension * .68f
        ))
        if (v > 0f) drawPath(rim, Brush.linearGradient(
            listOf(accent.copy(.28f * v), accent.copy(.08f * v), warm.copy(.16f * v))
        ), style = Stroke(1.2.dp.toPx()))
        drawPath(rim, Brush.linearGradient(
            listOf(Color.White.copy(.48f), Color.White.copy(.08f), warm.copy(.24f)),
            p * 1.2f, Offset(w, h) + p * 1.2f
        ), style = Stroke(1.15.dp.toPx()))
        drawContent()
    }.graphicsLayer {
        translationX = pull.value.x * .22f
        translationY = pull.value.y * .22f
    }
}
