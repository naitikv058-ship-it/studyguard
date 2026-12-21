package com.studyguard.app

import android.app.AlertDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.provider.Settings
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

// ---------- सबके काम के छोटे हिस्से ----------

fun BaseActivity.pageCol(): LinearLayout {
    val col = LinearLayout(this)
    col.orientation = LinearLayout.VERTICAL
    col.setPadding(dp(20), dp(24), dp(20), dp(24))
    return col
}

fun BaseActivity.pill(label: String, filled: Boolean, onClick: () -> Unit): TextView {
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

fun BaseActivity.progressBar(frac: Float, fillColor: Int, trackColor: Int): LinearLayout {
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

fun BaseActivity.sectionTitle(title: String, sub: String? = null): LinearLayout {
    val l = LinearLayout(this)
    l.orientation = LinearLayout.VERTICAL
    l.addView(tv(title, 18f, p.text, true))
    if (sub != null) {
        val s = tv(sub, 13f, p.sub)
        s.setPadding(0, dp(4), 0, dp(6))
        l.addView(s)
    }
    return l
}

// ---------- पढ़ाई पेज ----------

fun MainActivity.studyPage(): View {
    val col = pageCol()
    col.addView(tv("StudyGuard", 26f, p.text, true))
    col.addView(studyHero(), lp(MATCH, WRAP, 16))
    col.addView(miniRow(), lp(MATCH, WRAP, 14))
    col.addView(scheduleCard(), lp(MATCH, WRAP, 14))
    col.addView(breaksCard(), lp(MATCH, WRAP, 14))
    // क्या ब्लॉक करना है, परमिशन, प्लान: सब सेटिंग्स में हैं, यहाँ सिर्फ़ बदलने का बटन
    col.addView(btn(t("x_block_edit"), false) { goTab(4) }, lp(MATCH, WRAP, 14))
    return col
}

private fun MainActivity.studyHero(): LinearLayout {
    val h = LinearLayout(this)
    h.orientation = LinearLayout.VERTICAL
    h.gravity = Gravity.CENTER_HORIZONTAL
    h.setPadding(dp(22), dp(26), dp(22), dp(22))
    h.background = grad(this, p, 28)
    val soft = Color.parseColor("#CCFFFFFF")

    if (builtActive && Plan.onBreak(this)) {
        h.addView(tv(t("x_on_break"), 18f, Color.WHITE, true))
        val big = tv("00:00:00", 54f, Color.WHITE, true)
        big.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        big.setPadding(0, dp(8), 0, 0)
        timeTv = big
        h.addView(big)
        h.addView(tv(t("x_break_left"), 14f, soft))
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
        val back = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(P2.breakUntil(this)))
        val rs = tv(f("x_break_resume", back), 14f, soft)
        rs.setPadding(0, dp(12), 0, dp(18))
        h.addView(rs)
        h.addView(pill(t("x_back_study"), true) {
            Plan.endBreak(this, false)
            showTab()
        }, lp(MATCH, WRAP))
        return h
    }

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

        val endMs = Prefs.sessionEnd(this)
        val end = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(endMs))
        val ends = tv(f("ends_at", end), 14f, soft)
        ends.setPadding(0, dp(12), 0, dp(18))
        h.addView(ends)
        val left = Plan.breaksLeft(this)
        if (left > 0) {
            h.addView(pill(f("x_take_break", left), true) { chooseBreak() }, lp(MATCH, WRAP, 0))
            val sp = View(this)
            h.addView(sp, lp(MATCH, dp(10)))
        } else {
            val nb = tv(t("x_no_breaks"), 13f, soft)
            nb.gravity = Gravity.CENTER
            nb.setPadding(0, 0, 0, dp(10))
            h.addView(nb)
        }
        if (Plan.lockedNow(this)) {
            val lk = tv(f("x_locked_now", end), 15f, Color.WHITE, true)
            lk.gravity = Gravity.CENTER
            h.addView(lk, lp(MATCH, WRAP))
            val un = tv(t("x_unlock"), 14f, soft, true)
            un.gravity = Gravity.CENTER
            un.setPadding(0, dp(14), 0, dp(4))
            un.setOnClickListener {
                hardSums({
                    P2.setSkipUntil(this, Plan.windowEndNow(this))
                    Plan.endBreak(this, false)
                    Session.stop(this)
                    showTab()
                })
            }
            h.addView(un)
        } else {
            h.addView(pill(t("stop"), false) { confirmStop() }, lp(MATCH, WRAP))
        }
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
            showTab()
        }, lp(MATCH, WRAP, 10))
    }
    return h
}

private fun MainActivity.miniRow(): LinearLayout {
    val row = LinearLayout(this)
    row.orientation = LinearLayout.HORIZONTAL

    val sc = card()
    sc.gravity = Gravity.CENTER
    val st = tv(f("streak", Prefs.streak(this)), 15f, p.text, true)
    st.gravity = Gravity.CENTER
    sc.addView(st)
    sc.addView(tv(f("focus_today", Prefs.focusMinToday(this)), 13f, p.sub))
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

/** रोज़ का पढ़ाई का समय (से - तक)। */
private fun MainActivity.scheduleCard(): LinearLayout {
    val c = card()
    c.addView(sectionTitle(t("x_sched_title"), t("x_sched_sub")))
    val ws = Plan.windows(this)
    if (ws.isEmpty()) {
        c.addView(tv(t("x_sched_none"), 14f, p.sub))
    }
    for (w in ws) {
        val row = LinearLayout(this)
        row.orientation = LinearLayout.HORIZONTAL
        row.gravity = Gravity.CENTER_VERTICAL
        row.addView(
            switchRow(Plan.fmt(w.start) + " – " + Plan.fmt(w.end), w.on) { on ->
                guard {
                    Plan.setWindowOn(this, w.id, on)
                    showTab()
                }
            },
            LinearLayout.LayoutParams(0, WRAP, 1f)
        )
        val del = tv("🗑", 20f)
        del.setPadding(dp(14), dp(6), dp(4), dp(6))
        del.setOnClickListener {
            guard {
                Plan.removeWindow(this, w.id)
                showTab()
            }
        }
        row.addView(del)
        c.addView(row)
    }
    c.addView(btn(t("x_sched_add"), false) { pickWindow() }, lp(MATCH, WRAP, 12))
    c.addView(switchRow(t("x_lock_toggle"), P2.lockSched(this)) { on ->
        guard {
            P2.setLockSched(this, on)
            showTab()
        }
    })
    return c
}

private fun MainActivity.pickWindow() {
    val d1 = TimePickerDialog(this, { _, h1, m1 ->
        val start = h1 * 60 + m1
        val d2 = TimePickerDialog(this, { _, h2, m2 ->
            val end = h2 * 60 + m2
            val len = if (end > start) end - start else end + 1440 - start
            if (end == start) {
                Toast.makeText(this, t("x_pick_end"), Toast.LENGTH_SHORT).show()
            } else if (len > 360) {
                AlertDialog.Builder(this)
                    .setTitle(Plan.fmt(start) + " – " + Plan.fmt(end))
                    .setMessage(f("x_long_warn", len / 60))
                    .setPositiveButton(t("x_yes_add")) { _, _ ->
                        Plan.addWindow(this, start, end)
                        showTab()
                    }
                    .setNegativeButton(t("x_cancel"), null)
                    .show()
            } else {
                Plan.addWindow(this, start, end)
                showTab()
            }
        }, (h1 + 5) % 24, m1, false)
        d2.setTitle(t("x_pick_end"))
        d2.show()
    }, 13, 0, false)
    d1.setTitle(t("x_pick_start"))
    d1.show()
}

/** स्मार्ट वीडियो फिल्टर। */
fun MainActivity.smartCard(): LinearLayout {
    val c = card()
    c.addView(sectionTitle(t("x_smart_title"), t("x_smart_sub")))
    c.addView(switchRow(t("x_smart_on"), P2.detect(this)) {
        P2.setDetect(this, it)
        showTab()
    })
    if (P2.detect(this)) {
        c.addView(switchRow(t("x_smart_strict"), P2.detectStrict(this)) { P2.setDetectStrict(this, it) })
        val kw = P2.kwRaw(this)
        val row = LinearLayout(this)
        row.orientation = LinearLayout.HORIZONTAL
        row.gravity = Gravity.CENTER_VERTICAL
        row.setPadding(0, dp(6), 0, 0)
        row.addView(info(t("x_smart_kw"), if (kw.isEmpty()) "—" else kw), LinearLayout.LayoutParams(0, WRAP, 1f))
        val ed = tv(t("edit"), 15f, p.accent, true)
        ed.setPadding(dp(12), dp(8), dp(4), dp(8))
        ed.setOnClickListener { editKeywords() }
        row.addView(ed)
        c.addView(row)
        val dbg = P2.dbg(this)
        c.addView(info(t("x_dbg_title"), if (dbg.isEmpty()) t("x_dbg_none") else dbg))
    }
    return c
}

private fun MainActivity.editKeywords() {
    val et = EditText(this)
    et.setText(P2.kwRaw(this))
    et.hint = t("x_kw_hint")
    AlertDialog.Builder(this)
        .setTitle(t("x_smart_kw"))
        .setView(et)
        .setPositiveButton(t("save")) { _, _ ->
            P2.setKw(this, et.text.toString().replace("\n", " "))
            showTab()
        }
        .setNegativeButton(t("x_cancel"), null)
        .show()
}

/** पढ़ाई के समय पूरे ऐप ब्लॉक। */
fun MainActivity.appsCard(): LinearLayout {
    val c = card()
    c.addView(sectionTitle(t("x_apps_title")))
    val apps = listOf(
        "Instagram" to "com.instagram.android",
        "Snapchat" to "com.snapchat.android",
        "Facebook" to "com.facebook.katana",
        "X (Twitter)" to "com.twitter.android",
        "Netflix" to "com.netflix.mediaclient",
        "Telegram" to "org.telegram.messenger",
        "Prime Video" to "com.amazon.avod.thirdpartyclient",
        "JioHotstar" to "in.startv.hotstar"
    )
    val sel = P2.blockApps(this)
    c.addView(
        chipGrid(apps.map { it.first to sel.contains(it.second) }, 2) { i ->
            val s = P2.blockApps(this).toMutableSet()
            if (!s.remove(apps[i].second)) s.add(apps[i].second)
            P2.setBlockApps(this, s)
            showTab()
        }
    )
    return c
}

fun MainActivity.planCard(): LinearLayout {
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
        info(t("sleep_label"), if (Prefs.sleepCheck(this)) f("every_n", Prefs.intervalMin(this)) else t("off"))
    )
    return c
}

fun MainActivity.accessCard(): LinearLayout {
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

fun MainActivity.confirmStop() {
    if (Plan.lockedNow(this)) return
    if (Prefs.strict(this)) {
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
                    showTab()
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
            showTab()
        }
        .setNegativeButton(t("keep_going"), null)
        .show()
}

// ---------- ब्रेक ----------

private fun MainActivity.breaksCard(): LinearLayout {
    val c = card()
    c.addView(sectionTitle(t("x_breaks_title"), t("x_breaks_sub")))
    val values = listOf(0, 1, 2, 3, 4, 5)
    c.addView(
        chipGrid(values.map { it.toString() to (it == P2.breaksPer(this)) }, 6) { i ->
            P2.setBreaksPer(this, values[i])
            showTab()
        }
    )
    return c
}

private fun MainActivity.chooseBreak() {
    val mins = listOf(5, 10, 15, 30)
    val items = mins.map { f("x_break_min", it) } + t("x_break_custom")
    AlertDialog.Builder(this)
        .setTitle(t("x_break_pick"))
        .setItems(items.toTypedArray()) { _, which ->
            if (which < mins.size) {
                Plan.startBreak(this, mins[which])
                showTab()
            } else {
                val et = EditText(this)
                et.inputType = InputType.TYPE_CLASS_NUMBER
                et.hint = t("x_break_hint")
                AlertDialog.Builder(this)
                    .setTitle(t("x_break_pick"))
                    .setView(et)
                    .setPositiveButton(t("x_ok")) { _, _ ->
                        val v = et.text.toString().trim().toIntOrNull()
                        if (v != null && v in 1..120) {
                            Plan.startBreak(this, v)
                            showTab()
                        }
                    }
                    .setNegativeButton(t("x_cancel"), null)
                    .show()
            }
        }
        .show()
}

// ---------- लॉक के दौरान बदलाव: 3 कठिन सवाल हल करने पर ही ----------

/** लॉक चालू है तो पहले 3 सवाल हल करवाओ, वरना सीधे काम करो। */
fun MainActivity.guard(ok: () -> Unit) {
    if (Plan.lockedNow(this)) hardSums(ok) else ok()
}

fun MainActivity.hardSums(onOk: () -> Unit) {
    askSum(3, onOk)
}

private fun MainActivity.askSum(left: Int, onOk: () -> Unit) {
    if (left == 0) {
        onOk()
        return
    }
    val x = Random.nextInt(23, 98)
    val y = Random.nextInt(6, 19)
    val z = Random.nextInt(50, 400)
    val answer = x * y + z
    val et = EditText(this)
    et.inputType = InputType.TYPE_CLASS_NUMBER
    et.hint = t("alarm_hint")
    AlertDialog.Builder(this)
        .setTitle(t("x_hard_title"))
        .setMessage(f("x_hard_msg", left, "$x × $y + $z"))
        .setView(et)
        .setCancelable(false)
        .setPositiveButton(t("x_ok")) { _, _ ->
            if (et.text.toString().trim().toIntOrNull() == answer) {
                askSum(left - 1, onOk)
            } else {
                Toast.makeText(this, t("wrong"), Toast.LENGTH_SHORT).show()
                showTab()
            }
        }
        .setNegativeButton(t("x_cancel")) { _, _ -> showTab() }
        .show()
}
