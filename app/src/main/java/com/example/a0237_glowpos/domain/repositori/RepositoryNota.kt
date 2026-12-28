package com.example.a0237_glowpos.domain.repositori

import com.example.a0237_glowpos.domain.model.Nota
import com.example.a0237_glowpos.domain.model.RingkasanNota

// Kontrak riwayat nota di lapisan domain (Clean Architecture)
interface RepositoryNota {

    // NOTA-02 (Read) dan NOTA-06 (Search). status "LUNAS", "BATAL", atau null untuk semua
    suspend fun getDataNota(cari: String?, status: String?): List<RingkasanNota>

    // NOTA-03: detail satu nota
    suspend fun getSatuNota(id: Int): Nota

    // NOTA-04 (Update): batalkan nota LUNAS dengan alasan
    suspend fun batalkanNota(id: Int, alasanBatal: String): Nota

    // NOTA-05 (Delete): hapus nota BATAL
    suspend fun hapusSatuNota(id: Int)
}
