package com.example.a0237_glowpos.data.repositori

import com.example.a0237_glowpos.data.apiservice.ServiceApiGlowPOS
import com.example.a0237_glowpos.data.modeldata.KeranjangDto
import com.example.a0237_glowpos.data.modeldata.RequestCheckout
import com.example.a0237_glowpos.data.modeldata.RequestTambahItem
import com.example.a0237_glowpos.data.modeldata.RequestUbahJumlah
import com.example.a0237_glowpos.data.modeldata.ResponseApi
import com.example.a0237_glowpos.data.modeldata.toKeranjang
import com.example.a0237_glowpos.data.modeldata.toNota
import com.example.a0237_glowpos.domain.model.Keranjang
import com.example.a0237_glowpos.domain.model.Nota
import com.example.a0237_glowpos.domain.repositori.RepositoryKeranjang
import retrofit2.Response

// Implementasi RepositoryKeranjang yang memanggil REST API (lapisan data)
class JaringanRepositoryKeranjang(
    private val serviceApi: ServiceApiGlowPOS
) : RepositoryKeranjang {

    override suspend fun getKeranjang(): Keranjang = ambilKeranjang(serviceApi.getKeranjang())

    // Contoh pesan gagal: "Stok habis", "Jumlah melebihi stok tersedia" (KSR-01, KSR-02)
    override suspend fun postItemKeranjang(produkId: Int): Keranjang =
        ambilKeranjang(serviceApi.postItemKeranjang(RequestTambahItem(produkId)))

    override suspend fun editJumlahItem(itemId: Int, jumlah: Int): Keranjang =
        ambilKeranjang(serviceApi.putItemKeranjang(itemId, RequestUbahJumlah(jumlah)))

    override suspend fun hapusItemKeranjang(itemId: Int): Keranjang =
        ambilKeranjang(serviceApi.deleteItemKeranjang(itemId))

    override suspend fun kosongkanKeranjang() {
        val response = serviceApi.deleteKeranjang()
        if (!response.isSuccessful) throw Exception(ambilPesanError(response))
    }

    // Contoh pesan gagal: "Uang diterima kurang dari total",
    // "Stok [nama produk] tidak mencukupi" (KSR-07, KSR-09)
    override suspend fun postCheckout(metodePembayaran: String, uangDiterima: Int?): Nota {
        val response = serviceApi.postCheckout(RequestCheckout(metodePembayaran, uangDiterima))
        val data = response.body()?.data
        if (!response.isSuccessful || data == null) throw Exception(ambilPesanError(response))
        return data.toNota()
    }

    // Setiap perubahan keranjang mengembalikan isi keranjang terbaru
    private fun ambilKeranjang(response: Response<ResponseApi<KeranjangDto>>): Keranjang {
        val data = response.body()?.data
        if (!response.isSuccessful || data == null) throw Exception(ambilPesanError(response))
        return data.toKeranjang()
    }
}
