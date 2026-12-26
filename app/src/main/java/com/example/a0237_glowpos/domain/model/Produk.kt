package com.example.a0237_glowpos.domain.model

// Produk skincare (SRS 3.4, Tabel 10 kamus data)
data class Produk(
    val id: Int,
    val kategoriId: Int,
    val namaKategori: String,
    val namaProduk: String,
    val merek: String,
    val ukuran: String?,
    val hargaModal: Int,
    val hargaJual: Int,
    val stok: Int,
    // Alamat lengkap foto di server, null jika produk tidak punya foto (PRD-04)
    val fotoUrl: String?
)

// Data yang dikirim saat menambah atau mengubah produk (PRD-01, PRD-06)
data class InputProduk(
    val namaProduk: String,
    val merek: String,
    val kategoriId: Int,
    val ukuran: String?,
    val hargaModal: Int,
    val hargaJual: Int,
    val stok: Int
)

// Foto yang dipilih dari galeri (PRD-03)
class FotoProduk(
    val bytes: ByteArray,
    val mimeType: String
)
