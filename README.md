# Kantor Animasi — Studio Multi-Agent

Pusat komando produksi animasi 2D untuk Produser (Junanda) di HP.
Aplikasi Android **Kotlin + Gradle + Jetpack Compose + Material 3**.

Junanda adalah Produser: ia melihat divisi-divisi (agen) bekerja, membaca
laporan, dan memberi persetujuan. Divisi yang mengerjakan semuanya.

## Divisi (10 agen)

Naskah, Desain, Suara, Animasi, Musik & SFX, Editing & QC, Posting,
Analitik Penonton, Keuangan, Subscribe & Tayangan.

## Layar

- **Beranda** — sapaan "Yang Mulia", ringkasan produksi, kartu 10 divisi
  dengan status (Siaga / Bekerja / Selesai).
- **Tugas Agen** — antrean tugas tiap divisi. Tugas perdana yang menunggu:
  revisi naskah episode "Dua Kurir, Satu Tujuan" (Divisi Naskah, status
  Menunggu — detail revisi menyusul dari Produser). Revisi ini dikerjakan
  agen di aplikasi, bukan Popal langsung.
- **Episode** — progres episode (Bu Minah selesai 10 adegan; Dua Kurir
  naskah dalam pengerjaan) dan standar produksi terkunci.
- **Laporan** — laporan masuk dari divisi, tombol Setujui / Minta Revisi
  (tersimpan lokal via DataStore).
- **Posting** — jadwal posting Reels (draf; aktif penuh setelah Facebook
  terhubung).
- **Keuangan** — tabungan laptop Rp10 juta, tenggat 3 April 2027,
  kebutuhan ±Rp83 ribu/hari, tombol setoran cepat Rp20–200 ribu
  (tersimpan lokal via DataStore).
- **Analitik** — grafik tayangan & pengikut (data contoh, berlabel jelas,
  sampai Facebook terhubung).

## Build

CI GitHub Actions (`.github/workflows/android.yml`) membangun debug APK
pada setiap push ke `main` (JDK 17, Gradle 8.7, Android SDK). APK hasil
build tersedia sebagai artifact `kantor-animasi-debug-apk`.

Lokal (Android Studio / CLI):

```sh
./gradlew assembleDebug
```

Persyaratan: JDK 17, Android SDK (API 34), minSdk 26, targetSdk 34.
