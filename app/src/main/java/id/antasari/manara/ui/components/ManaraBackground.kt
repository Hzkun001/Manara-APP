package id.antasari.manara.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// Warna sesuai desain Light Theme React kita
val BgGradientStart = Color(0xFFF7F9F2)
val BgGradientEnd = Color(0xFFE6EBE0)
val GlowColor = Color(0xFFC8FA9D)

@Composable
fun ManaraBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                // 1. Base Gradient (Atas ke Bawah)
                brush = Brush.verticalGradient(
                    colors = listOf(BgGradientStart, BgGradientEnd)
                )
            )
    ) {
        // 2. Ambient Glow (Lingkaran Blur "Kuning/Hijau Soft")
        // Di Compose, cara paling performant meniru 'blur' besar adalah RadialGradient
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter) // Posisi di tengah atas
                .offset(y = (-50).dp)       // Geser sedikit ke atas
                .size(500.dp)               // Ukuran besar
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            GlowColor.copy(alpha = 0.4f), // Tengah (Terang)
                            Color.Transparent             // Pinggir (Hilang)
                        ),
                        radius = 700f // Radius blur
                    )
                )
        )

        // 3. Konten Layar (Qibla/Home) akan dirender di sini
        content()
    }
}