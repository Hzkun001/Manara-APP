package id.antasari.manara.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.google.android.gms.location.LocationServices
import id.antasari.manara.R
import id.antasari.manara.data.RetrofitClient
import id.antasari.manara.data.Timings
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
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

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
    val haptic = LocalHapticFeedback.current

    var locationName by remember { mutableStateOf(PrayerLocationUtils.DEFAULT_CITY_COUNTRY) }
    var hijriDateStr by remember { mutableStateOf("...") }
    var hijriYearStr by remember { mutableStateOf("Memuat kalender...") }
    var prayerList by remember { mutableStateOf<List<PrayerUIModel>>(emptyList()) }
    var nextPrayer by remember { mutableStateOf<PrayerUIModel?>(null) }
    var countdownText by remember { mutableStateOf("--:--:--") }
    var qiblaDegrees by remember {
        mutableIntStateOf(
            calculateQiblaDegrees(PrayerLocationUtils.DEFAULT_LAT, PrayerLocationUtils.DEFAULT_LON)
        )
    }
    var isLoading by remember { mutableStateOf(true) }
    var isError by remember { mutableStateOf(false) }
    var retryTrigger by remember { mutableIntStateOf(0) }
    var tasbihCount by rememberSaveable { mutableIntStateOf(0) }

    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        hasLocationPermission = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
    }

    LaunchedEffect(hasLocationPermission, retryTrigger) {
        isLoading = true
        isError = false
        if (!hasLocationPermission && retryTrigger == 0) {
            permissionLauncher.launch(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            )
        }

        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
        var lat = PrayerLocationUtils.DEFAULT_LAT
        var lon = PrayerLocationUtils.DEFAULT_LON
        var useDefaultCity = false

        if (hasLocationPermission) {
            val loc = withContext(Dispatchers.IO) {
                withTimeoutOrNull(2000L) {
                    try {
                        fusedLocationClient.lastLocation.await()
                    } catch (_: Exception) {
                        null
                    }
                }
            }
            if (loc != null) {
                lat = loc.latitude
                lon = loc.longitude
            } else {
                useDefaultCity = true
            }
        } else {
            useDefaultCity = true
        }

        qiblaDegrees = calculateQiblaDegrees(lat, lon)
        val cityName = PrayerLocationUtils.resolveLocationLabel(
            context = context,
            lat = lat,
            lon = lon,
            includeCountry = true,
            fallback = PrayerLocationUtils.DEFAULT_CITY_COUNTRY
        )

        try {
            val resp = withContext(Dispatchers.IO) {
                if (useDefaultCity) {
                    RetrofitClient.api.getTimingsByCity(
                        PrayerLocationUtils.DEFAULT_CITY,
                        PrayerLocationUtils.DEFAULT_COUNTRY,
                        2
                    )
                } else {
                    RetrofitClient.api.getTimings(
                        PrayerLocationUtils.formatAladhanDate(LocalDate.now()),
                        lat,
                        lon
                    )
                }
            }

            val timings = resp.data.timings
            val hijri = resp.data.date.hijri
            val prayers = processPrayerTimes(timings)

            locationName = cityName
            hijriDateStr = hijri.day
            hijriYearStr = "${hijri.month.en} ${hijri.year} H"
            prayerList = prayers
            isLoading = false
            isError = false
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            isLoading = false
            isError = true
            hijriDateStr = "--"
            hijriYearStr = "Kalender Hijriah"
        }
    }

    LaunchedEffect(prayerList.isNotEmpty()) {
        while (true) {
            if (prayerList.isNotEmpty()) {
                val now = LocalDateTime.now()
                val upcoming = prayerList.firstOrNull { it.dateTime.isAfter(now) } ?: prayerList.firstOrNull()
                if (upcoming != null) {
                    nextPrayer = upcoming
                    val updatedList = prayerList.map {
                        it.copy(isPassed = it.dateTime.isBefore(now), isNext = it.name == upcoming.name)
                    }
                    if (updatedList != prayerList) {
                        prayerList = updatedList
                    }
                    var target = upcoming.dateTime
                    if (target.isBefore(now)) target = target.plusDays(1)
                    val dur = Duration.between(now, target)
                    countdownText = String.format(
                        Locale.ROOT,
                        "-%02d:%02d:%02d",
                        dur.toHours(),
                        dur.toMinutes() % 60,
                        dur.seconds % 60
                    )
                }
            }
            delay(1000)
        }
    }

    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = topInset + 16.dp, bottom = bottomInset + 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { HeaderSection(locationName, onSettingsClick = onNavigateToSettings) }

        item {
            if (isLoading) {
                LoadingBox()
            } else if (isError) {
                ErrorHeroPrayerCard(onRetry = { retryTrigger++ })
            } else {
                HeroPrayerCard(
                    prayerName = nextPrayer?.name ?: "Subuh",
                    prayerTime = nextPrayer?.time ?: "04:42",
                    countdown = countdownText
                )
            }
        }

        item {
            if (!isLoading && prayerList.isNotEmpty()) {
                PrayerStripCard(prayerList)
            }
        }

        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                BentoGridItem(
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(0.92f),
                    bgColor = ManaraSoftLime,
                    onClick = onNavigateToQibla
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        val composition by rememberLottieComposition(
                            LottieCompositionSpec.RawRes(R.raw.anim_compass)
                        )
                        val progress by animateLottieCompositionAsState(
                            composition = composition,
                            iterations = LottieConstants.IterateForever,
                            speed = 0.5f
                        )

                        LottieAnimation(
                            composition = composition,
                            progress = { progress },
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .size(156.dp)
                                .offset(x = 56.dp)
                                .alpha(0.16f)
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.TopEnd) {
                                Icon(
                                    imageVector = Icons.Outlined.Explore,
                                    contentDescription = "Buka penunjuk Kiblat",
                                    tint = ManaraDarkGreen,
                                    modifier = Modifier.size(24.dp)
                                )
                            }

                            Column {
                                Text(
                                    text = "Arah Kiblat",
                                    fontSize = 13.sp,
                                    color = ManaraMuted,
                                    fontWeight = FontWeight.Medium
                                )
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = "$qiblaDegrees",
                                        style = TabularNumberStyle,
                                        fontSize = 36.sp,
                                        fontWeight = FontWeight.Black,
                                        color = ManaraDarkGreen,
                                        letterSpacing = (-1.5).sp,
                                        lineHeight = 40.sp
                                    )
                                    Text(
                                        text = "°",
                                        fontSize = 32.sp,
                                        fontWeight = FontWeight.Light,
                                        color = ManaraDarkGreen,
                                        modifier = Modifier.padding(bottom = 4.dp)
                                    )
                                }
                                Text(
                                    text = "Makkah",
                                    fontSize = 12.sp,
                                    color = ManaraEmerald,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                BentoGridItem(
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(0.92f),
                    bgColor = ManaraWhite,
                    onClick = null
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val path = Path().apply {
                            moveTo(size.width, 0f)
                            cubicTo(
                                size.width * 0.6f,
                                size.height * 0.1f,
                                size.width * 0.5f,
                                size.height * 0.5f,
                                size.width,
                                size.height * 0.6f
                            )
                        }
                        drawPath(path, color = ManaraLime.copy(0.28f))
                    }
                    Column(
                        Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        Arrangement.SpaceBetween
                    ) {
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopStart) {
                            Icon(
                                Icons.Outlined.DateRange,
                                contentDescription = null,
                                tint = ManaraEmerald,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column {
                            Text(
                                text = hijriDateStr,
                                style = TabularNumberStyle,
                                fontSize = 40.sp,
                                fontWeight = FontWeight.Bold,
                                color = ManaraDarkGreen,
                                letterSpacing = (-1.5).sp
                            )
                            Text(
                                text = hijriYearStr,
                                fontSize = 13.sp,
                                color = ManaraMuted,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                BentoGridItem(
                    modifier = Modifier
                        .weight(1.35f)
                        .heightIn(min = 168.dp),
                    bgColor = ManaraWhite,
                    onClick = onNavigateToReadingLog
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            color = ManaraSurfaceSubtle,
                            radius = size.height * 0.6f,
                            center = Offset(size.width, size.height)
                        )
                    }

                    Column(
                        Modifier
                            .padding(20.dp)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.Bookmark,
                                contentDescription = null,
                                tint = ManaraEmerald,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Terakhir Dibaca", fontSize = 12.sp, color = ManaraMuted, fontWeight = FontWeight.Medium)
                        }
                        Column {
                            Text("Al-Kahf", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = ManaraDarkGreen)
                            Text("Ayat 10", fontSize = 14.sp, color = ManaraMuted)
                        }
                        Button(
                            onClick = onNavigateToReadingLog,
                            colors = ButtonDefaults.buttonColors(containerColor = ManaraDarkGreen),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            modifier = Modifier.heightIn(min = 38.dp)
                        ) {
                            Text("Catat & Lanjut", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(14.dp))
                        }
                    }
                }

                BentoGridItem(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 168.dp),
                    bgColor = ManaraDarkGreen,
                    onClick = {
                        tasbihCount++
                        val feedback = if (tasbihCount % 33 == 0) {
                            HapticFeedbackType.LongPress
                        } else {
                            HapticFeedbackType.TextHandleMove
                        }
                        haptic.performHapticFeedback(feedback)
                    }
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val centerX = size.width
                        val centerY = size.height
                        val radius = size.width * 0.6f
                        val beadsCount = 12
                        for (i in 0 until beadsCount) {
                            val angle = (2 * Math.PI / beadsCount) * i
                            val x = centerX + radius * cos(angle).toFloat()
                            val y = centerY + radius * sin(angle).toFloat()
                            drawCircle(color = ManaraLime.copy(0.12f), radius = 6f, center = Offset(x, y))
                        }
                    }
                    Column(
                        Modifier
                            .padding(16.dp)
                            .fillMaxWidth()
                            .heightIn(min = 136.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (tasbihCount > 0) Arrangement.SpaceBetween else Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Rounded.Fingerprint,
                                contentDescription = "Tambah hitungan tasbih",
                                tint = ManaraLime
                            )
                            if (tasbihCount > 0) {
                                Text(
                                    text = "Reset",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ManaraLime,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { tasbihCount = 0 }
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "$tasbihCount",
                            style = TabularNumberStyle,
                            fontSize = 44.sp,
                            fontWeight = FontWeight.Light,
                            color = ManaraLime,
                            textAlign = TextAlign.Center
                        )
                        Text("Ketuk dzikir", fontSize = 11.sp, color = Color.White.copy(0.7f))
                    }
                }
            }
        }

        item {
            BentoGridItem(Modifier.fillMaxWidth(), ManaraWhite, onClick = null) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = ManaraSurfaceSubtle,
                        radius = size.height * 0.8f,
                        center = Offset(size.width * 0.9f, size.height * 0.5f)
                    )
                }
                Row(Modifier.padding(22.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = "Hadits Hari Ini",
                            fontSize = 11.sp,
                            color = ManaraLime,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .background(ManaraDarkGreen, RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "\"Barangsiapa yang menempuh jalan untuk menuntut ilmu, Allah akan mudahkan baginya jalan menuju Surga.\"",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = ManaraDarkGreen,
                            lineHeight = 22.sp
                        )
                        Spacer(Modifier.height(8.dp))
                        Text("HR. Muslim", fontSize = 12.sp, color = ManaraMuted, fontStyle = FontStyle.Italic)
                    }
                }
            }
        }

        item {
            BentoGridItem(Modifier.fillMaxWidth(), Color(0xFFFFFBEB), onClick = null) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawLine(
                        color = Color(0xFFD97706).copy(0.1f),
                        start = Offset(size.width - 50f, 0f),
                        end = Offset(size.width, 50f),
                        strokeWidth = 20f
                    )
                    drawLine(
                        color = Color(0xFFD97706).copy(0.1f),
                        start = Offset(size.width - 90f, 0f),
                        end = Offset(size.width, 90f),
                        strokeWidth = 20f
                    )
                }
                Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(42.dp)
                            .background(Color(0xFFD97706), CircleShape),
                        Alignment.Center
                    ) {
                        Icon(Icons.Default.Favorite, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Infaq Masjid", fontWeight = FontWeight.Bold, color = Color(0xFF451A03), fontSize = 16.sp)
                        Text("Bantu pembangunan menara baru", fontSize = 12.sp, color = Color(0xFF78350F))
                    }
                }
            }
        }

        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SmallMenuItem(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.Mosque,
                    title = "Arah\nMasjid",
                    color = ManaraWhite,
                    onClick = onNavigateToQibla
                )
                SmallMenuItem(
                    modifier = Modifier.weight(1f),
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    title = "Jurnal\nMengaji",
                    color = ManaraWhite,
                    onClick = onNavigateToReadingLog
                )
            }
        }
    }
}

@Composable
fun BentoGridItem(
    modifier: Modifier = Modifier,
    bgColor: Color,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(28.dp)
    val colors = CardDefaults.cardColors(containerColor = bgColor)
    val elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    val border = if (bgColor == ManaraWhite) BorderStroke(1.dp, ManaraBorder) else null

    if (onClick != null) {
        Card(
            onClick = onClick,
            modifier = modifier,
            shape = shape,
            colors = colors,
            elevation = elevation,
            border = border
        ) {
            Box(Modifier.fillMaxSize(), content = content)
        }
    } else {
        Card(
            modifier = modifier,
            shape = shape,
            colors = colors,
            elevation = elevation,
            border = border
        ) {
            Box(Modifier.fillMaxSize(), content = content)
        }
    }
}

@Composable
fun SmallMenuItem(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    title: String,
    color: Color,
    onClick: (() -> Unit)? = null
) {
    BentoGridItem(
        modifier = modifier.heightIn(min = 96.dp),
        bgColor = color,
        onClick = onClick
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = ManaraDarkGreen.copy(0.03f),
                radius = size.height * 0.4f,
                center = Offset(size.width, 0f)
            )
        }
        Row(
            Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            Box(
                Modifier
                    .size(44.dp)
                    .background(ManaraSoftLime, CircleShape),
                Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = ManaraDarkGreen)
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                color = ManaraDarkGreen,
                fontSize = 14.sp,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
fun LoadingBox() {
    Box(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 216.dp)
            .background(ManaraDarkGreen.copy(0.08f), RoundedCornerShape(32.dp)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = ManaraDarkGreen)
            Spacer(Modifier.height(12.dp))
            Text("Memuat jadwal sholat...", fontSize = 13.sp, color = ManaraMuted, fontWeight = FontWeight.Medium)
        }
    }
}

fun sanitizePrayerTime(raw: String): String =
    PrayerLocationUtils.sanitizePrayerTime(raw)

fun processPrayerTimes(timings: Timings): List<PrayerUIModel> {
    val todayDate = LocalDate.now()
    val formatter = DateTimeFormatter.ofPattern("HH:mm")
    fun create(name: String, timeStr: String): PrayerUIModel {
        val clean = sanitizePrayerTime(timeStr)
        return try {
            PrayerUIModel(name, clean, LocalDateTime.of(todayDate, LocalTime.parse(clean, formatter)))
        } catch (_: Exception) {
            PrayerUIModel(name, clean.ifEmpty { timeStr }, LocalDateTime.now())
        }
    }
    return listOf(
        create("Subuh", timings.Fajr),
        create("Dzuhur", timings.Dhuhr),
        create("Ashar", timings.Asr),
        create("Maghrib", timings.Maghrib),
        create("Isya", timings.Isha)
    )
}

@Composable
fun HeaderSection(currentLocation: String, onSettingsClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = ManaraWhite,
            border = BorderStroke(1.dp, ManaraBorder)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.LocationOn, contentDescription = null, tint = ManaraEmerald, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text(currentLocation, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = ManaraDarkGreen)
            }
        }
        Surface(
            shape = CircleShape,
            color = ManaraWhite,
            modifier = Modifier.size(48.dp),
            onClick = onSettingsClick,
            border = BorderStroke(1.dp, ManaraBorder)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    Icons.Outlined.Settings,
                    contentDescription = "Pengaturan alarm sholat",
                    tint = ManaraDarkGreen,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
fun HeroPrayerCard(prayerName: String, prayerTime: String, countdown: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 216.dp),
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(containerColor = ManaraDarkGreen)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 216.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.hero_bg),
                contentDescription = null,
                modifier = Modifier.matchParentSize(),
                contentScale = ContentScale.Crop,
                alpha = 0.45f
            )
            Box(
                Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, ManaraDarkGreen.copy(alpha = 0.85f)),
                            startY = 320f
                        )
                    )
            )
            Column(
                Modifier
                    .padding(24.dp)
                    .fillMaxWidth()
                    .heightIn(min = 168.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Surface(color = Color.White.copy(0.16f), shape = RoundedCornerShape(50)) {
                        Row(
                            Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.AccessTime, contentDescription = null, tint = ManaraLime, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Sholat Berikutnya", color = ManaraLime, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Icon(Icons.AutoMirrored.Outlined.VolumeUp, contentDescription = null, tint = ManaraLime.copy(0.85f))
                }
                Spacer(Modifier.height(16.dp))
                Column {
                    Text(
                        text = prayerName,
                        fontSize = 38.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        letterSpacing = (-0.5).sp
                    )
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = prayerTime,
                            style = TabularNumberStyle,
                            fontSize = 52.sp,
                            fontWeight = FontWeight.Light,
                            color = ManaraLime,
                            letterSpacing = (-1.5).sp
                        )
                        Spacer(Modifier.width(14.dp))
                        Text(
                            text = countdown,
                            style = TabularNumberStyle,
                            fontSize = 15.sp,
                            color = Color.White.copy(0.85f),
                            modifier = Modifier.padding(bottom = 10.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ErrorHeroPrayerCard(onRetry: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 216.dp),
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(containerColor = ManaraDarkGreen)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 216.dp)
                .padding(horizontal = 24.dp, vertical = 24.dp)
        ) {
            Text("Jadwal belum dapat dimuat", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Periksa koneksi internet Anda lalu coba kembali.",
                fontSize = 13.sp,
                color = Color.White.copy(0.8f),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(16.dp))
            FilledTonalButton(
                onClick = onRetry,
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = ManaraLime,
                    contentColor = ManaraDarkGreen
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text("Muat Ulang", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }
    }
}

@Composable
fun PrayerStripCard(prayers: List<PrayerUIModel>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = ManaraWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, ManaraBorder)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 20.dp),
            Arrangement.SpaceBetween,
            Alignment.CenterVertically
        ) {
            prayers.forEach { p ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = p.name,
                        fontSize = 12.sp,
                        color = if (p.isNext) ManaraDarkGreen else ManaraMuted,
                        fontWeight = if (p.isNext) FontWeight.Bold else FontWeight.Medium
                    )
                    Spacer(Modifier.height(8.dp))
                    Box(
                        Modifier
                            .size(6.dp)
                            .background(
                                if (p.isNext) ManaraEmerald else ManaraBorder,
                                CircleShape
                            )
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = p.time,
                        style = TabularNumberStyle,
                        fontSize = 14.sp,
                        color = if (p.isNext) ManaraDarkGreen else ManaraMuted,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
