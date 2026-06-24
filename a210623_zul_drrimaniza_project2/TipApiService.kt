package com.example.a210623_zul_drrimaniza_project2

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

// ── Response model from adviceslip.com ──────────────────
// API returns: { "slip": { "id": 123, "advice": "Some advice text" } }
data class AdviceResponse(
    val slip: AdviceSlip
)

data class AdviceSlip(
    val id: Int,
    val advice: String
)

// ── Retrofit interface ───────────────────────────────────
interface TipApiService {
    @GET("advice")
    suspend fun getRandomAdvice(): AdviceResponse

    companion object {
        private const val BASE_URL = "https://api.adviceslip.com/"

        fun create(): TipApiService {
            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(TipApiService::class.java)
        }
    }
}
