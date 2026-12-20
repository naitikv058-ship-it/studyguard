package com.studyguard.app

import android.content.Context

/** सारे टेक्स्ट यहीं हैं। क्रम: English, हिन्दी, मराठी, বাংলা */
object S {
    val langs = listOf("en" to "English", "hi" to "हिन्दी", "mr" to "मराठी", "bn" to "বাংলা")

    private val m: Map<String, Array<String>> = mapOf(
        "hero_ready" to arrayOf("Ready to focus?", "फोकस के लिए तैयार?", "फोकस करायला तयार?", "ফোকাস করতে তৈরি?"),
        "hero_sub" to arrayOf(
            "Block distractions and stay awake while you study.",
            "पढ़ाई के समय डिस्ट्रैक्शन बंद करो और जागते रहो।",
            "अभ्यासाच्या वेळी व्यत्यय बंद करा आणि जागे राहा.",
            "পড়ার সময় বিভ্রান্তি বন্ধ করুন আর জেগে থাকুন।"
        ),
        "start_focus" to arrayOf("Start focus", "फोकस शुरू करो", "फोकस सुरू करा", "ফোকাস শুরু করুন"),
        "quick_start" to arrayOf(
            "Quick start with saved plan",
            "सेव किए प्लान से तुरंत शुरू करो",
            "सेव्ह केलेल्या प्लॅनने लगेच सुरू करा",
            "সেভ করা প্ল্যানে এখনই শুরু করুন"
        ),
        "focus_on" to arrayOf("Focus mode is ON", "फोकस मोड चालू है", "फोकस मोड चालू आहे", "ফোকাস মোড চালু আছে"),
        "time_left" to arrayOf("Time left", "बचा हुआ समय", "उरलेला वेळ", "বাকি সময়"),
        "ends_at" to arrayOf("Ends at {0}", "{0} बजे खत्म होगा", "{0} वाजता संपेल", "{0} টায় শেষ হবে"),
        "stop" to arrayOf("Stop", "रोको", "थांबवा", "থামান"),
        "stop_title" to arrayOf("Stop focus?", "फोकस रोकना है?", "फोकस थांबवायचा?", "ফোকাস থামাবেন?"),
        "stop_msg" to arrayOf(
            "Are you sure? Your exam won't wait!",
            "पक्का? एग्ज़ाम इंतज़ार नहीं करेगा!",
            "नक्की? परीक्षा थांबणार नाही!",
            "নিশ্চিত? পরীক্ষা অপেক্ষা করবে না!"
        ),
        "yes_stop" to arrayOf("Yes, stop", "हाँ, रोको", "हो, थांबवा", "হ্যাঁ, থামান"),
        "keep_going" to arrayOf("Keep going", "चालू रखो", "सुरू ठेवा", "চালিয়ে যান"),
        "my_plan" to arrayOf("Your plan", "आपका प्लान", "तुमचा प्लॅन", "আপনার প্ল্যান"),
        "edit" to arrayOf("Edit", "बदलो", "बदला", "বদলান"),
        "focus_time" to arrayOf("Focus time", "फोकस समय", "फोकस वेळ", "ফোকাস সময়"),
        "n_min" to arrayOf("{0} min", "{0} मिनट", "{0} मि.", "{0} মি."),
        "channels_label" to arrayOf("Allowed channels", "चालू रहने वाले चैनल", "परवानगी असलेले चॅनल", "অনুমোদিত চ্যানেল"),
        "all_channels" to arrayOf(
            "All YouTube (except Shorts)",
            "सारा YouTube (Shorts छोड़कर)",
            "सर्व YouTube (Shorts वगळता)",
            "সব YouTube (Shorts বাদে)"
        ),
        "blocked_label" to arrayOf("Blocked", "ब्लॉक", "ब्लॉक", "ব্লক"),
        "nothing" to arrayOf("Nothing", "कुछ नहीं", "काही नाही", "কিছু না"),
        "sleep_label" to arrayOf("Stay-awake check", "जागने का चेक", "जागे असल्याचा चेक", "জেগে থাকার চেক"),
        "every_n" to arrayOf("every {0} min", "हर {0} मिनट", "दर {0} मिनिटांनी", "প্রতি {0} মিনিটে"),
        "on" to arrayOf("ON", "चालू", "चालू", "চালু"),
        "off" to arrayOf("Off", "बंद", "बंद", "বন্ধ"),
        "acc_title" to arrayOf("Accessibility access", "Accessibility एक्सेस", "Accessibility अ‍ॅक्सेस", "Accessibility অ্যাক্সেস"),
        "acc_on" to arrayOf(
            "ON, Reels & Shorts blocker is active",
            "चालू, Reels/Shorts ब्लॉकर एक्टिव है",
            "चालू, Reels/Shorts ब्लॉकर सक्रिय आहे",
            "চালু, Reels/Shorts ব্লকার সক্রিয়"
        ),
        "acc_off" to arrayOf(
            "OFF, needed to block Reels & Shorts",
            "बंद, Reels/Shorts ब्लॉक करने के लिए ज़रूरी",
            "बंद, Reels/Shorts ब्लॉक करण्यासाठी आवश्यक",
            "বন্ধ, Reels/Shorts ব্লক করতে দরকার"
        ),
        "enable" to arrayOf("Enable", "चालू करो", "चालू करा", "চালু করুন"),
        "open" to arrayOf("Open", "खोलो", "उघडा", "খুলুন"),
        "settings" to arrayOf("Settings", "सेटिंग्स", "सेटिंग्ज", "সেটিংস"),
        "step_of" to arrayOf("Step {0} of {1}", "स्टेप {0} / {1}", "पायरी {0} / {1}", "ধাপ {0} / {1}"),
        "next" to arrayOf("Next", "आगे", "पुढे", "পরবর্তী"),
        "back" to arrayOf("Back", "पीछे", "मागे", "পেছনে"),
        "save" to arrayOf("Save", "सेव करो", "सेव्ह करा", "সেভ করুন"),
        "saved" to arrayOf("Saved ✓", "सेव हो गया ✓", "सेव्ह झाले ✓", "সেভ হয়েছে ✓"),
        "w1_title" to arrayOf(
            "How long do you want to focus?",
            "कितने मिनट फोकस करना है?",
            "किती मिनिटे फोकस करायचा आहे?",
            "কত মিনিট ফোকাস করতে চান?"
        ),
        "w1_sub" to arrayOf(
            "Pick a time. You can change it later in Settings.",
            "समय चुनो। बाद में सेटिंग्स में बदल सकते हो।",
            "वेळ निवडा. नंतर सेटिंग्जमध्ये बदलता येईल.",
            "সময় বেছে নিন। পরে সেটিংসে বদলাতে পারবেন।"
        ),
        "minutes" to arrayOf("minutes", "मिनट", "मिनिटे", "মিনিট"),
        "w2_title" to arrayOf(
            "Which YouTube channels are allowed?",
            "कौन से YouTube चैनल चलने दें?",
            "कोणते YouTube चॅनल चालू द्यायचे?",
            "কোন YouTube চ্যানেল চলবে?"
        ),
        "w2_sub" to arrayOf(
            "Only these channels will play. Leave empty to allow all (Shorts stay blocked).",
            "सिर्फ़ यही चैनल चलेंगे। खाली छोड़ो तो सब चलेंगे (Shorts फिर भी बंद)।",
            "फक्त हेच चॅनल चालतील. रिकामे सोडल्यास सर्व चालतील (Shorts तरीही बंद).",
            "শুধু এই চ্যানেলগুলো চলবে। খালি রাখলে সব চলবে (Shorts তবুও বন্ধ)।"
        ),
        "ch_hint" to arrayOf(
            "Channel name, e.g. Physics Wallah",
            "चैनल का नाम, जैसे Physics Wallah",
            "चॅनलचे नाव, उदा. Physics Wallah",
            "চ্যানেলের নাম, যেমন Physics Wallah"
        ),
        "add" to arrayOf("Add", "जोड़ो", "जोडा", "যোগ করুন"),
        "w3_title" to arrayOf("What should be blocked?", "क्या ब्लॉक करना है?", "काय ब्लॉक करायचे?", "কী ব্লক করবেন?"),
        "w3_sub" to arrayOf(
            "These close automatically during focus.",
            "फोकस के दौरान ये अपने आप बंद हो जाएँगे।",
            "फोकस दरम्यान हे आपोआप बंद होतील.",
            "ফোকাসের সময় এগুলো নিজে থেকেই বন্ধ হবে।"
        ),
        "block_reels" to arrayOf("Block Instagram Reels", "Instagram Reels ब्लॉक करो", "Instagram Reels ब्लॉक करा", "Instagram Reels ব্লক করুন"),
        "block_shorts" to arrayOf("Block YouTube Shorts", "YouTube Shorts ब्लॉक करो", "YouTube Shorts ब्लॉक करा", "YouTube Shorts ব্লক করুন"),
        "w4_title" to arrayOf("Stay-awake check", "जागने का चेक", "जागे असल्याचा चेक", "জেগে থাকার চেক"),
        "w4_sub" to arrayOf(
            "Turn your screen on every few minutes. If you don't, a loud alarm rings.",
            "हर कुछ मिनट पर स्क्रीन ऑन करो। नहीं की तो तेज़ अलार्म बजेगा।",
            "दर काही मिनिटांनी स्क्रीन चालू करा. न केल्यास मोठा अलार्म वाजेल.",
            "কয়েক মিনিট পরপর স্ক্রিন অন করুন। না করলে জোরে অ্যালার্ম বাজবে।"
        ),
        "sleep_toggle" to arrayOf("Enable stay-awake check", "जागने का चेक चालू करो", "जागे असल्याचा चेक चालू करा", "জেগে থাকার চেক চালু করুন"),
        "check_every" to arrayOf("Check every", "कितने मिनट पर चेक", "किती मिनिटांनी चेक", "কত মিনিট পরপর চেক"),
        "w5_title" to arrayOf("All set!", "सब तैयार!", "सर्व तयार!", "সব তৈরি!"),
        "w5_sub" to arrayOf("Review your plan, then start.", "प्लान देख लो, फिर शुरू करो।", "प्लॅन तपासा, मग सुरू करा.", "প্ল্যান দেখে নিন, তারপর শুরু করুন।"),
        "warn_acc" to arrayOf(
            "Accessibility is OFF. Reels & Shorts won't be blocked until you enable it.",
            "Accessibility बंद है। जब तक चालू नहीं करोगे, Reels/Shorts ब्लॉक नहीं होंगे।",
            "Accessibility बंद आहे. चालू करेपर्यंत Reels/Shorts ब्लॉक होणार नाहीत.",
            "Accessibility বন্ধ আছে। চালু না করলে Reels/Shorts ব্লক হবে না।"
        ),
        "language" to arrayOf("Language", "भाषा", "भाषा", "ভাষা"),
        "theme" to arrayOf("Theme", "थीम", "थीम", "থিম"),
        "theme_system" to arrayOf("System", "सिस्टम", "सिस्टम", "সিস্টেম"),
        "theme_light" to arrayOf("Light", "लाइट", "लाइट", "লাইট"),
        "theme_dark" to arrayOf("Dark", "डार्क", "डार्क", "ডার্ক"),
        "theme_black" to arrayOf("Black (AMOLED)", "ब्लैक (AMOLED)", "ब्लॅक (AMOLED)", "ব্ল্যাক (AMOLED)"),
        "notifications" to arrayOf("Notifications", "नोटिफिकेशन", "सूचना", "নোটিফিকেশন"),
        "n_complete" to arrayOf("Notify when session completes", "सेशन पूरा होने पर बताओ", "सेशन पूर्ण झाल्यावर सांगा", "সেশন শেষ হলে জানান"),
        "n_remind" to arrayOf("Reminder before the alarm rings", "अलार्म से पहले रिमाइंडर दो", "अलार्मपूर्वी आठवण द्या", "অ্যালার্মের আগে রিমাইন্ডার দিন"),
        "n_perm" to arrayOf("Notification permission", "नोटिफिकेशन परमिशन", "सूचना परवानगी", "নোটিফিকেশন অনুমতি"),
        "permissions" to arrayOf("Permissions", "परमिशन", "परवानग्या", "অনুমতি"),
        "battery" to arrayOf("Battery: set to Unrestricted", "बैटरी: Unrestricted करो", "बॅटरी: Unrestricted करा", "ব্যাটারি: Unrestricted করুন"),
        "edit_plan" to arrayOf("Edit focus plan", "फोकस प्लान बदलो", "फोकस प्लॅन बदला", "ফোকাস প্ল্যান বদলান"),
        "alarm_title" to arrayOf("Wake up! Time to study ⏰", "उठो! पढ़ाई का टाइम है ⏰", "उठा! अभ्यासाची वेळ झाली ⏰", "উঠুন! পড়ার সময় ⏰"),
        "alarm_note" to arrayOf(
            "Solve the sum to stop the alarm",
            "अलार्म बंद करने के लिए सवाल हल करो",
            "अलार्म बंद करण्यासाठी गणित सोडवा",
            "অ্যালার্ম বন্ধ করতে অঙ্কটি করুন"
        ),
        "alarm_btn" to arrayOf("Stop alarm", "अलार्म बंद करो", "अलार्म बंद करा", "অ্যালার্ম বন্ধ করুন"),
        "alarm_hint" to arrayOf("Answer", "जवाब", "उत्तर", "উত্তর"),
        "wrong" to arrayOf("Wrong! Try again", "गलत! फिर से कोशिश करो", "चूक! पुन्हा प्रयत्न करा", "ভুল! আবার চেষ্টা করুন"),
        "fg_title" to arrayOf("Focus mode is on 📚", "फोकस मोड चालू है 📚", "फोकस मोड चालू आहे 📚", "ফোকাস মোড চালু 📚"),
        "fg_text" to arrayOf(
            "Stay on your studies. Reels & Shorts are blocked.",
            "पढ़ाई पर ध्यान दो। Reels/Shorts बंद हैं।",
            "अभ्यासावर लक्ष द्या. Reels/Shorts बंद आहेत.",
            "পড়ায় মন দিন। Reels/Shorts বন্ধ।"
        ),
        "remind_title" to arrayOf("Are you awake? 👀", "जाग रहे हो? 👀", "जागे आहात का? 👀", "জেগে আছেন? 👀"),
        "remind_text" to arrayOf(
            "Turn on your screen within 2 minutes or the alarm will ring.",
            "2 मिनट में स्क्रीन ऑन करो, वरना अलार्म बजेगा।",
            "2 मिनिटांत स्क्रीन चालू करा, नाहीतर अलार्म वाजेल.",
            "২ মিনিটের মধ্যে স্ক্রিন অন করুন, নইলে অ্যালার্ম বাজবে।"
        ),
        "done_title" to arrayOf("Focus session complete 🎉", "फोकस सेशन पूरा हुआ 🎉", "फोकस सेशन पूर्ण झाले 🎉", "ফোকাস সেশন শেষ 🎉"),
        "done_text" to arrayOf("Great job! Take a short break.", "शाबाश! थोड़ा ब्रेक लो।", "शाब्बास! थोडा ब्रेक घ्या.", "দারুণ! একটু বিরতি নিন।"),
        "toast_block" to arrayOf("Study time! 📚", "पढ़ाई का टाइम है! 📚", "अभ्यासाची वेळ! 📚", "পড়ার সময়! 📚"),
        "toast_channel" to arrayOf(
            "This video isn't from an allowed channel",
            "ये वीडियो पढ़ाई वाले चैनल का नहीं है",
            "हा व्हिडिओ परवानगी असलेल्या चॅनलचा नाही",
            "এই ভিডিও অনুমোদিত চ্যানেলের নয়"
        ),
        "w0_title" to arrayOf("Which class are you in?", "आप किस क्लास में हो?", "तुम्ही कोणत्या इयत्तेत आहात?", "আপনি কোন ক্লাসে পড়েন?"),
        "w0_sub" to arrayOf(
            "We'll suggest a study time that fits you.",
            "हम आपके हिसाब से पढ़ाई का समय सुझाएँगे।",
            "आम्ही तुमच्यासाठी योग्य अभ्यास वेळ सुचवू.",
            "আমরা আপনার জন্য উপযুক্ত পড়ার সময় সুপারিশ করব।"
        ),
        "class_n" to arrayOf("Class {0}", "कक्षा {0}", "इयत्ता {0}", "ক্লাস {0}"),
        "board" to arrayOf("Board", "बोर्ड", "बोर्ड", "বোর্ড"),
        "college" to arrayOf("College / Other", "कॉलेज / अन्य", "कॉलेज / इतर", "কলেজ / অন্যান্য"),
        "class_label" to arrayOf("Class", "क्लास", "इयत्ता", "ক্লাস"),
        "limit_title" to arrayOf(
            "Daily Reels & Shorts limit",
            "रोज़ की Reels/Shorts लिमिट",
            "रोजची Reels/Shorts मर्यादा",
            "দৈনিক Reels/Shorts সীমা"
        ),
        "limit_sub" to arrayOf(
            "Works all day, even outside study time. After the limit, Reels & Shorts stay blocked until midnight.",
            "पूरे दिन लागू, पढ़ाई के समय के बाहर भी। लिमिट पूरी होने पर आधी रात तक Reels/Shorts बंद रहेंगे।",
            "दिवसभर लागू, अभ्यासाच्या वेळेबाहेरही. मर्यादा संपल्यावर मध्यरात्रीपर्यंत Reels/Shorts बंद राहतील.",
            "সারাদিন প্রযোজ্য, পড়ার সময়ের বাইরেও। সীমা শেষ হলে মধ্যরাত পর্যন্ত Reels/Shorts বন্ধ থাকবে।"
        ),
        "limit_toggle" to arrayOf("Enable daily limit", "रोज़ की लिमिट चालू करो", "रोजची मर्यादा चालू करा", "দৈনিক সীমা চালু করুন"),
        "limit_per_day" to arrayOf("Allowed per day", "रोज़ कितनी देख सकते हो", "दररोज किती पाहू शकता", "প্রতিদিন কতগুলো দেখতে পারবেন"),
        "limit_locked" to arrayOf(
            "Today's limit is already reached, so it is locked until tomorrow 🔒",
            "आज की लिमिट पूरी हो चुकी है, इसलिए कल तक बदल नहीं सकते 🔒",
            "आजची मर्यादा संपली आहे, म्हणून उद्यापर्यंत बदलता येणार नाही 🔒",
            "আজকের সীমা শেষ, তাই কাল পর্যন্ত বদলানো যাবে না 🔒"
        ),
        "n_reels" to arrayOf("{0} reels", "{0} रील", "{0} रील्स", "{0}টি রিল"),
        "limit_label" to arrayOf("Daily limit", "रोज़ की लिमिट", "रोजची मर्यादा", "দৈনিক সীমা"),
        "today_reels" to arrayOf("Reels & Shorts today", "आज की Reels/Shorts", "आजच्या Reels/Shorts", "আজকের Reels/Shorts"),
        "watched_of" to arrayOf("{0} / {1}", "{0} / {1}", "{0} / {1}", "{0} / {1}"),
        "watched_n" to arrayOf("{0} watched", "{0} देखी", "{0} पाहिल्या", "{0}টি দেখা হয়েছে"),
        "time_spent" to arrayOf("Time spent: {0} min", "समय: {0} मिनट", "वेळ: {0} मिनिटे", "সময়: {0} মিনিট"),
        "limit_reached" to arrayOf(
            "Daily limit reached. Reels & Shorts unlock tomorrow 🔒",
            "आज की लिमिट पूरी। Reels/Shorts कल खुलेंगे 🔒",
            "आजची मर्यादा संपली. Reels/Shorts उद्या सुरू होतील 🔒",
            "আজকের সীমা শেষ। Reels/Shorts কাল খুলবে 🔒"
        ),
        "n_left" to arrayOf("Only {0} left today", "आज सिर्फ़ {0} बची हैं", "आज फक्त {0} उरल्या", "আজ আর মাত্র {0}টি বাকি"),
        "last7" to arrayOf("Last 7 days", "पिछले 7 दिन", "मागील 7 दिवस", "গত ৭ দিন"),
        "streak" to arrayOf("{0}-day streak 🔥", "{0} दिन की स्ट्रीक 🔥", "{0} दिवसांची स्ट्रीक 🔥", "{0} দিনের স্ট্রিক 🔥"),
        "focus_today" to arrayOf("Focused today: {0} min", "आज का फोकस: {0} मिनट", "आजचा फोकस: {0} मिनिटे", "আজকের ফোকাস: {0} মিনিট"),
        "exam_days" to arrayOf("{0} days to your exam 📅", "एग्ज़ाम में {0} दिन बाकी 📅", "परीक्षेला {0} दिवस बाकी 📅", "পরীক্ষার আর {0} দিন বাকি 📅"),
        "exam_today" to arrayOf("Exam day! All the best 🍀", "आज एग्ज़ाम है! ऑल द बेस्ट 🍀", "आज परीक्षा आहे! शुभेच्छा 🍀", "আজ পরীক্ষা! শুভকামনা 🍀"),
        "exam_date" to arrayOf("Exam date", "एग्ज़ाम की तारीख", "परीक्षेची तारीख", "পরীক্ষার তারিখ"),
        "not_set" to arrayOf("Not set", "सेट नहीं है", "सेट नाही", "সেট নেই"),
        "set" to arrayOf("Set", "सेट करो", "सेट करा", "সেট করুন"),
        "clear" to arrayOf("Clear", "हटाओ", "काढा", "মুছুন"),
        "profile" to arrayOf("Study profile", "स्टडी प्रोफ़ाइल", "अभ्यास प्रोफाइल", "স্টাডি প্রোফাইল"),
        "strict" to arrayOf(
            "Strict mode: solve a sum to stop focus",
            "स्ट्रिक्ट मोड: फोकस रोकने के लिए सवाल हल करो",
            "स्ट्रिक्ट मोड: फोकस थांबवण्यासाठी गणित सोडवा",
            "স্ট্রিক্ট মোড: ফোকাস থামাতে অঙ্ক করুন"
        ),
        "strict_msg" to arrayOf("Solve to stop: {0} = ?", "रोकने के लिए हल करो: {0} = ?", "थांबवण्यासाठी सोडवा: {0} = ?", "থামাতে সমাধান করুন: {0} = ?")
    )

    val classes = listOf(6, 7, 8, 9, 10, 11, 12, 13, 14)

    fun classLabel(c: Context, v: Int): String = when (v) {
        13 -> "JEE / NEET"
        14 -> t(c, "college")
        10, 12 -> f(c, "class_n", v) + " (" + t(c, "board") + ")"
        in 6..12 -> f(c, "class_n", v)
        else -> t(c, "not_set")
    }

    private fun index(c: Context): Int {
        val i = langs.indexOfFirst { it.first == Prefs.lang(c) }
        return if (i < 0) 1 else i
    }

    /** v1.3 के नए टेक्स्ट सिर्फ़ English + हिन्दी में हैं: मराठी -> हिन्दी, बंगाली -> English */
    fun t(c: Context, k: String): String {
        val i = index(c)
        val a = m[k]
        if (a != null) return a.getOrNull(i) ?: k
        val b = S2.m[k] ?: return k
        return b.getOrNull(if (i == 0) 0 else if (i == 3) 0 else 1) ?: k
    }

    fun f(c: Context, k: String, vararg a: Any): String {
        var s = t(c, k)
        a.forEachIndexed { i, v -> s = s.replace("{" + i + "}", v.toString()) }
        return s
    }
}
