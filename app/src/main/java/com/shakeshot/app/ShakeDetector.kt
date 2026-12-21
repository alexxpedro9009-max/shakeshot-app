package com.shakeshot.app

import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.Sensor
import android.hardware.SensorManager
import kotlin.math.sqrt

class ShakeDetector(private val onShake: () -> Unit) : SensorEventListener {

    @Volatile private var thresholdG = thresholdFor(Prefs.DEFAULT_LEVEL)
    private val gravity = FloatArray(3)
    private var gravityReady = false
    private val spikes = ArrayDeque<Long>()
    private var lastSpikeMs = 0L
    private var lastTriggerMs = 0L

    fun setLevel(level: Int) {
        thresholdG = thresholdFor(level)
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type != Sensor.TYPE_ACCELEROMETER) return
        val v = event.values
        if (!gravityReady) {
            gravity[0] = v[0]; gravity[1] = v[1]; gravity[2] = v[2]
            gravityReady = true
            return
        }
        val alpha = 0.8f
        for (i in 0..2) gravity[i] = alpha * gravity[i] + (1 - alpha) * v[i]
        val lx = v[0] - gravity[0]
        val ly = v[1] - gravity[1]
        val lz = v[2] - gravity[2]
        val g = sqrt(lx * lx + ly * ly + lz * lz) / SensorManager.GRAVITY_EARTH
        if (g < thresholdG) return

        val now = event.timestamp / 1_000_000L
        val gap = spikeGapFor(thresholdG)
        if (now - lastSpikeMs < gap) return
        lastSpikeMs = now
        spikes.addLast(now)
        while (spikes.isNotEmpty() && now - spikes.first() > 1000) spikes.removeFirst()

        val required = if (thresholdG < 1.2) 2 else 3
        if (spikes.size >= required && now - lastTriggerMs > 2000) {
            lastTriggerMs = now
            spikes.clear()
            onShake()
        }
    }

    private fun spikeGapFor(thresholdG: Float): Long {
        return if (thresholdG < 1.5) 80L else 120L
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    companion object {
        fun thresholdFor(level: Int): Float {
            val l = level.coerceIn(1, 10)
            return 3.0f - (l - 1) * 0.211f
        }
    }
}
