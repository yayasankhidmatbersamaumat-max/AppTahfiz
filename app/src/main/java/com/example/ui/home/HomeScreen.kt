package com.example.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.data.local.AyatProgressEntity
import com.example.data.local.AyatStatus
import com.example.ui.surahdetail.SurahDetailTab

@Composable
fun HomeScreen(
  onOpenSurahAyat: (surahNomor: Int, ayatNomor: Int, tab: SurahDetailTab, isMurajaah: Boolean) -> Unit,
  onOpenAllSurahs: () -> Unit,
  modifier: Modifier = Modifier,
  viewModel: HomeViewModel = viewModel(),
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(modifier = Modifier.fillMaxSize().widthIn(max = 600.dp)) {
      when (val state = uiState) {
        is HomeUiState.Loading -> {
          Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Column(
              modifier = Modifier.align(Alignment.Center),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
              Text(
                text = "Menyiapkan beranda hafalan...",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Text(
              text = stringResource(R.string.supported_by_caption),
              style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
              modifier =
                Modifier.fillMaxWidth()
                  .align(Alignment.BottomCenter)
                  .padding(bottom = 12.dp)
                  .testTag("home_supported_caption_loading"),
            )
          }
        }

        is HomeUiState.Ready -> {
          LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            item(key = "home_hero") {
              HomeHeroCard(
                starsEarned = state.starsEarned,
                totalHafalCount = state.totalHafalCount,
                totalJuz30Ayat = state.totalJuz30Ayat,
              )
            }

            if (state.pendingSetoranCount > 0) {
              item(key = "pending_setoran_notice") {
                Surface(
                  modifier = Modifier.fillMaxWidth(),
                  shape = RoundedCornerShape(16.dp),
                  color = MaterialTheme.colorScheme.tertiaryContainer,
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.HourglassTop,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                    Text(
                      text =
                        "Ada ${state.pendingSetoranCount} rekaman setoran menunggu dinilai Orang Tua.",
                      style = MaterialTheme.typography.bodyMedium,
                      fontWeight = FontWeight.SemiBold,
                      color = MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                  }
                }
              }
            }

            item(key = "tugas_hari_ini_header") {
              Text(
                text = "Tugas Hari Ini",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
              )
            }

            // 1. MURAJAAH DULU
            item(key = "murajaah_section") {
              MurajaahTodayCard(
                dueItems = state.dueMurajaah,
                onStartMurajaah = { item ->
                  onOpenSurahAyat(
                    item.surahNomor,
                    item.nomorAyat,
                    SurahDetailTab.TES_HAFALAN,
                    true,
                  )
                },
              )
            }

            // 2. HAFALAN BARU (MAKSIMAL 3 AYAT BARU)
            if (state.surahLoadError != null) {
              item(key = "surah_error_card") {
                Card(
                  modifier = Modifier.fillMaxWidth(),
                  shape = RoundedCornerShape(20.dp),
                  colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                  Column(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.CloudOff,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.error,
                      modifier = Modifier.size(32.dp),
                    )
                    Text(
                      text = state.surahLoadError,
                      style = MaterialTheme.typography.bodyMedium,
                      textAlign = TextAlign.Center,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Button(
                      onClick = viewModel::retryLoadSurahs,
                      shape = RoundedCornerShape(50),
                      modifier = Modifier.height(48.dp).testTag("home_retry_button"),
                    ) {
                      Icon(imageVector = Icons.Rounded.Refresh, contentDescription = null)
                      Spacer(modifier = Modifier.width(6.dp))
                      Text("Coba lagi")
                    }
                  }
                }
              }
            } else {
              item(key = "new_ayat_section") {
                NewHafalanTodayCard(
                  dailyTarget = state.dailyNewTarget,
                  todayMemorizedCount = state.todayMemorizedCount,
                  tasks = state.newAyatTasks,
                  onStartAyat = { task ->
                    onOpenSurahAyat(
                      task.surahNomor,
                      task.nomorAyat,
                      SurahDetailTab.DENGAR_TIRU,
                      false,
                    )
                  },
                )
              }
            }

            // 3. PROGRES PER SURAH
            if (state.surahProgressList.isNotEmpty()) {
              item(key = "progress_header") {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = "Progres Per Surah",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                  )
                  TextButton(
                    onClick = onOpenAllSurahs,
                    modifier = Modifier.height(48.dp).testTag("see_all_surahs_button"),
                  ) {
                    Text("Semua Surah", style = MaterialTheme.typography.labelLarge)
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                      imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                      contentDescription = null,
                      modifier = Modifier.size(18.dp),
                    )
                  }
                }
              }

              items(
                items = state.surahProgressList,
                key = { "prog_${it.surah.nomor}" },
              ) { summary ->
                SurahProgressCard(
                  summary = summary,
                  onClick = {
                    onOpenSurahAyat(
                      summary.surah.nomor,
                      1,
                      SurahDetailTab.DENGAR_TIRU,
                      false,
                    )
                  },
                )
              }
            }

            item(key = "home_source_footer") {
              Text(
                text = stringResource(R.string.source_attribution),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 4.dp),
              )
            }

            item(key = "home_supported_by_footer") {
              Text(
                text = stringResource(R.string.supported_by_caption),
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier =
                  Modifier.fillMaxWidth()
                    .padding(top = 2.dp, bottom = 12.dp)
                    .testTag("home_supported_caption"),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun HomeHeroCard(
  starsEarned: Int,
  totalHafalCount: Int,
  totalJuz30Ayat: Int,
) {
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(24.dp),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
  ) {
    Box(modifier = Modifier.fillMaxWidth()) {
      Image(
        painter = painterResource(id = R.drawable.img_hero_juz30),
        contentDescription = "Latar Tahfiz Cilik",
        contentScale = ContentScale.Crop,
        modifier = Modifier.matchParentSize(),
      )
      Box(
        modifier =
          Modifier.matchParentSize()
            .background(
              Brush.horizontalGradient(
                colors = listOf(Color(0xEB0B4D3F), Color(0xD9147A65), Color(0x99147A65))
              )
            )
      )
      Column(
        modifier = Modifier.fillMaxWidth().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = "Assalamu'alaikum!",
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White,
          )
          Text(
            text = "Murajaah dulu, lalu tambah hafalan baru pelan-pelan.",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFFEBF6F2),
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Surface(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(16.dp),
            color = Color(0x33FFFFFF),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = "Bintang",
                tint = Color(0xFFFFD166),
                modifier = Modifier.size(24.dp),
              )
              Column {
                Text(
                  text = "$starsEarned Bintang",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = Color.White,
                )
                Text(
                  text = "Semangat!",
                  style = MaterialTheme.typography.labelMedium,
                  color = Color(0xFFEBF6F2),
                )
              }
            }
          }

          Surface(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(16.dp),
            color = Color(0x33FFFFFF),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                contentDescription = "Ayat hafal",
                tint = Color(0xFFA7F3D0),
                modifier = Modifier.size(24.dp),
              )
              Column {
                Text(
                  text = "$totalHafalCount Ayat",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = Color.White,
                )
                Text(
                  text =
                    if (totalJuz30Ayat > 0) "dari $totalJuz30Ayat Juz 30" else "Hafal lancar",
                  style = MaterialTheme.typography.labelMedium,
                  color = Color(0xFFEBF6F2),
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
private fun MurajaahTodayCard(
  dueItems: List<AyatProgressEntity>,
  onStartMurajaah: (AyatProgressEntity) -> Unit,
) {
  val hasDue = dueItems.isNotEmpty()
  Card(
    modifier = Modifier.fillMaxWidth().testTag("murajaah_today_card"),
    shape = RoundedCornerShape(22.dp),
    colors =
      CardDefaults.cardColors(
        containerColor =
          if (hasDue) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
          else MaterialTheme.colorScheme.surface
      ),
    border =
      BorderStroke(
        width = 1.dp,
        color =
          if (hasDue) MaterialTheme.colorScheme.secondary.copy(alpha = 0.7f)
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
          Icon(
            imageVector = Icons.Rounded.Replay,
            contentDescription = null,
            tint =
              if (hasDue) MaterialTheme.colorScheme.onSecondaryContainer
              else MaterialTheme.colorScheme.primary,
          )
          Text(
            text = "1. Murajaah Dulu",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
        Surface(
          shape = RoundedCornerShape(50),
          color =
            if (hasDue) MaterialTheme.colorScheme.secondary
            else MaterialTheme.colorScheme.primaryContainer,
        ) {
          Text(
            text = if (hasDue) "${dueItems.size} Ayat" else "Beres",
            style = MaterialTheme.typography.labelMedium,
            color =
              if (hasDue) Color.White else MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }

      if (!hasDue) {
        Text(
          text = "Belum ada jadwal murajaah hari ini. Yuk lanjut hafalan baru!",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      } else {
        dueItems.take(4).forEach { item ->
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "${item.surahNamaLatin} • Ayat ${item.nomorAyat}",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = "Waktunya mengulang hafalan",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Button(
                onClick = { onStartMurajaah(item) },
                shape = RoundedCornerShape(50),
                colors =
                  ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = Color.White,
                  ),
                modifier = Modifier.height(48.dp).testTag("murajaah_btn_${item.id}"),
              ) {
                Text("Murajaah", style = MaterialTheme.typography.labelLarge)
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun NewHafalanTodayCard(
  dailyTarget: Int,
  todayMemorizedCount: Int,
  tasks: List<NewAyatTask>,
  onStartAyat: (NewAyatTask) -> Unit,
) {
  Card(
    modifier = Modifier.fillMaxWidth().testTag("new_hafalan_today_card"),
    shape = RoundedCornerShape(22.dp),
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
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = "2. Hafalan Baru",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
        Surface(
          shape = RoundedCornerShape(50),
          color = MaterialTheme.colorScheme.primaryContainer,
        ) {
          Text(
            text = "$todayMemorizedCount / $dailyTarget hari ini",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }

      if (tasks.isEmpty()) {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
        ) {
          Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.CheckCircle,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
            Text(
              text =
                if (todayMemorizedCount >= dailyTarget)
                  "Target $dailyTarget ayat baru hari ini sudah tercapai! Masya Allah!"
                else "Semua ayat Juz 30 sudah hafal! Masya Allah!",
              style = MaterialTheme.typography.bodyMedium,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
          }
        }
      } else {
        tasks.forEach { task ->
          val statusLabel =
            when (task.currentStatus) {
              AyatStatus.MENUNGGU_SETORAN -> "Menunggu penilaian orang tua"
              AyatStatus.LATIHAN -> "Sedang dilatih • siap setor"
              else -> "Ayat baru"
            }

          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "${task.surahNamaLatin} • Ayat ${task.nomorAyat}",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = statusLabel,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }

              FilledTonalButton(
                onClick = { onStartAyat(task) },
                shape = RoundedCornerShape(50),
                modifier =
                  Modifier.height(48.dp)
                    .testTag("start_new_${task.surahNomor}_${task.nomorAyat}"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.PlayArrow,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Mulai", style = MaterialTheme.typography.labelLarge)
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun SurahProgressCard(
  summary: SurahProgressSummary,
  onClick: () -> Unit,
) {
  val total = summary.surah.jumlahAyat.coerceAtLeast(1)
  val progress = (summary.hafalCount.toFloat() / total.toFloat()).coerceIn(0f, 1f)

  Card(
    onClick = onClick,
    modifier = Modifier.fillMaxWidth().testTag("home_surah_progress_${summary.surah.nomor}"),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "${summary.surah.nomor}. ${summary.surah.namaLatin}",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = "${summary.hafalCount}/$total Hafal",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.primary,
        )
      }
      LinearProgressIndicator(
        progress = { progress },
        modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
        color = MaterialTheme.colorScheme.primary,
        trackColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
      )
    }
  }
}
