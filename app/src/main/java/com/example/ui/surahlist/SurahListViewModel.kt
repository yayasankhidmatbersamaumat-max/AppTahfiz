package com.example.ui.surahlist

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AyatProgressEntity
import com.example.data.local.AyatStatus
import com.example.data.model.SurahSummary
import com.example.data.repository.QuranRepository
import com.example.data.repository.TahfizProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SurahWithProgress(
  val surah: SurahSummary,
  val hafalCount: Int,
)

sealed interface SurahListUiState {
  data object Loading : SurahListUiState

  data class Success(
    val allSurahs: List<SurahWithProgress>,
    val filteredSurahs: List<SurahWithProgress>,
    val searchQuery: String = "",
  ) : SurahListUiState

  data class Error(val message: String) : SurahListUiState
}

class SurahListViewModel(application: Application) : AndroidViewModel(application) {
  private val repository: QuranRepository = QuranRepository.getInstance()
  private val progressRepository: TahfizProgressRepository =
    TahfizProgressRepository.getInstance(application)

  private val surahResultFlow = MutableStateFlow<Result<List<SurahSummary>>?>(null)
  private val searchQueryFlow = MutableStateFlow("")

  val uiState: StateFlow<SurahListUiState> =
    combine(surahResultFlow, progressRepository.allAyatProgress, searchQueryFlow) {
        result,
        allProgress,
        query ->
        if (result == null) return@combine SurahListUiState.Loading
        val surahs =
          result.getOrElse { error ->
            return@combine SurahListUiState.Error(
              error.message ?: "Gagal memuat daftar surah Juz 30."
            )
          }

        val hafalBySurah: Map<Int, Int> =
          allProgress
            .filter { it.status == AyatStatus.HAFAL }
            .groupingBy(AyatProgressEntity::surahNomor)
            .eachCount()

        val combined =
          surahs.map { surah ->
            SurahWithProgress(surah = surah, hafalCount = hafalBySurah[surah.nomor] ?: 0)
          }

        val trimmed = query.trim()
        val filtered =
          if (trimmed.isEmpty()) {
            combined
          } else {
            combined.filter { item ->
              item.surah.namaLatin.contains(trimmed, ignoreCase = true) ||
                item.surah.arti.contains(trimmed, ignoreCase = true) ||
                item.surah.nomor.toString() == trimmed
            }
          }

        SurahListUiState.Success(
          allSurahs = combined,
          filteredSurahs = filtered,
          searchQuery = query,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SurahListUiState.Loading,
      )

  init {
    loadSurahs(forceRefresh = false)
  }

  fun retry() {
    loadSurahs(forceRefresh = true)
  }

  fun onSearchQueryChange(query: String) {
    searchQueryFlow.value = query
  }

  private fun loadSurahs(forceRefresh: Boolean) {
    viewModelScope.launch {
      surahResultFlow.value = null
      surahResultFlow.value = repository.getJuz30Surahs(forceRefresh = forceRefresh)
    }
  }
}
