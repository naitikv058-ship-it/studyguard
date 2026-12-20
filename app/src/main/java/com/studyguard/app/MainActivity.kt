package com.studyguard.app

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Typeface
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.util.Locale

/** मुख्य स्क्रीन: नीचे का मेन्यू (पढ़ाई, Reels, अलार्म, सेटिंग्स)। हर पेज की रचना StudyPage.kt और OtherPages.kt में है। */
class MainActivity : BaseActivity() {

    private val handler = Handler(Looper.getMainLooper())
    var timeTv: TextView? = null
    var fillV: View? = null
    var restV: View? = null
    var builtActive = false
    private var asked = false
    var tab = 0
    private lateinit var holder: FrameLayout
    private lateinit var navHolder: LinearLayout

    private val ticker = object : Runnable {
        override fun run() {
            update()
            handler.postDelayed(this, 1000)
        }
    }

    override fun onResume() {
        super.onResume()
        p = palette(this)
        applyBars()
        try {
            Plan.rescheduleAll(this)
        } catch (_: Exception) {
        }
        build()
        handler.removeCallbacks(ticker)
        handler.post(ticker)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(ticker)
    }

    override fun build() {
        if (!asked && Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            asked = true
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        }
        tab = getSharedPreferences("studyguard", MODE_PRIVATE).getInt("tab", 0)

        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setBackgroundColor(p.bg)
        holder = FrameLayout(this)
        root.addView(holder, LinearLayout.LayoutParams(MATCH, 0, 1f))
        navHolder = LinearLayout(this)
        navHolder.orientation = LinearLayout.HORIZONTAL
        navHolder.setBackgroundColor(p.card)
        navHolder.setPadding(0, dp(8), 0, dp(8))
        root.addView(navHolder, LinearLayout.LayoutParams(MATCH, WRAP))
        setContentView(root)
        window.navigationBarColor = p.card
        showTab()
    }

    /** पेज दोबारा बनाओ (किसी बदलाव के बाद)। */
    fun showTab() {
        holder.removeAllViews()
        timeTv = null
        fillV = null
        restV = null
        builtActive = Prefs.isActive(this)
        val body: View = when (tab) {
            0 -> studyPage()
            1 -> reelsPage()
            2 -> alarmPage()
            else -> settingsPage()
        }
        val sv = ScrollView(this)
        sv.setBackgroundColor(p.bg)
        sv.addView(body)
        holder.addView(sv)
        fillNav()
    }

    private fun fillNav() {
        navHolder.removeAllViews()
        val items = listOf(
            "📚" to "x_tab_study", "🎬" to "x_tab_reels",
            "⏰" to "x_tab_alarm", "⚙️" to "x_tab_settings"
        )
        items.forEachIndexed { i, it ->
            val sel = i == tab
            val col = LinearLayout(this)
            col.orientation = LinearLayout.VERTICAL
            col.gravity = Gravity.CENTER
            col.setPadding(0, dp(4), 0, dp(4))
            val ic = tv(it.first, 22f)
            ic.alpha = if (sel) 1f else 0.55f
            col.addView(ic)
            val lb = tv(t(it.second), 12f, if (sel) p.accent else p.sub, sel)
            lb.gravity = Gravity.CENTER
            lb.typeface = if (sel) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
            col.addView(lb)
            col.setOnClickListener {
                tab = i
                getSharedPreferences("studyguard", MODE_PRIVATE).edit().putInt("tab", i).apply()
                showTab()
            }
            navHolder.addView(col, LinearLayout.LayoutParams(0, WRAP, 1f))
        }
    }

    private fun update() {
        val active = Prefs.isActive(this)
        if (tab == 0 && active != builtActive) {
            showTab()
            return
        }
        if (!active) return
        val end = Prefs.sessionEnd(this)
        val start = Prefs.sessionStart(this)
        val now = System.currentTimeMillis()
        val left = (end - now).coerceAtLeast(0L)
        val s = left / 1000
        timeTv?.text = String.format(Locale.US, "%02d:%02d:%02d", s / 3600, (s % 3600) / 60, s % 60)
        val total = (end - start).coerceAtLeast(1L)
        val frac = ((now - start).toFloat() / total).coerceIn(0f, 1f)
        val fl = fillV?.layoutParams as? LinearLayout.LayoutParams
        val rl = restV?.layoutParams as? LinearLayout.LayoutParams
        if (fl != null && rl != null) {
            fl.weight = frac * 100f
            rl.weight = (1f - frac) * 100f
            fillV?.layoutParams = fl
            restV?.layoutParams = rl
        }
    }
}
