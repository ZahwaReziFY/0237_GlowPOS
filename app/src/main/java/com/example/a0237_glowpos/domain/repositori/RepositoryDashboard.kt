package com.example.a0237_glowpos.domain.repositori

import com.example.a0237_glowpos.domain.model.RingkasanDashboard

// Kontrak Dashboard di lapisan domain (Clean Architecture)
interface RepositoryDashboard {

    // DSB-01, DSB-02: omzet dan transaksi hari ini, serta produk stok menipis
    suspend fun ambilDashboard(): Result<RingkasanDashboard>
}
