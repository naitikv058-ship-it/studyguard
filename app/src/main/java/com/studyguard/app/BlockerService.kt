package com.studyguard.app

import android.accessibilityservice.AccessibilityService
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Toast

/**
 * स्टडी सेशन के दौरान:
 *  - Instagram Reels और YouTube Shorts खुलते ही बाहर निकाल देता है
 *  - YouTube पर सिर्फ़ चुने हुए चैनल के वीडियो चलने देता है (अगर लिस्ट भरी है)
 *
 * ध्यान दो: ऐप्स की view-id हर अपडेट में बदल सकती हैं। अगर ब्लॉक काम न करे तो IDs अपडेट करनी पड़ेंगी।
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

    override fun onAccessibilityEvent(e: AccessibilityEvent?) {
        if (e == null) return
        if (!Prefs.isActive(this)) {
            noMatchSince = 0L
            return
        }
        val pkg = e.packageName?.toString() ?: return
        if (pkg != IG && pkg != YT) return

        val now = SystemClock.uptimeMillis()
        if (now - lastRun < 400) return
        lastRun = now

        val root = rootInActiveWindow ?: return
        if (pkg == IG) {
            if (Prefs.blockShorts(this) && isInstagramReels(root)) block()
        } else {
            handleYoutube(root)
        }
    }

    private fun isInstagramReels(root: AccessibilityNodeInfo): Boolean {
        if (hasAnyId(root, IG_REEL_IDS)) return true
        // बैकअप: नीचे का "Reels" टैब सेलेक्टेड हो
        return anyNode(root, 0) { n ->
            n.isSelected && (n.contentDescription?.toString()?.equals("Reels", true) == true)
        }
    }

    private fun handleYoutube(root: AccessibilityNodeInfo) {
        if (Prefs.blockShorts(this) && hasAnyId(root, YT_SHORTS_IDS)) {
            block()
            return
        }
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
            block("ये वीडियो पढ़ाई वाले चैनल का नहीं है")
        }
    }

    private fun block(msg: String = "पढ़ाई का टाइम है! 📚") {
        val now = SystemClock.uptimeMillis()
        // 2 सेकंड में बार-बार ब्लॉक हो तो सीधे होम
        if (now - lastBlock < 2000) performGlobalAction(GLOBAL_ACTION_HOME)
        else performGlobalAction(GLOBAL_ACTION_BACK)
        lastBlock = now
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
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
