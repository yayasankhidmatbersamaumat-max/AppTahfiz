package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

object AyatStatus {
  const val BELUM = "BELUM"
  const val LATIHAN = "LATIHAN"
  const val MENUNGGU_SETORAN = "MENUNGGU_SETORAN"
  const val HAFAL = "HAFAL"
}

object SetoranStatus {
  const val MENUNGGU = "MENUNGGU"
  const val LANCAR = "LANCAR"
  const val PERLU_DIULANG = "PERLU_DIULANG"
}

object EpochDayHelper {
  fun todayEpochDay(nowMs: Long = System.currentTimeMillis()): Long {
    val cal =
      Calendar.getInstance().apply {
        timeInMillis = nowMs
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
      }
    val offsetMs = cal.timeZone.getOffset(cal.timeInMillis)
    return TimeUnit.MILLISECONDS.toDays(cal.timeInMillis + offsetMs)
  }

  fun formattedDateWithOffset(
    dayOffset: Int,
    nowMs: Long = System.currentTimeMillis(),
  ): String {
    val cal =
      Calendar.getInstance().apply {
        timeInMillis = nowMs
        add(Calendar.DAY_OF_YEAR, dayOffset)
      }
    val formatter = SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("id-ID"))
    return formatter.format(cal.time)
  }
}

@Entity(tableName = "ayat_progress")
data class AyatProgressEntity(
  @PrimaryKey val id: String,
  val surahNomor: Int,
  val surahNamaLatin: String,
  val nomorAyat: Int,
  val status: String = AyatStatus.BELUM,
  val reviewStage: Int = 0,
  val nextReviewEpochDay: Long = 0L,
  val memorizedEpochDay: Long? = null,
  val lastReviewedEpochDay: Long? = null,
  val totalListenCount: Int = 0,
  val updatedAtMs: Long = System.currentTimeMillis(),
) {
  companion object {
    fun makeId(surahNomor: Int, nomorAyat: Int): String = "${surahNomor}_$nomorAyat"
  }
}

@Entity(tableName = "setoran_recordings")
data class SetoranRecordingEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val surahNomor: Int,
  val surahNamaLatin: String,
  val nomorAyat: Int,
  val filePath: String,
  val durationSec: Int,
  val recordedAtMs: Long = System.currentTimeMillis(),
  val status: String = SetoranStatus.MENUNGGU,
  val isMurajaah: Boolean = false,
  val reviewedAtMs: Long? = null,
)

@Entity(tableName = "parent_settings")
data class ParentSettingsEntity(
  @PrimaryKey val id: Int = 1,
  val pinCode: String = DEFAULT_PIN,
  val isDefaultPin: Boolean = true,
  val dailyNewTarget: Int = 3,
  val starsEarned: Int = 0,
) {
  companion object {
    const val DEFAULT_PIN = "1234"
  }
}
