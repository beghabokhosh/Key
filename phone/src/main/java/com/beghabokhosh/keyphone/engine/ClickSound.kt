package com.beghabokhosh.keyphone.engine

/**
 * Pooled mechanical-switch click audio — same6-channel SoundPool design as
 * the TV module (reference zip uses a6-element HTMLAudioElement pool).
 */
import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool

class ClickSound(context: Context) {

    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(6)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build(),
        )
        .build()

    private var soundId: Int = 0
    private var ready: Boolean = false

    init {
        try {
            soundPool.setOnLoadCompleteListener { _, _, status -> ready = status == 0 }
            val descriptor = context.assets.openFd("click.mp3")
            soundId = soundPool.load(descriptor, 1)
            descriptor.close()
        } catch (_: Exception) {
            ready = false
        }
    }

    fun play(volume: Float) {
        if (!ready || soundId == 0) return
        soundPool.play(soundId, volume, volume, 1, 0, 1f)
    }

    fun release() {
        soundPool.release()
    }
}
