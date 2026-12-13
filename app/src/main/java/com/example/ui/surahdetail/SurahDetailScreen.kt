package com.example.ui.surahdetail

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.audio.DengarTiruPhase
import com.example.audio.DengarTiruState
import com.example.audio.LocalAudioState
import com.example.data.local.AyatProgressEntity
import com.example.data.local.AyatStatus
import com.example.data.local.EpochDayHelper
import com.example.data.local.SetoranRecordingEntity
import com.example.data.local.SetoranStatus
import com.example.data.model.AyatItem
import com.example.data.model.SurahDetail
import com.example.ui.theme.AmiriQuranFontFamily
import com.example.ui.theme.ArabicAyahStyle
import com.example.ui.theme.ArabicSurahTitleStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurahDetailScreen(
  onBackClick: () -> Unit,
  viewModel: SurahDetailViewModel = viewModel(),
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val dengarTiruState by viewModel.dengarTiruState.collectAsStateWithLifecycle()
  val setoranAudioState by viewModel.setoranAudioState.collectAsStateWithLifecycle()

  DisposableEffect(Unit) {
    onDispose { viewModel.stopPlayback() }
  }

  val topTitle =
    when (val state = uiState) {
      is SurahDetailUiState.Success -> state.surah.namaLatin
      else -> "Memuat Surah"
    }
  val topSubtitle =
    when (val state = uiState) {
      is SurahDetailUiState.Success ->
        "${state.surah.arti} • ${state.surah.jumlahAyat} Ayat"
      else -> null
    }
  val topArabic =
    when (val state = uiState) {
      is SurahDetailUiState.Success -> state.surah.namaArab
      else -> null
    }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets.safeDrawing,
    topBar = {
      TopAppBar(
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            titleContentColor = MaterialTheme.colorScheme.onBackground,
          ),
        navigationIcon = {
          IconButton(
            onClick = {
              viewModel.stopPlayback()
              onBackClick()
            },
            modifier = Modifier.size(48.dp).testTag("back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = "Kembali",
            )
          }
        },
        title = {
          Column {
            Text(
              text = topTitle,
              style = MaterialTheme.typography.titleLarge,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            if (topSubtitle != null) {
              Text(
                text = topSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        },
        actions = {
          if (topArabic != null) {
            Text(
              text = topArabic,
              style = ArabicSurahTitleStyle,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.padding(end = 16.dp),
            )
          }
        },
      )
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(modifier = Modifier.fillMaxSize().widthIn(max = 600.dp)) {
        when (val state = uiState) {
          is SurahDetailUiState.Loading -> {
            Box(
              modifier = Modifier.fillMaxSize().padding(24.dp),
              contentAlignment = Alignment.Center,
            ) {
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
              ) {
                CircularProgressIndicator(
                  color = MaterialTheme.colorScheme.primary,
                  strokeWidth = 4.dp,
                )
                Text(
                  text = "Memuat ayat dari EQuran.id...",
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  textAlign = TextAlign.Center,
                )
              }
            }
          }

          is SurahDetailUiState.Error -> {
            SurahErrorState(
              message = state.message,
              onRetry = viewModel::retry,
              modifier = Modifier.fillMaxSize(),
            )
          }

          is SurahDetailUiState.Success -> {
            if (state.isMurajaahTask) {
              Surface(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
              ) {
                Text(
                  text = "Tugas Murajaah: uji ingatan dulu, lalu kirim setoran jika perlu.",
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.onSecondaryContainer,
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                )
              }
            }

            LearningModeStrip(
              activeTab = state.activeTab,
              onSelectTab = viewModel::selectTab,
              modifier = Modifier.padding(vertical = 6.dp),
            )

            when (state.activeTab) {
              SurahDetailTab.DENGAR_TIRU -> {
                DengarTiruStage(
                  surah = state.surah,
                  currentAyatIndex = state.currentAyatIndex,
                  showLatin = state.showLatin,
                  showTranslation = state.showTranslation,
                  dengarTiruState = dengarTiruState,
                  progressMap = state.progressByAyat,
                  onSelectAyat = { viewModel.selectAyat(it) },
                  onPreviousAyat = viewModel::previousAyat,
                  onNextAyat = viewModel::nextAyat,
                  onToggleLatin = viewModel::toggleLatin,
                  onToggleTranslation = viewModel::toggleTranslation,
                  onSelectRepeat = viewModel::setRepeatTarget,
                  onStartDengarTiru = viewModel::startDengarTiru,
                  onTogglePauseResume = viewModel::togglePauseResume,
                  onSkipImitation = viewModel::skipImitationPause,
                  onStop = viewModel::stopPlayback,
                  onGoToTesHafalan = { viewModel.selectTab(SurahDetailTab.TES_HAFALAN) },
                )
              }

              SurahDetailTab.TES_HAFALAN -> {
                TesHafalanStage(
                  surah = state.surah,
                  currentAyatIndex = state.currentAyatIndex,
                  isRevealed = state.isTesHafalanRevealed,
                  dengarTiruState = dengarTiruState,
                  progressMap = state.progressByAyat,
                  onSelectAyat = { viewModel.selectAyat(it) },
                  onToggleReveal = viewModel::toggleTesHafalanReveal,
                  onPlayHint = viewModel::playCurrentAyatHintOnce,
                  onStopAudio = viewModel::stopPlayback,
                  onPreviousAyat = viewModel::previousAyat,
                  onNextAyat = viewModel::nextAyat,
                  onGoToSetoran = { viewModel.selectTab(SurahDetailTab.SETORAN) },
                )
              }

              SurahDetailTab.SAMBUNG_AYAT -> {
                SambungAyatStage(
                  surah = state.surah,
                  currentAyatIndex = state.currentAyatIndex,
                  chunkSize = state.sambungChunkSize,
                  revealedCount = state.sambungRevealedCount,
                  dengarTiruState = dengarTiruState,
                  onSelectAyat = { viewModel.selectAyat(it) },
                  onSelectChunkSize = viewModel::setSambungChunkSize,
                  onRevealNext = viewModel::revealNextSambungAyat,
                  onResetReveals = viewModel::resetSambungReveals,
                  onPlaySequence = viewModel::playSambungSequence,
                  onStopAudio = viewModel::stopPlayback,
                )
              }

              SurahDetailTab.SETORAN -> {
                SetoranStage(
                  surah = state.surah,
                  currentAyatIndex = state.currentAyatIndex,
                  currentEpochDay = state.currentEpochDay,
                  progressMap = state.progressByAyat,
                  latestSetoranMap = state.latestSetoranByAyat,
                  audioState = setoranAudioState,
                  setoranSentBanner = state.setoranSentBanner,
                  onSelectAyat = { viewModel.selectAyat(it) },
                  onStartRecord = viewModel::startRecordingSetoran,
                  onStopRecord = viewModel::stopRecordingSetoran,
                  onClearDraft = viewModel::clearDraftSetoran,
                  onTogglePlayFile = viewModel::togglePlayRecording,
                  onSubmitSetoran = viewModel::submitRecordedSetoran,
                )
              }

              SurahDetailTab.DAFTAR_AYAT -> {
                AllAyatList(
                  surah = state.surah,
                  activeAyatIndex = state.currentAyatIndex,
                  progressMap = state.progressByAyat,
                  onPracticeAyat = { index ->
                    viewModel.selectAyat(index = index, openPracticeTab = SurahDetailTab.DENGAR_TIRU)
                  },
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun LearningModeStrip(
  activeTab: SurahDetailTab,
  onSelectTab: (SurahDetailTab) -> Unit,
  modifier: Modifier = Modifier,
) {
  val listState = rememberLazyListState()
  val tabs = SurahDetailTab.entries

  LaunchedEffect(activeTab) {
    listState.animateScrollToItem(tabs.indexOf(activeTab).coerceAtLeast(0))
  }

  LazyRow(
    state = listState,
    modifier = modifier.fillMaxWidth(),
    contentPadding = PaddingValues(horizontal = 16.dp),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    items(tabs, key = { it.name }) { tab ->
      val selected = tab == activeTab
      Surface(
        onClick = { onSelectTab(tab) },
        modifier = Modifier.height(48.dp).testTag("tab_${tab.name.lowercase()}"),
        shape = RoundedCornerShape(50),
        color =
          if (selected) MaterialTheme.colorScheme.primary
          else MaterialTheme.colorScheme.surface,
        border =
          BorderStroke(
            width = 1.dp,
            color =
              if (selected) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.outline,
          ),
      ) {
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier.padding(horizontal = 16.dp),
        ) {
          Text(
            text = tab.label,
            style = MaterialTheme.typography.labelLarge,
            color =
              if (selected) MaterialTheme.colorScheme.onPrimary
              else MaterialTheme.colorScheme.onSurface,
          )
        }
      }
    }
  }
}

@Composable
private fun AyatPillStrip(
  ayahs: List<AyatItem>,
  currentAyatIndex: Int,
  progressMap: Map<Int, AyatProgressEntity>,
  onSelectAyat: (Int) -> Unit,
) {
  val stripListState = rememberLazyListState()
  LaunchedEffect(currentAyatIndex) {
    stripListState.animateScrollToItem(index = (currentAyatIndex - 1).coerceAtLeast(0))
  }

  LazyRow(
    state = stripListState,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    contentPadding = PaddingValues(vertical = 2.dp),
  ) {
    itemsIndexed(ayahs, key = { _, item -> item.nomorAyat }) { index, item ->
      val isSelected = index == currentAyatIndex
      val isHafal = progressMap[item.nomorAyat]?.status == AyatStatus.HAFAL
      Surface(
        onClick = { onSelectAyat(index) },
        modifier = Modifier.size(48.dp).testTag("ayat_pill_${item.nomorAyat}"),
        shape = CircleShape,
        color =
          when {
            isSelected -> MaterialTheme.colorScheme.primary
            isHafal -> MaterialTheme.colorScheme.primaryContainer
            else -> MaterialTheme.colorScheme.surface
          },
        border =
          BorderStroke(
            width = if (isSelected) 0.dp else 1.dp,
            color =
              if (isHafal) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.outline,
          ),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Text(
            text = item.nomorAyat.toString(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color =
              when {
                isSelected -> MaterialTheme.colorScheme.onPrimary
                isHafal -> MaterialTheme.colorScheme.onPrimaryContainer
                else -> MaterialTheme.colorScheme.onSurface
              },
          )
        }
      }
    }
  }
}

@Composable
private fun DengarTiruStage(
  surah: SurahDetail,
  currentAyatIndex: Int,
  showLatin: Boolean,
  showTranslation: Boolean,
  dengarTiruState: DengarTiruState,
  progressMap: Map<Int, AyatProgressEntity>,
  onSelectAyat: (Int) -> Unit,
  onPreviousAyat: () -> Unit,
  onNextAyat: () -> Unit,
  onToggleLatin: () -> Unit,
  onToggleTranslation: () -> Unit,
  onSelectRepeat: (Int) -> Unit,
  onStartDengarTiru: () -> Unit,
  onTogglePauseResume: () -> Unit,
  onSkipImitation: () -> Unit,
  onStop: () -> Unit,
  onGoToTesHafalan: () -> Unit,
) {
  val ayah = surah.ayat.getOrNull(currentAyatIndex) ?: return

  Column(
    modifier =
      Modifier.fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 16.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    AyatPillStrip(
      ayahs = surah.ayat,
      currentAyatIndex = currentAyatIndex,
      progressMap = progressMap,
      onSelectAyat = onSelectAyat,
    )

    val cardBorderColor =
      when (dengarTiruState.phase) {
        DengarTiruPhase.LISTENING -> MaterialTheme.colorScheme.primary
        DengarTiruPhase.IMITATING -> MaterialTheme.colorScheme.secondary
        else -> MaterialTheme.colorScheme.outline
      }

    Card(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(24.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      border = BorderStroke(if (dengarTiruState.isRunning) 2.dp else 1.dp, cardBorderColor),
      elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.primaryContainer,
          ) {
            Text(
              text = "Ayat ${ayah.nomorAyat} dari ${surah.ayat.size}",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            )
          }

          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FilterChip(
              selected = showLatin,
              onClick = onToggleLatin,
              label = { Text("Latin", style = MaterialTheme.typography.labelMedium) },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("toggle_latin_chip"),
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                  selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            )
            FilterChip(
              selected = showTranslation,
              onClick = onToggleTranslation,
              label = { Text("Arti", style = MaterialTheme.typography.labelMedium) },
              modifier =
                Modifier.minimumInteractiveComponentSize().testTag("toggle_translation_chip"),
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                  selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            )
          }
        }

        Text(
          text = ayah.teksArab,
          style = ArabicAyahStyle.copy(fontSize = 36.sp, lineHeight = 68.sp),
          color = MaterialTheme.colorScheme.onSurface,
          textAlign = TextAlign.Center,
          modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        )

        if (showLatin) {
          Text(
            text = ayah.teksLatin,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
          )
        }

        if (showTranslation) {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
          ) {
            Text(
              text = ayah.teksIndonesia,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
              modifier = Modifier.fillMaxWidth().padding(14.dp),
            )
          }
        }
      }
    }

    AnimatedVisibility(
      visible = dengarTiruState.phase != DengarTiruPhase.IDLE && !dengarTiruState.isSequenceMode,
      enter = fadeIn() + expandVertically(),
      exit = fadeOut() + shrinkVertically(),
    ) {
      DengarTiruStatusBanner(
        state = dengarTiruState,
        hasNextAyat = currentAyatIndex < surah.ayat.lastIndex,
        nextAyatNumber = surah.ayat.getOrNull(currentAyatIndex + 1)?.nomorAyat,
        onSkipImitation = onSkipImitation,
        onNextAyat = onNextAyat,
        onGoToTesHafalan = onGoToTesHafalan,
      )
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.Repeat,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = "Ulang berapa kali?",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        listOf(3, 5, 10).forEach { repeatCount ->
          val isSelected = dengarTiruState.selectedRepeats == repeatCount
          Surface(
            onClick = { onSelectRepeat(repeatCount) },
            enabled = !dengarTiruState.isRunning,
            modifier = Modifier.weight(1f).height(52.dp).testTag("repeat_$repeatCount"),
            shape = RoundedCornerShape(16.dp),
            color =
              if (isSelected) MaterialTheme.colorScheme.primaryContainer
              else MaterialTheme.colorScheme.surface,
            border =
              BorderStroke(
                width = if (isSelected) 2.dp else 1.dp,
                color =
                  if (isSelected) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.outline,
              ),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text(
                text = "${repeatCount}x",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color =
                  if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                  else MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }
    }

    if (!dengarTiruState.isRunning) {
      Button(
        onClick = onStartDengarTiru,
        shape = RoundedCornerShape(50),
        modifier =
          Modifier.fillMaxWidth().height(58.dp).testTag("play_dengar_tiru_button"),
      ) {
        Icon(
          imageVector = Icons.Rounded.PlayArrow,
          contentDescription = null,
          modifier = Modifier.size(26.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "Mulai Dengar & Tiru (${dengarTiruState.selectedRepeats}x)",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
        )
      }
    } else {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Button(
          onClick = onTogglePauseResume,
          enabled = dengarTiruState.phase != DengarTiruPhase.PREPARING,
          shape = RoundedCornerShape(50),
          modifier = Modifier.weight(1f).height(56.dp).testTag("pause_resume_button"),
        ) {
          Icon(
            imageVector =
              if (dengarTiruState.phase == DengarTiruPhase.PAUSED) Icons.Rounded.PlayArrow
              else Icons.Rounded.Pause,
            contentDescription = null,
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = if (dengarTiruState.phase == DengarTiruPhase.PAUSED) "Lanjut" else "Jeda",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
        }

        FilledTonalButton(
          onClick = onStop,
          shape = RoundedCornerShape(50),
          colors =
            ButtonDefaults.filledTonalButtonColors(
              containerColor = MaterialTheme.colorScheme.errorContainer,
              contentColor = MaterialTheme.colorScheme.error,
            ),
          modifier = Modifier.height(56.dp).testTag("stop_button"),
        ) {
          Icon(imageVector = Icons.Rounded.Stop, contentDescription = "Berhenti")
          Spacer(modifier = Modifier.width(6.dp))
          Text(text = "Berhenti", style = MaterialTheme.typography.labelLarge)
        }
      }
    }

    AyatPrevNextRow(
      canPrev = currentAyatIndex > 0,
      canNext = currentAyatIndex < surah.ayat.lastIndex,
      onPrev = onPreviousAyat,
      onNext = onNextAyat,
    )

    SourceFooter()
  }
}

@Composable
private fun TesHafalanStage(
  surah: SurahDetail,
  currentAyatIndex: Int,
  isRevealed: Boolean,
  dengarTiruState: DengarTiruState,
  progressMap: Map<Int, AyatProgressEntity>,
  onSelectAyat: (Int) -> Unit,
  onToggleReveal: () -> Unit,
  onPlayHint: () -> Unit,
  onStopAudio: () -> Unit,
  onPreviousAyat: () -> Unit,
  onNextAyat: () -> Unit,
  onGoToSetoran: () -> Unit,
) {
  val ayah = surah.ayat.getOrNull(currentAyatIndex) ?: return

  Column(
    modifier =
      Modifier.fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 16.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    AyatPillStrip(
      ayahs = surah.ayat,
      currentAyatIndex = currentAyatIndex,
      progressMap = progressMap,
      onSelectAyat = onSelectAyat,
    )

    Card(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(24.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(50),
          color = MaterialTheme.colorScheme.primaryContainer,
        ) {
          Text(
            text = "Tes Hafalan • Ayat ${ayah.nomorAyat}",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
          )
        }

        if (!isRevealed) {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(28.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.VisibilityOff,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(40.dp),
              )
              Text(
                text = "Ayat Disembunyikan",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                textAlign = TextAlign.Center,
              )
              Text(
                text = "Baca Ayat ${ayah.nomorAyat} dari ingatanmu, lalu buka untuk mengecek.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                textAlign = TextAlign.Center,
              )
            }
          }
        } else {
          Text(
            text = ayah.teksArab,
            style = ArabicAyahStyle.copy(fontSize = 36.sp, lineHeight = 68.sp),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
          )
          Text(
            text = ayah.teksLatin,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
          )
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
          ) {
            Text(
              text = ayah.teksIndonesia,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
              modifier = Modifier.padding(14.dp),
            )
          }
        }

        Button(
          onClick = onToggleReveal,
          shape = RoundedCornerShape(50),
          modifier =
            Modifier.fillMaxWidth().height(56.dp).testTag("reveal_ayat_button"),
        ) {
          Icon(
            imageVector =
              if (isRevealed) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
            contentDescription = null,
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = if (isRevealed) "Sembunyikan Lagi" else "Buka Ayat untuk Cek",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          OutlinedButton(
            onClick = { if (dengarTiruState.isRunning) onStopAudio() else onPlayHint() },
            shape = RoundedCornerShape(50),
            modifier = Modifier.weight(1f).height(50.dp).testTag("tes_play_hint_button"),
          ) {
            Icon(
              imageVector =
                if (dengarTiruState.isRunning) Icons.Rounded.Stop
                else Icons.AutoMirrored.Rounded.VolumeUp,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = if (dengarTiruState.isRunning) "Stop" else "Dengar",
              style = MaterialTheme.typography.labelLarge,
            )
          }

          FilledTonalButton(
            onClick = onGoToSetoran,
            shape = RoundedCornerShape(50),
            modifier = Modifier.weight(1f).height(50.dp).testTag("tes_go_setoran_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Mic,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Setoran", style = MaterialTheme.typography.labelLarge)
          }
        }
      }
    }

    AyatPrevNextRow(
      canPrev = currentAyatIndex > 0,
      canNext = currentAyatIndex < surah.ayat.lastIndex,
      onPrev = onPreviousAyat,
      onNext = onNextAyat,
    )

    SourceFooter()
  }
}

@Composable
private fun SambungAyatStage(
  surah: SurahDetail,
  currentAyatIndex: Int,
  chunkSize: Int,
  revealedCount: Int,
  dengarTiruState: DengarTiruState,
  onSelectAyat: (Int) -> Unit,
  onSelectChunkSize: (Int) -> Unit,
  onRevealNext: (Int) -> Unit,
  onResetReveals: () -> Unit,
  onPlaySequence: () -> Unit,
  onStopAudio: () -> Unit,
) {
  val endExclusive = (currentAyatIndex + chunkSize).coerceAtMost(surah.ayat.size)
  val chunk = surah.ayat.subList(currentAyatIndex, endExclusive)
  val hiddenTotal = (chunk.size - 1).coerceAtLeast(0)

  Column(
    modifier =
      Modifier.fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 16.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Text(
      text = "Mulai dari ayat:",
      style = MaterialTheme.typography.titleMedium,
      color = MaterialTheme.colorScheme.onBackground,
    )

    AyatPillStrip(
      ayahs = surah.ayat,
      currentAyatIndex = currentAyatIndex,
      progressMap = emptyMap(),
      onSelectAyat = onSelectAyat,
    )

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "Gabung:",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onBackground,
      )
      listOf(2, 3, 4).forEach { count ->
        val selected = chunkSize == count
        Surface(
          onClick = { onSelectChunkSize(count) },
          modifier = Modifier.weight(1f).height(48.dp).testTag("sambung_size_$count"),
          shape = RoundedCornerShape(14.dp),
          color =
            if (selected) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surface,
          border =
            BorderStroke(
              width = if (selected) 2.dp else 1.dp,
              color =
                if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.outline,
            ),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Text(
              text = "$count Ayat",
              style = MaterialTheme.typography.labelLarge,
              color =
                if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                else MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }
    }

    if (chunk.size < 2) {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
      ) {
        Text(
          text = "Pilih ayat sebelumnya untuk berlatih menyambung ke ayat ini.",
          style = MaterialTheme.typography.bodyLarge,
          modifier = Modifier.padding(20.dp),
        )
      }
    } else {
      chunk.forEachIndexed { offset, item ->
        val isPrompt = offset == 0
        val isVisible = isPrompt || offset <= revealedCount
        val isPlayingThis =
          dengarTiruState.isRunning &&
            dengarTiruState.isSequenceMode &&
            dengarTiruState.activeAyatNumber == item.nomorAyat

        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(20.dp),
          colors =
            CardDefaults.cardColors(
              containerColor =
                if (isPlayingThis) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                else MaterialTheme.colorScheme.surface
            ),
          border =
            BorderStroke(
              width = if (isPlayingThis) 2.dp else 1.dp,
              color =
                if (isPlayingThis) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.outline,
            ),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Surface(
                shape = RoundedCornerShape(50),
                color =
                  if (isPrompt) MaterialTheme.colorScheme.primaryContainer
                  else MaterialTheme.colorScheme.secondaryContainer,
              ) {
                Text(
                  text =
                    if (isPrompt) "Ayat Pembuka (${item.nomorAyat})"
                    else "Sambungan • Ayat ${item.nomorAyat}",
                  style = MaterialTheme.typography.labelMedium,
                  color =
                    if (isPrompt) MaterialTheme.colorScheme.onPrimaryContainer
                    else MaterialTheme.colorScheme.onSecondaryContainer,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
              }
            }

            if (isVisible) {
              Text(
                text = item.teksArab,
                style = ArabicAyahStyle.copy(fontSize = 30.sp, lineHeight = 58.sp),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth(),
              )
              Text(
                text = item.teksLatin,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
              )
            } else {
              val isNextToReveal = offset == revealedCount + 1
              Box(
                modifier =
                  Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(16.dp),
                contentAlignment = Alignment.Center,
              ) {
                if (isNextToReveal) {
                  Button(
                    onClick = { onRevealNext(hiddenTotal) },
                    shape = RoundedCornerShape(50),
                    modifier =
                      Modifier.height(48.dp)
                        .testTag("reveal_sambung_ayat_${item.nomorAyat}"),
                  ) {
                    Icon(imageVector = Icons.Rounded.Visibility, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Buka Ayat ${item.nomorAyat}", style = MaterialTheme.typography.labelLarge)
                  }
                } else {
                  Text(
                    text = "Sambung ayat ini setelah ayat sebelumnya...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Button(
          onClick = {
            if (dengarTiruState.isRunning && dengarTiruState.isSequenceMode) onStopAudio()
            else onPlaySequence()
          },
          shape = RoundedCornerShape(50),
          modifier = Modifier.weight(1f).height(56.dp).testTag("play_sambung_button"),
        ) {
          Icon(
            imageVector =
              if (dengarTiruState.isRunning && dengarTiruState.isSequenceMode)
                Icons.Rounded.Stop
              else Icons.Rounded.Link,
            contentDescription = null,
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text =
              if (dengarTiruState.isRunning && dengarTiruState.isSequenceMode) "Stop Audio"
              else "Putar Sambungan",
            style = MaterialTheme.typography.labelLarge,
          )
        }

        if (revealedCount > 0) {
          OutlinedButton(
            onClick = onResetReveals,
            shape = RoundedCornerShape(50),
            modifier = Modifier.height(56.dp).testTag("reset_sambung_button"),
          ) {
            Text("Tutup Lagi", style = MaterialTheme.typography.labelLarge)
          }
        }
      }
    }

    SourceFooter()
  }
}

@Composable
private fun SetoranStage(
  surah: SurahDetail,
  currentAyatIndex: Int,
  currentEpochDay: Long,
  progressMap: Map<Int, AyatProgressEntity>,
  latestSetoranMap: Map<Int, SetoranRecordingEntity>,
  audioState: LocalAudioState,
  setoranSentBanner: Boolean,
  onSelectAyat: (Int) -> Unit,
  onStartRecord: () -> Unit,
  onStopRecord: () -> Unit,
  onClearDraft: () -> Unit,
  onTogglePlayFile: (String) -> Unit,
  onSubmitSetoran: () -> Unit,
) {
  val context = LocalContext.current
  val ayah = surah.ayat.getOrNull(currentAyatIndex) ?: return
  val progress = progressMap[ayah.nomorAyat]
  val latestSetoran = latestSetoranMap[ayah.nomorAyat]

  var permissionDeniedMessage by remember { mutableStateOf(false) }

  val permissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      if (granted) {
        permissionDeniedMessage = false
        onStartRecord()
      } else {
        permissionDeniedMessage = true
      }
    }

  Column(
    modifier =
      Modifier.fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 16.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    AyatPillStrip(
      ayahs = surah.ayat,
      currentAyatIndex = currentAyatIndex,
      progressMap = progressMap,
      onSelectAyat = onSelectAyat,
    )

    // Current Status Banner
    AyatSetoranStatusCard(
      progress = progress,
      latestSetoran = latestSetoran,
      todayEpochDay = currentEpochDay,
    )

    if (setoranSentBanner) {
      Surface(
        modifier = Modifier.fillMaxWidth().testTag("setoran_sent_banner"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
      ) {
        Row(
          modifier = Modifier.padding(16.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = "Rekaman setoran terkirim! Orang Tua bisa mendengarkan di tab Orang Tua.",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
          )
        }
      }
    }

    Card(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(24.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        Text(
          text = "Setoran Ayat ${ayah.nomorAyat}",
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text =
            "Rekam suaramu membaca Ayat ${ayah.nomorAyat}. Nanti Orang Tua akan mendengarkan dan memberi nilai.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )

        if (permissionDeniedMessage) {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.errorContainer,
          ) {
            Text(
              text =
                "Izin mikrofon diperlukan untuk merekam suara setoran. Ketuk tombol Rekam lagi lalu pilih Izinkan.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.error,
              textAlign = TextAlign.Center,
              modifier = Modifier.padding(14.dp),
            )
          }
        }

        audioState.errorMessage?.let { err ->
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.errorContainer,
          ) {
            Text(
              text = err,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.error,
              textAlign = TextAlign.Center,
              modifier = Modifier.padding(14.dp),
            )
          }
        }

        if (audioState.isRecording) {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.errorContainer,
          ) {
            Column(
              modifier = Modifier.padding(20.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Mic,
                contentDescription = "Sedang merekam",
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(36.dp),
              )
              Text(
                text = "Sedang Merekam... ${audioState.recordingSeconds} dtk",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.error,
              )
            }
          }

          Button(
            onClick = onStopRecord,
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
            modifier =
              Modifier.fillMaxWidth().height(56.dp).testTag("stop_record_setoran_button"),
          ) {
            Icon(imageVector = Icons.Rounded.Stop, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Selesai Rekam", style = MaterialTheme.typography.titleMedium)
          }
        } else if (audioState.recordedFilePath != null) {
          val isPlayingDraft = audioState.playingFilePath == audioState.recordedFilePath
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
          ) {
            Column(
              modifier = Modifier.padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Text(
                text = "Rekaman siap dikirim (${audioState.recordedDurationSec} detik)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
              )
              if (isPlayingDraft) {
                LinearProgressIndicator(
                  progress = { audioState.playbackProgress },
                  modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                )
              }
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                FilledTonalButton(
                  onClick = { onTogglePlayFile(audioState.recordedFilePath) },
                  shape = RoundedCornerShape(50),
                  modifier = Modifier.weight(1f).height(48.dp).testTag("play_draft_button"),
                ) {
                  Icon(
                    imageVector =
                      if (isPlayingDraft) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                    contentDescription = null,
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(if (isPlayingDraft) "Stop" else "Dengar")
                }

                OutlinedButton(
                  onClick = onClearDraft,
                  shape = RoundedCornerShape(50),
                  modifier = Modifier.height(48.dp).testTag("discard_draft_button"),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Rekam ulang",
                  )
                  Spacer(modifier = Modifier.width(4.dp))
                  Text("Ulang")
                }
              }
            }
          }

          Button(
            onClick = onSubmitSetoran,
            shape = RoundedCornerShape(50),
            modifier = Modifier.fillMaxWidth().height(58.dp).testTag("submit_setoran_button"),
          ) {
            Icon(imageVector = Icons.AutoMirrored.Rounded.Send, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "Kirim Setoran ke Orang Tua",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
          }
        } else {
          Button(
            onClick = {
              val granted =
                ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                  PackageManager.PERMISSION_GRANTED
              if (granted) {
                permissionDeniedMessage = false
                onStartRecord()
              } else {
                permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
              }
            },
            shape = RoundedCornerShape(50),
            modifier = Modifier.fillMaxWidth().height(58.dp).testTag("start_record_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Mic,
              contentDescription = null,
              modifier = Modifier.size(24.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "Rekam Suara Setoran",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
          }
        }
      }
    }

    SourceFooter()
  }
}

@Composable
private fun AyatSetoranStatusCard(
  progress: AyatProgressEntity?,
  latestSetoran: SetoranRecordingEntity?,
  todayEpochDay: Long,
) {
  val today = todayEpochDay
  val statusText: String
  val containerColor: Color
  val contentColor: Color

  when {
    progress?.status == AyatStatus.HAFAL -> {
      val daysLeft = (progress.nextReviewEpochDay - today).coerceAtLeast(0L)
      statusText =
        if (daysLeft == 0L) "Sudah Hafal • Jadwal murajaah hari ini"
        else "Sudah Hafal • Murajaah $daysLeft hari lagi"
      containerColor = MaterialTheme.colorScheme.primaryContainer
      contentColor = MaterialTheme.colorScheme.onPrimaryContainer
    }
    latestSetoran?.status == SetoranStatus.MENUNGGU -> {
      statusText = "Menunggu Orang Tua mendengarkan & menilai"
      containerColor = MaterialTheme.colorScheme.tertiaryContainer
      contentColor = MaterialTheme.colorScheme.onTertiaryContainer
    }
    latestSetoran?.status == SetoranStatus.PERLU_DIULANG -> {
      statusText = "Catatan Orang Tua: Perlu diulang — yuk latihan dan rekam lagi!"
      containerColor = MaterialTheme.colorScheme.secondaryContainer
      contentColor = MaterialTheme.colorScheme.onSecondaryContainer
    }
    else -> {
      statusText = "Belum disetor • Rekam jika sudah merasa hafal"
      containerColor = MaterialTheme.colorScheme.surfaceVariant
      contentColor = MaterialTheme.colorScheme.onSurfaceVariant
    }
  }

  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    color = containerColor,
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(
        imageVector =
          if (progress?.status == AyatStatus.HAFAL) Icons.Rounded.CheckCircle
          else Icons.Rounded.HourglassTop,
        contentDescription = null,
        tint = contentColor,
      )
      Text(
        text = statusText,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.SemiBold,
        color = contentColor,
      )
    }
  }
}

@Composable
private fun AyatPrevNextRow(
  canPrev: Boolean,
  canNext: Boolean,
  onPrev: () -> Unit,
  onNext: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    OutlinedButton(
      onClick = onPrev,
      enabled = canPrev,
      shape = RoundedCornerShape(16.dp),
      modifier = Modifier.weight(1f).height(52.dp).testTag("prev_ayat_button"),
    ) {
      Icon(imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = null)
      Spacer(modifier = Modifier.width(4.dp))
      Text(text = "Sebelumnya", style = MaterialTheme.typography.labelLarge)
    }

    OutlinedButton(
      onClick = onNext,
      enabled = canNext,
      shape = RoundedCornerShape(16.dp),
      modifier = Modifier.weight(1f).height(52.dp).testTag("next_ayat_button"),
    ) {
      Text(text = "Berikutnya", style = MaterialTheme.typography.labelLarge)
      Spacer(modifier = Modifier.width(4.dp))
      Icon(imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null)
    }
  }
}

@Composable
private fun DengarTiruStatusBanner(
  state: DengarTiruState,
  hasNextAyat: Boolean,
  nextAyatNumber: Int?,
  onSkipImitation: () -> Unit,
  onNextAyat: () -> Unit,
  onGoToTesHafalan: () -> Unit,
) {
  val containerColor =
    when (state.phase) {
      DengarTiruPhase.IMITATING -> MaterialTheme.colorScheme.secondaryContainer
      DengarTiruPhase.ERROR -> MaterialTheme.colorScheme.errorContainer
      DengarTiruPhase.COMPLETED -> MaterialTheme.colorScheme.primaryContainer
      else -> MaterialTheme.colorScheme.tertiaryContainer
    }
  val contentColor =
    when (state.phase) {
      DengarTiruPhase.IMITATING -> MaterialTheme.colorScheme.onSecondaryContainer
      DengarTiruPhase.ERROR -> MaterialTheme.colorScheme.error
      DengarTiruPhase.COMPLETED -> MaterialTheme.colorScheme.onPrimaryContainer
      else -> MaterialTheme.colorScheme.onTertiaryContainer
    }

  Card(
    modifier = Modifier.fillMaxWidth().testTag("dengar_tiru_status_card"),
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = containerColor),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      when (state.phase) {
        DengarTiruPhase.PREPARING -> {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            CircularProgressIndicator(
              modifier = Modifier.size(22.dp),
              strokeWidth = 3.dp,
              color = contentColor,
            )
            Text(
              text = "Menyiapkan suara ayat...",
              style = MaterialTheme.typography.titleMedium,
              color = contentColor,
            )
          }
        }

        DengarTiruPhase.LISTENING -> {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                contentDescription = null,
                tint = contentColor,
              )
              Text(
                text = "Dengarkan baik-baik",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = contentColor,
              )
            }
            Surface(
              shape = RoundedCornerShape(50),
              color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
            ) {
              Text(
                text = "Ulangan ${state.currentRepeat}/${state.selectedRepeats}",
                style = MaterialTheme.typography.labelLarge,
                color = contentColor,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
          }
          LinearProgressIndicator(
            progress = { state.audioProgress },
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
          )
        }

        DengarTiruPhase.IMITATING -> {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.RecordVoiceOver,
                contentDescription = null,
                tint = contentColor,
              )
              Column {
                Text(
                  text = "Giliran kamu menirukan!",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = contentColor,
                )
                Text(
                  text = "Ulangan ${state.currentRepeat} dari ${state.selectedRepeats}",
                  style = MaterialTheme.typography.bodyMedium,
                  color = contentColor.copy(alpha = 0.85f),
                )
              }
            }

            Surface(
              shape = RoundedCornerShape(14.dp),
              color = MaterialTheme.colorScheme.secondary,
            ) {
              Text(
                text = "${state.pauseSecondsRemaining} dtk",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
              )
            }
          }

          LinearProgressIndicator(
            progress = { state.pauseProgress },
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
            color = MaterialTheme.colorScheme.secondary,
            trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
          )

          FilledTonalButton(
            onClick = onSkipImitation,
            shape = RoundedCornerShape(50),
            modifier =
              Modifier.align(Alignment.End).height(48.dp).testTag("skip_imitation_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.FastForward,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = "Sudah Tiru", style = MaterialTheme.typography.labelLarge)
          }
        }

        DengarTiruPhase.PAUSED -> {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Latihan dijeda",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = contentColor,
            )
            Text(
              text = "Ulangan ${state.currentRepeat}/${state.selectedRepeats}",
              style = MaterialTheme.typography.labelLarge,
              color = contentColor,
            )
          }
        }

        DengarTiruPhase.COMPLETED -> {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.CheckCircle,
              contentDescription = null,
              tint = contentColor,
              modifier = Modifier.size(28.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Masya Allah, selesai ${state.selectedRepeats} kali!",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = contentColor,
              )
              Text(
                text = "Yuk uji ingatanmu di Tes Hafalan atau lanjut ayat.",
                style = MaterialTheme.typography.bodyMedium,
                color = contentColor.copy(alpha = 0.85f),
              )
            }
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            FilledTonalButton(
              onClick = onGoToTesHafalan,
              shape = RoundedCornerShape(50),
              modifier = Modifier.weight(1f).height(48.dp),
            ) {
              Text("Tes Hafalan", style = MaterialTheme.typography.labelLarge)
            }
            if (hasNextAyat && nextAyatNumber != null) {
              Button(
                onClick = onNextAyat,
                shape = RoundedCornerShape(50),
                modifier = Modifier.weight(1f).height(48.dp),
              ) {
                Text("Ayat $nextAyatNumber", style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                  contentDescription = null,
                )
              }
            }
          }
        }

        DengarTiruPhase.ERROR -> {
          Text(
            text = state.errorMessage ?: "Audio gagal diputar.",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = contentColor,
          )
        }

        DengarTiruPhase.IDLE -> Unit
      }
    }
  }
}

@Composable
private fun AllAyatList(
  surah: SurahDetail,
  activeAyatIndex: Int,
  progressMap: Map<Int, AyatProgressEntity>,
  onPracticeAyat: (Int) -> Unit,
) {
  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    itemsIndexed(surah.ayat, key = { _, ayah -> ayah.nomorAyat }) { index, ayah ->
      AyatListItemCard(
        ayah = ayah,
        isSelected = index == activeAyatIndex,
        isHafal = progressMap[ayah.nomorAyat]?.status == AyatStatus.HAFAL,
        onPracticeClick = { onPracticeAyat(index) },
      )
    }

    item(key = "detail_source_footer") { SourceFooter() }
  }
}

@Composable
private fun AyatListItemCard(
  ayah: AyatItem,
  isSelected: Boolean,
  isHafal: Boolean,
  onPracticeClick: () -> Unit,
) {
  Card(
    modifier = Modifier.fillMaxWidth().testTag("ayat_list_card_${ayah.nomorAyat}"),
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border =
      BorderStroke(
        width = if (isSelected) 2.dp else 1.dp,
        color =
          if (isSelected) MaterialTheme.colorScheme.primary
          else MaterialTheme.colorScheme.outline,
      ),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(38.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text(
                text = ayah.nomorAyat.toString(),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
              )
            }
          }
          if (isHafal) {
            Surface(
              shape = RoundedCornerShape(50),
              color = MaterialTheme.colorScheme.primaryContainer,
            ) {
              Text(
                text = "Hafal",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
          }
        }

        FilledTonalButton(
          onClick = onPracticeClick,
          shape = RoundedCornerShape(50),
          modifier = Modifier.height(48.dp).testTag("practice_ayat_${ayah.nomorAyat}"),
        ) {
          Icon(
            imageVector = Icons.Rounded.PlayArrow,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(text = "Latih", style = MaterialTheme.typography.labelLarge)
        }
      }

      Text(
        text = ayah.teksArab,
        style =
          MaterialTheme.typography.headlineLarge.copy(
            fontFamily = AmiriQuranFontFamily,
            fontSize = 30.sp,
            lineHeight = 58.sp,
            textDirection = TextDirection.Rtl,
          ),
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.End,
        modifier = Modifier.fillMaxWidth(),
      )

      Text(
        text = ayah.teksLatin,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.primary,
      )

      Text(
        text = ayah.teksIndonesia,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun SourceFooter() {
  Text(
    text = stringResource(R.string.source_attribution),
    style = MaterialTheme.typography.labelMedium,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
    textAlign = TextAlign.Center,
    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
  )
}

@Composable
private fun SurahErrorState(
  message: String,
  onRetry: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(modifier = modifier.padding(24.dp), contentAlignment = Alignment.Center) {
    Card(
      shape = RoundedCornerShape(24.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Box(
          modifier =
            Modifier.size(64.dp)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.errorContainer),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.CloudOff,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(32.dp),
          )
        }
        Text(
          text = "Ayat Belum Bisa Dimuat",
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
          textAlign = TextAlign.Center,
        )
        Text(
          text = message,
          style = MaterialTheme.typography.bodyLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )
        Button(
          onClick = onRetry,
          shape = RoundedCornerShape(50),
          modifier =
            Modifier.fillMaxWidth().height(54.dp).testTag("retry_surah_detail_button"),
        ) {
          Icon(imageVector = Icons.Rounded.Refresh, contentDescription = null)
          Spacer(modifier = Modifier.width(8.dp))
          Text(text = "Coba lagi", style = MaterialTheme.typography.labelLarge)
        }
      }
    }
  }
}
