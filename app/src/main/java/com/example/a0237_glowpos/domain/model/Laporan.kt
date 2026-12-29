package com.example.a0237_glowpos.domain.model

// Jenis laporan yang dikirim ke server (LAP-01)
const val JENIS_HARIAN = "HARIAN"
const val JENIS_BULANAN = "BULANAN"

// Satu baris di Daftar Laporan: judul, jenis, periode, total omzet (LAP-04)
data class RingkasanLaporan(
    val id: Int,
    val judul: String,
    // "HARIAN" atau "BULANAN"
    val jenis: String,
    // Format "YYYY-MM-DD"
    val tanggalMulai: String,
    val tanggalSelesai: String,
    val totalOmzet: Long
)

// Seluruh isi laporan (LAP-03, LAP-04)
data class Laporan(
    val id: Int,
    val judul: String,
    val jenis: String,
    val tanggalMulai: String,
    val tanggalSelesai: String,
    val totalOmzet: Long,
    val totalLaba: Long,
    val jumlahTransaksi: Int,
    val jumlahItemTerjual: Int,
    val produkTerlaris: List<ProdukTerlaris>,
    // Waktu perhitungan dalam format ISO 8601 (UTC)
    val dihitungPada: String
)

// Salah satu dari 5 produk terlaris: nama, merek, jumlah terjual (LAP-03)
data class ProdukTerlaris(
    val namaProduk: String,
    val merek: String,
    val jumlah: Int
)
