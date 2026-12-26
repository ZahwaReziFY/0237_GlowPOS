package com.example.a0237_glowpos.presentation.view

import java.util.Locale

// Menampilkan uang dalam format Rupiah, contoh 85000 -> "Rp85.000" (UMUM-07)
fun formatRupiah(nilai: Long): String {
    val angka = String.format(Locale.US, "%,d", nilai).replace(',', '.')
    return "Rp$angka"
}
