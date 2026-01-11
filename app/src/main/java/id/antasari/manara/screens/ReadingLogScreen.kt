package id.antasari.manara.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.antasari.manara.ui.theme.* // Pastikan import tema sesuai package Anda

// Dummy Data Model untuk Riwayat
data class ReadingHistory(
    val id: Int,
    val date: String,
    val surahName: String,
    val ayahsRead: String // Misal: "Ayat 1-10"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReadingLogScreen(
    onBackClick: () -> Unit
) {
    // State untuk Input
    var selectedSurah by remember { mutableStateOf("Al-Kahf") }
    var startAyat by remember { mutableStateOf("") }
    var endAyat by remember { mutableStateOf("") }

    // Dummy History Data
    val historyList = listOf(
        ReadingHistory(1, "Kemarin", "Al-Isra", "Ayat 1-20"),
        ReadingHistory(2, "Senin, 12 Feb", "Yasin", "Full Surah"),
        ReadingHistory(3, "Minggu, 11 Feb", "Al-Mulk", "Ayat 1-15")
    )

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Jurnal Mengaji", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = ManaraDarkGreen) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ManaraDarkGreen)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
            )
        },
        containerColor = Color(0xFFF8F9FA) // Background abu sangat muda
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {

            // 1. Input Card (Hero Section)
            item {
                Card(
                    shape = RoundedCornerShape(32.dp),
                    colors = CardDefaults.cardColors(containerColor = ManaraDarkGreen),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(24.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(40.dp).background(ManaraLime.copy(0.2f), CircleShape), Alignment.Center) {
                                Icon(Icons.Default.Edit, null, tint = ManaraLime, modifier = Modifier.size(20.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Text("Catat Bacaan Hari Ini", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }

                        Spacer(Modifier.height(24.dp))

                        // Input Surah (Mock Dropdown)
                        Text("Nama Surah", color = ManaraLime, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color.White.copy(0.1f),
                            modifier = Modifier.fillMaxWidth().height(50.dp).clickable { /* TODO: Open Surah Picker */ }
                        ) {
                            Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(selectedSurah, color = Color.White, fontWeight = FontWeight.Medium)
                            }
                        }

                        Spacer(Modifier.height(16.dp))

                        // Input Ayat (Row)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Column(Modifier.weight(1f)) {
                                Text("Dari Ayat", color = ManaraLime, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = startAyat,
                                    onValueChange = { startAyat = it },
                                    shape = RoundedCornerShape(16.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = Color.White.copy(0.1f),
                                        unfocusedContainerColor = Color.White.copy(0.1f),
                                        focusedBorderColor = ManaraLime,
                                        unfocusedBorderColor = Color.Transparent,
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White
                                    ),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true
                                )
                            }
                            Column(Modifier.weight(1f)) {
                                Text("Sampai", color = ManaraLime, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = endAyat,
                                    onValueChange = { endAyat = it },
                                    shape = RoundedCornerShape(16.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = Color.White.copy(0.1f),
                                        unfocusedContainerColor = Color.White.copy(0.1f),
                                        focusedBorderColor = ManaraLime,
                                        unfocusedBorderColor = Color.Transparent,
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White
                                    ),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true
                                )
                            }
                        }

                        Spacer(Modifier.height(24.dp))

                        // Button Simpan
                        Button(
                            onClick = { /* Save Logic Here */ },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ManaraLime),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("Simpan Progres", color = ManaraDarkGreen, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(8.dp))
                            Icon(Icons.Default.Check, null, tint = ManaraDarkGreen)
                        }
                    }
                }
            }

            // 2. Section Title
            item {
                Text(
                    "Riwayat Terakhir",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = ManaraDarkGreen,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            // 3. History List
            items(historyList) { history ->
                HistoryItemCard(history)
            }
        }
    }
}

@Composable
fun HistoryItemCard(history: ReadingHistory) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEEEEEE)),
        elevation = CardDefaults.cardElevation(0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color(0xFFF5F5F5), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Bookmark, null, tint = Color.Gray)
                }
                Spacer(Modifier.width(16.dp))
                Column {
                    Text(history.surahName, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = ManaraDarkGreen)
                    Text(history.ayahsRead, fontSize = 13.sp, color = Color.Gray)
                }
            }
            Text(history.date, fontSize = 12.sp, color = ManaraLime, fontWeight = FontWeight.Bold)
        }
    }
}
