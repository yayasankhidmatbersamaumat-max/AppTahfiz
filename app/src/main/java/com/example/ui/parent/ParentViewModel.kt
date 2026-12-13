package com.example.ui.parent

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.LocalAudioState
import com.example.audio.SetoranRecorderAndPlayer
import com.example.data.local.AyatProgressEntity
import com.example.data.local.AyatStatus
import com.example.data.local.ParentSettingsEntity
import com.example.data.local.SetoranRecordingEntity
import com.example.data.local.SetoranStatus
import com.example.data.model.AyatItem
import com.example.data.model.SurahSummary
import com.example.data.repository.QuranRepository
import com.example.data.repository.TahfizProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ParentTab(val label: String) {
  SETORAN("Setoran"),
  PROGRES("Progres"),
  PENGATURAN("Pengaturan"),
}

data class ParentSurahProgress(
  val surah: SurahSummary,
  val hafalCount: Int,
)

data class ParentUiState(
  val isUnlocked: Boolean = false,
  val pinInput: String = "",
  val pinError: String? = null,
  val isDefaultPin: Boolean = true,
  val activeTab: ParentTab = ParentTab.SETORAN,
  val pendingSetoran: List<SetoranRecordingEntity> = emptyList(),
  val reviewedSetoran: List<SetoranRecordingEntity> = emptyList(),
  val totalHafalCount: Int = 0,
  val starsEarned: Int = 0,
  val totalLancarCount: Int = 0,
  val dailyNewTarget: Int = 3,
  val surahProgressList: List<ParentSurahProgress> = emptyList(),
  val expandedReferenceAyat: Map<Long, AyatItem> = emptyMap(),
  val newPinInput: String = "",
  val settingsMessage: String? = null,
  val simulatedDayOffset: Int = 0,
)

private data class ParentLocalState(
  val isUnlocked: Boolean = false,
  val pinInput: String = "",
  val pinError: String? = null,
  val activeTab: ParentTab = ParentTab.SETORAN,
  val expandedReferenceAyat: Map<Long, AyatItem> = emptyMap(),
  val newPinInput: String = "",
  val settingsMessage: String? = null,
)

class ParentViewModel(application: Application) : AndroidViewModel(application) {
  private val progressRepository = TahfizProgressRepository.getInstance(application)
  private val quranRepository = QuranRepository.getInstance()
  private val audioPlayer = SetoranRecorderAndPlayer(application)

  private val localState = MutableStateFlow(ParentLocalState())
  private val surahsFlow = MutableStateFlow<List<SurahSummary>>(emptyList())

  val audioState: StateFlow<LocalAudioState> = audioPlayer.state

  val uiState: StateFlow<ParentUiState> =
    combine(
        localState,
        progressRepository.parentSettings,
        progressRepository.allSetoran,
        progressRepository.allAyatProgress,
        surahsFlow,
        progressRepository.simulatedDayOffset,
      ) { values ->
        val local = values[0] as ParentLocalState
        val settings = values[1] as ParentSettingsEntity
        @Suppress("UNCHECKED_CAST")
        val allSetoran = values[2] as List<SetoranRecordingEntity>
        @Suppress("UNCHECKED_CAST")
        val allProgress = values[3] as List<AyatProgressEntity>
        @Suppress("UNCHECKED_CAST")
        val surahs = values[4] as List<SurahSummary>
        val simulatedDayOffset = values[5] as Int

        val pending = allSetoran.filter { it.status == SetoranStatus.MENUNGGU }
        val reviewed = allSetoran.filter { it.status != SetoranStatus.MENUNGGU }.take(15)
        val totalHafal = allProgress.count { it.status == AyatStatus.HAFAL }
        val totalLancar = allSetoran.count { it.status == SetoranStatus.LANCAR }

        val hafalBySurah =
          allProgress
            .filter { it.status == AyatStatus.HAFAL }
            .groupingBy { it.surahNomor }
            .eachCount()

        val surahProgress =
          surahs.map { surah ->
            ParentSurahProgress(surah = surah, hafalCount = hafalBySurah[surah.nomor] ?: 0)
          }

        ParentUiState(
          isUnlocked = local.isUnlocked,
          pinInput = local.pinInput,
          pinError = local.pinError,
          isDefaultPin = settings.isDefaultPin,
          activeTab = local.activeTab,
          pendingSetoran = pending,
          reviewedSetoran = reviewed,
          totalHafalCount = totalHafal,
          starsEarned = settings.starsEarned,
          totalLancarCount = totalLancar,
          dailyNewTarget = settings.dailyNewTarget,
          surahProgressList = surahProgress,
          expandedReferenceAyat = local.expandedReferenceAyat,
          newPinInput = local.newPinInput,
          settingsMessage = local.settingsMessage,
          simulatedDayOffset = simulatedDayOffset,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ParentUiState(),
      )

  init {
    viewModelScope.launch {
      quranRepository.getJuz30Surahs().onSuccess { surahs -> surahsFlow.value = surahs }
    }
  }

  fun appendPinDigit(digit: String) {
    if (digit.length != 1 || !digit[0].isDigit()) return
    val current = localState.value.pinInput
    if (current.length >= 4) return
    val updated = current + digit
    localState.update { it.copy(pinInput = updated, pinError = null) }
    if (updated.length == 4) {
      viewModelScope.launch {
        val valid = progressRepository.verifyPin(updated)
        if (valid) {
          localState.update { it.copy(isUnlocked = true, pinInput = "", pinError = null) }
        } else {
          localState.update { it.copy(pinInput = "", pinError = "PIN salah. Silakan coba lagi.") }
        }
      }
    }
  }

  fun backspacePin() {
    localState.update { state ->
      if (state.pinInput.isEmpty()) state
      else state.copy(pinInput = state.pinInput.dropLast(1), pinError = null)
    }
  }

  fun lockParentMode() {
    audioPlayer.stopPlayback()
    localState.update {
      it.copy(isUnlocked = false, pinInput = "", pinError = null, settingsMessage = null)
    }
  }

  fun selectTab(tab: ParentTab) {
    localState.update { it.copy(activeTab = tab, settingsMessage = null) }
  }

  fun togglePlayRecording(filePath: String) {
    audioPlayer.togglePlayFile(filePath)
  }

  fun stopPlayback() {
    audioPlayer.stopPlayback()
  }

  fun toggleReferenceAyat(setoran: SetoranRecordingEntity) {
    val currentMap = localState.value.expandedReferenceAyat
    if (currentMap.containsKey(setoran.id)) {
      localState.update { it.copy(expandedReferenceAyat = currentMap - setoran.id) }
      return
    }
    viewModelScope.launch {
      quranRepository.getSurahDetail(setoran.surahNomor).onSuccess { detail ->
        val ayah = detail.ayat.firstOrNull { it.nomorAyat == setoran.nomorAyat } ?: return@onSuccess
        localState.update {
          it.copy(expandedReferenceAyat = it.expandedReferenceAyat + (setoran.id to ayah))
        }
      }
    }
  }

  fun reviewSetoran(setoran: SetoranRecordingEntity, lancar: Boolean) {
    if (audioState.value.playingFilePath == setoran.filePath) {
      audioPlayer.stopPlayback()
    }
    viewModelScope.launch {
      progressRepository.reviewSetoran(setoranId = setoran.id, lancar = lancar)
    }
  }

  fun updateDailyNewTarget(target: Int) {
    viewModelScope.launch {
      progressRepository.updateDailyNewTarget(target)
      localState.update {
        it.copy(settingsMessage = "Target ayat baru per hari diubah menjadi $target ayat.")
      }
    }
  }

  fun onNewPinInputChange(value: String) {
    val digitsOnly = value.filter { it.isDigit() }.take(4)
    localState.update { it.copy(newPinInput = digitsOnly, settingsMessage = null) }
  }

  fun saveNewPin() {
    val candidate = localState.value.newPinInput
    if (candidate.length != 4) {
      localState.update { it.copy(settingsMessage = "PIN harus terdiri dari 4 angka.") }
      return
    }
    viewModelScope.launch {
      val ok = progressRepository.updatePin(candidate)
      if (ok) {
        localState.update {
          it.copy(newPinInput = "", settingsMessage = "PIN Orang Tua berhasil diperbarui.")
        }
      }
    }
  }

  fun advanceSimulatedDays(days: Int) {
    progressRepository.advanceSimulatedDays(days)
  }

  fun resetSimulatedDate() {
    progressRepository.resetSimulatedDate()
  }

  override fun onCleared() {
    super.onCleared()
    audioPlayer.release()
  }
}
