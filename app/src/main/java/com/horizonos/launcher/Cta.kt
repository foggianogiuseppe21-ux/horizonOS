package com.horizonos.launcher
import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*

@Composable
fun Cta(text: String, a: Color, b: Color, modifier: Modifier = Modifier, strong: Boolean = false, enabled: Boolean = true, onClick: () -> Unit) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val press by animateFloatAsState(if (pressed) 1f else 0f, label = "press")
    val view = LocalView.current
    Box(modifier.fillMaxWidth().height(56.dp).graphicsLayer { scaleX = 1f - .03f * press; scaleY = scaleX }
        .drawBehind {
            for (i in 1..4) {
                val s = i * 4.dp.toPx()
                drawRoundRect(lerp(a, b, .5f).copy((if (strong) .08f else .045f) * (1 - .4f * press)), Offset(-s, -s),
                    Size(size.width + s * 2, size.height + s * 2), CornerRadius(22.dp.toPx() + s))
            }
        }
        .clip(RoundedCornerShape(22.dp))
        .background(Brush.horizontalGradient(listOf(a.copy(.96f), lerp(a, b, .42f), b.copy(.96f))))
        .background(Brush.verticalGradient(listOf(Color.White.copy(.16f), Color.Transparent, Color.Black.copy(.14f))))
        .drawBehind {
            drawRoundRect(Color.White.copy(.34f - .12f * press), cornerRadius = CornerRadius(22.dp.toPx()),
                style = androidx.compose.ui.graphics.drawscope.Stroke(1.dp.toPx()))
            drawRoundRect(Color.Black.copy(.10f * press), cornerRadius = CornerRadius(22.dp.toPx()))
        }
        .background(Color.Black.copy(.10f * press))
        .clickable(source, null, enabled = enabled) { view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY); onClick() },
        Alignment.Center) {
        Text(text, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = if (a.luminance() > .4f) Color.Black else Color.White)
    }
}
