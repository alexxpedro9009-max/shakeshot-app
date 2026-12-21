package com.shakeshot.app

import android.content.Context
import android.media.AudioManager

object AudioVolumeManager {
    fun setVolumes(context: Context, mediaVol: Float, ringVol: Float) {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val maxMedia = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        val maxRing = am.getStreamMaxVolume(AudioManager.STREAM_RING)
        am.setStreamVolume(AudioManager.STREAM_MUSIC, (mediaVol * maxMedia).toInt(), 0)
        am.setStreamVolume(AudioManager.STREAM_RING, (ringVol * maxRing).toInt(), 0)
    }

    fun getCurrentVolumes(context: Context): Pair<Int, Int> {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        return Pair(
            am.getStreamVolume(AudioManager.STREAM_MUSIC),
            am.getStreamVolume(AudioManager.STREAM_RING)
        )
    }
}
