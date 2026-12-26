package com.example.a0237_glowpos.data.modeldata

import com.example.a0237_glowpos.domain.model.Kategori
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// ---------- Request ----------

// POST /kategori dan PUT /kategori/:id (KAT-01, KAT-03)
@Serializable
data class RequestKategori(
    @SerialName("nama_kategori") val namaKategori: String,
    val deskripsi: String?
)

// ---------- Response (isi "data") ----------

// Satu kategori beserta jumlah produknya (KAT-02)
@Serializable
data class KategoriDto(
    val id: Int = 0,
    @SerialName("nama_kategori") val namaKategori: String = "",
    val deskripsi: String? = null,
    @SerialName("jumlah_produk") val jumlahProduk: Int = 0
)

// Mengubah data dari API (lapisan data) menjadi model domain
fun KategoriDto.toKategori() = Kategori(
    id = id,
    namaKategori = namaKategori,
    deskripsi = deskripsi,
    jumlahProduk = jumlahProduk
)
