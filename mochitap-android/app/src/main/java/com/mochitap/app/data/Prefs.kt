package com.mochitap.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.store by preferencesDataStore(name = "mochitap")

enum class CatSkin { BRANCO, CINZA, CALICO, NOITE }

data class CatSettings(
    val size: Float = 1f,
    val speed: Float = 1f,
    val alpha: Float = 1f,
    val effects: Boolean = true,
    val restSleep: Boolean = false,
    val touchReact: Boolean = true,
    val skin: CatSkin = CatSkin.BRANCO,
    val posX: Int = 48,
    val posY: Int = 180,
)

object Prefs {
    private lateinit var app: Context

    private val sizeKey = floatPreferencesKey("size")
    private val speedKey = floatPreferencesKey("speed")
    private val alphaKey = floatPreferencesKey("alpha")
    private val effectsKey = booleanPreferencesKey("effects")
    private val restKey = booleanPreferencesKey("rest_sleep")
    private val touchKey = booleanPreferencesKey("touch")
    private val skinKey = stringPreferencesKey("skin")
    private val xKey = intPreferencesKey("x")
    private val yKey = intPreferencesKey("y")

    fun bind(context: Context) {
        app = context.applicationContext
    }

    fun settings(): Flow<CatSettings> = app.store.data.map { p ->
        CatSettings(
            size = p[sizeKey] ?: 1f,
            speed = p[speedKey] ?: 1f,
            alpha = p[alphaKey] ?: 1f,
            effects = p[effectsKey] ?: true,
            restSleep = p[restKey] ?: false,
            touchReact = p[touchKey] ?: true,
            skin = runCatching { CatSkin.valueOf(p[skinKey] ?: "BRANCO") }.getOrDefault(CatSkin.BRANCO),
            posX = p[xKey] ?: 48,
            posY = p[yKey] ?: 180,
        )
    }

    suspend fun update(block: (CatSettings) -> CatSettings) {
        app.store.edit { p ->
            val current = CatSettings(
                size = p[sizeKey] ?: 1f,
                speed = p[speedKey] ?: 1f,
                alpha = p[alphaKey] ?: 1f,
                effects = p[effectsKey] ?: true,
                restSleep = p[restKey] ?: false,
                touchReact = p[touchKey] ?: true,
                skin = runCatching { CatSkin.valueOf(p[skinKey] ?: "BRANCO") }.getOrDefault(CatSkin.BRANCO),
                posX = p[xKey] ?: 48,
                posY = p[yKey] ?: 180,
            )
            val next = block(current)
            p[sizeKey] = next.size
            p[speedKey] = next.speed
            p[alphaKey] = next.alpha
            p[effectsKey] = next.effects
            p[restKey] = next.restSleep
            p[touchKey] = next.touchReact
            p[skinKey] = next.skin.name
            p[xKey] = next.posX
            p[yKey] = next.posY
        }
    }
}
