package com.studyguard.app

import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.graphics.Typeface
import android.os.BatteryManager
import android.text.format.DateFormat
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** घड़ी टैब: बड़ी फ्लिप घड़ी, तारीख, बैटरी और कितने मिनट पढ़ाई हुई। घड़ी पर टैप = फुल स्क्रीन। */
fun MainActivity.clockPage(): View {
    val col = pageCol()
    col.addView(tv(t("x_tab_clock"), 26f, p.text, true))
    val hint = tv(t("x_tap_full"), 13f, p.sub)
    hint.setPadding(0, dp(4), 0, dp(12))
    col.addView(hint)

    val card = Color.parseColor("#1F1F1F")
    val digit = Color.parseColor("#BDBDBD")
    val small = Color.parseColor("#9E9E9E")

    fun flipCard(): Pair<FrameLayout, TextView> {
        val fl = FrameLayout(this)
        fl.background = rbg(this, card, 28)
        val d = TextView(this)
        d.textSize = 120f
        d.setTextColor(digit)
        d.typeface = Typeface.DEFAULT_BOLD
        d.includeFontPadding = false
        d.gravity = Gravity.CENTER
        fl.addView(d, FrameLayout.LayoutParams(MATCH, MATCH, Gravity.CENTER))
        val line = View(this)
        line.setBackgroundColor(Color.BLACK)
        fl.addView(line, FrameLayout.LayoutParams(MATCH, dp(3), Gravity.CENTER))
        return fl to d
    }

    fun corner(fl: FrameLayout, g: Int): TextView {
        val v = TextView(this)
        v.textSize = 14f
        v.setTextColor(small)
        v.typeface = Typeface.DEFAULT_BOLD
        val l = FrameLayout.LayoutParams(WRAP, WRAP, g)
        l.setMargins(dp(16), dp(12), dp(16), dp(12))
        fl.addView(v, l)
        return v
    }

    val (hCard, hTv) = flipCard()
    val (mCard, mTv) = flipCard()
    val dateTv = corner(hCard, Gravity.TOP or Gravity.END)
    val ampmTv = corner(hCard, Gravity.BOTTOM or Gravity.START)
    val dayTv = corner(mCard, Gravity.TOP or Gravity.END)
    val secTv = corner(mCard, Gravity.BOTTOM or Gravity.START)
    val batTv = corner(mCard, Gravity.BOTTOM or Gravity.END)

    val box = LinearLayout(this)
    box.orientation = LinearLayout.VERTICAL
    box.setBackgroundColor(Color.BLACK)
    box.setPadding(dp(14), dp(14), dp(14), dp(14))
    box.addView(hCard, LinearLayout.LayoutParams(MATCH, dp(210)))
    box.addView(mCard, lp(MATCH, dp(210), 12))
    box.setOnClickListener { toggleFull() }
    hCard.setOnClickListener { toggleFull() }
    mCard.setOnClickListener { toggleFull() }
    col.addView(box, lp(MATCH, WRAP))

    val info = card()
    val studyTv = tv("", 17f, p.text, true)
    val todayTv = tv("", 14f, p.sub)
    todayTv.setPadding(0, dp(4), 0, 0)
    info.addView(studyTv)
    info.addView(todayTv)
    col.addView(info, lp(MATCH, WRAP, 14))

    val kc = card()
    kc.addView(switchRow(t("x_keep_on"), P2.keepOn(this)) {
        P2.setKeepOn(this, it)
        showTab()
    })
    col.addView(kc, lp(MATCH, WRAP, 14))

    fun flip(v: TextView) {
        v.rotationX = -80f
        v.animate().rotationX(0f).setDuration(300).start()
    }

    tickHook = {
        val now = Date()
        val is24 = DateFormat.is24HourFormat(this)
        val h = SimpleDateFormat(if (is24) "HH" else "hh", Locale.getDefault()).format(now)
        val m = SimpleDateFormat("mm", Locale.getDefault()).format(now)
        if (hTv.text.toString() != h) {
            hTv.text = h
            flip(hTv)
        }
        if (mTv.text.toString() != m) {
            mTv.text = m
            flip(mTv)
        }
        secTv.text = SimpleDateFormat("ss", Locale.getDefault()).format(now)
        dateTv.text = SimpleDateFormat("yyyy/MM/dd", Locale.getDefault()).format(now)
        dayTv.text = SimpleDateFormat("EEEE", Locale.getDefault()).format(now)
        ampmTv.text = if (is24) "" else SimpleDateFormat("a", Locale.getDefault()).format(now)

        val b: Intent? = registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        if (b != null) {
            val lvl = b.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scl = b.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
            val st = b.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
            val chg = st == BatteryManager.BATTERY_STATUS_CHARGING || st == BatteryManager.BATTERY_STATUS_FULL
            if (lvl >= 0) batTv.text = (lvl * 100 / scl).toString() + "%" + (if (chg) " ⚡" else "")
        }

        if (Prefs.isActive(this)) {
            val mins = ((System.currentTimeMillis() - Prefs.sessionStart(this)) / 60_000L).toInt().coerceAtLeast(0)
            studyTv.text = f("x_studied_now", mins)
        } else {
            studyTv.text = t("x_no_session")
        }
        todayTv.text = f("focus_today", Prefs.focusMinToday(this))
    }
    tickHook?.invoke()
    return col
}
