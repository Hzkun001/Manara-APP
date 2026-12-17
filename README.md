# Manara — Aplikasi Pendamping Ibadah Harian

![Manara App Banner](docs/screenshots/banner.png)

**Manara** (`id.antasari.manara`) adalah aplikasi Android berbasis **Kotlin** dan **Jetpack Compose (Material 3)** untuk mendampingi ibadah harian Muslim: menampilkan jadwal sholat lima waktu berbasis lokasi GPS & API Aladhan (Kemenag RI), kompas arah Kiblat berbasis sensor dengan umpan balik getar, kalender Hijriah–Masehi, pratinjau alarm adzan, tasbih digital taktil, serta jurnal mengaji.

---

## Cuplikan Tampilan (UI Terbaru)

| Onboarding | Beranda (*Bento Grid*) | Jadwal Sholat & Hijriah |
| :---: | :---: | :---: |
| <img src="docs/screenshots/onboarding.png" alt="Onboarding Manara" width="250" /> | <img src="docs/screenshots/home.png" alt="Beranda Manara" width="250" /> | <img src="docs/screenshots/prayers.png" alt="Jadwal Sholat Manara" width="250" /> |
| Pengenalan fitur cepat dengan palet kontras WCAG AA | Hitung mundur *real-time*, kiblat dinamis, & tasbih taktil | Kalender horizontal 15 hari & pengingat per waktu sholat |

| Penunjuk Kiblat | Pengaturan Alarm Adzan | Jurnal Mengaji |
| :---: | :---: | :---: |
| <img src="docs/screenshots/qibla.png" alt="Penunjuk Kiblat Manara" width="250" /> | <img src="docs/screenshots/alarm.png" alt="Pengaturan Alarm Adzan" width="250" /> | <img src="docs/screenshots/reading-log.png" alt="Jurnal Mengaji Manara" width="250" /> |
| Fusi Accelerometer + Magnetometer & getar saat `< 3°` | Uji suara adzan (`MediaPlayer`), mode hening, & jeda Iqamah | Pencatatan surah/ayat harian dengan riwayat bacaan |

---

## Jalur Cepat (*Quick Start*)

1. **Clone repositori & masuk ke direktori proyek**
   ```bash
   git clone <URL_REPOSITORI_ANDA>
   cd Manara-APP
   ```
2. **Pastikan lokasi Android SDK terdeteksi**  
   Set environment variable `ANDROID_HOME`, atau buat file `local.properties` di root proyek:
   ```properties
   sdk.dir=/path/ke/Android/Sdk
   ```
3. **Jalankan unit test & bangun APK Debug**
   ```bash
   ./gradlew testDebugUnitTest assembleDebug
   ```
   APK hasil build tersedia di `app/build/outputs/apk/debug/app-debug.apk`. Untuk langsung memasang ke perangkat/emulator yang terhubung:
   ```bash
   ./gradlew installDebug
   adb shell am start -n id.antasari.manara/.MainActivity
   ```

---

## Prasyarat & Spesifikasi Teknis

| Komponen | Versi / Konfigurasi |
| :--- | :--- |
| **JDK** | Java 17 atau **Java 21** (direkomendasikan JDK 21; bytecode modul JVM 11) |
| **Gradle & AGP** | Gradle `8.13` (`./gradlew`) • Android Gradle Plugin `8.13.2` |
| **Kotlin & UI** | Kotlin `2.0.21` • Jetpack Compose Material 3 (`compose-bom:2024.09.00`) |
| **Android SDK** | `minSdk = 31` (Android 12) • `compileSdk = 36` • `targetSdk = 36` |
| **Networking & Lokasi** | Retrofit `2.9.0` + Gson ([Aladhan API](https://aladhan.com/prayer-times-api)) • Play Services Location `21.3.0` |
| **Animasi & Sensor** | Lottie Compose `6.3.0` • Android `SensorManager` + `MediaPlayer` |

---

## Struktur Proyek

```text
Manara-APP/
├── app/
│   ├── src/main/java/id/antasari/manara/
│   │   ├── MainActivity.kt               # Single-Activity root state (SPLASH -> ONBOARDING -> MAIN)
│   │   ├── data/AladhanApi.kt            # Retrofit singleton & model respons JSON Aladhan
│   │   ├── utils/PrayerLocationUtils.kt  # Fallback lokasi Banjarmasin, format tanggal, & async Geocoder
│   │   ├── screens/                      # Splash, Onboarding, Home, Prayers, Qibla, AlarmSetup, ReadingLog
│   │   └── ui/                           # Komponen bersama (Background, BottomNav) & Design System (Color, Type, Theme)
│   └── src/test/java/id/antasari/manara/ # Unit test kompatibilitas waktu sholat, kiblat, & format ayat
├── docs/screenshots/                     # Banner & cuplikan layar terbaru (@2x Retina PNG)
└── gradle/libs.versions.toml             # Katalog versi terpusat (Gradle Version Catalog)
```

---

## Perintah Penting

| Kebutuhan | Perintah |
| :--- | :--- |
| Menjalankan seluruh unit test lokal | `./gradlew testDebugUnitTest` |
| Membuat APK Debug | `./gradlew assembleDebug` |
| Memasang APK Debug ke perangkat aktif | `./gradlew installDebug` |
| Menjalankan pemeriksaan Android Lint | `./gradlew lintDebug` |
| Membuat APK Release | `./gradlew assembleRelease` |
| Membersihkan direktori build | `./gradlew clean` |

## Checklist Verifikasi Lokal

- [ ] `java -version` menampilkan JDK 17 atau JDK 21.
- [ ] `./gradlew testDebugUnitTest` lulus tanpa kegagalan (`BUILD SUCCESSFUL`).
- [ ] Perangkat fisik memiliki sensor magnetometer jika menguji rotasi kompas di layar **Penunjuk Kiblat** (tanpa izin GPS, aplikasi otomatis menggunakan fallback koordinat Banjarmasin `-3.3167, 114.5900`).

---

## Lisensi

Proyek ini didistribusikan di bawah Lisensi MIT.
