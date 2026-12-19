package com.studyguard.app

import android.app.Activity
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.res.ColorStateList
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.TextView
import androidx.core.app.NotificationCompat

val MATCH = ViewGroup.LayoutParams.MATCH_PARENT
val WRAP = ViewGroup.LayoutParams.WRAP_CONTENT

/** रंगों का सेट (थीम)। */
class Pal(
    val bg: Int,
    val card: Int,
    val text: Int,
    val sub: Int,
    val accent: Int,
    val accent2: Int,
    val track: Int,
    val light: Boolean
)

fun palette(c: Context): Pal {
    var mode = Prefs.theme(c)
    if (mode == 0) {
        val night = (c.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
        mode = if (night) 2 else 1
    }
    return when (mode) {
        1 -> Pal(
            Color.parseColor("#F3F5FB"), Color.parseColor("#FFFFFF"), Color.parseColor("#101828"),
            Color.parseColor("#667085"), Color.parseColor("#4F46E5"), Color.parseColor("#9333EA"),
            Color.parseColor("#D0D5DD"), true
        )
        3 -> Pal(
            Color.parseColor("#000000"), Color.parseColor("#111113"), Color.parseColor("#FFFFFF"),
            Color.parseColor("#9AA0AA"), Color.parseColor("#7C83FF"), Color.parseColor("#B26BFF"),
            Color.parseColor("#3A3A40"), false
        )
        else -> Pal(
            Color.parseColor("#0E1224"), Color.parseColor("#1A2038"), Color.parseColor("#F2F4F8"),
            Color.parseColor("#98A2B3"), Color.parseColor("#7C83FF"), Color.parseColor("#B26BFF"),
            Color.parseColor("#3B4366"), false
        )
    }
}

fun rbg(c: Context, color: Int, radiusDp: Int, stroke: Int? = null): GradientDrawable {
    val d = GradientDrawable()
    val density = c.resources.displayMetrics.density
    d.setColor(color)
    d.cornerRadius = radiusDp * density
    if (stroke != null) d.setStroke(density.toInt().coerceAtLeast(1), stroke)
    return d
}

fun grad(c: Context, p: Pal, radiusDp: Int): GradientDrawable {
    val d = GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(p.accent, p.accent2))
    d.cornerRadius = radiusDp * c.resources.displayMetrics.density
    return d
}

fun isA11yOn(c: Context): Boolean {
    val enabled = Settings.Secure.getString(c.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
        ?: return false
    return enabled.contains(c.packageName + "/")
}

/** सारी स्क्रीन की बेस क्लास: थीम, भाषा और बने-बनाए व्यू। */
abstract class BaseActivity : Activity() {
    lateinit var p: Pal

    fun t(k: String): String = S.t(this, k)
    fun f(k: String, vararg a: Any): String = S.f(this, k, *a)
    fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    abstract fun build()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        p = palette(this)
        applyBars()
        build()
    }

    fun applyBars() {
        window.statusBarColor = p.bg
        window.navigationBarColor = p.bg
        var flags = window.decorView.systemUiVisibility
        flags = if (p.light) {
            flags or View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        } else {
            flags and View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR.inv() and View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR.inv()
        }
        window.decorView.systemUiVisibility = flags
    }

    fun tv(text: String, size: Float = 16f, color: Int = p.text, bold: Boolean = false): TextView {
        val v = TextView(this)
        v.text = text
        v.textSize = size
        v.setTextColor(color)
        if (bold) v.typeface = Typeface.DEFAULT_BOLD
        return v
    }

    fun lp(w: Int, h: Int, top: Int = 0, weight: Float = 0f): LinearLayout.LayoutParams {
        val l = LinearLayout.LayoutParams(w, h, weight)
        l.topMargin = dp(top)
        return l
    }

    fun card(): LinearLayout {
        val l = LinearLayout(this)
        l.orientation = LinearLayout.VERTICAL
        l.setPadding(dp(18), dp(16), dp(18), dp(16))
        l.background = rbg(this, p.card, 20)
        return l
    }

    fun btn(text: String, primary: Boolean = true, onClick: () -> Unit): TextView {
        val v = TextView(this)
        v.text = text
        v.textSize = 16f
        v.gravity = Gravity.CENTER
        v.typeface = Typeface.DEFAULT_BOLD
        v.setPadding(dp(20), dp(15), dp(20), dp(15))
        if (primary) {
            v.setTextColor(Color.WHITE)
            v.background = grad(this, p, 16)
        } else {
            v.setTextColor(p.accent)
            v.background = rbg(this, Color.TRANSPARENT, 16, p.accent)
        }
        v.setOnClickListener { onClick() }
        return v
    }

    fun chip(text: String, selected: Boolean, onClick: () -> Unit): TextView {
        val v = TextView(this)
        v.text = text
        v.textSize = 15f
        v.gravity = Gravity.CENTER
        v.setPadding(dp(10), dp(12), dp(10), dp(12))
        if (selected) {
            v.setTextColor(Color.WHITE)
            v.typeface = Typeface.DEFAULT_BOLD
            v.background = grad(this, p, 14)
        } else {
            v.setTextColor(p.text)
            v.background = rbg(this, p.card, 14, p.track)
        }
        v.setOnClickListener { onClick() }
        return v
    }

    /** चिप्स की ग्रिड: हर पंक्ति में perRow चिप्स। */
    fun chipGrid(items: List<Pair<String, Boolean>>, perRow: Int, onClick: (Int) -> Unit): LinearLayout {
        val g = LinearLayout(this)
        g.orientation = LinearLayout.VERTICAL
        var row: LinearLayout? = null
        items.forEachIndexed { i, item ->
            if (i % perRow == 0) {
                val r = LinearLayout(this)
                r.orientation = LinearLayout.HORIZONTAL
                g.addView(r, lp(MATCH, WRAP, 10))
                row = r
            }
            val lpp = LinearLayout.LayoutParams(0, WRAP, 1f)
            if (i % perRow < perRow - 1) lpp.rightMargin = dp(8)
            row!!.addView(chip(item.first, item.second) { onClick(i) }, lpp)
        }
        return g
    }

    fun switchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit): LinearLayout {
        val row = LinearLayout(this)
        row.orientation = LinearLayout.HORIZONTAL
        row.gravity = Gravity.CENTER_VERTICAL
        row.setPadding(0, dp(8), 0, dp(8))
        row.addView(tv(label, 16f), lp(0, WRAP, 0, 1f))
        val sw = Switch(this)
        sw.isChecked = checked
        val states = arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf())
        sw.thumbTintList = ColorStateList(states, intArrayOf(Color.WHITE, Color.parseColor("#B0B7C3")))
        sw.trackTintList = ColorStateList(states, intArrayOf(p.accent, p.track))
        sw.setOnCheckedChangeListener { _, v -> onChange(v) }
        row.addView(sw)
        return row
    }

    /** छोटा लेबल + नीचे मोटा वैल्यू। */
    fun info(label: String, value: String): LinearLayout {
        val l = LinearLayout(this)
        l.orientation = LinearLayout.VERTICAL
        l.setPadding(0, dp(10), 0, 0)
        l.addView(tv(label, 13f, p.sub))
        l.addView(tv(value, 16f, p.text, true))
        return l
    }
}

/** नोटिफिकेशन चैनल और संदेश। */
object Notify {
    fun channels(c: Context) {
        val nm = c.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel("study_fg", "Study mode", NotificationManager.IMPORTANCE_LOW))
        val alarm = NotificationChannel("study_alarm", "Wake-up alarm", NotificationManager.IMPORTANCE_HIGH)
        alarm.setSound(null, null)
        nm.createNotificationChannel(alarm)
        nm.createNotificationChannel(NotificationChannel("study_remind", "Stay-awake reminder", NotificationManager.IMPORTANCE_HIGH))
        nm.createNotificationChannel(NotificationChannel("study_done", "Session complete", NotificationManager.IMPORTANCE_DEFAULT))
    }

    fun remind(c: Context) {
        if (!Prefs.notifRemind(c)) return
        channels(c)
        val n = NotificationCompat.Builder(c, "study_remind")
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(S.t(c, "remind_title"))
            .setContentText(S.t(c, "remind_text"))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .build()
        c.getSystemService(NotificationManager::class.java).notify(3, n)
    }

    fun complete(c: Context) {
        if (!Prefs.notifComplete(c)) return
        channels(c)
        val n = NotificationCompat.Builder(c, "study_done")
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(S.t(c, "done_title"))
            .setContentText(S.t(c, "done_text"))
            .setAutoCancel(true)
            .build()
        c.getSystemService(NotificationManager::class.java).notify(4, n)
    }
}
