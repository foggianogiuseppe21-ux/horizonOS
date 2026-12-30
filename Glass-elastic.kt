package com.horizonos.launcher

import androidx.compose.animation.core.*
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Layered glass: tint, a specular pool, and a softly lit rim. */
fun Modifier.glass(shape: Shape, light: () -> Float = { .15f }) = clip(shape).drawBehind {
    drawRect(Brush.verticalGradient(listOf(Color.White.copy(.085f), Color.White.copy(.03f))))
    if (size.width > 0f) {
        val at = Offset(size.width * light(), 0f)
        drawRect(Brush.radialGradient(listOf(Color.White.copy(.13f), Color.Transparent), at, size.width * .9f))
    }
}.border(1.dp, Brush.linearGradient(listOf(Color.White.copy(.34f), Color.White.copy(.04f), Color.White.copy(.14f))), shape)

/** Compress on touch, then spring smoothly back to its resting size. */
@Composable
fun Modifier.flex(source: androidx.compose.foundation.interaction.InteractionSource, depth: Float = .045f): Modifier {
    val pressed by source.collectIsPressedAsState()
    val s by animateFloatAsState(if (pressed) 1f - depth else 1f,
        if (pressed) spring(1f, 1400f) else spring(.55f, 480f), label = "flex")
    return graphicsLayer { scaleX = s; scaleY = s }
}

/** Static Liquid Glass surface. Drag/pull deformation is intentionally disabled. */
@Composable
fun Modifier.elasticGlass(accent: Color, warm: Color, selected: () -> Float = { 0f }, radius: Dp = 20.dp): Modifier {
    val v by animateFloatAsState(selected().coerceIn(0f, 1f),
        spring(dampingRatio = .78f, stiffness = 420f), label = "glassSelection")
    val shape = androidx.compose.foundation.shape.RoundedCornerShape(radius)
    return clip(shape).drawBehind {
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color.White.copy(.105f), Color.White.copy(.035f))),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius.toPx())
        )
        val center = Offset(size.width * .28f, size.height * .08f)
        drawRoundRect(
            brush = Brush.radialGradient(
                listOf(Color.White.copy(.14f + .06f * v), Color.Transparent),
                center,
                size.maxDimension * .9f
            ),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius.toPx())
        )
        if (v > 0f) {
            drawRoundRect(
                brush = Brush.linearGradient(listOf(accent.copy(.28f * v), accent.copy(.08f * v), warm.copy(.16f * v))),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius.toPx()),
                style = androidx.compose.ui.graphics.drawscope.Stroke(1.2.dp.toPx())
            )
        }
        drawRoundRect(
            brush = Brush.linearGradient(listOf(Color.White.copy(.48f), Color.White.copy(.08f), warm.copy(.24f))),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius.toPx()),
            style = androidx.compose.ui.graphics.drawscope.Stroke(1.15.dp.toPx())
        )
    }
}
