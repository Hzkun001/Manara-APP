package id.antasari.manara.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.antasari.manara.ui.theme.ManaraBorder
import id.antasari.manara.ui.theme.ManaraDarkGreen
import id.antasari.manara.ui.theme.ManaraEmerald
import id.antasari.manara.ui.theme.ManaraLime
import id.antasari.manara.ui.theme.ManaraMuted
import id.antasari.manara.ui.theme.ManaraSoftLime
import id.antasari.manara.ui.theme.ManaraSurfaceSubtle
import id.antasari.manara.ui.theme.ManaraWhite
import kotlinx.coroutines.launch

data class ReadingHistory(
    val id: Int,
    val date: String,
    val surahName: String,
    val ayahsRead: String
)

fun formatAyahRange(startAyat: String, endAyat: String): String? {
    val start = startAyat.trim().toIntOrNull() ?: return null
    if (start <= 0) return null
    val end = endAyat.trim().toIntOrNull()
    return if (end == null || end <= start) {
        "Ayat $start"
    } else {
        "Ayat $start-$end"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReadingLogScreen(
    onBackClick: () -> Unit
) {
    val surahChoices = remember {
        listOf("Al-Kahf", "Yasin", "Al-Mulk", "Ar-Rahman", "Al-Waqi'ah", "Al-Baqarah")
    }
    var selectedSurah by rememberSaveable { mutableStateOf("Al-Kahf") }
    var startAyat by rememberSaveable { mutableStateOf("") }
    var endAyat by rememberSaveable { mutableStateOf("") }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val historyList = remember {
        mutableStateListOf(
            ReadingHistory(1, "Kemarin", "Al-Isra", "Ayat 1-20"),
            ReadingHistory(2, "Senin, 12 Feb", "Yasin", "Surah Penuh"),
            ReadingHistory(3, "Minggu, 11 Feb", "Al-Mulk", "Ayat 1-15")
        )
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Jurnal Mengaji",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = ManaraDarkGreen
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali ke beranda",
                            tint = ManaraDarkGreen
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = Color.Transparent
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            contentPadding = PaddingValues(bottom = 48.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = ManaraDarkGreen),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(22.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .size(40.dp)
                                    .background(ManaraLime.copy(0.2f), CircleShape),
                                Alignment.Center
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = null, tint = ManaraLime, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Text("Catat Bacaan Hari Ini", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }

                        Spacer(Modifier.height(20.dp))

                        Text("Pilih Surah", color = ManaraLime, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            surahChoices.forEach { surah ->
                                val isSelected = surah == selectedSurah
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isSelected) ManaraLime else Color.White.copy(0.12f))
                                        .clickable { selectedSurah = surah }
                                        .padding(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    Text(
                                        text = surah,
                                        fontSize = 13.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) ManaraDarkGreen else Color.White
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(16.dp))

                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Column(Modifier.weight(1f)) {
                                Text("Dari Ayat", color = ManaraLime, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                Spacer(Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = startAyat,
                                    onValueChange = { input -> startAyat = input.filter { it.isDigit() } },
                                    placeholder = { Text("1", color = Color.White.copy(0.45f)) },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = Color.White.copy(0.12f),
                                        unfocusedContainerColor = Color.White.copy(0.1f),
                                        focusedBorderColor = ManaraLime,
                                        unfocusedBorderColor = Color.Transparent,
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        cursorColor = ManaraLime
                                    ),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true
                                )
                            }
                            Column(Modifier.weight(1f)) {
                                Text("Sampai Ayat", color = ManaraLime, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                Spacer(Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = endAyat,
                                    onValueChange = { input -> endAyat = input.filter { it.isDigit() } },
                                    placeholder = { Text("10", color = Color.White.copy(0.45f)) },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = Color.White.copy(0.12f),
                                        unfocusedContainerColor = Color.White.copy(0.1f),
                                        focusedBorderColor = ManaraLime,
                                        unfocusedBorderColor = Color.Transparent,
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        cursorColor = ManaraLime
                                    ),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true
                                )
                            }
                        }

                        Spacer(Modifier.height(20.dp))

                        Button(
                            onClick = {
                                val formattedRange = formatAyahRange(startAyat, endAyat)
                                if (formattedRange == null) {
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Masukkan nomor ayat awal terlebih dahulu.")
                                    }
                                } else {
                                    historyList.add(
                                        0,
                                        ReadingHistory(
                                            id = historyList.size + 1,
                                            date = "Hari ini",
                                            surahName = selectedSurah,
                                            ayahsRead = formattedRange
                                        )
                                    )
                                    startAyat = ""
                                    endAyat = ""
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Bacaan $selectedSurah ($formattedRange) tersimpan.")
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ManaraLime),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Simpan Progres", color = ManaraDarkGreen, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(8.dp))
                            Icon(Icons.Default.Check, contentDescription = null, tint = ManaraDarkGreen)
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Riwayat Terakhir",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = ManaraDarkGreen,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            items(historyList, key = { it.id }) { history ->
                HistoryItemCard(history)
            }
        }
    }
}

@Composable
fun HistoryItemCard(history: ReadingHistory) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = ManaraWhite),
        border = BorderStroke(1.dp, ManaraBorder),
        elevation = CardDefaults.cardElevation(0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .background(ManaraSurfaceSubtle, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = ManaraEmerald)
                }
                Spacer(Modifier.width(14.dp))
                Column {
                    Text(history.surahName, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = ManaraDarkGreen)
                    Text(history.ayahsRead, fontSize = 13.sp, color = ManaraMuted)
                }
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = ManaraSoftLime
            ) {
                Text(
                    text = history.date,
                    fontSize = 12.sp,
                    color = ManaraEmerald,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }
        }
    }
}
