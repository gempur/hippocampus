# Hippocampus 🧠✅

**Hippocampus** adalah aplikasi pengingat tugas harian (Todo App) yang modern, intuitif, dan cerdas. Nama aplikasi ini diambil dari bagian otak manusia yang berperan penting dalam pembentukan memori, mencerminkan tujuan aplikasi untuk membantu Anda mengingat segala hal penting.

## ✨ Fitur Utama

- **Manajemen Tugas**: Tambah, edit, dan hapus tugas dengan mudah.
- **Prioritas Berwarna**: Visualisasi tugas berdasarkan tingkat urgensi:
  - 🟢 **Low**: Tugas santai.
  - 🟡 **High**: Perlu perhatian.
  - 🔴 **Urgent**: Harus segera diselesaikan.
- **Pemilih Waktu Presisi**: Atur *deadline* hingga ke hitungan menit dengan *DateTime Picker* yang terintegrasi.
- **Sistem Reminder**: Notifikasi otomatis sebelum *deadline* tiba menggunakan *WorkManager*.
- **Monitoring Koneksi**: Aplikasi memantau status internet secara *real-time* dan mencatat riwayat koneksi ke database.
- **Log Koneksi**: Lihat 5 riwayat koneksi terakhir Anda di halaman About.
- **Offline First**: Data disimpan secara lokal menggunakan database Room, aplikasi tetap berfungsi tanpa internet.

## 🚀 Teknologi yang Digunakan

- **Bahasa**: [Kotlin](https://kotlinlang.org/) (v2.2.10)
- **UI Framework**: [Jetpack Compose](https://developer.android.com/jetpack/compose) (Material 3)
- **Database**: [Room](https://developer.android.com/training/data-storage/room)
- **Background Task**: [WorkManager](https://developer.android.com/topic/libraries/architecture/workmanager)
- **Navigation**: [Navigation Suite Scaffold](https://developer.android.com/jetpack/compose/navigation) (Adaptive Layout)
- **Architecture**: MVVM (Model-View-ViewModel)

## 📸 Tampilan Aplikasi

| Layar Utama | Layar Input | Halaman About |
| :---: | :---: | :---: |
| ![Home](https://via.placeholder.com/200x400?text=Home+Screen) | ![Entry](https://via.placeholder.com/200x400?text=Entry+Screen) | ![About](https://via.placeholder.com/200x400?text=About+Screen) |

## 🛠️ Cara Menjalankan Project

1. **Clone Repository**:
   ```bash
   git clone https://github.com/username/hippocampus.git
   ```
2. **Buka di Android Studio**:
   Gunakan versi Android Studio Ladybug atau yang terbaru.
3. **Sync Gradle**:
   Pastikan koneksi internet stabil untuk mengunduh dependensi (terutama KSP dan Room).
4. **Run**:
   Klik tombol 'Run' dan pilih perangkat Android (min SDK 27 / Android 8.1).

## 👤 Author

**Gempr**
*NIM: 202312082*
*Daily Personal Reminder App - 2023*

---
*Dibuat dengan ❤️ untuk membantu Anda tetap produktif.*
