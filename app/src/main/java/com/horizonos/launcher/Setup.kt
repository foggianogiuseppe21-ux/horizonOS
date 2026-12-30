package com.horizonos.launcher
import android.view.HapticFeedbackConstants
import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.*
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import kotlinx.coroutines.launch
import kotlin.math.*

private val titles = listOf(
    "What's your preferred appearance?" to "Automatic follows your device.",
    "Choose your accent colors" to "Light, buttons and widgets follow your choice.",
    "How do you want your Home Screen?" to "Pick how much you want to see at a glance.",
    "Choose your icon style" to "Original keeps each app's own shape.",
    "How should HORIZON OS feel?" to "Preview how your widgets respond.",
    "Your HORIZON is ready." to "Your experience. Your rules. Your horizon.")

private data class Choice(val option: Option, val result: Prefs)

private fun choices(step: Int, p: Prefs) = when (step) {
    0 -> Appearance.entries.map { Choice(it, p.copy(appearance = it)) }
    1 -> Accent.entries.map { Choice(it, p.copy(accent = it)) }
    2 -> HomeStyle.entries.map { Choice(it, p.copy(home = it)) }
    3 -> IconStyle.entries.map { Choice(it, p.copy(icons = it)) }
    else -> MotionStyle.entries.map { Choice(it, p.copy(motion = it)) }
}

private fun skipped(step: Int, p: Prefs) = Prefs().let { d -> when (step) {
    0 -> p.copy(appearance = d.appearance); 1 -> p.copy(accent = d.accent); 2 -> p.copy(home = d.home)
    3 -> p.copy(icons = d.icons); else -> p.copy(motion = d.motion)
} }

@Composable
fun Setup(p: Prefs, step: Int, onPrefs: (Prefs) -> Unit, onStep: (Int) -> Unit, onFinish: () -> Unit) {
    val c = palette(p)
    var editing by rememberSaveable { mutableStateOf(false) }
    var slot by remember { mutableStateOf(Rect.Zero) }
    var finishing by remember { mutableStateOf(false) }
    val expand = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val view = LocalView.current
    fun back() { if (!finishing) { if (editing) { editing = false; onStep(5) } else onStep(step - 1) } }
    fun next() { if (editing) { editing = false; onStep(5) } else onStep(step + 1) }
    BackHandler { back() }
    val progress by animateFloatAsState((step + 1) / 6f, p.motion.spec(), label = "progress")
    val breath = rememberInfiniteTransition(label = "aura").animateFloat(.96f, 1.04f,
        infiniteRepeatable(tween(2500, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "breath")
    fun AnimatedContentTransitionScope<Int>.slide(into: Int, out: Int): ContentTransform {
        val dir = if (targetState > initialState) 1 else -1
        val motion = spring<IntOffset>(dampingRatio = .88f, stiffness = 300f)
        val alphaMotion = spring<Float>(dampingRatio = 1f, stiffness = 260f)
        return (fadeIn(alphaMotion) + slideInHorizontally(motion) { dir * it / 28 })
            .togetherWith(fadeOut(tween(130)) + slideOutHorizontally(motion) { -dir * it / 36 })
    }
    Box(Modifier.fillMaxSize().background(Tokens.Black).drawBehind {
        fun glow(color: Color, x: Float, y: Float) {
            val at = Offset(size.width * x, size.height * y); val r = size.width * .78f * breath.value
            drawCircle(Brush.radialGradient(listOf(color.copy(.16f * breath.value * (1 - expand.value)), Color.Transparent), at, r), r, at)
        }
        glow(c.a, .1f, .28f); glow(c.b, .92f, .62f)
    }) {
        Column(Modifier.fillMaxSize().graphicsLayer { alpha = 1f - min(1f, expand.value * 2) }
            .safeDrawingPadding().padding(horizontal = 20.dp, vertical = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton({ back() }) { Text("Back", color = Color.White) }
                Box(Modifier.weight(1f).padding(horizontal = 12.dp).height(4.dp).clip(CircleShape).background(Color.White.copy(.12f))) {
                    Box(Modifier.fillMaxHeight().fillMaxWidth(progress.coerceIn(0f, 1f)).background(Brush.horizontalGradient(listOf(c.a, c.b))))
                }
                TextButton({ onPrefs(skipped(step, p)); next() }, enabled = step < 5) {
                    Text("Skip", color = Color.White.copy(if (step < 5) 1f else 0f))
                }
            }
            AnimatedContent(step, transitionSpec = { slide(250, 170) }, label = "title") { s ->
                Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                    Text(titles[s].first, color = Color.White, fontSize = 30.sp, lineHeight = 35.sp, fontWeight = FontWeight.SemiBold)
                    Text(titles[s].second, color = Color.White.copy(.65f), fontSize = 14.sp, modifier = Modifier.padding(top = 6.dp))
                }
            }
            Box(Modifier.weight(1f).fillMaxWidth().padding(vertical = 8.dp).onGloballyPositioned { slot = it.boundsInRoot() })
            AnimatedContent(step, Modifier.padding(vertical = 14.dp), { slide(250, 150) }, label = "options") { s ->
                if (s < 5) Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(10.dp)) {
                    choices(s, p).forEach { OptionCard(it, p, s, c, Modifier.weight(1f)) {
                        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK); onPrefs(it.result) } }
                } else Column {
                    listOf("Appearance" to p.appearance.label, "Accent Colors" to p.accent.label, "Home Screen" to p.home.label,
                        "Icon Style" to p.icons.label, "Animation" to p.motion.label).forEachIndexed { i, (name, value) ->
                        Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable {
                            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK); editing = true; onStep(i)
                        }, verticalAlignment = Alignment.CenterVertically) {
                            Text(name, Modifier.weight(1f), color = Color.White.copy(.65f))
                            Text("$value  ›", color = Color.White, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
            Cta(if (step == 5) "ENTER HORIZON" else if (editing) "Done" else "Continue", c.a, c.b,
                strong = step == 5, enabled = !finishing) {
                if (step < 5) next() else {
                    finishing = true
                    scope.launch { expand.animateTo(1f, tween(750, easing = FastOutSlowInEasing)); onFinish() }
                }
            }
        }
        if (slot != Rect.Zero) PhonePreview(p, Modifier.layout { m, cons ->
            val w = min(slot.height * .48f, slot.width)
            val from = Rect(Offset(slot.center.x - w / 2, slot.top), Size(w, slot.height))
            val r = lerp(from, Rect(0f, 0f, cons.maxWidth.toFloat(), cons.maxHeight.toFloat()), expand.value)
            val placeable = m.measure(Constraints.fixed(r.width.roundToInt().coerceAtLeast(0), r.height.roundToInt().coerceAtLeast(0)))
            layout(cons.maxWidth, cons.maxHeight) { placeable.place(r.left.roundToInt(), r.top.roundToInt()) }
        }, { expand.value }, demo = step == 4 && !finishing)
    }
}

@Composable
private fun MotionGlyph(style: MotionStyle, c: Palette) {
    val movement = remember { Animatable(0f) }
    LaunchedEffect(style) {
        movement.snapTo(0f)
        while (true) {
            movement.animateTo(1f, when (style) {
                MotionStyle.MINIMAL -> tween(190, easing = LinearOutSlowInEasing)
                MotionStyle.BALANCED -> spring(dampingRatio = .88f, stiffness = 340f)
                MotionStyle.EXPRESSIVE -> spring(dampingRatio = .58f, stiffness = 190f)
            })
            kotlinx.coroutines.delay(280)
            movement.animateTo(0f, when (style) {
                MotionStyle.MINIMAL -> tween(170, easing = FastOutLinearInEasing)
                MotionStyle.BALANCED -> spring(dampingRatio = .92f, stiffness = 380f)
                MotionStyle.EXPRESSIVE -> spring(dampingRatio = .72f, stiffness = 240f)
            })
            kotlinx.coroutines.delay(220)
        }
    }
    val t = movement.value
    Canvas(Modifier.size(46.dp, 42.dp)) {
        val cardW = size.width * (.34f + .56f * t)
        val cardH = size.height * (.34f + .32f * t)
        val left = (size.width - cardW) * .5f
        val top = (size.height - cardH) * .5f
        val radius = CornerRadius(7.dp.toPx())
        drawRoundRect(Color.White.copy(.08f), Offset(left, top), Size(cardW, cardH), radius)
        drawRoundRect(Brush.linearGradient(listOf(c.a.copy(.9f), c.b.copy(.72f)), Offset(left, top), Offset(left + cardW, top + cardH)),
            Offset(left, top), Size(cardW, cardH), radius, style = Stroke(1.2.dp.toPx()))
        drawRoundRect(Color.White.copy(.68f), Offset(left + cardW * .14f, top + cardH * .32f),
            Size(cardW * (.25f + .28f * t), 2.dp.toPx()), CornerRadius(4.dp.toPx()))
        drawCircle(c.b.copy(.9f), 3.dp.toPx(), Offset(left + cardW * (.78f - .12f * t), top + cardH * .68f))
    }
}

@Composable
private fun OptionCard(choice: Choice, p: Prefs, step: Int, c: Palette, modifier: Modifier, onClick: () -> Unit) {
    val selected = choice.result == p
    val v by animateFloatAsState(if (selected) 1f else 0f, spring(dampingRatio = .82f, stiffness = 390f), label = "selected")
    val scale by animateFloatAsState(if (selected) 1.025f else 1f, spring(dampingRatio = .86f, stiffness = 420f), label = "scale")
    val shape = RoundedCornerShape(22.dp)
    Column(
        modifier
            .shadow((9f + 15f * v).dp, shape, clip = false, ambientColor = c.a.copy(.24f), spotColor = c.a.copy(.30f))
            .graphicsLayer { scaleX = scale; scaleY = scale; compositingStrategy = CompositingStrategy.Offscreen }
            .clip(shape)
            // Layered optical material: cool tinted glass, a broad soft reflection and a darker lower edge.
            .background(Brush.linearGradient(listOf(
                Color(0xFFB9D9FF).copy(.23f + .07f * v),
                Color(0xFF526F9B).copy(.13f + .04f * v),
                Color(0xFF10284B).copy(.24f + .08f * v)
            )))
            .background(Brush.verticalGradient(listOf(
                Color.White.copy(.19f + .07f * v),
                Color.White.copy(.035f),
                Color(0xFF061326).copy(.24f)
            )))
            .drawBehind {
                val r = CornerRadius(22.dp.toPx())
                // Outer luminous rim with a directional blue-to-warm reflection.
                drawRoundRect(
                    Brush.linearGradient(listOf(
                        Color.White.copy(.76f),
                        c.a.copy(.46f + .18f * v),
                        Color.White.copy(.16f),
                        c.b.copy(.42f * v)
                    ), Offset.Zero, Offset(size.width, size.height)),
                    cornerRadius = r,
                    style = Stroke(width = 1.15.dp.toPx())
                )
                // Inner hairline creates the impression of glass thickness.
                drawRoundRect(
                    Brush.verticalGradient(listOf(Color.White.copy(.30f), Color.Transparent, Color.Black.copy(.18f))),
                    topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
                    size = Size(size.width - 2.dp.toPx(), size.height - 2.dp.toPx()),
                    cornerRadius = CornerRadius(21.dp.toPx()),
                    style = Stroke(width = .65.dp.toPx())
                )
                // Broad top reflection; it fades before reaching the content.
                drawRoundRect(
                    Brush.horizontalGradient(listOf(Color.Transparent, Color.White.copy(.17f + .10f * v), c.a.copy(.10f * v), Color.Transparent)),
                    topLeft = Offset(size.width * .08f, 1.dp.toPx()),
                    size = Size(size.width * .84f, 5.dp.toPx()),
                    cornerRadius = CornerRadius(8.dp.toPx())
                )
                // A subtle lower refraction tint anchors the card in the dark scene.
                drawRoundRect(
                    Brush.horizontalGradient(listOf(Color.Transparent, c.a.copy(.10f + .10f * v), c.b.copy(.08f * v), Color.Transparent)),
                    topLeft = Offset(size.width * .12f, size.height - 2.dp.toPx()),
                    size = Size(size.width * .76f, 1.dp.toPx()),
                    cornerRadius = CornerRadius(2.dp.toPx())
                )
            }
            .selectable(selected, onClick = onClick)
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.height(64.dp).fillMaxWidth(), Alignment.Center) {
            val mini = Modifier.size(31.dp, 62.dp)
            @Composable fun shapeDot(i: Int, size: Dp) = Box(Modifier.size(size).clip(iconShape(choice.result.icons, i))
                .background(Brush.linearGradient(listOf(c.a, c.b))))
            when (step) {
                0 -> if (choice.option == Appearance.AUTOMATIC) Box {
                    PhonePreview(p.copy(appearance = Appearance.DARK), mini)
                    PhonePreview(p.copy(appearance = Appearance.LIGHT), mini.drawWithContent {
                        drawContext.canvas.save(); drawContext.canvas.clipRect(size.width / 2, -10f, size.width + 10f, size.height + 10f)
                        drawContent(); drawContext.canvas.restore()
                    })
                } else PhonePreview(choice.result, mini)
                1 -> palette(choice.result).let { Box(Modifier.size(40.dp).clip(CircleShape)
                    .background(Brush.linearGradient(listOf(it.a, it.b)))) }
                2 -> PhonePreview(choice.result, mini)
                3 -> if (choice.option == IconStyle.ORIGINAL) Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (row in 0..1) Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        shapeDot(row * 2, 20.dp); shapeDot(row * 2 + 1, 20.dp)
                    }
                } else shapeDot(0, 40.dp)
                else -> MotionGlyph(choice.option as MotionStyle, c)
            }
        }
        Text(choice.option.label, color = Color.White, fontSize = 12.sp, maxLines = 1,
            modifier = Modifier.padding(top = 8.dp))
    }
}
