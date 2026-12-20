package com.studyguard.app

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.VibrationEffect
import android.os.Vibrator

object AlarmPlayer {
    private var player: MediaPlayer? = null
    private var oldVolume = -1

    val isRinging: Boolean get() = player != null

    fun start(c: Context) {
        if (player != null) return
        val am = c.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        oldVolume = am.getStreamVolume(AudioManager.STREAM_ALARM)
        am.setStreamVolume(AudioManager.STREAM_ALARM, am.getStreamMaxVolume(AudioManager.STREAM_ALARM), 0)

        val def = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
        val saved = P2.toneUri(c)
        player = if (saved.isNotEmpty()) make(c, android.net.Uri.parse(saved)) else null
        if (player == null) player = make(c, def)
        val v = c.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        v.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 800, 500), 0))
    }

    private fun make(c: Context, uri: android.net.Uri): MediaPlayer? {
        return try {
            MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setDataSource(c, uri)
                isLooping = true
                prepare()
                start()
            }
        } catch (e: Exception) {
            null
        }
    }

    fun stop(c: Context) {
        try {
            player?.stop()
            player?.release()
        } catch (_: Exception) {
        }
        player = null
        val am = c.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        if (oldVolume >= 0) am.setStreamVolume(AudioManager.STREAM_ALARM, oldVolume, 0)
        oldVolume = -1
        (c.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator).cancel()
    }
}
