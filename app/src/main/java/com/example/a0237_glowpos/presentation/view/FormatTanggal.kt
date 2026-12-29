package com.example.a0237_glowpos.presentation.view

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.a0237_glowpos.R
import com.example.a0237_glowpos.presentation.viewmodel.METODE_QRIS
import com.example.a0237_glowpos.domain.model.JENIS_HARIAN
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

// Tanggal format Indonesia dengan zona waktu WIB (UMUM-07)
// Semua tanggal ditampilkan dan dihitung dalam WIB (UMUM-07)
val ZONA_WIB: ZoneId = ZoneId.of("Asia/Jakarta")
private val lokalIndonesia = Locale.forLanguageTag("id-ID")
private val pemformatTanggalWaktu = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", lokalIndonesia)
private val pemformatTanggal = DateTimeFormatter.ofPattern("dd MMM yyyy", lokalIndonesia)
private val pemformatBulan = DateTimeFormatter.ofPattern("MMMM yyyy", lokalIndonesia)

// Contoh "2026-12-01T07:20:00.000Z" -> "01 Des 2026, 14:20"
fun formatTanggalWaktu(iso: String?): String {
    if (iso.isNullOrBlank()) return "-"
    return try {
        Instant.parse(iso).atZone(ZONA_WIB).format(pemformatTanggalWaktu)
    } catch (e: Exception) {
        iso
    }
}

// "CASH" ditampilkan "Tunai", "QRIS" tetap "QRIS"
@Composable
fun labelMetode(metode: String): String =
    stringResource(if (metode == METODE_QRIS) R.string.qris else R.string.tunai)

// Contoh LocalDate 2026-12-01 -> "01 Des 2026"
fun formatTanggal(tanggal: LocalDate): String = tanggal.format(pemformatTanggal)

// Contoh YearMonth 2026-11 -> "November 2026"
fun formatBulan(bulan: YearMonth): String = bulan.format(pemformatBulan)

// Periode laporan: harian "01 Des 2026", bulanan "November 2026" (LAP-04)
fun formatPeriode(jenis: String, tanggalMulai: String): String {
    return try {
        val tanggal = LocalDate.parse(tanggalMulai)
        if (jenis == JENIS_HARIAN) formatTanggal(tanggal) else formatBulan(YearMonth.from(tanggal))
    } catch (e: Exception) {
        tanggalMulai
    }
}

// "HARIAN" ditampilkan "Harian", "BULANAN" ditampilkan "Bulanan"
@Composable
fun labelJenis(jenis: String): String =
    stringResource(if (jenis == JENIS_HARIAN) R.string.harian else R.string.bulanan)

// Tanggal file disimpan, contoh "01 Des 2026" (FILE-03)
fun formatTanggalDariMillis(millis: Long): String =
    Instant.ofEpochMilli(millis).atZone(ZONA_WIB).toLocalDate().format(pemformatTanggal)
