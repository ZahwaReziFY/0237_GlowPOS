package com.example.a0237_glowpos.domain.repositori

import com.example.a0237_glowpos.domain.model.FotoProduk
import com.example.a0237_glowpos.domain.model.InputProduk
import com.example.a0237_glowpos.domain.model.Produk

// Kontrak CRUDS produk di lapisan domain (Clean Architecture)
interface RepositoryProduk {

    // PRD-04 (Read) dan PRD-08 (Search + filter kategori).
    // cari = null dan kategoriId = null berarti tampilkan semua
    suspend fun getDataProduk(cari: String?, kategoriId: Int?): List<Produk>

    // PRD-05: semua data satu produk, termasuk harga modal
    suspend fun getSatuProduk(id: Int): Produk

    // PRD-01, PRD-03 (Create). foto = null berarti tanpa foto
    suspend fun postDataProduk(input: InputProduk, foto: FotoProduk?)

    // PRD-06 (Update). foto = null berarti foto lama tidak diganti
    suspend fun editSatuProduk(id: Int, input: InputProduk, foto: FotoProduk?)

    // PRD-07 (Delete)
    suspend fun hapusSatuProduk(id: Int)
}
