package com.studyguard.app

import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/** रोज़ का पढ़ाई का समय (से-तक): minutes = दिन के शुरू से मिनट, जैसे 13:00 = 780 */
data class Win(val id: Int, val start: Int, val end: Int, val on: Boolean)

/** अलार्म: min = दिन के शुरू से मिनट */
data class Alm(val id: Int, val min: Int, val on: Boolean, val label: String)

object Plan {
    const val A_WSTART = "com.studyguard.app.WSTART"
    const val A_ALARM = "com.studyguard.app.ALARM"
    const val A_BREAKEND = "com.studyguard.app.BREAKEND"
    const val ID_WAKE = 1
    const val ID_BED = 2
    private const val MIN_MS = 60_000L

    // ---------- सेव / लोड ----------
    fun windows(c: Context): List<Win> =
        P2.rawWindows(c).split(";").mapNotNull {
            val p = it.split("|")
            if (p.size < 4) null
            else {
                val id = p[0].toIntOrNull()
                val s = p[1].toIntOrNull()
                val e = p[2].toIntOrNull()
                if (id == null || s == null || e == null) null else Win(id, s, e, p[3] == "1")
            }
        }

    private fun saveWindows(c: Context, l: List<Win>) =
        P2.setRawWindows(c, l.joinToString(";") { "${it.id}|${it.start}|${it.end}|${if (it.on) 1 else 0}" })

    fun addWindow(c: Context, start: Int, end: Int) {
        val l = windows(c)
        val id = (l.maxOfOrNull { it.id } ?: 0) + 1
        saveWindows(c, l + Win(id, start, end, true))
        rescheduleAll(c)
    }

    fun setWindowOn(c: Context, id: Int, on: Boolean) {
        saveWindows(c, windows(c).map { if (it.id == id) it.copy(on = on) else it })
        rescheduleAll(c)
    }

    fun removeWindow(c: Context, id: Int) {
        cancelAt(c, A_WSTART, id)
        saveWindows(c, windows(c).filter { it.id != id })
        rescheduleAll(c)
    }

    fun alarms(c: Context): List<Alm> =
        P2.rawAlarms(c).split(";").mapNotNull {
            val p = it.split("|")
            if (p.size < 4) null
            else {
                val id = p[0].toIntOrNull()
                val m = p[1].toIntOrNull()
                if (id == null || m == null) null else Alm(id, m, p[2] == "1", p[3])
            }
        }

    private fun saveAlarms(c: Context, l: List<Alm>) =
        P2.setRawAlarms(c, l.joinToString(";") { "${it.id}|${it.min}|${if (it.on) 1 else 0}|${it.label}" })

    fun addAlarm(c: Context, min: Int, label: String) {
        val l = alarms(c)
        val id = maxOf(10, (l.maxOfOrNull { it.id } ?: 0) + 1)
        val clean = label.replace("|", " ").replace(";", " ").trim()
        saveAlarms(c, l + Alm(id, min, true, clean))
        rescheduleAll(c)
    }

    fun setAlarmOn(c: Context, id: Int, on: Boolean) {
        saveAlarms(c, alarms(c).map { if (it.id == id) it.copy(on = on) else it })
        rescheduleAll(c)
    }

    fun removeAlarm(c: Context, id: Int) {
        cancelAt(c, A_ALARM, id)
        saveAlarms(c, alarms(c).filter { it.id != id })
        rescheduleAll(c)
    }

    // ---------- समय के हिसाब ----------
    fun fmt(min: Int): String {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, min / 60)
        cal.set(Calendar.MINUTE, min % 60)
        return SimpleDateFormat("hh:mm a", Locale.getDefault()).format(cal.time)
    }

    private fun midnight(now: Long, offsetDays: Int): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = now
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        cal.add(Calendar.DAY_OF_YEAR, offsetDays)
        return cal.timeInMillis
    }

    private fun nextAt(minOfDay: Int, after: Long): Long {
        var t = midnight(after, 0) + minOfDay * MIN_MS
        if (t <= after) t = midnight(after, 1) + minOfDay * MIN_MS
        return t
    }

    private fun lenMin(w: Win): Int = if (w.end > w.start) w.end - w.start else w.end + 1440 - w.start

    /** अभी कोई पढ़ाई का समय चल रहा हो तो उसके खत्म होने का समय (ms), वरना 0 */
    fun windowEndNow(c: Context, now: Long = System.currentTimeMillis()): Long {
        if (now < P2.skipUntil(c)) return 0L
        for (w in windows(c)) {
            if (!w.on || w.start == w.end) continue
            val len = lenMin(w) * MIN_MS
            for (d in intArrayOf(0, -1)) {
                val st = midnight(now, d) + w.start * MIN_MS
                if (now >= st && now < st + len) return st + len
            }
        }
        return 0L
    }

    /** बीच में रोकना मना है? (पढ़ाई का समय चल रहा है और लॉक चालू है) */
    fun lockedNow(c: Context): Boolean = P2.lockSched(c) && windowEndNow(c) > 0L

    /** अभी रात का समय है (सोने से उठने तक)? */
    fun inNight(c: Context): Boolean {
        if (!P2.sleepOn(c)) return false
        val cal = Calendar.getInstance()
        val m = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        val s = P2.sleepMin(c)
        val w = P2.wakeMin(c)
        return if (s == w) false else if (s > w) (m >= s || m < w) else (m in s until w)
    }

    // ---------- अलार्म शेड्यूल ----------
    private fun pi(c: Context, action: String, id: Int): PendingIntent =
        PendingIntent.getBroadcast(
            c, (if (action == A_WSTART) 5000 else if (action == A_BREAKEND) 7000 else 6000) + id,
            Intent(c, AlarmReceiver::class.java).setAction(action).putExtra("id", id),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

    private fun setAt(c: Context, action: String, id: Int, at: Long) {
        val am = c.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        try {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi(c, action, id))
        } catch (e: SecurityException) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi(c, action, id))
        }
    }

    private fun cancelAt(c: Context, action: String, id: Int) {
        val am = c.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.cancel(pi(c, action, id))
    }

    /** सारे रोज़ के समय और अलार्म फिर से लगाओ (ऐप खुलने, रीबूट, बदलाव पर)। */
    fun rescheduleAll(c: Context) {
        val now = System.currentTimeMillis()
        for (w in windows(c)) {
            if (w.on) setAt(c, A_WSTART, w.id, nextAt(w.start, now)) else cancelAt(c, A_WSTART, w.id)
        }
        for (a in alarms(c)) {
            if (a.on) setAt(c, A_ALARM, a.id, nextAt(a.min, now)) else cancelAt(c, A_ALARM, a.id)
        }
        if (P2.sleepOn(c)) {
            setAt(c, A_ALARM, ID_WAKE, nextAt(P2.wakeMin(c), now))
            setAt(c, A_ALARM, ID_BED, nextAt(P2.sleepMin(c), now))
        } else {
            cancelAt(c, A_ALARM, ID_WAKE)
            cancelAt(c, A_ALARM, ID_BED)
        }
        ensureSession(c)
    }

    /** पढ़ाई का समय चल रहा है पर सेशन नहीं है तो शुरू कर दो। */
    fun ensureSession(c: Context) {
        val now = System.currentTimeMillis()
        val end = windowEndNow(c, now)
        if (end > 0L && Prefs.sessionEnd(c) < end) {
            Prefs.setSessionStart(c, now)
            Prefs.setSessionEnd(c, end)
            try {
                StudyService.start(c)
            } catch (_: Exception) {
            }
        }
    }

    // ---------- अलार्म बजने पर ----------
    private fun ring(c: Context, title: String, note: String) {
        val i = Intent(c, StudyService::class.java).setAction(StudyService.ACTION_ALARM)
            .putExtra("title", title).putExtra("note", note)
        ContextCompat.startForegroundService(c, i)
    }

    fun onWindowStart(c: Context, id: Int) {
        val now = System.currentTimeMillis()
        val w = windows(c).firstOrNull { it.id == id } ?: return
        if (!w.on) return
        setAt(c, A_WSTART, id, nextAt(w.start, now)) // कल के लिए
        var end = windowEndNow(c, now)
        if (end <= 0L) end = now + lenMin(w) * MIN_MS
        if (Prefs.sessionEnd(c) < end) {
            Prefs.setSessionStart(c, now)
            Prefs.setSessionEnd(c, end)
            StudyService.start(c)
        }
        ring(c, S.t(c, "x_ring_study"), Plan.fmt(w.start) + " – " + Plan.fmt(w.end))
    }

    fun onAlarm(c: Context, id: Int) {
        val now = System.currentTimeMillis()
        when (id) {
            ID_WAKE -> {
                if (!P2.sleepOn(c)) return
                setAt(c, A_ALARM, id, nextAt(P2.wakeMin(c), now))
                ring(c, S.t(c, "x_ring_wake"), Plan.fmt(P2.wakeMin(c)))
            }
            ID_BED -> {
                if (!P2.sleepOn(c)) return
                setAt(c, A_ALARM, id, nextAt(P2.sleepMin(c), now))
                Notify.channels(c)
                val n = NotificationCompat.Builder(c, "study_remind")
                    .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                    .setContentTitle(S.t(c, "x_bed_title"))
                    .setContentText(S.t(c, "x_bed_text"))
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setAutoCancel(true)
                    .build()
                c.getSystemService(NotificationManager::class.java).notify(5, n)
            }
            else -> {
                val a = alarms(c).firstOrNull { it.id == id } ?: return
                if (!a.on) return
                setAt(c, A_ALARM, id, nextAt(a.min, now))
                ring(c, if (a.label.isEmpty()) S.t(c, "x_alarm_default") else a.label, Plan.fmt(a.min))
            }
        }
    }

    // ---------- ब्रेक ----------
    fun onBreak(c: Context): Boolean =
        Prefs.isActive(c) && System.currentTimeMillis() < P2.breakUntil(c)

    /** पढ़ाई सच में चालू है (ब्रेक नहीं चल रहा)? ब्लॉकिंग इसी पर चलती है। */
    fun studyOn(c: Context): Boolean = Prefs.isActive(c) && !onBreak(c)

    fun breaksLeft(c: Context): Int {
        val used = if (P2.breakSess(c) == Prefs.sessionStart(c)) P2.breakUsed(c) else 0
        return (P2.breaksPer(c) - used).coerceAtLeast(0)
    }

    fun startBreak(c: Context, minutes: Int) {
        if (!Prefs.isActive(c) || onBreak(c) || breaksLeft(c) <= 0) return
        val now = System.currentTimeMillis()
        var ms = minutes.coerceIn(1, 120) * MIN_MS
        val sEnd = Prefs.sessionEnd(c)
        if (windowEndNow(c, now) > 0L) {
            // रोज़ के तय समय में ब्रेक उसी में से कटता है, खत्म होने के समय के बाद नहीं जा सकता
            ms = minOf(ms, sEnd - now - MIN_MS)
            if (ms < MIN_MS) return
        } else {
            // एक बार वाले टाइमर में ब्रेक जितना समय जुड़ जाता है
            Prefs.setSessionEnd(c, sEnd + ms)
            Scheduler.schedule(c, Scheduler.ACTION_END, sEnd + ms)
        }
        val until = now + ms
        P2.setBreak(c, now, until)
        val sess = Prefs.sessionStart(c)
        val used = if (P2.breakSess(c) == sess) P2.breakUsed(c) else 0
        P2.setBreakUsed(c, sess, used + 1)
        Scheduler.cancel(c, Scheduler.ACTION_CHECK)
        Scheduler.cancel(c, Scheduler.ACTION_DEADLINE)
        Prefs.setWaiting(c, false)
        setAt(c, A_BREAKEND, 0, until)
    }

    /** ब्रेक खत्म करो (यूज़र ने बटन दबाया, या समय पूरा हुआ)। */
    fun endBreak(c: Context, ringIt: Boolean) {
        if (P2.breakUntil(c) == 0L) return
        P2.setBreak(c, 0L, 0L)
        cancelAt(c, A_BREAKEND, 0)
        if (Prefs.isActive(c)) {
            Scheduler.scheduleNextCheck(c)
            if (ringIt) ring(c, S.t(c, "x_break_over"), "")
        }
    }

    fun onBreakEnd(c: Context) = endBreak(c, true)
}
