package com.example.a0237_glowpos.data.repositori

import com.example.a0237_glowpos.data.apiservice.ServiceApiGlowPOS
import com.example.a0237_glowpos.data.modeldata.toProduk
import com.example.a0237_glowpos.domain.model.FotoProduk
import com.example.a0237_glowpos.domain.model.InputProduk
import com.example.a0237_glowpos.domain.model.Produk
import com.example.a0237_glowpos.domain.repositori.RepositoryProduk
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody

// Implementasi RepositoryProduk yang memanggil REST API (lapisan data).
// Tambah dan ubah produk dikirim sebagai multipart/form-data karena membawa foto
class JaringanRepositoryProduk(
    private val serviceApi: ServiceApiGlowPOS,
    private val baseUrl: String
) : RepositoryProduk {

    override suspend fun getDataProduk(cari: String?, kategoriId: Int?): List<Produk> {
        val response = serviceApi.getProduk(cari, kategoriId)
        val data = response.body()?.data
        if (!response.isSuccessful || data == null) throw Exception(ambilPesanError(response))
        return data.map { it.toProduk(baseUrl) }
    }

    override suspend fun getSatuProduk(id: Int): Produk {
        val response = serviceApi.getSatuProduk(id)
        val data = response.body()?.data
        if (!response.isSuccessful || data == null) throw Exception(ambilPesanError(response))
        return data.toProduk(baseUrl)
    }

    override suspend fun postDataProduk(input: InputProduk, foto: FotoProduk?) {
        val response = serviceApi.postProduk(
            namaProduk = teks(input.namaProduk),
            merek = teks(input.merek),
            kategoriId = teks(input.kategoriId.toString()),
            ukuran = teks(input.ukuran ?: ""),
            hargaModal = teks(input.hargaModal.toString()),
            hargaJual = teks(input.hargaJual.toString()),
            stok = teks(input.stok.toString()),
            foto = foto?.let { bagianFoto(it) }
        )
        if (!response.isSuccessful) throw Exception(ambilPesanError(response))
    }

    override suspend fun editSatuProduk(id: Int, input: InputProduk, foto: FotoProduk?) {
        // Jika harga diubah saat produk ada di keranjang, server menolak dengan pesan
        // "Harga tidak dapat diubah karena produk sedang ada di keranjang" (PRD-06)
        val response = serviceApi.putProduk(
            id = id,
            namaProduk = teks(input.namaProduk),
            merek = teks(input.merek),
            kategoriId = teks(input.kategoriId.toString()),
            ukuran = teks(input.ukuran ?: ""),
            hargaModal = teks(input.hargaModal.toString()),
            hargaJual = teks(input.hargaJual.toString()),
            stok = teks(input.stok.toString()),
            foto = foto?.let { bagianFoto(it) }
        )
        if (!response.isSuccessful) throw Exception(ambilPesanError(response))
    }

    override suspend fun hapusSatuProduk(id: Int) {
        // Ditolak server jika produk ada di keranjang: "Produk sedang ada di keranjang" (PRD-07)
        val response = serviceApi.deleteProduk(id)
        if (!response.isSuccessful) throw Exception(ambilPesanError(response))
    }

    // Satu kolom teks di multipart/form-data
    private fun teks(nilai: String): RequestBody = nilai.toRequestBody("text/plain".toMediaType())

    // File foto di kolom "foto". Nama file menentukan ekstensi yang dicek server (PRD-03)
    private fun bagianFoto(foto: FotoProduk): MultipartBody.Part {
        val ekstensi = if (foto.mimeType == "image/png") "png" else "jpg"
        val body = foto.bytes.toRequestBody(foto.mimeType.toMediaType())
        return MultipartBody.Part.createFormData("foto", "foto.$ekstensi", body)
    }
}
