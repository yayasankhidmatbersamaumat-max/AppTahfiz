package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LocalAudioState(
  val isRecording: Boolean = false,
  val recordingSeconds: Int = 0,
  val recordedFilePath: String? = null,
  val recordedDurationSec: Int = 0,
  val playingFilePath: String? = null,
  val playbackProgress: Float = 0f,
  val errorMessage: String? = null,
)

class SetoranRecorderAndPlayer(private val context: Context) {
  private val appContext = context.applicationContext
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

  private val _state = MutableStateFlow(LocalAudioState())
  val state: StateFlow<LocalAudioState> = _state.asStateFlow()

  private var mediaRecorder: MediaRecorder? = null
  private var mediaPlayer: MediaPlayer? = null
  private var timerJob: Job? = null
  private var playbackJob: Job? = null
  private var activeRecordingFile: File? = null
  private var recordStartMs: Long = 0L

  fun startRecording(surahNomor: Int, nomorAyat: Int) {
    stopPlayback()
    releaseRecorder(deleteFile = false)

    val dir = File(appContext.filesDir, "setoran").apply { mkdirs() }
    val outFile = File(dir, "setoran_${surahNomor}_${nomorAyat}_${System.currentTimeMillis()}.m4a")
    activeRecordingFile = outFile

    try {
      val recorder =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
          MediaRecorder(appContext)
        } else {
          @Suppress("DEPRECATION") MediaRecorder()
        }

      recorder.apply {
        setAudioSource(MediaRecorder.AudioSource.MIC)
        setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
        setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
        setAudioEncodingBitRate(96000)
        setAudioSamplingRate(44100)
        setOutputFile(outFile.absolutePath)
        prepare()
        start()
      }

      mediaRecorder = recorder
      recordStartMs = System.currentTimeMillis()
      _state.update {
        it.copy(
          isRecording = true,
          recordingSeconds = 0,
          recordedFilePath = null,
          recordedDurationSec = 0,
          errorMessage = null,
        )
      }

      timerJob?.cancel()
      timerJob =
        scope.launch {
          while (_state.value.isRecording) {
            val elapsed = ((System.currentTimeMillis() - recordStartMs) / 1000L).toInt()
            _state.update { it.copy(recordingSeconds = elapsed) }
            delay(250L)
          }
        }
    } catch (_: Exception) {
      outFile.delete()
      activeRecordingFile = null
      _state.update {
        it.copy(
          isRecording = false,
          errorMessage = "Tidak bisa mulai merekam suara. Pastikan mikrofon tersedia.",
        )
      }
    }
  }

  fun stopRecording() {
    timerJob?.cancel()
    timerJob = null
    val recorder = mediaRecorder ?: return
    val file = activeRecordingFile
    val elapsedSec =
      ((System.currentTimeMillis() - recordStartMs) / 1000L).toInt().coerceAtLeast(1)

    try {
      recorder.stop()
      recorder.release()
      mediaRecorder = null
      if (file != null && file.exists() && file.length() > 0L) {
        _state.update {
          it.copy(
            isRecording = false,
            recordedFilePath = file.absolutePath,
            recordedDurationSec = elapsedSec,
            errorMessage = null,
          )
        }
      } else {
        file?.delete()
        _state.update {
          it.copy(
            isRecording = false,
            recordedFilePath = null,
            errorMessage = "Rekaman kosong. Coba rekam lagi ya.",
          )
        }
      }
    } catch (_: Exception) {
      try {
        recorder.release()
      } catch (_: Exception) {}
      mediaRecorder = null
      file?.delete()
      _state.update {
        it.copy(
          isRecording = false,
          recordedFilePath = null,
          errorMessage = "Rekaman terlalu pendek. Coba tahan lebih lama saat membaca.",
        )
      }
    }
  }

  fun clearDraftRecording() {
    stopPlayback()
    _state.value.recordedFilePath?.let { path -> File(path).delete() }
    _state.update {
      it.copy(recordedFilePath = null, recordedDurationSec = 0, errorMessage = null)
    }
  }

  fun resetDraftReferenceAfterSubmit() {
    stopPlayback()
    _state.update {
      it.copy(recordedFilePath = null, recordedDurationSec = 0, errorMessage = null)
    }
  }

  fun togglePlayFile(filePath: String) {
    if (_state.value.playingFilePath == filePath) {
      stopPlayback()
      return
    }
    stopPlayback()
    val file = File(filePath)
    if (!file.exists()) {
      _state.update { it.copy(errorMessage = "File rekaman tidak ditemukan.") }
      return
    }

    try {
      val mp =
        MediaPlayer().apply {
          setAudioAttributes(
            AudioAttributes.Builder()
              .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
              .setUsage(AudioAttributes.USAGE_MEDIA)
              .build()
          )
          setDataSource(filePath)
          setOnPreparedListener { player ->
            player.start()
            _state.update {
              it.copy(playingFilePath = filePath, playbackProgress = 0f, errorMessage = null)
            }
            playbackJob?.cancel()
            playbackJob =
              scope.launch {
                while (_state.value.playingFilePath == filePath) {
                  val active = mediaPlayer ?: break
                  try {
                    val dur = active.duration
                    if (dur > 0) {
                      _state.update {
                        it.copy(
                          playbackProgress =
                            (active.currentPosition.toFloat() / dur.toFloat()).coerceIn(0f, 1f)
                        )
                      }
                    }
                  } catch (_: IllegalStateException) {
                    break
                  }
                  delay(80L)
                }
              }
          }
          setOnCompletionListener { stopPlayback() }
          setOnErrorListener { _, _, _ ->
            stopPlayback()
            _state.update { it.copy(errorMessage = "Rekaman gagal diputar.") }
            true
          }
          prepareAsync()
        }
      mediaPlayer = mp
    } catch (_: Exception) {
      stopPlayback()
      _state.update { it.copy(errorMessage = "Tidak bisa memutar rekaman.") }
    }
  }

  fun stopPlayback() {
    playbackJob?.cancel()
    playbackJob = null
    mediaPlayer?.let { mp ->
      try {
        mp.setOnPreparedListener(null)
        mp.setOnCompletionListener(null)
        mp.setOnErrorListener(null)
        if (mp.isPlaying) mp.stop()
        mp.release()
      } catch (_: Exception) {}
    }
    mediaPlayer = null
    _state.update { it.copy(playingFilePath = null, playbackProgress = 0f) }
  }

  private fun releaseRecorder(deleteFile: Boolean) {
    timerJob?.cancel()
    timerJob = null
    mediaRecorder?.let { rec ->
      try {
        rec.stop()
      } catch (_: Exception) {}
      try {
        rec.release()
      } catch (_: Exception) {}
    }
    mediaRecorder = null
    if (deleteFile) {
      activeRecordingFile?.delete()
    }
    activeRecordingFile = null
  }

  fun release() {
    releaseRecorder(deleteFile = true)
    stopPlayback()
    scope.cancel()
  }
}
