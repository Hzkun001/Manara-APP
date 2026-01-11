package id.antasari.manara.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

// 1. Data Models (Sesuai respon JSON Aladhan)
data class AladhanResponse(
    val data: AladhanData
)

data class AladhanData(
    val timings: Timings,
    val date: DateInfo
)

data class DateInfo(
    val hijri: Hijri
)

data class Hijri(
    val day: String,
    val month: HijriMonth,
    val year: String
)

data class HijriMonth(
    val en: String // Nama bulan (e.g. Ramadan)
)

data class Timings(
    val Fajr: String,
    val Dhuhr: String,
    val Asr: String,
    val Maghrib: String,
    val Isha: String
    // Kita abaikan Sunset, Sunrise, Imsak untuk UI utama biar simpel
)

// 2. Retrofit Interface
interface AladhanApiService {
    @GET("v1/timings/{date}")
    suspend fun getTimings(
        @Path("date") date: String, // format: DD-MM-YYYY
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("method") method: Int = 20 // 20 = Kemenag RI
    ): AladhanResponse

    @GET("v1/timingsByCity")
    suspend fun getTimingsByCity(
        @Query("city") city: String,
        @Query("country") country: String,
        @Query("method") method: Int = 2 // Default method from example
    ): AladhanResponse
}

// 3. Singleton Instance
object RetrofitClient {
    private const val BASE_URL = "https://api.aladhan.com/"

    val api: AladhanApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AladhanApiService::class.java)
    }
}