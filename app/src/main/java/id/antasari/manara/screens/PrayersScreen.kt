package id.antasari.manara.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.rounded.Brightness5
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import id.antasari.manara.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

// --- Data Model ---
data class DailyPrayer(
    val name: String,
    val time: String,
    val icon: ImageVector,
    val isNotificationOn: Boolean = true
)

@Composable
fun PrayersScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // --- State ---
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var locationName by remember { mutableStateOf("Mencari lokasi...") }
    var hijriDateStr by remember { mutableStateOf("...") }
    var prayerList by remember { mutableStateOf<List<DailyPrayer>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var isError by remember { mutableStateOf(false) }

    // --- Generate Calendar Strip (15 Hari ke depan) ---
    val dateList = remember {
        (0..14).map { LocalDate.now().plusDays(it.toLong()) }
    }

    // --- Logic Fetch Data ---
    LaunchedEffect(selectedDate, context) {
        isLoading = true
        isError = false
        scope.launch(Dispatchers.IO) {
            val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)

            // 1. Cek Permission & Lokasi
            var lat = -3.3167 // Default Banjarmasin
            var lon = 114.5900
            var fetchedLocationName: String

            if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                try {
                    val location = withTimeoutOrNull(3000L) {
                        fusedLocationClient.lastLocation.result
                    }
                    if (location != null) {
                        lat = location.latitude
                        lon = location.longitude
                        fetchedLocationName = getPrayerLocationName(context, lat, lon)
                    } else {
                        fetchedLocationName = "Gagal dapat lokasi, pakai default."
                    }
                } catch (e: Exception) {
                    fetchedLocationName = "lokasi Saat Ini Indonesia"
                }
            } else {
                fetchedLocationName = "Izin lokasi tidak ada, pakai default."
            }

            withContext(Dispatchers.Main) {
                locationName = fetchedLocationName
            }

            // 2. Fetch API
            try {
                val dateStr = selectedDate.format(DateTimeFormatter.ofPattern("dd-MM-yyyy"))
                val response = RetrofitClient.api.getTimings(dateStr, lat, lon)

                val t = response.data.timings
                val h = response.data.date.hijri

                // Mapping Data
                val newList = listOf(
                    DailyPrayer("Subuh", t.Fajr.substring(0,5), Icons.Rounded.WbTwilight),
                    DailyPrayer("Dzuhur", t.Dhuhr.substring(0,5), Icons.Rounded.WbSunny),
                    DailyPrayer("Ashar", t.Asr.substring(0,5), Icons.Rounded.Brightness5),
                    DailyPrayer("Maghrib", t.Maghrib.substring(0,5), Icons.Rounded.WbTwilight),
                    DailyPrayer("Isya", t.Isha.substring(0,5), Icons.Rounded.DarkMode)
                )

                withContext(Dispatchers.Main) {
                    prayerList = newList
                    hijriDateStr = "${h.day} ${h.month.en} ${h.year}"
                    isLoading = false
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    isLoading = false
                    isError = true
                }
            }
        }
    }

    // --- UI Layout ---
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 48.dp)
    ) {
        // 1. Header
        Column(modifier = Modifier.padding(horizontal = 24.dp)) {
            Text(
                text = "Jadwal Sholat",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = ManaraDarkGreen
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.LocationOn, null, tint = ManaraDarkGreen.copy(0.6f), modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(locationName, fontSize = 14.sp, color = ManaraDarkGreen.copy(0.6f))
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 2. Date Info (Hijri & Masehi)
        Column(modifier = Modifier.padding(horizontal = 24.dp)) {
            Text(
                text = selectedDate.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale("id", "ID"))),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = ManaraDarkGreen
            )
            Text(
                text = hijriDateStr,
                fontSize = 14.sp,
                color = ManaraDarkGreen.copy(0.7f)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 3. Calendar Strip (Horizontal Scroll)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(dateList) { date ->
                DateCapsuleItem(
                    date = date,
                    isSelected = date == selectedDate,
                    onClick = { selectedDate = date }
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 4. Prayer List
        if (isLoading) {
            Box(Modifier.fillMaxWidth().weight(1f), Alignment.Center) {
                CircularProgressIndicator(color = ManaraDarkGreen)
            }
        } else if (isError) {
            Box(
                Modifier.fillMaxWidth().weight(1f).padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Gagal memuat jadwal sholat. Coba lagi nanti.",
                    color = ManaraDarkGreen.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f) // Mengisi sisa ruang agar scrollable
                    .padding(bottom = 100.dp)
            ) {
                items(prayerList) { prayer ->
                    PrayerDetailItem(prayer)
                }
            }
        }
    }
}

// --- Components ---

@Composable
fun DateCapsuleItem(date: LocalDate, isSelected: Boolean, onClick: () -> Unit) {
    val dayName = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale("id", "ID")).uppercase()
    val dayNumber = date.dayOfMonth.toString()

    Column(
        modifier = Modifier
            .width(60.dp)
            .height(85.dp)
            .clip(RoundedCornerShape(30.dp))
            .background(if (isSelected) ManaraDarkGreen else Color.White)
            .border(
                width = if (isSelected) 0.dp else 1.dp,
                color = if (isSelected) Color.Transparent else Color.Gray.copy(0.2f),
                shape = RoundedCornerShape(30.dp)
            )
            .clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = dayName,
            fontSize = 12.sp,
            color = if (isSelected) ManaraLime.copy(0.9f) else Color.Gray,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = dayNumber,
            fontSize = 20.sp,
            color = if (isSelected) Color.White else ManaraDarkGreen,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun PrayerDetailItem(prayer: DailyPrayer) {
    var isNotifOn by remember { mutableStateOf(prayer.isNotificationOn) }

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(if (isNotifOn) 4.dp else 0.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFF0F0F0)),
        modifier = Modifier.fillMaxWidth().height(80.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(ManaraDarkGreen.copy(0.05f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(prayer.icon, null, tint = ManaraDarkGreen, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.width(16.dp))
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
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = ManaraDarkGreen
                )
                Spacer(modifier = Modifier.width(16.dp))

                IconButton(
                    onClick = { isNotifOn = !isNotifOn },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = if (isNotifOn) Icons.Default.Notifications else Icons.Default.NotificationsOff,
                        contentDescription = "Toggle Notification",
                        tint = if (isNotifOn) ManaraLime else Color.Gray.copy(0.4f)
                    )
                }
            }
        }
    }
}

// --- PRIVATE HELPER ---
@Suppress("DEPRECATION")
private fun getPrayerLocationName(context: Context, lat: Double, lon: Double): String {
    return try {
        val geocoder = Geocoder(context, Locale.getDefault())
        val addresses = geocoder.getFromLocation(lat, lon, 1)
        if (!addresses.isNullOrEmpty()) {
            val city = addresses[0].locality
            val subAdmin = addresses[0].subAdminArea
            city ?: subAdmin ?: "Lokasi Terdeteksi"
        } else {
            "Lokasi Terdeteksi"
        }
    } catch (e: Exception) {
        "Lokasi Terdeteksi"
    }
}
