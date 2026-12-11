package com.example.engine

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.model.GameSfxEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

class SoundEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val sampleRate = 22050

    @Volatile
    var enabled: Boolean = true

    fun play(event: GameSfxEvent) {
        if (!enabled) return
        scope.launch {
            when (event) {
                GameSfxEvent.JUMP -> playSweep(340f, 640f, 95, 0.22f)
                GameSfxEvent.KEY_PICKUP -> playChord(listOf(660f, 880f, 1175f), 85)
                GameSfxEvent.DOOR_OPEN -> playChord(listOf(440f, 554f, 659f, 880f), 90)
                GameSfxEvent.ENTER_DOOR -> playSweep(520f, 920f, 80, 0.18f)
                GameSfxEvent.BUTTON_PRESS -> playSweep(280f, 420f, 60, 0.2f)
                GameSfxEvent.BOUNCE -> playSweep(220f, 780f, 130, 0.25f)
                GameSfxEvent.PORTAL -> playSweep(880f, 360f, 140, 0.2f)
                GameSfxEvent.GRAVITY_FLIP -> playSweep(480f, 240f, 110, 0.2f)
                GameSfxEvent.SCALE_CHANGE -> playSweep(300f, 900f, 120, 0.2f)
                GameSfxEvent.FLIP_BLOCK -> playSweep(420f, 560f, 55, 0.15f)
                GameSfxEvent.BLOCK_BREAK -> playChord(listOf(392f, 523f, 784f), 70)
                GameSfxEvent.BALL_GOAL -> playChord(listOf(523f, 659f, 1046f), 95)
                GameSfxEvent.LIGHT_WARN -> playSweep(620f, 580f, 85, 0.2f)
                GameSfxEvent.LIGHT_ON -> playSweep(840f, 720f, 100, 0.22f)
                GameSfxEvent.LIGHT_OFF -> playSweep(440f, 300f, 90, 0.18f)
                GameSfxEvent.POOF -> playSweep(260f, 95f, 160, 0.24f)
                GameSfxEvent.STAGE_CLEAR -> playChord(listOf(523f, 659f, 784f, 1046f), 110)
                GameSfxEvent.TIME_UP -> playChord(listOf(330f, 233f, 165f), 130)
            }
        }
    }

    fun playCoin() {
        if (!enabled) return
        scope.launch { playChord(listOf(987f, 1318f), 75) }
    }

    private fun playSweep(startHz: Float, endHz: Float, durationMs: Int, volume: Float) {
        val count = (sampleRate * durationMs) / 1000
        val buffer = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toFloat() / count
            val freq = startHz + (endHz - startHz) * t
            val env = (1f - t) * volume
            phase += 2.0 * PI * freq / sampleRate
            buffer[i] = (sin(phase) * Short.MAX_VALUE * env).toInt().toShort()
        }
        writeBuffer(buffer)
    }

    private fun playChord(freqs: List<Float>, noteMs: Int) {
        val noteSamples = (sampleRate * noteMs) / 1000
        val buffer = ShortArray(noteSamples * freqs.size)
        var offset = 0
        for (freq in freqs) {
            var phase = 0.0
            for (i in 0 until noteSamples) {
                val t = i.toFloat() / noteSamples
                val env = (1f - t * 0.6f) * 0.22f
                phase += 2.0 * PI * freq / sampleRate
                buffer[offset + i] = (sin(phase) * Short.MAX_VALUE * env).toInt().toShort()
            }
            offset += noteSamples
        }
        writeBuffer(buffer)
    }

    private fun writeBuffer(buffer: ShortArray) {
        try {
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(buffer.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(buffer, 0, buffer.size)
            track.play()
            Thread.sleep((buffer.size * 1000L) / sampleRate + 30L)
            track.stop()
            track.release()
        } catch (_: Throwable) {
            // Safe fallback on environments without audio device
        }
    }
}
