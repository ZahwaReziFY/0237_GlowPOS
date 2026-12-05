# GlowPOS – Aplikasi Kasir dan Inventaris Toko Skincare

Aplikasi kasir (POS) dan inventaris berbasis Android untuk toko skincare kecil **Glow & Go**. Dibuat sebagai tugas akhir mata kuliah Pengembangan Aplikasi Mobile 2026.

- Nama: Zahwa Rezi Fadhilah Yasyfi'
- NIM: 20240140237

## 1. Repository

| Repository | Isi | Tautan |
|---|---|---|
| 0237_GlowPOS | Aplikasi Android (Kotlin, Jetpack Compose) | https://github.com/ZahwaReziFY/0237_GlowPOS |
| 0237_API_GlowPOS | Backend REST API (Node.js, Express, Sequelize, PostgreSQL 18) | (belum dibuat) |

Kedua repository hanya menggunakan branch `main`.

## 2. Deskripsi Proyek

GlowPOS membantu pemilik toko untuk:
- mengelola kategori dan produk skincare (merek, ukuran, harga modal, harga jual, stok, dan foto);
- melayani pembeli di kasir dengan keranjang dan pembayaran tunai atau QRIS;
- mengurangi stok otomatis saat transaksi lunas dan mengembalikannya saat transaksi dibatalkan;
- melihat riwayat nota dan membuat laporan penjualan harian atau bulanan, lalu mengekspornya ke CSV.

Di luar ruang lingkup versi 1.0: scan barcode, payment gateway, cetak struk, mode offline, dan multi peran pengguna.

## 3. Status Fitur

| Item | Status |
|---|---|
| Dokumen SRS (v0.2) | Selesai |
| Desain wireframe dan prototype Figma | Selesai |
| Setup proyek Android (Empty Activity, Jetpack Compose) | Selesai |
| Setup proyek backend (Express, Sequelize, PostgreSQL) | Belum dimulai |
| Autentikasi & Profil (register, login, logout, profil) | Belum dimulai |
| Dashboard (omzet hari ini, stok menipis) | Belum dimulai |
| Manajemen Kategori (CRUDS) | Belum dimulai |
| Manajemen Produk (CRUDS, foto) | Belum dimulai |
| Kasir & Checkout (keranjang, tunai/QRIS) | Belum dimulai |
| Transaksi / Nota (lihat, batalkan, hapus) | Belum dimulai |
| Laporan Penjualan (CRUDS, hitung ulang) | Belum dimulai |
| File Lokal (export CSV, buka, hapus) | Belum dimulai |

Status yang dipakai: *Belum dimulai*, *Sedang dikerjakan*, *Selesai*.

## 4. Progres Mingguan (Weekly Progress)

Minggu 1 dan 2 dikerjakan di luar repository (dokumen SRS dan desain Figma), sehingga tidak memiliki hash commit. Mulai minggu 3, setiap progres kode dicatat dengan hash commit.

### Minggu 1 (tanggal: isi)
- **Progres:** menyusun dokumen SRS GlowPOS. Draft v0.1 dibuat pada 25/11/2026, lalu direvisi menjadi v0.2 pada 04/12/2026 berdasarkan komentar asisten dosen (satu aktor User (Owner), kamus data tanpa kolom role, serta perbaikan use case dan activity diagram).
- **Commit:** -

### Minggu 2 (tanggal: isi)
- **Progres:** merancang wireframe dan prototype di Figma (file "GlowPOS – Desain Aplikasi"). Mencakup 19 halaman utama sesuai SRS dan layar kondisi (dialog konfirmasi, pesan error, daftar kosong, stok habis).
- **Commit:** -

### Minggu 3 (tanggal: isi)
- **Progres:** membuat proyek Android 0237_GlowPOS (Empty Activity dengan Jetpack Compose, Kotlin, minSdk API 26) dan repository GitHub 0237_GlowPOS. Commit awal memuat struktur proyek dan konfigurasi Gradle.
- **Commit:** `5a51ada` inisialisasi proyek Android GlowPOS (Empty Activity, Jetpack Compose, Kotlin, minSdk 26)
- **Rencana lanjutan:** mulai dari backend, lalu frontend.

### Minggu 4 (rencana)
- **Backend:** inisialisasi proyek Express dengan Sequelize dan PostgreSQL, koneksi database, struktur routes–controller–service, autentikasi register, login, refresh token, dan logout (JWT).
- **Frontend:** struktur MVVM dan Clean Architecture (data, domain, presentation), Navigation Compose, tema Material 3, dan halaman Login serta Register.

### Minggu 5 (rencana)
- **Backend:** CRUD kategori dan produk, unggah foto produk, serta endpoint keranjang dan checkout.
- **Frontend:** halaman Dashboard, Kategori, dan Produk, lalu koneksi ke API.

### Minggu 6 (rencana)
- **Backend:** endpoint nota dan laporan, termasuk hitung ulang dan ekspor CSV.
- **Frontend:** halaman Kasir, Pembayaran, Nota, Laporan, dan File Export, lalu pengujian dan finalisasi README.

*(Jadwal minggu 4 sampai 6 mengikuti sisa waktu proyek. Sesuaikan tanggalnya setelah jadwal pasti ditentukan.)*

## 5. Langkah Instalasi

### Database
1. Pasang PostgreSQL 18 dan pgAdmin 4.
2. Buat database `glowpos`.

### Backend (0237_API_GlowPOS)
1. Pasang Node.js 22.14.0.
2. Jalankan `npm install`.
3. Salin `.env.example` menjadi `.env`, lalu isi password database dan JWT secret. File `.env` tidak di-commit.
4. Jalankan `npm run dev` (server di `http://localhost:3000/api`).

### Aplikasi Android (0237_GlowPOS)
1. Buka proyek di Android Studio.
2. Pastikan emulator berjalan (Android 8.0 / API 26 ke atas).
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
