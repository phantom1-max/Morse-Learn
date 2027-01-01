package com.example.morse

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.CombinedVibration
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.sin

/**
 * High-performance audio synthesizer generating click-free sine wave tones
 * for Morse code playback and real-time telegraph keying, with synchronized haptic feedback.
 */
class MorseTonePlayer(private val context: Context) {

    private val sampleRate = 44100
    private val sfxScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val continuousLock = Any()
    private var playbackJob: Job? = null
    private var continuousJob: Job? = null
    @Volatile
    private var continuousAudioTrack: AudioTrack? = null
    @Volatile
    private var isContinuousPlaying = false

    private val vibrator: Vibrator? by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vibratorManager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    /**
     * Synthesizes audio samples for a sine wave tone with smooth ramp-up and ramp-down
     * to eliminate acoustic clicks.
     */
    private fun generateSineWave(durationMs: Int, frequencyHz: Int): ShortArray {
        val safeFreq = frequencyHz.coerceAtLeast(50)
        val totalSamples = (sampleRate * (durationMs.coerceAtLeast(1) / 1000.0)).toInt().coerceAtLeast(1)
        val samples = ShortArray(totalSamples)
        val rampSamples = (sampleRate * 0.005).toInt().coerceAtMost(totalSamples / 2) // 5ms fade in/out

        for (i in 0 until totalSamples) {
            val angle = 2.0 * PI * i / (sampleRate / safeFreq.toDouble())
            var amplitude = sin(angle)

            // Apply smooth linear envelope
            if (i < rampSamples) {
                amplitude *= (i.toDouble() / rampSamples)
            } else if (i > totalSamples - rampSamples) {
                amplitude *= ((totalSamples - i).toDouble() / rampSamples)
            }

            samples[i] = (amplitude * Short.MAX_VALUE * 0.85).toInt().toShort()
        }
        return samples
    }

    /**
     * Plays a single pulse (dit or dah) with exact duration and frequency.
     */
    suspend fun playSinglePulse(durationMs: Long, frequencyHz: Int, enableVibration: Boolean = true) {
        withContext(Dispatchers.IO) {
            if (enableVibration) {
                vibrate(durationMs)
            }
            val audioData = generateSineWave(durationMs.toInt(), frequencyHz)
            val bufferSize = audioData.size * 2

            var audioTrack: AudioTrack? = null
            try {
                audioTrack = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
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

                audioTrack.write(audioData, 0, audioData.size)
                audioTrack.play()
                delay(durationMs.coerceAtLeast(1L))
            } catch (e: Exception) {
                if (e is CancellationException) throw e
            } finally {
                try {
                    audioTrack?.stop()
                    audioTrack?.release()
                } catch (_: Exception) {}
            }
        }
    }

    /**
     * Plays a full Morse code sequence (e.g. "... --- ...") with synchronized callbacks
     * for visual signal lamp and character highlighting.
     */
    fun playMorseSequence(
        scope: CoroutineScope,
        morseString: String,
        wpm: Int = 15,
        frequencyHz: Int = 650,
        enableVibration: Boolean = true,
        onLampStateChanged: ((isLit: Boolean) -> Unit)? = null,
        onProgress: ((charIndex: Int, currentChar: Char?) -> Unit)? = null,
        onComplete: (() -> Unit)? = null
    ) {
        stop()

        playbackJob = scope.launch(Dispatchers.Default) {
            val ditMs = MorseEngine.ditDurationMs(wpm)
            val dahMs = MorseEngine.dahDurationMs(wpm)
            val intraMs = MorseEngine.intraCharSpaceMs(wpm)
            val interLetterMs = MorseEngine.interCharSpaceMs(wpm)
            val wordSpaceMs = MorseEngine.interWordSpaceMs(wpm)

            try {
                for ((index, symbol) in morseString.withIndex()) {
                    if (!isActive) break
                    onProgress?.invoke(index, symbol)

                    when (symbol) {
                        '.' -> {
                            onLampStateChanged?.invoke(true)
                            playSinglePulse(ditMs, frequencyHz, enableVibration)
                            onLampStateChanged?.invoke(false)
                            delay(intraMs)
                        }
                        '-' -> {
                            onLampStateChanged?.invoke(true)
                            playSinglePulse(dahMs, frequencyHz, enableVibration)
                            onLampStateChanged?.invoke(false)
                            delay(intraMs)
                        }
                        ' ' -> {
                            onLampStateChanged?.invoke(false)
                            delay(interLetterMs)
                        }
                        '/' -> {
                            onLampStateChanged?.invoke(false)
                            delay(wordSpaceMs)
                        }
                        else -> {
                            delay(intraMs)
                        }
                    }
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
            } finally {
                withContext(Dispatchers.Main) {
                    onLampStateChanged?.invoke(false)
                    onComplete?.invoke()
                }
            }
        }
    }

    /**
     * Starts continuous tone for holding down the straight telegraph key.
     */
    fun startContinuousTone(frequencyHz: Int = 650) {
        synchronized(continuousLock) {
            if (isContinuousPlaying) return
            isContinuousPlaying = true

            vibrate(500L) // subtle continuous haptic

            try {
                val bufferDurationMs = 200
                val samples = generateSineWave(bufferDurationMs, frequencyHz)
                val bufferSize = samples.size * 2

                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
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
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                continuousAudioTrack = track
                track.play()

                continuousJob = sfxScope.launch {
                    while (isActive && isContinuousPlaying) {
                        val activeTrack = continuousAudioTrack ?: break
                        if (activeTrack !== track) break
                        try {
                            val written = activeTrack.write(samples, 0, samples.size)
                            if (written < 0) break
                        } catch (_: Exception) {
                            break
                        }
                    }
                }
            } catch (_: Exception) {
                isContinuousPlaying = false
                continuousAudioTrack?.let {
                    runCatching {
                        it.stop()
                        it.release()
                    }
                }
                continuousAudioTrack = null
            }
        }
    }

    /**
     * Stops continuous tone when straight key is released.
     */
    fun stopContinuousTone() {
        val trackToRelease: AudioTrack?
        val jobToCancel: Job?
        synchronized(continuousLock) {
            isContinuousPlaying = false
            jobToCancel = continuousJob
            continuousJob = null
            trackToRelease = continuousAudioTrack
            continuousAudioTrack = null
        }
        jobToCancel?.cancel()
        stopVibrate()
        try {
            trackToRelease?.pause()
            trackToRelease?.flush()
            trackToRelease?.stop()
            trackToRelease?.release()
        } catch (_: Exception) {}
    }

    private fun generateHarmonicTone(
        durationMs: Int,
        startFreqHz: Double,
        endFreqHz: Double = startFreqHz,
        volume: Double = 0.55,
        addSecondHarmonic: Boolean = true,
        addThirdHarmonic: Boolean = false
    ): ShortArray {
        val totalSamples = (sampleRate * (durationMs / 1000.0)).toInt().coerceAtLeast(1)
        val samples = ShortArray(totalSamples)
        val attackSamples = (sampleRate * 0.008).toInt().coerceAtMost(totalSamples / 3).coerceAtLeast(1)
        val releaseSamples = (sampleRate * 0.045).toInt().coerceAtMost(totalSamples / 2).coerceAtLeast(1)
        var phase = 0.0

        for (i in 0 until totalSamples) {
            val t = i.toDouble() / totalSamples
            val freq = startFreqHz + (endFreqHz - startFreqHz) * t
            phase += 2.0 * PI * freq / sampleRate

            var wave = sin(phase)
            var norm = 1.0
            if (addSecondHarmonic) {
                wave += 0.30 * sin(2.0 * phase)
                norm += 0.30
            }
            if (addThirdHarmonic) {
                wave += 0.16 * sin(3.0 * phase)
                norm += 0.16
            }
            wave /= norm

            var env = 1.0
            if (i < attackSamples) {
                env = i.toDouble() / attackSamples
            } else if (i > totalSamples - releaseSamples) {
                env = (totalSamples - i).toDouble() / releaseSamples
            }
            // Gentle bell-like decay on longer notes
            if (durationMs >= 160) {
                env *= (1.0 - 0.35 * t)
            }

            samples[i] = (wave * env * Short.MAX_VALUE * volume).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
        return samples
    }

    private fun playPcmBlocking(samples: ShortArray) {
        if (samples.isEmpty()) return
        var audioTrack: AudioTrack? = null
        try {
            audioTrack = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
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
                .setBufferSizeInBytes(samples.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            audioTrack.write(samples, 0, samples.size)
            audioTrack.play()
            val durationMs = (samples.size * 1000L) / sampleRate
            Thread.sleep(durationMs + 25L)
        } catch (_: Throwable) {
            // Gracefully ignore audio hardware unavailability (e.g., headless tests)
        } finally {
            try {
                audioTrack?.stop()
                audioTrack?.release()
            } catch (_: Throwable) {}
        }
    }

    /**
     * Bright Duolingo-style rising two-note chime for a correct answer.
     */
    fun playCorrectSound(enableVibration: Boolean = true) {
        sfxScope.launch {
            if (enableVibration) vibrate(45L)
            val note1 = generateHarmonicTone(durationMs = 95, startFreqHz = 587.33, volume = 0.55) // D5
            val gap = ShortArray((sampleRate * 0.02).toInt())
            val note2 = generateHarmonicTone(durationMs = 190, startFreqHz = 880.0, volume = 0.60) // A5
            playPcmBlocking(note1 + gap + note2)
        }
    }

    /**
     * Unmistakable Duolingo-style low descending double "bonk" sound for a wrong answer.
     */
    fun playWrongSound(enableVibration: Boolean = true) {
        sfxScope.launch {
            if (enableVibration) {
                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        vibrator?.vibrate(
                            VibrationEffect.createWaveform(longArrayOf(0, 70, 50, 110), -1)
                        )
                    } else {
                        vibrate(140L)
                    }
                } catch (_: Throwable) {}
            }
            val note1 = generateHarmonicTone(
                durationMs = 135,
                startFreqHz = 310.0,
                endFreqHz = 275.0,
                volume = 0.60,
                addSecondHarmonic = true,
                addThirdHarmonic = true
            )
            val gap = ShortArray((sampleRate * 0.035).toInt())
            val note2 = generateHarmonicTone(
                durationMs = 240,
                startFreqHz = 235.0,
                endFreqHz = 185.0,
                volume = 0.62,
                addSecondHarmonic = true,
                addThirdHarmonic = true
            )
            playPcmBlocking(note1 + gap + note2)
        }
    }

    /**
     * Celebratory rising major arpeggio fanfare played after completing a mission or lesson.
     */
    fun playVictorySound(enableVibration: Boolean = true) {
        sfxScope.launch {
            if (enableVibration) {
                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        vibrator?.vibrate(
                            VibrationEffect.createWaveform(longArrayOf(0, 45, 45, 45, 45, 110), -1)
                        )
                    } else {
                        vibrate(120L)
                    }
                } catch (_: Throwable) {}
            }
            val gap = ShortArray((sampleRate * 0.02).toInt())
            val c5 = generateHarmonicTone(durationMs = 105, startFreqHz = 523.25, volume = 0.56)
            val e5 = generateHarmonicTone(durationMs = 105, startFreqHz = 659.25, volume = 0.58)
            val g5 = generateHarmonicTone(durationMs = 115, startFreqHz = 783.99, volume = 0.60)
            val c6 = generateHarmonicTone(durationMs = 360, startFreqHz = 1046.50, volume = 0.66)
            playPcmBlocking(c5 + gap + e5 + gap + g5 + gap + c6)
        }
    }

    private fun vibrate(durationMs: Long) {
        val safeDuration = durationMs.coerceIn(1L, 500L)
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(
                    VibrationEffect.createOneShot(safeDuration, VibrationEffect.DEFAULT_AMPLITUDE)
                )
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(safeDuration)
            }
        } catch (_: Exception) {}
    }

    private fun stopVibrate() {
        try {
            vibrator?.cancel()
        } catch (_: Exception) {}
    }

    fun stop() {
        playbackJob?.cancel()
        playbackJob = null
        stopContinuousTone()
    }

    fun release() {
        stop()
        sfxScope.cancel()
    }
}
