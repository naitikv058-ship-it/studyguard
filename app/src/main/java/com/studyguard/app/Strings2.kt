package com.studyguard.app

/** v1.3 के नए टेक्स्ट: क्रम English, हिन्दी */
object S2 {
    val m: Map<String, Array<String>> = mapOf(
        "x_tab_clock" to arrayOf("Clock", "घड़ी"),
        "x_studied_now" to arrayOf("Studying: {0} min in this session", "इस सेशन में पढ़ाई: {0} मिनट"),
        "x_no_session" to arrayOf("No study session running", "अभी पढ़ाई का सेशन चालू नहीं"),
        "x_keep_on" to arrayOf("Keep screen on in Clock", "घड़ी खुली हो तो स्क्रीन चालू रखो"),
        "x_tap_full" to arrayOf("Tap the clock for full screen", "फुल स्क्रीन के लिए घड़ी पर टैप करो"),
        "x_block_edit" to arrayOf("✏️ Change what to block & permissions", "✏️ क्या ब्लॉक करना है और परमिशन बदलो"),
        "x_block_title" to arrayOf("Blocking & permissions", "ब्लॉक और परमिशन"),
        "x_limit_type" to arrayOf("Type your own number", "अपना नंबर लिखो"),
        "x_limit_hint" to arrayOf("Reels per day (1 to 1000)", "दिन में कितनी Reels (1 से 1000)"),
        "x_tone_title" to arrayOf("Alarm sound", "अलार्म की आवाज़"),
        "x_tone_default" to arrayOf("Phone's default alarm sound", "फोन की डिफ़ॉल्ट अलार्म आवाज़"),
        "x_tone_list" to arrayOf("Phone ringtones", "फोन की रिंगटोन"),
        "x_tone_file" to arrayOf("Audio file", "ऑडियो फाइल"),
        "x_tone_app" to arrayOf("From another app", "दूसरे ऐप से"),
        "x_tone_reset" to arrayOf("Use default sound", "डिफ़ॉल्ट आवाज़ लगाओ"),
        "x_tone_test" to arrayOf("▶ Play 5 sec test", "▶ 5 सेकंड टेस्ट सुनो"),
        "x_tone_hint" to arrayOf(
            "Pick any song: from Files, Musicly, or any app that shares audio. It plays for every alarm.",
            "कोई भी गाना चुनो: Files, Musicly या ऑडियो शेयर करने वाले किसी भी ऐप से। हर अलार्म में यही बजेगा।"
        ),
        "x_tone_set" to arrayOf("Alarm sound changed", "अलार्म की आवाज़ बदल गई"),
        "x_tone_fail" to arrayOf("Could not use that file", "वो फाइल नहीं लग पाई"),
        "x_dbg_title" to arrayOf("Last YouTube check", "आख़िरी YouTube जाँच"),
        "x_dbg_none" to arrayOf("Nothing yet. Open a YouTube video in study time.", "अभी कुछ नहीं। पढ़ाई के समय YouTube पर कोई वीडियो खोलो।"),
        "x_tab_study" to arrayOf("Study", "पढ़ाई"),
        "x_tab_reels" to arrayOf("Reels", "रील्स"),
        "x_tab_alarm" to arrayOf("Alarm", "अलार्म"),
        "x_tab_settings" to arrayOf("Settings", "सेटिंग्स"),

        "x_sched_title" to arrayOf("Daily study time", "रोज़ का पढ़ाई का समय"),
        "x_sched_sub" to arrayOf(
            "Pick from and to time. Every day an alarm rings when study starts, and distractions stay blocked until it ends.",
            "से और तक का समय चुनो। रोज़ पढ़ाई शुरू होते ही अलार्म बजेगा और खत्म होने तक डिस्ट्रैक्शन बंद रहेगा।"
        ),
        "x_sched_add" to arrayOf("+ Add study time", "+ पढ़ाई का समय जोड़ो"),
        "x_sched_none" to arrayOf("No study time added yet.", "अभी कोई समय नहीं जोड़ा।"),
        "x_pick_start" to arrayOf("Study starts at", "पढ़ाई कितने बजे शुरू?"),
        "x_pick_end" to arrayOf("Study ends at", "पढ़ाई कितने बजे खत्म?"),
        "x_locked_now" to arrayOf("🔒 Locked until {0}. Can't be stopped early.", "🔒 {0} तक लॉक है। बीच में रोक नहीं सकते।"),
        "x_lock_toggle" to arrayOf("Lock: can't stop in the middle of study time", "लॉक: पढ़ाई के समय बीच में रोक नहीं सकते"),
        "x_study_now" to arrayOf("Study time is on", "पढ़ाई का समय चालू है"),
        "x_one_time" to arrayOf("One-time timer", "एक बार का टाइमर"),
        "x_delete" to arrayOf("Delete", "हटाओ"),
        "x_ok" to arrayOf("OK", "ठीक है"),
        "x_cancel" to arrayOf("Cancel", "रद्द करो"),

        "x_smart_title" to arrayOf("Smart video filter", "स्मार्ट वीडियो फिल्टर"),
        "x_smart_sub" to arrayOf(
            "Reads the video title and channel on YouTube and guesses if it is study or not. You don't need to type channel names. It is a keyword guess, not perfect.",
            "YouTube पर वीडियो का टाइटल और चैनल पढ़कर अंदाज़ा लगाता है कि पढ़ाई का है या नहीं। चैनल का नाम लिखना ज़रूरी नहीं। ये शब्दों से अंदाज़ा है, 100% सही नहीं।"
        ),
        "x_smart_on" to arrayOf("Detect study videos", "पढ़ाई वाले वीडियो पहचानो"),
        "x_smart_strict" to arrayOf("Strict: block anything not clearly study", "सख़्त: जो साफ़ पढ़ाई का न दिखे वो ब्लॉक"),
        "x_smart_kw" to arrayOf("Extra study words (comma separated)", "पढ़ाई के अपने शब्द (कॉमा से अलग)"),
        "x_kw_hint" to arrayOf("e.g. kota, rbse, pw", "जैसे: kota, rbse, pw"),
        "x_apps_title" to arrayOf("Block whole apps in study time", "पढ़ाई के समय पूरे ऐप ब्लॉक"),
        "x_toast_app" to arrayOf("Study time: app blocked", "पढ़ाई का समय है: ऐप बंद"),
        "x_toast_video" to arrayOf("This doesn't look like a study video", "ये पढ़ाई का वीडियो नहीं लगता"),
        "x_night_toast" to arrayOf("It's sleep time. Reels blocked", "सोने का समय है। Reels बंद"),

        "x_sw_title" to arrayOf("Sleep & wake", "सोना और उठना"),
        "x_sw_on" to arrayOf("Sleep & wake alarms on", "सोने-उठने के अलार्म चालू"),
        "x_sleep_at" to arrayOf("Sleep at", "सोने का समय"),
        "x_wake_at" to arrayOf("Wake up at", "उठने का समय"),
        "x_night_block" to arrayOf("Block Reels/Shorts from sleep to wake time", "सोने से उठने तक Reels/Shorts बंद"),
        "x_alarms" to arrayOf("My alarms", "मेरे अलार्म"),
        "x_alarm_add" to arrayOf("+ Add alarm", "+ अलार्म जोड़ो"),
        "x_alarm_none" to arrayOf("No alarms yet.", "अभी कोई अलार्म नहीं।"),
        "x_alarm_label" to arrayOf("Name (optional)", "नाम (ज़रूरी नहीं)"),
        "x_alarm_default" to arrayOf("Alarm", "अलार्म"),
        "x_daily" to arrayOf("Every day", "रोज़"),
        "x_ring_study" to arrayOf("Study time! Start now 📚", "पढ़ाई का समय! अभी शुरू करो 📚"),
        "x_ring_wake" to arrayOf("Wake up! ⏰", "उठो! ⏰"),
        "x_bed_title" to arrayOf("Time to sleep 😴", "सोने का समय 😴"),
        "x_bed_text" to arrayOf("Put the phone down. Good sleep = good marks.", "फोन रखो और सो जाओ। अच्छी नींद = अच्छे नंबर।"),

        "x_count_notif" to arrayOf("Today's Reels: {0}", "आज की Reels: {0}"),
        "x_count_notif2" to arrayOf("Today's Reels: {0} / {1}", "आज की Reels: {0} / {1}"),
        "x_overlay" to arrayOf("Show Reel counter on screen", "स्क्रीन पर Reel की गिनती दिखाओ"),
        "x_notifcount" to arrayOf("Show count in notification bar", "नोटिफिकेशन में गिनती दिखाओ"),
        "x_reels_note" to arrayOf(
            "Counted in Instagram and YouTube, even when study mode is off.",
            "Instagram और YouTube में गिनती होती है, स्टडी मोड बंद हो तब भी।"
        )
    )
}
