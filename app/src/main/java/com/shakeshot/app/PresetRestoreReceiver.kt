package com.shakeshot.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class PresetRestoreReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            "com.shakeshot.app.RESTORE_PRESET" -> {
                val p = Prefs.get(context)
                if (System.currentTimeMillis() < p.getLong(Prefs.KEY_EXPIRY_TS, 0)) {
                    val origMedia = p.getInt(Prefs.KEY_ORIG_MEDIA, 50)
                    val origRing = p.getInt(Prefs.KEY_ORIG_RING, 50)
                    AudioVolumeManager.setVolumes(context, origMedia / 100f, origRing / 100f)
                    p.edit().putBoolean(Prefs.KEY_PRESET_ENABLED, false).apply()
                }
            }
            "com.shakeshot.app.WIDGET_ACTION_APPLY" -> {
                val p = Prefs.get(context)
                PresetManager.saveAndApply(
                    context,
                    p.getInt(Prefs.KEY_MEDIA_VOL, 50),
                    p.getInt(Prefs.KEY_RING_VOL, 50),
                    p.getInt(Prefs.KEY_DUR_MIN, 8)
                )
            }
        }
    }
}
