package com.shakeshot.app

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build

object PresetManager {
    fun saveAndApply(context: Context, mediaVol: Int, ringVol: Int, durationHours: Int) {
        val p = Prefs.get(context)
        if (!p.getBoolean(Prefs.KEY_PRESET_ENABLED, false)) {
            val current = AudioVolumeManager.getCurrentVolumes(context)
            p.edit()
                .putInt(Prefs.KEY_ORIG_MEDIA, current.first)
                .putInt(Prefs.KEY_ORIG_RING, current.second)
                .apply()
        }
        AudioVolumeManager.setVolumes(context, mediaVol / 100f, ringVol / 100f)
        p.edit().putBoolean(Prefs.KEY_PRESET_ENABLED, true).apply()
        val expiry = System.currentTimeMillis() + (durationHours * 3600 * 1000L)
        p.edit().putLong(Prefs.KEY_EXPIRY_TS, expiry).apply()
        scheduleRestore(context, expiry)
    }

    fun cancel(context: Context) {
        val p = Prefs.get(context)
        if (!p.getBoolean(Prefs.KEY_PRESET_ENABLED, false)) return
        val origMedia = p.getInt(Prefs.KEY_ORIG_MEDIA, 50)
        val origRing = p.getInt(Prefs.KEY_ORIG_RING, 50)
        AudioVolumeManager.setVolumes(context, origMedia / 100f, origRing / 100f)
        p.edit().putBoolean(Prefs.KEY_PRESET_ENABLED, false).apply()
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, PresetRestoreReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        am.cancel(pi)
    }

    private fun scheduleRestore(context: Context, triggerTime: Long) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, PresetRestoreReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pi)
    }
}
