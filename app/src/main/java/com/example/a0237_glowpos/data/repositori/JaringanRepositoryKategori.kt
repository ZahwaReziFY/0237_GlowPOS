package com.example.a0237_glowpos.data.repositori

import com.example.a0237_glowpos.data.apiservice.ServiceApiGlowPOS
import com.example.a0237_glowpos.data.modeldata.RequestKategori
import com.example.a0237_glowpos.data.modeldata.toKategori
import com.example.a0237_glowpos.domain.model.Kategori
import com.example.a0237_glowpos.domain.repositori.RepositoryKategori

// Implementasi RepositoryKategori yang memanggil REST API (lapisan data)
class JaringanRepositoryKategori(
    private val serviceApi: ServiceApiGlowPOS
) : RepositoryKategori {

    override suspend fun getDataKategori(cari: String?): List<Kategori> {
        val response = serviceApi.getKategori(cari)
        val data = response.body()?.data
        if (!response.isSuccessful || data == null) throw Exception(ambilPesanError(response))
        return data.map { it.toKategori() }
    }

    override suspend fun getSatuKategori(id: Int): Kategori {
        val response = serviceApi.getSatuKategori(id)
        val data = response.body()?.data
        if (!response.isSuccessful || data == null) throw Exception(ambilPesanError(response))
        return data.toKategori()
    }

    override suspend fun postDataKategori(namaKategori: String, deskripsi: String?) {
        val response = serviceApi.postKategori(RequestKategori(namaKategori, deskripsi))
        if (!response.isSuccessful) throw Exception(ambilPesanError(response))
    }

    override suspend fun editSatuKategori(id: Int, namaKategori: String, deskripsi: String?) {
        val response = serviceApi.putKategori(id, RequestKategori(namaKategori, deskripsi))
        if (!response.isSuccessful) throw Exception(ambilPesanError(response))
    }

    override suspend fun hapusSatuKategori(id: Int) {
        // Ditolak server jika masih digunakan produk:
        // "Kategori masih digunakan oleh produk" (KAT-04)
        val response = serviceApi.deleteKategori(id)
        if (!response.isSuccessful) throw Exception(ambilPesanError(response))
    }
}
