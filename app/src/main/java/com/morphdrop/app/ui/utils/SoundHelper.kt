package com.morphdrop.app.ui.utils

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember

/**
 * Whether the tap tick sound is enabled (Settings > Feedback, off by
 * default). Provided at the app root from the settings repository;
 * defaults to false so previews and screens outside the provider stay
 * silent.
 */
val LocalSoundEnabled = compositionLocalOf { false }

/**
 * The tap tick: one short beep, never a tune. A [ToneGenerator] needs
 * no sound asset — the tick is generated, not played from a file.
 * The generator is created lazily on the first tick and released when
 * the helper leaves composition.
 */
class SoundHelper(private val enabled: Boolean = false) {

    private var toneGenerator: ToneGenerator? = null

    fun tick() {
        if (!enabled) return
        runCatching {
            val generator = toneGenerator
                ?: ToneGenerator(AudioManager.STREAM_MUSIC, 50).also { toneGenerator = it }
            generator.startTone(ToneGenerator.TONE_PROP_BEEP, 60)
        }
    }

    fun release() {
        runCatching { toneGenerator?.release() }
        toneGenerator = null
    }
}

@Composable
fun rememberSoundHelper(): SoundHelper {
    val enabled = LocalSoundEnabled.current
    val helper = remember(enabled) { SoundHelper(enabled) }
    DisposableEffect(helper) {
        onDispose { helper.release() }
    }
    return helper
}
