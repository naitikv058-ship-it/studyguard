package com.studyguard.app

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent

object Scheduler {
    const val ACTION_CHECK = "com.studyguard.app.CHECK"
    const val ACTION_DEADLINE = "com.studyguard.app.DEADLINE"
    const val ACTION_END = "com.studyguard.app.END"

    private fun pi(c: Context, action: String): PendingIntent =
        PendingIntent.getBroadcast(
            c, action.hashCode(),
            Intent(c, AlarmReceiver::class.java).setAction(action),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

    fun schedule(c: Context, action: String, atMs: Long) {
        val am = c.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        try {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMs, pi(c, action))
        } catch (e: SecurityException) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMs, pi(c, action))
        }
    }

    fun cancel(c: Context, action: String) {
        val am = c.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.cancel(pi(c, action))
    }

    fun cancelAll(c: Context) {
        cancel(c, ACTION_CHECK)
        cancel(c, ACTION_DEADLINE)
        cancel(c, ACTION_END)
    }

    /** अगला नींद-चेक शेड्यूल करो (अगर सेशन तब तक चालू है)। */
    fun scheduleNextCheck(c: Context) {
        if (!Prefs.sleepCheck(c)) return
        val t = System.currentTimeMillis() + Prefs.intervalMin(c) * 60_000L
        if (t < Prefs.sessionEnd(c)) schedule(c, ACTION_CHECK, t)
    }
}
