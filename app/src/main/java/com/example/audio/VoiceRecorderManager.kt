package com.example.audio

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import android.speech.SpeechRecognizer
import java.io.File

enum class RecordingStatus {
  IDLE,
  RECORDING,
  PAUSED,
}

class VoiceRecorderManager(private val context: Context) {
  private var recorder: MediaRecorder? = null
  private var player: MediaPlayer? = null
  private var currentOutputFile: File? = null
  private var startTimestamp: Long = 0L
  private var accumulatedDurationMs: Long = 0L

  fun isSpeechRecognitionSupported(): Boolean =
    runCatching { SpeechRecognizer.isRecognitionAvailable(context) }.getOrDefault(false)

  fun startRecording(): Result<File> = runCatching {
    stopPlayback()
    releaseRecorder()
    val dir = File(context.filesDir, "voice_notes").apply { mkdirs() }
    val file = File(dir, "voice_${System.currentTimeMillis()}.m4a")
    val mr =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        MediaRecorder(context)
      } else {
        @Suppress("DEPRECATION") MediaRecorder()
      }
    mr.apply {
      setAudioSource(MediaRecorder.AudioSource.MIC)
      setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
      setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
      setAudioEncodingBitRate(96_000)
      setAudioSamplingRate(44_100)
      setOutputFile(file.absolutePath)
      prepare()
      start()
    }
    recorder = mr
    currentOutputFile = file
    accumulatedDurationMs = 0L
    startTimestamp = System.currentTimeMillis()
    file
  }

  fun pauseRecording(): Boolean =
    runCatching {
      recorder?.pause()
      accumulatedDurationMs += (System.currentTimeMillis() - startTimestamp).coerceAtLeast(0L)
      true
    }.getOrDefault(false)

  fun resumeRecording(): Boolean =
    runCatching {
      recorder?.resume()
      startTimestamp = System.currentTimeMillis()
      true
    }.getOrDefault(false)

  fun stopRecording(wasPaused: Boolean): Pair<File, Long>? {
    val file = currentOutputFile ?: return null
    val totalMs =
      if (wasPaused) accumulatedDurationMs
      else accumulatedDurationMs + (System.currentTimeMillis() - startTimestamp).coerceAtLeast(0L)
    runCatching {
      recorder?.stop()
    }
    releaseRecorder()
    currentOutputFile = null
    return if (file.exists() && file.length() > 0L) file to totalMs.coerceAtLeast(1000L) else null
  }

  fun playFile(path: String, onCompletion: () -> Unit): Result<Int> = runCatching {
    stopPlayback()
    val file = File(path)
    require(file.exists()) { "Audio file missing on local storage" }
    val mp = MediaPlayer().apply {
      setDataSource(file.absolutePath)
      prepare()
      setOnCompletionListener {
        stopPlayback()
        onCompletion()
      }
      start()
    }
    player = mp
    mp.duration
  }

  fun currentPositionMs(): Int = runCatching { player?.currentPosition ?: 0 }.getOrDefault(0)
  fun durationMs(): Int = runCatching { player?.duration ?: 0 }.getOrDefault(0)
  fun isPlaying(): Boolean = runCatching { player?.isPlaying == true }.getOrDefault(false)

  fun stopPlayback() {
    runCatching {
      player?.stop()
      player?.release()
    }
    player = null
  }

  fun deleteAudioFile(path: String) {
    runCatching { File(path).delete() }
  }

  private fun releaseRecorder() {
    runCatching { recorder?.release() }
    recorder = null
  }

  fun releaseAll() {
    releaseRecorder()
    stopPlayback()
  }
}
