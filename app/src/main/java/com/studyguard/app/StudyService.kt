package com.studyguard.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat

class StudyService : Service() {

    companion object {
        const val ACTION_RING = "com.studyguard.app.RING"
        const val ACTION_ALARM = "com.studyguard.app.RING_ALARM"
        private const val CH_FG = "study_fg"
        private const val CH_ALARM = "study_alarm"
        private const val ID_FG = 1
        const val ID_ALARM = 2

        fun start(c: Context) =
            ContextCompat.startForegroundService(c, Intent(c, StudyService::class.java))

        fun stop(c: Context) {
            c.stopService(Intent(c, StudyService::class.java))
        }
    }

    private var screenRx: BroadcastReceiver? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        Notify.channels(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startFg()
        if (intent?.action == ACTION_ALARM) {
            // रोज़ का समय / जागने का अलार्म: सेशन चालू हो या न हो, बजाओ
            ring(intent.getStringExtra("title"), intent.getStringExtra("note"))
            return START_NOT_STICKY
        }
        if (!Prefs.isActive(this)) {
            stopSelf()
            return START_NOT_STICKY
        }
        if (intent?.action == ACTION_RING) {
            ring(null, null)
            return START_STICKY
        }
        // सेशन शुरू
        registerScreenReceiver()
        Scheduler.cancelAll(this)
        Prefs.setWaiting(this, false)
        Scheduler.scheduleNextCheck(this)
        Scheduler.schedule(this, Scheduler.ACTION_END, Prefs.sessionEnd(this))
        return START_STICKY
    }

    private fun startFg() {
        val n: Notification = NotificationCompat.Builder(this, CH_FG)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(S.t(this, "fg_title"))
            .setContentText(S.t(this, "fg_text"))
            .setOngoing(true)
            .build()
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(ID_FG, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(ID_FG, n)
        }
    }

    private fun registerScreenReceiver() {
        if (screenRx != null) return
        screenRx = object : BroadcastReceiver() {
            override fun onReceive(c: Context, i: Intent) {
                if (Prefs.waiting(c)) {
                    // खिड़की के अंदर स्क्रीन ऑन हुई -> जाग रहा है
                    Prefs.setWaiting(c, false)
                    Scheduler.cancel(c, Scheduler.ACTION_DEADLINE)
                    Scheduler.scheduleNextCheck(c)
                }
            }
        }
        registerReceiver(screenRx, IntentFilter(Intent.ACTION_SCREEN_ON))
    }

    private fun ring(title: String?, note: String?) {
        AlarmPlayer.start(this)
        val intent = Intent(this, AlarmActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        if (title != null) intent.putExtra("title", title)
        val pi = PendingIntent.getActivity(
            this, 1, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val n = NotificationCompat.Builder(this, CH_ALARM)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(title ?: S.t(this, "alarm_title"))
            .setContentText(note ?: S.t(this, "alarm_note"))
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setFullScreenIntent(pi, true)
            .setContentIntent(pi)
            .setOngoing(true)
            .build()
        getSystemService(NotificationManager::class.java).notify(ID_ALARM, n)
        try {
            startActivity(intent)
        } catch (_: Exception) {
        }
    }

    override fun onDestroy() {
        screenRx?.let {
            try {
                unregisterReceiver(it)
            } catch (_: Exception) {
            }
        }
        screenRx = null
        Scheduler.cancelAll(this)
        AlarmPlayer.stop(this)
        getSystemService(NotificationManager::class.java).cancel(ID_ALARM)
        super.onDestroy()
    }
}
