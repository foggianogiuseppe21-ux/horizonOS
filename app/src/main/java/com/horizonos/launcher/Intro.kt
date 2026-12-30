package com.horizonos.launcher
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import kotlinx.coroutines.launch
import kotlin.math.*

private fun c(v: Long) = Color(v)

/** Geometry traced from the supplied official HORIZON symbol. Keep this geometry unchanged. */
@Composable
fun HLogo(modifier: Modifier, left: () -> Float, diagonal: () -> Float, right: () -> Float, sweep: () -> Float) {
    val ribbon = remember { Path().apply {
        moveTo(421f, 742f); lineTo(780f, 497f); cubicTo(833f, 461f, 855f, 448f, 855f, 412f)
        lineTo(855f, 537f); lineTo(492f, 785f); cubicTo(443f, 819f, 421f, 832f, 421f, 872f); close()
    } }
    Canvas(modifier.aspectRatio(435f / 708f).graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)) {
        val k = size.width / 435f
        scale(k, k, Offset.Zero) { translate(-420f, -272f) {
            val l = left(); val d = diagonal(); val r = right()
            if (l > 0f) drawLine(Brush.verticalGradient(0f to c(0xFF001B68), .2f to c(0xFF0C318C), .45f to c(0xFF9A6455),
                .7f to c(0xFFB94708), 1f to c(0xFFFFB042), startY = 418f, endY = 980f),
                Offset(456f, 944f), Offset(456f, 944f - 490f * l), 72f, StrokeCap.Round)
            if (r > 0f) drawLine(Brush.verticalGradient(0f to c(0xFF55AEFF), .28f to c(0xFF1563D6), .5f to c(0xFF052D8A),
                .72f to c(0xFF2453AC), .86f to c(0xFFC0764C), 1f to c(0xFFFFAC48), startY = 272f, endY = 874f),
                Offset(817.5f, 310f), Offset(817.5f, 310f + 527f * r), 75f, StrokeCap.Round)
            if (d > 0f) clipRect(421f, 380f, 421f + 434f * d, 900f) {
                drawPath(ribbon, Brush.linearGradient(0f to c(0xFFFFA532), .2f to c(0xFFE57B22), .45f to c(0xFF80607A),
                    .65f to c(0xFF07308F), 1f to c(0xFF2A88F6), start = Offset(421f, 820f), end = Offset(855f, 470f)))
            }
        } }
        val s = sweep()
        if (s > 0f && s < 1f) {
            val x = -size.width + 3f * size.width * s
            drawRect(Brush.linearGradient(listOf(Color.Transparent, Color.White.copy(.72f), Color.Transparent),
                Offset(x - size.width * .42f, 0f), Offset(x + size.width * .42f, size.width * .5f)), blendMode = BlendMode.SrcAtop)
        }
    }
}

/** A single-clock cinematic reveal: atmosphere, symbol, wordmark and welcome CTA stay choreographed. */
@Composable
fun Welcome(alreadyPlayed: Boolean, onPlayed: () -> Unit, onStart: () -> Unit) {
    val t = remember { Animatable(if (alreadyPlayed) 1f else 0f) }
    val scope = rememberCoroutineScope()
    val ease = remember { CubicBezierEasing(.22f, .72f, .18f, 1f) }
    fun phase(a: Float, b: Float) = ease.transform(((t.value - a) / (b - a)).coerceIn(0f, 1f))
    val ready by remember { derivedStateOf { t.value > .97f } }
    LaunchedEffect(Unit) {
        if (!alreadyPlayed) t.animateTo(1f, tween(7600, easing = LinearEasing))
    }
    LaunchedEffect(ready) { if (ready) onPlayed() }

    Box(
        Modifier.fillMaxSize()
            .background(Color.Black)
            .clickable(null, null) { scope.launch { t.animateTo(1f, tween(900, easing = FastOutSlowInEasing)) } }
            .drawBehind {
                val p = t.value
                val w = size.width
                val h = size.height
                val reveal = phase(.08f, .72f)
                val center = Offset(w * .5f, h * (.43f - .035f * phase(.48f, .78f)))

                // Deep, restrained light field behind the mark.
                drawRect(Brush.verticalGradient(
                    0f to Color.Black,
                    .43f to Color(0xFF030916).copy(.55f * reveal),
                    .72f to Color(0xFF06152B).copy(.34f * reveal),
                    1f to Color.Black
                ))
                drawCircle(
                    Brush.radialGradient(listOf(Color(0xFF176BDA).copy(.27f * reveal), Color(0xFF0A2B68).copy(.11f * reveal), Color.Transparent),
                        center + Offset(w * .08f, -h * .07f), w * .78f),
                    w * .78f, center + Offset(w * .08f, -h * .07f)
                )
                drawCircle(
                    Brush.radialGradient(listOf(Color(0xFFFF8B3D).copy(.10f * reveal), Color.Transparent),
                        center + Offset(-w * .20f, h * .12f), w * .54f),
                    w * .54f, center + Offset(-w * .20f, h * .12f)
                )

                // A thin horizon arc opens behind the symbol.
                val arcProgress = phase(.20f, .72f)
                val horizon = Path().apply {
                    moveTo(-w * .08f, h * .665f)
                    cubicTo(w * .18f, h * (.665f - .12f * arcProgress), w * .82f, h * (.665f - .12f * arcProgress), w * 1.08f, h * .665f)
                }
                drawPath(horizon, Brush.horizontalGradient(listOf(Color.Transparent, Color(0xFF2E83F4).copy(.62f * arcProgress), Color(0xFFFFA45C).copy(.35f * arcProgress), Color.Transparent)),
                    style = Stroke(width = 1.15.dp.toPx()))
                drawLine(Brush.horizontalGradient(listOf(Color.Transparent, Color(0xFF2D7BE8).copy(.28f * arcProgress), Color.Transparent)),
                    Offset(w * .12f, h * .665f), Offset(w * .88f, h * .665f), 1.dp.toPx())

                // Vertical light column, deliberately soft rather than a sci-fi laser.
                val beam = phase(.25f, .66f) * (1f - phase(.72f, .9f))
                drawRect(
                    Brush.horizontalGradient(listOf(Color.Transparent, Color(0xFF3B8CFF).copy(.055f * beam), Color(0xFF8DC5FF).copy(.12f * beam), Color(0xFFFFA45C).copy(.045f * beam), Color.Transparent)),
                    topLeft = Offset(w * .25f, h * .12f), size = androidx.compose.ui.geometry.Size(w * .5f, h * .65f)
                )
            }
            .safeDrawingPadding()
            .padding(horizontal = 28.dp, vertical = 22.dp)
    ) {
        // Small editorial label gives the reveal a deliberate product-launch composition.
        Text(
            "A NEW PERSPECTIVE",
            Modifier.align(Alignment.TopCenter).padding(top = 30.dp)
                .graphicsLayer { alpha = phase(.10f, .34f); translationY = (1f - alpha) * 10.dp.toPx() },
            color = Color.White.copy(.48f), fontSize = 10.sp, fontWeight = FontWeight.Medium, letterSpacing = 3.4.sp
        )

        Column(
            Modifier.align(Alignment.Center).offset(y = (-8).dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            HLogo(
                Modifier.width(150.dp).graphicsLayer {
                    val reveal = phase(.12f, .57f)
                    val settle = phase(.52f, .78f)
                    alpha = reveal
                    val scale = 1.18f - .18f * settle
                    scaleX = scale; scaleY = scale
                    translationY = (1f - settle) * 34.dp.toPx()
                },
                { phase(.16f, .42f) },
                { phase(.34f, .62f) },
                { phase(.20f, .46f) },
                { phase(.52f, .78f) }
            )

            Spacer(Modifier.height(30.dp))
            Text(
                "HORIZON",
                Modifier.graphicsLayer {
                    alpha = phase(.57f, .76f)
                    translationY = (1f - alpha) * 20.dp.toPx()
                },
                color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Light, letterSpacing = 11.sp
            )
            Text(
                "OPERATING EXPERIENCE",
                Modifier.padding(top = 9.dp).graphicsLayer {
                    alpha = phase(.66f, .82f)
                    translationY = (1f - alpha) * 12.dp.toPx()
                },
                color = Color(0xFF9CB6D8), fontSize = 9.sp, fontWeight = FontWeight.Medium, letterSpacing = 3.1.sp
            )
            Box(
                Modifier.padding(top = 25.dp).width(92.dp).height(1.dp)
                    .graphicsLayer { alpha = phase(.70f, .84f); scaleX = phase(.68f, .86f) }
                    .background(Brush.horizontalGradient(listOf(Color.Transparent, Color(0xFF398BFA), Color(0xFFFFA45C), Color.Transparent)))
            )
            Text(
                "BREAK EVERY HORIZON.",
                Modifier.padding(top = 20.dp).graphicsLayer {
                    alpha = phase(.76f, .90f)
                    translationY = (1f - alpha) * 14.dp.toPx()
                },
                color = Color.White.copy(.82f), fontSize = 12.sp, letterSpacing = 3.4.sp, textAlign = TextAlign.Center
            )
            Text(
                "A few quick choices make this space yours.",
                Modifier.padding(top = 18.dp).graphicsLayer {
                    alpha = phase(.84f, .96f)
                    translationY = (1f - alpha) * 12.dp.toPx()
                },
                color = Color.White.copy(.52f), fontSize = 13.sp, textAlign = TextAlign.Center
            )
        }

        Cta(
            "GET STARTED", Blue, Orange,
            Modifier.align(Alignment.BottomCenter).graphicsLayer {
                alpha = phase(.91f, 1f)
                translationY = (1f - alpha) * 28.dp.toPx()
            },
            enabled = ready,
            onClick = onStart
        )
    }
}
