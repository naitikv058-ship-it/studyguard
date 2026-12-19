package com.studyguard.app

import android.content.Context

object Prefs {
    const val DEADLINE_MS = 2 * 60_000L // जागने के लिए स्क्रीन ऑन करने की खिड़की

    private fun sp(c: Context) = c.getSharedPreferences("studyguard", Context.MODE_PRIVATE)

    // सेशन
    fun sessionStart(c: Context): Long = sp(c).getLong("start", 0L)
    fun setSessionStart(c: Context, t: Long) = sp(c).edit().putLong("start", t).apply()
    fun sessionEnd(c: Context): Long = sp(c).getLong("end", 0L)
    fun setSessionEnd(c: Context, t: Long) = sp(c).edit().putLong("end", t).apply()
    fun isActive(c: Context): Boolean = System.currentTimeMillis() < sessionEnd(c)

    // प्लान
    fun focusMin(c: Context): Int = sp(c).getInt("focusMin", 120)
    fun setFocusMin(c: Context, v: Int) = sp(c).edit().putInt("focusMin", v).apply()

    fun channelsRaw(c: Context): String = sp(c).getString("channels", "") ?: ""
    fun setChannels(c: Context, v: String) = sp(c).edit().putString("channels", v).apply()
    fun channelList(c: Context): List<String> =
        channelsRaw(c).split(",").map { it.trim() }.filter { it.isNotEmpty() }
    fun channels(c: Context): List<String> = channelList(c).map { it.lowercase() }

    fun blockShorts(c: Context): Boolean = sp(c).getBoolean("shorts", true)
    fun setBlockShorts(c: Context, v: Boolean) = sp(c).edit().putBoolean("shorts", v).apply()
    fun blockReels(c: Context): Boolean = sp(c).getBoolean("reels", true)
    fun setBlockReels(c: Context, v: Boolean) = sp(c).edit().putBoolean("reels", v).apply()

    fun sleepCheck(c: Context): Boolean = sp(c).getBoolean("sleep", true)
    fun setSleepCheck(c: Context, v: Boolean) = sp(c).edit().putBoolean("sleep", v).apply()
    fun intervalMin(c: Context): Int = sp(c).getInt("interval", 30)
    fun setIntervalMin(c: Context, v: Int) = sp(c).edit().putInt("interval", v).apply()

    fun waiting(c: Context): Boolean = sp(c).getBoolean("waiting", false)
    fun setWaiting(c: Context, v: Boolean) = sp(c).edit().putBoolean("waiting", v).apply()

    // ऐप सेटिंग्स
    fun lang(c: Context): String = sp(c).getString("lang", "hi") ?: "hi"
    fun setLang(c: Context, v: String) = sp(c).edit().putString("lang", v).apply()

    /** 0 = सिस्टम, 1 = लाइट, 2 = डार्क, 3 = ब्लैक */
    fun theme(c: Context): Int = sp(c).getInt("theme", 0)
    fun setTheme(c: Context, v: Int) = sp(c).edit().putInt("theme", v).apply()

    fun notifComplete(c: Context): Boolean = sp(c).getBoolean("nComplete", true)
    fun setNotifComplete(c: Context, v: Boolean) = sp(c).edit().putBoolean("nComplete", v).apply()
    fun notifRemind(c: Context): Boolean = sp(c).getBoolean("nRemind", false)
    fun setNotifRemind(c: Context, v: Boolean) = sp(c).edit().putBoolean("nRemind", v).apply()
}

object Session {
    fun start(c: Context) {
        val now = System.currentTimeMillis()
        Prefs.setSessionStart(c, now)
        Prefs.setSessionEnd(c, now + Prefs.focusMin(c) * 60_000L)
        StudyService.start(c)
    }

    fun stop(c: Context) {
        Prefs.setSessionEnd(c, 0L)
        StudyService.stop(c)
    }
}
