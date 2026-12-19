package com.studyguard.app

import android.Manifest
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** होम स्क्रीन: काउंटडाउन, प्लान और स्टेटस। */
class MainActivity : BaseActivity() {

    private val handler = Handler(Looper.getMainLooper())
    private var timeTv: TextView? = null
    private var fillV: View? = null
    private var restV: View? = null
    private var builtActive = false
    private var asked = false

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
        builtActive = Prefs.isActive(this)

        val col = LinearLayout(this)
        col.orientation = LinearLayout.VERTICAL
        col.setPadding(dp(20), dp(24), dp(20), dp(32))

        val head = LinearLayout(this)
        head.orientation = LinearLayout.HORIZONTAL
        head.gravity = Gravity.CENTER_VERTICAL
        head.addView(tv("StudyGuard", 26f, p.text, true), lp(0, WRAP, 0, 1f))
        val gear = tv("⚙", 26f)
        gear.setPadding(dp(12), dp(4), dp(4), dp(4))
        gear.setOnClickListener { startActivity(Intent(this, SettingsActivity::class.java)) }
        head.addView(gear)
        col.addView(head)

        col.addView(hero(), lp(MATCH, WRAP, 18))
        col.addView(planCard(), lp(MATCH, WRAP, 14))
        col.addView(accessibilityCard(), lp(MATCH, WRAP, 14))

        val sv = ScrollView(this)
        sv.setBackgroundColor(p.bg)
        sv.addView(col)
        setContentView(sv)
    }

    private fun pill(label: String, filled: Boolean, onClick: () -> Unit): TextView {
        val v = TextView(this)
        v.text = label
        v.textSize = 16f
        v.gravity = Gravity.CENTER
        v.typeface = Typeface.DEFAULT_BOLD
        v.setPadding(dp(24), dp(15), dp(24), dp(15))
        if (filled) {
            v.setTextColor(p.accent)
            v.background = rbg(this, Color.WHITE, 16)
        } else {
            v.setTextColor(Color.WHITE)
            v.background = rbg(this, Color.parseColor("#33FFFFFF"), 16)
        }
        v.setOnClickListener { onClick() }
        return v
    }

    private fun hero(): LinearLayout {
        val h = LinearLayout(this)
        h.orientation = LinearLayout.VERTICAL
        h.gravity = Gravity.CENTER_HORIZONTAL
        h.setPadding(dp(22), dp(26), dp(22), dp(22))
        h.background = grad(this, p, 28)
        val soft = Color.parseColor("#CCFFFFFF")

        if (builtActive) {
            h.addView(tv(t("focus_on"), 15f, soft, true))
            val big = tv("00:00:00", 54f, Color.WHITE, true)
            big.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            big.setPadding(0, dp(8), 0, 0)
            timeTv = big
            h.addView(big)
            h.addView(tv(t("time_left"), 14f, soft))

            val track = LinearLayout(this)
            track.orientation = LinearLayout.HORIZONTAL
            track.background = rbg(this, Color.parseColor("#33FFFFFF"), 4)
            val fill = View(this)
            fill.background = rbg(this, Color.WHITE, 4)
            val rest = View(this)
            fillV = fill
            restV = rest
            track.addView(fill, LinearLayout.LayoutParams(0, MATCH, 0f))
            track.addView(rest, LinearLayout.LayoutParams(0, MATCH, 100f))
            h.addView(track, lp(MATCH, dp(8), 18))

            val end = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(Prefs.sessionEnd(this)))
            val ends = tv(f("ends_at", end), 14f, soft)
            ends.setPadding(0, dp(12), 0, dp(18))
            h.addView(ends)
            h.addView(pill(t("stop"), false) { confirmStop() }, lp(MATCH, WRAP))
        } else {
            val title = tv(t("hero_ready"), 26f, Color.WHITE, true)
            title.gravity = Gravity.CENTER
            h.addView(title)
            val sub = tv(t("hero_sub"), 15f, soft)
            sub.gravity = Gravity.CENTER
            sub.setPadding(0, dp(8), 0, dp(22))
            h.addView(sub)
            h.addView(pill(t("start_focus"), true) {
                startActivity(Intent(this, WizardActivity::class.java))
            }, lp(MATCH, WRAP))
            h.addView(pill(t("quick_start"), false) {
                Session.start(this)
                build()
            }, lp(MATCH, WRAP, 10))
        }
        return h
    }

    private fun planCard(): LinearLayout {
        val c = card()
        val top = LinearLayout(this)
        top.orientation = LinearLayout.HORIZONTAL
        top.gravity = Gravity.CENTER_VERTICAL
        top.addView(tv(t("my_plan"), 18f, p.text, true), lp(0, WRAP, 0, 1f))
        val edit = tv(t("edit"), 15f, p.accent, true)
        edit.setPadding(dp(12), dp(4), 0, dp(4))
        edit.setOnClickListener {
            val i = Intent(this, WizardActivity::class.java)
            i.putExtra("edit", true)
            startActivity(i)
        }
        top.addView(edit)
        c.addView(top)

        c.addView(info(t("focus_time"), f("n_min", Prefs.focusMin(this))))
        val ch = Prefs.channelList(this)
        c.addView(info(t("channels_label"), if (ch.isEmpty()) t("all_channels") else ch.joinToString(", ")))
        val blocked = mutableListOf<String>()
        if (Prefs.blockReels(this)) blocked.add("Instagram Reels")
        if (Prefs.blockShorts(this)) blocked.add("YouTube Shorts")
        c.addView(info(t("blocked_label"), if (blocked.isEmpty()) t("nothing") else blocked.joinToString(", ")))
        c.addView(
            info(
                t("sleep_label"),
                if (Prefs.sleepCheck(this)) f("every_n", Prefs.intervalMin(this)) else t("off")
            )
        )
        return c
    }

    private fun accessibilityCard(): LinearLayout {
        val c = card()
        val on = isA11yOn(this)
        c.addView(tv(t("acc_title"), 16f, p.text, true))
        val st = tv(
            if (on) t("acc_on") else t("acc_off"), 14f,
            if (on) Color.parseColor("#22C55E") else Color.parseColor("#F59E0B")
        )
        st.setPadding(0, dp(4), 0, 0)
        c.addView(st)
        if (!on) {
            c.addView(btn(t("enable")) {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }, lp(MATCH, WRAP, 12))
        }
        return c
    }

    private fun confirmStop() {
        AlertDialog.Builder(this)
            .setTitle(t("stop_title"))
            .setMessage(t("stop_msg"))
            .setPositiveButton(t("yes_stop")) { _, _ ->
                Session.stop(this)
                build()
            }
            .setNegativeButton(t("keep_going"), null)
            .show()
    }

    private fun update() {
        val active = Prefs.isActive(this)
        if (active != builtActive) {
            build()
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
