package com.example.ui.parent

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.audio.LocalAudioState
import com.example.data.local.EpochDayHelper
import com.example.data.local.SetoranRecordingEntity
import com.example.data.local.SetoranStatus
import com.example.data.model.AyatItem
import com.example.ui.theme.ArabicAyahStyle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ParentScreen(
  modifier: Modifier = Modifier,
  viewModel: ParentViewModel = viewModel(),
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val audioState by viewModel.audioState.collectAsStateWithLifecycle()

  DisposableEffect(Unit) {
    onDispose { viewModel.stopPlayback() }
  }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(modifier = Modifier.fillMaxSize().widthIn(max = 600.dp)) {
      if (!uiState.isUnlocked) {
        ParentPinLockView(
          pinInput = uiState.pinInput,
          pinError = uiState.pinError,
          isDefaultPin = uiState.isDefaultPin,
          onDigitClick = viewModel::appendPinDigit,
          onBackspaceClick = viewModel::backspacePin,
        )
      } else {
        ParentDashboardView(
          uiState = uiState,
          audioState = audioState,
          onLockClick = viewModel::lockParentMode,
          onSelectTab = viewModel::selectTab,
          onTogglePlay = viewModel::togglePlayRecording,
          onToggleReference = viewModel::toggleReferenceAyat,
          onReviewSetoran = viewModel::reviewSetoran,
          onUpdateDailyTarget = viewModel::updateDailyNewTarget,
          onNewPinChange = viewModel::onNewPinInputChange,
          onSaveNewPin = viewModel::saveNewPin,
          onAdvanceSimulatedDays = viewModel::advanceSimulatedDays,
          onResetSimulatedDate = viewModel::resetSimulatedDate,
        )
      }
    }
  }
}

@Composable
private fun ParentPinLockView(
  pinInput: String,
  pinError: String?,
  isDefaultPin: Boolean,
  onDigitClick: (String) -> Unit,
  onBackspaceClick: () -> Unit,
) {
  Column(
    modifier =
      Modifier.fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 24.dp, vertical = 20.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Box(
      modifier =
        Modifier.size(72.dp)
          .clip(CircleShape)
          .background(MaterialTheme.colorScheme.primaryContainer),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = Icons.Rounded.Lock,
        contentDescription = "Mode Orang Tua terkunci",
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(36.dp),
      )
    }

    Spacer(modifier = Modifier.height(16.dp))

    Text(
      text = "Mode Orang Tua",
      style = MaterialTheme.typography.headlineMedium,
      color = MaterialTheme.colorScheme.onBackground,
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = "Masukkan PIN 4 angka untuk menilai setoran dan melihat progres anak.",
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center,
    )

    if (isDefaultPin) {
      Spacer(modifier = Modifier.height(8.dp))
      Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.secondaryContainer,
      ) {
        Text(
          text = "PIN awal: 1234",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSecondaryContainer,
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        )
      }
    }

    Spacer(modifier = Modifier.height(24.dp))

    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
      repeat(4) { index ->
        val filled = index < pinInput.length
        Box(
          modifier =
            Modifier.size(20.dp)
              .clip(CircleShape)
              .background(
                if (filled) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.outline
              )
        )
      }
    }

    if (pinError != null) {
      Spacer(modifier = Modifier.height(12.dp))
      Text(
        text = pinError,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.error,
        fontWeight = FontWeight.SemiBold,
      )
    }

    Spacer(modifier = Modifier.height(28.dp))

    val rows =
      listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf("", "0", "BACK"),
      )

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
      rows.forEach { row ->
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
          row.forEach { key ->
            when (key) {
              "" -> Spacer(modifier = Modifier.size(72.dp))
              "BACK" -> {
                Surface(
                  onClick = onBackspaceClick,
                  modifier = Modifier.size(72.dp).testTag("pin_key_backspace"),
                  shape = CircleShape,
                  color = MaterialTheme.colorScheme.surfaceVariant,
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Icon(
                      imageVector = Icons.AutoMirrored.Rounded.Backspace,
                      contentDescription = "Hapus angka",
                      tint = MaterialTheme.colorScheme.onSurface,
                    )
                  }
                }
              }
              else -> {
                Surface(
                  onClick = { onDigitClick(key) },
                  modifier = Modifier.size(72.dp).testTag("pin_key_$key"),
                  shape = CircleShape,
                  color = MaterialTheme.colorScheme.surface,
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Text(
                      text = key,
                      style = MaterialTheme.typography.headlineMedium,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ParentDashboardView(
  uiState: ParentUiState,
  audioState: LocalAudioState,
  onLockClick: () -> Unit,
  onSelectTab: (ParentTab) -> Unit,
  onTogglePlay: (String) -> Unit,
  onToggleReference: (SetoranRecordingEntity) -> Unit,
  onReviewSetoran: (SetoranRecordingEntity, Boolean) -> Unit,
  onUpdateDailyTarget: (Int) -> Unit,
  onNewPinChange: (String) -> Unit,
  onSaveNewPin: () -> Unit,
  onAdvanceSimulatedDays: (Int) -> Unit,
  onResetSimulatedDate: () -> Unit,
) {
  var showSimulationDialog by remember { mutableStateOf(false) }

  if (showSimulationDialog) {
    DateSimulationDialog(
      simulatedDayOffset = uiState.simulatedDayOffset,
      onAdvanceDays = onAdvanceSimulatedDays,
      onResetDate = onResetSimulatedDate,
      onDismiss = { showSimulationDialog = false },
    )
  }

  Column(modifier = Modifier.fillMaxSize()) {
    // Header
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Mode Orang Tua",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text = "Nilai setoran dan atur target belajar",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        FilledTonalButton(
          onClick = onLockClick,
          shape = RoundedCornerShape(50),
          modifier = Modifier.height(48.dp).testTag("lock_parent_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.LockOpen,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("Kunci", style = MaterialTheme.typography.labelLarge)
        }
      }

      val isSimulating = uiState.simulatedDayOffset != 0
      OutlinedButton(
        onClick = { showSimulationDialog = true },
        shape = RoundedCornerShape(50),
        colors =
          if (isSimulating) {
            ButtonDefaults.outlinedButtonColors(
              containerColor = MaterialTheme.colorScheme.secondaryContainer,
              contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            )
          } else {
            ButtonDefaults.outlinedButtonColors()
          },
        border =
          BorderStroke(
            width = 1.dp,
            color =
              if (isSimulating) MaterialTheme.colorScheme.secondary
              else MaterialTheme.colorScheme.outline,
          ),
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("simulasi_tanggal_button"),
      ) {
        Icon(
          imageVector = Icons.Rounded.CalendarToday,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text =
            if (isSimulating) "Simulasi tanggal (+${uiState.simulatedDayOffset} hari)"
            else "Simulasi tanggal",
          style = MaterialTheme.typography.labelLarge,
        )
      }
    }

    // Tabs
    Surface(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
      shape = RoundedCornerShape(16.dp),
      color = MaterialTheme.colorScheme.surfaceVariant,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        ParentTab.entries.forEach { tab ->
          val selected = tab == uiState.activeTab
          val label =
            if (tab == ParentTab.SETORAN && uiState.pendingSetoran.isNotEmpty()) {
              "${tab.label} (${uiState.pendingSetoran.size})"
            } else {
              tab.label
            }
          Surface(
            modifier =
              Modifier.weight(1f)
                .height(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable { onSelectTab(tab) }
                .testTag("parent_tab_${tab.name.lowercase()}"),
            shape = RoundedCornerShape(12.dp),
            color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color =
                  if (selected) MaterialTheme.colorScheme.onPrimary
                  else MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(8.dp))

    when (uiState.activeTab) {
      ParentTab.SETORAN -> {
        ParentSetoranTab(
          pending = uiState.pendingSetoran,
          reviewed = uiState.reviewedSetoran,
          audioState = audioState,
          expandedReferenceAyat = uiState.expandedReferenceAyat,
          onTogglePlay = onTogglePlay,
          onToggleReference = onToggleReference,
          onReviewSetoran = onReviewSetoran,
        )
      }
      ParentTab.PROGRES -> {
        ParentProgressTab(
          totalHafal = uiState.totalHafalCount,
          starsEarned = uiState.starsEarned,
          totalLancar = uiState.totalLancarCount,
          surahProgressList = uiState.surahProgressList,
        )
      }
      ParentTab.PENGATURAN -> {
        ParentSettingsTab(
          dailyNewTarget = uiState.dailyNewTarget,
          newPinInput = uiState.newPinInput,
          settingsMessage = uiState.settingsMessage,
          onUpdateDailyTarget = onUpdateDailyTarget,
          onNewPinChange = onNewPinChange,
          onSaveNewPin = onSaveNewPin,
        )
      }
    }
  }
}

@Composable
private fun ParentSetoranTab(
  pending: List<SetoranRecordingEntity>,
  reviewed: List<SetoranRecordingEntity>,
  audioState: LocalAudioState,
  expandedReferenceAyat: Map<Long, AyatItem>,
  onTogglePlay: (String) -> Unit,
  onToggleReference: (SetoranRecordingEntity) -> Unit,
  onReviewSetoran: (SetoranRecordingEntity, Boolean) -> Unit,
) {
  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    if (pending.isEmpty()) {
      item(key = "no_pending_setoran") {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.CheckCircle,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(36.dp),
            )
            Text(
              text = "Belum Ada Setoran Menunggu",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text =
                "Saat anak merekam bacaan di menu Setoran, rekamannya akan muncul di sini.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
            )
          }
        }
      }
    } else {
      item(key = "pending_header") {
        Text(
          text = "Menunggu Penilaian (${pending.size})",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
        )
      }
      items(pending, key = { "pending_${it.id}" }) { setoran ->
        PendingSetoranCard(
          setoran = setoran,
          isPlaying = audioState.playingFilePath == setoran.filePath,
          playbackProgress =
            if (audioState.playingFilePath == setoran.filePath) audioState.playbackProgress
            else 0f,
          referenceAyat = expandedReferenceAyat[setoran.id],
          onTogglePlay = { onTogglePlay(setoran.filePath) },
          onToggleReference = { onToggleReference(setoran) },
          onMarkLancar = { onReviewSetoran(setoran, true) },
          onMarkPerluDiulang = { onReviewSetoran(setoran, false) },
        )
      }
    }

    if (reviewed.isNotEmpty()) {
      item(key = "reviewed_header") {
        Text(
          text = "Riwayat Penilaian",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          modifier = Modifier.padding(top = 8.dp),
        )
      }
      items(reviewed, key = { "reviewed_${it.id}" }) { item ->
        val isLancar = item.status == SetoranStatus.LANCAR
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "${item.surahNamaLatin} • Ayat ${item.nomorAyat}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = formatTimestamp(item.recordedAtMs),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Surface(
              shape = RoundedCornerShape(50),
              color =
                if (isLancar) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.secondaryContainer,
            ) {
              Text(
                text = if (isLancar) "Lancar" else "Perlu diulang",
                style = MaterialTheme.typography.labelLarge,
                color =
                  if (isLancar) MaterialTheme.colorScheme.onPrimaryContainer
                  else MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun PendingSetoranCard(
  setoran: SetoranRecordingEntity,
  isPlaying: Boolean,
  playbackProgress: Float,
  referenceAyat: AyatItem?,
  onTogglePlay: () -> Unit,
  onToggleReference: () -> Unit,
  onMarkLancar: () -> Unit,
  onMarkPerluDiulang: () -> Unit,
) {
  Card(
    modifier = Modifier.fillMaxWidth().testTag("parent_setoran_card_${setoran.id}"),
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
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
        Column {
          Text(
            text = "${setoran.surahNamaLatin} • Ayat ${setoran.nomorAyat}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "${setoran.durationSec} detik • ${formatTimestamp(setoran.recordedAtMs)}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Surface(
          shape = RoundedCornerShape(50),
          color =
            if (setoran.isMurajaah) MaterialTheme.colorScheme.secondaryContainer
            else MaterialTheme.colorScheme.primaryContainer,
        ) {
          Text(
            text = if (setoran.isMurajaah) "Murajaah" else "Hafalan Baru",
            style = MaterialTheme.typography.labelMedium,
            color =
              if (setoran.isMurajaah) MaterialTheme.colorScheme.onSecondaryContainer
              else MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }

      if (isPlaying) {
        LinearProgressIndicator(
          progress = { playbackProgress },
          modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        FilledTonalButton(
          onClick = onTogglePlay,
          shape = RoundedCornerShape(50),
          modifier = Modifier.weight(1f).height(48.dp),
        ) {
          Icon(
            imageVector = if (isPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
            contentDescription = null,
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(if (isPlaying) "Stop" else "Dengarkan")
        }

        OutlinedButton(
          onClick = onToggleReference,
          shape = RoundedCornerShape(50),
          modifier = Modifier.height(48.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Visibility,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(if (referenceAyat == null) "Lihat Ayat" else "Tutup")
        }
      }

      if (referenceAyat != null) {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.surfaceVariant,
        ) {
          Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = referenceAyat.teksArab,
              style = ArabicAyahStyle.copy(fontSize = 26.sp, lineHeight = 50.sp),
              textAlign = TextAlign.End,
              modifier = Modifier.fillMaxWidth(),
            )
            Text(
              text = referenceAyat.teksIndonesia,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedButton(
          onClick = onMarkPerluDiulang,
          shape = RoundedCornerShape(50),
          colors =
            ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f)),
          modifier = Modifier.weight(1f).height(52.dp).testTag("btn_perlu_diulang_${setoran.id}"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Replay,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("Perlu diulang", style = MaterialTheme.typography.labelLarge)
        }

        Button(
          onClick = onMarkLancar,
          shape = RoundedCornerShape(50),
          modifier = Modifier.weight(1f).height(52.dp).testTag("btn_lancar_${setoran.id}"),
        ) {
          Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("Lancar", style = MaterialTheme.typography.labelLarge)
        }
      }
    }
  }
}

@Composable
private fun ParentProgressTab(
  totalHafal: Int,
  starsEarned: Int,
  totalLancar: Int,
  surahProgressList: List<ParentSurahProgress>,
) {
  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item(key = "stats_row") {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        StatSummaryCard(
          title = "Ayat Hafal",
          value = totalHafal.toString(),
          icon = Icons.AutoMirrored.Rounded.MenuBook,
          modifier = Modifier.weight(1f),
        )
        StatSummaryCard(
          title = "Bintang",
          value = starsEarned.toString(),
          icon = Icons.Rounded.Star,
          modifier = Modifier.weight(1f),
        )
        StatSummaryCard(
          title = "Lancar",
          value = totalLancar.toString(),
          icon = Icons.Rounded.CheckCircle,
          modifier = Modifier.weight(1f),
        )
      }
    }

    item(key = "surah_progress_title") {
      Text(
        text = "Progres Juz 30",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 6.dp),
      )
    }

    items(surahProgressList, key = { it.surah.nomor }) { item ->
      val total = item.surah.jumlahAyat.coerceAtLeast(1)
      val progress = (item.hafalCount.toFloat() / total.toFloat()).coerceIn(0f, 1f)
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = "${item.surah.nomor}. ${item.surah.namaLatin}",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.SemiBold,
            )
            Text(
              text = "${item.hafalCount}/$total",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.primary,
            )
          }
          LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
          )
        }
      }
    }
  }
}

@Composable
private fun StatSummaryCard(
  title: String,
  value: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier,
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
      )
      Text(
        text = value,
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold,
      )
      Text(
        text = title,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun ParentSettingsTab(
  dailyNewTarget: Int,
  newPinInput: String,
  settingsMessage: String?,
  onUpdateDailyTarget: (Int) -> Unit,
  onNewPinChange: (String) -> Unit,
  onSaveNewPin: () -> Unit,
) {
  Column(
    modifier =
      Modifier.fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    if (settingsMessage != null) {
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
      ) {
        Text(
          text = settingsMessage,
          style = MaterialTheme.typography.bodyMedium,
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.onPrimaryContainer,
          modifier = Modifier.padding(14.dp),
        )
      }
    }

    Card(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(20.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text = "Target Ayat Baru per Hari",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = "Atur jumlah ayat baru maksimal setiap hari (1 sampai 3 ayat).",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          listOf(1, 2, 3).forEach { count ->
            val selected = dailyNewTarget == count
            Surface(
              onClick = { onUpdateDailyTarget(count) },
              modifier = Modifier.weight(1f).height(52.dp).testTag("target_ayat_$count"),
              shape = RoundedCornerShape(14.dp),
              color =
                if (selected) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surfaceVariant,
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
      }
    }

    Card(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(20.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text = "Ubah PIN Orang Tua",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
        )
        OutlinedTextField(
          value = newPinInput,
          onValueChange = onNewPinChange,
          label = { Text("PIN Baru (4 angka)") },
          singleLine = true,
          visualTransformation = PasswordVisualTransformation(),
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
          modifier = Modifier.fillMaxWidth().testTag("new_pin_input"),
          shape = RoundedCornerShape(16.dp),
        )
        Button(
          onClick = onSaveNewPin,
          enabled = newPinInput.length == 4,
          shape = RoundedCornerShape(50),
          modifier = Modifier.fillMaxWidth().height(52.dp).testTag("save_new_pin_button"),
        ) {
          Text("Simpan PIN Baru", style = MaterialTheme.typography.labelLarge)
        }
      }
    }
  }
}

@Composable
private fun DateSimulationDialog(
  simulatedDayOffset: Int,
  onAdvanceDays: (Int) -> Unit,
  onResetDate: () -> Unit,
  onDismiss: () -> Unit,
) {
  val activeDateText = EpochDayHelper.formattedDateWithOffset(simulatedDayOffset)
  val daySteps = listOf(1, 3, 7, 14, 30)

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = "Simulasi Tanggal",
        style = MaterialTheme.typography.titleLarge,
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(14.dp),
          color =
            if (simulatedDayOffset == 0) MaterialTheme.colorScheme.surfaceVariant
            else MaterialTheme.colorScheme.secondaryContainer,
        ) {
          Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            Text(
              text = "Tanggal aktif: $activeDateText",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text =
                if (simulatedDayOffset == 0) "Tanggal asli (hari ini)"
                else "Maju +$simulatedDayOffset hari dari tanggal asli",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        Text(
          text = "Majukan tanggal untuk menguji jadwal murajaah:",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          daySteps.chunked(3).forEach { rowItems ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              rowItems.forEach { days ->
                FilledTonalButton(
                  onClick = { onAdvanceDays(days) },
                  shape = RoundedCornerShape(14.dp),
                  contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                  modifier =
                    Modifier.weight(1f).height(48.dp).testTag("simulasi_maju_${days}_hari"),
                ) {
                  Text(
                    text = "+$days hari",
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                  )
                }
              }
            }
          }
        }

        OutlinedButton(
          onClick = onResetDate,
          enabled = simulatedDayOffset != 0,
          shape = RoundedCornerShape(50),
          modifier =
            Modifier.fillMaxWidth().height(48.dp).testTag("simulasi_reset_tanggal_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Replay,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "Kembali ke tanggal asli",
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }
    },
    confirmButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.height(48.dp).testTag("simulasi_tutup_button"),
      ) {
        Text("Tutup", style = MaterialTheme.typography.labelLarge)
      }
    },
  )
}

private fun formatTimestamp(ms: Long): String {
  val formatter = SimpleDateFormat("dd MMM, HH:mm", Locale.forLanguageTag("id-ID"))
  return formatter.format(Date(ms))
}
