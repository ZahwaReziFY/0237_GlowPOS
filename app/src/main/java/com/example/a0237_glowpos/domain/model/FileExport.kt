package com.example.a0237_glowpos.domain.model

// Penanda jenis di nama file, contoh "Laporan_Harian_2026-12-01_143000.csv" (FILE-02)
const val NAMA_FILE_HARIAN = "Harian"
const val NAMA_FILE_BULANAN = "Bulanan"

// File CSV hasil export laporan di penyimpanan aplikasi (SRS 3.8, FILE-03)
data class FileExport(
    val namaFile: String,
    // "HARIAN" atau "BULANAN", dibaca dari nama file
    val jenis: String,
    val ukuranByte: Long,
    // Waktu file disimpan (millisecond sejak 1970)
    val disimpanPada: Long
)
