package com.example.audio

import android.media.AudioAttributes
import android.media.MediaPlayer
import com.example.data.model.AyatItem
import kotlin.math.ceil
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

enum class DengarTiruPhase {
  IDLE,
  PREPARING,
  LISTENING,
  IMITATING,
  PAUSED,
  COMPLETED,
  ERROR,
}

data class DengarTiruState(
  val phase: DengarTiruPhase = DengarTiruPhase.IDLE,
  val pausedFromPhase: DengarTiruPhase? = null,
  val selectedRepeats: Int = 3,
  val currentRepeat: Int = 0,
  val activeAyatNumber: Int? = null,
  val isSequenceMode: Boolean = false,
  val audioProgress: Float = 0f,
  val pauseTotalMs: Long = 5000L,
  val pauseRemainingMs: Long = 0L,
  val errorMessage: String? = null,
) {
  val isRunning: Boolean
    get() =
      phase == DengarTiruPhase.PREPARING ||
        phase == DengarTiruPhase.LISTENING ||
        phase == DengarTiruPhase.IMITATING ||
        phase == DengarTiruPhase.PAUSED

  val pauseSecondsRemaining: Int
    get() = ceil(pauseRemainingMs / 1000.0).toInt().coerceAtLeast(0)

  val pauseProgress: Float
    get() =
      if (pauseTotalMs <= 0L) 0f
      else (pauseRemainingMs.toFloat() / pauseTotalMs.toFloat()).coerceIn(0f, 1f)
}

class DengarTiruPlayer {
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
  private val _state = MutableStateFlow(DengarTiruState())
  val state: StateFlow<DengarTiruState> = _state.asStateFlow()

  private var mediaPlayer: MediaPlayer? = null
  private var currentAudioUrl: String? = null
  private var progressJob: Job? = null
  private var pauseJob: Job? = null
  private var computedPauseMs: Long = 5000L
  private var sessionToken: Long = 0L
  private var sequenceQueue: List<AyatItem> = emptyList()
  private var sequenceIndex: Int = 0

  fun setRepeatTarget(repeats: Int) {
    if (repeats !in listOf(3, 5, 10)) return
    _state.update { it.copy(selectedRepeats = repeats) }
  }

  fun startDengarTiru(ayah: AyatItem, repeatTarget: Int = _state.value.selectedRepeats) {
    if (ayah.audioUrl05.isBlank()) {
      _state.update {
        it.copy(
          phase = DengarTiruPhase.ERROR,
          errorMessage = "Audio untuk ayat ${ayah.nomorAyat} belum tersedia.",
        )
      }
      return
    }

    stopInternal(resetPhase = false)
    sequenceQueue = emptyList()
    sequenceIndex = 0
    val token = ++sessionToken
    currentAudioUrl = ayah.audioUrl05

    _state.update {
      it.copy(
        phase = DengarTiruPhase.PREPARING,
        pausedFromPhase = null,
        selectedRepeats = repeatTarget,
        currentRepeat = 1,
        activeAyatNumber = ayah.nomorAyat,
        isSequenceMode = false,
        audioProgress = 0f,
        pauseRemainingMs = 0L,
        errorMessage = null,
      )
    }

    prepareAndPlay(ayah.audioUrl05, token)
  }

  fun playSequence(ayahs: List<AyatItem>) {
    val valid = ayahs.filter { it.audioUrl05.isNotBlank() }
    if (valid.isEmpty()) {
      _state.update {
        it.copy(
          phase = DengarTiruPhase.ERROR,
          errorMessage = "Audio sambung ayat belum tersedia.",
        )
      }
      return
    }
    stopInternal(resetPhase = false)
    sequenceQueue = valid
    sequenceIndex = 0
    val token = ++sessionToken
    val first = valid.first()
    currentAudioUrl = first.audioUrl05
    _state.update {
      it.copy(
        phase = DengarTiruPhase.PREPARING,
        pausedFromPhase = null,
        currentRepeat = 1,
        activeAyatNumber = first.nomorAyat,
        isSequenceMode = true,
        audioProgress = 0f,
        pauseRemainingMs = 0L,
        errorMessage = null,
      )
    }
    prepareAndPlay(first.audioUrl05, token)
  }

  fun togglePauseResume() {
    val current = _state.value
    when (current.phase) {
      DengarTiruPhase.LISTENING -> {
        progressJob?.cancel()
        try {
          mediaPlayer?.takeIf { it.isPlaying }?.pause()
        } catch (_: IllegalStateException) {}
        _state.update {
          it.copy(phase = DengarTiruPhase.PAUSED, pausedFromPhase = DengarTiruPhase.LISTENING)
        }
      }
      DengarTiruPhase.IMITATING -> {
        pauseJob?.cancel()
        _state.update {
          it.copy(phase = DengarTiruPhase.PAUSED, pausedFromPhase = DengarTiruPhase.IMITATING)
        }
      }
      DengarTiruPhase.PAUSED -> {
        val token = sessionToken
        when (current.pausedFromPhase) {
          DengarTiruPhase.LISTENING -> {
            try {
              mediaPlayer?.start()
              _state.update {
                it.copy(phase = DengarTiruPhase.LISTENING, pausedFromPhase = null)
              }
              startAudioProgressTracker(token)
            } catch (_: IllegalStateException) {
              val url = currentAudioUrl
              if (url != null) prepareAndPlay(url, token) else stop()
            }
          }
          DengarTiruPhase.IMITATING -> {
            _state.update { it.copy(phase = DengarTiruPhase.IMITATING, pausedFromPhase = null) }
            runImitationCountdown(current.pauseRemainingMs, token)
          }
          else -> stop()
        }
      }
      else -> Unit
    }
  }

  fun skipImitationPause() {
    val current = _state.value
    if (
      current.phase == DengarTiruPhase.IMITATING ||
        (current.phase == DengarTiruPhase.PAUSED &&
          current.pausedFromPhase == DengarTiruPhase.IMITATING)
    ) {
      pauseJob?.cancel()
      proceedAfterImitation(sessionToken)
    }
  }

  fun stop() {
    sessionToken++
    sequenceQueue = emptyList()
    sequenceIndex = 0
    stopInternal(resetPhase = true)
  }

  fun release() {
    stop()
    scope.cancel()
  }

  private fun stopInternal(resetPhase: Boolean) {
    progressJob?.cancel()
    progressJob = null
    pauseJob?.cancel()
    pauseJob = null
    releaseMediaPlayer()
    currentAudioUrl = null
    if (resetPhase) {
      _state.update {
        it.copy(
          phase = DengarTiruPhase.IDLE,
          pausedFromPhase = null,
          currentRepeat = 0,
          activeAyatNumber = null,
          audioProgress = 0f,
          pauseRemainingMs = 0L,
          errorMessage = null,
        )
      }
    }
  }

  private fun releaseMediaPlayer() {
    mediaPlayer?.let { mp ->
      try {
        mp.setOnPreparedListener(null)
        mp.setOnCompletionListener(null)
        mp.setOnErrorListener(null)
        if (mp.isPlaying) {
          mp.stop()
        }
        mp.release()
      } catch (_: Exception) {}
    }
    mediaPlayer = null
  }

  private fun prepareAndPlay(url: String, token: Long) {
    releaseMediaPlayer()
    try {
      val mp =
        MediaPlayer().apply {
          setAudioAttributes(
            AudioAttributes.Builder()
              .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
              .setUsage(AudioAttributes.USAGE_MEDIA)
              .build()
          )
          setDataSource(url)
          setOnPreparedListener { player ->
            if (token != sessionToken) {
              player.release()
              return@setOnPreparedListener
            }
            val durationMs = player.duration.takeIf { it > 0 } ?: 4000
            val pauseSeconds = (ceil(durationMs / 1000.0).toInt() + 1).coerceIn(4, 15)
            computedPauseMs = pauseSeconds * 1000L
            player.start()
            _state.update {
              it.copy(
                phase = DengarTiruPhase.LISTENING,
                pausedFromPhase = null,
                audioProgress = 0f,
                pauseTotalMs = computedPauseMs,
                errorMessage = null,
              )
            }
            startAudioProgressTracker(token)
          }
          setOnCompletionListener {
            if (token != sessionToken) return@setOnCompletionListener
            progressJob?.cancel()
            _state.update { it.copy(audioProgress = 1f) }
            if (_state.value.isSequenceMode) {
              val nextIdx = sequenceIndex + 1
              if (nextIdx < sequenceQueue.size) {
                sequenceIndex = nextIdx
                val nextAyat = sequenceQueue[nextIdx]
                currentAudioUrl = nextAyat.audioUrl05
                _state.update {
                  it.copy(
                    phase = DengarTiruPhase.PREPARING,
                    activeAyatNumber = nextAyat.nomorAyat,
                    audioProgress = 0f,
                  )
                }
                prepareAndPlay(nextAyat.audioUrl05, token)
              } else {
                _state.update {
                  it.copy(
                    phase = DengarTiruPhase.COMPLETED,
                    pausedFromPhase = null,
                    audioProgress = 1f,
                  )
                }
              }
            } else {
              startImitationPhase(token)
            }
          }
          setOnErrorListener { _, _, _ ->
            if (token != sessionToken) return@setOnErrorListener true
            progressJob?.cancel()
            pauseJob?.cancel()
            _state.update {
              it.copy(
                phase = DengarTiruPhase.ERROR,
                errorMessage = "Audio gagal diputar. Periksa koneksi internet lalu coba lagi.",
              )
            }
            true
          }
          prepareAsync()
        }
      mediaPlayer = mp
    } catch (_: Exception) {
      if (token == sessionToken) {
        _state.update {
          it.copy(
            phase = DengarTiruPhase.ERROR,
            errorMessage = "Audio tidak dapat dibuka. Silakan coba lagi.",
          )
        }
      }
    }
  }

  private fun startAudioProgressTracker(token: Long) {
    progressJob?.cancel()
    progressJob =
      scope.launch {
        while (token == sessionToken && _state.value.phase == DengarTiruPhase.LISTENING) {
          val mp = mediaPlayer ?: break
          try {
            val duration = mp.duration
            if (duration > 0) {
              val progress = (mp.currentPosition.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
              _state.update { it.copy(audioProgress = progress) }
            }
          } catch (_: IllegalStateException) {
            break
          }
          delay(80L)
        }
      }
  }

  private fun startImitationPhase(token: Long) {
    val totalMs = computedPauseMs
    _state.update {
      it.copy(
        phase = DengarTiruPhase.IMITATING,
        pausedFromPhase = null,
        pauseTotalMs = totalMs,
        pauseRemainingMs = totalMs,
      )
    }
    runImitationCountdown(totalMs, token)
  }

  private fun runImitationCountdown(initialRemainingMs: Long, token: Long) {
    pauseJob?.cancel()
    pauseJob =
      scope.launch {
        var remaining = initialRemainingMs
        val step = 100L
        while (remaining > 0L && token == sessionToken) {
          delay(step)
          remaining = (remaining - step).coerceAtLeast(0L)
          _state.update { it.copy(pauseRemainingMs = remaining) }
        }
        if (token == sessionToken && remaining <= 0L) {
          proceedAfterImitation(token)
        }
      }
  }

  private fun proceedAfterImitation(token: Long) {
    if (token != sessionToken) return
    val current = _state.value
    if (current.currentRepeat < current.selectedRepeats) {
      val nextRepeat = current.currentRepeat + 1
      _state.update {
        it.copy(
          phase = DengarTiruPhase.LISTENING,
          pausedFromPhase = null,
          currentRepeat = nextRepeat,
          audioProgress = 0f,
          pauseRemainingMs = 0L,
        )
      }
      val mp = mediaPlayer
      val url = currentAudioUrl
      if (mp != null) {
        try {
          mp.seekTo(0)
          mp.start()
          startAudioProgressTracker(token)
          return
        } catch (_: Exception) {
          // Fallback to re-preparing if seekTo/start fails
        }
      }
      if (url != null) {
        _state.update { it.copy(phase = DengarTiruPhase.PREPARING) }
        prepareAndPlay(url, token)
      } else {
        stop()
      }
    } else {
      _state.update {
        it.copy(
          phase = DengarTiruPhase.COMPLETED,
          pausedFromPhase = null,
          audioProgress = 1f,
          pauseRemainingMs = 0L,
        )
      }
    }
  }
}
