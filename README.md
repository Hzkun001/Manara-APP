# Manara - Aplikasi Pendamping Ibadah

![Manara Banner](/Users/akhmadhafidzardianto/Downloads/downloader-safari/logo.svg) <!-- Ganti dengan URL banner Anda -->

Manara adalah aplikasi Android modern yang dirancang untuk menjadi pendamping ibadah harian bagi umat Muslim. Dibangun sepenuhnya menggunakan teknologi Android terbaru, aplikasi ini menawarkan pengalaman pengguna yang bersih, cepat, dan fungsional.

## ✨ Fitur Utama

- **Jadwal Sholat Akurat**: Menampilkan waktu sholat (Subuh, Dzuhur, Ashar, Maghrib, Isya) yang dihitung secara otomatis berdasarkan lokasi pengguna.
- **Fallback Lokasi Cerdas**: Jika GPS gagal mendapatkan lokasi dalam 2 detik, aplikasi secara otomatis menggunakan lokasi default (Banjarmasin, Indonesia) untuk memastikan data tetap muncul.
- **Arah Kiblat**: Kompas interaktif untuk menemukan arah Kiblat (Ka'bah) secara presisi dari mana saja.
- **Kalender Terintegrasi**: Menampilkan kalender Masehi dan Hijriah secara berdampingan, memudahkan pelacakan tanggal-tanggal penting Islam.
- **Alarm Pengingat Sholat**: Notifikasi yang dapat diaktifkan atau dinonaktifkan untuk setiap waktu sholat.
- **UI Modern & Intuitif**: Antarmuka yang indah dan mudah digunakan, dibangun sepenuhnya dengan Jetpack Compose.
- **Onboarding Informatif**: Pengenalan fitur-fitur aplikasi kepada pengguna baru saat pertama kali membuka aplikasi.

## 📸 Screenshot

| Onboarding | Home Screen | Jadwal Sholat | Arah Kiblat |
| :---: | :---: | :---: | :---: |
| ![Onboarding](https://user-images.githubusercontent.com/1/2.png) | ![Home Screen](https://user-images.githubusercontent.com/1/2.png) | ![Jadwal Sholat](https://user-images.githubusercontent.com/1/2.png) | ![Arah Kiblat](https://user-images.githubusercontent.com/1/2.png) |

*Ganti URL gambar di atas dengan screenshot aplikasi Anda.*

## 🛠️ Teknologi & Arsitektur

Proyek ini dibangun dengan mengadopsi praktik pengembangan Android modern.

- **Bahasa**: [Kotlin](https://kotlinlang.org/)
- **UI Toolkit**: [Jetpack Compose](https://developer.android.com/jetpack/compose)
- **Asynchronous**: [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-overview.html) & [Flow](https://developer.android.com/kotlin/flow)
- **Networking**: [Retrofit 2](https://square.github.io/retrofit/) & [Gson](https://github.com/google/gson)
- **Manajemen State**: State Management sederhana menggunakan `remember` dan `mutableStateOf` pada tingkat Composable.
- **Lokasi**: Fused Location Provider API dari Google Play Services.
- **API**: Menggunakan [Aladhan Prayer Times API](https://aladhan.com/prayer-times-api) untuk data jadwal sholat.

## 🚀 Instalasi & Setup

Untuk menjalankan proyek ini di lingkungan lokal Anda, ikuti langkah-langkah berikut:

1.  **Clone Repositori**
    ```bash
    git clone https://github.com/username/manara-project.git
    ```
    *Ganti URL dengan URL repositori GitHub Anda.*

2.  **Buka di Android Studio**
    - Buka Android Studio (versi terbaru direkomendasikan).
    - Pilih `File > Open` dan arahkan ke direktori proyek yang telah di-clone.

3.  **Sync Gradle**
    - Biarkan Android Studio mengunduh semua dependensi yang diperlukan melalui Gradle.

4.  **Jalankan Aplikasi**
    - Pilih target (Emulator atau perangkat fisik).
    - Klik tombol `Run` (▶️).

## Lizensi

Proyek ini dilisensikan di bawah Lisensi MIT. Lihat file [LICENSE](LICENSE) untuk detail lebih lanjut.

---

Dibuat dengan ❤️ untuk kemudahan beribadah.
