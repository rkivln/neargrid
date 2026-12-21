package com.example.util

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import android.util.Base64
import java.io.File
import kotlin.math.abs

data class RecordedVoiceNote(
    val filePath: String,
    val durationSec: Int,
    val audioBase64: String?,
    val waveform: List<Int>
)

/**
 * Lightweight on-device voice note recorder and player supporting short AAC clips
 * with normalized waveform sampling and size-capped Base64 encoding for Firestore sync.
 */
class VoiceNoteManager(private val context: Context) {
    private var recorder: MediaRecorder? = null
    private var player: MediaPlayer? = null
    private var currentRecordingFile: File? = null
    private var recordingStartMs: Long = 0L
    private val amplitudeSamples = mutableListOf<Int>()

    val isRecording: Boolean
        get() = recorder != null

    fun startRecording(): Result<Unit> {
        return try {
            cancelRecording()
            val dir = File(context.cacheDir, "voice_notes").apply { mkdirs() }
            val file = File(dir, "vn_${System.currentTimeMillis()}.m4a")
            val mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            mediaRecorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(32_000)
                setAudioSamplingRate(16_000)
                setMaxDuration(60_000)
                setOutputFile(file.absolutePath)
                prepare()
                start()
            }
            currentRecordingFile = file
            recordingStartMs = System.currentTimeMillis()
            amplitudeSamples.clear()
            recorder = mediaRecorder
            Result.success(Unit)
        } catch (e: Exception) {
            cancelRecording()
            Result.failure(e)
        }
    }

    fun sampleAmplitude(): Int {
        val raw = try {
            recorder?.maxAmplitude ?: 0
        } catch (_: Exception) {
            0
        }
        val normalized = ((raw / 28000f) * 85f + 15f).toInt().coerceIn(15, 100)
        amplitudeSamples.add(normalized)
        return normalized
    }

    fun stopRecording(): RecordedVoiceNote? {
        val activeRecorder = recorder ?: return null
        val file = currentRecordingFile
        recorder = null
        currentRecordingFile = null

        try {
            activeRecorder.stop()
        } catch (_: Exception) {
            // Short tap or empty recording
        } finally {
            try {
                activeRecorder.release()
            } catch (_: Exception) {
            }
        }

        if (file == null || !file.exists() || file.length() == 0L) {
            file?.delete()
            return null
        }

        val durationSec = ((System.currentTimeMillis() - recordingStartMs) / 1000L)
            .toInt()
            .coerceIn(1, 60)

        val encoded = try {
            val bytes = file.readBytes()
            val b64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
            if (b64.length <= 340_000) b64 else null
        } catch (_: Exception) {
            null
        }

        val waveform = buildNormalizedWaveform(amplitudeSamples, 24)
        return RecordedVoiceNote(
            filePath = file.absolutePath,
            durationSec = durationSec,
            audioBase64 = encoded,
            waveform = waveform
        )
    }

    fun cancelRecording() {
        val activeRecorder = recorder
        recorder = null
        val file = currentRecordingFile
        currentRecordingFile = null
        amplitudeSamples.clear()
        if (activeRecorder != null) {
            try {
                activeRecorder.stop()
            } catch (_: Exception) {
            }
            try {
                activeRecorder.release()
            } catch (_: Exception) {
            }
        }
        try {
            file?.delete()
        } catch (_: Exception) {
        }
    }

    fun playVoiceNote(
        messageId: String,
        localUri: String?,
        audioBase64: String?,
        onProgress: (Float) -> Unit,
        onComplete: () -> Unit
    ): Result<Int> {
        stopPlayback()
        return try {
            val playableFile = resolvePlayableFile(messageId, localUri, audioBase64)
                ?: return Result.failure(IllegalStateException("Audio clip unavailable"))

            val mediaPlayer = MediaPlayer().apply {
                setDataSource(playableFile.absolutePath)
                prepare()
                setOnCompletionListener {
                    stopPlayback()
                    onProgress(1f)
                    onComplete()
                }
                start()
            }
            player = mediaPlayer
            Result.success(mediaPlayer.duration)
        } catch (e: Exception) {
            stopPlayback()
            Result.failure(e)
        }
    }

    fun currentPlaybackProgress(): Float {
        val mp = player ?: return 0f
        return try {
            val dur = mp.duration.coerceAtLeast(1)
            (mp.currentPosition.toFloat() / dur.toFloat()).coerceIn(0f, 1f)
        } catch (_: Exception) {
            0f
        }
    }

    fun isPlaying(): Boolean {
        return try {
            player?.isPlaying == true
        } catch (_: Exception) {
            false
        }
    }

    fun stopPlayback() {
        val mp = player
        player = null
        if (mp != null) {
            try {
                if (mp.isPlaying) mp.stop()
            } catch (_: Exception) {
            }
            try {
                mp.release()
            } catch (_: Exception) {
            }
        }
    }

    fun release() {
        cancelRecording()
        stopPlayback()
    }

    private fun resolvePlayableFile(
        messageId: String,
        localUri: String?,
        audioBase64: String?
    ): File? {
        if (!localUri.isNullOrBlank()) {
            val direct = File(localUri.removePrefix("file://"))
            if (direct.exists() && direct.length() > 0L) return direct
        }
        if (!audioBase64.isNullOrBlank()) {
            val dir = File(context.cacheDir, "voice_notes_cache").apply { mkdirs() }
            val safeId = messageId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
            val cached = File(dir, "play_$safeId.m4a")
            if (!cached.exists() || cached.length() == 0L) {
                val bytes = Base64.decode(audioBase64, Base64.DEFAULT)
                cached.writeBytes(bytes)
            }
            if (cached.exists() && cached.length() > 0L) return cached
        }
        return null
    }

    companion object {
        fun buildNormalizedWaveform(samples: List<Int>, targetBars: Int = 24): List<Int> {
            if (samples.isEmpty()) {
                return List(targetBars) { idx ->
                    val wave = 28 + abs(((idx * 17 + 13) % 46) - 23) * 2
                    wave.coerceIn(18, 92)
                }
            }
            if (samples.size <= targetBars) {
                return List(targetBars) { idx ->
                    samples.getOrElse(idx % samples.size) { 35 }.coerceIn(15, 100)
                }
            }
            val bucketSize = samples.size.toFloat() / targetBars.toFloat()
            return List(targetBars) { bar ->
                val start = (bar * bucketSize).toInt().coerceIn(0, samples.lastIndex)
                val end = ((bar + 1) * bucketSize).toInt().coerceIn(start + 1, samples.size)
                val avg = samples.subList(start, end).average().toInt()
                avg.coerceIn(15, 100)
            }
        }
    }
}
