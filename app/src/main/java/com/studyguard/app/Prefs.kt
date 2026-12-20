package com.studyguard.app

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object Prefs {
    const val DEADLINE_MS = 2 * 60_000L // जागने के लिए स्क्रीन ऑन करने की खिड़की
    private const val DAY_MS = 86_400_000L

    private fun sp(c: Context) = c.getSharedPreferences("studyguard", Context.MODE_PRIVATE)

    fun dayKey(t: Long = System.currentTimeMillis()): String =
        SimpleDateFormat("yyyyMMdd", Locale.US).format(Date(t))

    // ---------- सेशन ----------
    fun sessionStart(c: Context): Long = sp(c).getLong("start", 0L)
    fun setSessionStart(c: Context, t: Long) = sp(c).edit().putLong("start", t).apply()
    fun sessionEnd(c: Context): Long = sp(c).getLong("end", 0L)
    fun setSessionEnd(c: Context, t: Long) = sp(c).edit().putLong("end", t).apply()
    fun isActive(c: Context): Boolean = System.currentTimeMillis() < sessionEnd(c)

    // ---------- प्लान ----------
    fun focusMin(c: Context): Int = sp(c).getInt("focusMin", 120)
    fun setFocusMin(c: Context, v: Int) = sp(c).edit().putInt("focusMin", v).apply()

    /** 6..12 = क्लास, 13 = JEE/NEET, 14 = कॉलेज/अन्य, -1 = चुना नहीं */
    fun studentClass(c: Context): Int = sp(c).getInt("class", -1)
    fun setStudentClass(c: Context, v: Int) = sp(c).edit().putInt("class", v).apply()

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

    // ---------- रोज़ की Reels/Shorts लिमिट ----------
    fun limitOn(c: Context): Boolean = sp(c).getBoolean("limitOn", false)
    fun setLimitOn(c: Context, v: Boolean) = sp(c).edit().putBoolean("limitOn", v).apply()
    fun limit(c: Context): Int = sp(c).getInt("limit", 30)
    fun setLimit(c: Context, v: Int) = sp(c).edit().putInt("limit", v).apply()

    /** लिमिट पूरी हो गई? तब आज बदलाव नहीं हो सकता, कल सुबह खुलेगा। */
    fun limitLocked(c: Context): Boolean = limitOn(c) && reelCount(c) >= limit(c)

    // नया दिन शुरू होते ही गिनती और आज का फोकस 0 हो जाता है
    private fun rollDay(c: Context) {
        val s = sp(c)
        val today = dayKey()
        if (s.getString("cDay", "") != today) {
            s.edit().putString("cDay", today).putInt("cCount", 0).putLong("cMs", 0L).putInt("fMin", 0).apply()
        }
    }

    fun reelCount(c: Context): Int {
        rollDay(c)
        return sp(c).getInt("cCount", 0)
    }

    fun reelMs(c: Context): Long {
        rollDay(c)
        return sp(c).getLong("cMs", 0L)
    }

    fun addReelMs(c: Context, ms: Long) {
        rollDay(c)
        sp(c).edit().putLong("cMs", sp(c).getLong("cMs", 0L) + ms).apply()
    }

    fun addReel(c: Context): Int {
        rollDay(c)
        val n = sp(c).getInt("cCount", 0) + 1
        sp(c).edit().putInt("cCount", n).apply()
        saveHistory(c, n)
        return n
    }

    private fun readHist(c: Context): MutableMap<String, Int> {
        val map = HashMap<String, Int>()
        (sp(c).getString("hist", "") ?: "").split(",").forEach {
            val parts = it.split(":")
            if (parts.size == 2) map[parts[0]] = parts[1].toIntOrNull() ?: 0
        }
        return map
    }

    private fun saveHistory(c: Context, n: Int) {
        val map = readHist(c)
        map[dayKey()] = n
        val keys = map.keys.sorted().takeLast(14)
        sp(c).edit().putString("hist", keys.joinToString(",") { it + ":" + map[it] }).apply()
    }

    /** पिछले 7 दिन: (दिन का नाम, गिनती)। आख़िरी = आज। */
    fun history(c: Context): List<Pair<String, Int>> {
        val map = readHist(c)
        val out = ArrayList<Pair<String, Int>>()
        val fmt = SimpleDateFormat("EEE", Locale.getDefault())
        for (i in 6 downTo 0) {
            val t = System.currentTimeMillis() - i * DAY_MS
            val n = if (i == 0) reelCount(c) else (map[dayKey(t)] ?: 0)
            out.add(fmt.format(Date(t)) to n)
        }
        return out
    }

    // ---------- फोकस आँकड़े ----------
    fun focusMinToday(c: Context): Int {
        rollDay(c)
        return sp(c).getInt("fMin", 0)
    }

    fun addFocusMin(c: Context, m: Int) {
        rollDay(c)
        sp(c).edit().putInt("fMin", sp(c).getInt("fMin", 0) + m).apply()
    }

    fun markFocusDone(c: Context) {
        val s = sp(c)
        val today = dayKey()
        val last = s.getString("fLast", "") ?: ""
        if (last == today) return
        val yesterday = dayKey(System.currentTimeMillis() - DAY_MS)
        val st = if (last == yesterday) s.getInt("streak", 0) + 1 else 1
        s.edit().putString("fLast", today).putInt("streak", st).apply()
    }

    fun streak(c: Context): Int {
        val s = sp(c)
        val last = s.getString("fLast", "") ?: ""
        val ok = last == dayKey() || last == dayKey(System.currentTimeMillis() - DAY_MS)
        return if (ok) s.getInt("streak", 0) else 0
    }

    // ---------- एग्ज़ाम ----------
    fun examDay(c: Context): Long = sp(c).getLong("exam", 0L)
    fun setExamDay(c: Context, t: Long) = sp(c).edit().putLong("exam", t).apply()

    fun daysToExam(c: Context): Int? {
        val e = examDay(c)
        if (e <= 0L) return null
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val d = Math.round((e - cal.timeInMillis) / DAY_MS.toDouble()).toInt()
        return if (d < 0) null else d
    }

    // ---------- सख़्त मोड ----------
    fun strict(c: Context): Boolean = sp(c).getBoolean("strict", false)
    fun setStrict(c: Context, v: Boolean) = sp(c).edit().putBoolean("strict", v).apply()

    // ---------- ऐप सेटिंग्स ----------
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

    /** यूज़र ने बीच में रोका: जितना पढ़ा उतना जोड़ दो। */
    fun stop(c: Context) {
        val start = Prefs.sessionStart(c)
        if (Prefs.isActive(c) && start > 0L) {
            Prefs.addFocusMin(c, ((System.currentTimeMillis() - start) / 60_000L).toInt())
        }
        Prefs.setSessionEnd(c, 0L)
        StudyService.stop(c)
    }

    /** सेशन अपने आप पूरा हुआ: पूरा समय जोड़ो और स्ट्रीक बढ़ाओ। */
    fun completed(c: Context) {
        val mins = ((Prefs.sessionEnd(c) - Prefs.sessionStart(c)) / 60_000L).toInt()
        if (mins > 0) Prefs.addFocusMin(c, mins)
        Prefs.markFocusDone(c)
    }
}
