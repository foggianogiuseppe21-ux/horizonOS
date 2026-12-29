package com.horizonos.launcher
import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

object Tokens {
    val Black = Color(0xFF000000); val DeepNavy = Color(0xFF070B19); val NavySurface = Color(0xFF101728)
    val Titanium = Color(0xFF3A3D45); val Graphite = Color(0xFF25272D); val Anthracite = Color(0xFF121316)
    val Pearl = Color(0xFFF2F4F8); val WarmPearl = Color(0xFFF7F5F0); val Silver = Color(0xFFC4CAD3)
    val Lavender = Color(0xFFA9A7F5); val Sky = Color(0xFF83B9E8)
}
val Blue = Color(0xFF2B6CB0)
val Orange = Color(0xFFDD6B20)

data class Palette(val dark: Boolean, val wall: Color, val glass: Color, val text: Color, val a: Color, val b: Color)

fun <T> MotionStyle.spec(): FiniteAnimationSpec<T> = when (this) {
    MotionStyle.MINIMAL -> spring(1f, 900f)
    MotionStyle.BALANCED -> spring(.88f, 420f)
    MotionStyle.EXPRESSIVE -> spring(.72f, 260f)
}

@Composable
fun palette(p: Prefs): Palette {
    val dark = p.appearance == Appearance.DARK || (p.appearance == Appearance.AUTOMATIC && isSystemInDarkTheme())
    val (a, b) = when (p.accent) {
        Accent.SIGNATURE -> Blue to Orange
        Accent.MONOCHROME -> Tokens.Silver to Tokens.Pearl
        Accent.DYNAMIC -> if (Build.VERSION.SDK_INT >= 31) {
            val context = LocalContext.current
            val scheme = if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            scheme.primary to scheme.tertiary
        } else Tokens.Lavender to Tokens.Sky
    }
    @Composable fun anim(c: Color) = animateColorAsState(c, tween(550), label = "color").value
    return Palette(dark, anim(if (dark) Tokens.DeepNavy else Tokens.Pearl),
        anim(Color.White.copy(if (dark) .06f else .42f)),
        anim(if (dark) Tokens.Pearl else Tokens.NavySurface), anim(a), anim(b))
}
