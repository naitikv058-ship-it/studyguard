package com.studyguard.app

import android.accessibilityservice.AccessibilityService
import android.os.SystemClock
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

    override fun onAccessibilityEvent(e: AccessibilityEvent?) {
        if (e == null) return
        val pkg = e.packageName?.toString() ?: return
        if (pkg != IG && pkg != YT) return
        val now = SystemClock.uptimeMillis()

        // अगला रील/शॉर्ट: स्वाइप पर स्क्रॉल इवेंट आता है
        if (e.eventType == AccessibilityEvent.TYPE_VIEW_SCROLLED) {
            if (inReels && now - lastReelsSeen < 2500) onReelScroll(e, now)
            return
        }

        if (now - lastRun < 400) return
        lastRun = now
        val root = rootInActiveWindow ?: return
        val study = Prefs.isActive(this)

        val reels = if (pkg == IG) isInstagramReels(root) else hasAnyId(root, YT_SHORTS_IDS)
        if (reels) {
            lastReelsSeen = now
            onReelsVisible(pkg, now, study)
        } else {
            inReels = false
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
            block()
            return
        }
        if (isLimitReached()) {
            inReels = false
            block(S.t(this, "limit_reached"))
            return
        }
        if (!inReels || now - lastEventAt > 5000) {
            // रील्स में नया प्रवेश: पहला रील गिनो
            inReels = true
            countOne(now)
        } else {
            Prefs.addReelMs(this, minOf(now - lastEventAt, 3000L))
        }
    }

    private fun onReelScroll(e: AccessibilityEvent, now: Long) {
        val id = e.source?.viewIdResourceName ?: ""
        if (id.contains("comment", true)) return // कमेंट स्क्रॉल को मत गिनो
        if (now - lastCountAt < 700) return // एक स्वाइप = एक गिनती
        if (isLimitReached()) {
            inReels = false
            block(S.t(this, "limit_reached"))
            return
        }
        countOne(now)
    }

    private fun countOne(now: Long) {
        lastCountAt = now
        val n = Prefs.addReel(this)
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

    private fun handleYoutubeWatch(root: AccessibilityNodeInfo) {
        val allowed = Prefs.channels(this)
        if (allowed.isEmpty() || !hasAnyId(root, YT_WATCH_IDS)) {
            noMatchSince = 0L
            return
        }
        // वॉच पेज खुला है: देखो चुना हुआ चैनल दिख रहा है या नहीं
        val sb = StringBuilder()
        collectText(root, 0, sb)
        val text = sb.toString().lowercase()
        if (allowed.any { text.contains(it) }) {
            noMatchSince = 0L
            return
        }
        val now = SystemClock.uptimeMillis()
        if (noMatchSince == 0L) {
            noMatchSince = now
        } else if (now - noMatchSince > 4000) { // चैनल का नाम लोड होने के लिए 4 सेकंड
            noMatchSince = 0L
            block(S.t(this, "toast_channel"))
        }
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
