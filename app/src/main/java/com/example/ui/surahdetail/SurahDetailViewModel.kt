package com.example.ui.surahdetail

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.audio.DengarTiruPhase
import com.example.audio.DengarTiruPlayer
import com.example.audio.DengarTiruState
import com.example.audio.LocalAudioState
import com.example.audio.SetoranRecorderAndPlayer
import com.example.data.local.AyatProgressEntity
import com.example.data.local.EpochDayHelper
import com.example.data.local.SetoranRecordingEntity
import com.example.data.model.SurahDetail
import com.example.data.repository.QuranRepository
import com.example.data.repository.TahfizProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class SurahDetailTab(val label: String) {
  DENGAR_TIRU("Dengar & Tiru"),
  TES_HAFALAN("Tes Hafalan"),
  SAMBUNG_AYAT("Sambung Ayat"),
  SETORAN("Setoran"),
  DAFTAR_AYAT("Daftar Ayat"),
}

sealed interface SurahDetailUiState {
  data object Loading : SurahDetailUiState

  data class Success(
    val surah: SurahDetail,
    val currentAyatIndex: Int = 0,
    val showLatin: Boolean = true,
    val showTranslation: Boolean = true,
    val activeTab: SurahDetailTab = SurahDetailTab.DENGAR_TIRU,
    val isMurajaahTask: Boolean = false,
    val isTesHafalanRevealed: Boolean = false,
    val sambungChunkSize: Int = 3,
    val sambungRevealedCount: Int = 0,
    val progressByAyat: Map<Int, AyatProgressEntity> = emptyMap(),
    val latestSetoranByAyat: Map<Int, SetoranRecordingEntity> = emptyMap(),
    val setoranSentBanner: Boolean = false,
    val currentEpochDay: Long = EpochDayHelper.todayEpochDay(),
  ) : SurahDetailUiState

  data class Error(val message: String) : SurahDetailUiState
}

private data class LocalPracticeUiState(
  val currentAyatIndex: Int = 0,
  val showLatin: Boolean = true,
  val showTranslation: Boolean = true,
  val activeTab: SurahDetailTab = SurahDetailTab.DENGAR_TIRU,
  val isMurajaahTask: Boolean = false,
  val isTesHafalanRevealed: Boolean = false,
  val sambungChunkSize: Int = 3,
  val sambungRevealedCount: Int = 0,
  val setoranSentBanner: Boolean = false,
)

class SurahDetailViewModel(
  application: Application,
  savedStateHandle: SavedStateHandle,
) : AndroidViewModel(application) {

  private val repository: QuranRepository = QuranRepository.getInstance()
  private val progressRepository: TahfizProgressRepository =
    TahfizProgressRepository.getInstance(application)
  private val player = DengarTiruPlayer()
  private val recorder = SetoranRecorderAndPlayer(application)

  private val surahNomor: Int = checkNotNull(savedStateHandle.get<Int>("nomor"))
  private val initialAyatNumber: Int = savedStateHandle.get<Int>("ayat") ?: 1
  private val initialTabName: String? = savedStateHandle.get<String>("tab")
  private val initialIsMurajaah: Boolean = savedStateHandle.get<Boolean>("murajaah") ?: false

  private val surahResultFlow = MutableStateFlow<Result<SurahDetail>?>(null)
  private val practiceUiFlow =
    MutableStateFlow(
      LocalPracticeUiState(
        currentAyatIndex = (initialAyatNumber - 1).coerceAtLeast(0),
        activeTab =
          runCatching { SurahDetailTab.valueOf(initialTabName.orEmpty()) }
            .getOrDefault(SurahDetailTab.DENGAR_TIRU),
        isMurajaahTask = initialIsMurajaah,
      )
    )

  val dengarTiruState: StateFlow<DengarTiruState> = player.state
  val setoranAudioState: StateFlow<LocalAudioState> = recorder.state

  val uiState: StateFlow<SurahDetailUiState> =
    combine(
        surahResultFlow,
        practiceUiFlow,
        progressRepository.observeSurahProgress(surahNomor),
        progressRepository.observeSurahSetoran(surahNomor),
        progressRepository.simulatedDayOffset,
      ) { values ->
        @Suppress("UNCHECKED_CAST")
        val result = values[0] as Result<SurahDetail>?
        val local = values[1] as LocalPracticeUiState
        @Suppress("UNCHECKED_CAST")
        val progressList = values[2] as List<AyatProgressEntity>
        @Suppress("UNCHECKED_CAST")
        val setoranList = values[3] as List<SetoranRecordingEntity>
        val dayOffset = values[4] as Int

        if (result == null) return@combine SurahDetailUiState.Loading
        val surah =
          result.getOrElse { error ->
            return@combine SurahDetailUiState.Error(
              error.message ?: "Gagal memuat ayat surah."
            )
          }

        val safeIndex = local.currentAyatIndex.coerceIn(0, surah.ayat.lastIndex)
        val progressMap = progressList.associateBy { it.nomorAyat }
        val latestSetoranMap =
          setoranList.groupBy { it.nomorAyat }.mapValues { (_, list) -> list.first() }

        SurahDetailUiState.Success(
          surah = surah,
          currentAyatIndex = safeIndex,
          showLatin = local.showLatin,
          showTranslation = local.showTranslation,
          activeTab = local.activeTab,
          isMurajaahTask = local.isMurajaahTask,
          isTesHafalanRevealed = local.isTesHafalanRevealed,
          sambungChunkSize = local.sambungChunkSize,
          sambungRevealedCount = local.sambungRevealedCount,
          progressByAyat = progressMap,
          latestSetoranByAyat = latestSetoranMap,
          setoranSentBanner = local.setoranSentBanner,
          currentEpochDay = EpochDayHelper.todayEpochDay() + dayOffset,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SurahDetailUiState.Loading,
      )

  init {
    loadSurah(forceRefresh = false)
  }

  fun retry() {
    loadSurah(forceRefresh = true)
  }

  fun selectTab(tab: SurahDetailTab) {
    player.stop()
    if (tab != SurahDetailTab.SETORAN) {
      recorder.stopPlayback()
    }
    practiceUiFlow.update {
      it.copy(activeTab = tab, setoranSentBanner = false)
    }
  }

  fun selectAyat(index: Int, openPracticeTab: SurahDetailTab? = null) {
    val current = uiState.value as? SurahDetailUiState.Success ?: return
    if (index !in current.surah.ayat.indices) return
    if (index != current.currentAyatIndex) {
      player.stop()
      recorder.clearDraftRecording()
    }
    practiceUiFlow.update {
      it.copy(
        currentAyatIndex = index,
        activeTab = openPracticeTab ?: it.activeTab,
        isTesHafalanRevealed = false,
        sambungRevealedCount = 0,
        setoranSentBanner = false,
      )
    }
  }

  fun previousAyat() {
    val current = uiState.value as? SurahDetailUiState.Success ?: return
    if (current.currentAyatIndex > 0) {
      selectAyat(current.currentAyatIndex - 1)
    }
  }

  fun nextAyat() {
    val current = uiState.value as? SurahDetailUiState.Success ?: return
    if (current.currentAyatIndex < current.surah.ayat.lastIndex) {
      selectAyat(current.currentAyatIndex + 1)
    }
  }

  fun toggleLatin() {
    practiceUiFlow.update { it.copy(showLatin = !it.showLatin) }
  }

  fun toggleTranslation() {
    practiceUiFlow.update { it.copy(showTranslation = !it.showTranslation) }
  }

  // Dengar & Tiru
  fun setRepeatTarget(repeats: Int) {
    player.setRepeatTarget(repeats)
  }

  fun startDengarTiru() {
    val current = uiState.value as? SurahDetailUiState.Success ?: return
    val ayah = current.surah.ayat.getOrNull(current.currentAyatIndex) ?: return
    recorder.stopPlayback()
    player.startDengarTiru(ayah, dengarTiruState.value.selectedRepeats)
    viewModelScope.launch {
      progressRepository.recordListenProgress(
        surahNomor = current.surah.nomor,
        surahNamaLatin = current.surah.namaLatin,
        nomorAyat = ayah.nomorAyat,
      )
    }
  }

  fun togglePauseResume() {
    player.togglePauseResume()
  }

  fun skipImitationPause() {
    player.skipImitationPause()
  }

  fun stopPlayback() {
    player.stop()
  }

  // Tes Hafalan
  fun toggleTesHafalanReveal() {
    practiceUiFlow.update { it.copy(isTesHafalanRevealed = !it.isTesHafalanRevealed) }
  }

  fun playCurrentAyatHintOnce() {
    val current = uiState.value as? SurahDetailUiState.Success ?: return
    val ayah = current.surah.ayat.getOrNull(current.currentAyatIndex) ?: return
    recorder.stopPlayback()
    player.playSequence(listOf(ayah))
  }

  // Sambung Ayat
  fun setSambungChunkSize(size: Int) {
    practiceUiFlow.update {
      it.copy(sambungChunkSize = size.coerceIn(2, 4), sambungRevealedCount = 0)
    }
  }

  fun revealNextSambungAyat(maxRevealable: Int) {
    practiceUiFlow.update {
      it.copy(sambungRevealedCount = (it.sambungRevealedCount + 1).coerceAtMost(maxRevealable))
    }
  }

  fun resetSambungReveals() {
    practiceUiFlow.update { it.copy(sambungRevealedCount = 0) }
  }

  fun playSambungSequence() {
    val current = uiState.value as? SurahDetailUiState.Success ?: return
    val endExclusive =
      (current.currentAyatIndex + current.sambungChunkSize).coerceAtMost(current.surah.ayat.size)
    val chunk = current.surah.ayat.subList(current.currentAyatIndex, endExclusive)
    if (chunk.isNotEmpty()) {
      recorder.stopPlayback()
      player.playSequence(chunk)
    }
  }

  // Setoran
  fun startRecordingSetoran() {
    val current = uiState.value as? SurahDetailUiState.Success ?: return
    val ayah = current.surah.ayat.getOrNull(current.currentAyatIndex) ?: return
    player.stop()
    practiceUiFlow.update { it.copy(setoranSentBanner = false) }
    recorder.startRecording(surahNomor = current.surah.nomor, nomorAyat = ayah.nomorAyat)
  }

  fun stopRecordingSetoran() {
    recorder.stopRecording()
  }

  fun clearDraftSetoran() {
    recorder.clearDraftRecording()
  }

  fun togglePlayRecording(filePath: String) {
    player.stop()
    recorder.togglePlayFile(filePath)
  }

  fun submitRecordedSetoran() {
    val current = uiState.value as? SurahDetailUiState.Success ?: return
    val ayah = current.surah.ayat.getOrNull(current.currentAyatIndex) ?: return
    val audio = setoranAudioState.value
    val path = audio.recordedFilePath ?: return

    viewModelScope.launch {
      progressRepository.submitSetoran(
        surahNomor = current.surah.nomor,
        surahNamaLatin = current.surah.namaLatin,
        nomorAyat = ayah.nomorAyat,
        filePath = path,
        durationSec = audio.recordedDurationSec,
      )
      recorder.resetDraftReferenceAfterSubmit()
      practiceUiFlow.update { it.copy(setoranSentBanner = true) }
    }
  }

  private fun loadSurah(forceRefresh: Boolean) {
    viewModelScope.launch {
      surahResultFlow.value = null
      surahResultFlow.value = repository.getSurahDetail(nomor = surahNomor, forceRefresh = forceRefresh)
    }
  }

  override fun onCleared() {
    super.onCleared()
    player.release()
    recorder.release()
  }
}
