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
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

/** होम स्क्रीन: काउंटडाउन, आज के आँकड़े, प्लान और स्टेटस। */
class MainActivity : BaseActivity() {

    private val handler = Handler(Looper.getMainLooper())
    private var timeTv: TextView? = null
    private var fillV: View? = null
    private var restV: View? = null
    private var builtActive = false
    private var asked = false
    private val red = Color.parseColor("#EF4444")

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
        col.addView(miniRow(), lp(MATCH, WRAP, 14))
        col.addView(todayCard(), lp(MATCH, WRAP, 14))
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

    private fun progress(frac: Float, fillColor: Int, trackColor: Int): LinearLayout {
        val track = LinearLayout(this)
        track.orientation = LinearLayout.HORIZONTAL
        track.background = rbg(this, trackColor, 4)
        val fill = View(this)
        fill.background = rbg(this, fillColor, 4)
        val rest = View(this)
        val f = frac.coerceIn(0f, 1f)
        track.addView(fill, LinearLayout.LayoutParams(0, MATCH, f * 100f))
        track.addView(rest, LinearLayout.LayoutParams(0, MATCH, (1f - f) * 100f))
        return track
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

    /** स्ट्रीक और एग्ज़ाम काउंटडाउन। */
    private fun miniRow(): LinearLayout {
        val row = LinearLayout(this)
        row.orientation = LinearLayout.HORIZONTAL

        val sc = card()
        sc.gravity = Gravity.CENTER
        val st = tv(f("streak", Prefs.streak(this)), 15f, p.text, true)
        st.gravity = Gravity.CENTER
        sc.addView(st)
        row.addView(sc, LinearLayout.LayoutParams(0, MATCH, 1f))

        val days = Prefs.daysToExam(this)
        if (days != null) {
            val ec = card()
            ec.gravity = Gravity.CENTER
            val label = if (days == 0) t("exam_today") else f("exam_days", days)
            val ev = tv(label, 15f, p.text, true)
            ev.gravity = Gravity.CENTER
            ec.addView(ev)
            val l = LinearLayout.LayoutParams(0, MATCH, 1f)
            l.leftMargin = dp(10)
            row.addView(ec, l)
        }
        return row
    }

    /** आज की Reels/Shorts गिनती, पिछले 7 दिन और आज का फोकस। */
    private fun todayCard(): LinearLayout {
        val c = card()
        val n = Prefs.reelCount(this)
        val on = Prefs.limitOn(this)
        val lim = Prefs.limit(this)
        val locked = on && n >= lim

        c.addView(tv(t("today_reels"), 18f, p.text, true))
        val big = tv(
            if (on) f("watched_of", n, lim) else f("watched_n", n), 32f,
            if (locked) red else p.accent, true
        )
        big.setPadding(0, dp(6), 0, dp(6))
        c.addView(big)
        if (on) {
            val frac = if (lim > 0) n.toFloat() / lim else 0f
            c.addView(progress(frac, if (locked) red else p.accent, p.track), lp(MATCH, dp(8)))
        }
        val mins = (Prefs.reelMs(this) / 60_000L).toInt()
        val tm = tv(f("time_spent", mins), 14f, p.sub)
        tm.setPadding(0, dp(8), 0, 0)
        c.addView(tm)
        if (locked) {
            val lr = tv(t("limit_reached"), 13f, red)
            lr.setPadding(0, dp(4), 0, 0)
            c.addView(lr)
        }

        val l7 = tv(t("last7"), 13f, p.sub)
        l7.setPadding(0, dp(16), 0, dp(6))
        c.addView(l7)
        c.addView(barChart(on, lim))

        val ft = tv(f("focus_today", Prefs.focusMinToday(this)), 15f, p.text, true)
        ft.setPadding(0, dp(14), 0, 0)
        c.addView(ft)
        return c
    }

    private fun barChart(on: Boolean, lim: Int): LinearLayout {
        val data = Prefs.history(this)
        var maxV = 1
        for (d in data) if (d.second > maxV) maxV = d.second
        if (on && lim > maxV) maxV = lim
        val maxH = dp(70)
        val row = LinearLayout(this)
        row.orientation = LinearLayout.HORIZONTAL
        row.gravity = Gravity.BOTTOM
        for (d in data) {
            val colL = LinearLayout(this)
            colL.orientation = LinearLayout.VERTICAL
            colL.gravity = Gravity.CENTER_HORIZONTAL
            val num = tv(d.second.toString(), 11f, p.sub)
            colL.addView(num)
            val bar = View(this)
            val h = (maxH * d.second / maxV).coerceAtLeast(dp(3))
            bar.background = rbg(this, if (on && d.second >= lim) red else p.accent, 4)
            colL.addView(bar, LinearLayout.LayoutParams(dp(14), h))
            colL.addView(tv(d.first.take(3), 11f, p.sub))
            row.addView(colL, LinearLayout.LayoutParams(0, WRAP, 1f))
        }
        return row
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

        c.addView(info(t("class_label"), S.classLabel(this, Prefs.studentClass(this))))
        c.addView(info(t("focus_time"), f("n_min", Prefs.focusMin(this))))
        val ch = Prefs.channelList(this)
        c.addView(info(t("channels_label"), if (ch.isEmpty()) t("all_channels") else ch.joinToString(", ")))
        val blocked = mutableListOf<String>()
        if (Prefs.blockReels(this)) blocked.add("Instagram Reels")
        if (Prefs.blockShorts(this)) blocked.add("YouTube Shorts")
        c.addView(info(t("blocked_label"), if (blocked.isEmpty()) t("nothing") else blocked.joinToString(", ")))
        c.addView(
            info(
                t("limit_label"),
                if (Prefs.limitOn(this)) f("n_reels", Prefs.limit(this)) else t("off")
            )
        )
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
        if (Prefs.strict(this)) {
            // सख़्त मोड: रोकने के लिए सवाल हल करना पड़ेगा
            val x = Random.nextInt(12, 40)
            val y = Random.nextInt(3, 10)
            val z = Random.nextInt(5, 30)
            val answer = x * y + z
            val et = EditText(this)
            et.inputType = InputType.TYPE_CLASS_NUMBER
            et.hint = t("alarm_hint")
            AlertDialog.Builder(this)
                .setTitle(t("stop_title"))
                .setMessage(f("strict_msg", "$x × $y + $z"))
                .setView(et)
                .setPositiveButton(t("yes_stop")) { _, _ ->
                    if (et.text.toString().trim().toIntOrNull() == answer) {
                        Session.stop(this)
                        build()
                    } else {
                        Toast.makeText(this, t("wrong"), Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton(t("keep_going"), null)
                .show()
            return
        }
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
