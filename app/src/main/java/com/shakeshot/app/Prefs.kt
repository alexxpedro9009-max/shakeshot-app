package com.shakeshot.app

import android.content.Context
import android.content.SharedPreferences

object Prefs {
    private const val NAME = "shake_prefs"
    const val KEY_ENABLED = "enabled"
    const val KEY_LEVEL = "level"
    const val DEFAULT_LEVEL = 5
    const val KEY_PRESET_ENABLED = "preset_enabled"
    const val KEY_MEDIA_VOL = "media_vol"
    const val KEY_RING_VOL = "ring_vol"
    const val KEY_DUR_MIN = "dur_min"
    const val KEY_ORIG_MEDIA = "orig_media"
    const val KEY_ORIG_RING = "orig_ring"
    const val KEY_EXPIRY_TS = "expiry_ts"

    fun get(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(NAME, Context.MODE_PRIVATE)

    fun enabled(p: SharedPreferences) = p.getBoolean(KEY_ENABLED, false)
    fun level(p: SharedPreferences) = p.getInt(KEY_LEVEL, DEFAULT_LEVEL).coerceIn(1, 10)
}
