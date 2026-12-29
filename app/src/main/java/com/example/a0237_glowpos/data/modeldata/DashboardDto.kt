package com.example.a0237_glowpos.data.modeldata

import com.example.a0237_glowpos.domain.model.ProdukStokMenipis
import com.example.a0237_glowpos.domain.model.RingkasanDashboard
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// ---------- Response GET /dashboard (isi "data") ----------

// Omzet dan jumlah transaksi LUNAS hari ini (DSB-01), serta produk stok <= 5 (DSB-02)
@Serializable
data class DashboardDto(
    @SerialName("omzet_hari_ini") val omzetHariIni: Long = 0,
    @SerialName("jumlah_transaksi_hari_ini") val jumlahTransaksiHariIni: Int = 0,
    @SerialName("stok_menipis") val stokMenipis: List<StokMenipisDto> = emptyList()
)

// Satu produk di daftar stok menipis: nama, merek, dan stok (DSB-02), beserta fotonya
@Serializable
data class StokMenipisDto(
    val id: Int = 0,
    @SerialName("nama_produk") val namaProduk: String = "",
    val merek: String = "",
    val stok: Int = 0,
    // Contoh "uploads/produk-1797320774420-d08a55d6.png", null jika tanpa foto
    @SerialName("foto_url") val fotoUrl: String? = null
)

// Mengubah data dari API (lapisan data) menjadi model domain
// baseUrl dipakai supaya foto bisa dibuka, sama seperti di daftar produk
fun DashboardDto.toRingkasanDashboard(baseUrl: String) = RingkasanDashboard(
    omzetHariIni = omzetHariIni,
    jumlahTransaksiHariIni = jumlahTransaksiHariIni,
    stokMenipis = stokMenipis.map { it.toProdukStokMenipis(baseUrl) }
)

fun StokMenipisDto.toProdukStokMenipis(baseUrl: String) = ProdukStokMenipis(
    id = id,
    namaProduk = namaProduk,
    merek = merek,
    stok = stok,
    fotoUrl = fotoUrl?.let { baseUrl + it }
)
