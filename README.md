# GlowPOS – Aplikasi Kasir dan Inventaris Toko Skincare

Aplikasi kasir (POS) dan inventaris berbasis Android untuk toko skincare kecil **Glow & Go**. Dibuat sebagai tugas akhir mata kuliah Pengembangan Aplikasi Mobile 2026.

- Nama: Zahwa Rezi Fadhilah Yasyfi'
- NIM: 20240140237

## 1. Repository

| Repository | Isi | Tautan |
|---|---|---|
| 0237_GlowPOS | Aplikasi Android (Kotlin, Jetpack Compose) | https://github.com/ZahwaReziFY/0237_GlowPOS |
| 0237_API_GlowPOS | Backend REST API (Node.js, Express, Sequelize, PostgreSQL 18) | https://github.com/ZahwaReziFY/0237_API_GlowPOS |

Kedua repository hanya menggunakan branch `main`.

## 2. Deskripsi Proyek

GlowPOS membantu pemilik toko untuk:
- mengelola kategori dan produk skincare (merek, ukuran, harga modal, harga jual, stok, dan foto);
- melayani pembeli di kasir dengan keranjang dan pembayaran tunai atau QRIS;
- mengurangi stok otomatis saat transaksi lunas dan mengembalikannya saat transaksi dibatalkan;
- melihat riwayat nota dan membuat laporan penjualan harian atau bulanan, lalu mengekspornya ke CSV.

Di luar ruang lingkup versi 1.0: scan barcode, payment gateway, cetak struk, mode offline, dan multi peran pengguna.

## 3. Status Fitur

| Item | Backend | Android |
|---|---|---|
| Dokumen SRS (v0.2) | Selesai | Selesai |
| Desain wireframe dan prototype Figma | – | Selesai |
| Setup proyek | Selesai | Selesai |
| Autentikasi & Profil (register, login, refresh token, logout, profil) | Selesai | Selesai |
| Beranda (Dashboard): omzet hari ini, stok menipis | Selesai | Sedang dikerjakan |
| Manajemen Kategori (CRUDS) | Selesai | Belum dimulai |
| Manajemen Produk (CRUDS, foto) | Selesai | Belum dimulai |
| Kasir & Checkout (keranjang, tunai/QRIS) | Selesai | Belum dimulai |
| Transaksi / Nota (lihat, batalkan, hapus) | Selesai | Belum dimulai |
| Laporan Penjualan (CRUDS, hitung ulang) | Selesai | Belum dimulai |
| File Lokal (export CSV, buka, hapus) | – | Belum dimulai |

Status yang dipakai: *Belum dimulai*, *Sedang dikerjakan*, *Selesai*. Tanda "–" berarti tidak ada bagian di sisi tersebut (File Lokal hanya di Android).

## 4. Progres Mingguan (Weekly Progress)

Minggu 1 dan 2 dikerjakan di luar repository (dokumen SRS dan desain Figma).

### Minggu 1 (tanggal: 20/11/2026)
- **Progres:** menyusun dokumen SRS GlowPOS. Draft v0.1 dibuat pada 25/11/2026, lalu direvisi menjadi v0.2 pada 04/12/2026 berdasarkan komentar asisten dosen (satu aktor User (Owner), kamus data tanpa kolom role, serta perbaikan use case dan activity diagram).

### Minggu 2 (tanggal: 27/11/2026)
- **Progres:** merancang wireframe dan prototype di Figma (file "GlowPOS – Desain Aplikasi"). Mencakup 19 halaman utama sesuai SRS dan layar kondisi (dialog konfirmasi, pesan error, daftar kosong, stok habis).

### Minggu 3 (tanggal: 05/12/2026)
- **Progres:** membuat proyek Android 0237_GlowPOS (Empty Activity dengan Jetpack Compose, Kotlin, minSdk API 26) dan repository GitHub 0237_GlowPOS, berisi struktur proyek dan konfigurasi Gradle.
- **Rencana lanjutan:** mulai dari backend, lalu frontend.

### Minggu 4 (tanggal: 08/12/2026)
- **Backend:**
  - membuat repository 0237_API_GlowPOS dan proyek Express 5 dengan Sequelize dan PostgreSQL 18 (database `glowpos`);
  - struktur folder routes–controller–service, format response `{ success, message, data }`, dan penanganan error;
  - model Sequelize untuk 7 tabel sesuai kamus data SRS (`users`, `refresh_token`, `kategori_produk`, `produk_skincare`, `transaksi_penjualan`, `detail_transaksi`, `laporan_omzet`) beserta relasinya;
  - autentikasi: register, login, refresh token, logout, dan profil (JWT access token 15 menit, refresh token 7 hari, password di-hash dengan bcrypt);
  - CRUDS kategori (nama unik tanpa membedakan huruf besar/kecil, tidak bisa dihapus jika masih dipakai produk).

### Minggu 5 (tanggal: 15/12/2026)
- **Backend (selesai):**
  - CRUDS produk dengan unggah foto (multer, JPG/JPEG/PNG maksimal 2 MB) dan kunci harga saat produk ada di keranjang;
  - keranjang dan checkout dalam satu transaksi database (cek stok ulang, stok berkurang, nomor nota INV-YYYYMMDD-NNN);
  - nota: riwayat, detail, batalkan dengan alasan (stok kembali), dan hapus nota BATAL;
  - laporan harian dan bulanan (omzet, laba, jumlah transaksi, item terjual, 5 produk terlaris) dan hitung ulang;
  - endpoint dashboard (omzet dan transaksi hari ini, stok menipis);
  - dokumentasi API di README repository 0237_API_GlowPOS;
  - semua endpoint diuji dengan Postman.
- **Android:**
  - menambahkan library sesuai SRS: Navigation Compose, ViewModel, Retrofit (kotlinx serialization), OkHttp, Coil, dan DataStore;
  - izin internet dan izin HTTP khusus alamat lokal `10.0.2.2` (SRS 4.4);
  - tema Material 3 dengan palet warna dari prototype Figma, string, dan dimens;
  - struktur Clean Architecture dengan lapisan `data`, `domain`, dan `presentation` (MVVM);
  - `PreferensiSesi` (DataStore) untuk access token dan refresh token, `ContainerApp` dengan interceptor token dan refresh token otomatis;
  - halaman Splash (login otomatis), Login, Register (validasi di bawah kolom, ikon mata password), Profil, dan logout dengan dialog konfirmasi;
  - kembali ke Login dengan pesan "Sesi berakhir, silakan login kembali" saat refresh token tidak berlaku;
  - `targetSdk` 36 agar aplikasi dapat mengakses backend lokal di emulator Android 17.

### Minggu 6 (rencana, tanggal: 22/12/2026)
- **Android:** halaman Beranda (Dashboard) dengan bottom navigation bar, Kategori, Produk (foto dari galeri), Kasir, Pembayaran, Riwayat dan Detail Nota, Laporan, File Export CSV, dan Penampil File.
- **Pengujian dan finalisasi:** uji seluruh alur dengan backend, menyiapkan akun demo, dan melengkapi README.

## 5. Langkah Instalasi

### Database
1. Pasang PostgreSQL 18 dan pgAdmin 4.
2. Buat database `glowpos`. Tabel dibuat otomatis oleh backend saat pertama kali dijalankan.

### Backend (0237_API_GlowPOS)
1. Pasang Node.js 22.14.0.
2. Jalankan `npm install`.
3. Salin `.env.example` menjadi `.env`, lalu isi password database dan JWT secret. File `.env` tidak di-commit.
4. Jalankan `npm run dev` (server di `http://localhost:3000/api`).

### Aplikasi Android (0237_GlowPOS)
1. Buka proyek di Android Studio.
2. Pastikan backend sedang berjalan dan emulator menyala (Android 8.0 / API 26 ke atas).
3. Aplikasi mengakses backend melalui `http://10.0.2.2:3000/api/`.
4. Jalankan aplikasi dengan tombol Run.

## 6. Akun Demo

Akun demo hanya disiapkan untuk presentasi. Akun baru selalu dimulai kosong.

| Email | Password |
|---|---|
| (isi) | (isi) |

## 7. Struktur Dokumentasi

- SRS lengkap: `SRS_GlowPOS.pdf` (versi 0.2).
- Dokumentasi API: README di 0237_API_GlowPOS.
