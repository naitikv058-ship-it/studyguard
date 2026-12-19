package com.studyguard.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.PowerManager
import androidx.core.content.ContextCompat

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, i: Intent) {
        if (!Prefs.isActive(c)) {
            StudyService.stop(c)
            return
        }
        when (i.action) {
            Scheduler.ACTION_END -> StudyService.stop(c)

            Scheduler.ACTION_CHECK -> {
                val pm = c.getSystemService(Context.POWER_SERVICE) as PowerManager
                if (pm.isInteractive) {
                    // स्क्रीन पहले से ऑन है -> जाग रहा है
                    Scheduler.scheduleNextCheck(c)
                } else {
                    Prefs.setWaiting(c, true)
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
