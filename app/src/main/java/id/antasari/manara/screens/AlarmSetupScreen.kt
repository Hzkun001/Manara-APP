package id.antasari.manara.screens

import android.media.MediaPlayer
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.automirrored.rounded.VolumeMute
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.rounded.AvTimer
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.antasari.manara.R
import id.antasari.manara.ui.theme.ManaraBorder
import id.antasari.manara.ui.theme.ManaraDarkGreen
import id.antasari.manara.ui.theme.ManaraLime
import id.antasari.manara.ui.theme.ManaraMuted
import id.antasari.manara.ui.theme.ManaraSurfaceSubtle
import id.antasari.manara.ui.theme.ManaraWhite
import id.antasari.manara.ui.theme.TabularNumberStyle

@Composable
fun AlarmSetupScreen(
    onBack: () -> Unit = {},
    prayerName: String = "Maghrib",
    prayerTime: String = "18:05"
) {
    val context = LocalContext.current

    var volumeLevel by rememberSaveable { mutableFloatStateOf(0.8f) }
    var selectedSound by rememberSaveable { mutableStateOf("Makkah") }
    var iqamahMinutes by rememberSaveable { mutableIntStateOf(10) }

    var isNotifEnabled by rememberSaveable { mutableStateOf(true) }
    var isAutoSilent by rememberSaveable { mutableStateOf(false) }
    var isPlayDoa by rememberSaveable { mutableStateOf(true) }
    var isPreAlarm by rememberSaveable { mutableStateOf(false) }

    var isPreviewPlaying by remember { mutableStateOf(false) }
    val mediaPlayer = remember { MediaPlayer() }

    fun togglePreview() {
        if (isPreviewPlaying) {
            if (mediaPlayer.isPlaying) mediaPlayer.stop()
            mediaPlayer.reset()
            isPreviewPlaying = false
        } else {
            try {
                mediaPlayer.reset()
                val resId = R.raw.adzan_audio
                val descriptor = context.resources.openRawResourceFd(resId)
                if (descriptor != null) {
                    mediaPlayer.setDataSource(descriptor.fileDescriptor, descriptor.startOffset, descriptor.length)
                    descriptor.close()
                    mediaPlayer.prepare()
                    mediaPlayer.setVolume(volumeLevel, volumeLevel)
                    mediaPlayer.start()
                    isPreviewPlaying = true

                    mediaPlayer.setOnCompletionListener {
                        isPreviewPlaying = false
                        mediaPlayer.reset()
                    }
                }
            } catch (_: Exception) {
                isPreviewPlaying = false
            }
        }
    }

    LaunchedEffect(volumeLevel) {
        if (mediaPlayer.isPlaying) {
            mediaPlayer.setVolume(volumeLevel, volumeLevel)
        }
    }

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
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(top = 16.dp, start = 20.dp, end = 20.dp, bottom = 24.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .background(Color.White.copy(0.12f), CircleShape)
                    .size(44.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali ke beranda", tint = Color.White)
            }

            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Pengaturan $prayerName",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp
                )
                Text(
                    text = prayerTime,
                    style = TabularNumberStyle,
                    color = ManaraLime,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                .background(ManaraWhite)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp)
                .navigationBarsPadding()
        ) {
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

                    SectionHeader("Audio & Suara")
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = ManaraSurfaceSubtle),
                        elevation = CardDefaults.cardElevation(0.dp),
                        border = BorderStroke(1.dp, ManaraBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(20.dp)) {
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                SoundOption("Makkah", Icons.Rounded.Mosque, selectedSound == "Makkah") {
                                    selectedSound = "Makkah"
                                    if (isPreviewPlaying) togglePreview()
                                }
                                SoundOption("Madinah", Icons.Rounded.Place, selectedSound == "Madinah") {
                                    selectedSound = "Madinah"
                                    if (isPreviewPlaying) togglePreview()
                                }
                                SoundOption("Nusantara", Icons.Rounded.Mic, selectedSound == "Nusantara") {
                                    selectedSound = "Nusantara"
                                    if (isPreviewPlaying) togglePreview()
                                }
                                SoundOption("Nada", Icons.Rounded.Notifications, selectedSound == "Nada") {
                                    selectedSound = "Nada"
                                    if (isPreviewPlaying) togglePreview()
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (volumeLevel == 0f) {
                                        Icons.AutoMirrored.Rounded.VolumeMute
                                    } else {
                                        Icons.AutoMirrored.Rounded.VolumeDown
                                    },
                                    contentDescription = "Volume adzan",
                                    tint = ManaraMuted,
                                    modifier = Modifier.size(20.dp)
                                )

                                Slider(
                                    value = volumeLevel,
                                    onValueChange = { volumeLevel = it },
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 12.dp),
                                    colors = SliderDefaults.colors(
                                        thumbColor = ManaraDarkGreen,
                                        activeTrackColor = ManaraDarkGreen,
                                        inactiveTrackColor = ManaraBorder
                                    )
                                )

                                FilledTonalButton(
                                    onClick = { togglePreview() },
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = if (isPreviewPlaying) ManaraLime else ManaraDarkGreen.copy(0.1f),
                                        contentColor = ManaraDarkGreen
                                    ),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.height(38.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isPreviewPlaying) Icons.Default.Stop else Icons.Default.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isPreviewPlaying) "Berhenti" else "Uji Suara",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    SectionHeader("Fitur Pintar")
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = ManaraWhite),
                        elevation = CardDefaults.cardElevation(0.dp),
                        border = BorderStroke(1.dp, ManaraBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            SmartToggleItem(
                                icon = Icons.Rounded.DoNotDisturbOn,
                                title = "Mode Hening Otomatis",
                                subtitle = "Heningkan ponsel selama 15 menit saat sholat",
                                isChecked = isAutoSilent,
                                onToggle = { isAutoSilent = it },
                                showDivider = true
                            )
                            SmartToggleItem(
                                icon = Icons.AutoMirrored.Rounded.QueueMusic,
                                title = "Doa Setelah Adzan",
                                subtitle = "Putar doa sesudah adzan selesai",
                                isChecked = isPlayDoa,
                                onToggle = { isPlayDoa = it },
                                showDivider = true
                            )
                            SmartToggleItem(
                                icon = Icons.Rounded.AvTimer,
                                title = "Pengingat Pra-Adzan",
                                subtitle = "Beri notifikasi 10 menit sebelum masuk waktu",
                                isChecked = isPreAlarm,
                                onToggle = { isPreAlarm = it },
                                showDivider = false
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    SectionHeader("Jeda Iqamah")
                    Text(
                        text = "Hitung mundur waktu tunggu sebelum sholat berjamaah dimulai.",
                        fontSize = 13.sp,
                        color = ManaraMuted,
                        modifier = Modifier.padding(bottom = 14.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf(5, 10, 15, 20).forEach { mins ->
                            IqamahChip(
                                label = "$mins mnt",
                                isSelected = iqamahMinutes == mins,
                                onClick = { iqamahMinutes = mins },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun SectionHeader(title: String) {
    Text(
        text = title,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        color = ManaraDarkGreen,
        modifier = Modifier
            .padding(bottom = 10.dp, start = 4.dp)
            .fillMaxWidth(),
        letterSpacing = 0.5.sp
    )
}

@Composable
fun MasterControlCard(isChecked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val backgroundColor = if (isChecked) ManaraDarkGreen else ManaraSurfaceSubtle
    val contentColor = if (isChecked) Color.White else ManaraDarkGreen

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        elevation = CardDefaults.cardElevation(0.dp),
        border = if (isChecked) null else BorderStroke(1.dp, ManaraBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable { onCheckedChange(!isChecked) }
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        if (isChecked) Color.White.copy(0.15f) else ManaraWhite,
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isChecked) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsOff,
                    contentDescription = null,
                    tint = if (isChecked) ManaraLime else ManaraMuted
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isChecked) "Alarm Adzan Aktif" else "Alarm Adzan Nonaktif",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = contentColor
                )
                Text(
                    text = if (isChecked) "Suara adzan & pengingat menyala" else "Ketuk untuk menyalakan pengingat",
                    fontSize = 12.sp,
                    color = if (isChecked) Color.White.copy(0.78f) else ManaraMuted
                )
            }
            Switch(
                checked = isChecked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = ManaraDarkGreen,
                    checkedTrackColor = ManaraLime,
                    uncheckedThumbColor = Color.White,
                    uncheckedTrackColor = ManaraBorder
                )
            )
        }
    }
}

@Composable
fun SoundOption(label: String, icon: ImageVector, isSelected: Boolean, onClick: () -> Unit) {
    val scaleFactor by animateFloatAsState(if (isSelected) 1.05f else 1f, label = "SoundScale")

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .scale(scaleFactor)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .shadow(if (isSelected) 8.dp else 0.dp, CircleShape, spotColor = ManaraDarkGreen.copy(0.2f))
                .background(if (isSelected) ManaraDarkGreen else ManaraWhite, CircleShape)
                .border(
                    width = if (isSelected) 0.dp else 1.dp,
                    color = ManaraBorder,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isSelected) ManaraLime else ManaraMuted
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) ManaraDarkGreen else ManaraMuted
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
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = ManaraDarkGreen)
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.SemiBold, color = ManaraDarkGreen, fontSize = 15.sp)
                Text(subtitle, fontSize = 12.sp, color = ManaraMuted)
            }
            Switch(
                checked = isChecked,
                onCheckedChange = onToggle,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = ManaraDarkGreen,
                    checkedTrackColor = ManaraLime,
                    uncheckedThumbColor = Color.White,
                    uncheckedTrackColor = ManaraBorder
                ),
                modifier = Modifier.scale(0.85f)
            )
        }
        if (showDivider) {
            HorizontalDivider(color = ManaraBorder, modifier = Modifier.padding(start = 52.dp))
        }
    }
}

@Composable
fun IqamahChip(label: String, isSelected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .height(42.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) ManaraDarkGreen else ManaraSurfaceSubtle)
            .border(
                width = if (isSelected) 0.dp else 1.dp,
                color = ManaraBorder,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = TabularNumberStyle,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (isSelected) ManaraLime else ManaraMuted
        )
    }
}
