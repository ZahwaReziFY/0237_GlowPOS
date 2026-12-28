package com.example.a0237_glowpos.data.modeldata

import com.example.a0237_glowpos.domain.model.ItemKeranjang
import com.example.a0237_glowpos.domain.model.Keranjang
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// ---------- Request ----------

// POST /keranjang/item (KSR-02)
@Serializable
data class RequestTambahItem(
    @SerialName("produk_id") val produkId: Int
)

// PUT /keranjang/item/:id (KSR-04)
@Serializable
data class RequestUbahJumlah(
    val jumlah: Int
)

// POST /keranjang/checkout (KSR-06, KSR-07). uang_diterima null untuk QRIS
@Serializable
data class RequestCheckout(
    @SerialName("metode_pembayaran") val metodePembayaran: String,
    @SerialName("uang_diterima") val uangDiterima: Int?
)

// ---------- Response (isi "data") ----------

// Keranjang aktif. Jika kosong: id null, total 0, items kosong (KSR-03)
@Serializable
data class KeranjangDto(
    val id: Int? = null,
    @SerialName("total_harga") val totalHarga: Int = 0,
    val items: List<ItemKeranjangDto> = emptyList()
)

@Serializable
data class ItemKeranjangDto(
    val id: Int = 0,
    @SerialName("produk_id") val produkId: Int? = null,
    @SerialName("nama_produk") val namaProduk: String = "",
    val merek: String = "",
    @SerialName("harga_jual") val hargaJual: Int = 0,
    val jumlah: Int = 0,
    val subtotal: Int = 0
)

// Mengubah data dari API menjadi model domain
fun KeranjangDto.toKeranjang() = Keranjang(
    id = id,
    totalHarga = totalHarga,
    items = items.map { it.toItemKeranjang() }
)

fun ItemKeranjangDto.toItemKeranjang() = ItemKeranjang(
    id = id,
    produkId = produkId,
    namaProduk = namaProduk,
    merek = merek,
    hargaJual = hargaJual,
    jumlah = jumlah,
    subtotal = subtotal
)
