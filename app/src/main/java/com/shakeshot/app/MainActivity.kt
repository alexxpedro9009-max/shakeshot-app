package com.shakeshot.app

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.WindowInsets
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var statusView: TextView
    private lateinit var toggle: Switch
    private lateinit var mediaSeekBar: SeekBar
    private lateinit var ringSeekBar: SeekBar
    private lateinit var durationSeekBar: SeekBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = Prefs.get(this)
        val d = resources.displayMetrics.density
        val pad = (20 * d).toInt()
        val gap = (14 * d).toInt()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }

        fun label(s: String, size: Float = 16f, bold: Boolean = false) = TextView(this).apply {
            text = s
            textSize = size
            gravity = Gravity.START
            if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
            setPadding(0, gap, 0, 0)
        }

        fun button(s: String, onClick: () -> Unit) = Button(this).apply {
            text = s
            setOnClickListener { onClick() }
        }

        root.addView(label("اسکرین‌شات با تکان دادن", 24f, true))
        root.addView(label("OnePlus 15 (Android 16)", 14f))

        statusView = label("", 15f)
        root.addView(statusView)

        toggle = Switch(this).apply {
            text = "فعال‌سازی تشخیص تکان"
            textSize = 17f
            isChecked = Prefs.enabled(prefs)
            setPadding(0, gap, 0, gap)
            setOnCheckedChangeListener { _, on ->
                prefs.edit().putBoolean(Prefs.KEY_ENABLED, on).apply()
                if (on) {
                    askNotificationPermission()
                    startForegroundService(Intent(this@MainActivity, ShakeService::class.java))
                    if (ShotAccessibilityService.instance == null) {
                        Toast.makeText(this@MainActivity, "سرویس را فعال کنید.", Toast.LENGTH_LONG).show()
                    }
                } else {
                    stopService(Intent(this@MainActivity, ShakeService::class.java))
                }
            }
        }
        root.addView(toggle)

        val levelText = label("", 15f)
        val seek = SeekBar(this).apply {
            max = 9
            progress = Prefs.level(prefs) - 1
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar, p: Int, fromUser: Boolean) {
                    levelText.text = "حساسیت: ${p + 1} از ۱۰"
                    if (fromUser) prefs.edit().putInt(Prefs.KEY_LEVEL, p + 1).apply()
                }
                override fun onStartTrackingTouch(sb: SeekBar) = Unit
                override fun onStopTrackingTouch(sb: SeekBar) = Unit
            })
        }
        levelText.text = "حساسیت: ${seek.progress + 1} از ۱۰"
        root.addView(levelText)
        root.addView(seek)

        root.addView(label("───────── تنظیمات صدا (Preset) ─────────", 18f, true))

        val mediaText = label("صدای Media", 15f)
        mediaSeekBar = SeekBar(this).apply {
            max = 100
            progress = prefs.getInt(Prefs.KEY_MEDIA_VOL, 50)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar, p: Int, fromUser: Boolean) {
                    mediaText.text = "Media: $p%"
                    if (fromUser) prefs.edit().putInt(Prefs.KEY_MEDIA_VOL, p).apply()
                }
                override fun onStartTrackingTouch(sb: SeekBar) = Unit
                override fun onStopTrackingTouch(sb: SeekBar) = Unit
            })
        }
        mediaText.text = "Media: ${mediaSeekBar.progress}%"
        root.addView(mediaText)
        root.addView(mediaSeekBar)

        val ringText = label("صدای Ring", 15f)
        ringSeekBar = SeekBar(this).apply {
            max = 100
            progress = prefs.getInt(Prefs.KEY_RING_VOL, 50)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar, p: Int, fromUser: Boolean) {
                    ringText.text = "Ring: $p%"
                    if (fromUser) prefs.edit().putInt(Prefs.KEY_RING_VOL, p).apply()
                }
                override fun onStartTrackingTouch(sb: SeekBar) = Unit
                override fun onStopTrackingTouch(sb: SeekBar) = Unit
            })
        }
        ringText.text = "Ring: ${ringSeekBar.progress}%"
        root.addView(ringText)
        root.addView(ringSeekBar)

        val durText = label("مدت زمان (ساعت)", 15f)
        durationSeekBar = SeekBar(this).apply {
            max = 24
            progress = prefs.getInt(Prefs.KEY_DUR_MIN, 8)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar, p: Int, fromUser: Boolean) {
                    durText.text = "زمان: $p ساعت"
                    if (fromUser) prefs.edit().putInt(Prefs.KEY_DUR_MIN, p).apply()
                }
                override fun onStartTrackingTouch(sb: SeekBar) = Unit
                override fun onStopTrackingTouch(sb: SeekBar) = Unit
            })
        }
        durText.text = "زمان: ${durationSeekBar.progress} ساعت"
        root.addView(durText)
        root.addView(durationSeekBar)

        root.addView(button("ذخیره و اعمال پری‌ست") {
            PresetManager.saveAndApply(
                this,
                mediaSeekBar.progress,
                ringSeekBar.progress,
                durationSeekBar.progress
            )
            Toast.makeText(this, "ذخیره شد", Toast.LENGTH_SHORT).show()
        })

        root.addView(button("باز کردن تنظیمات دسترسی‌پذیری") {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        })
        root.addView(button("اطلاعات برنامه") {
            startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
        })

        root.setOnApplyWindowInsetsListener { v, insets ->
            val b = insets.getInsets(WindowInsets.Type.systemBars())
            v.setPadding(pad + b.left, pad + b.top, pad + b.right, pad + b.bottom)
            insets
        }
        setContentView(ScrollView(this).apply { addView(root) })
    }

    override fun onResume() {
        super.onResume()
        val a11y = ShotAccessibilityService.instance != null
        val notif = Build.VERSION.SDK_INT < 33 ||
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        statusView.text = buildString {
            append(if (a11y) "✅ دسترسی: فعال
" else "❌ دسترسی: غیرفعال
")
            append(if (notif) "✅ اعلان: مجاز" else "⚠️ اعلان: غیرمجاز")
        }
        if (Prefs.enabled(Prefs.get(this))) {
            startForegroundService(Intent(this, ShakeService::class.java))
        }
    }

    private fun askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        }
    }
}
