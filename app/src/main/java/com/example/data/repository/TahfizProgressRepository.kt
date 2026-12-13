package com.example.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.data.local.AyatProgressEntity
import com.example.data.local.AyatStatus
import com.example.data.local.EpochDayHelper
import com.example.data.local.ParentSettingsEntity
import com.example.data.local.SetoranRecordingEntity
import com.example.data.local.SetoranStatus
import com.example.data.local.TahfizDao
import com.example.data.local.TahfizDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

@OptIn(ExperimentalCoroutinesApi::class)
class TahfizProgressRepository(
  private val dao: TahfizDao,
  private val prefs: SharedPreferences? = null,
) {
  private val _simulatedDayOffset =
    MutableStateFlow(prefs?.getInt(KEY_SIMULATED_DAY_OFFSET, 0) ?: 0)
  val simulatedDayOffset: StateFlow<Int> = _simulatedDayOffset.asStateFlow()

  fun currentEpochDay(): Long = EpochDayHelper.todayEpochDay() + _simulatedDayOffset.value

  fun advanceSimulatedDays(days: Int) {
    val updated = (_simulatedDayOffset.value + days).coerceAtLeast(0)
    _simulatedDayOffset.value = updated
    prefs?.edit()?.putInt(KEY_SIMULATED_DAY_OFFSET, updated)?.apply()
  }

  fun resetSimulatedDate() {
    _simulatedDayOffset.value = 0
    prefs?.edit()?.putInt(KEY_SIMULATED_DAY_OFFSET, 0)?.apply()
  }

  val allAyatProgress: Flow<List<AyatProgressEntity>> = dao.observeAllAyatProgress()

  val pendingSetoran: Flow<List<SetoranRecordingEntity>> = dao.observePendingSetoran()

  val allSetoran: Flow<List<SetoranRecordingEntity>> = dao.observeAllSetoran()

  val parentSettings: Flow<ParentSettingsEntity> =
    dao.observeParentSettings().map { it ?: ParentSettingsEntity() }

  fun observeSurahProgress(surahNomor: Int): Flow<List<AyatProgressEntity>> =
    dao.observeSurahProgress(surahNomor)

  fun observeSurahSetoran(surahNomor: Int): Flow<List<SetoranRecordingEntity>> =
    dao.observeSurahSetoran(surahNomor)

  fun observeDueMurajaah(): Flow<List<AyatProgressEntity>> =
    simulatedDayOffset.flatMapLatest { offset ->
      dao.observeDueMurajaah(EpochDayHelper.todayEpochDay() + offset)
    }

  fun observeTodayMemorizedCount(): Flow<Int> =
    simulatedDayOffset.flatMapLatest { offset ->
      dao.observeTodayMemorizedCount(EpochDayHelper.todayEpochDay() + offset)
    }

  suspend fun recordListenProgress(
    surahNomor: Int,
    surahNamaLatin: String,
    nomorAyat: Int,
  ) =
    withContext(Dispatchers.IO) {
      val id = AyatProgressEntity.makeId(surahNomor, nomorAyat)
      val existing = dao.getAyatProgress(id)
      val updated =
        if (existing == null) {
          AyatProgressEntity(
            id = id,
            surahNomor = surahNomor,
            surahNamaLatin = surahNamaLatin,
            nomorAyat = nomorAyat,
            status = AyatStatus.LATIHAN,
            totalListenCount = 1,
            updatedAtMs = System.currentTimeMillis(),
          )
        } else {
          existing.copy(
            surahNamaLatin = surahNamaLatin,
            status =
              if (existing.status == AyatStatus.BELUM) AyatStatus.LATIHAN else existing.status,
            totalListenCount = existing.totalListenCount + 1,
            updatedAtMs = System.currentTimeMillis(),
          )
        }
      dao.upsertAyatProgress(updated)
    }

  suspend fun submitSetoran(
    surahNomor: Int,
    surahNamaLatin: String,
    nomorAyat: Int,
    filePath: String,
    durationSec: Int,
  ): Long =
    withContext(Dispatchers.IO) {
      val id = AyatProgressEntity.makeId(surahNomor, nomorAyat)
      val existing = dao.getAyatProgress(id)
      val isMurajaah = existing?.status == AyatStatus.HAFAL
      val setoranId =
        dao.insertSetoran(
          SetoranRecordingEntity(
            surahNomor = surahNomor,
            surahNamaLatin = surahNamaLatin,
            nomorAyat = nomorAyat,
            filePath = filePath,
            durationSec = durationSec.coerceAtLeast(1),
            status = SetoranStatus.MENUNGGU,
            isMurajaah = isMurajaah,
          )
        )

      val updatedProgress =
        if (existing == null) {
          AyatProgressEntity(
            id = id,
            surahNomor = surahNomor,
            surahNamaLatin = surahNamaLatin,
            nomorAyat = nomorAyat,
            status = AyatStatus.MENUNGGU_SETORAN,
            updatedAtMs = System.currentTimeMillis(),
          )
        } else if (existing.status != AyatStatus.HAFAL) {
          existing.copy(
            surahNamaLatin = surahNamaLatin,
            status = AyatStatus.MENUNGGU_SETORAN,
            updatedAtMs = System.currentTimeMillis(),
          )
        } else {
          existing.copy(updatedAtMs = System.currentTimeMillis())
        }
      dao.upsertAyatProgress(updatedProgress)
      setoranId
    }

  suspend fun reviewSetoran(
    setoranId: Long,
    lancar: Boolean,
    todayEpochDay: Long = currentEpochDay(),
  ) =
    withContext(Dispatchers.IO) {
      val setoran = dao.getSetoranById(setoranId) ?: return@withContext
      val now = System.currentTimeMillis()
      val newSetoranStatus = if (lancar) SetoranStatus.LANCAR else SetoranStatus.PERLU_DIULANG
      dao.updateSetoran(setoran.copy(status = newSetoranStatus, reviewedAtMs = now))

      val progressId = AyatProgressEntity.makeId(setoran.surahNomor, setoran.nomorAyat)
      val existing = dao.getAyatProgress(progressId)

      if (lancar) {
        val wasHafal = existing?.status == AyatStatus.HAFAL
        val nextStage =
          if (wasHafal && existing != null) {
            (existing.reviewStage + 1).coerceAtMost(MURAJAAH_INTERVAL_DAYS.lastIndex)
          } else {
            0
          }
        val intervalDays = MURAJAAH_INTERVAL_DAYS[nextStage]
        val nextReviewDay = todayEpochDay + intervalDays

        val updatedProgress =
          (existing
              ?: AyatProgressEntity(
                id = progressId,
                surahNomor = setoran.surahNomor,
                surahNamaLatin = setoran.surahNamaLatin,
                nomorAyat = setoran.nomorAyat,
              ))
            .copy(
              surahNamaLatin = setoran.surahNamaLatin,
              status = AyatStatus.HAFAL,
              reviewStage = nextStage,
              nextReviewEpochDay = nextReviewDay,
              memorizedEpochDay = existing?.memorizedEpochDay ?: todayEpochDay,
              lastReviewedEpochDay = todayEpochDay,
              updatedAtMs = now,
            )
        dao.upsertAyatProgress(updatedProgress)

        val settings = dao.getParentSettings() ?: ParentSettingsEntity()
        dao.upsertParentSettings(settings.copy(starsEarned = settings.starsEarned + 1))
      } else {
        // Perlu diulang: jika sudah hafal (murajaah), kembali ke jadwal 1 hari.
        // Jika belum hafal, tidak dihitung hafal dan kembali ke LATIHAN.
        val updatedProgress =
          if (existing?.status == AyatStatus.HAFAL) {
            existing.copy(
              reviewStage = 0,
              nextReviewEpochDay = todayEpochDay + MURAJAAH_INTERVAL_DAYS[0],
              lastReviewedEpochDay = todayEpochDay,
              updatedAtMs = now,
            )
          } else {
            (existing
                ?: AyatProgressEntity(
                  id = progressId,
                  surahNomor = setoran.surahNomor,
                  surahNamaLatin = setoran.surahNamaLatin,
                  nomorAyat = setoran.nomorAyat,
                ))
              .copy(
                surahNamaLatin = setoran.surahNamaLatin,
                status = AyatStatus.LATIHAN,
                updatedAtMs = now,
              )
          }
        dao.upsertAyatProgress(updatedProgress)
      }
    }

  suspend fun verifyPin(pin: String): Boolean =
    withContext(Dispatchers.IO) {
      val settings = dao.getParentSettings() ?: ParentSettingsEntity()
      settings.pinCode == pin
    }

  suspend fun updatePin(newPin: String): Boolean =
    withContext(Dispatchers.IO) {
      if (newPin.length != 4 || !newPin.all { it.isDigit() }) return@withContext false
      val settings = dao.getParentSettings() ?: ParentSettingsEntity()
      dao.upsertParentSettings(settings.copy(pinCode = newPin, isDefaultPin = false))
      true
    }

  suspend fun updateDailyNewTarget(target: Int) =
    withContext(Dispatchers.IO) {
      val clamped = target.coerceIn(1, MAX_DAILY_NEW_AYAT)
      val settings = dao.getParentSettings() ?: ParentSettingsEntity()
      dao.upsertParentSettings(settings.copy(dailyNewTarget = clamped))
    }

  companion object {
    val MURAJAAH_INTERVAL_DAYS = listOf(1, 3, 7, 14, 30)
    const val MAX_DAILY_NEW_AYAT = 3
    private const val PREFS_NAME = "tahfiz_simulation_prefs"
    private const val KEY_SIMULATED_DAY_OFFSET = "simulated_day_offset"

    @Volatile private var instance: TahfizProgressRepository? = null

    fun getInstance(context: Context): TahfizProgressRepository =
      instance
        ?: synchronized(this) {
          instance
            ?: TahfizProgressRepository(
                dao = TahfizDatabase.getInstance(context).tahfizDao(),
                prefs =
                  context.applicationContext.getSharedPreferences(
                    PREFS_NAME,
                    Context.MODE_PRIVATE,
                  ),
              )
              .also { instance = it }
        }
  }
}
