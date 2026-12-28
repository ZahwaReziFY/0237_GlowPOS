package com.example.a0237_glowpos.domain.model

// File CSV hasil export laporan di penyimpanan aplikasi (SRS 3.8, FILE-03)
data class FileExport(
    val namaFile: String,
    // "HARIAN" atau "BULANAN", dibaca dari nama file
    val jenis: String,
    val ukuranByte: Long,
    // Waktu file disimpan (millisecond sejak 1970)
    val disimpanPada: Long
)
