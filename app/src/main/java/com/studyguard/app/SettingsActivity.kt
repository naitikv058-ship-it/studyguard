package com.studyguard.app

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.PowerManager
import android.provider.Settings
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

/** सेटिंग्स: भाषा, थीम, नोटिफिकेशन, परमिशन, प्लान बदलना। */
class SettingsActivity : BaseActivity() {

    override fun onResume() {
        super.onResume()
        p = palette(this)
        applyBars()
        build()
    }

    override fun build() {
        val col = LinearLayout(this)
        col.orientation = LinearLayout.VERTICAL
        col.setPadding(dp(20), dp(24), dp(20), dp(32))

        val head = LinearLayout(this)
        head.orientation = LinearLayout.HORIZONTAL
        head.gravity = Gravity.CENTER_VERTICAL
        val back = tv("←", 28f)
        back.setPadding(0, 0, dp(16), 0)
        back.setOnClickListener { finish() }
        head.addView(back)
        head.addView(tv(t("settings"), 26f, p.text, true))
        col.addView(head)

        // भाषा
        val lc = card()
        lc.addView(tv(t("language"), 18f, p.text, true))
        val cur = Prefs.lang(this)
        lc.addView(
            chipGrid(S.langs.map { it.second to (it.first == cur) }, 2) { i ->
                Prefs.setLang(this, S.langs[i].first)
                recreate()
            }
        )
        col.addView(lc, lp(MATCH, WRAP, 18))

        // थीम
        val tc = card()
        tc.addView(tv(t("theme"), 18f, p.text, true))
        val names = listOf(t("theme_system"), t("theme_light"), t("theme_dark"), t("theme_black"))
        val curTheme = Prefs.theme(this)
        tc.addView(
            chipGrid(names.mapIndexed { i, n -> n to (i == curTheme) }, 2) { i ->
                Prefs.setTheme(this, i)
                recreate()
            }
        )
        col.addView(tc, lp(MATCH, WRAP, 14))

        // नोटिफिकेशन
        val nc = card()
        nc.addView(tv(t("notifications"), 18f, p.text, true))
        nc.addView(switchRow(t("n_complete"), Prefs.notifComplete(this)) { Prefs.setNotifComplete(this, it) })
        nc.addView(switchRow(t("n_remind"), Prefs.notifRemind(this)) { Prefs.setNotifRemind(this, it) })
        val notifOn = getSystemService(NotificationManager::class.java).areNotificationsEnabled()
        nc.addView(permRow(t("n_perm"), notifOn, t("open")) {
            val i = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
            i.putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
            startActivity(i)
        })
        col.addView(nc, lp(MATCH, WRAP, 14))

        // परमिशन
        val pc = card()
        pc.addView(tv(t("permissions"), 18f, p.text, true))
        pc.addView(permRow(t("acc_title"), isA11yOn(this), t("enable")) {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        })
        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        pc.addView(permRow(t("battery"), pm.isIgnoringBatteryOptimizations(packageName), t("open")) {
            startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
        })
        col.addView(pc, lp(MATCH, WRAP, 14))

        // प्लान
        col.addView(btn(t("edit_plan")) {
            val i = Intent(this, WizardActivity::class.java)
            i.putExtra("edit", true)
            startActivity(i)
        }, lp(MATCH, WRAP, 18))

        val ver = tv("StudyGuard v1.1", 12f, p.sub)
        ver.gravity = Gravity.CENTER
        col.addView(ver, lp(MATCH, WRAP, 18))

        val sv = ScrollView(this)
        sv.setBackgroundColor(p.bg)
        sv.addView(col)
        setContentView(sv)
    }

    private fun permRow(title: String, ok: Boolean, action: String, onClick: () -> Unit): LinearLayout {
        val row = LinearLayout(this)
        row.orientation = LinearLayout.HORIZONTAL
        row.gravity = Gravity.CENTER_VERTICAL
        row.setPadding(0, dp(10), 0, dp(4))
        val left = LinearLayout(this)
        left.orientation = LinearLayout.VERTICAL
        left.addView(tv(title, 16f))
        val st: TextView = tv(
            if (ok) t("on") else t("off"), 13f,
            if (ok) Color.parseColor("#22C55E") else Color.parseColor("#F59E0B"), true
        )
        left.addView(st)
        row.addView(left, LinearLayout.LayoutParams(0, WRAP, 1f))
        if (!ok) {
            val b = btn(action, false) { onClick() }
            b.setPadding(dp(16), dp(10), dp(16), dp(10))
            row.addView(b)
        } else {
            val b = tv(action, 14f, p.accent, true)
            b.setPadding(dp(12), dp(8), dp(4), dp(8))
            b.setOnClickListener { onClick() }
            row.addView(b)
        }
        return row
    }
}
