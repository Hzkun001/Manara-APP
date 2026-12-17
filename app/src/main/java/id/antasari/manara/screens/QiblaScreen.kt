package id.antasari.manara.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import id.antasari.manara.R
import id.antasari.manara.ui.theme.ManaraBorder
import id.antasari.manara.ui.theme.ManaraDarkGreen
import id.antasari.manara.ui.theme.ManaraEmerald
import id.antasari.manara.ui.theme.ManaraLime
import id.antasari.manara.ui.theme.ManaraMuted
import id.antasari.manara.ui.theme.ManaraSoftLime
import id.antasari.manara.ui.theme.ManaraSurfaceSubtle
import id.antasari.manara.ui.theme.TabularNumberStyle
import id.antasari.manara.utils.PrayerLocationUtils
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

const val KAABA_LAT = 21.422487
const val KAABA_LNG = 39.826206

@Composable
fun QiblaScreen() {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    var qiblaBearing by remember {
        mutableFloatStateOf(
            calculateQibla(PrayerLocationUtils.DEFAULT_LAT, PrayerLocationUtils.DEFAULT_LON).toFloat()
        )
    }
    var currentAzimuth by remember { mutableFloatStateOf(0f) }
    var locationInfo by remember { mutableStateOf("Menentukan lokasi...") }
    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val targetRotation = qiblaBearing - currentAzimuth
    var currentRotation by remember { mutableFloatStateOf(0f) }

    val diff = (targetRotation - currentRotation + 180) % 360 - 180
    val normalizedTarget = currentRotation + diff

    LaunchedEffect(normalizedTarget) {
        currentRotation = normalizedTarget
    }

    val animatedRotation by animateFloatAsState(
        targetValue = normalizedTarget,
        animationSpec = spring(
            stiffness = Spring.StiffnessLow,
            dampingRatio = Spring.DampingRatioLowBouncy
        ),
        label = "NeedleAnimation"
    )

    val angleDiff = abs(targetRotation % 360)
    val normalizedDiff = if (angleDiff > 180) 360 - angleDiff else angleDiff
    val isQiblaFound = normalizedDiff < 3.0 && qiblaBearing != 0f

    LaunchedEffect(isQiblaFound) {
        if (isQiblaFound) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    val lottieComposition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.anim_qibla_success))
    val lottieProgress by animateLottieCompositionAsState(
        composition = lottieComposition,
        iterations = LottieConstants.IterateForever
    )

    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    @SuppressLint("MissingPermission")
    fun refreshLocation() {
        if (hasLocationPermission) {
            locationInfo = "Memperbarui GPS..."
            fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                .addOnSuccessListener { loc ->
                    if (loc != null) {
                        qiblaBearing = calculateQibla(loc.latitude, loc.longitude).toFloat()
                        locationInfo = "Lokasi GPS akurat"
                    } else {
                        locationInfo = "Banjarmasin (lokasi default)"
                    }
                }
                .addOnFailureListener {
                    locationInfo = "Banjarmasin (lokasi default)"
                }
        } else {
            locationInfo = "Banjarmasin (izin lokasi belum aktif)"
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        hasLocationPermission = result.containsValue(true)
        refreshLocation()
    }

    LaunchedEffect(Unit) {
        if (!hasLocationPermission) {
            permissionLauncher.launch(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            )
        } else {
            refreshLocation()
        }
    }

    DisposableEffect(Unit) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magnetometer = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        val listener = object : SensorEventListener {
            var gravity: FloatArray? = null
            var geomagnetic: FloatArray? = null
            val alpha = 0.05f

            override fun onSensorChanged(event: SensorEvent?) {
                if (event == null) return
                if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
                    gravity = lowPass(event.values.clone(), gravity, alpha)
                }
                if (event.sensor.type == Sensor.TYPE_MAGNETIC_FIELD) {
                    geomagnetic = lowPass(event.values.clone(), geomagnetic, alpha)
                }

                if (gravity != null && geomagnetic != null) {
                    val r = FloatArray(9)
                    val i = FloatArray(9)
                    if (SensorManager.getRotationMatrix(r, i, gravity, geomagnetic)) {
                        val orientation = FloatArray(3)
                        SensorManager.getOrientation(r, orientation)
                        val azimuth = (Math.toDegrees(orientation[0].toDouble()).toFloat() + 360) % 360
                        currentAzimuth = azimuth
                    }
                }
            }

            override fun onAccuracyChanged(s: Sensor?, a: Int) {}
        }
        sensorManager.registerListener(listener, accelerometer, SensorManager.SENSOR_DELAY_GAME)
        sensorManager.registerListener(listener, magnetometer, SensorManager.SENSOR_DELAY_GAME)
        onDispose { sensorManager.unregisterListener(listener) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(top = 16.dp, bottom = 96.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(Modifier.fillMaxWidth()) {
                Text(
                    text = "Penunjuk Kiblat",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = ManaraDarkGreen,
                    modifier = Modifier.align(Alignment.Center)
                )
                IconButton(
                    onClick = { refreshLocation() },
                    modifier = Modifier.align(Alignment.CenterEnd)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Perbarui lokasi GPS",
                        tint = ManaraDarkGreen
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = if (isQiblaFound) ManaraSoftLime else ManaraSurfaceSubtle,
                border = androidx.compose.foundation.BorderStroke(1.dp, ManaraBorder)
            ) {
                Row(
                    Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = if (isQiblaFound) ManaraEmerald else ManaraMuted,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (isQiblaFound) "Tepat mengarah ke Kiblat" else locationInfo,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isQiblaFound) ManaraDarkGreen else ManaraMuted
                    )
                }
            }
        }

        Box(contentAlignment = Alignment.Center) {
            androidx.compose.animation.AnimatedVisibility(
                visible = isQiblaFound,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Box(
                    modifier = Modifier
                        .size(316.dp)
                        .shadow(elevation = 36.dp, spotColor = ManaraLime, shape = CircleShape)
                        .background(ManaraLime.copy(0.16f), CircleShape)
                )
            }

            Box(
                modifier = Modifier
                    .size(296.dp)
                    .background(
                        brush = Brush.radialGradient(colors = listOf(Color.White, ManaraSurfaceSubtle)),
                        shape = CircleShape
                    )
                    .border(1.dp, ManaraBorder, CircleShape)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val radius = size.minDimension / 2
                    val center = Offset(size.width / 2, size.height / 2)
                    for (i in 0 until 360 step 5) {
                        val angleRad = Math.toRadians(i.toDouble() - 90)
                        val isCardinal = i % 90 == 0
                        val lineLength = if (isCardinal) 20.dp.toPx() else 10.dp.toPx()
                        val color = if (isCardinal) ManaraDarkGreen.copy(0.35f) else ManaraMuted.copy(0.22f)
                        val strokeWidth = if (isCardinal) 3.dp.toPx() else 1.dp.toPx()

                        val startX = center.x + (radius - lineLength) * cos(angleRad).toFloat()
                        val startY = center.y + (radius - lineLength) * sin(angleRad).toFloat()
                        val endX = center.x + radius * cos(angleRad).toFloat()
                        val endY = center.y + radius * sin(angleRad).toFloat()

                        drawLine(
                            color = color,
                            start = Offset(startX, startY),
                            end = Offset(endX, endY),
                            strokeWidth = strokeWidth,
                            cap = StrokeCap.Round
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .size(296.dp)
                    .rotate(animatedRotation),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2, size.height / 2)
                    val topPoint = Offset(center.x, 30.dp.toPx())
                    val leftWing = Offset(center.x - 15.dp.toPx(), center.y)
                    val rightWing = Offset(center.x + 15.dp.toPx(), center.y)

                    val path = Path().apply {
                        moveTo(topPoint.x, topPoint.y)
                        lineTo(rightWing.x, rightWing.y)
                        lineTo(center.x, center.y - 10.dp.toPx())
                        lineTo(leftWing.x, leftWing.y)
                        close()
                    }

                    drawPath(path = path, color = if (isQiblaFound) ManaraEmerald else ManaraDarkGreen)
                    drawPath(
                        path = path,
                        color = if (isQiblaFound) ManaraLime.copy(0.55f) else ManaraDarkGreen.copy(0.18f),
                        style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 60.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Explore,
                        contentDescription = "Arah Ka'bah",
                        tint = if (isQiblaFound) ManaraEmerald else ManaraMuted,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(16.dp)
                    .background(ManaraDarkGreen, CircleShape)
                    .border(2.dp, Color.White, CircleShape)
            )

            androidx.compose.animation.AnimatedVisibility(
                visible = isQiblaFound,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                LottieAnimation(
                    composition = lottieComposition,
                    progress = { lottieProgress },
                    modifier = Modifier.size(200.dp)
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "${qiblaBearing.roundToInt()}°",
                style = TabularNumberStyle,
                fontSize = 56.sp,
                fontWeight = FontWeight.Light,
                color = ManaraDarkGreen,
                letterSpacing = (-1.5).sp
            )
            Text(
                text = "Sudut Kiblat dari Utara",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = ManaraMuted
            )
        }
    }
}

fun calculateQibla(lat: Double, lng: Double): Double {
    val phi1 = Math.toRadians(lat)
    val phi2 = Math.toRadians(KAABA_LAT)
    val dL = Math.toRadians(KAABA_LNG - lng)
    val y = sin(dL) * cos(phi2)
    val x = cos(phi1) * sin(phi2) - sin(phi1) * cos(phi2) * cos(dL)
    return (Math.toDegrees(atan2(y, x)) + 360) % 360
}

fun calculateQiblaDegrees(lat: Double, lng: Double): Int =
    calculateQibla(lat, lng).roundToInt()

fun lowPass(input: FloatArray, output: FloatArray?, alpha: Float): FloatArray {
    if (output == null) return input
    for (i in input.indices) output[i] = output[i] + alpha * (input[i] - output[i])
    return output
}
