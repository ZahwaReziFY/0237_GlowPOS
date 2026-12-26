package com.example.a0237_glowpos.domain.model

// Kategori produk, contoh "Sunscreen" (SRS 3.3, Tabel 9 kamus data)
data class Kategori(
    val id: Int,
    val namaKategori: String,
    val deskripsi: String?,
    val jumlahProduk: Int
)
