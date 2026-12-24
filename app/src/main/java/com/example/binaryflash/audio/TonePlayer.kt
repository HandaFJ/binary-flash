package com.example.binaryflash.audio

import android.media.AudioManager
import android.media.ToneGenerator

class TonePlayer {
    // 端末の状態によって生成に失敗することがあるため、失敗時は無音で継続
    private var tone: ToneGenerator? =
        runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, 80) }.getOrNull()

    fun beep() { tone?.startTone(ToneGenerator.TONE_PROP_BEEP, 40) }

    fun release() {
        tone?.release()
        tone = null
    }
}
