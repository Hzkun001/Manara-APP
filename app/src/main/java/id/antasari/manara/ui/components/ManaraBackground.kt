package id.antasari.manara.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import id.antasari.manara.ui.theme.ManaraBgGradientEnd
import id.antasari.manara.ui.theme.ManaraBgLight
import id.antasari.manara.ui.theme.ManaraLime

@Composable
fun ManaraBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(ManaraBgLight, ManaraBgGradientEnd)
                )
            )
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-50).dp)
                .size(500.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            ManaraLime.copy(alpha = 0.35f),
                            Color.Transparent
                        ),
                        radius = 700f
                    )
                )
        )
        content()
    }
}
