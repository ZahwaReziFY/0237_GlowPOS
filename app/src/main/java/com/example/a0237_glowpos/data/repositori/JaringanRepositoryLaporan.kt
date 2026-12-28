package com.example.a0237_glowpos.data.repositori

import com.example.a0237_glowpos.data.apiservice.ServiceApiGlowPOS
import com.example.a0237_glowpos.data.modeldata.LaporanDto
import com.example.a0237_glowpos.data.modeldata.RequestBuatLaporan
import com.example.a0237_glowpos.data.modeldata.RequestUbahJudul
import com.example.a0237_glowpos.data.modeldata.ResponseApi
import com.example.a0237_glowpos.data.modeldata.toLaporan
import com.example.a0237_glowpos.data.modeldata.toRingkasanLaporan
import com.example.a0237_glowpos.domain.model.Laporan
import com.example.a0237_glowpos.domain.model.RingkasanLaporan
import com.example.a0237_glowpos.domain.repositori.RepositoryLaporan
import retrofit2.Response

// Implementasi RepositoryLaporan yang memanggil REST API (lapisan data)
class JaringanRepositoryLaporan(
    private val serviceApi: ServiceApiGlowPOS
) : RepositoryLaporan {

    override suspend fun getDataLaporan(cari: String?, jenis: String?): List<RingkasanLaporan> {
        val response = serviceApi.getLaporan(cari, jenis)
        val data = response.body()?.data
        if (!response.isSuccessful || data == null) throw Exception(ambilPesanError(response))
        return data.map { it.toRingkasanLaporan() }
    }

    override suspend fun getSatuLaporan(id: Int): Laporan =
        ambilLaporan(serviceApi.getSatuLaporan(id))

    // Contoh pesan gagal: "Periode tidak boleh di masa depan",
    // "Laporan untuk periode ini sudah ada" (LAP-01)
    override suspend fun postDataLaporan(jenis: String, periode: String): Laporan =
        ambilLaporan(serviceApi.postLaporan(RequestBuatLaporan(jenis, periode)))

    override suspend fun editJudulLaporan(id: Int, judul: String): Laporan =
        ambilLaporan(serviceApi.putLaporan(id, RequestUbahJudul(judul)))

    override suspend fun hitungUlangLaporan(id: Int): Laporan =
        ambilLaporan(serviceApi.postHitungUlangLaporan(id))

    override suspend fun hapusSatuLaporan(id: Int) {
        val response = serviceApi.deleteLaporan(id)
        if (!response.isSuccessful) throw Exception(ambilPesanError(response))
    }

    private fun ambilLaporan(response: Response<ResponseApi<LaporanDto>>): Laporan {
        val data = response.body()?.data
        if (!response.isSuccessful || data == null) throw Exception(ambilPesanError(response))
        return data.toLaporan()
    }
}
