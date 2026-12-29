package com.example.a0237_glowpos.domain.model

// Ringkasan yang ditampilkan di Dashboard (Beranda) (DSB-01, DSB-02)
data class RingkasanDashboard(
    val omzetHariIni: Long,
    val jumlahTransaksiHariIni: Int,
    val stokMenipis: List<ProdukStokMenipis>
)

// Produk dengan stok kurang dari atau sama dengan 5 (DSB-02)
data class ProdukStokMenipis(
    val id: Int,
    val namaProduk: String,
    val merek: String,
    val stok: Int,
    // Alamat lengkap foto di server, null jika produk tidak punya foto
    val fotoUrl: String?
)
