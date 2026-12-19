package com.studyguard.app

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.text.InputType
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {

    private lateinit var status: TextView
    private lateinit var a11yStatus: TextView
    private lateinit var minutes: EditText
    private lateinit var interval: EditText
    private lateinit var channels: EditText
    private lateinit var sleepBox: CheckBox
    private lateinit var shortsBox: CheckBox

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun label(text: String, size: Float = 16f, bold: Boolean = false) = TextView(this).apply {
        this.text = text
        textSize = size
        if (bold) setTypeface(typeface, Typeface.BOLD)
        setPadding(0, dp(12), 0, dp(4))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(24))
        }

        root.addView(label("📚 StudyGuard", 28f, true))
        status = label("", 16f)
        root.addView(status)

        root.addView(label("पढ़ाई का समय (मिनट)"))
        minutes = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            setText("120")
        }
        root.addView(minutes)

        root.addView(label("चैनल जिनके वीडियो चलने दें (कॉमा से अलग करो)"))
        channels = EditText(this).apply {
            hint = "Physics Wallah, Khan Academy"
            setText(Prefs.channelsRaw(this@MainActivity))
        }
        root.addView(channels)
        root.addView(label("खाली छोड़ोगे तो YouTube के सारे (Shorts छोड़कर) वीडियो चलेंगे।", 13f))

        shortsBox = CheckBox(this).apply {
            text = "Instagram Reels और YouTube Shorts ब्लॉक करो"
            isChecked = Prefs.blockShorts(this@MainActivity)
        }
        root.addView(shortsBox)

        sleepBox = CheckBox(this).apply {
            text = "नींद चेक: हर कुछ मिनट पर स्क्रीन ऑन करनी होगी, वरना अलार्म"
            isChecked = Prefs.sleepCheck(this@MainActivity)
        }
        root.addView(sleepBox)

        root.addView(label("नींद चेक हर कितने मिनट पर"))
        interval = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            setText(Prefs.intervalMin(this@MainActivity).toString())
        }
        root.addView(interval)

        root.addView(Button(this).apply {
            text = "▶ स्टडी शुरू करो"
            setOnClickListener { startSession() }
        })
        root.addView(Button(this).apply {
            text = "⏹ रोको"
            setOnClickListener { stopSession() }
        })

        a11yStatus = label("", 14f)
        root.addView(a11yStatus)
        root.addView(Button(this).apply {
            text = "Accessibility चालू करो (Shorts ब्लॉक के लिए ज़रूरी)"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        })

        setContentView(ScrollView(this).apply { addView(root) })
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun startSession() {
        val m = minutes.text.toString().toIntOrNull() ?: 0
        val iv = interval.text.toString().toIntOrNull() ?: 0
        if (m <= 0 || iv <= 0) {
            Toast.makeText(this, "मिनट सही डालो", Toast.LENGTH_SHORT).show()
            return
        }
        if (shortsBox.isChecked && !isAccessibilityOn()) {
            Toast.makeText(this, "पहले Accessibility चालू करो, वरना Shorts ब्लॉक नहीं होंगे", Toast.LENGTH_LONG).show()
        }
        Prefs.setChannels(this, channels.text.toString())
        Prefs.setBlockShorts(this, shortsBox.isChecked)
        Prefs.setSleepCheck(this, sleepBox.isChecked)
        Prefs.setIntervalMin(this, iv)
        Prefs.setSessionEnd(this, System.currentTimeMillis() + m * 60_000L)
        StudyService.start(this)
        refresh()
    }

    private fun stopSession() {
        Prefs.setSessionEnd(this, 0L)
        StudyService.stop(this)
        refresh()
    }

    private fun isAccessibilityOn(): Boolean {
        val enabled = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
            ?: return false
        return enabled.contains("$packageName/")
    }

    private fun refresh() {
        status.text = if (Prefs.isActive(this)) {
            val t = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(Prefs.sessionEnd(this)))
            "✅ स्टडी मोड चालू है, $t तक"
        } else "स्टडी मोड बंद है"
        a11yStatus.text = if (isAccessibilityOn()) "Accessibility: चालू ✅" else "Accessibility: बंद ❌"
    }
}
