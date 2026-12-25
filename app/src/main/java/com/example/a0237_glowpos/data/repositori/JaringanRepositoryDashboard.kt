package com.example.a0237_glowpos.data.repositori

import com.example.a0237_glowpos.data.apiservice.ServiceApiGlowPOS
import com.example.a0237_glowpos.data.modeldata.keDomain
import com.example.a0237_glowpos.domain.model.RingkasanDashboard
import com.example.a0237_glowpos.domain.repositori.RepositoryDashboard

// Implementasi RepositoryDashboard yang memanggil REST API (lapisan data)
class JaringanRepositoryDashboard(
    private val serviceApi: ServiceApiGlowPOS
) : RepositoryDashboard {

    override suspend fun ambilDashboard(): Result<RingkasanDashboard> = panggilApi {
        val response = serviceApi.dashboard()
        val data = response.body()?.data
        if (!response.isSuccessful || data == null) throw Exception(ambilPesanError(response))
        data.keDomain()
    }
}
