package com.example.a0237_glowpos.data.modeldata

import com.example.a0237_glowpos.domain.model.Produk
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// ---------- Response (isi "data") ----------

// Satu produk beserta kategorinya (PRD-04, PRD-05)
@Serializable
data class ProdukDto(
    val id: Int = 0,
    @SerialName("kategori_id") val kategoriId: Int = 0,
    @SerialName("nama_produk") val namaProduk: String = "",
    val merek: String = "",
    val ukuran: String? = null,
    @SerialName("harga_modal") val hargaModal: Int = 0,
    @SerialName("harga_jual") val hargaJual: Int = 0,
    val stok: Int = 0,
    // Contoh "uploads/produk-1797320774420-d08a55d6.png"
    @SerialName("foto_url") val fotoUrl: String? = null,
    val kategori: KategoriProdukDto? = null
)

// Kategori yang disertakan di setiap produk, untuk badge kategori (PRD-04)
@Serializable
data class KategoriProdukDto(
    val id: Int = 0,
    @SerialName("nama_kategori") val namaKategori: String = ""
)

// Mengubah data dari API menjadi model domain.
// baseUrl dipakai supaya foto bisa dibuka, contoh "http://10.0.2.2:3000/api/uploads/..."
fun ProdukDto.toProduk(baseUrl: String) = Produk(
    id = id,
    kategoriId = kategoriId,
    namaKategori = kategori?.namaKategori ?: "",
    namaProduk = namaProduk,
    merek = merek,
    ukuran = ukuran,
    hargaModal = hargaModal,
    hargaJual = hargaJual,
    stok = stok,
    fotoUrl = fotoUrl?.let { baseUrl + it }
)
