package com.studyguard.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.media.RingtoneManager
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import java.io.File
import android.graphics.Typeface
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.util.Locale

/** मुख्य स्क्रीन: नीचे का मेन्यू (पढ़ाई, Reels, अलार्म, सेटिंग्स)। हर पेज की रचना StudyPage.kt और OtherPages.kt में है। */
class MainActivity : BaseActivity() {

    private val handler = Handler(Looper.getMainLooper())
    var timeTv: TextView? = null
    var fillV: View? = null
    var restV: View? = null
    var builtActive = false
    var builtBreak = false
    private var asked = false
    var tab = 0
    var full = false
    var tickHook: (() -> Unit)? = null
    private lateinit var holder: FrameLayout
    private lateinit var navHolder: LinearLayout

    private val ticker = object : Runnable {
        override fun run() {
            update()
            handler.postDelayed(this, 1000)
        }
    }

    override fun onResume() {
        super.onResume()
        p = palette(this)
        applyBars()
        try {
            Plan.rescheduleAll(this)
        } catch (_: Exception) {
        }
        build()
        handler.removeCallbacks(ticker)
        handler.post(ticker)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(ticker)
    }

    override fun build() {
        if (!asked && Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            asked = true
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        }
        tab = getSharedPreferences("studyguard", MODE_PRIVATE).getInt("tab", 0)

        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setBackgroundColor(p.bg)
        holder = FrameLayout(this)
        root.addView(holder, LinearLayout.LayoutParams(MATCH, 0, 1f))
        navHolder = LinearLayout(this)
        navHolder.orientation = LinearLayout.HORIZONTAL
        navHolder.setBackgroundColor(p.card)
        navHolder.setPadding(0, dp(8), 0, dp(8))
        root.addView(navHolder, LinearLayout.LayoutParams(MATCH, WRAP))
        setContentView(root)
        window.navigationBarColor = p.card
        showTab()
    }

    /** पेज दोबारा बनाओ (किसी बदलाव के बाद)। */
    fun showTab() {
        holder.removeAllViews()
        timeTv = null
        fillV = null
        restV = null
        tickHook = null
        builtActive = Prefs.isActive(this)
        builtBreak = Plan.onBreak(this)
        if (tab == 1 && P2.keepOn(this)) {
            window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        val body: View = when (tab) {
            0 -> studyPage()
            1 -> clockPage()
            2 -> reelsPage()
            3 -> alarmPage()
            else -> settingsPage()
        }
        val sv = ScrollView(this)
        sv.setBackgroundColor(p.bg)
        sv.addView(body)
        holder.addView(sv)
        fillNav()
    }

    fun goTab(i: Int) {
        tab = i
        getSharedPreferences("studyguard", MODE_PRIVATE).edit().putInt("tab", i).apply()
        showTab()
    }

    /** घड़ी को फुल स्क्रीन करो / वापस लाओ। */
    fun toggleFull() {
        full = !full
        navHolder.visibility = if (full) View.GONE else View.VISIBLE
        if (full) {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_FULLSCREEN or
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        } else {
            applyBars()
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (full) toggleFull() else super.onBackPressed()
    }

    // ---------- अलार्म की आवाज़ चुनना ----------
    /** kind: 0 = फोन की रिंगटोन लिस्ट, 1 = ऑडियो फाइल, 2 = दूसरे ऐप से */
    fun pickTone(kind: Int) {
        try {
            when (kind) {
                0 -> {
                    val i = Intent(RingtoneManager.ACTION_RINGTONE_PICKER)
                    i.putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM)
                    i.putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                    i.putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
                    startActivityForResult(i, 101)
                }
                1 -> {
                    val i = Intent(Intent.ACTION_OPEN_DOCUMENT)
                    i.addCategory(Intent.CATEGORY_OPENABLE)
                    i.type = "audio/*"
                    startActivityForResult(i, 102)
                }
                else -> {
                    val g = Intent(Intent.ACTION_GET_CONTENT)
                    g.addCategory(Intent.CATEGORY_OPENABLE)
                    g.type = "audio/*"
                    startActivityForResult(Intent.createChooser(g, t("x_tone_app")), 103)
                }
            }
        } catch (e: Exception) {
            Toast.makeText(this, t("x_tone_fail"), Toast.LENGTH_SHORT).show()
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode != RESULT_OK || data == null) return
        if (requestCode == 101) {
            @Suppress("DEPRECATION")
            val u = data.getParcelableExtra<Uri>(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
            if (u == null) {
                P2.setTone(this, "", "")
            } else {
                val name = try {
                    RingtoneManager.getRingtone(this, u).getTitle(this)
                } catch (e: Exception) {
                    "Ringtone"
                }
                P2.setTone(this, u.toString(), name)
            }
            Toast.makeText(this, t("x_tone_set"), Toast.LENGTH_SHORT).show()
            showTab()
        } else if (requestCode == 102 || requestCode == 103) {
            val u = data.data ?: return
            copyTone(u)
        }
    }

    /** चुनी हुई ऑडियो फाइल को ऐप के अंदर कॉपी कर लो, ताकि बाद में परमिशन की दिक्कत न आए। */
    private fun copyTone(u: Uri) {
        Thread {
            var ok = false
            var shown = "Audio"
            try {
                contentResolver.query(u, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cur ->
                    if (cur.moveToFirst()) shown = cur.getString(0) ?: "Audio"
                }
                val f = File(filesDir, "tone_" + System.currentTimeMillis())
                contentResolver.openInputStream(u)?.use { ins ->
                    f.outputStream().use { out -> ins.copyTo(out) }
                }
                if (f.length() in 1..(30L * 1024 * 1024)) {
                    val old = P2.toneUri(this)
                    if (old.startsWith("file:")) {
                        try {
                            File(Uri.parse(old).path ?: "").delete()
                        } catch (_: Exception) {
                        }
                    }
                    P2.setTone(this, Uri.fromFile(f).toString(), shown)
                    ok = true
                } else {
                    f.delete()
                }
            } catch (_: Exception) {
            }
            runOnUiThread {
                Toast.makeText(this, t(if (ok) "x_tone_set" else "x_tone_fail"), Toast.LENGTH_SHORT).show()
                if (ok) showTab()
            }
        }.start()
    }

    private fun fillNav() {
        navHolder.removeAllViews()
        val items = listOf(
            "📚" to "x_tab_study", "🕐" to "x_tab_clock", "🎬" to "x_tab_reels",
            "⏰" to "x_tab_alarm", "⚙️" to "x_tab_settings"
        )
        items.forEachIndexed { i, it ->
            val sel = i == tab
            val col = LinearLayout(this)
            col.orientation = LinearLayout.VERTICAL
            col.gravity = Gravity.CENTER
            col.setPadding(0, dp(4), 0, dp(4))
            val ic = tv(it.first, 22f)
            ic.alpha = if (sel) 1f else 0.55f
            col.addView(ic)
            val lb = tv(t(it.second), 12f, if (sel) p.accent else p.sub, sel)
            lb.gravity = Gravity.CENTER
            lb.typeface = if (sel) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
            col.addView(lb)
            col.setOnClickListener { goTab(i) }
            navHolder.addView(col, LinearLayout.LayoutParams(0, WRAP, 1f))
        }
    }

    private fun update() {
        tickHook?.invoke()
        val active = Prefs.isActive(this)
        val brk = Plan.onBreak(this)
        if (tab == 0 && (active != builtActive || brk != builtBreak)) {
            showTab()
            return
        }
        if (!active) return
        val end = if (brk) P2.breakUntil(this) else Prefs.sessionEnd(this)
        val start = if (brk) P2.breakStart(this) else Prefs.sessionStart(this)
        val now = System.currentTimeMillis()
        val left = (end - now).coerceAtLeast(0L)
        val s = left / 1000
        timeTv?.text = String.format(Locale.US, "%02d:%02d:%02d", s / 3600, (s % 3600) / 60, s % 60)
        val total = (end - start).coerceAtLeast(1L)
        val frac = ((now - start).toFloat() / total).coerceIn(0f, 1f)
        val fl = fillV?.layoutParams as? LinearLayout.LayoutParams
        val rl = restV?.layoutParams as? LinearLayout.LayoutParams
        if (fl != null && rl != null) {
            fl.weight = frac * 100f
            rl.weight = (1f - frac) * 100f
            fillV?.layoutParams = fl
            restV?.layoutParams = rl
        }
    }
}
