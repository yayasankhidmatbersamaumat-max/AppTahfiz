package com.example

import com.example.data.local.AyatProgressEntity
import com.example.data.local.AyatStatus
import com.example.data.local.ParentSettingsEntity
import com.example.data.local.SetoranRecordingEntity
import com.example.data.local.SetoranStatus
import com.example.data.local.TahfizDao
import com.example.data.model.AyatDto
import com.example.data.model.EquranDetailResponse
import com.example.data.model.EquranListResponse
import com.example.data.model.SurahDetailDto
import com.example.data.model.SurahSummaryDto
import com.example.data.remote.EquranApiService
import com.example.data.repository.QuranRepository
import com.example.data.repository.TahfizProgressRepository
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

private class FakeTahfizDao : TahfizDao {
  private val progressFlow = MutableStateFlow<Map<String, AyatProgressEntity>>(emptyMap())
  private val setoranFlow = MutableStateFlow<List<SetoranRecordingEntity>>(emptyList())
  private val settingsFlow = MutableStateFlow<ParentSettingsEntity?>(null)
  private var nextSetoranId = 1L

  override fun observeAllAyatProgress(): Flow<List<AyatProgressEntity>> =
    progressFlow.map { it.values.toList() }

  override fun observeSurahProgress(surahNomor: Int): Flow<List<AyatProgressEntity>> =
    progressFlow.map { map -> map.values.filter { it.surahNomor == surahNomor } }

  override fun observeDueMurajaah(todayEpochDay: Long): Flow<List<AyatProgressEntity>> =
    progressFlow.map { map ->
      map.values.filter { it.status == AyatStatus.HAFAL && it.nextReviewEpochDay <= todayEpochDay }
    }

  override fun observeTodayMemorizedCount(todayEpochDay: Long): Flow<Int> =
    progressFlow.map { map ->
      map.values.count { it.status == AyatStatus.HAFAL && it.memorizedEpochDay == todayEpochDay }
    }

  override suspend fun getAyatProgress(id: String): AyatProgressEntity? = progressFlow.value[id]

  override suspend fun upsertAyatProgress(entity: AyatProgressEntity) {
    progressFlow.value = progressFlow.value + (entity.id to entity)
  }

  override fun observePendingSetoran(): Flow<List<SetoranRecordingEntity>> =
    setoranFlow.map { list -> list.filter { it.status == SetoranStatus.MENUNGGU } }

  override fun observeAllSetoran(): Flow<List<SetoranRecordingEntity>> = setoranFlow

  override fun observeSurahSetoran(surahNomor: Int): Flow<List<SetoranRecordingEntity>> =
    setoranFlow.map { list -> list.filter { it.surahNomor == surahNomor } }

  override suspend fun getSetoranById(id: Long): SetoranRecordingEntity? =
    setoranFlow.value.firstOrNull { it.id == id }

  override suspend fun insertSetoran(entity: SetoranRecordingEntity): Long {
    val id = nextSetoranId++
    setoranFlow.value = listOf(entity.copy(id = id)) + setoranFlow.value
    return id
  }

  override suspend fun updateSetoran(entity: SetoranRecordingEntity) {
    setoranFlow.value = setoranFlow.value.map { if (it.id == entity.id) entity else it }
  }

  override suspend fun deleteSetoranById(id: Long) {
    setoranFlow.value = setoranFlow.value.filterNot { it.id == id }
  }

  override fun observeParentSettings(): Flow<ParentSettingsEntity?> = settingsFlow

  override suspend fun getParentSettings(): ParentSettingsEntity? = settingsFlow.value

  override suspend fun upsertParentSettings(settings: ParentSettingsEntity) {
    settingsFlow.value = settings
  }
}

class ExampleUnitTest {

  @Test
  fun `repository filters Juz 30 and sorts descending from An-Nas to An-Naba`() = runTest {
    val fakeApi =
      object : EquranApiService {
        override suspend fun getAllSurahs(): EquranListResponse {
          val dtos =
            listOf(
              SurahSummaryDto(1, "الفاتحة", "Al-Fatihah", 7, "Mekah", "Pembukaan"),
              SurahSummaryDto(77, "المرسلات", "Al-Mursalat", 50, "Mekah", "Malaikat"),
              SurahSummaryDto(78, "النبإ", "An-Naba", 40, "Mekah", "Berita Besar"),
              SurahSummaryDto(112, "الإخلاص", "Al-Ikhlas", 4, "Mekah", "Ikhlas"),
              SurahSummaryDto(114, "الناس", "An-Nas", 6, "Mekah", "Manusia"),
            )
          return EquranListResponse(code = 200, data = dtos)
        }

        override suspend fun getSurahDetail(nomor: Int): EquranDetailResponse {
          throw UnsupportedOperationException()
        }
      }

    val repository = QuranRepository(fakeApi)
    val result = repository.getJuz30Surahs()
    assertTrue(result.isSuccess)
    assertEquals(listOf(114, 112, 78), result.getOrThrow().map { it.nomor })
  }

  @Test
  fun `repository returns failure without mock data on network error`() = runTest {
    val failingApi =
      object : EquranApiService {
        override suspend fun getAllSurahs(): EquranListResponse = throw IOException("Offline")

        override suspend fun getSurahDetail(nomor: Int): EquranDetailResponse =
          throw IOException("Offline")
      }

    val repository = QuranRepository(failingApi)
    assertTrue(repository.getJuz30Surahs().isFailure)
    assertTrue(repository.getSurahDetail(114).isFailure)
  }

  @Test
  fun `repository maps audio 05 without modifying ayat text`() = runTest {
    val fakeApi =
      object : EquranApiService {
        override suspend fun getAllSurahs(): EquranListResponse =
          throw UnsupportedOperationException()

        override suspend fun getSurahDetail(nomor: Int): EquranDetailResponse =
          EquranDetailResponse(
            code = 200,
            data =
              SurahDetailDto(
                nomor = 114,
                nama = "الناس",
                namaLatin = "An-Nas",
                jumlahAyat = 1,
                tempatTurun = "Mekah",
                arti = "Manusia",
                ayat =
                  listOf(
                    AyatDto(
                      nomorAyat = 1,
                      teksArab = "قُلْ اَعُوْذُ بِرَبِّ النَّاسِۙ",
                      teksLatin = "Qul a'ūżu birabbin-nās(i).",
                      teksIndonesia =
                        "Katakanlah (Nabi Muhammad), “Aku berlindung kepada Tuhan manusia,",
                      audio =
                        mapOf(
                          "01" to "https://example.com/01.mp3",
                          "05" to "https://example.com/05.mp3",
                        ),
                    )
                  ),
              ),
          )
      }

    val repository = QuranRepository(fakeApi)
    val detail = repository.getSurahDetail(114).getOrThrow()
    assertEquals("https://example.com/05.mp3", detail.ayat.first().audioUrl05)
    assertEquals("قُلْ اَعُوْذُ بِرَبِّ النَّاسِۙ", detail.ayat.first().teksArab)
  }

  @Test
  fun `setoran review follows lancar and murajaah 1 3 7 14 30 schedule`() = runTest {
    val dao = FakeTahfizDao()
    val repo = TahfizProgressRepository(dao)

    // 1. Submit new setoran & mark Perlu diulang -> NOT memorized
    val id1 = repo.submitSetoran(114, "An-Nas", 1, "/tmp/a.m4a", 5)
    repo.reviewSetoran(id1, lancar = false, todayEpochDay = 100L)
    val afterFail = dao.getAyatProgress("114_1")!!
    assertEquals(AyatStatus.LATIHAN, afterFail.status)
    assertEquals(0, dao.getParentSettings()?.starsEarned ?: 0)

    // 2. Submit again & mark Lancar -> HAFAL + 1 star + next review in 1 day (101)
    val id2 = repo.submitSetoran(114, "An-Nas", 1, "/tmp/b.m4a", 6)
    repo.reviewSetoran(id2, lancar = true, todayEpochDay = 100L)
    val afterLancar1 = dao.getAyatProgress("114_1")!!
    assertEquals(AyatStatus.HAFAL, afterLancar1.status)
    assertEquals(0, afterLancar1.reviewStage)
    assertEquals(101L, afterLancar1.nextReviewEpochDay)
    assertEquals(1, dao.getParentSettings()!!.starsEarned)

    // 3. Murajaah Lancar -> 3, 7, 14, 30 days
    val id3 = repo.submitSetoran(114, "An-Nas", 1, "/tmp/c.m4a", 5)
    repo.reviewSetoran(id3, lancar = true, todayEpochDay = 101L)
    assertEquals(104L, dao.getAyatProgress("114_1")!!.nextReviewEpochDay) // +3

    val id4 = repo.submitSetoran(114, "An-Nas", 1, "/tmp/d.m4a", 5)
    repo.reviewSetoran(id4, lancar = true, todayEpochDay = 104L)
    assertEquals(111L, dao.getAyatProgress("114_1")!!.nextReviewEpochDay) // +7

    val id5 = repo.submitSetoran(114, "An-Nas", 1, "/tmp/e.m4a", 5)
    repo.reviewSetoran(id5, lancar = true, todayEpochDay = 111L)
    assertEquals(125L, dao.getAyatProgress("114_1")!!.nextReviewEpochDay) // +14

    val id6 = repo.submitSetoran(114, "An-Nas", 1, "/tmp/f.m4a", 5)
    repo.reviewSetoran(id6, lancar = true, todayEpochDay = 125L)
    assertEquals(155L, dao.getAyatProgress("114_1")!!.nextReviewEpochDay) // +30

    // 4. Murajaah Perlu diulang -> reset to 1 day
    val id7 = repo.submitSetoran(114, "An-Nas", 1, "/tmp/g.m4a", 5)
    repo.reviewSetoran(id7, lancar = false, todayEpochDay = 155L)
    val afterReset = dao.getAyatProgress("114_1")!!
    assertEquals(AyatStatus.HAFAL, afterReset.status)
    assertEquals(0, afterReset.reviewStage)
    assertEquals(156L, afterReset.nextReviewEpochDay)
  }

  @Test
  fun `parent pin and daily target obey rules`() = runTest {
    val dao = FakeTahfizDao()
    val repo = TahfizProgressRepository(dao)

    assertTrue(repo.verifyPin("1234"))
    assertFalse(repo.verifyPin("0000"))
    assertFalse(repo.updatePin("12a4"))
    assertTrue(repo.updatePin("5678"))
    assertTrue(repo.verifyPin("5678"))

    repo.updateDailyNewTarget(5)
    assertEquals(3, dao.getParentSettings()!!.dailyNewTarget)
    repo.updateDailyNewTarget(2)
    assertEquals(2, dao.getParentSettings()!!.dailyNewTarget)
  }

  @Test
  fun `simulated date advances murajaah schedule and resets cleanly`() = runTest {
    val dao = FakeTahfizDao()
    val repo = TahfizProgressRepository(dao)

    val setoranId = repo.submitSetoran(114, "An-Nas", 1, "/tmp/sim.m4a", 4)
    repo.reviewSetoran(setoranId, lancar = true)

    // Today: not due yet
    assertTrue(repo.observeDueMurajaah().first().isEmpty())

    // Advance +1 day -> becomes due
    repo.advanceSimulatedDays(1)
    assertEquals(1, repo.simulatedDayOffset.value)
    assertEquals(1, repo.observeDueMurajaah().first().size)

    // Review Lancar on simulated day +1 -> scheduled +3 days from +1 (offset +4)
    val setoran2 = repo.submitSetoran(114, "An-Nas", 1, "/tmp/sim2.m4a", 4)
    repo.reviewSetoran(setoran2, lancar = true)
    assertTrue(repo.observeDueMurajaah().first().isEmpty())

    repo.advanceSimulatedDays(3)
    assertEquals(4, repo.simulatedDayOffset.value)
    assertEquals(1, repo.observeDueMurajaah().first().size)

    // Reset back to real date -> no longer due
    repo.resetSimulatedDate()
    assertEquals(0, repo.simulatedDayOffset.value)
    assertTrue(repo.observeDueMurajaah().first().isEmpty())
  }
}
