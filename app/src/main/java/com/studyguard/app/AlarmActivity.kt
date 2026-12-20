package com.studyguard.app

import android.app.Activity
import android.app.NotificationManager
import android.graphics.Color
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import kotlin.random.Random

/** अलार्म तब तक बजता है जब तक सही जवाब न दिया जाए। */
class AlarmActivity : Activity() {

    private var answer = 0
    private lateinit var question: TextView
    private lateinit var input: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
                WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
        )
        val pad = (24 * resources.displayMetrics.density).toInt()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(pad, pad, pad, pad)
            setBackgroundColor(Color.parseColor("#B71C1C"))
        }
        root.addView(TextView(this).apply {
            text = intent.getStringExtra("title") ?: S.t(this@AlarmActivity, "alarm_title")
            textSize = 26f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        })
        question = TextView(this).apply {
            textSize = 34f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, pad, 0, pad)
        }
        root.addView(question)
        input = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_SIGNED
            hint = S.t(this@AlarmActivity, "alarm_hint")
            textSize = 24f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY)
        }
        root.addView(input)
        root.addView(Button(this).apply {
            text = S.t(this@AlarmActivity, "alarm_btn")
            setOnClickListener { check() }
        })
        setContentView(root)
        newQuestion()
    }

    private fun newQuestion() {
        val a = Random.nextInt(12, 50)
        val b = Random.nextInt(3, 10)
        val c = Random.nextInt(5, 40)
        answer = a * b + c
        question.text = "$a × $b + $c = ?"
        input.setText("")
    }

    private fun check() {
        if (input.text.toString().trim().toIntOrNull() == answer) {
            AlarmPlayer.stop(this)
            getSystemService(NotificationManager::class.java).cancel(StudyService.ID_ALARM)
            Prefs.setWaiting(this, false)
            Scheduler.scheduleNextCheck(this)
            // सेशन चालू नहीं है तो सर्विस भी बंद करो (जागने/रोज़ के अलार्म के बाद)
            if (!Prefs.isActive(this)) StudyService.stop(this)
            finish()
        } else {
            Toast.makeText(this, S.t(this, "wrong"), Toast.LENGTH_SHORT).show()
            newQuestion()
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        // बैक से अलार्म बंद नहीं होगा
    }
}
