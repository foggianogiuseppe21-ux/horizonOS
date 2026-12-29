package com.horizonos.launcher

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

val Blue = Color(0xFF1E6FE6)
val Orange = Color(0xFFF5861F)

data class Palette(val dark: Boolean, val bg: Color, val surface: Color, val text: Color, val a: Color, val b: Color)

fun <T> MotionStyle.spec(): FiniteAnimationSpec<T> = when (this) {
    MotionStyle.EXPRESSIVE -> spring(dampingRatio = 0.72f, stiffness = 250f)
    MotionStyle.BALANCED -> spring(dampingRatio = 0.92f, stiffness = 380f)
    MotionStyle.MINIMAL -> tween(140)
}

@Composable
fun palette(p: Prefs): Palette {
    val dark = when (p.appearance) {
        Appearance.LIGHT -> false
        Appearance.DARK -> true
        Appearance.AUTOMATIC -> isSystemInDarkTheme()
    }
    val context = LocalContext.current
    val (a, b) = when {
        p.accent == Accent.MONOCHROME ->
            if (dark) Color(0xFFE8E8E8) to Color(0xFF9A9A9E) else Color(0xFF1C1C1E) to Color(0xFF636366)
        p.accent == Accent.DYNAMIC && Build.VERSION.SDK_INT >= 31 -> {
            val scheme = if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            scheme.primary to scheme.tertiary
        }
        else -> Blue to Orange
    }
    @Composable fun anim(color: Color) = animateColorAsState(color, p.motion.spec(), label = "color").value
    return Palette(
        dark,
        anim(if (dark) Color.Black else Color(0xFFF5F7FC)),
        anim(if (dark) Color(0xFF151923) else Color.White),
        anim(if (dark) Color(0xFFF2F2F5) else Color(0xFF101218)),
        anim(a),
        anim(b)
    )
}
