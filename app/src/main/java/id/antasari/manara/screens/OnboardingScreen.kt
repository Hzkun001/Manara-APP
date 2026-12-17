package id.antasari.manara.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Mosque
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import id.antasari.manara.ui.theme.ManaraBgGradientEnd
import id.antasari.manara.ui.theme.ManaraBgLight
import id.antasari.manara.ui.theme.ManaraBorder
import id.antasari.manara.ui.theme.ManaraDarkGreen
import id.antasari.manara.ui.theme.ManaraLime
import id.antasari.manara.ui.theme.ManaraMuted
import id.antasari.manara.ui.theme.ManaraWhite
import id.antasari.manara.ui.theme.TextSlate
import id.antasari.manara.ui.theme.TextTitle

data class OnboardingStep(
    val id: Int,
    val icon: ImageVector,
    val title: String,
    val description: String
)

val steps = listOf(
    OnboardingStep(0, Icons.Outlined.Mosque, "Selamat Datang di Manara", "Pendamping ibadah harian untuk jadwal sholat, arah kiblat, dan catatan mengaji."),
    OnboardingStep(1, Icons.Outlined.Notifications, "Jadwal Sholat & Adzan", "Jadwal lima waktu akurat lengkap dengan hitung mundur dan pratinjau suara adzan."),
    OnboardingStep(2, Icons.Outlined.Explore, "Penunjuk Kiblat Presisi", "Kompas interaktif dengan umpan balik getar saat tepat mengarah ke Ka'bah."),
    OnboardingStep(3, Icons.Outlined.DateRange, "Kalender & Jurnal Ibadah", "Pantau tanggal Hijriah, dzikir tasbih, dan progres bacaan Al-Qur'an Anda.")
)

@Composable
fun OnboardingScreen(onComplete: () -> Unit) {
    var currentStep by rememberSaveable { mutableIntStateOf(0) }
    val isLastStep = currentStep == steps.lastIndex

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(ManaraBgLight, ManaraBgGradientEnd)
                )
            )
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = (-100).dp)
                .size(300.dp)
                .background(ManaraLime.copy(alpha = 0.35f), CircleShape)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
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
                    Box(
                        modifier = Modifier
                            .size(192.dp)
                            .shadow(16.dp, RoundedCornerShape(36.dp), spotColor = ManaraDarkGreen.copy(alpha = 0.12f))
                            .background(ManaraWhite, RoundedCornerShape(36.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = steps[step].icon,
                            contentDescription = steps[step].title,
                            modifier = Modifier.size(64.dp),
                            tint = ManaraDarkGreen
                        )
                    }
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = ManaraWhite),
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                border = BorderStroke(1.dp, ManaraBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .padding(horizontal = 28.dp, vertical = 28.dp)
                        .navigationBarsPadding(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(bottom = 28.dp)
                    ) {
                        steps.forEach { step ->
                            val width = if (step.id == currentStep) 24.dp else 8.dp
                            val color = if (step.id == currentStep) ManaraDarkGreen else ManaraBorder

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

                    AnimatedContent(
                        targetState = currentStep,
                        label = "TextAnimation"
                    ) { step ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = steps[step].title,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextTitle,
                                textAlign = TextAlign.Center,
                                lineHeight = 32.sp
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = steps[step].description,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Normal,
                                color = TextSlate,
                                textAlign = TextAlign.Center,
                                lineHeight = 22.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = onComplete) {
                            Text(
                                text = "Lewati",
                                color = ManaraMuted,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp
                            )
                        }

                        Button(
                            onClick = {
                                if (!isLastStep) currentStep++ else onComplete()
                            },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = ManaraDarkGreen),
                            modifier = Modifier.size(56.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = if (isLastStep) "Mulai gunakan Manara" else "Langkah berikutnya",
                                tint = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}
