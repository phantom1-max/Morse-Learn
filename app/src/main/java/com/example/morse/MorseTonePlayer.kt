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
    private var playbackJob: Job? = null
    private var continuousAudioTrack: AudioTrack? = null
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
        val totalSamples = (sampleRate * (durationMs / 1000.0)).toInt().coerceAtLeast(1)
        val samples = ShortArray(totalSamples)
        val rampSamples = (sampleRate * 0.005).toInt().coerceAtMost(totalSamples / 2) // 5ms fade in/out

        for (i in 0 until totalSamples) {
            val angle = 2.0 * PI * i / (sampleRate / frequencyHz.toDouble())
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

            val audioTrack = AudioTrack.Builder()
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

            try {
                audioTrack.write(audioData, 0, audioData.size)
                audioTrack.play()
                delay(durationMs)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
            } finally {
                try {
                    audioTrack.stop()
                    audioTrack.release()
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
        if (isContinuousPlaying) return
        isContinuousPlaying = true

        vibrate(3000L) // subtle continuous haptic

        try {
            val bufferDurationMs = 200
            val samples = generateSineWave(bufferDurationMs, frequencyHz)
            val bufferSize = samples.size * 2

            continuousAudioTrack = AudioTrack.Builder()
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

            continuousAudioTrack?.play()

            CoroutineScope(Dispatchers.IO).launch {
                while (isContinuousPlaying && continuousAudioTrack != null) {
                    try {
                        continuousAudioTrack?.write(samples, 0, samples.size)
                    } catch (_: Exception) {
                        break
                    }
                }
            }
        } catch (_: Exception) {}
    }

    /**
     * Stops continuous tone when straight key is released.
     */
    fun stopContinuousTone() {
        isContinuousPlaying = false
        stopVibrate()
        try {
            continuousAudioTrack?.pause()
            continuousAudioTrack?.flush()
            continuousAudioTrack?.stop()
            continuousAudioTrack?.release()
        } catch (_: Exception) {}
        continuousAudioTrack = null
    }

    private fun vibrate(durationMs: Long) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(
                    VibrationEffect.createOneShot(durationMs.coerceAtMost(500L), VibrationEffect.DEFAULT_AMPLITUDE)
                )
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(durationMs.coerceAtMost(500L))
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
}
