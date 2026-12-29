package com.horizonos.launcher
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.shape.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.unit.dp
import kotlin.math.*

private val Squircle = GenericShape { s, _ ->
    for (i in 0..64) {
        val a = i * 2 * PI / 64
        fun f(v: Double) = (sign(v) * abs(v).pow(0.5)).toFloat()
        val x = s.width / 2 * (1 + f(cos(a))); val y = s.height / 2 * (1 + f(sin(a)))
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

fun iconShape(style: IconStyle, index: Int): Shape = when (style) {
    IconStyle.SQUIRCLE -> Squircle
    IconStyle.ROUNDED -> RoundedCornerShape(24)
    IconStyle.CIRCLE -> CircleShape
    IconStyle.ORIGINAL -> listOf(CircleShape, Squircle, RoundedCornerShape(24), RoundedCornerShape(50, 50, 12, 50))[index % 4]
}

/** The virtual phone. expand 0 = hardware mockup, 1 = the screen itself (bezel dissolved). */
@Composable
fun PhonePreview(p: Prefs, modifier: Modifier, expand: () -> Float = { 0f }, demo: Boolean = false) {
    val c = palette(p)
    val spec = p.motion.spec<Rect>()
    @Composable fun rect(l: Float, t: Float, w: Float, h: Float) =
        animateRectAsState(Rect(Offset(l, t), Size(w, h)), spec, label = "widget")
    val h = p.home
    val main by when (h) { HomeStyle.MINIMAL -> rect(.08f, .2f, .84f, .13f); HomeStyle.BALANCED -> rect(.08f, .15f, .84f, .2f)
        HomeStyle.WIDGETS -> rect(.08f, .12f, .84f, .28f) }
    val second by when (h) { HomeStyle.MINIMAL -> rect(.5f, .4f, 0f, 0f); HomeStyle.BALANCED -> rect(.08f, .38f, .84f, .11f)
        HomeStyle.WIDGETS -> rect(.08f, .43f, .4f, .2f) }
    val third by when (h) { HomeStyle.WIDGETS -> rect(.52f, .43f, .4f, .2f); else -> rect(.92f, .43f, 0f, 0f) }
    val rows by animateFloatAsState(if (h == HomeStyle.BALANCED) 1f else 0f, p.motion.spec(), label = "rows")

    val demoMotion = remember { Animatable(0f) }
    LaunchedEffect(demo, p.motion) {
        demoMotion.snapTo(0f)
        if (demo) while (true) {
            demoMotion.animateTo(1f, when (p.motion) {
                MotionStyle.MINIMAL -> tween(180, easing = LinearOutSlowInEasing)
                MotionStyle.BALANCED -> spring(dampingRatio = .86f, stiffness = 330f)
                MotionStyle.EXPRESSIVE -> spring(dampingRatio = .62f, stiffness = 220f)
            })
            kotlinx.coroutines.delay(420)
            demoMotion.animateTo(0f, when (p.motion) {
                MotionStyle.MINIMAL -> tween(160, easing = FastOutLinearInEasing)
                MotionStyle.BALANCED -> spring(dampingRatio = .9f, stiffness = 360f)
                MotionStyle.EXPRESSIVE -> spring(dampingRatio = .7f, stiffness = 250f)
            })
            kotlinx.coroutines.delay(260)
        }
    }
    val grow = demoMotion.value

    Canvas(modifier) {
        val e = expand().coerceIn(0f, 1f)
        val w = size.width; val ht = size.height
        val r = CornerRadius(min(42.dp.toPx(), w * .17f) * (1 - e))
        for (i in 3 downTo 1) drawRoundRect(Color.Black.copy(.12f * (1 - e)), Offset(-i * 4f, 8.dp.toPx() - i * 4f),
            Size(w + i * 8f, ht + i * 8f), r)
        val screen = Path().apply { addRoundRect(RoundRect(0f, 0f, w, ht, r)) }
        clipPath(screen) {
            drawRect(c.wall)
            fun aura(color: Color, x: Float, y: Float) = drawRect(Brush.radialGradient(listOf(color, Color.Transparent), Offset(w * x, ht * y), w))
            aura(c.a.copy(if (c.dark) .22f else .14f), .15f, .12f)
            aura(if (c.dark) Color.Black.copy(.5f) else Tokens.WarmPearl, .9f, .95f)
            fun pill(x: Float, y: Float, len: Float, color: Color) =
                drawRoundRect(color, Offset(x, y), Size(len, w * .022f), CornerRadius(w * .02f))
            fun glass(f: Rect, scale: Float = 1f) {
                if (f.width <= .02f || f.height <= .02f) return
                val o = Offset(w * f.left, ht * f.top); val s = Size(w * f.width * scale, ht * f.height * scale)
                val cr = CornerRadius(min(24.dp.toPx(), w * .09f))
                drawRoundRect(c.glass, o, s, cr)
                drawRoundRect(Brush.linearGradient(listOf(Color.White.copy(.18f), Color.White.copy(.02f)), o, o + Offset(s.width, s.height)),
                    o, s, cr, style = Stroke(1.dp.toPx()))
                val pad = s.width * .1f
                pill(o.x + pad, o.y + s.height * .25f, s.width * .18f, c.text.copy(.35f))
                pill(o.x + pad, o.y + s.height * .48f, s.width * .45f, c.text.copy(.8f))
                pill(o.x + pad, o.y + s.height * .72f, s.width * .28f, c.a)
                drawCircle(Brush.radialGradient(listOf(c.b, c.b.copy(0f)), o + Offset(s.width * .8f, s.height * .4f), w * .08f),
                    w * .08f, o + Offset(s.width * .8f, s.height * .4f))
            }
            pill(w * .09f, ht * .075f, w * .3f, c.text)
            glass(main); glass(second); glass(third)
            fun icons(y: Float, alpha: Float) {
                if (alpha <= .02f) return
                val d = w * .15f
                repeat(4) { i -> translate(w * (.08f + .23f * i), ht * y) {
                    val outline = iconShape(p.icons, i).createOutline(Size(d, d), layoutDirection, this)
                    drawOutline(outline, Brush.linearGradient(listOf(if (i % 2 == 0) c.a else c.b, c.a), Offset.Zero, Offset(d, d)), alpha.coerceIn(0f, 1f))
                    drawOutline(outline, Color.White.copy(.18f * alpha.coerceIn(0f, 1f)), style = Stroke(1.dp.toPx()))
                } }
            }
            icons(.55f, rows); icons(.66f, rows); icons(.85f, 1f)
            if (demo) {
                // One widget expands in the empty lower half; geometry is scaled to display pixels.
                val left = w * (.08f + .035f * grow)
                val top = ht * (.69f - .025f * grow)
                val ww = w * (.34f + .5f * grow)
                val hh = ht * (.075f + .045f * grow)
                val rr = CornerRadius(min(20.dp.toPx(), w * .075f))
                drawRoundRect(c.glass.copy(alpha = if (c.dark) .96f else .88f), Offset(left, top), Size(ww, hh), rr)
                drawRoundRect(Brush.linearGradient(listOf(Color.White.copy(.24f), Color.White.copy(.025f)), Offset(left, top), Offset(left + ww, top + hh)),
                    Offset(left, top), Size(ww, hh), rr, style = Stroke(1.dp.toPx()))
                val lineY = top + hh * .38f
                drawRoundRect(c.text.copy(.42f), Offset(left + ww * .09f, lineY), Size(ww * .28f, 3.dp.toPx()), CornerRadius(8f))
                drawRoundRect(c.a, Offset(left + ww * .09f, lineY + hh * .25f), Size(ww * (.2f + .18f * grow), 3.dp.toPx()), CornerRadius(8f))
                val light = Offset(left + ww * .84f, top + hh * .38f)
                drawCircle(Brush.radialGradient(listOf(c.b.copy(.8f), c.b.copy(0f)), light, w * .07f), w * .07f, light)
            }
            drawCircle(Color.Black, min(3.dp.toPx(), w * .03f), Offset(w / 2, ht * .028f), alpha = 1 - e)
            drawRoundRect(c.text.copy(.55f * (1 - e)), Offset(w / 2 - w * .1f, ht * .968f), Size(w * .2f, min(3.dp.toPx(), w * .02f)), CornerRadius(8f))
        }
        val out = e * 14.dp.toPx()
        drawRoundRect(Brush.linearGradient(listOf(Tokens.Titanium, Tokens.Graphite, Tokens.Anthracite), Offset.Zero, Offset(w, ht)),
            Offset(-out, -out), Size(w + out * 2, ht + out * 2), r, style = Stroke(min(2.5.dp.toPx(), w * .04f)), alpha = 1 - e)
    }
}
