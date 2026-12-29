package com.horizonos.launcher
import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*

private val titles = listOf(
    "What's your preferred appearance?" to "Automatic follows your device.",
    "Choose your accent colors" to "Dynamic uses wallpaper colors on Android 12 and later.",
    "How do you want your Home Screen?" to "Pick how much you want to see at a glance.",
    "Choose your icon style" to "Original keeps varied app shapes.",
    "How should HORIZON OS feel?" to "Tap one to feel its movement.",
    "Your HORIZON is ready." to "Tap any choice to change it.")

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
    BackHandler { onStep(step - 1) }
    val progress by animateFloatAsState((step + 1) / 6f, p.motion.spec(), label = "progress")
    fun AnimatedContentTransitionScope<Int>.slide(): ContentTransform {
        val dir = if (targetState > initialState) 1 else -1
        return (slideInHorizontally(p.motion.spec()) { dir * it / 3 } + fadeIn(p.motion.spec()))
            .togetherWith(slideOutHorizontally(p.motion.spec()) { -dir * it / 3 } + fadeOut(p.motion.spec()))
    }
    Column(Modifier.fillMaxSize().background(c.bg).safeDrawingPadding().padding(horizontal = 20.dp, vertical = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton({ onStep(step - 1) }) { Text("Back", color = c.text) }
            Box(Modifier.weight(1f).padding(horizontal = 12.dp).height(4.dp).clip(CircleShape).background(c.text.copy(.12f))) {
                Box(Modifier.fillMaxHeight().fillMaxWidth(progress.coerceIn(0f, 1f)).background(Brush.horizontalGradient(listOf(c.a, c.b))))
            }
            TextButton({ onPrefs(skipped(step, p)); onStep(step + 1) }, enabled = step < 5) {
                Text("Skip", color = c.text.copy(if (step < 5) 1f else 0f))
            }
        }
        AnimatedContent(step, transitionSpec = { slide() }, label = "title") { s ->
            Column(Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
                Text(titles[s].first, color = c.text, fontSize = 26.sp, lineHeight = 32.sp, fontWeight = FontWeight.SemiBold)
                Text(titles[s].second, color = c.text.copy(.65f), fontSize = 14.sp, modifier = Modifier.padding(top = 6.dp))
            }
        }
        Box(Modifier.weight(1f).fillMaxWidth(), Alignment.Center) { HomePreview(p, Modifier.fillMaxHeight()) }
        AnimatedContent(step, Modifier.padding(vertical = 16.dp), { slide() }, label = "options") { s ->
            if (s < 5) Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp)) {
                choices(s, p).forEach { OptionCard(it, p, s, c, Modifier.weight(1f)) { onPrefs(it.result) } }
            } else Column {
                listOf("Appearance" to p.appearance, "Accent colors" to p.accent, "Home Screen" to p.home,
                    "Icons" to p.icons, "Animation" to p.motion).forEachIndexed { i, (name, value: Option) ->
                    Row(Modifier.fillMaxWidth().clickable { onStep(i) }.padding(vertical = 8.dp), Arrangement.SpaceBetween) {
                        Text(name, color = c.text.copy(.65f)); Text(value.label, color = c.text, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(56.dp).clip(CircleShape).background(Brush.horizontalGradient(listOf(c.a, c.b)))
            .clickable { if (step < 5) onStep(step + 1) else onFinish() }, Alignment.Center) {
            Text(if (step < 5) "Continue" else "ENTER HORIZON", fontWeight = FontWeight.SemiBold,
                color = if (c.a.luminance() > .4f) Color.Black else Color.White)
        }
    }
}

@Composable
private fun OptionCard(choice: Choice, p: Prefs, step: Int, c: Palette, modifier: Modifier, onClick: () -> Unit) {
    val selected = choice.result == p
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) .95f else if (selected) 1.03f else 1f, p.motion.spec(), label = "scale")
    val on by animateFloatAsState(if (selected) 1f else 0f,
        ((choice.option as? MotionStyle) ?: p.motion).spec(), label = "selected")
    val v = on.coerceIn(0f, 1f)
    val shape = RoundedCornerShape(18.dp)
    Column(modifier.graphicsLayer { scaleX = scale; scaleY = scale }.clip(shape).background(c.surface)
        .background(c.a.copy(.16f * v)).border((1 + v).dp, lerp(c.text.copy(.12f), c.a, v), shape)
        .selectable(selected, source, null, onClick = onClick).padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.height(64.dp).fillMaxWidth(), Alignment.Center) {
            when (step) {
                1 -> palette(choice.result).let { Box(Modifier.size(40.dp).clip(CircleShape).background(Brush.linearGradient(listOf(it.a, it.b)))) }
                3 -> Box(Modifier.size(40.dp).clip(iconShape(choice.result.icons, 3)).background(c.a))
                4 -> Box(Modifier.size(18.dp).offset(y = (18 - 36 * on).dp).clip(CircleShape).background(c.b))
                else -> HomePreview(choice.result, Modifier.fillMaxHeight())
            }
        }
        Text(choice.option.label, color = c.text, fontSize = 12.sp, maxLines = 1, modifier = Modifier.padding(top = 8.dp))
    }
}
