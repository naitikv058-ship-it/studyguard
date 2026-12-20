package com.studyguard.app

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.app.NotificationManager
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.PowerManager
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val RED = Color.parseColor("#EF4444")

// ====================== REELS पेज ======================

fun MainActivity.reelsPage(): View {
    val col = pageCol()
    col.addView(tv(t("x_tab_reels"), 26f, p.text, true))
    val note = tv(t("x_reels_note"), 13f, p.sub)
    note.setPadding(0, dp(4), 0, 0)
    col.addView(note)
    col.addView(todayCard(), lp(MATCH, WRAP, 16))
    col.addView(limitCard(), lp(MATCH, WRAP, 14))
    return col
}

private fun MainActivity.todayCard(): LinearLayout {
    val c = card()
    val n = Prefs.reelCount(this)
    val on = Prefs.limitOn(this)
    val lim = Prefs.limit(this)
    val locked = on && n >= lim

    c.addView(tv(t("today_reels"), 18f, p.text, true))
    val big = tv(
        if (on) f("watched_of", n, lim) else f("watched_n", n), 36f,
        if (locked) RED else p.accent, true
    )
    big.setPadding(0, dp(6), 0, dp(6))
    c.addView(big)
    if (on) {
        val frac = if (lim > 0) n.toFloat() / lim else 0f
        c.addView(progressBar(frac, if (locked) RED else p.accent, p.track), lp(MATCH, dp(8)))
    }
    val mins = (Prefs.reelMs(this) / 60_000L).toInt()
    val tm = tv(f("time_spent", mins), 14f, p.sub)
    tm.setPadding(0, dp(8), 0, 0)
    c.addView(tm)
    if (locked) {
        val lr = tv(t("limit_reached"), 13f, RED)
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

private fun MainActivity.barChart(on: Boolean, lim: Int): LinearLayout {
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
        colL.addView(tv(d.second.toString(), 11f, p.sub))
        val bar = View(this)
        val h = (maxH * d.second / maxV).coerceAtLeast(dp(3))
        bar.background = rbg(this, if (on && d.second >= lim) RED else p.accent, 4)
        colL.addView(bar, LinearLayout.LayoutParams(dp(14), h))
        colL.addView(tv(d.first.take(3), 11f, p.sub))
        row.addView(colL, LinearLayout.LayoutParams(0, WRAP, 1f))
    }
    return row
}

/** रोज़ की लिमिट यहीं बदलो। आज की लिमिट पूरी हो चुकी हो तो कल तक लॉक। */
private fun MainActivity.limitCard(): LinearLayout {
    val c = card()
    c.addView(sectionTitle(t("limit_title"), t("limit_sub")))
    if (Prefs.limitLocked(this)) {
        c.addView(tv(t("limit_locked"), 14f, Color.parseColor("#F59E0B")))
        return c
    }
    c.addView(switchRow(t("limit_toggle"), Prefs.limitOn(this)) {
        Prefs.setLimitOn(this, it)
        showTab()
    })
    if (Prefs.limitOn(this)) {
        val l = tv(t("limit_per_day"), 14f, p.sub)
        l.setPadding(0, dp(8), 0, 0)
        c.addView(l)
        val values = listOf(10, 20, 30, 50, 100)
        c.addView(
            chipGrid(values.map { f("n_reels", it) to (it == Prefs.limit(this)) }, 3) { i ->
                Prefs.setLimit(this, values[i])
                showTab()
            }
        )
        c.addView(btn(t("x_limit_type"), false) {
            val et = EditText(this)
            et.inputType = android.text.InputType.TYPE_CLASS_NUMBER
            et.hint = t("x_limit_hint")
            et.setText(Prefs.limit(this).toString())
            AlertDialog.Builder(this)
                .setTitle(t("x_limit_type"))
                .setView(et)
                .setPositiveButton(t("x_ok")) { _, _ ->
                    val v = et.text.toString().trim().toIntOrNull()
                    if (v != null && v in 1..1000) {
                        Prefs.setLimit(this, v)
                        showTab()
                    }
                }
                .setNegativeButton(t("x_cancel"), null)
                .show()
        }, lp(MATCH, WRAP, 12))
    }
    return c
}

// ====================== अलार्म पेज ======================

fun MainActivity.alarmPage(): View {
    val col = pageCol()
    col.addView(tv(t("x_tab_alarm"), 26f, p.text, true))
    col.addView(sleepCard(), lp(MATCH, WRAP, 16))
    col.addView(alarmsCard(), lp(MATCH, WRAP, 14))
    col.addView(toneCard(), lp(MATCH, WRAP, 14))
    return col
}

private fun MainActivity.pickTime(title: String, initMin: Int, onPick: (Int) -> Unit) {
    val d = TimePickerDialog(this, { _, h, m -> onPick(h * 60 + m) }, initMin / 60, initMin % 60, false)
    d.setTitle(title)
    d.show()
}

private fun MainActivity.timeRow(label: String, min: Int, onPick: (Int) -> Unit): LinearLayout {
    val row = LinearLayout(this)
    row.orientation = LinearLayout.HORIZONTAL
    row.gravity = Gravity.CENTER_VERTICAL
    row.setPadding(0, dp(8), 0, dp(4))
    row.addView(tv(label, 16f), LinearLayout.LayoutParams(0, WRAP, 1f))
    val v = tv(Plan.fmt(min), 20f, p.accent, true)
    v.setPadding(dp(14), dp(8), dp(4), dp(8))
    row.addView(v)
    row.setOnClickListener { pickTime(label, min, onPick) }
    return row
}

private fun MainActivity.sleepCard(): LinearLayout {
    val c = card()
    c.addView(sectionTitle(t("x_sw_title")))
    c.addView(switchRow(t("x_sw_on"), P2.sleepOn(this)) {
        P2.setSleepOn(this, it)
        Plan.rescheduleAll(this)
        showTab()
    })
    if (P2.sleepOn(this)) {
        c.addView(timeRow(t("x_sleep_at"), P2.sleepMin(this)) {
            P2.setSleepMin(this, it)
            Plan.rescheduleAll(this)
            showTab()
        })
        c.addView(timeRow(t("x_wake_at"), P2.wakeMin(this)) {
            P2.setWakeMin(this, it)
            Plan.rescheduleAll(this)
            showTab()
        })
        c.addView(switchRow(t("x_night_block"), P2.nightBlock(this)) { P2.setNightBlock(this, it) })
    }
    return c
}

private fun MainActivity.alarmsCard(): LinearLayout {
    val c = card()
    c.addView(sectionTitle(t("x_alarms")))
    val list = Plan.alarms(this)
    if (list.isEmpty()) c.addView(tv(t("x_alarm_none"), 14f, p.sub))
    for (a in list) {
        val row = LinearLayout(this)
        row.orientation = LinearLayout.HORIZONTAL
        row.gravity = Gravity.CENTER_VERTICAL
        row.setPadding(0, dp(8), 0, dp(4))
        val left = LinearLayout(this)
        left.orientation = LinearLayout.VERTICAL
        left.addView(tv(Plan.fmt(a.min), 24f, if (a.on) p.text else p.sub, true))
        val name = if (a.label.isEmpty()) t("x_alarm_default") else a.label
        left.addView(tv(name + " · " + t("x_daily"), 13f, p.sub))
        row.addView(left, LinearLayout.LayoutParams(0, WRAP, 1f))
        row.addView(
            switchRow("", a.on) {
                Plan.setAlarmOn(this, a.id, it)
                showTab()
            },
            LinearLayout.LayoutParams(WRAP, WRAP)
        )
        val del = tv("🗑", 20f)
        del.setPadding(dp(14), dp(6), dp(4), dp(6))
        del.setOnClickListener {
            Plan.removeAlarm(this, a.id)
            showTab()
        }
        row.addView(del)
        c.addView(row)
    }
    c.addView(btn(t("x_alarm_add"), false) {
        pickTime(t("x_alarm_add"), 6 * 60) { min ->
            val et = EditText(this)
            et.hint = t("x_alarm_label")
            AlertDialog.Builder(this)
                .setTitle(Plan.fmt(min))
                .setView(et)
                .setPositiveButton(t("x_ok")) { _, _ ->
                    Plan.addAlarm(this, min, et.text.toString())
                    showTab()
                }
                .setNegativeButton(t("x_cancel"), null)
                .show()
        }
    }, lp(MATCH, WRAP, 12))
    return c
}

private fun MainActivity.toneCard(): LinearLayout {
    val c = card()
    c.addView(sectionTitle(t("x_tone_title"), t("x_tone_hint")))
    val name = P2.toneName(this)
    c.addView(info(t("x_tone_title"), if (name.isEmpty()) t("x_tone_default") else name))
    c.addView(btn(t("x_tone_list"), false) { pickTone(0) }, lp(MATCH, WRAP, 12))
    c.addView(btn(t("x_tone_file"), false) { pickTone(1) }, lp(MATCH, WRAP, 8))
    c.addView(btn(t("x_tone_app"), false) { pickTone(2) }, lp(MATCH, WRAP, 8))
    c.addView(btn(t("x_tone_test"), true) {
        AlarmPlayer.start(this)
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({ AlarmPlayer.stop(this) }, 5000)
    }, lp(MATCH, WRAP, 12))
    if (name.isNotEmpty()) {
        c.addView(btn(t("x_tone_reset"), false) {
            P2.setTone(this, "", "")
            showTab()
        }, lp(MATCH, WRAP, 8))
    }
    return c
}

// ====================== सेटिंग्स पेज ======================

fun MainActivity.settingsPage(): View {
    val col = pageCol()
    col.addView(tv(t("settings"), 26f, p.text, true))

    // भाषा
    val lc = card()
    lc.addView(tv(t("language"), 18f, p.text, true))
    val cur = Prefs.lang(this)
    lc.addView(
        chipGrid(S.langs.map { it.second to (it.first == cur) }, 2) { i ->
            Prefs.setLang(this, S.langs[i].first)
            recreate()
        }
    )
    col.addView(lc, lp(MATCH, WRAP, 16))

    // थीम
    val tc = card()
    tc.addView(tv(t("theme"), 18f, p.text, true))
    val names = listOf(t("theme_system"), t("theme_light"), t("theme_dark"), t("theme_black"))
    val curTheme = Prefs.theme(this)
    tc.addView(
        chipGrid(names.mapIndexed { i, n -> n to (i == curTheme) }, 2) { i ->
            Prefs.setTheme(this, i)
            recreate()
        }
    )
    col.addView(tc, lp(MATCH, WRAP, 14))

    // प्रोफ़ाइल
    val pc0 = card()
    pc0.addView(tv(t("profile"), 18f, p.text, true))
    val clsRow = LinearLayout(this)
    clsRow.orientation = LinearLayout.HORIZONTAL
    clsRow.gravity = Gravity.CENTER_VERTICAL
    clsRow.addView(info(t("class_label"), S.classLabel(this, Prefs.studentClass(this))), LinearLayout.LayoutParams(0, WRAP, 1f))
    val ce = tv(t("edit"), 15f, p.accent, true)
    ce.setPadding(dp(12), dp(8), dp(4), dp(8))
    ce.setOnClickListener {
        val i = Intent(this, WizardActivity::class.java)
        i.putExtra("edit", true)
        startActivity(i)
    }
    clsRow.addView(ce)
    pc0.addView(clsRow)
    val exam = Prefs.examDay(this)
    val examText = if (exam > 0L) SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(exam)) else t("not_set")
    val examRow = LinearLayout(this)
    examRow.orientation = LinearLayout.HORIZONTAL
    examRow.gravity = Gravity.CENTER_VERTICAL
    examRow.addView(info(t("exam_date"), examText), LinearLayout.LayoutParams(0, WRAP, 1f))
    val setB = tv(t("set"), 15f, p.accent, true)
    setB.setPadding(dp(12), dp(8), dp(8), dp(8))
    setB.setOnClickListener { pickExamDate() }
    examRow.addView(setB)
    if (exam > 0L) {
        val clr = tv(t("clear"), 15f, p.sub, true)
        clr.setPadding(dp(8), dp(8), dp(4), dp(8))
        clr.setOnClickListener {
            Prefs.setExamDay(this, 0L)
            showTab()
        }
        examRow.addView(clr)
    }
    pc0.addView(examRow)
    pc0.addView(switchRow(t("strict"), Prefs.strict(this)) { Prefs.setStrict(this, it) })
    col.addView(pc0, lp(MATCH, WRAP, 14))

    // क्या ब्लॉक करना है + परमिशन (यहीं सब बदलो)
    col.addView(tv(t("x_block_title"), 20f, p.text, true), lp(MATCH, WRAP, 22))
    col.addView(smartCard(), lp(MATCH, WRAP, 10))
    col.addView(appsCard(), lp(MATCH, WRAP, 14))
    col.addView(planCard(), lp(MATCH, WRAP, 14))
    col.addView(accessCard(), lp(MATCH, WRAP, 14))

    // गिनती दिखाने के तरीके
    val oc = card()
    oc.addView(tv(t("x_tab_reels"), 18f, p.text, true))
    oc.addView(switchRow(t("x_overlay"), P2.overlay(this)) { P2.setOverlay(this, it) })
    oc.addView(switchRow(t("x_notifcount"), P2.notifCount(this)) { P2.setNotifCount(this, it) })
    col.addView(oc, lp(MATCH, WRAP, 14))

    // नोटिफिकेशन
    val nc = card()
    nc.addView(tv(t("notifications"), 18f, p.text, true))
    nc.addView(switchRow(t("n_complete"), Prefs.notifComplete(this)) { Prefs.setNotifComplete(this, it) })
    nc.addView(switchRow(t("n_remind"), Prefs.notifRemind(this)) { Prefs.setNotifRemind(this, it) })
    val notifOn = getSystemService(NotificationManager::class.java).areNotificationsEnabled()
    nc.addView(permRow(t("n_perm"), notifOn, t("open")) {
        val i = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
        i.putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
        startActivity(i)
    })
    col.addView(nc, lp(MATCH, WRAP, 14))

    // परमिशन
    val pc = card()
    pc.addView(tv(t("permissions"), 18f, p.text, true))
    pc.addView(permRow(t("acc_title"), isA11yOn(this), t("enable")) {
        startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
    })
    val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
    pc.addView(permRow(t("battery"), pm.isIgnoringBatteryOptimizations(packageName), t("open")) {
        startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
    })
    col.addView(pc, lp(MATCH, WRAP, 14))

    val ver = tv("StudyGuard v1.4", 12f, p.sub)
    ver.gravity = Gravity.CENTER
    col.addView(ver, lp(MATCH, WRAP, 18))
    return col
}

private fun MainActivity.pickExamDate() {
    val cal = Calendar.getInstance()
    if (Prefs.examDay(this) > 0L) cal.timeInMillis = Prefs.examDay(this)
    DatePickerDialog(
        this,
        { _, y, m, d ->
            val picked = Calendar.getInstance()
            picked.set(y, m, d, 0, 0, 0)
            picked.set(Calendar.MILLISECOND, 0)
            Prefs.setExamDay(this, picked.timeInMillis)
            showTab()
        },
        cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)
    ).show()
}

private fun MainActivity.permRow(title: String, ok: Boolean, action: String, onClick: () -> Unit): LinearLayout {
    val row = LinearLayout(this)
    row.orientation = LinearLayout.HORIZONTAL
    row.gravity = Gravity.CENTER_VERTICAL
    row.setPadding(0, dp(10), 0, dp(4))
    val left = LinearLayout(this)
    left.orientation = LinearLayout.VERTICAL
    left.addView(tv(title, 16f))
    val st: TextView = tv(
        if (ok) t("on") else t("off"), 13f,
        if (ok) Color.parseColor("#22C55E") else Color.parseColor("#F59E0B"), true
    )
    left.addView(st)
    row.addView(left, LinearLayout.LayoutParams(0, WRAP, 1f))
    if (!ok) {
        val b = btn(action, false) { onClick() }
        b.setPadding(dp(16), dp(10), dp(16), dp(10))
        row.addView(b)
    } else {
        val b = tv(action, 14f, p.accent, true)
        b.setPadding(dp(12), dp(8), dp(4), dp(8))
        b.setOnClickListener { onClick() }
        row.addView(b)
    }
    return row
}
