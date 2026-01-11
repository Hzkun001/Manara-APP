# Manara - Aplikasi Pendamping Ibadah

![Manara Banner](https://github.com/user-attachments/assets/d303a4a0-9974-48f0-98cd-0f427d208a89) <!-- Ganti dengan URL banner Anda -->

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
| ![Onboarding](https://github.com/user-attachments/assets/21ab3640-963d-47c7-b04e-4d2991c834dd) | ![Home Screen](https://github.com/user-attachments/assets/b7fccf15-1467-46ed-9d7a-0405b031a748) | ![Jadwal Sholat](https://github.com/user-attachments/assets/5640c177-f028-4e7c-89f0-de1cca603b58) | ![Arah Kiblat](https://github.com/user-attachments/assets/ba993848-bdea-4c69-a3b7-8e09341e57d7) |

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
