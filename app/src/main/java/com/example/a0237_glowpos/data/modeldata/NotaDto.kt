package com.example.a0237_glowpos.data.modeldata

import com.example.a0237_glowpos.domain.model.ItemNota
import com.example.a0237_glowpos.domain.model.Nota
import com.example.a0237_glowpos.domain.model.RingkasanNota
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// ---------- Request ----------

// PUT /nota/:id/batal (NOTA-04)
@Serializable
data class RequestBatalNota(
    @SerialName("alasan_batal") val alasanBatal: String
)

// ---------- Response (isi "data") ----------

// Satu baris di GET /nota (NOTA-02)
@Serializable
data class RingkasanNotaDto(
    val id: Int = 0,
    @SerialName("nomor_nota") val nomorNota: String = "",
    @SerialName("tanggal_transaksi") val tanggalTransaksi: String = "",
    @SerialName("total_harga") val totalHarga: Int = 0,
    @SerialName("metode_pembayaran") val metodePembayaran: String = "",
    val status: String = ""
)

// GET /nota/:id, PUT /nota/:id/batal, dan hasil checkout (NOTA-03, KSR-10)
@Serializable
data class NotaDto(
    val id: Int = 0,
    @SerialName("nomor_nota") val nomorNota: String = "",
    val status: String = "",
    @SerialName("metode_pembayaran") val metodePembayaran: String = "",
    @SerialName("total_harga") val totalHarga: Int = 0,
    @SerialName("uang_diterima") val uangDiterima: Int = 0,
    val kembalian: Int = 0,
    @SerialName("tanggal_transaksi") val tanggalTransaksi: String = "",
    @SerialName("alasan_batal") val alasanBatal: String? = null,
    @SerialName("tanggal_batal") val tanggalBatal: String? = null,
    val items: List<ItemNotaDto> = emptyList()
)

@Serializable
data class ItemNotaDto(
    val id: Int = 0,
    @SerialName("nama_produk") val namaProduk: String = "",
    val merek: String = "",
    @SerialName("harga_jual") val hargaJual: Int = 0,
    val jumlah: Int = 0,
    val subtotal: Int = 0
)

// Mengubah data dari API menjadi model domain
fun RingkasanNotaDto.toRingkasanNota() = RingkasanNota(
    id = id,
    nomorNota = nomorNota,
    tanggalTransaksi = tanggalTransaksi,
    totalHarga = totalHarga,
    metodePembayaran = metodePembayaran,
    status = status
)

fun NotaDto.toNota() = Nota(
    id = id,
    nomorNota = nomorNota,
    status = status,
    metodePembayaran = metodePembayaran,
    totalHarga = totalHarga,
    uangDiterima = uangDiterima,
    kembalian = kembalian,
    tanggalTransaksi = tanggalTransaksi,
    alasanBatal = alasanBatal,
    tanggalBatal = tanggalBatal,
    items = items.map { it.toItemNota() }
)

fun ItemNotaDto.toItemNota() = ItemNota(
    id = id,
    namaProduk = namaProduk,
    merek = merek,
    hargaJual = hargaJual,
    jumlah = jumlah,
    subtotal = subtotal
)
