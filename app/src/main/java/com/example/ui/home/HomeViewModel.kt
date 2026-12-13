package com.example.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AyatProgressEntity
import com.example.data.local.AyatStatus
import com.example.data.local.EpochDayHelper
import com.example.data.model.SurahSummary
import com.example.data.repository.QuranRepository
import com.example.data.repository.TahfizProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class NewAyatTask(
  val surahNomor: Int,
  val surahNamaLatin: String,
  val nomorAyat: Int,
  val currentStatus: String,
)

data class SurahProgressSummary(
  val surah: SurahSummary,
  val hafalCount: Int,
  val waitingReviewCount: Int,
)

sealed interface HomeUiState {
  data object Loading : HomeUiState

  data class Ready(
    val starsEarned: Int,
    val totalHafalCount: Int,
    val totalJuz30Ayat: Int,
    val dailyNewTarget: Int,
    val todayMemorizedCount: Int,
    val pendingSetoranCount: Int,
    val dueMurajaah: List<AyatProgressEntity>,
    val newAyatTasks: List<NewAyatTask>,
    val surahProgressList: List<SurahProgressSummary>,
    val surahLoadError: String? = null,
  ) : HomeUiState
}

class HomeViewModel(application: Application) : AndroidViewModel(application) {
  private val quranRepository = QuranRepository.getInstance()
  private val progressRepository = TahfizProgressRepository.getInstance(application)

  private val surahsState = MutableStateFlow<Result<List<SurahSummary>>?>(null)

  val uiState: StateFlow<HomeUiState> =
    combine(
        surahsState,
        progressRepository.allAyatProgress,
        progressRepository.observeDueMurajaah(),
        progressRepository.observeTodayMemorizedCount(),
        progressRepository.parentSettings,
        progressRepository.pendingSetoran,
      ) { values ->
        @Suppress("UNCHECKED_CAST")
        val surahResult = values[0] as Result<List<SurahSummary>>?
        @Suppress("UNCHECKED_CAST")
        val allProgress = values[1] as List<AyatProgressEntity>
        @Suppress("UNCHECKED_CAST")
        val dueMurajaah = values[2] as List<AyatProgressEntity>
        val todayMemorized = values[3] as Int
        val settings = values[4] as com.example.data.local.ParentSettingsEntity
        @Suppress("UNCHECKED_CAST")
        val pendingSetoran = values[5] as List<com.example.data.local.SetoranRecordingEntity>

        if (surahResult == null) {
          return@combine HomeUiState.Loading
        }

        val surahs = surahResult.getOrNull().orEmpty()
        val surahError = surahResult.exceptionOrNull()?.message

        val progressById = allProgress.associateBy { it.id }
        val progressBySurah = allProgress.groupBy { it.surahNomor }
        val totalHafal = allProgress.count { it.status == AyatStatus.HAFAL }
        val totalJuz30 = surahs.sumOf { it.jumlahAyat }
        val dailyTarget = settings.dailyNewTarget.coerceIn(1, TahfizProgressRepository.MAX_DAILY_NEW_AYAT)
        val remainingNewToday = (dailyTarget - todayMemorized).coerceAtLeast(0)

        val suggestedTasks = mutableListOf<NewAyatTask>()
        if (surahs.isNotEmpty() && remainingNewToday > 0) {
          for (surah in surahs) {
            if (suggestedTasks.size >= remainingNewToday) break
            for (ayatNo in 1..surah.jumlahAyat) {
              if (suggestedTasks.size >= remainingNewToday) break
              val id = AyatProgressEntity.makeId(surah.nomor, ayatNo)
              val existing = progressById[id]
              if (existing?.status != AyatStatus.HAFAL) {
                suggestedTasks.add(
                  NewAyatTask(
                    surahNomor = surah.nomor,
                    surahNamaLatin = surah.namaLatin,
                    nomorAyat = ayatNo,
                    currentStatus = existing?.status ?: AyatStatus.BELUM,
                  )
                )
              }
            }
          }
        }

        val surahSummaries =
          surahs
            .map { surah ->
              val items = progressBySurah[surah.nomor].orEmpty()
              SurahProgressSummary(
                surah = surah,
                hafalCount = items.count { it.status == AyatStatus.HAFAL },
                waitingReviewCount = items.count { it.status == AyatStatus.MENUNGGU_SETORAN },
              )
            }
            .filter { it.hafalCount > 0 || it.waitingReviewCount > 0 || it.surah.nomor == 114 }
            .take(5)

        HomeUiState.Ready(
          starsEarned = settings.starsEarned,
          totalHafalCount = totalHafal,
          totalJuz30Ayat = totalJuz30,
          dailyNewTarget = dailyTarget,
          todayMemorizedCount = todayMemorized,
          pendingSetoranCount = pendingSetoran.size,
          dueMurajaah = dueMurajaah,
          newAyatTasks = suggestedTasks,
          surahProgressList = surahSummaries,
          surahLoadError = surahError,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState.Loading,
      )

  init {
    loadSurahs(forceRefresh = false)
  }

  fun retryLoadSurahs() {
    loadSurahs(forceRefresh = true)
  }

  fun todayEpochDay(): Long = EpochDayHelper.todayEpochDay()

  private fun loadSurahs(forceRefresh: Boolean) {
    viewModelScope.launch {
      surahsState.value = null
      surahsState.value = quranRepository.getJuz30Surahs(forceRefresh = forceRefresh)
    }
  }
}
