package com.example.a0237_glowpos.data.modeldata

import com.example.a0237_glowpos.domain.model.Laporan
import com.example.a0237_glowpos.domain.model.ProdukTerlaris
import com.example.a0237_glowpos.domain.model.RingkasanLaporan
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// ---------- Request ----------

// POST /laporan (LAP-01). periode "YYYY-MM-DD" untuk HARIAN, "YYYY-MM" untuk BULANAN
@Serializable
data class RequestBuatLaporan(
    val jenis: String,
    val periode: String
)

// PUT /laporan/:id (LAP-05): hanya judul yang bisa diubah
@Serializable
data class RequestUbahJudul(
    val judul: String
)

// ---------- Response (isi "data") ----------

// Satu baris di GET /laporan (LAP-04)
@Serializable
data class RingkasanLaporanDto(
    val id: Int = 0,
    val judul: String = "",
    val jenis: String = "",
    @SerialName("tanggal_mulai") val tanggalMulai: String = "",
    @SerialName("tanggal_selesai") val tanggalSelesai: String = "",
    @SerialName("total_omzet") val totalOmzet: Long = 0
)

// GET /laporan/:id, POST /laporan, PUT /laporan/:id, POST /laporan/:id/hitung-ulang
@Serializable
data class LaporanDto(
    val id: Int = 0,
    val judul: String = "",
    val jenis: String = "",
    @SerialName("tanggal_mulai") val tanggalMulai: String = "",
    @SerialName("tanggal_selesai") val tanggalSelesai: String = "",
    @SerialName("total_omzet") val totalOmzet: Long = 0,
    @SerialName("total_laba") val totalLaba: Long = 0,
    @SerialName("jumlah_transaksi") val jumlahTransaksi: Int = 0,
    @SerialName("jumlah_item_terjual") val jumlahItemTerjual: Int = 0,
    @SerialName("produk_terlaris") val produkTerlaris: List<ProdukTerlarisDto> = emptyList(),
    @SerialName("dihitung_pada") val dihitungPada: String = ""
)

@Serializable
data class ProdukTerlarisDto(
    @SerialName("nama_produk") val namaProduk: String = "",
    val merek: String = "",
    val jumlah: Int = 0
)

// Mengubah data dari API menjadi model domain
fun RingkasanLaporanDto.toRingkasanLaporan() = RingkasanLaporan(
    id = id,
    judul = judul,
    jenis = jenis,
    tanggalMulai = tanggalMulai,
    tanggalSelesai = tanggalSelesai,
    totalOmzet = totalOmzet
)

fun LaporanDto.toLaporan() = Laporan(
    id = id,
    judul = judul,
    jenis = jenis,
    tanggalMulai = tanggalMulai,
    tanggalSelesai = tanggalSelesai,
    totalOmzet = totalOmzet,
    totalLaba = totalLaba,
    jumlahTransaksi = jumlahTransaksi,
    jumlahItemTerjual = jumlahItemTerjual,
    produkTerlaris = produkTerlaris.map { it.toProdukTerlaris() },
    dihitungPada = dihitungPada
)

fun ProdukTerlarisDto.toProdukTerlaris() = ProdukTerlaris(
    namaProduk = namaProduk,
    merek = merek,
    jumlah = jumlah
)
