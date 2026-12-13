package com.example.data.repository

import com.example.data.model.AyatItem
import com.example.data.model.SurahDetail
import com.example.data.model.SurahSummary
import com.example.data.remote.EquranApiService
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

class QuranRepository(
  private val apiService: EquranApiService = createDefaultApiService()
) {
  private var cachedJuz30List: List<SurahSummary>? = null
  private val cachedSurahDetails = mutableMapOf<Int, SurahDetail>()

  suspend fun getJuz30Surahs(forceRefresh: Boolean = false): Result<List<SurahSummary>> =
    withContext(Dispatchers.IO) {
      if (!forceRefresh) {
        cachedJuz30List?.let { return@withContext Result.success(it) }
      }
      try {
        val response = apiService.getAllSurahs()
        if (response.code != 200 || response.data == null) {
          return@withContext Result.failure(
            IllegalStateException("Gagal memuat daftar surah dari EQuran.id.")
          )
        }
        val juz30 =
          response.data
            .filter { it.nomor in JUZ_30_MIN_SURAH..JUZ_30_MAX_SURAH }
            .sortedByDescending { it.nomor }
            .map { dto ->
              SurahSummary(
                nomor = dto.nomor,
                namaArab = dto.nama,
                namaLatin = dto.namaLatin,
                jumlahAyat = dto.jumlahAyat,
                tempatTurun = dto.tempatTurun,
                arti = dto.arti,
              )
            }
        if (juz30.isEmpty()) {
          return@withContext Result.failure(
            IllegalStateException("Data surah Juz 30 tidak ditemukan.")
          )
        }
        cachedJuz30List = juz30
        Result.success(juz30)
      } catch (e: IOException) {
        Result.failure(
          IOException("Tidak ada koneksi internet. Periksa jaringan lalu coba lagi.", e)
        )
      } catch (e: HttpException) {
        Result.failure(
          IllegalStateException("Server EQuran.id sedang bermasalah (${e.code()}).", e)
        )
      } catch (e: Exception) {
        Result.failure(
          IllegalStateException("Terjadi kesalahan saat memuat daftar surah.", e)
        )
      }
    }

  suspend fun getSurahDetail(
    nomor: Int,
    forceRefresh: Boolean = false,
  ): Result<SurahDetail> =
    withContext(Dispatchers.IO) {
      if (nomor !in JUZ_30_MIN_SURAH..JUZ_30_MAX_SURAH) {
        return@withContext Result.failure(
          IllegalArgumentException("Surah nomor $nomor bukan bagian dari Juz 30.")
        )
      }
      if (!forceRefresh) {
        cachedSurahDetails[nomor]?.let { return@withContext Result.success(it) }
      }
      try {
        val response = apiService.getSurahDetail(nomor)
        val data = response.data
        if (response.code != 200 || data == null || data.ayat.isNullOrEmpty()) {
          return@withContext Result.failure(
            IllegalStateException("Data ayat surah tidak lengkap dari EQuran.id.")
          )
        }
        val detail =
          SurahDetail(
            nomor = data.nomor,
            namaArab = data.nama,
            namaLatin = data.namaLatin,
            jumlahAyat = data.jumlahAyat,
            tempatTurun = data.tempatTurun,
            arti = data.arti,
            ayat =
              data.ayat
                .sortedBy { it.nomorAyat }
                .map { ayatDto ->
                  AyatItem(
                    nomorAyat = ayatDto.nomorAyat,
                    teksArab = ayatDto.teksArab,
                    teksLatin = ayatDto.teksLatin,
                    teksIndonesia = ayatDto.teksIndonesia,
                    audioUrl05 = ayatDto.audio?.get("05").orEmpty(),
                  )
                },
          )
        cachedSurahDetails[nomor] = detail
        Result.success(detail)
      } catch (e: IOException) {
        Result.failure(
          IOException("Tidak dapat memuat ayat. Periksa koneksi internet lalu coba lagi.", e)
        )
      } catch (e: HttpException) {
        Result.failure(
          IllegalStateException("Gagal mengambil ayat dari EQuran.id (${e.code()}).", e)
        )
      } catch (e: Exception) {
        Result.failure(
          IllegalStateException("Terjadi kesalahan saat memuat ayat surah.", e)
        )
      }
    }

  companion object {
    const val JUZ_30_MIN_SURAH = 78
    const val JUZ_30_MAX_SURAH = 114
    private const val BASE_URL = "https://equran.id/"

    @Volatile private var instance: QuranRepository? = null

    fun getInstance(): QuranRepository =
      instance ?: synchronized(this) { instance ?: QuranRepository().also { instance = it } }

    private fun createDefaultApiService(): EquranApiService {
      val okHttpClient =
        OkHttpClient.Builder()
          .connectTimeout(15, TimeUnit.SECONDS)
          .readTimeout(20, TimeUnit.SECONDS)
          .build()
      val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
      return Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(EquranApiService::class.java)
    }
  }
}
