package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Ultra-lightweight offline cheerful kids' background melody synthesized in Kotlin
 * (warm toy marimba + gentle bouncing bass + soft glockenspiel sparkles).
 * Adds ~0 KB of media assets to the APK and uses static AudioTrack hardware looping
 * for minimal CPU/battery usage on budget Android phones.
 */
class BackgroundMusicPlayer {

    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private var track: AudioTrack? = null
    private var cachedPcm: ShortArray? = null
    private var buildJob: Job? = null

    private var enabled: Boolean = true
    private var muted: Boolean = false
    private var masterVolume: Float = 0.9f
    private var appInForeground: Boolean = false
    private var temporarilyPaused: Boolean = false
    private var isDucked: Boolean = false

    fun updateSettings(enabled: Boolean, muted: Boolean, volumePercent: Int) {
        this.enabled = enabled
        this.muted = muted
        this.masterVolume = (volumePercent.coerceIn(0, 100) / 100f)
        syncPlaybackState()
    }

    fun setAppForeground(inForeground: Boolean) {
        this.appInForeground = inForeground
        syncPlaybackState()
    }

    fun setTemporarilyPaused(paused: Boolean) {
        this.temporarilyPaused = paused
        syncPlaybackState()
    }

    fun setDucked(ducked: Boolean) {
        this.isDucked = ducked
        applyVolume()
    }

    private fun shouldPlay(): Boolean {
        return enabled && !muted && masterVolume > 0.01f && appInForeground && !temporarilyPaused
    }

    private fun computeOutputVolume(): Float {
        if (!shouldPlay()) return 0f
        // Keep cheerful background music soft so Persian TTS & parent recordings stay crystal clear
        val baseGain = if (isDucked) 0.07f else 0.19f
        return (masterVolume * baseGain).coerceIn(0f, 0.32f)
    }

    private fun syncPlaybackState() {
        if (shouldPlay()) {
            val current = track
            if (current != null && current.state == AudioTrack.STATE_INITIALIZED) {
                applyVolume()
                if (current.playState != AudioTrack.PLAYSTATE_PLAYING) {
                    runCatching { current.play() }
                }
            } else {
                ensureTrackAndPlay()
            }
        } else {
            runCatching {
                val current = track
                if (current != null && current.playState == AudioTrack.PLAYSTATE_PLAYING) {
                    current.pause()
                }
            }
        }
    }

    private fun applyVolume() {
        runCatching {
            val vol = computeOutputVolume()
            track?.setVolume(vol)
        }
    }

    private fun ensureTrackAndPlay() {
        if (buildJob?.isActive == true) return
        buildJob = scope.launch {
            runCatching {
                val pcm = cachedPcm ?: synthesizeHappyLoop().also { cachedPcm = it }
                if (!shouldPlay()) return@launch

                val byteSize = pcm.size * 2
                val newTrack = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(byteSize)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                newTrack.write(pcm, 0, pcm.size)
                newTrack.setLoopPoints(0, pcm.size, -1)
                val old = track
                track = newTrack
                old?.let { runCatching { it.stop(); it.release() } }

                if (shouldPlay()) {
                    newTrack.setVolume(computeOutputVolume())
                    newTrack.play()
                }
            }
        }
    }

    /**
     * Composes an original 8-bar (32-beat @ 120 BPM = 16 seconds) cheerful toddler melody
     * in C major: bright marimba lead, warm bouncing bass, and tiny bell sparkles.
     */
    private fun synthesizeHappyLoop(): ShortArray {
        val beatSec = 0.25f // 8th-note grid (120 BPM = 2 beats/sec -> 4 eighth notes/sec)
        val totalEighths = 64 // 16.0 seconds exact seamless loop
        val totalSamples = (totalEighths * beatSec * sampleRate).toInt()
        val mix = FloatArray(totalSamples)

        // Note frequencies (Hz)
        val c3 = 130.81f; val f3 = 174.61f; val g3 = 196.00f; val a3 = 220.00f
        val c4 = 261.63f; val d4 = 293.66f; val e4 = 329.63f; val f4 = 349.23f; val g4 = 392.00f
        val a4 = 440.00f; val b4 = 493.88f
        val c5 = 523.25f; val d5 = 587.33f; val e5 = 659.25f; val f5 = 698.46f; val g5 = 783.99f
        val a5 = 880.00f

        // Happy bouncing melody (stepIndex, freq, lengthInEighths)
        val melody = listOf(
            // Bar 1 (C): playful opening
            0 to e5, 2 to g5, 4 to e5, 5 to d5, 6 to c5,
            // Bar 2 (C -> G): sunny climb
            8 to d5, 10 to e5, 12 to g5, 14 to e5,
            // Bar 3 (F): happy hop
            16 to f5, 18 to a5, 20 to g5, 21 to f5, 22 to e5,
            // Bar 4 (G): smiling pause
            24 to d5, 26 to e5, 28 to d5, 30 to b4,
            // Bar 5 (C): playful bounce repeat
            32 to e5, 34 to g5, 36 to a5, 38 to g5,
            // Bar 6 (Am): cute skip
            40 to e5, 42 to c5, 44 to d5, 46 to e5,
            // Bar 7 (F -> G): cheerful cadence
            48 to f5, 50 to f5, 52 to e5, 54 to d5,
            // Bar 8 (C): gentle resolve back to start
            56 to c5, 58 to e5, 60 to g5, 62 to e5
        )

        for ((step, freq) in melody) {
            addMarimbaNote(mix, startSec = step * beatSec, freq = freq, durationSec = 0.42f, amp = 0.34f)
        }

        // Gentle warm bassline (root + fifth bounce on each bar)
        val barRoots = listOf(
            0 to c3, 4 to g3,
            8 to c3, 12 to g3,
            16 to f3, 20 to c4,
            24 to g3, 28 to d4,
            32 to c3, 36 to g3,
            40 to a3, 44 to e4,
            48 to f3, 52 to g3,
            56 to c3, 60 to g3
        )
        for ((step, freq) in barRoots) {
            addSoftBassNote(mix, startSec = step * beatSec, freq = freq, durationSec = 0.55f, amp = 0.24f)
        }

        // Soft ukulele/music-box offbeat chord plucks for joyful groove
        val chords = listOf(
            listOf(c4, e4, g4), // Bar 1
            listOf(c4, e4, g4), // Bar 2
            listOf(f4, a4, c5), // Bar 3
            listOf(g4, b4, d5), // Bar 4
            listOf(c4, e4, g4), // Bar 5
            listOf(a4, c5, e5), // Bar 6
            listOf(f4, a4, c5), // Bar 7
            listOf(g4, b4, d5)  // Bar 8 turnaround
        )
        for (bar in 0 until 8) {
            val chord = chords[bar]
            val baseStep = bar * 8
            for (sub in listOf(2, 6)) {
                val start = (baseStep + sub) * beatSec
                for (note in chord) {
                    addBellSparkle(mix, startSec = start, freq = note, durationSec = 0.26f, amp = 0.085f)
                }
            }
        }

        // Tiny glockenspiel twinkle at bar transitions
        addBellSparkle(mix, startSec = 7.5f, freq = g5, durationSec = 0.45f, amp = 0.14f)
        addBellSparkle(mix, startSec = 15.0f, freq = c5, durationSec = 0.55f, amp = 0.14f)
        addBellSparkle(mix, startSec = 15.5f, freq = e5, durationSec = 0.45f, amp = 0.14f)

        // Normalize gently and add tiny edge fade for click-free seamless looping
        var peak = 0.001f
        for (s in mix) {
            val a = kotlin.math.abs(s)
            if (a > peak) peak = a
        }
        val norm = 0.85f / peak
        val fadeSamples = 256
        return ShortArray(totalSamples) { i ->
            var v = mix[i] * norm
            if (i < fadeSamples) {
                v *= (i.toFloat() / fadeSamples)
            } else if (i > totalSamples - fadeSamples) {
                v *= ((totalSamples - i).toFloat() / fadeSamples)
            }
            (v * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
    }

    private fun addMarimbaNote(
        mix: FloatArray,
        startSec: Float,
        freq: Float,
        durationSec: Float,
        amp: Float
    ) {
        val start = (startSec * sampleRate).toInt()
        val len = (durationSec * sampleRate).toInt()
        for (i in 0 until len) {
            val idx = start + i
            if (idx >= mix.size) break
            val t = i.toFloat() / sampleRate
            val attack = (i / 110f).coerceAtMost(1f)
            val env = attack * exp(-6.8 * t).toFloat()
            val body = sin(2.0 * PI * freq * t).toFloat()
            val overtone = sin(2.0 * PI * (freq * 2.0) * t).toFloat() * 0.24f * exp(-12.0 * t).toFloat()
            mix[idx] += (body + overtone) * amp * env
        }
    }

    private fun addSoftBassNote(
        mix: FloatArray,
        startSec: Float,
        freq: Float,
        durationSec: Float,
        amp: Float
    ) {
        val start = (startSec * sampleRate).toInt()
        val len = (durationSec * sampleRate).toInt()
        for (i in 0 until len) {
            val idx = start + i
            if (idx >= mix.size) break
            val t = i.toFloat() / sampleRate
            val attack = (i / 220f).coerceAtMost(1f)
            val env = attack * exp(-4.0 * t).toFloat()
            mix[idx] += sin(2.0 * PI * freq * t).toFloat() * amp * env
        }
    }

    private fun addBellSparkle(
        mix: FloatArray,
        startSec: Float,
        freq: Float,
        durationSec: Float,
        amp: Float
    ) {
        val start = (startSec * sampleRate).toInt()
        val len = (durationSec * sampleRate).toInt()
        for (i in 0 until len) {
            val idx = start + i
            if (idx >= mix.size) break
            val t = i.toFloat() / sampleRate
            val attack = (i / 80f).coerceAtMost(1f)
            val env = attack * exp(-8.5 * t).toFloat()
            val s = sin(2.0 * PI * freq * t).toFloat() +
                sin(2.0 * PI * freq * 3.0 * t).toFloat() * 0.12f * exp(-18.0 * t).toFloat()
            mix[idx] += s * amp * env
        }
    }

    fun release() {
        buildJob?.cancel()
        buildJob = null
        runCatching {
            track?.stop()
            track?.release()
        }
        track = null
        cachedPcm = null
    }
}
