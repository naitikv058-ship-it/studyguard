package com.studyguard.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** फोन चालू होने या ऐप अपडेट के बाद सारे अलार्म फिर से लगाता है। */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, i: Intent) {
        try {
            Plan.rescheduleAll(c)
        } catch (_: Exception) {
        }
    }
}
