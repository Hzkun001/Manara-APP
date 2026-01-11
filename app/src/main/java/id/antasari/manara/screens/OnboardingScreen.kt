package id.antasari.manara.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.antasari.manara.ui.theme.*
import androidx.compose.material.icons.filled.ArrowForward

// Data Class untuk konten langkah-langkah
data class OnboardingStep(
    val id: Int,
    val icon: ImageVector,
    val title: String,
    val description: String
)

// Updated steps to reflect new features
val steps = listOf(
    OnboardingStep(0, Icons.Outlined.Mosque, "Selamat Datang di Manara", "Pendamping spiritual Anda untuk waktu sholat, arah kiblat, dan ketenangan."),
    OnboardingStep(1, Icons.Outlined.Notifications, "Jadwal Sholat & Alarm", "Dapatkan jadwal sholat akurat dilengkapi alarm pengingat agar tidak terlewat."),
    OnboardingStep(2, Icons.Outlined.Explore, "Arah Kiblat Presisi", "Temukan arah Ka'bah secara instan di mana pun Anda berada."),
    OnboardingStep(3, Icons.Outlined.DateRange, "Kalender Hijriah", "Lacak tanggal-tanggal penting dalam Islam langsung dari genggaman Anda.")
)

@Composable
fun OnboardingScreen(onComplete: () -> Unit) {
    var currentStep by remember { mutableStateOf(0) }

    // 1. Background Screen (Gradient)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(ManaraBgLight, ManaraBgGradientEnd)
                )
            )
    ) {
        // Ambient Glow (Lingkaran blur di background)
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = (-100).dp)
                .size(300.dp)
                .background(ManaraLime.copy(alpha = 0.4f), CircleShape)
            // Note: Blur di Compose butuh API level tinggi atau library tambahan,
            // untuk simpelnya kita pakai alpha rendah saja dulu.
        )

        Column(modifier = Modifier.fillMaxSize()) {

            // 2. Top Section: Illustration/Icon
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = currentStep,
                    transitionSpec = {
                        (scaleIn() + fadeIn()) togetherWith (scaleOut() + fadeOut())
                    },
                    label = "IconAnimation"
                ) { step ->
                    // Kartu Icon Putih (Rounded Squircle)
                    Box(
                        modifier = Modifier
                            .size(200.dp)
                            .shadow(20.dp, RoundedCornerShape(40.dp), spotColor = ManaraDarkGreen.copy(alpha = 0.1f))
                            .background(ManaraWhite, RoundedCornerShape(40.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = steps[step].icon,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = ManaraDarkGreen
                        )
                    }
                }
            }

            // 3. Bottom Section: Content & Controls
            Card(
                colors = CardDefaults.cardColors(containerColor = ManaraWhite),
                shape = RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .padding(32.dp)
                        .navigationBarsPadding(), // Agar tidak tertutup gesture bar HP
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    // Progress Indicators (Pills)
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(bottom = 32.dp)
                    ) {
                        steps.forEach { step ->
                            val width = if (step.id == currentStep) 24.dp else 8.dp
                            val color = if (step.id == currentStep) ManaraDarkGreen else Color(0xFFE2E8F0)

                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 4.dp)
                                    .height(8.dp)
                                    .width(width)
                                    .clip(CircleShape)
                                    .background(color)
                            )
                        }
                    }

                    // Text Content with Animation
                    AnimatedContent(
                        targetState = currentStep,
                        label = "TextAnimation"
                    ) { step ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = steps[step].title,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextTitle,
                                textAlign = TextAlign.Center,
                                lineHeight = 34.sp
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = steps[step].description,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextSlate,
                                textAlign = TextAlign.Center,
                                lineHeight = 24.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(40.dp))

                    // Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Skip Button
                        TextButton(onClick = onComplete) {
                            Text(
                                text = "Lewati",
                                color = Color(0xFF94A3B8),
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp
                            )
                        }

                        // Next Button (Circle)
                        Button(
                            onClick = {
                                if (currentStep < steps.size - 1) currentStep++ else onComplete()
                            },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = ManaraDarkGreen),
                            modifier = Modifier.size(56.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowForward,
                                contentDescription = "Next",
                                tint = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}
