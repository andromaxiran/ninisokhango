package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.data.model.SoundEffectType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Pure-Kotlin offline PCM sound synthesizer for gentle, cheerful toddler SFX
 * and animal/vehicle/environment audio cues. Zero external audio downloads required.
 */
class SoundSynthesizer {
    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    fun play(type: SoundEffectType, volumeFactor: Float, isMuted: Boolean) {
        if (isMuted || volumeFactor <= 0.01f) return
        val clampedVol = volumeFactor.coerceIn(0f, 1f)
        scope.launch {
            runCatching {
                val samples = synthesize(type)
                playPcm(samples, clampedVol)
            }
        }
    }

    private fun synthesize(type: SoundEffectType): FloatArray = when (type) {
        SoundEffectType.POP -> concat(sweep(0.08f, 380f, 760f, 0.45f))
        SoundEffectType.WORD_PING -> concat(
            tone(0.11f, 523.25f, 0.35f),
            tone(0.16f, 659.25f, 0.35f)
        )
        SoundEffectType.STAR_CHIME -> concat(
            tone(0.10f, 587.33f, 0.38f),
            tone(0.10f, 783.99f, 0.40f),
            tone(0.22f, 1046.50f, 0.42f)
        )
        SoundEffectType.CELEBRATION -> concat(
            tone(0.09f, 523.25f, 0.40f),
            tone(0.09f, 659.25f, 0.40f),
            tone(0.09f, 783.99f, 0.42f),
            tone(0.12f, 1046.50f, 0.45f),
            silence(0.04f),
            tone(0.10f, 783.99f, 0.38f),
            tone(0.28f, 1046.50f, 0.45f)
        )
        SoundEffectType.GENTLE_TRY -> concat(
            tone(0.14f, 440f, 0.28f),
            tone(0.20f, 523.25f, 0.30f)
        )
        SoundEffectType.CAT -> concat(
            sweep(0.16f, 520f, 880f, 0.35f),
            sweep(0.28f, 880f, 460f, 0.35f)
        )
        SoundEffectType.DOG -> concat(
            bark(0.11f, 290f, 170f),
            silence(0.09f),
            bark(0.12f, 310f, 180f)
        )
        SoundEffectType.COW -> concat(
            sweep(0.18f, 130f, 165f, 0.42f),
            tone(0.42f, 160f, 0.38f),
            sweep(0.24f, 160f, 118f, 0.35f)
        )
        SoundEffectType.SHEEP -> concat(
            vibrato(0.42f, 340f, 32f, 14f, 0.36f),
            silence(0.08f),
            vibrato(0.32f, 325f, 28f, 13f, 0.32f)
        )
        SoundEffectType.BIRD -> concat(
            sweep(0.08f, 1400f, 2400f, 0.26f),
            silence(0.05f),
            sweep(0.08f, 1600f, 2700f, 0.26f),
            silence(0.06f),
            sweep(0.12f, 2200f, 1500f, 0.24f)
        )
        SoundEffectType.LION -> concat(
            growl(0.55f, 115f, 82f)
        )
        SoundEffectType.CAR -> concat(
            dualTone(0.16f, 420f, 525f, 0.35f),
            silence(0.10f),
            dualTone(0.20f, 420f, 525f, 0.35f)
        )
        SoundEffectType.TRAIN -> concat(
            dualTone(0.26f, 350f, 440f, 0.34f),
            silence(0.10f),
            noiseBurst(0.12f, 0.18f),
            silence(0.06f),
            noiseBurst(0.12f, 0.18f),
            silence(0.06f),
            noiseBurst(0.12f, 0.16f)
        )
        SoundEffectType.AIRPLANE -> concat(
            sweep(0.65f, 220f, 480f, 0.26f),
            sweep(0.45f, 480f, 240f, 0.20f)
        )
        SoundEffectType.AMBULANCE -> concat(
            sweep(0.26f, 650f, 920f, 0.28f),
            sweep(0.26f, 920f, 650f, 0.28f),
            sweep(0.26f, 650f, 920f, 0.24f)
        )
        SoundEffectType.RAIN -> concat(
            noiseBurst(0.75f, 0.16f)
        )
        SoundEffectType.DOORBELL -> concat(
            tone(0.32f, 659.25f, 0.42f),
            tone(0.50f, 523.25f, 0.42f)
        )
        SoundEffectType.LAUGH -> concat(
            sweep(0.10f, 500f, 700f, 0.32f),
            silence(0.05f),
            sweep(0.10f, 560f, 780f, 0.32f),
            silence(0.05f),
            sweep(0.12f, 620f, 880f, 0.34f)
        )
        SoundEffectType.APPLAUSE -> concat(
            applauseBurst(0.75f)
        )
    }

    private fun tone(durationSec: Float, freq: Float, amp: Float): FloatArray {
        val count = (durationSec * sampleRate).toInt().coerceAtLeast(1)
        val out = FloatArray(count)
        for (i in 0 until count) {
            val t = i.toFloat() / sampleRate
            val env = envelope(i, count)
            out[i] = (sin(2.0 * PI * freq * t) * amp * env).toFloat()
        }
        return out
    }

    private fun dualTone(durationSec: Float, f1: Float, f2: Float, amp: Float): FloatArray {
        val count = (durationSec * sampleRate).toInt().coerceAtLeast(1)
        val out = FloatArray(count)
        for (i in 0 until count) {
            val t = i.toFloat() / sampleRate
            val env = envelope(i, count)
            val s = 0.5 * (sin(2.0 * PI * f1 * t) + sin(2.0 * PI * f2 * t))
            out[i] = (s * amp * env).toFloat()
        }
        return out
    }

    private fun sweep(durationSec: Float, fStart: Float, fEnd: Float, amp: Float): FloatArray {
        val count = (durationSec * sampleRate).toInt().coerceAtLeast(1)
        val out = FloatArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val progress = i.toFloat() / count
            val freq = fStart + (fEnd - fStart) * progress
            phase += 2.0 * PI * freq / sampleRate
            val env = envelope(i, count)
            out[i] = (sin(phase) * amp * env).toFloat()
        }
        return out
    }

    private fun vibrato(durationSec: Float, baseFreq: Float, depth: Float, rate: Float, amp: Float): FloatArray {
        val count = (durationSec * sampleRate).toInt().coerceAtLeast(1)
        val out = FloatArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toFloat() / sampleRate
            val freq = baseFreq + sin(2.0 * PI * rate * t).toFloat() * depth
            phase += 2.0 * PI * freq / sampleRate
            val env = envelope(i, count)
            out[i] = (sin(phase) * amp * env).toFloat()
        }
        return out
    }

    private fun bark(durationSec: Float, fStart: Float, fEnd: Float): FloatArray {
        val count = (durationSec * sampleRate).toInt().coerceAtLeast(1)
        val out = FloatArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val p = i.toFloat() / count
            val freq = fStart + (fEnd - fStart) * p
            phase += 2.0 * PI * freq / sampleRate
            val env = exp(-3.5 * p).toFloat() * envelope(i, count)
            val noise = (Random.nextFloat() * 2f - 1f) * 0.14f
            out[i] = ((sin(phase).toFloat() * 0.42f) + noise) * env
        }
        return out
    }

    private fun growl(durationSec: Float, fStart: Float, fEnd: Float): FloatArray {
        val count = (durationSec * sampleRate).toInt().coerceAtLeast(1)
        val out = FloatArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toFloat() / sampleRate
            val p = i.toFloat() / count
            val freq = fStart + (fEnd - fStart) * p
            phase += 2.0 * PI * freq / sampleRate
            val mod = 0.65f + 0.35f * sin(2.0 * PI * 22.0 * t).toFloat()
            val noise = (Random.nextFloat() * 2f - 1f) * 0.12f
            out[i] = ((sin(phase).toFloat() * 0.36f) + noise) * mod * envelope(i, count)
        }
        return out
    }

    private fun noiseBurst(durationSec: Float, amp: Float): FloatArray {
        val count = (durationSec * sampleRate).toInt().coerceAtLeast(1)
        val out = FloatArray(count)
        var last = 0f
        for (i in 0 until count) {
            val raw = Random.nextFloat() * 2f - 1f
            // Simple low-pass smoothing for soft rain/train steam feel
            last = last * 0.72f + raw * 0.28f
            out[i] = last * amp * envelope(i, count)
        }
        return out
    }

    private fun applauseBurst(durationSec: Float): FloatArray {
        val count = (durationSec * sampleRate).toInt().coerceAtLeast(1)
        val out = FloatArray(count)
        val clapOffsets = listOf(0.02f, 0.14f, 0.26f, 0.38f, 0.50f, 0.61f)
        for (offset in clapOffsets) {
            val start = (offset * sampleRate).toInt()
            val len = (0.07f * sampleRate).toInt()
            for (j in 0 until len) {
                val idx = start + j
                if (idx >= count) break
                val p = j.toFloat() / len
                val n = (Random.nextFloat() * 2f - 1f) * exp(-6.0 * p).toFloat() * 0.38f
                out[idx] = (out[idx] + n).coerceIn(-0.9f, 0.9f)
            }
        }
        return out
    }

    private fun silence(durationSec: Float): FloatArray {
        return FloatArray((durationSec * sampleRate).toInt().coerceAtLeast(1))
    }

    private fun envelope(index: Int, total: Int): Float {
        val attack = (total * 0.08f).toInt().coerceAtLeast(1)
        val release = (total * 0.22f).toInt().coerceAtLeast(1)
        return when {
            index < attack -> index.toFloat() / attack
            index > total - release -> ((total - index).toFloat() / release).coerceAtLeast(0f)
            else -> 1f
        }
    }

    private fun concat(vararg chunks: FloatArray): FloatArray {
        val total = chunks.sumOf { it.size }
        val result = FloatArray(total)
        var offset = 0
        for (chunk in chunks) {
            System.arraycopy(chunk, 0, result, offset, chunk.size)
            offset += chunk.size
        }
        return result
    }

    private fun playPcm(samples: FloatArray, volume: Float) {
        val pcm = ShortArray(samples.size) { i ->
            (samples[i] * volume * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
        val bufferSize = pcm.size * 2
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
            .setBufferSizeInBytes(bufferSize)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        track.write(pcm, 0, pcm.size)
        track.play()
        // Wait briefly then release so resources never leak on budget phones
        val waitMs = ((samples.size.toFloat() / sampleRate) * 1000L).toLong() + 120L
        Thread.sleep(waitMs.coerceAtMost(2500L))
        runCatching {
            track.stop()
            track.release()
        }
    }
}
