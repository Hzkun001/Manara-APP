package id.antasari.manara.screens

import android.content.Context
import android.media.MediaPlayer
import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.antasari.manara.R
import id.antasari.manara.ui.theme.*

@Composable
fun AlarmSetupScreen(
    onBack: () -> Unit = {},
    prayerName: String = "Maghrib",
    prayerTime: String = "18:05"
) {
    val context = LocalContext.current

    // --- States ---
    var volumeLevel by remember { mutableFloatStateOf(0.8f) }
    var selectedSound by remember { mutableStateOf("Makkah") }
    var iqamahMinutes by remember { mutableIntStateOf(10) }

    // Toggles
    var isNotifEnabled by remember { mutableStateOf(true) }
    var isAutoSilent by remember { mutableStateOf(false) }
    var isPlayDoa by remember { mutableStateOf(true) }
    var isPreAlarm by remember { mutableStateOf(false) }

    // --- Audio Logic ---
    var isPreviewPlaying by remember { mutableStateOf(false) }
    val mediaPlayer = remember { MediaPlayer() }

    // Fungsi untuk memutar sample suara
    fun togglePreview() {
        if (isPreviewPlaying) {
            if (mediaPlayer.isPlaying) mediaPlayer.stop()
            mediaPlayer.reset()
            isPreviewPlaying = false
        } else {
            try {
                mediaPlayer.reset()
                // Mapping nama suara ke Resource ID
                // Pastikan file mp3 dengan nama ini ada di res/raw/
                // Jika belum ada, gunakan R.raw.adzan_audio sebagai fallback
                val resId = when(selectedSound) {
                    "Makkah" -> R.raw.adzan_audio // Ganti R.raw.azan_makkah jika ada
                    "Madinah" -> R.raw.adzan_audio // Ganti R.raw.azan_madinah
                    "Indo" -> R.raw.adzan_audio    // Ganti R.raw.azan_indo
                    "Beep" -> R.raw.adzan_audio    // Ganti R.raw.beep_sound
                    else -> R.raw.adzan_audio
                }

                val descriptor = context.resources.openRawResourceFd(resId)
                if (descriptor != null) {
                    mediaPlayer.setDataSource(descriptor.fileDescriptor, descriptor.startOffset, descriptor.length)
                    descriptor.close()
                    mediaPlayer.prepare()
                    mediaPlayer.setVolume(volumeLevel, volumeLevel) // Set volume awal
                    mediaPlayer.start()
                    isPreviewPlaying = true

                    mediaPlayer.setOnCompletionListener {
                        isPreviewPlaying = false
                        mediaPlayer.reset()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                isPreviewPlaying = false
            }
        }
    }

    // Update volume real-time saat slider digeser
    LaunchedEffect(volumeLevel) {
        if (mediaPlayer.isPlaying) {
            mediaPlayer.setVolume(volumeLevel, volumeLevel)
        }
    }

    // Cleanup saat keluar layar
    DisposableEffect(Unit) {
        onDispose {
            if (mediaPlayer.isPlaying) mediaPlayer.stop()
            mediaPlayer.release()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ManaraDarkGreen)
    ) {
        // --- 1. Header Section ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 48.dp, start = 20.dp, end = 20.dp, bottom = 28.dp)
        ) {
            // Back Button
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .background(Color.White.copy(0.1f), CircleShape)
                    .size(44.dp)
            ) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }

            // Title
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Pengaturan $prayerName",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp,
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = prayerTime,
                    color = ManaraLime,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp
                )
            }
        }

        // --- 2. Main Content Panel ---
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp))
                .background(ManaraWhite)
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {

            // Master Switch
            MasterControlCard(
                isChecked = isNotifEnabled,
                onCheckedChange = { isNotifEnabled = it }
            )

            AnimatedVisibility(
                visible = isNotifEnabled,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column {
                    Spacer(modifier = Modifier.height(24.dp))

                    // --- AUDIO SECTION ---
                    SectionHeader("Audio & Suara")
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F9FA)),
                        elevation = CardDefaults.cardElevation(0.dp),
                        modifier = Modifier.fillMaxWidth().border(1.dp, Color.Black.copy(0.05f), RoundedCornerShape(24.dp))
                    ) {
                        Column(Modifier.padding(20.dp)) {
                            // Sound Selection
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                SoundOption("Makkah", Icons.Rounded.Mosque, selectedSound == "Makkah") {
                                    selectedSound = "Makkah"
                                    // Reset preview jika ganti suara
                                    if(isPreviewPlaying) togglePreview()
                                }
                                SoundOption("Madinah", Icons.Rounded.Place, selectedSound == "Madinah") {
                                    selectedSound = "Madinah"
                                    if(isPreviewPlaying) togglePreview()
                                }
                                SoundOption("Indo", Icons.Rounded.Mic, selectedSound == "Indo") {
                                    selectedSound = "Indo"
                                    if(isPreviewPlaying) togglePreview()
                                }
                                SoundOption("Beep", Icons.Rounded.Notifications, selectedSound == "Beep") {
                                    selectedSound = "Beep"
                                    if(isPreviewPlaying) togglePreview()
                                }
                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            // Volume & Test Button Row
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                // Volume Icon
                                Icon(
                                    if (volumeLevel == 0f) Icons.Rounded.VolumeMute else Icons.Rounded.VolumeDown,
                                    null,
                                    tint = Color.Gray,
                                    modifier = Modifier.size(20.dp)
                                )

                                // Slider
                                Slider(
                                    value = volumeLevel,
                                    onValueChange = { volumeLevel = it },
                                    modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
                                    colors = SliderDefaults.colors(
                                        thumbColor = ManaraDarkGreen,
                                        activeTrackColor = ManaraDarkGreen,
                                        inactiveTrackColor = Color.Gray.copy(0.2f)
                                    )
                                )

                                // Play/Stop Test Button
                                FilledTonalButton(
                                    onClick = { togglePreview() },
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = if(isPreviewPlaying) ManaraLime else ManaraDarkGreen.copy(0.1f),
                                        contentColor = ManaraDarkGreen
                                    ),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    modifier = Modifier.height(36.dp)
                                ) {
                                    Icon(
                                        imageVector = if(isPreviewPlaying) Icons.Default.Stop else Icons.Default.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if(isPreviewPlaying) "Stop" else "Tes",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // --- SMART FEATURES ---
                    SectionHeader("Fitur Pintar")
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            SmartToggleItem(
                                icon = Icons.Rounded.DoNotDisturbOn,
                                title = "Auto Silent",
                                subtitle = "Heningkan HP selama 15 menit",
                                isChecked = isAutoSilent,
                                onToggle = { isAutoSilent = it },
                                showDivider = true
                            )
                            SmartToggleItem(
                                icon = Icons.Rounded.QueueMusic,
                                title = "Doa Setelah Adzan",
                                subtitle = "Putar doa otomatis",
                                isChecked = isPlayDoa,
                                onToggle = { isPlayDoa = it },
                                showDivider = true
                            )
                            SmartToggleItem(
                                icon = Icons.Rounded.AvTimer,
                                title = "Ingatkan Sebelumnya",
                                subtitle = "Notifikasi 10 menit sebelum",
                                isChecked = isPreAlarm,
                                onToggle = { isPreAlarm = it },
                                showDivider = false
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // --- IQAMAH ---
                    SectionHeader("Jeda Iqamah")
                    Text(
                        "Waktu tunggu (countdown) sebelum sholat dimulai.",
                        fontSize = 13.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        listOf(5, 10, 15, 20).forEach { mins ->
                            IqamahChip(
                                label = "$mins Menit",
                                isSelected = iqamahMinutes == mins,
                                onClick = { iqamahMinutes = mins },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(60.dp))
        }
    }
}

// --- Component Library ---

@Composable
fun SectionHeader(title: String) {
    Text(
        text = title,
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        color = ManaraDarkGreen.copy(0.8f),
        modifier = Modifier.padding(bottom = 12.dp, start = 4.dp).fillMaxWidth(),
        letterSpacing = 1.sp
    )
}

@Composable
fun MasterControlCard(isChecked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val backgroundColor = if (isChecked) ManaraDarkGreen else Color(0xFFF1F5F9)
    val contentColor = if (isChecked) Color.White else ManaraDarkGreen

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        elevation = CardDefaults.cardElevation(if (isChecked) 8.dp else 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!isChecked) }
            .border(if (isChecked) 0.dp else 1.dp, Color.Gray.copy(0.2f), RoundedCornerShape(24.dp))
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        if (isChecked) Color.White.copy(0.15f) else Color.White,
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (isChecked) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsOff,
                    null,
                    tint = if (isChecked) ManaraLime else Color.Gray
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isChecked) "Alarm Aktif" else "Alarm Mati",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = contentColor
                )
                Text(
                    text = if (isChecked) "Suara adzan & notifikasi menyala" else "Ketuk untuk mengaktifkan",
                    fontSize = 12.sp,
                    color = contentColor.copy(0.7f)
                )
            }
            Switch(
                checked = isChecked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = ManaraDarkGreen,
                    checkedTrackColor = ManaraLime,
                    uncheckedThumbColor = Color.White,
                    uncheckedTrackColor = Color.Gray.copy(0.3f)
                )
            )
        }
    }
}

@Composable
fun SoundOption(label: String, icon: ImageVector, isSelected: Boolean, onClick: () -> Unit) {
    val scale by animateFloatAsState(if (isSelected) 1.05f else 1f)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .scale(scale)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .shadow(if (isSelected) 10.dp else 0.dp, CircleShape, spotColor = ManaraDarkGreen.copy(0.2f))
                .background(if (isSelected) ManaraDarkGreen else Color.White, CircleShape)
                .border(
                    width = if (isSelected) 0.dp else 1.dp,
                    color = Color.Gray.copy(0.2f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isSelected) ManaraLime else Color.Gray
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) ManaraDarkGreen else Color.Gray
        )
    }
}

@Composable
fun SmartToggleItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    isChecked: Boolean,
    onToggle: (Boolean) -> Unit,
    showDivider: Boolean
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onToggle(!isChecked) }
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = ManaraDarkGreen.copy(0.7f))
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.SemiBold, color = ManaraDarkGreen, fontSize = 15.sp)
                Text(subtitle, fontSize = 11.sp, color = Color.Gray)
            }
            Switch(
                checked = isChecked,
                onCheckedChange = onToggle,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = ManaraWhite,
                    checkedTrackColor = ManaraLime,
                    uncheckedThumbColor = Color.White,
                    uncheckedTrackColor = Color.Gray.copy(0.3f)
                ),
                modifier = Modifier.scale(0.8f)
            )
        }
        if (showDivider) {
            Divider(color = Color.Gray.copy(0.08f), modifier = Modifier.padding(start = 56.dp))
        }
    }
}

@Composable
fun IqamahChip(label: String, isSelected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .height(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) ManaraDarkGreen else Color(0xFFF1F5F9))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (isSelected) ManaraLime else Color.Gray
        )
    }
}

fun Modifier.scale(scale: Float): Modifier = this.graphicsLayer(scaleX = scale, scaleY = scale)