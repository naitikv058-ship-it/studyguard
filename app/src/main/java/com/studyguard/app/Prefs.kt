package com.studyguard.app

import android.content.Context

object Prefs {
    const val DEADLINE_MS = 2 * 60_000L // जागने के लिए स्क्रीन ऑन करने की खिड़की

    private fun sp(c: Context) = c.getSharedPreferences("studyguard", Context.MODE_PRIVATE)

    fun sessionEnd(c: Context): Long = sp(c).getLong("end", 0L)
    fun setSessionEnd(c: Context, t: Long) = sp(c).edit().putLong("end", t).apply()
    fun isActive(c: Context): Boolean = System.currentTimeMillis() < sessionEnd(c)

    fun channels(c: Context): List<String> =
        sp(c).getString("channels", "")!!.split(",").map { it.trim().lowercase() }.filter { it.isNotEmpty() }
    fun channelsRaw(c: Context): String = sp(c).getString("channels", "")!!
    fun setChannels(c: Context, v: String) = sp(c).edit().putString("channels", v).apply()

    fun sleepCheck(c: Context): Boolean = sp(c).getBoolean("sleep", true)
    fun setSleepCheck(c: Context, v: Boolean) = sp(c).edit().putBoolean("sleep", v).apply()

    fun blockShorts(c: Context): Boolean = sp(c).getBoolean("shorts", true)
    fun setBlockShorts(c: Context, v: Boolean) = sp(c).edit().putBoolean("shorts", v).apply()

    fun intervalMin(c: Context): Int = sp(c).getInt("interval", 30)
    fun setIntervalMin(c: Context, v: Int) = sp(c).edit().putInt("interval", v).apply()

    fun waiting(c: Context): Boolean = sp(c).getBoolean("waiting", false)
    fun setWaiting(c: Context, v: Boolean) = sp(c).edit().putBoolean("waiting", v).apply()
}
