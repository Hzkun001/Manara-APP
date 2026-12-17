package id.antasari.manara.utils

import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.os.Build
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.coroutines.resume
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext

object PrayerLocationUtils {
    const val DEFAULT_LAT = -3.3167
    const val DEFAULT_LON = 114.5900
    const val DEFAULT_CITY = "Banjarmasin"
    const val DEFAULT_COUNTRY = "Indonesia"
    const val DEFAULT_CITY_COUNTRY = "$DEFAULT_CITY, $DEFAULT_COUNTRY"

    private val aladhanDateFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("dd-MM-yyyy")

    fun formatAladhanDate(date: LocalDate): String =
        date.format(aladhanDateFormatter)

    fun sanitizePrayerTime(raw: String): String =
        raw.trim().substringBefore(' ').take(5)

    suspend fun resolveLocationLabel(
        context: Context,
        lat: Double,
        lon: Double,
        includeCountry: Boolean,
        fallback: String
    ): String = withContext(Dispatchers.IO) {
        try {
            val geocoder = Geocoder(context, Locale.getDefault())
            val address = fetchFirstAddress(geocoder, lat, lon) ?: return@withContext fallback
            if (includeCountry) {
                val city = address.subAdminArea ?: address.locality ?: DEFAULT_CITY
                val country = address.countryName ?: DEFAULT_COUNTRY
                "$city, $country"
            } else {
                address.locality ?: address.subAdminArea ?: fallback
            }
        } catch (_: Exception) {
            fallback
        }
    }

    private suspend fun fetchFirstAddress(
        geocoder: Geocoder,
        lat: Double,
        lon: Double
    ): Address? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return suspendCancellableCoroutine { continuation ->
                geocoder.getFromLocation(lat, lon, 1, object : Geocoder.GeocodeListener {
                    override fun onGeocode(addresses: MutableList<Address>) {
                        if (continuation.isActive) {
                            continuation.resume(addresses.firstOrNull())
                        }
                    }

                    override fun onError(errorMessage: String?) {
                        if (continuation.isActive) {
                            continuation.resume(null)
                        }
                    }
                })
            }
        }
        @Suppress("DEPRECATION")
        return geocoder.getFromLocation(lat, lon, 1)?.firstOrNull()
    }
}
