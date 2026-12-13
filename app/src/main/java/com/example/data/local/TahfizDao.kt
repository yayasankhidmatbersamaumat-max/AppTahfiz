package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TahfizDao {
  @Query("SELECT * FROM ayat_progress ORDER BY surahNomor DESC, nomorAyat ASC")
  fun observeAllAyatProgress(): Flow<List<AyatProgressEntity>>

  @Query("SELECT * FROM ayat_progress WHERE surahNomor = :surahNomor ORDER BY nomorAyat ASC")
  fun observeSurahProgress(surahNomor: Int): Flow<List<AyatProgressEntity>>

  @Query(
    "SELECT * FROM ayat_progress WHERE status = 'HAFAL' AND nextReviewEpochDay <= :todayEpochDay ORDER BY nextReviewEpochDay ASC, surahNomor DESC, nomorAyat ASC"
  )
  fun observeDueMurajaah(todayEpochDay: Long): Flow<List<AyatProgressEntity>>

  @Query(
    "SELECT COUNT(*) FROM ayat_progress WHERE status = 'HAFAL' AND memorizedEpochDay = :todayEpochDay"
  )
  fun observeTodayMemorizedCount(todayEpochDay: Long): Flow<Int>

  @Query("SELECT * FROM ayat_progress WHERE id = :id")
  suspend fun getAyatProgress(id: String): AyatProgressEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertAyatProgress(entity: AyatProgressEntity)

  @Query("SELECT * FROM setoran_recordings WHERE status = 'MENUNGGU' ORDER BY recordedAtMs DESC")
  fun observePendingSetoran(): Flow<List<SetoranRecordingEntity>>

  @Query("SELECT * FROM setoran_recordings ORDER BY recordedAtMs DESC")
  fun observeAllSetoran(): Flow<List<SetoranRecordingEntity>>

  @Query(
    "SELECT * FROM setoran_recordings WHERE surahNomor = :surahNomor ORDER BY recordedAtMs DESC"
  )
  fun observeSurahSetoran(surahNomor: Int): Flow<List<SetoranRecordingEntity>>

  @Query("SELECT * FROM setoran_recordings WHERE id = :id")
  suspend fun getSetoranById(id: Long): SetoranRecordingEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertSetoran(entity: SetoranRecordingEntity): Long

  @Update suspend fun updateSetoran(entity: SetoranRecordingEntity)

  @Query("DELETE FROM setoran_recordings WHERE id = :id")
  suspend fun deleteSetoranById(id: Long)

  @Query("SELECT * FROM parent_settings WHERE id = 1")
  fun observeParentSettings(): Flow<ParentSettingsEntity?>

  @Query("SELECT * FROM parent_settings WHERE id = 1")
  suspend fun getParentSettings(): ParentSettingsEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertParentSettings(settings: ParentSettingsEntity)
}
