package com.example.ui.surahlist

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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.ui.theme.ArabicSurahTitleStyle

@Composable
fun SurahListScreen(
  onSurahClick: (Int) -> Unit,
  modifier: Modifier = Modifier,
  viewModel: SurahListViewModel = viewModel(),
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(modifier = Modifier.fillMaxSize().widthIn(max = 600.dp)) {
      when (val state = uiState) {
        is SurahListUiState.Loading -> {
          HeroBannerHeader(onStartAnNasClick = null, modifier = Modifier.padding(16.dp))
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
                text = "Memuat daftar surah Juz 30...",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
              )
            }
          }
        }

        is SurahListUiState.Error -> {
          HeroBannerHeader(onStartAnNasClick = null, modifier = Modifier.padding(16.dp))
          ErrorRetrySection(
            message = state.message,
            onRetry = viewModel::retry,
            modifier = Modifier.fillMaxSize(),
          )
        }

        is SurahListUiState.Success -> {
          val hasAnNas = state.allSurahs.any { it.surah.nomor == 114 }
          LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            item(key = "hero_header") {
              HeroBannerHeader(
                onStartAnNasClick = if (hasAnNas) ({ onSurahClick(114) }) else null,
                modifier = Modifier.padding(bottom = 4.dp),
              )
            }

            item(key = "search_bar") {
              SurahSearchBar(
                query = state.searchQuery,
                onQueryChange = viewModel::onSearchQueryChange,
              )
            }

            item(key = "section_header") {
              Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "Daftar Surah Juz 30",
                  style = MaterialTheme.typography.titleLarge,
                  color = MaterialTheme.colorScheme.onBackground,
                )
                Surface(
                  shape = RoundedCornerShape(50),
                  color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                  Text(
                    text = "An-Nas → An-Naba",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                  )
                }
              }
            }

            if (state.filteredSurahs.isEmpty()) {
              item(key = "empty_search") {
                Card(
                  modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                  shape = MaterialTheme.shapes.medium,
                  colors =
                    CardDefaults.cardColors(
                      containerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                ) {
                  Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Icon(
                      imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.size(36.dp),
                    )
                    Text(
                      text = "Surah \"${state.searchQuery}\" tidak ditemukan",
                      style = MaterialTheme.typography.titleMedium,
                      color = MaterialTheme.colorScheme.onSurface,
                      textAlign = TextAlign.Center,
                    )
                    Text(
                      text = "Coba kata lain atau hapus pencarian.",
                      style = MaterialTheme.typography.bodyMedium,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
              }
            } else {
              items(items = state.filteredSurahs, key = { it.surah.nomor }) { item ->
                SurahCard(
                  item = item,
                  isRecommendedStart = item.surah.nomor == 114,
                  onClick = { onSurahClick(item.surah.nomor) },
                )
              }
            }

            item(key = "source_footer") {
              Text(
                text = stringResource(R.string.source_attribution),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun HeroBannerHeader(
  onStartAnNasClick: (() -> Unit)?,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(24.dp),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
  ) {
    Box(modifier = Modifier.fillMaxWidth().height(160.dp)) {
      Image(
        painter = painterResource(id = R.drawable.img_hero_juz30),
        contentDescription = "Ilustrasi gerbang islami Tahfiz Cilik",
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
      Box(
        modifier =
          Modifier.fillMaxSize()
            .background(
              Brush.horizontalGradient(
                colors =
                  listOf(
                    Color(0xE60B4D3F),
                    Color(0xCC147A65),
                    Color(0x66147A65),
                  )
              )
            )
      )
      Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Surface(shape = RoundedCornerShape(50), color = Color(0x33FFFFFF)) {
            Text(
              text = "Juz 30 • 37 Surah",
              style = MaterialTheme.typography.labelMedium,
              color = Color.White,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
          Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineLarge,
            color = Color.White,
          )
          Text(
            text = "Pilih surah mana saja, mulai dari An-Nas",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFFEBF6F2),
          )
        }

        if (onStartAnNasClick != null) {
          Button(
            onClick = onStartAnNasClick,
            shape = RoundedCornerShape(50),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = Color.White,
              ),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            modifier = Modifier.height(48.dp).testTag("quick_start_annas_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.AutoAwesome,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Mulai dari An-Nas", style = MaterialTheme.typography.labelLarge)
          }
        }
      }
    }
  }
}

@Composable
private fun SurahSearchBar(
  query: String,
  onQueryChange: (String) -> Unit,
) {
  OutlinedTextField(
    value = query,
    onValueChange = onQueryChange,
    modifier = Modifier.fillMaxWidth().testTag("surah_search_input"),
    placeholder = {
      Text(
        text = "Cari surah... (contoh: An-Nas, 112)",
        style = MaterialTheme.typography.bodyMedium,
      )
    },
    leadingIcon = {
      Icon(
        imageVector = Icons.Rounded.Search,
        contentDescription = "Cari surah",
        tint = MaterialTheme.colorScheme.primary,
      )
    },
    trailingIcon = {
      if (query.isNotEmpty()) {
        IconButton(
          onClick = { onQueryChange("") },
          modifier = Modifier.size(48.dp).testTag("clear_search_button"),
        ) {
          Icon(imageVector = Icons.Rounded.Clear, contentDescription = "Hapus pencarian")
        }
      }
    },
    singleLine = true,
    shape = RoundedCornerShape(20.dp),
    colors =
      OutlinedTextFieldDefaults.colors(
        focusedContainerColor = MaterialTheme.colorScheme.surface,
        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
      ),
  )
}

@Composable
private fun SurahCard(
  item: SurahWithProgress,
  isRecommendedStart: Boolean,
  onClick: () -> Unit,
) {
  val surah = item.surah
  val total = surah.jumlahAyat.coerceAtLeast(1)
  val isComplete = item.hafalCount >= total

  val containerColor =
    if (isRecommendedStart && !isComplete) {
      MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
    } else {
      MaterialTheme.colorScheme.surface
    }
  val borderColor =
    when {
      isComplete -> MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
      isRecommendedStart -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f)
      else -> MaterialTheme.colorScheme.outline
    }

  Card(
    onClick = onClick,
    modifier = Modifier.fillMaxWidth().testTag("surah_card_${surah.nomor}"),
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = containerColor),
    border = BorderStroke(1.dp, borderColor),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
          Box(
            modifier =
              Modifier.size(38.dp)
                .rotate(45f)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.primaryContainer)
          )
          Box(
            modifier =
              Modifier.size(38.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = surah.nomor.toString(),
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
          }
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = surah.namaLatin,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            if (isComplete) {
              Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = "Surah hafal",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
              )
            } else if (isRecommendedStart) {
              Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.secondary) {
                Text(
                  text = "Mulai",
                  style = MaterialTheme.typography.labelMedium,
                  color = Color.White,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                )
              }
            }
          }
          Text(
            text = "${surah.arti} • ${surah.jumlahAyat} Ayat",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        Text(
          text = surah.namaArab,
          style = ArabicSurahTitleStyle,
          color = MaterialTheme.colorScheme.primary,
        )

        Icon(
          imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
          contentDescription = "Buka surah ${surah.namaLatin}",
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      if (item.hafalCount > 0) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          LinearProgressIndicator(
            progress = { (item.hafalCount.toFloat() / total.toFloat()).coerceIn(0f, 1f) },
            modifier = Modifier.weight(1f).height(6.dp).clip(CircleShape),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
          )
          Text(
            text = "${item.hafalCount}/$total Hafal",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
          )
        }
      }
    }
  }
}

@Composable
private fun ErrorRetrySection(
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
          text = "Belum Bisa Memuat Surah",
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
          modifier = Modifier.fillMaxWidth().height(54.dp).testTag("retry_surah_list_button"),
        ) {
          Icon(imageVector = Icons.Rounded.Refresh, contentDescription = null)
          Spacer(modifier = Modifier.width(8.dp))
          Text(text = "Coba lagi", style = MaterialTheme.typography.labelLarge)
        }
      }
    }
  }
}
