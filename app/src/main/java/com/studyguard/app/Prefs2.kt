package com.studyguard.app

import android.content.Context

/** v1.3 की नई सेटिंग्स (स्मार्ट फिल्टर, ऐप ब्लॉक, सोना-उठना, ओवरले)। */
object P2 {
    private fun sp(c: Context) = c.getSharedPreferences("studyguard", Context.MODE_PRIVATE)

    // ---------- स्मार्ट वीडियो फिल्टर ----------
    fun detect(c: Context): Boolean = sp(c).getBoolean("detect", true)
    fun setDetect(c: Context, v: Boolean) = sp(c).edit().putBoolean("detect", v).apply()
    fun detectStrict(c: Context): Boolean = sp(c).getBoolean("detectStrict", false)
    fun setDetectStrict(c: Context, v: Boolean) = sp(c).edit().putBoolean("detectStrict", v).apply()
    fun kwRaw(c: Context): String = sp(c).getString("kw", "") ?: ""
    fun setKw(c: Context, v: String) = sp(c).edit().putString("kw", v).apply()
    fun keywords(c: Context): List<String> =
        kwRaw(c).split(",").map { it.trim().lowercase() }.filter { it.isNotEmpty() }

    // ---------- पूरे ऐप ब्लॉक ----------
    fun blockApps(c: Context): Set<String> =
        (sp(c).getString("apps", "") ?: "").split(",").filter { it.isNotEmpty() }.toSet()
    fun setBlockApps(c: Context, s: Set<String>) =
        sp(c).edit().putString("apps", s.joinToString(",")).apply()

    // ---------- लॉक, ओवरले, नोटिफिकेशन ----------
    fun lockSched(c: Context): Boolean = sp(c).getBoolean("lockSched", true)
    fun setLockSched(c: Context, v: Boolean) = sp(c).edit().putBoolean("lockSched", v).apply()
    fun overlay(c: Context): Boolean = sp(c).getBoolean("overlay", true)
    fun setOverlay(c: Context, v: Boolean) = sp(c).edit().putBoolean("overlay", v).apply()
    fun notifCount(c: Context): Boolean = sp(c).getBoolean("notifCount", true)
    fun setNotifCount(c: Context, v: Boolean) = sp(c).edit().putBoolean("notifCount", v).apply()

    // ---------- सोना और उठना ----------
    fun sleepOn(c: Context): Boolean = sp(c).getBoolean("swOn", false)
    fun setSleepOn(c: Context, v: Boolean) = sp(c).edit().putBoolean("swOn", v).apply()
    fun sleepMin(c: Context): Int = sp(c).getInt("sleepMin", 23 * 60)
    fun setSleepMin(c: Context, v: Int) = sp(c).edit().putInt("sleepMin", v).apply()
    fun wakeMin(c: Context): Int = sp(c).getInt("wakeMin", 6 * 60)
    fun setWakeMin(c: Context, v: Int) = sp(c).edit().putInt("wakeMin", v).apply()
    fun nightBlock(c: Context): Boolean = sp(c).getBoolean("nightBlock", true)
    fun setNightBlock(c: Context, v: Boolean) = sp(c).edit().putBoolean("nightBlock", v).apply()

    // ---------- रोज़ के पढ़ाई के समय और अलार्म (टेक्स्ट में सेव) ----------
    fun rawWindows(c: Context): String = sp(c).getString("wins", "") ?: ""
    fun setRawWindows(c: Context, v: String) = sp(c).edit().putString("wins", v).apply()
    fun rawAlarms(c: Context): String = sp(c).getString("alms", "") ?: ""
    fun setRawAlarms(c: Context, v: String) = sp(c).edit().putString("alms", v).apply()

    // ---------- अलार्म की आवाज़ ----------
    fun toneUri(c: Context): String = sp(c).getString("toneUri", "") ?: ""
    fun toneName(c: Context): String = sp(c).getString("toneName", "") ?: ""
    fun setTone(c: Context, uri: String, name: String) =
        sp(c).edit().putString("toneUri", uri).putString("toneName", name).apply()

    // ---------- घड़ी टैब ----------
    fun keepOn(c: Context): Boolean = sp(c).getBoolean("keepOn", false)
    fun setKeepOn(c: Context, v: Boolean) = sp(c).edit().putBoolean("keepOn", v).apply()

    // ---------- आख़िरी YouTube जाँच (गड़बड़ी ढूँढने के लिए) ----------
    fun dbg(c: Context): String = sp(c).getString("dbg", "") ?: ""
    fun setDbg(c: Context, v: String) = sp(c).edit().putString("dbg", v).apply()

    // ---------- Gemini AI ----------
    fun aiOn(c: Context): Boolean = sp(c).getBoolean("aiOn", false)
    fun setAiOn(c: Context, v: Boolean) = sp(c).edit().putBoolean("aiOn", v).apply()
    fun aiKey(c: Context): String = sp(c).getString("aiKey", "") ?: ""
    fun setAiKey(c: Context, v: String) = sp(c).edit().putString("aiKey", v.trim()).apply()
    fun aiModel(c: Context): String = sp(c).getString("aiModel", "gemini-2.5-flash") ?: "gemini-2.5-flash"
    fun setAiModel(c: Context, v: String) = sp(c).edit().putString("aiModel", v.trim()).apply()
    fun aiAlways(c: Context): Boolean = sp(c).getBoolean("aiAlways", false)
    fun setAiAlways(c: Context, v: Boolean) = sp(c).edit().putBoolean("aiAlways", v).apply()
    fun aiNote(c: Context): String = sp(c).getString("aiNote", "") ?: ""
    fun setAiNote(c: Context, v: String) = sp(c).edit().putString("aiNote", v).apply()

    // ---------- ब्रेक ----------
    fun breakUntil(c: Context): Long = sp(c).getLong("brkUntil", 0L)
    fun breakStart(c: Context): Long = sp(c).getLong("brkStart", 0L)
    fun setBreak(c: Context, start: Long, until: Long) =
        sp(c).edit().putLong("brkStart", start).putLong("brkUntil", until).apply()
    fun breaksPer(c: Context): Int = sp(c).getInt("brkPer", 2)
    fun setBreaksPer(c: Context, v: Int) = sp(c).edit().putInt("brkPer", v).apply()
    fun breakUsed(c: Context): Int = sp(c).getInt("brkUsed", 0)
    fun breakSess(c: Context): Long = sp(c).getLong("brkSess", 0L)
    fun setBreakUsed(c: Context, sess: Long, used: Int) =
        sp(c).edit().putLong("brkSess", sess).putInt("brkUsed", used).apply()

    // ---------- इमरजेंसी अनलॉक: आज के इस समय को छोड़ दिया ----------
    fun skipUntil(c: Context): Long = sp(c).getLong("skipUntil", 0L)
    fun setSkipUntil(c: Context, v: Long) = sp(c).edit().putLong("skipUntil", v).apply()
}
