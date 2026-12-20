package com.studyguard.app

import android.content.Intent
import android.graphics.Color
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

/** सवाल-जवाब वाले अलग पेज: क्लास, समय, चैनल, ब्लॉक, रोज़ की लिमिट, नींद चेक, सारांश। */
class WizardActivity : BaseActivity() {

    private var step = 0
    private val total = 7
    private var edit = false

    private var cls = -1
    private var minutes = 120
    private var minutesTouched = false
    private var channels = mutableListOf<String>()
    private var reels = true
    private var shorts = true
    private var limitOn = false
    private var limit = 30
    private var sleep = true
    private var interval = 30
    private var pending: EditText? = null

    private lateinit var content: LinearLayout
    private lateinit var stepTv: TextView
    private lateinit var bar: LinearLayout
    private lateinit var backBtn: TextView
    private lateinit var nextBtn: TextView

    override fun build() {
        edit = intent.getBooleanExtra("edit", false)
        cls = Prefs.studentClass(this)
        minutes = Prefs.focusMin(this)
        minutesTouched = cls >= 0
        channels = Prefs.channelList(this).toMutableList()
        reels = Prefs.blockReels(this)
        shorts = Prefs.blockShorts(this)
        limitOn = Prefs.limitOn(this)
        limit = Prefs.limit(this)
        sleep = Prefs.sleepCheck(this)
        interval = Prefs.intervalMin(this)

        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setBackgroundColor(p.bg)
        root.setPadding(dp(20), dp(24), dp(20), dp(16))

        stepTv = tv("", 14f, p.sub)
        root.addView(stepTv)

        bar = LinearLayout(this)
        bar.orientation = LinearLayout.HORIZONTAL
        val barLp = LinearLayout.LayoutParams(MATCH, dp(6))
        barLp.topMargin = dp(10)
        barLp.bottomMargin = dp(18)
        root.addView(bar, barLp)

        content = LinearLayout(this)
        content.orientation = LinearLayout.VERTICAL
        val sv = ScrollView(this)
        sv.addView(content)
        root.addView(sv, lp(MATCH, 0, 0, 1f))

        val nav = LinearLayout(this)
        nav.orientation = LinearLayout.HORIZONTAL
        backBtn = btn(t("back"), false) { go(-1) }
        nextBtn = btn("", true) { go(1) }
        val backLp = LinearLayout.LayoutParams(0, WRAP, 1f)
        backLp.rightMargin = dp(10)
        nav.addView(backBtn, backLp)
        nav.addView(nextBtn, LinearLayout.LayoutParams(0, WRAP, 2f))
        root.addView(nav, lp(MATCH, WRAP, 12))

        setContentView(root)
        render()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        go(-1)
    }

    private fun go(d: Int) {
        if (d > 0) {
            if (step == 2) addPending()
            if (step == total - 1) {
                finishPlan()
                return
            }
        }
        if (d < 0 && step == 0) {
            finish()
            return
        }
        step += d
        render()
    }

    private fun render() {
        content.removeAllViews()
        stepTv.text = f("step_of", step + 1, total)
        bar.removeAllViews()
        for (i in 0 until total) {
            val seg = View(this)
            seg.background = rbg(this, if (i <= step) p.accent else p.track, 3)
            val l = LinearLayout.LayoutParams(0, MATCH, 1f)
            if (i < total - 1) l.rightMargin = dp(4)
            bar.addView(seg, l)
        }
        backBtn.visibility = if (step == 0) View.INVISIBLE else View.VISIBLE
        nextBtn.text = if (step == total - 1) {
            if (edit) t("save") else t("start_focus")
        } else t("next")

        when (step) {
            0 -> stepClass()
            1 -> stepMinutes()
            2 -> stepChannels()
            3 -> stepBlock()
            4 -> stepLimit()
            5 -> stepSleep()
            else -> stepSummary()
        }
    }

    private fun heading(title: String, sub: String) {
        content.addView(tv(title, 26f, p.text, true))
        val s = tv(sub, 15f, p.sub)
        s.setPadding(0, dp(6), 0, dp(18))
        content.addView(s)
    }

    private fun suggestedMinutes(c: Int): Int = when (c) {
        in 6..8 -> 60
        9, 10 -> 150
        11, 12 -> 180
        13 -> 240
        else -> 120
    }

    // ---- स्टेप 1: क्लास ----
    private fun stepClass() {
        heading(t("w0_title"), t("w0_sub"))
        val list = S.classes
        content.addView(
            chipGrid(list.map { S.classLabel(this, it) to (it == cls) }, 2) { i ->
                cls = list[i]
                if (!minutesTouched) minutes = suggestedMinutes(cls)
                render()
            }
        )
    }

    // ---- स्टेप 2: समय ----
    private fun stepMinutes() {
        heading(t("w1_title"), t("w1_sub"))
        val c = card()
        c.gravity = Gravity.CENTER_HORIZONTAL
        c.addView(tv(minutes.toString(), 64f, p.accent, true))
        c.addView(tv(t("minutes"), 16f, p.sub))
        val ctrl = LinearLayout(this)
        ctrl.orientation = LinearLayout.HORIZONTAL
        ctrl.addView(btn("−15", false) {
            minutes = (minutes - 15).coerceAtLeast(15)
            minutesTouched = true
            render()
        }, LinearLayout.LayoutParams(0, WRAP, 1f))
        val plusLp = LinearLayout.LayoutParams(0, WRAP, 1f)
        plusLp.leftMargin = dp(10)
        ctrl.addView(btn("+15", false) {
            minutes = (minutes + 15).coerceAtMost(720)
            minutesTouched = true
            render()
        }, plusLp)
        c.addView(ctrl, lp(MATCH, WRAP, 14))
        content.addView(c)

        val values = listOf(30, 60, 90, 120, 180, 240)
        content.addView(
            chipGrid(values.map { f("n_min", it) to (it == minutes) }, 3) { i ->
                minutes = values[i]
                minutesTouched = true
                render()
            }
        )
    }

    // ---- स्टेप 3: चैनल ----
    private fun addPending(): Boolean {
        val s = pending?.text?.toString()?.replace(",", " ")?.trim() ?: ""
        if (s.isEmpty()) return false
        if (channels.none { it.equals(s, true) }) channels.add(s)
        return true
    }

    private fun stepChannels() {
        heading(t("w2_title"), t("w2_sub"))
        val et = EditText(this)
        et.hint = t("ch_hint")
        et.setHintTextColor(p.sub)
        et.setTextColor(p.text)
        et.textSize = 16f
        et.setSingleLine(true)
        et.setPadding(dp(14), dp(12), dp(14), dp(12))
        et.background = rbg(this, p.card, 14, p.track)
        pending = et

        val row = LinearLayout(this)
        row.orientation = LinearLayout.HORIZONTAL
        row.gravity = Gravity.CENTER_VERTICAL
        row.addView(et, LinearLayout.LayoutParams(0, WRAP, 1f))
        val addLp = LinearLayout.LayoutParams(WRAP, WRAP)
        addLp.leftMargin = dp(8)
        row.addView(btn(t("add")) {
            if (addPending()) render()
        }, addLp)
        content.addView(row)

        val sugg = listOf("Physics Wallah", "Khan Academy", "Unacademy", "Vedantu")
        content.addView(
            chipGrid(sugg.map { it to channels.any { c -> c.equals(it, true) } }, 2) { i ->
                if (channels.none { it.equals(sugg[i], true) }) channels.add(sugg[i])
                render()
            }
        )

        channels.forEachIndexed { i, name ->
            val r = LinearLayout(this)
            r.orientation = LinearLayout.HORIZONTAL
            r.gravity = Gravity.CENTER_VERTICAL
            r.setPadding(dp(16), dp(12), dp(8), dp(12))
            r.background = rbg(this, p.card, 14)
            r.addView(tv(name, 16f, p.text, true), LinearLayout.LayoutParams(0, WRAP, 1f))
            val x = tv("✕", 18f, p.sub)
            x.setPadding(dp(12), dp(4), dp(12), dp(4))
            x.setOnClickListener {
                channels.removeAt(i)
                render()
            }
            r.addView(x)
            content.addView(r, lp(MATCH, WRAP, 8))
        }
    }

    // ---- स्टेप 4: स्टडी के समय क्या ब्लॉक ----
    private fun stepBlock() {
        heading(t("w3_title"), t("w3_sub"))
        val c = card()
        c.addView(switchRow(t("block_reels"), reels) { reels = it })
        c.addView(switchRow(t("block_shorts"), shorts) { shorts = it })
        content.addView(c)
        accessibilityWarning()
    }

    private fun accessibilityWarning() {
        if (isA11yOn(this)) return
        val w = card()
        w.addView(tv(t("warn_acc"), 14f, Color.parseColor("#F59E0B")))
        w.addView(btn(t("enable")) {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }, lp(MATCH, WRAP, 12))
        content.addView(w, lp(MATCH, WRAP, 14))
    }

    // ---- स्टेप 5: रोज़ की Reels/Shorts लिमिट ----
    private fun stepLimit() {
        heading(t("limit_title"), t("limit_sub"))
        if (Prefs.limitLocked(this)) {
            val w = card()
            w.addView(tv(t("limit_locked"), 15f, Color.parseColor("#F59E0B")))
            content.addView(w)
            return
        }
        val c = card()
        c.addView(switchRow(t("limit_toggle"), limitOn) {
            limitOn = it
            render()
        })
        if (limitOn) {
            val l = tv(t("limit_per_day"), 14f, p.sub)
            l.setPadding(0, dp(10), 0, 0)
            c.addView(l)
            val values = listOf(10, 20, 30, 50, 100)
            c.addView(
                chipGrid(values.map { f("n_reels", it) to (it == limit) }, 3) { i ->
                    limit = values[i]
                    render()
                }
            )
        }
        content.addView(c)
        accessibilityWarning()
    }

    // ---- स्टेप 6: नींद चेक ----
    private fun stepSleep() {
        heading(t("w4_title"), t("w4_sub"))
        val c = card()
        c.addView(switchRow(t("sleep_toggle"), sleep) {
            sleep = it
            render()
        })
        if (sleep) {
            val l = tv(t("check_every"), 14f, p.sub)
            l.setPadding(0, dp(10), 0, 0)
            c.addView(l)
            val values = listOf(15, 30, 45, 60)
            c.addView(
                chipGrid(values.map { f("n_min", it) to (it == interval) }, 4) { i ->
                    interval = values[i]
                    render()
                }
            )
        }
        content.addView(c)
    }

    // ---- स्टेप 7: सारांश ----
    private fun stepSummary() {
        heading(t("w5_title"), t("w5_sub"))
        val c = card()
        c.addView(info(t("class_label"), S.classLabel(this, cls)))
        c.addView(info(t("focus_time"), f("n_min", minutes)))
        c.addView(
            info(
                t("channels_label"),
                if (channels.isEmpty()) t("all_channels") else channels.joinToString(", ")
            )
        )
        val blocked = mutableListOf<String>()
        if (reels) blocked.add("Instagram Reels")
        if (shorts) blocked.add("YouTube Shorts")
        c.addView(info(t("blocked_label"), if (blocked.isEmpty()) t("nothing") else blocked.joinToString(", ")))
        val limitText = if (Prefs.limitLocked(this)) f("n_reels", Prefs.limit(this))
        else if (limitOn) f("n_reels", limit) else t("off")
        c.addView(info(t("limit_label"), limitText))
        c.addView(info(t("sleep_label"), if (sleep) f("every_n", interval) else t("off")))
        content.addView(c)
        if (reels || shorts || limitOn) accessibilityWarning()
    }

    private fun finishPlan() {
        Prefs.setStudentClass(this, cls)
        Prefs.setFocusMin(this, minutes)
        Prefs.setChannels(this, channels.joinToString(","))
        Prefs.setBlockReels(this, reels)
        Prefs.setBlockShorts(this, shorts)
        // आज की लिमिट पूरी हो चुकी हो तो उसे बदलने नहीं देते
        if (!Prefs.limitLocked(this)) {
            Prefs.setLimitOn(this, limitOn)
            Prefs.setLimit(this, limit)
        }
        Prefs.setSleepCheck(this, sleep)
        Prefs.setIntervalMin(this, interval)
        if (edit) {
            Toast.makeText(this, t("saved"), Toast.LENGTH_SHORT).show()
        } else {
            Session.start(this)
        }
        finish()
    }
}
