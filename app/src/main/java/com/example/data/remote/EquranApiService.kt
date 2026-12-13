package com.example.data.remote

import com.example.data.model.EquranDetailResponse
import com.example.data.model.EquranListResponse
import retrofit2.http.GET
import retrofit2.http.Path

interface EquranApiService {
  @GET("api/v2/surat")
  suspend fun getAllSurahs(): EquranListResponse

  @GET("api/v2/surat/{nomor}")
  suspend fun getSurahDetail(@Path("nomor") nomor: Int): EquranDetailResponse
}
