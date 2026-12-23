package com.example.util

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.SoundEffectConstants
import android.view.View
import kotlin.math.exp
import kotlin.math.sin

class KeyFeedbackManager(private val context: Context) {

    private val audioManager: AudioManager? =
        context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager

    @Suppress("DEPRECATION")
    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        manager?.defaultVibrator
    } else {
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    private val clickSamples: ShortArray by lazy {
        val sampleRate = 22050
        val count = (sampleRate * 0.018).toInt()
        ShortArray(count) { i ->
            val t = i.toDouble() / sampleRate
            val env = exp(-t * 220.0)
            val tone = sin(2.0 * Math.PI * 1050.0 * t) * 0.55 +
                sin(2.0 * Math.PI * 240.0 * t) * 0.45
            (tone * env * 12000.0).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
    }

    fun playKeyFeedback(
        view: View?,
        soundEnabled: Boolean,
        hapticEnabled: Boolean,
        isSpecial: Boolean = false
    ) {
        if (soundEnabled) {
            try {
                if (view != null) {
                    view.playSoundEffect(SoundEffectConstants.CLICK)
                } else {
                    audioManager?.playSoundEffect(
                        if (isSpecial) AudioManager.FX_KEYPRESS_SPACEBAR else AudioManager.FX_KEYPRESS_STANDARD,
                        0.6f
                    )
                }
            } catch (_: Exception) {
                playSoftSynthClick()
            }
        }
        if (hapticEnabled) {
            try {
                val vib = vibrator ?: return
                if (!vib.hasVibrator()) return
                val duration = if (isSpecial) 18L else 10L
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vib.vibrate(
                        VibrationEffect.createOneShot(
                            duration,
                            if (isSpecial) 90 else 55
                        )
                    )
                } else {
                    @Suppress("DEPRECATION")
                    vib.vibrate(duration)
                }
            } catch (_: Exception) {
                // Ignore vibration failures on devices without haptic motor
            }
        }
    }

    private fun playSoftSynthClick() {
        try {
            val samples = clickSamples
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(22050)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(samples.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(samples, 0, samples.size)
            track.play()
        } catch (_: Exception) {
            // Best-effort feedback only
        }
    }
}
