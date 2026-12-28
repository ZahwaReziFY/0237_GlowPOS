package com.example.a0237_glowpos.data.repositori

import com.example.a0237_glowpos.data.apiservice.ServiceApiGlowPOS
import com.example.a0237_glowpos.data.modeldata.RequestBatalNota
import com.example.a0237_glowpos.data.modeldata.toNota
import com.example.a0237_glowpos.data.modeldata.toRingkasanNota
import com.example.a0237_glowpos.domain.model.Nota
import com.example.a0237_glowpos.domain.model.RingkasanNota
import com.example.a0237_glowpos.domain.repositori.RepositoryNota

// Implementasi RepositoryNota yang memanggil REST API (lapisan data)
class JaringanRepositoryNota(
    private val serviceApi: ServiceApiGlowPOS
) : RepositoryNota {

    override suspend fun getDataNota(cari: String?, status: String?): List<RingkasanNota> {
        val response = serviceApi.getNota(cari, status)
        val data = response.body()?.data
        if (!response.isSuccessful || data == null) throw Exception(ambilPesanError(response))
        return data.map { it.toRingkasanNota() }
    }

    override suspend fun getSatuNota(id: Int): Nota {
        val response = serviceApi.getSatuNota(id)
        val data = response.body()?.data
        if (!response.isSuccessful || data == null) throw Exception(ambilPesanError(response))
        return data.toNota()
    }

    override suspend fun batalkanNota(id: Int, alasanBatal: String): Nota {
        val response = serviceApi.putBatalNota(id, RequestBatalNota(alasanBatal))
        val data = response.body()?.data
        if (!response.isSuccessful || data == null) throw Exception(ambilPesanError(response))
        return data.toNota()
    }

    override suspend fun hapusSatuNota(id: Int) {
        // Ditolak server untuk nota LUNAS: "Nota lunas tidak dapat dihapus" (NOTA-05)
        val response = serviceApi.deleteNota(id)
        if (!response.isSuccessful) throw Exception(ambilPesanError(response))
    }
}
