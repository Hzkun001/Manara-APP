package id.antasari.manara.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.rounded.Brightness5
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import id.antasari.manara.data.RetrofitClient
import id.antasari.manara.ui.theme.ManaraBorder
import id.antasari.manara.ui.theme.ManaraDarkGreen
import id.antasari.manara.ui.theme.ManaraEmerald
import id.antasari.manara.ui.theme.ManaraLime
import id.antasari.manara.ui.theme.ManaraMuted
import id.antasari.manara.ui.theme.ManaraSoftLime
import id.antasari.manara.ui.theme.ManaraSurfaceSubtle
import id.antasari.manara.ui.theme.ManaraWhite
import id.antasari.manara.ui.theme.TabularNumberStyle
import id.antasari.manara.utils.PrayerLocationUtils
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

data class DailyPrayer(
    val name: String,
    val time: String,
    val icon: ImageVector,
    val isNotificationOn: Boolean = true
)

@Composable
fun PrayersScreen() {
    val context = LocalContext.current
    val indonesianLocale = remember { Locale.forLanguageTag("id-ID") }

    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var locationName by remember { mutableStateOf("Menentukan lokasi...") }
    var hijriDateStr by remember { mutableStateOf("...") }
    var prayerList by remember { mutableStateOf<List<DailyPrayer>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var isError by remember { mutableStateOf(false) }
    var retryTrigger by remember { mutableIntStateOf(0) }

    val dateList = remember {
        (0..14).map { LocalDate.now().plusDays(it.toLong()) }
    }

    LaunchedEffect(selectedDate, retryTrigger) {
        isLoading = true
        isError = false
        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)

        var lat = PrayerLocationUtils.DEFAULT_LAT
        var lon = PrayerLocationUtils.DEFAULT_LON

        val fetchedLocationName: String = if (
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED
        ) {
            try {
                val location = withContext(Dispatchers.IO) {
                    withTimeoutOrNull(3000L) {
                        fusedLocationClient.lastLocation.await()
                    }
                }
                if (location != null) {
                    lat = location.latitude
                    lon = location.longitude
                    PrayerLocationUtils.resolveLocationLabel(
                        context = context,
                        lat = lat,
                        lon = lon,
                        includeCountry = false,
                        fallback = "Lokasi saat ini"
                    )
                } else {
                    "Banjarmasin (lokasi default)"
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                "Lokasi saat ini"
            }
        } else {
            "Banjarmasin (izin lokasi belum aktif)"
        }

        locationName = fetchedLocationName

        try {
            val dateStr = PrayerLocationUtils.formatAladhanDate(selectedDate)
            val response = withContext(Dispatchers.IO) {
                RetrofitClient.api.getTimings(dateStr, lat, lon)
            }

            val t = response.data.timings
            val h = response.data.date.hijri

            prayerList = listOf(
                DailyPrayer("Subuh", sanitizePrayerTime(t.Fajr), Icons.Rounded.WbTwilight),
                DailyPrayer("Dzuhur", sanitizePrayerTime(t.Dhuhr), Icons.Rounded.WbSunny),
                DailyPrayer("Ashar", sanitizePrayerTime(t.Asr), Icons.Rounded.Brightness5),
                DailyPrayer("Maghrib", sanitizePrayerTime(t.Maghrib), Icons.Rounded.WbTwilight),
                DailyPrayer("Isya", sanitizePrayerTime(t.Isha), Icons.Rounded.DarkMode)
            )
            hijriDateStr = "${h.day} ${h.month.en} ${h.year} H"
            isLoading = false
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            isLoading = false
            isError = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(top = 16.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Text(
                text = "Jadwal Sholat",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = ManaraDarkGreen
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = ManaraEmerald, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(locationName, fontSize = 13.sp, color = ManaraMuted, fontWeight = FontWeight.Medium)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Text(
                text = selectedDate.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", indonesianLocale)),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = ManaraDarkGreen
            )
            Text(
                text = hijriDateStr,
                fontSize = 13.sp,
                color = ManaraMuted
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(dateList) { date ->
                DateCapsuleItem(
                    date = date,
                    locale = indonesianLocale,
                    isSelected = date == selectedDate,
                    onClick = { selectedDate = date }
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (isLoading) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .weight(1f),
                Alignment.Center
            ) {
                CircularProgressIndicator(color = ManaraDarkGreen)
            }
        } else if (isError) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Jadwal sholat belum dapat dimuat.",
                    color = ManaraDarkGreen,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Periksa koneksi internet Anda lalu muat ulang.",
                    color = ManaraMuted,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(16.dp))
                FilledTonalButton(
                    onClick = { retryTrigger++ },
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = ManaraDarkGreen,
                        contentColor = ManaraWhite
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Muat Ulang", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                items(prayerList) { prayer ->
                    PrayerDetailItem(prayer)
                }
            }
        }
    }
}

@Composable
fun DateCapsuleItem(
    date: LocalDate,
    locale: Locale,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val dayName = date.dayOfWeek.getDisplayName(TextStyle.SHORT, locale).uppercase(locale)
    val dayNumber = date.dayOfMonth.toString()

    Column(
        modifier = Modifier
            .width(58.dp)
            .height(84.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(if (isSelected) ManaraDarkGreen else ManaraWhite)
            .border(
                width = if (isSelected) 0.dp else 1.dp,
                color = if (isSelected) Color.Transparent else ManaraBorder,
                shape = RoundedCornerShape(28.dp)
            )
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = dayName,
            fontSize = 11.sp,
            color = if (isSelected) ManaraLime else ManaraMuted,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = dayNumber,
            style = TabularNumberStyle,
            fontSize = 19.sp,
            color = if (isSelected) ManaraWhite else ManaraDarkGreen,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun PrayerDetailItem(prayer: DailyPrayer) {
    var isNotifOn by remember { mutableStateOf(prayer.isNotificationOn) }

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = ManaraWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, ManaraBorder),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 76.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(ManaraSurfaceSubtle, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(prayer.icon, contentDescription = null, tint = ManaraDarkGreen, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.width(14.dp))
                Text(
                    text = prayer.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ManaraDarkGreen
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = prayer.time,
                    style = TabularNumberStyle,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = ManaraDarkGreen
                )
                Spacer(modifier = Modifier.width(12.dp))

                IconButton(
                    onClick = { isNotifOn = !isNotifOn },
                    modifier = Modifier
                        .size(38.dp)
                        .background(
                            if (isNotifOn) ManaraSoftLime else ManaraSurfaceSubtle,
                            CircleShape
                        )
                ) {
                    Icon(
                        imageVector = if (isNotifOn) Icons.Default.Notifications else Icons.Default.NotificationsOff,
                        contentDescription = if (isNotifOn) {
                            "Matikan pengingat ${prayer.name}"
                        } else {
                            "Aktifkan pengingat ${prayer.name}"
                        },
                        tint = if (isNotifOn) ManaraEmerald else ManaraMuted.copy(alpha = 0.6f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
