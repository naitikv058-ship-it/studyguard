package com.studyguard.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.PowerManager
import androidx.core.content.ContextCompat

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, i: Intent) {
        // रोज़ का पढ़ाई का समय और अलार्म
        if (i.action == Plan.A_WSTART) {
            Plan.onWindowStart(c, i.getIntExtra("id", 0))
            return
        }
        if (i.action == Plan.A_BREAKEND) {
            Plan.onBreakEnd(c)
            return
        }
        if (i.action == Plan.A_ALARM) {
            Plan.onAlarm(c, i.getIntExtra("id", 0))
            return
        }
        // सेशन खत्म: नोटिफिकेशन दो और सर्विस रोको
        if (i.action == Scheduler.ACTION_END) {
            val end = Prefs.sessionEnd(c)
            if (end > 0 && System.currentTimeMillis() >= end - 5000) {
                Session.completed(c)
                Notify.complete(c)
            }
            StudyService.stop(c)
            return
        }
        if (!Prefs.isActive(c)) {
            StudyService.stop(c)
            return
        }
        // ब्रेक चल रहा है तो नींद-चेक नहीं
        if (Plan.onBreak(c) && (i.action == Scheduler.ACTION_CHECK || i.action == Scheduler.ACTION_DEADLINE)) return
        when (i.action) {
            Scheduler.ACTION_CHECK -> {
                val pm = c.getSystemService(Context.POWER_SERVICE) as PowerManager
                if (pm.isInteractive) {
                    // स्क्रीन पहले से ऑन है -> जाग रहा है
                    Scheduler.scheduleNextCheck(c)
                } else {
                    Prefs.setWaiting(c, true)
                    Notify.remind(c)
                    Scheduler.schedule(c, Scheduler.ACTION_DEADLINE, System.currentTimeMillis() + Prefs.DEADLINE_MS)
                }
            }

            Scheduler.ACTION_DEADLINE -> {
                if (Prefs.waiting(c)) {
                    Prefs.setWaiting(c, false)
                    val svc = Intent(c, StudyService::class.java).setAction(StudyService.ACTION_RING)
                    ContextCompat.startForegroundService(c, svc)
                }
            }
        }
    }
}
