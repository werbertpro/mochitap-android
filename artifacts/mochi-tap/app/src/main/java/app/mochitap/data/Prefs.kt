package app.mochitap.data

import android.content.Context

enum class Skin { WHITE, GRAY, NIGHT, CALICO }

enum class Rest { IDLE, SLEEP }

data class CatSettings(
    val scale: Float = 1f,
    val speed: Float = 1f,
    val alpha: Float = 1f,
    val effects: Boolean = true,
    val rest: Rest = Rest.IDLE,
    val touch: Boolean = true,
    val skin: Skin = Skin.WHITE,
    val x: Int = 80,
    val y: Int = 220,
)

class Prefs(context: Context) {
    private val sp = context.applicationContext.getSharedPreferences("mochi", Context.MODE_PRIVATE)

    fun load(): CatSettings = CatSettings(
        scale = sp.getFloat("scale", 1f),
        speed = sp.getFloat("speed", 1f),
        alpha = sp.getFloat("alpha", 1f),
        effects = sp.getBoolean("effects", true),
        rest = runCatching { Rest.valueOf(sp.getString("rest", "IDLE")!!) }.getOrDefault(Rest.IDLE),
        touch = sp.getBoolean("touch", true),
        skin = runCatching { Skin.valueOf(sp.getString("skin", "WHITE")!!) }.getOrDefault(Skin.WHITE),
        x = sp.getInt("x", 80),
        y = sp.getInt("y", 220),
    )

    fun save(s: CatSettings) {
        sp.edit()
            .putFloat("scale", s.scale)
            .putFloat("speed", s.speed)
            .putFloat("alpha", s.alpha)
            .putBoolean("effects", s.effects)
            .putString("rest", s.rest.name)
            .putBoolean("touch", s.touch)
            .putString("skin", s.skin.name)
            .putInt("x", s.x)
            .putInt("y", s.y)
            .apply()
    }
}
