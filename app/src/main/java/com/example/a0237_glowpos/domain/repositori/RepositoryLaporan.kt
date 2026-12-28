package com.example.a0237_glowpos.domain.repositori

import com.example.a0237_glowpos.domain.model.Laporan
import com.example.a0237_glowpos.domain.model.RingkasanLaporan

// Kontrak CRUDS laporan di lapisan domain (Clean Architecture)
interface RepositoryLaporan {

    // LAP-04 (Read) dan LAP-08 (Search). jenis "HARIAN", "BULANAN", atau null untuk semua
    suspend fun getDataLaporan(cari: String?, jenis: String?): List<RingkasanLaporan>

    // LAP-04: seluruh isi satu laporan
    suspend fun getSatuLaporan(id: Int): Laporan

    // LAP-01 s.d. LAP-03 (Create): server menghitung dan menyimpan laporan
    suspend fun postDataLaporan(jenis: String, periode: String): Laporan

    // LAP-05 (Update): hanya judul
    suspend fun editJudulLaporan(id: Int, judul: String): Laporan

    // LAP-06: hitung ulang dengan data transaksi terbaru
    suspend fun hitungUlangLaporan(id: Int): Laporan

    // LAP-07 (Delete)
    suspend fun hapusSatuLaporan(id: Int)
}
