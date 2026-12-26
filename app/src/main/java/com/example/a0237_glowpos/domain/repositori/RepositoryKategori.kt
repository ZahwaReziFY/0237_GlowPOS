package com.example.a0237_glowpos.domain.repositori

import com.example.a0237_glowpos.domain.model.Kategori

// Kontrak CRUDS kategori di lapisan domain (Clean Architecture)
interface RepositoryKategori {

    // KAT-02 (Read) dan KAT-05 (Search). cari = null berarti tampilkan semua
    suspend fun getDataKategori(cari: String?): List<Kategori>

    // Mengambil satu kategori untuk form edit
    suspend fun getSatuKategori(id: Int): Kategori

    // KAT-01 (Create)
    suspend fun postDataKategori(namaKategori: String, deskripsi: String?)

    // KAT-03 (Update)
    suspend fun editSatuKategori(id: Int, namaKategori: String, deskripsi: String?)

    // KAT-04 (Delete)
    suspend fun hapusSatuKategori(id: Int)
}
