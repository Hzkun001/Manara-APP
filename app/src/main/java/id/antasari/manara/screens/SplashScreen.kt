package id.antasari.manara.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.PathParser
import id.antasari.manara.ui.theme.ManaraBgGradientEnd
import id.antasari.manara.ui.theme.ManaraBgLight
import id.antasari.manara.ui.theme.ManaraDarkGreen
import id.antasari.manara.ui.theme.ManaraLime
import id.antasari.manara.ui.theme.ManaraMuted
import kotlinx.coroutines.delay

const val VIEWPORT_WIDTH = 139f
const val VIEWPORT_HEIGHT = 111f
const val MOSQUE_PATH_DATA = "M31.75 37.6875V62.6836C27.5536 65.7468 24.7998 70.6937 24.7998 76.3125V104.062C24.7998 105.404 24.9581 106.701 25.25 107.944C24.9482 107.98 24.6398 108 24.3252 108H10.4248C6.32119 108 3 104.677 3 100.594V37.6875H31.75ZM41.7002 72.375H132.05C134.242 72.375 136 74.1371 136 76.3125V104.062C136 106.238 134.242 108 132.05 108H124.625V95.3906C124.625 90.8453 120.952 87.1875 116.412 87.1875C111.872 87.1877 108.2 90.8454 108.2 95.3906V108H100.3V98.4258C100.3 93.4169 98.0806 88.6709 94.2266 85.4561L94.2217 85.4512L88.792 80.9424L86.875 79.3506L84.958 80.9424L79.5283 85.4512L79.5234 85.4561C75.6694 88.6709 73.4502 93.4169 73.4502 98.4258V108H65.5498V95.3906C65.5498 90.8454 61.8781 87.1877 57.3379 87.1875C52.7975 87.1875 49.125 90.8453 49.125 95.3906V108H41.7002C39.5077 108 37.75 106.238 37.75 104.062V76.3125C37.75 74.1371 39.5077 72.375 41.7002 72.375ZM86.875 3C87.0182 3 87.1715 3.07643 87.2559 3.1875V3.18848C95.1566 13.7114 105.041 20.1793 116.998 28.0645L117.01 28.0723C117.561 28.4322 118.12 28.8044 118.7 29.1904L120.483 30.3701C125.886 33.9611 129.05 40.0477 129.05 46.5244C129.05 51.4753 127.253 55.9827 124.263 59.4375H49.4961C46.5085 55.9559 44.7002 51.445 44.7002 46.5244C44.7003 40.036 47.8527 33.9477 53.2793 30.3613L53.2871 30.3555C54.3945 29.6186 55.6587 28.7997 56.7734 28.0508L56.7725 28.0498C68.7199 20.171 78.5981 13.7052 86.4941 3.18848L86.4932 3.1875C86.5775 3.07617 86.7316 3 86.875 3ZM17.375 3.42773C17.4751 3.42773 17.5717 3.46104 17.6504 3.52051L17.6562 3.52441L17.6621 3.5293L21.1367 6.12988C27.1214 10.6198 30.9041 17.3939 31.623 24.75H3.12695C3.84584 17.3941 7.62799 10.6198 13.6123 6.12988L13.6133 6.13086L17.0879 3.5293L17.0938 3.52441L17.0996 3.52051C17.1783 3.46104 17.2749 3.42773 17.375 3.42773Z"

@Composable
fun SplashScreen(
    onTimeout: () -> Unit = {}
) {
    LaunchedEffect(Unit) {
        delay(1200)
        onTimeout()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(ManaraBgLight, ManaraBgGradientEnd)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(ManaraLime.copy(alpha = 0.4f), Color.Transparent),
                        radius = 650f
                    )
                )
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
        ) {
            MosqueLogo(
                modifier = Modifier
                    .width(140.dp)
                    .height(112.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "MANARA",
                fontSize = 36.sp,
                fontWeight = FontWeight.Black,
                color = ManaraDarkGreen,
                fontFamily = FontFamily.SansSerif,
                letterSpacing = 4.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Pendamping Sholat, Kiblat & Ibadah Harian",
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = ManaraMuted,
                fontFamily = FontFamily.SansSerif,
                textAlign = TextAlign.Center
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 28.dp)
        ) {
            Text(
                text = "Manara App • © 2026",
                fontSize = 12.sp,
                color = ManaraMuted,
                fontFamily = FontFamily.SansSerif
            )
        }
    }
}

@Composable
fun MosqueLogo(modifier: Modifier = Modifier) {
    val path = remember {
        try {
            PathParser.createPathFromPathData(MOSQUE_PATH_DATA).asComposePath()
        } catch (_: Exception) {
            Path()
        }
    }

    Canvas(modifier = modifier) {
        val scaleX = size.width / VIEWPORT_WIDTH
        val scaleY = size.height / VIEWPORT_HEIGHT
        val scaleFactor = minOf(scaleX, scaleY)
        val translateX = (size.width - (VIEWPORT_WIDTH * scaleFactor)) / 2f
        val translateY = (size.height - (VIEWPORT_HEIGHT * scaleFactor)) / 2f

        with(drawContext.canvas) {
            translate(translateX, translateY)
            scale(scaleFactor, scaleFactor, pivot = Offset.Zero) {
                drawPath(
                    path = path,
                    color = ManaraLime,
                    style = Fill
                )
                drawPath(
                    path = path,
                    color = ManaraDarkGreen,
                    style = Stroke(
                        width = 4f,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }
        }
    }
}
