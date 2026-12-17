package id.antasari.manara

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

// --- Import Screens ---
import id.antasari.manara.screens.AlarmSetupScreen
import id.antasari.manara.screens.HomeScreen
import id.antasari.manara.screens.OnboardingScreen
import id.antasari.manara.screens.PrayersScreen
import id.antasari.manara.screens.QiblaScreen
import id.antasari.manara.screens.ReadingLogScreen
import id.antasari.manara.screens.SplashScreen // <-- Import SplashScreen yang baru dibuat
import id.antasari.manara.ui.components.ManaraBackground
import id.antasari.manara.ui.components.ManaraBottomNav
import id.antasari.manara.ui.theme.ManaraTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ManaraTheme {
                ManaraApp()
            }
        }
    }
}

// Enum untuk status navigasi level teratas (biar lebih rapi daripada boolean bertumpuk)
enum class AppState {
    SPLASH, ONBOARDING, MAIN
}

@Composable
fun ManaraApp() {
    // Awalnya set ke SPLASH (dipertahankan saat rotasi layar / configuration change)
    var appState by rememberSaveable { mutableStateOf(AppState.SPLASH) }

    // Anggap user belum onboard (nanti bisa diganti logic SharedPreferences/DataStore)
    var hasOnboarded by rememberSaveable { mutableStateOf(false) }

    AnimatedContent(
        targetState = appState,
        transitionSpec = {
            fadeIn(animationSpec = tween(500)) togetherWith fadeOut(animationSpec = tween(500))
        },
        label = "RootNavigation"
    ) { state ->
        when (state) {
            AppState.SPLASH -> {
                SplashScreen(
                    onTimeout = {
                        // Setelah splash selesai, cek apakah user sudah onboard atau belum
                        appState = if (hasOnboarded) AppState.MAIN else AppState.ONBOARDING
                    }
                )
            }
            AppState.ONBOARDING -> {
                OnboardingScreen(
                    onComplete = {
                        hasOnboarded = true
                        appState = AppState.MAIN
                    }
                )
            }
            AppState.MAIN -> {
                MainLayout()
            }
        }
    }
}

@Composable
fun MainLayout() {
    // 0: Home, 1: Qibla, 2: Prayers, 3: Settings/Alarm, 4: ReadingLog
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    // Tangani tombol Back sistem Android saat berada di sub-layar tanpa BottomNav
    BackHandler(enabled = selectedTab == 3 || selectedTab == 4) {
        selectedTab = 0
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = Color.Transparent,
        ) { innerPadding ->
            ManaraBackground(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // Logika Navigasi Layar
                when (selectedTab) {
                    0 -> HomeScreen(
                        onNavigateToQibla = { selectedTab = 1 },
                        onNavigateToSettings = { selectedTab = 3 },
                        onNavigateToReadingLog = { selectedTab = 4 }
                    )
                    1 -> QiblaScreen()
                    2 -> PrayersScreen()
                    3 -> AlarmSetupScreen(onBack = { selectedTab = 0 })
                    4 -> ReadingLogScreen(
                        onBackClick = { selectedTab = 0 }
                    )
                }
            }
        }

        // Tampilkan Bottom Nav HANYA jika bukan di layar Reading Log (4) atau Settings (3)
        if (selectedTab != 4 && selectedTab != 3) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
            ) {
                ManaraBottomNav(
                    selectedIndex = selectedTab,
                    onItemSelected = { index -> selectedTab = index }
                )
            }
        }
    }
}