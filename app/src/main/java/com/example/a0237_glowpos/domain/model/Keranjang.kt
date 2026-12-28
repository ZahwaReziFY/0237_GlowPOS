package com.example.a0237_glowpos.domain.model

// Keranjang aktif = transaksi berstatus PENDING milik user (SRS 3.5, KSR-02, KSR-03)
data class Keranjang(
    val id: Int?,
    val totalHarga: Int,
    val items: List<ItemKeranjang>
)

// Satu item keranjang: nama, merek, harga jual, jumlah, subtotal (KSR-03)
data class ItemKeranjang(
    val id: Int,
    val produkId: Int?,
    val namaProduk: String,
    val merek: String,
    val hargaJual: Int,
    val jumlah: Int,
    val subtotal: Int
)
