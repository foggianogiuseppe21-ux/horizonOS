package com.horizonos.launcher
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.translate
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
    IconStyle.ORIGINAL -> listOf(CircleShape, RoundedCornerShape(12), Squircle, CutCornerShape(24))[index % 4]
}

/** Miniature Home Screen reflecting the current choices. */
@Composable
fun HomePreview(p: Prefs, modifier: Modifier) {
    val c = palette(p)
    val shape = RoundedCornerShape(18.dp)
    Box(modifier.aspectRatio(.52f, matchHeightConstraintsFirst = true).clip(shape).background(c.bg)
        .border(1.dp, c.text.copy(.2f), shape)) {
        Crossfade(p.home to p.icons, animationSpec = p.motion.spec(), label = "layout") { (home, icons) ->
            Canvas(Modifier.fillMaxSize()) {
                val w = size.width; val h = size.height; val d = w * .15f
                fun box(x: Float, y: Float, bw: Float, bh: Float, color: Color) =
                    drawRoundRect(color, Offset(w * x, h * y), Size(w * bw, h * bh), CornerRadius(w * .08f))
                fun row(y: Float) = repeat(4) { i ->
                    translate(w * (.08f + .23f * i), h * y) {
                        drawOutline(iconShape(icons, i).createOutline(Size(d, d), layoutDirection, this),
                            if (i % 2 == 0) c.a else c.b)
                    }
                }
                box(.08f, .09f, .5f, .045f, c.text)
                box(.08f, .15f, .32f, .018f, c.text.copy(.45f))
                if (home == HomeStyle.BALANCED) { box(.08f, .24f, .84f, .2f, c.a.copy(.3f)); row(.52f); row(.66f) }
                if (home == HomeStyle.WIDGETS) {
                    box(.08f, .23f, .84f, .24f, c.a.copy(.35f)); box(.08f, .5f, .4f, .2f, c.b.copy(.35f))
                    box(.52f, .5f, .4f, .2f, c.surface)
                }
                row(.85f)
            }
        }
    }
}
