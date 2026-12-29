package com.example.a0237_glowpos.domain.model

// Status nota yang tersimpan di server (NOTA-02)
const val STATUS_LUNAS = "LUNAS"
const val STATUS_BATAL = "BATAL"

// Satu baris di Riwayat Nota (NOTA-02)
data class RingkasanNota(
    val id: Int,
    val nomorNota: String,
    // Waktu dalam format ISO 8601 (UTC), ditampilkan dalam WIB (UMUM-07)
    val tanggalTransaksi: String,
    val totalHarga: Int,
    val metodePembayaran: String,
    val status: String
)

// Detail nota (NOTA-03), juga ditampilkan setelah checkout (KSR-10)
data class Nota(
    val id: Int,
    val nomorNota: String,
    val status: String,
    val metodePembayaran: String,
    val totalHarga: Int,
    val uangDiterima: Int,
    val kembalian: Int,
    val tanggalTransaksi: String,
    val alasanBatal: String?,
    val tanggalBatal: String?,
    val items: List<ItemNota>
)

// Salinan data produk di nota: nama, merek, harga, jumlah, subtotal (NOTA-03)
data class ItemNota(
    val id: Int,
    val namaProduk: String,
    val merek: String,
    val hargaJual: Int,
    val jumlah: Int,
    val subtotal: Int
)
