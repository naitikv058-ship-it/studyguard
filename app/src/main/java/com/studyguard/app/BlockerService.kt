package com.studyguard.app

import android.accessibilityservice.AccessibilityService
import android.app.NotificationChannel
import android.app.NotificationManager
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.SystemClock
import android.view.Gravity
import android.view.WindowManager
import android.widget.TextView
import androidx.core.app.NotificationCompat
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Toast

/**
 * 1) हर समय (स्टडी चालू हो या नहीं): Reels/Shorts की गिनती करता है। रोज़ की लिमिट पार हुई तो ब्लॉक।
 * 2) स्टडी सेशन के दौरान: Reels/Shorts खुलते ही बाहर निकाल देता है और YouTube पर सिर्फ़ चुने हुए चैनल चलने देता है।
 *
 * ध्यान दो: ऐप्स की view-id हर अपडेट में बदल सकती हैं। गिनती अंदाज़न है (स्वाइप के हिसाब से)।
 */
class BlockerService : AccessibilityService() {

    companion object {
        private const val IG = "com.instagram.android"
        private const val YT = "com.google.android.youtube"

        private val IG_REEL_IDS = listOf(
            "$IG:id/clips_viewer_view_pager",
            "$IG:id/clips_viewer_video_layout",
            "$IG:id/clips_video_container"
        )
        private val YT_SHORTS_IDS = listOf(
            "$YT:id/reel_recycler",
            "$YT:id/reel_player_page_container",
            "$YT:id/reel_watch_player"
        )
        private val YT_WATCH_IDS = listOf("$YT:id/watch_player")
    }

    private var lastRun = 0L
    private var noMatchSince = 0L
    private var lastBlock = 0L

    // गिनती की स्थिति
    private var inReels = false
    private var lastEventAt = 0L
    private var lastReelsSeen = 0L
    private var lastCountAt = 0L

    override fun onServiceConnected() {
        super.onServiceConnected()
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel("study_count", "Reel counter", NotificationManager.IMPORTANCE_LOW))
        postCount()
    }

    override fun onAccessibilityEvent(e: AccessibilityEvent?) {
        if (e == null) return
        val pkg = e.packageName?.toString() ?: return
        if (pkg == packageName) return
        val now = SystemClock.uptimeMillis()

        // पढ़ाई के समय पूरे ऐप ब्लॉक (चुने हुए)
        if ((pkg != IG && pkg != YT) || (pkg == IG && Plan.studyOn(this) && P2.blockApps(this).contains(IG))) {
            if (overlayView != null) hideOverlay()
            if (e.eventType == AccessibilityEvent.TYPE_VIEW_SCROLLED) return
            if (Plan.studyOn(this) && P2.blockApps(this).contains(pkg)) {
                if (now - lastRun < 400) return
                lastRun = now
                block(S.t(this, "x_toast_app"))
            }
            return
        }

        // अगला रील/शॉर्ट: स्वाइप पर स्क्रॉल इवेंट आता है
        if (e.eventType == AccessibilityEvent.TYPE_VIEW_SCROLLED) {
            if (inReels && now - lastReelsSeen < 2500) onReelScroll(e, now)
            return
        }

        if (now - lastRun < 400) return
        lastRun = now
        val root = rootInActiveWindow ?: return
        val study = Plan.studyOn(this)

        val reels = if (pkg == IG) isInstagramReels(root) else hasAnyId(root, YT_SHORTS_IDS)
        if (reels) {
            lastReelsSeen = now
            onReelsVisible(pkg, now, study)
        } else {
            inReels = false
            hideOverlay()
            if (pkg == YT && study) handleYoutubeWatch(root) else noMatchSince = 0L
        }
        lastEventAt = now
    }

    private fun isLimitReached(): Boolean =
        Prefs.limitOn(this) && Prefs.reelCount(this) >= Prefs.limit(this)

    private fun onReelsVisible(pkg: String, now: Long, study: Boolean) {
        val blockInStudy = study && (if (pkg == IG) Prefs.blockReels(this) else Prefs.blockShorts(this))
        if (blockInStudy) {
            inReels = false
            hideOverlay()
            block()
            return
        }
        if (P2.nightBlock(this) && Plan.inNight(this)) {
            inReels = false
            hideOverlay()
            block(S.t(this, "x_night_toast"))
            return
        }
        if (isLimitReached()) {
            inReels = false
            hideOverlay()
            block(S.t(this, "limit_reached"))
            return
        }
        if (!inReels || now - lastEventAt > 5000) {
            // रील्स में नया प्रवेश: पहला रील गिनो
            inReels = true
            countOne(now)
        } else {
            Prefs.addReelMs(this, minOf(now - lastEventAt, 3000L))
            showOverlay()
        }
    }

    private fun onReelScroll(e: AccessibilityEvent, now: Long) {
        val id = e.source?.viewIdResourceName ?: ""
        if (id.contains("comment", true)) return // कमेंट स्क्रॉल को मत गिनो
        if (now - lastCountAt < 700) return // एक स्वाइप = एक गिनती
        if (isLimitReached()) {
            inReels = false
            hideOverlay()
            block(S.t(this, "limit_reached"))
            return
        }
        countOne(now)
    }

    private fun countOne(now: Long) {
        lastCountAt = now
        val n = Prefs.addReel(this)
        showOverlay()
        postCount()
        if (Prefs.limitOn(this)) {
            val left = Prefs.limit(this) - n
            if (left in 1..3) {
                Toast.makeText(this, S.f(this, "n_left", left), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun isInstagramReels(root: AccessibilityNodeInfo): Boolean {
        if (hasAnyId(root, IG_REEL_IDS)) return true
        // बैकअप: नीचे का "Reels" टैब सेलेक्टेड हो
        return anyNode(root, 0) { n ->
            n.isSelected && (n.contentDescription?.toString()?.equals("Reels", true) == true)
        }
    }

    private val handler = android.os.Handler(android.os.Looper.getMainLooper())
    private val recheck = Runnable { recheckYoutube() }
    private var lastDbg = ""

    private class Check(val bad: Boolean, val msg: String, val dbg: String)

    /** YouTube का वीडियो-पेज खुला है? id का नाम अलग-अलग वर्ज़न में बदलता है, इसलिए "player/watch" वाली id भी देखते हैं। */
    private fun isWatchPage(root: AccessibilityNodeInfo): Boolean {
        if (hasAnyId(root, YT_WATCH_IDS)) return true
        return anyNode(root, 0) { n ->
            val id = n.viewIdResourceName
            id != null && id.startsWith("$YT:id/") &&
                (id.contains("watch_") || id.contains("player")) &&
                !id.contains("inline") && !id.contains("reel") && !id.contains("shorts")
        }
    }

    private fun evaluateYoutube(root: AccessibilityNodeInfo): Check {
        if (!isWatchPage(root)) return Check(false, "", "watch page: NO")
        val sb = StringBuilder()
        collectText(root, 0, sb)
        val text = sb.toString().take(2000).lowercase()

        val channels = Prefs.channels(this)
        if (channels.any { text.contains(it) }) return Check(false, "", "watch page: YES, channel allowed")
        if (!P2.detect(this)) {
            return Check(channels.isNotEmpty(), S.t(this, "toast_channel"), "watch page: YES, filter OFF")
        }
        val v = Detect.verdict(text, P2.keywords(this))
        val strict = P2.detectStrict(this)
        val msgVideo = S.t(this, "x_toast_video")

        // Gemini AI: शब्दों से पता न चले तब पूछो (या "हमेशा पूछो" चालू हो तब हर बार)
        if (P2.aiOn(this) && P2.aiKey(this).isNotEmpty() && (v == Detect.Verdict.UNKNOWN || P2.aiAlways(this))) {
            val k = Ai.keyOf(text)
            val ans = Ai.cached(k)
            if (ans != null) {
                return Check(!ans, msgVideo, "AI: " + (if (ans) "STUDY" else "OTHER") + ", keyword: $v, " + text.take(60).replace("\n", " "))
            }
            if (Ai.canAsk(k)) {
                Ai.ask(this, k, text) { handler.post { recheckYoutube() } }
                return Check(false, msgVideo, "AI: पूछ रहा हूँ…")
            }
            // AI अभी जवाब नहीं दे पा रहा (पूछा जा रहा है या गड़बड़ी): पुराने तरीके से चलो
        }
        val bad = when (v) {
            Detect.Verdict.STUDY -> false
            Detect.Verdict.ENTERTAINMENT -> true
            Detect.Verdict.UNKNOWN -> strict || channels.isNotEmpty()
        }
        val msg = if (v == Detect.Verdict.ENTERTAINMENT || strict) msgVideo else S.t(this, "toast_channel")
        return Check(bad, msg, "watch page: YES, verdict: $v, " + text.take(70).replace("\n", " "))
    }

    private fun saveDbg(d: String) {
        if (d == lastDbg) return
        lastDbg = d
        val t = java.text.SimpleDateFormat("hh:mm:ss a", java.util.Locale.getDefault()).format(java.util.Date())
        P2.setDbg(this, "$t  $d")
    }

    private fun handleYoutubeWatch(root: AccessibilityNodeInfo) {
        val r = evaluateYoutube(root)
        saveDbg(r.dbg)
        if (!r.bad) {
            noMatchSince = 0L
            handler.removeCallbacks(recheck)
            return
        }
        val now = SystemClock.uptimeMillis()
        if (noMatchSince == 0L) {
            noMatchSince = now
            handler.removeCallbacks(recheck)
            handler.postDelayed(recheck, 3500) // टाइटल लोड होने का इंतज़ार, फिर दोबारा जाँचो
        } else if (now - noMatchSince > 3500) {
            noMatchSince = 0L
            handler.removeCallbacks(recheck)
            block(r.msg)
        }
    }

    private fun recheckYoutube() {
        noMatchSince = 0L
        if (!Plan.studyOn(this)) return
        val root = rootInActiveWindow ?: return
        if (root.packageName?.toString() != YT) return
        val r = evaluateYoutube(root)
        saveDbg(r.dbg)
        if (r.bad) block(r.msg)
    }

    // ---------- स्क्रीन पर गिनती (ओवरले) और नोटिफिकेशन ----------
    private var overlayView: TextView? = null

    private fun counterText(): String {
        val n = Prefs.reelCount(this)
        return if (Prefs.limitOn(this)) "🎬 $n / ${Prefs.limit(this)}" else "🎬 $n"
    }

    private fun showOverlay() {
        if (!P2.overlay(this)) return
        try {
            val wm = getSystemService(WINDOW_SERVICE) as WindowManager
            var v = overlayView
            if (v == null) {
                v = TextView(this)
                v.textSize = 15f
                v.setTextColor(Color.WHITE)
                v.setPadding(28, 14, 28, 14)
                val bg = GradientDrawable()
                bg.cornerRadius = 60f
                bg.setColor(Color.parseColor("#CC1A1C2E"))
                v.background = bg
                val lp = WindowManager.LayoutParams(
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                        WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                        WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                    PixelFormat.TRANSLUCENT
                )
                lp.gravity = Gravity.TOP or Gravity.END
                lp.x = 24
                lp.y = (resources.displayMetrics.density * 110).toInt()
                wm.addView(v, lp)
                overlayView = v
            }
            v.text = counterText()
        } catch (_: Exception) {
        }
    }

    private fun hideOverlay() {
        val v = overlayView ?: return
        try {
            (getSystemService(WINDOW_SERVICE) as WindowManager).removeView(v)
        } catch (_: Exception) {
        }
        overlayView = null
    }

    private fun postCount() {
        val nm = getSystemService(NotificationManager::class.java)
        if (!P2.notifCount(this)) {
            nm.cancel(7)
            return
        }
        val n = Prefs.reelCount(this)
        val text = if (Prefs.limitOn(this)) S.f(this, "x_count_notif2", n, Prefs.limit(this))
        else S.f(this, "x_count_notif", n)
        val nt = NotificationCompat.Builder(this, "study_count")
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(text)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .build()
        nm.notify(7, nt)
    }

    override fun onDestroy() {
        hideOverlay()
        super.onDestroy()
    }

    private fun block(msg: String? = null) {
        val now = SystemClock.uptimeMillis()
        // 2 सेकंड में बार-बार ब्लॉक हो तो सीधे होम
        if (now - lastBlock < 2000) performGlobalAction(GLOBAL_ACTION_HOME)
        else performGlobalAction(GLOBAL_ACTION_BACK)
        lastBlock = now
        Toast.makeText(this, msg ?: S.t(this, "toast_block"), Toast.LENGTH_SHORT).show()
    }

    private fun hasAnyId(root: AccessibilityNodeInfo, ids: List<String>): Boolean =
        ids.any { root.findAccessibilityNodeInfosByViewId(it).isNotEmpty() }

    private fun anyNode(n: AccessibilityNodeInfo?, depth: Int, pred: (AccessibilityNodeInfo) -> Boolean): Boolean {
        if (n == null || depth > 25) return false
        if (pred(n)) return true
        for (i in 0 until n.childCount) {
            if (anyNode(n.getChild(i), depth + 1, pred)) return true
        }
        return false
    }

    private fun collectText(n: AccessibilityNodeInfo?, depth: Int, out: StringBuilder) {
        if (n == null || depth > 25 || out.length > 6000) return
        n.text?.let { out.append(it).append(' ') }
        n.contentDescription?.let { out.append(it).append(' ') }
        for (i in 0 until n.childCount) collectText(n.getChild(i), depth + 1, out)
    }

    override fun onInterrupt() {}
}
