package com.prodapt.tacticsarena.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.sin

/**
 * Tiny procedural sound engine. Synthesizes short enveloped tones with
 * AudioTrack — no audio assets needed, fully offline. Every operation is wrapped
 * so a device/audio quirk can never crash the game; it just stays silent.
 */
class SoundManager {

    @Volatile var enabled: Boolean = true

    private val exec = Executors.newSingleThreadExecutor()
    private val sampleRate = 44100

    fun click() = play(listOf(880f to 35), 0.22f)
    fun buy() = play(listOf(620f to 45, 930f to 55), 0.28f)
    fun combine() = play(listOf(660f to 55, 880f to 55, 1320f to 130), 0.34f)
    fun place() = play(listOf(520f to 40), 0.22f)
    fun sell() = play(listOf(500f to 45, 380f to 60), 0.26f)
    fun win() = play(listOf(523f to 80, 659f to 80, 784f to 80, 1046f to 170), 0.38f)
    fun lose() = play(listOf(440f to 100, 349f to 110, 262f to 230), 0.38f)
    fun boss() = play(listOf(120f to 200, 100f to 280), 0.5f)
    fun reward() = play(listOf(784f to 70, 988f to 70, 1318f to 190), 0.4f)
    fun augment() = play(listOf(700f to 60, 1050f to 60, 1400f to 150), 0.38f)

    private fun play(notes: List<Pair<Float, Int>>, volume: Float) {
        if (!enabled) return
        try {
            exec.execute {
                try { synth(notes, volume) } catch (_: Throwable) { /* stay silent */ }
            }
        } catch (_: Throwable) { /* executor rejected; ignore */ }
    }

    private fun synth(notes: List<Pair<Float, Int>>, volume: Float) {
        val totalSamples = notes.sumOf { (it.second * sampleRate) / 1000 }
        if (totalSamples <= 0) return
        val buf = ShortArray(totalSamples)
        var idx = 0
        for ((freq, ms) in notes) {
            val n = (ms * sampleRate) / 1000
            val attack = (0.005 * sampleRate)
            val release = n * 0.35
            for (i in 0 until n) {
                val t = i.toDouble() / sampleRate
                val env = when {
                    i < attack -> i / attack
                    i > n - release -> (n - i) / release
                    else -> 1.0
                }
                val s = sin(2.0 * PI * freq * t) * env * volume
                if (idx < buf.size) buf[idx++] = (s * Short.MAX_VALUE).toInt().toShort()
            }
        }

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setSampleRate(sampleRate)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(buf.size * 2)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        track.write(buf, 0, buf.size)
        track.play()
        val totalMs = notes.sumOf { it.second }
        Thread.sleep((totalMs + 60).toLong())
        try { track.stop() } catch (_: Throwable) {}
        track.release()
    }

    fun release() {
        try { exec.shutdownNow() } catch (_: Throwable) {}
    }
}
