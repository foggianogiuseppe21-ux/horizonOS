package com.horizonos.launcher
import android.os.Bundle
import androidx.activity.*
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.*
import androidx.core.view.WindowCompat

private enum class Screen { WELCOME, SETUP, HOME }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val store = PrefsStore(this)
        setContent {
            var prefs by remember { mutableStateOf(store.load()) }
            var done by remember { mutableStateOf(store.done) }
            var step by rememberSaveable { mutableIntStateOf(-1) }
            var played by rememberSaveable { mutableStateOf(false) }
            val screen = if (done) Screen.HOME else if (step < 0) Screen.WELCOME else Screen.SETUP
            val light = screen != Screen.WELCOME && !palette(prefs).dark
            val view = LocalView.current
            SideEffect { WindowCompat.getInsetsController(window, view).run {
                isAppearanceLightStatusBars = light; isAppearanceLightNavigationBars = light } }
            val m = prefs.motion
            Box(Modifier.fillMaxSize().background(palette(prefs).bg)) {
                AnimatedContent(screen, transitionSpec = {
                    val entering = targetState == Screen.HOME
                    (fadeIn(m.spec()) + scaleIn(m.spec(), initialScale = if (entering) .85f else .97f))
                        .togetherWith(fadeOut(m.spec()) + scaleOut(m.spec(), targetScale = if (entering) 1.25f else 1f))
                }, label = "screen") { s ->
                    when (s) {
                        Screen.WELCOME -> Welcome(played, { played = true }) { step = 0 }
                        Screen.SETUP -> Setup(prefs, step.coerceIn(0, 5), { prefs = it; store.save(it) },
                            { step = it.coerceAtMost(5) }) { store.save(prefs); store.done = true; done = true }
                        Screen.HOME -> Landing(prefs) { store.done = false; step = 0; done = false }
                    }
                }
            }
        }
    }
}

/** Temporary. Phase 2 replaces this with the real Home Screen. */
@Composable
private fun Landing(p: Prefs, onReset: () -> Unit) {
    val c = palette(p)
    Column(Modifier.fillMaxSize().background(c.bg).safeDrawingPadding().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Setup complete", color = c.text, fontSize = 24.sp)
        HomePreview(p, Modifier.weight(1f).padding(vertical = 20.dp))
        OutlinedButton(onReset) { Text("Run setup again", color = c.text) }
    }
}
