package id.antasari.manara

import id.antasari.manara.data.Timings
import id.antasari.manara.screens.calculateQibla
import id.antasari.manara.screens.calculateQiblaDegrees
import id.antasari.manara.screens.formatAyahRange
import id.antasari.manara.screens.processPrayerTimes
import id.antasari.manara.screens.sanitizePrayerTime
import id.antasari.manara.utils.PrayerLocationUtils
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ManaraCompatibilityTest {

    @Test
    fun sanitizePrayerTime_stripsTimezoneSuffixAndHandlesShortInputSafely() {
        assertEquals("04:42", sanitizePrayerTime("04:42 (WITA)"))
        assertEquals("12:15", sanitizePrayerTime(" 12:15 "))
        assertEquals("4:05", sanitizePrayerTime("4:05"))
        assertEquals("", sanitizePrayerTime(""))
    }

    @Test
    fun formatAladhanDate_formatsLocalDateAsDdMmYyyy() {
        val date = LocalDate.of(2026, 12, 17)
        assertEquals("17-12-2026", PrayerLocationUtils.formatAladhanDate(date))
        assertEquals(-3.3167, PrayerLocationUtils.DEFAULT_LAT, 0.0001)
        assertEquals(114.5900, PrayerLocationUtils.DEFAULT_LON, 0.0001)
    }

    @Test
    fun processPrayerTimes_parsesFiveDailyPrayersWithTimezoneSuffix() {
        val timings = Timings(
            Fajr = "04:58 (WITA)",
            Dhuhr = "12:25 (WITA)",
            Asr = "15:48 (WITA)",
            Maghrib = "18:33 (WITA)",
            Isha = "19:46 (WITA)"
        )
        val result = processPrayerTimes(timings)
        assertEquals(5, result.size)
        assertEquals("Subuh", result[0].name)
        assertEquals("04:58", result[0].time)
        assertEquals("Isya", result[4].name)
        assertEquals("19:46", result[4].time)
    }

    @Test
    fun calculateQibla_returnsExpectedBearingAndRoundedDegreesForBanjarmasin() {
        val bearing = calculateQibla(PrayerLocationUtils.DEFAULT_LAT, PrayerLocationUtils.DEFAULT_LON)
        assertEquals(292.866, bearing, 0.01)
        assertEquals(293, calculateQiblaDegrees(PrayerLocationUtils.DEFAULT_LAT, PrayerLocationUtils.DEFAULT_LON))
    }

    @Test
    fun formatAyahRange_validatesAndFormatsSingleOrRangeAyahs() {
        assertNull(formatAyahRange("", "10"))
        assertNull(formatAyahRange("0", "10"))
        assertEquals("Ayat 10", formatAyahRange("10", ""))
        assertEquals("Ayat 10", formatAyahRange("10", "10"))
        assertEquals("Ayat 1-15", formatAyahRange("1", "15"))
    }
}
