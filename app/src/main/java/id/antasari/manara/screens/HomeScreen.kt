package id.antasari.manara.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import com.airbnb.lottie.compose.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import id.antasari.manara.R
import id.antasari.manara.data.RetrofitClient
import id.antasari.manara.data.Timings
import id.antasari.manara.ui.theme.*
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.ui.draw.alpha

// --- Data Model ---
data class PrayerUIModel(
    val name: String,
    val time: String,
    val dateTime: LocalDateTime,
    val isPassed: Boolean = false,
    val isNext: Boolean = false
)

@Composable
fun HomeScreen(
    onNavigateToQibla: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToReadingLog: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // --- STATE ---
    var locationName by remember { mutableStateOf("Banjarmasin, Indonesia") }
    var hijriDateStr by remember { mutableStateOf("Loading...") }
    var hijriYearStr by remember { mutableStateOf("") }
    var prayerList by remember { mutableStateOf<List<PrayerUIModel>>(emptyList()) }
    var nextPrayer by remember { mutableStateOf<PrayerUIModel?>(null) }
    var countdownText by remember { mutableStateOf("--:--:--") }
    var isLoading by remember { mutableStateOf(true) }
    var isError by remember { mutableStateOf(false) }
    var tasbihCount by remember { mutableIntStateOf(0) }

    // --- LOCATION & PERMISSION ---
    var hasLocationPermission by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED)
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
        hasLocationPermission = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
    }

    LaunchedEffect(hasLocationPermission) {
        if (!hasLocationPermission) permissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))

        scope.launch(Dispatchers.IO) {
            val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
            var lat = -3.3167; var lon = 114.5900; var useDefaultCity = false

            if (hasLocationPermission) {
                val loc = withTimeoutOrNull(2000L) { try { fusedLocationClient.lastLocation.result } catch (e: Exception) { null } }
                if (loc != null) { lat = loc.latitude; lon = loc.longitude } else useDefaultCity = true
            } else useDefaultCity = true

            val cityName = getCityNameSafe(context, lat, lon)

            try {
                val resp = if (useDefaultCity) RetrofitClient.api.getTimingsByCity("Banjarmasin", "Indonesia", 2)
                else RetrofitClient.api.getTimings(LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy")), lat, lon)

                val timings = resp.data.timings
                val hijri = resp.data.date.hijri
                val prayers = processPrayerTimes(timings)

                withContext(Dispatchers.Main) {
                    locationName = cityName
                    hijriDateStr = hijri.day
                    hijriYearStr = "${hijri.month.en} ${hijri.year}H"
                    prayerList = prayers
                    isLoading = false
                    isError = false
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) { isLoading = false; isError = true; hijriDateStr = "14"; hijriYearStr = "Rajab 1446H" }
            }
        }
    }

    LaunchedEffect(prayerList) {
        while (true) {
            if (prayerList.isNotEmpty()) {
                val now = LocalDateTime.now()
                val upcoming = prayerList.firstOrNull { it.dateTime.isAfter(now) } ?: prayerList.firstOrNull()
                if (upcoming != null) {
                    nextPrayer = upcoming
                    prayerList = prayerList.map { it.copy(isPassed = it.dateTime.isBefore(now), isNext = it.name == upcoming.name) }
                    var target = upcoming.dateTime
                    if (target.isBefore(now)) target = target.plusDays(1)
                    val dur = Duration.between(now, target)
                    countdownText = String.format("-%02d:%02d:%02d", dur.toHours(), dur.toMinutes() % 60, dur.seconds % 60)
                }
            }
            delay(1000)
        }
    }

    // --- UI CONTENT ---
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
        contentPadding = PaddingValues(top = 58.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Header
        item { HeaderSection(locationName, onSettingsClick = onNavigateToSettings) }

        // 2. Hero Card (Jadwal Sholat Utama)
        item {
            if (isLoading) LoadingBox()
            else if (isError) ErrorHeroPrayerCard()
            else HeroPrayerCard(nextPrayer?.name ?: "Subuh", nextPrayer?.time ?: "04:42", countdownText)
        }

        // 3. Prayer Strip
        item { if (!isLoading && prayerList.isNotEmpty()) PrayerStripCard(prayerList) }

        // 4. ROW: Qibla & Hijri
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                // QIBLA CARD
                BentoGridItem(
                    modifier = Modifier.weight(1f).aspectRatio(0.9f),
                    bgColor = Color(0xFFE0F5C8), // Soft Lime Background
                    onClick = onNavigateToQibla
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        // 1. Decoration: Lottie Compass Animation
                        val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.anim_compass)) // Pastikan anim_compass.json ada di res/raw
                        val progress by animateLottieCompositionAsState(
                            composition = composition,
                            iterations = LottieConstants.IterateForever,
                            speed = 0.5f // Gerakan lambat agar elegan
                        )

                        LottieAnimation(
                            composition = composition,
                            progress = { progress },
                            modifier = Modifier
                                .align(Alignment.CenterEnd) // Posisi di tengah kanan
                                .size(160.dp) // Ukuran besar agar menonjol sebagai background
                                .offset(x = 60.dp) // Geser ke kanan agar hanya terlihat separuh (artistic crop)
                                .alpha(0.15f) // Transparan halus agar tidak menutupi teks
                        )

                        // 2. Content
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Top Right Icon
                            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.TopEnd) {
                                Icon(
                                    imageVector = Icons.Outlined.Explore,
                                    contentDescription = null,
                                    tint = ManaraDarkGreen.copy(0.8f),
                                    modifier = Modifier.size(24.dp)
                                )
                            }

                            // Bottom Text Info
                            Column {
                                Text(
                                    text = "Arah Kiblat",
                                    fontSize = 14.sp,
                                    color = ManaraDarkGreen.copy(0.7f),
                                    fontWeight = FontWeight.Medium
                                )
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = "294", // Data dummy, nanti bisa disambungkan ke sensor
                                        fontSize = 36.sp,
                                        fontWeight = FontWeight.Black,
                                        color = ManaraDarkGreen,
                                        letterSpacing = (-2).sp,
                                        lineHeight = 40.sp
                                    )
                                    Text(
                                        text = "°",
                                        fontSize = 36.sp,
                                        fontWeight = FontWeight.Light,
                                        color = ManaraDarkGreen,
                                        modifier = Modifier.padding(bottom = 4.dp)
                                    )
                                }
                                Text(
                                    text = "Makkah",
                                    fontSize = 12.sp,
                                    color = ManaraDarkGreen.copy(0.6f),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
                // DATE CARD
                BentoGridItem(
                    modifier = Modifier.weight(1f).aspectRatio(0.9f),
                    bgColor = ManaraWhite,
                    onClick = { }
                ) {
                    // Decoration: Crescent Moon (Canvas)
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val path = Path().apply {
                            moveTo(size.width, 0f)
                            cubicTo(size.width * 0.6f, size.height * 0.1f, size.width * 0.5f, size.height * 0.5f, size.width, size.height * 0.6f)
                        }
                        drawPath(path, color = ManaraLime.copy(0.2f))
                    }
                    Column(Modifier.fillMaxSize().padding(20.dp), Arrangement.SpaceBetween) {
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopStart) {
                            Icon(Icons.Outlined.DateRange, null, tint = ManaraDarkGreen.copy(0.5f), modifier = Modifier.size(24.dp))
                        }
                        Column {
                            Text(hijriDateStr, fontSize = 42.sp, fontWeight = FontWeight.Bold, color = ManaraDarkGreen, letterSpacing = (-2).sp)
                            Text(hijriYearStr, fontSize = 14.sp, color = ManaraDarkGreen.copy(0.7f), fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }

        // 5. ROW: Last Read & Tasbih
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                // READING LOG CARD
                BentoGridItem(
                    modifier = Modifier.weight(1.4f).height(160.dp),
                    bgColor = ManaraWhite,
                    onClick = onNavigateToReadingLog
                ) {
                    // Decoration: Abstract Pages (Canvas)
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(color = Color(0xFFF5F5F5), radius = size.height * 0.6f, center = Offset(size.width, size.height))
                    }

                    Column(Modifier.padding(20.dp).fillMaxSize(), Arrangement.SpaceBetween) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Bookmark, null, tint = ManaraLime, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Terakhir Dibaca", fontSize = 12.sp, color = Color.Gray)
                        }
                        Column {
                            Text("Al-Kahf", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = ManaraDarkGreen)
                            Text("Ayat 10", fontSize = 14.sp, color = Color.Gray)
                        }
                        Button(
                            onClick = onNavigateToReadingLog,
                            colors = ButtonDefaults.buttonColors(containerColor = ManaraDarkGreen),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Text("Lanjut", fontSize = 12.sp, color = Color.White)
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.Default.PlayArrow, null, modifier = Modifier.size(12.dp))
                        }
                    }
                }

                // TASBIH CARD
                BentoGridItem(modifier = Modifier.weight(1f).height(160.dp), bgColor = ManaraDarkGreen, onClick = { tasbihCount++ }) {
                    // Decoration: Beads Circle (Canvas)
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val centerX = size.width
                        val centerY = size.height
                        val radius = size.width * 0.6f
                        val beadsCount = 12
                        for (i in 0 until beadsCount) {
                            val angle = (2 * Math.PI / beadsCount) * i
                            val x = centerX + radius * cos(angle).toFloat()
                            val y = centerY + radius * sin(angle).toFloat()
                            drawCircle(color = ManaraLime.copy(0.1f), radius = 6f, center = Offset(x, y))
                        }
                    }
                    Column(
                        Modifier.padding(16.dp).fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Icon(Icons.Rounded.Fingerprint, null, tint = ManaraLime.copy(0.8f))
                        Text(
                            text = "$tasbihCount",
                            fontSize = 48.sp,
                            fontWeight = FontWeight.Light,
                            color = ManaraLime,
                            textAlign = TextAlign.Center
                        )
                        Text("Ketuk", fontSize = 11.sp, color = Color.White.copy(0.5f))
                    }
                }
            }
        }

        // 6. Quote Card
        item {
            BentoGridItem(Modifier.fillMaxWidth(), ManaraWhite, {}) {
                // Decoration: Watermark
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(color = Color(0xFFFAFAFA), radius = size.height * 0.8f, center = Offset(size.width * 0.9f, size.height * 0.5f))
                }
                Row(Modifier.padding(24.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Hadits Hari Ini", fontSize = 11.sp, color = ManaraLime, fontWeight = FontWeight.Bold,
                            modifier = Modifier.background(ManaraDarkGreen, RoundedCornerShape(4.dp)).padding(horizontal=8.dp, vertical=4.dp))
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "\"Barangsiapa yang menempuh jalan untuk menuntut ilmu, Allah akan mudahkan baginya jalan menuju Surga.\"",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = ManaraDarkGreen,
                            lineHeight = 22.sp
                        )
                        Spacer(Modifier.height(8.dp))
                        Text("HR. Muslim", fontSize = 12.sp, color = Color.Gray, fontStyle = FontStyle.Italic)
                    }
                }
            }
        }

        // 7. Infaq Banner
        item {
            BentoGridItem(Modifier.fillMaxWidth(), Color(0xFFFFF8E1), {}) {
                // Decoration: Stripes
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawLine(color = Color(0xFFFFB300).copy(0.1f), start = Offset(size.width-50f, 0f), end = Offset(size.width, 50f), strokeWidth = 20f)
                    drawLine(color = Color(0xFFFFB300).copy(0.1f), start = Offset(size.width-90f, 0f), end = Offset(size.width, 90f), strokeWidth = 20f)
                }
                Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(40.dp).background(Color(0xFFFFB300), CircleShape), Alignment.Center) {
                        Icon(Icons.Default.Favorite, null, tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Infaq Masjid", fontWeight = FontWeight.Bold, color = Color(0xFF5D4037), fontSize = 16.sp)
                        Text("Bantu pembangunan menara baru", fontSize = 12.sp, color = Color(0xFF5D4037).copy(0.7f))
                    }
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = Color(0xFF5D4037).copy(0.5f))
                }
            }
        }

        // 8. Bottom Menu
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                SmallMenuItem(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.Mosque,
                    title = "Masjid\nTerdekat",
                    color = ManaraWhite,
                    onClick = onNavigateToQibla // Navigate to Qibla
                )
                SmallMenuItem(
                    modifier = Modifier.weight(1f),
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    title = "Wawasan\nIslami",
                    color = ManaraWhite,
                    onClick = {}
                )
            }
        }
    }
}

// --- HELPER COMPOSABLES ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BentoGridItem(modifier: Modifier = Modifier, bgColor: Color, onClick: () -> Unit, content: @Composable BoxScope.() -> Unit) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = if (bgColor == ManaraWhite) androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFF0F0F0)) else null
    ) {
        Box(Modifier.fillMaxSize()) { content() }
    }
}

@Composable
fun SmallMenuItem(modifier: Modifier = Modifier, icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, color: Color, onClick: () -> Unit) {
    BentoGridItem(
        modifier = modifier.height(100.dp),
        bgColor = color,
        onClick = onClick
    ) {
        // Decoration: Corner
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(color = ManaraDarkGreen.copy(0.03f), radius = size.height * 0.4f, center = Offset(size.width, 0f))
        }
        Row(
            Modifier.fillMaxSize().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            Box(Modifier.size(44.dp).background(ManaraLime.copy(0.2f), CircleShape), Alignment.Center) {
                Icon(icon, null, tint = ManaraDarkGreen)
            }
            Spacer(Modifier.width(12.dp))
            Text(title, fontWeight = FontWeight.Bold, color = ManaraDarkGreen, fontSize = 14.sp, lineHeight = 18.sp)
        }
    }
}

@Composable
fun LoadingBox() {
    Box(
        Modifier.fillMaxWidth().height(220.dp)
            .background(ManaraDarkGreen.copy(0.1f), RoundedCornerShape(32.dp)),
        contentAlignment = Alignment.Center
    ) { CircularProgressIndicator(color = ManaraDarkGreen) }
}

// --- UTILS ---
fun getCityNameSafe(context: Context, lat: Double, lon: Double): String {
    return try {
        val geocoder = Geocoder(context, Locale.getDefault())
        @Suppress("DEPRECATION")
        val addresses = geocoder.getFromLocation(lat, lon, 1)
        if (!addresses.isNullOrEmpty()) {
            val city = addresses[0].subAdminArea ?: addresses[0].locality ?: "Banjarmasin"
            val country = addresses[0].countryName ?: "Indonesia"
            "$city, $country"
        } else "Banjarmasin, Indonesia"
    } catch (e: Exception) { "Banjarmasin, Indonesia" }
}

fun processPrayerTimes(timings: Timings): List<PrayerUIModel> {
    val todayDate = LocalDate.now()
    val formatter = DateTimeFormatter.ofPattern("HH:mm")
    fun create(name: String, timeStr: String) = try {
        val clean = if(timeStr.length>=5) timeStr.substring(0,5) else timeStr
        PrayerUIModel(name, clean, LocalDateTime.of(todayDate, LocalTime.parse(clean, formatter)))
    } catch(e:Exception) { PrayerUIModel(name, timeStr, LocalDateTime.now()) }
    return listOf(create("Subuh", timings.Fajr), create("Dzuhur", timings.Dhuhr), create("Ashar", timings.Asr), create("Maghrib", timings.Maghrib), create("Isya", timings.Isha))
}

@Composable
fun HeaderSection(currentLocation: String, onSettingsClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(shape = RoundedCornerShape(50), color = ManaraWhite, border = androidx.compose.foundation.BorderStroke(1.dp, Color.Gray.copy(0.1f))) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.LocationOn, null, tint = ManaraDarkGreen, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text(currentLocation, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = ManaraDarkGreen)
            }
        }
        Surface(
            shape = CircleShape,
            color = ManaraWhite,
            modifier = Modifier.size(44.dp),
            onClick = onSettingsClick,
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.Gray.copy(0.1f))
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Outlined.Settings, null, tint = ManaraDarkGreen, modifier = Modifier.size(22.dp))
            }
        }
    }
}

@Composable
fun HeroPrayerCard(prayerName: String, prayerTime: String, countdown: String) {
    Card(
        modifier = Modifier.fillMaxWidth().height(220.dp),
        shape = RoundedCornerShape(36.dp),
        colors = CardDefaults.cardColors(containerColor = ManaraDarkGreen)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // IMAGE (Kembali menggunakan R.drawable.hero_bg)
            Image(
                painter = painterResource(id = R.drawable.hero_bg),
                contentDescription = null,
                modifier = Modifier.matchParentSize(),
                contentScale = ContentScale.Crop,
                alpha = 0.2f
            )
            Box(
                Modifier.fillMaxSize().background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, ManaraDarkGreen.copy(alpha = 0.8f)),
                        startY = 400f
                    )
                )
            )
            Column(Modifier.padding(28.dp).fillMaxSize(), Arrangement.SpaceBetween) {
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Surface(color = Color.White.copy(0.15f), shape = RoundedCornerShape(50)) {
                        Row(Modifier.padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AccessTime, null, tint = ManaraLime, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Next Prayer", color = ManaraLime, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                    Icon(Icons.AutoMirrored.Outlined.VolumeUp, null, tint = ManaraLime.copy(0.8f))
                }
                Column {
                    Text(prayerName, fontSize = 42.sp, fontWeight = FontWeight.Bold, color = Color.White, letterSpacing = (-1).sp)
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(prayerTime, fontSize = 56.sp, fontWeight = FontWeight.Light, color = ManaraLime, letterSpacing = (-2).sp)
                        Spacer(Modifier.width(16.dp))
                        Text(countdown, fontSize = 16.sp, color = Color.White.copy(0.8f), modifier = Modifier.padding(bottom = 10.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun ErrorHeroPrayerCard() {
    Card(
        modifier = Modifier.fillMaxWidth().height(220.dp),
        shape = RoundedCornerShape(36.dp),
        colors = CardDefaults.cardColors(containerColor = ManaraDarkGreen)
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxSize().padding(horizontal = 28.dp)
            ) {
                Text("Gagal memuat", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text("Cek Koneksi GPS", fontSize = 14.sp, color = Color.White.copy(0.8f))
            }
        }
    }
}

@Composable
fun PrayerStripCard(prayers: List<PrayerUIModel>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(containerColor = ManaraWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFF0F0F0))
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 24.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            prayers.forEach { p ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(p.name, fontSize = 12.sp, color = if(p.isNext) ManaraDarkGreen else Color(0xFFAAAAAA), fontWeight = FontWeight.Medium)
                    Spacer(Modifier.height(8.dp))
                    if(p.isNext) Box(Modifier.size(6.dp).background(ManaraDarkGreen, CircleShape))
                    else Box(Modifier.size(6.dp).background(Color(0xFFEEEEEE), CircleShape))
                    Spacer(Modifier.height(8.dp))
                    Text(p.time, fontSize = 14.sp, color = if(p.isNext) ManaraDarkGreen else Color(0xFF888888), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}