package com.horizonos.launcher
import android.content.Context

interface Option { val label: String }
enum class Appearance(override val label: String) : Option { LIGHT("Light"), DARK("Dark"), AUTOMATIC("Automatic") }
enum class Accent(override val label: String) : Option { SIGNATURE("Signature"), DYNAMIC("Dynamic"), MONOCHROME("Mono") }
enum class HomeStyle(override val label: String) : Option { MINIMAL("Minimal"), BALANCED("Balanced"), WIDGETS("Widgets") }
enum class IconStyle(override val label: String) : Option { SQUIRCLE("Squircle"), ROUNDED("Rounded"), CIRCLE("Circle"), ORIGINAL("Original") }
enum class MotionStyle(override val label: String) : Option { EXPRESSIVE("Expressive"), BALANCED("Balanced"), MINIMAL("Minimal") }

data class Prefs(
    val appearance: Appearance = Appearance.AUTOMATIC,
    val accent: Accent = Accent.SIGNATURE,
    val home: HomeStyle = HomeStyle.BALANCED,
    val icons: IconStyle = IconStyle.SQUIRCLE,
    val motion: MotionStyle = MotionStyle.BALANCED,
)

class PrefsStore(context: Context) {
    private val sp = context.getSharedPreferences("horizon", Context.MODE_PRIVATE)
    var done: Boolean
        get() = sp.getBoolean("done", false)
        set(v) { sp.edit().putBoolean("done", v).apply() }
    private inline fun <reified T : Enum<T>> read(key: String, def: T) =
        enumValues<T>().firstOrNull { it.name == sp.getString(key, null) } ?: def
    fun load() = Prefs().let { d -> Prefs(read("appearance", d.appearance), read("accent", d.accent),
        read("home", d.home), read("icons", d.icons), read("motion", d.motion)) }
    fun save(p: Prefs) = sp.edit().putString("appearance", p.appearance.name).putString("accent", p.accent.name)
        .putString("home", p.home.name).putString("icons", p.icons.name).putString("motion", p.motion.name).apply()
}
