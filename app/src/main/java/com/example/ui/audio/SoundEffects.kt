package com.example.ui.audio

import android.media.AudioManager
import android.media.ToneGenerator

object SoundEffects {
    private var toneGenerator: ToneGenerator? = null

    init {
        try {
            toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 80)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun playRevealTone() {
        try {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 150)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun playImposterAlert() {
        try {
            toneGenerator?.startTone(ToneGenerator.TONE_CDMA_HIGH_L, 300)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun playKnowerChime() {
        try {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 200)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun playTimerTick() {
        try {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP2, 50)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun playVictoryFanfare() {
        try {
            toneGenerator?.startTone(ToneGenerator.TONE_SUP_RINGTONE, 500)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
