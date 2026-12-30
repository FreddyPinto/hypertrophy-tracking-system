package com.example.ui.workout

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

object WorkoutAlertFeedback {

    fun triggerTimerComplete(context: Context) {
        triggerVibration(context)
        triggerSubtleTone()
    }

    @Suppress("DEPRECATION")
    private fun triggerVibration(context: Context) {
        runCatching {
            val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                manager?.defaultVibrator
            } else {
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }

            if (vibrator?.hasVibrator() == true) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    val pattern = longArrayOf(0, 140, 90, 220)
                    val amplitudes = intArrayOf(0, 180, 0, 230)
                    vibrator.vibrate(VibrationEffect.createWaveform(pattern, amplitudes, -1))
                } else {
                    vibrator.vibrate(longArrayOf(0, 140, 90, 220), -1)
                }
            }
        }
    }

    private fun triggerSubtleTone() {
        runCatching {
            val toneGen = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 75)
            toneGen.startTone(ToneGenerator.TONE_PROP_ACK, 260)
            // Release asynchronously on a short timer isn't needed for quick fire-and-forget,
            // but we avoid leaking by releasing after playback on a daemon thread.
            Thread {
                runCatching {
                    Thread.sleep(380)
                    toneGen.release()
                }
            }.start()
        }
    }
}
