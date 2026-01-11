package id.antasari.manara.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import id.antasari.manara.ui.theme.ManaraDarkGreen
import id.antasari.manara.ui.theme.ManaraLime
import id.antasari.manara.ui.theme.ManaraWhite

// Data class sederhana untuk item menu
data class BottomNavItem(
    val title: String,
    val icon: ImageVector,
    val index: Int
)

@Composable
fun ManaraBottomNav(
    selectedIndex: Int,
    onItemSelected: (Int) -> Unit
) {
    // Definisi Menu Items
    val items = listOf(
        BottomNavItem("Home", Icons.Rounded.Home, 0),
        BottomNavItem("Qibla", Icons.Rounded.Explore, 1),
        BottomNavItem("Prayer", Icons.Rounded.Mosque, 2),
        BottomNavItem("Settings", Icons.Rounded.Settings, 3)
        // Jika nanti ada fitur baru, tinggal tambah disini. Contoh:
        // BottomNavItem("Profile", Icons.Rounded.Mosque, 4),
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 52.dp), // Jarak dari bawah layar (Floating effect)
        contentAlignment = Alignment.Center
    ) {
        // Container Utama (The Pill)
        Surface(
            modifier = Modifier
                .height(62.dp) // Tinggi Bar
                .shadow(
                    elevation = 20.dp,
                    shape = RoundedCornerShape(50),
                    spotColor = ManaraDarkGreen.copy(alpha = 0.5f)
                ),
            color = ManaraDarkGreen, // Warna Bar Gelap
            shape = RoundedCornerShape(50) // Bentuk Kapsul Penuh
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items.forEach { item ->
                    ManaraNavItem(
                        item = item,
                        isSelected = selectedIndex == item.index,
                        onClick = { onItemSelected(item.index) }
                    )
                }
            }
        }
    }
}

@Composable
fun ManaraNavItem(
    item: BottomNavItem,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    // Animasi Scale saat diklik
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.1f else 1.0f,
        animationSpec = tween(300),
        label = "scale"
    )

    // Interaction Source untuk menghilangkan efek ripple standar Android (biar clean)
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .height(50.dp) // Tinggi area klik
            .clip(RoundedCornerShape(40)) // Clip bentuk lonjong
            .clickable(
                interactionSource = interactionSource,
                indication = null // Hapus ripple abu-abu bawaan
            ) { onClick() }
            .background(
                // Jika aktif background Lime, jika tidak Transparan
                color = if (isSelected) ManaraLime else Color.Transparent
            )
            .padding(horizontal = 20.dp), // Lebar tombol menyesuaikan konten
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            // ICON
            Icon(
                imageVector = item.icon,
                contentDescription = item.title,
                // Warna Icon: Hijau Gelap kalau aktif, Lime pudar kalau tidak aktif
                tint = if (isSelected) ManaraDarkGreen else ManaraLime.copy(alpha = 0.5f),
                modifier = Modifier
                    .size(20.dp)
                    .scale(scale)
            )

            // TEKS LABEL (Hanya muncul jika Selected - Expandable UI)
            // Ini teknik populer: Text sembunyi biar rapi, muncul pas diklik
            androidx.compose.animation.AnimatedVisibility(visible = isSelected) {
                Text(
                    text = item.title,
                    color = ManaraDarkGreen,
                    modifier = Modifier.padding(start = 8.dp),
                    style = androidx.compose.ui.text.TextStyle(
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                    )
                )
            }
        }
    }
}