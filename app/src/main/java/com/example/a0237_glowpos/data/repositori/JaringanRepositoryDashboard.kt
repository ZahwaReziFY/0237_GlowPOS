package com.example.a0237_glowpos.data.repositori

import com.example.a0237_glowpos.data.apiservice.ServiceApiGlowPOS
import com.example.a0237_glowpos.data.modeldata.toRingkasanDashboard
import com.example.a0237_glowpos.domain.model.RingkasanDashboard
import com.example.a0237_glowpos.domain.repositori.RepositoryDashboard

// Implementasi RepositoryDashboard yang memanggil REST API (lapisan data)
class JaringanRepositoryDashboard(
    private val serviceApi: ServiceApiGlowPOS,
    private val baseUrl: String
) : RepositoryDashboard {

    override suspend fun getDataDashboard(): RingkasanDashboard {
        val response = serviceApi.dashboard()
        val data = response.body()?.data
        if (!response.isSuccessful || data == null) throw Exception(ambilPesanError(response))
        return data.toRingkasanDashboard(baseUrl)
    }
}
