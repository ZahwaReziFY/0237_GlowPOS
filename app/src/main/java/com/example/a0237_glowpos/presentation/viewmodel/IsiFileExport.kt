package com.example.a0237_glowpos.presentation.viewmodel

import com.example.a0237_glowpos.domain.model.NAMA_FILE_BULANAN
import com.example.a0237_glowpos.domain.model.NAMA_FILE_HARIAN
import com.example.a0237_glowpos.domain.model.JENIS_HARIAN
import com.example.a0237_glowpos.domain.model.Laporan
import com.example.a0237_glowpos.presentation.view.formatPeriode
import com.example.a0237_glowpos.presentation.view.formatRupiah
import com.example.a0237_glowpos.presentation.view.formatTanggalWaktu
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

// Nama file berisi jenis dan waktu export, supaya file tidak saling menimpa (FILE-02).
// Contoh "Laporan_Harian_2026-12-01_143000.csv"
private val pemformatNamaFile = DateTimeFormatter.ofPattern("yyyy-MM-dd_HHmmss")

fun namaFileExport(jenis: String, waktuExport: ZonedDateTime): String {
    val jenisFile = if (jenis == JENIS_HARIAN) NAMA_FILE_HARIAN else NAMA_FILE_BULANAN
    return "Laporan_${jenisFile}_${waktuExport.format(pemformatNamaFile)}.csv"
}

// FILE-01: isi CSV berupa tabel "Kolom, Nilai" berisi nama toko, judul laporan,
// periode, ringkasan, 5 produk terlaris, dan waktu export (prototype Figma frame 18)
fun barisCsvLaporan(
    laporan: Laporan,
    namaToko: String,
    waktuExport: ZonedDateTime
): List<List<String>> {
    val baris = mutableListOf(
        listOf("Kolom", "Nilai"),
        listOf("Nama toko", namaToko),
        listOf("Judul laporan", laporan.judul),
        listOf("Periode", formatPeriode(laporan.jenis, laporan.tanggalMulai)),
        listOf("Total omzet", formatRupiah(laporan.totalOmzet)),
        listOf("Total laba", formatRupiah(laporan.totalLaba)),
        listOf("Jumlah transaksi", laporan.jumlahTransaksi.toString()),
        listOf("Item terjual", laporan.jumlahItemTerjual.toString())
    )

    if (laporan.produkTerlaris.isEmpty()) {
        baris.add(listOf("Produk terlaris", "Belum ada penjualan"))
    } else {
        laporan.produkTerlaris.forEachIndexed { indeks, produk ->
            baris.add(listOf("Terlaris ${indeks + 1}", "${produk.namaProduk} · ${produk.merek} · ${produk.jumlah}"))
        }
    }

    baris.add(listOf("Waktu export", formatTanggalWaktu(waktuExport.toInstant().toString())))
    return baris
}
