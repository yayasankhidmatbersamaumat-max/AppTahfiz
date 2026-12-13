package com.example.data.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class EquranListResponse(
  val code: Int,
  val message: String? = null,
  val data: List<SurahSummaryDto>? = null,
)

@JsonClass(generateAdapter = true)
data class SurahSummaryDto(
  val nomor: Int,
  val nama: String,
  val namaLatin: String,
  val jumlahAyat: Int,
  val tempatTurun: String,
  val arti: String,
  val deskripsi: String? = null,
  val audioFull: Map<String, String>? = null,
)

@JsonClass(generateAdapter = true)
data class EquranDetailResponse(
  val code: Int,
  val message: String? = null,
  val data: SurahDetailDto? = null,
)

@JsonClass(generateAdapter = true)
data class SurahDetailDto(
  val nomor: Int,
  val nama: String,
  val namaLatin: String,
  val jumlahAyat: Int,
  val tempatTurun: String,
  val arti: String,
  val deskripsi: String? = null,
  val audioFull: Map<String, String>? = null,
  val ayat: List<AyatDto>? = null,
)

@JsonClass(generateAdapter = true)
data class AyatDto(
  val nomorAyat: Int,
  val teksArab: String,
  val teksLatin: String,
  val teksIndonesia: String,
  val audio: Map<String, String>? = null,
)

data class SurahSummary(
  val nomor: Int,
  val namaArab: String,
  val namaLatin: String,
  val jumlahAyat: Int,
  val tempatTurun: String,
  val arti: String,
)

data class AyatItem(
  val nomorAyat: Int,
  val teksArab: String,
  val teksLatin: String,
  val teksIndonesia: String,
  val audioUrl05: String,
)

data class SurahDetail(
  val nomor: Int,
  val namaArab: String,
  val namaLatin: String,
  val jumlahAyat: Int,
  val tempatTurun: String,
  val arti: String,
  val ayat: List<AyatItem>,
)
