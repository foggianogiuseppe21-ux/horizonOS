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

private fun c(v: Long) = Color(v)

/** Original H symbol geometry recreated as vector strokes. */
@Composable
fun HLogo(modifier: Modifier, left: () -> Float, diagonal: () -> Float, right: () -> Float) {
    val ribbon = remember { Path().apply {
        moveTo(421f, 742f); lineTo(780f, 497f); cubicTo(833f, 461f, 855f, 448f, 855f, 412f)
        lineTo(855f, 537f); lineTo(492f, 785f); cubicTo(443f, 819f, 421f, 832f, 421f, 872f); close()
    } }
    Canvas(modifier.aspectRatio(435f / 708f)) {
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
    }
}

/** Intro and welcome are one composition driven by one clock. */
@Composable
fun Welcome(alreadyPlayed: Boolean, onPlayed: () -> Unit, onStart: () -> Unit) {
    val t = remember { Animatable(if (alreadyPlayed) 1f else 0f) }
    val scope = rememberCoroutineScope()
    val ease = remember { CubicBezierEasing(.3f, 0f, .1f, 1f) }
    fun phase(a: Float, b: Float) = ease.transform(((t.value - a) / (b - a)).coerceIn(0f, 1f))
    val ready by remember { derivedStateOf { t.value > .9f } }
    LaunchedEffect(Unit) { t.animateTo(1f, tween(((1f - t.value) * 3200).toInt(), easing = LinearEasing)) }
    LaunchedEffect(ready) { if (ready) onPlayed() }

    Box(Modifier.fillMaxSize().background(Color.Black)
        .clickable(null, null) { scope.launch { t.animateTo(1f, tween(450)) } }
        .drawBehind {
            val center = Offset(size.width / 2, size.height * (.42f - .1f * phase(.55f, .85f)))
            val glow = phase(.2f, .7f)
            drawCircle(Brush.radialGradient(listOf(Blue.copy(.22f * glow), Color.Transparent), center + Offset(120f, -140f), size.width * .8f), size.width * .8f, center + Offset(120f, -140f))
            drawCircle(Brush.radialGradient(listOf(Orange.copy(.14f * glow), Color.Transparent), center + Offset(-140f, 180f), size.width * .7f), size.width * .7f, center + Offset(-140f, 180f))
        }
        .safeDrawingPadding().padding(28.dp)) {
        Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
            HLogo(Modifier.width(112.dp).graphicsLayer {
                val lift = phase(.56f, .84f)
                translationY = (1f - lift) * 90.dp.toPx()
                scaleX = 1.3f - .3f * lift; scaleY = scaleX
            }, { phase(.03f, .34f) }, { phase(.2f, .52f) }, { phase(.38f, .66f) })
            Spacer(Modifier.height(36.dp))
            Text("HORIZON", Modifier.graphicsLayer {
                alpha = phase(.66f, .9f)
                translationX = (1f - phase(.66f, .88f)) * -24.dp.toPx()
            }, color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold, letterSpacing = 7.sp)
            Text("OS", Modifier.graphicsLayer { alpha = phase(.72f, .92f) },
                color = Orange, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 8.sp)
            Text("BREAK EVERY HORIZON.", Modifier.padding(top = 18.dp).graphicsLayer {
                alpha = phase(.74f, .92f); translationY = (1f - alpha) * 16.dp.toPx()
            }, color = Color.White, fontSize = 13.sp, letterSpacing = 4.sp)
            Text("A few quick choices make this space yours.", Modifier.padding(top = 20.dp).graphicsLayer {
                alpha = phase(.8f, .96f); translationY = (1f - alpha) * 16.dp.toPx()
            }, color = Color.White.copy(.65f), fontSize = 15.sp, textAlign = TextAlign.Center)
        }
        Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(56.dp)
            .graphicsLayer { alpha = phase(.84f, 1f); translationY = (1f - alpha) * 24.dp.toPx() }
            .clip(androidx.compose.foundation.shape.CircleShape)
            .background(Brush.horizontalGradient(listOf(Blue, Orange)))
            .clickable(enabled = ready, onClick = onStart), Alignment.Center) {
            Text("Get Started", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
        }
    }
}
