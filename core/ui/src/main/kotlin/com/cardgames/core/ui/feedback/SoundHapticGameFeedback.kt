package com.cardgames.core.ui.feedback

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import com.cardgames.core.ui.R

/**
 * The one real [GameFeedback]: SoundPool over the bundled synthesized WAVs (`tools/gen_sounds.js`)
 * + the system haptic types via [haptics] (`LocalHapticFeedback`), which follow the device's own
 * touch-feedback strength. The enabled lambdas are consulted on every call so the settings toggles
 * apply instantly. Call [release] when the UI goes away.
 */
class SoundHapticGameFeedback(
    context: Context,
    private val haptics: HapticFeedback,
    private val isSoundEnabled: () -> Boolean,
    private val isHapticsEnabled: () -> Boolean,
) : GameFeedback {
    private val soundPool =
        SoundPool
            .Builder()
            .setMaxStreams(MAX_STREAMS)
            .setAudioAttributes(
                AudioAttributes
                    .Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build(),
            ).build()

    private val soundIds: Map<CardSound, Int> =
        mapOf(
            CardSound.Place to R.raw.card_place,
            CardSound.Flip to R.raw.card_flip,
            CardSound.Deal to R.raw.card_deal,
            CardSound.Shuffle to R.raw.shuffle,
            CardSound.Knock to R.raw.knock,
            CardSound.HandWon to R.raw.hand_won,
            CardSound.Win to R.raw.win,
        ).mapValues { (_, res) -> soundPool.load(context, res, 1) }

    override fun play(sound: CardSound) {
        if (!isSoundEnabled()) return
        val id = soundIds[sound] ?: return
        soundPool.play(id, VOLUME, VOLUME, 1, 0, 1f)
    }

    override fun haptic(haptic: GameHaptic) {
        if (!isHapticsEnabled()) return
        haptics.performHapticFeedback(
            when (haptic) {
                GameHaptic.Tick -> HapticFeedbackType.SegmentTick
                GameHaptic.Lift -> HapticFeedbackType.GestureThresholdActivate
                GameHaptic.Reject -> HapticFeedbackType.Reject
                GameHaptic.Confirm -> HapticFeedbackType.Confirm
            },
        )
    }

    fun release() {
        soundPool.release()
    }

    private companion object {
        const val MAX_STREAMS = 6
        const val VOLUME = 1f
    }
}
