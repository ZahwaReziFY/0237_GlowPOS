package com.example.a0237_glowpos.presentation.view

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.a0237_glowpos.R
import com.example.a0237_glowpos.presentation.viewmodel.METODE_QRIS
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

// Tanggal format Indonesia dengan zona waktu WIB (UMUM-07)
private val zonaWib = ZoneId.of("Asia/Jakarta")
private val pemformatTanggalWaktu =
    DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"))

// Contoh "2026-12-01T07:20:00.000Z" -> "01 Des 2026, 14:20"
fun formatTanggalWaktu(iso: String?): String {
    if (iso.isNullOrBlank()) return "-"
    return try {
        Instant.parse(iso).atZone(zonaWib).format(pemformatTanggalWaktu)
    } catch (e: Exception) {
        iso
    }
}

// "CASH" ditampilkan "Tunai", "QRIS" tetap "QRIS"
@Composable
fun labelMetode(metode: String): String =
    stringResource(if (metode == METODE_QRIS) R.string.qris else R.string.tunai)
