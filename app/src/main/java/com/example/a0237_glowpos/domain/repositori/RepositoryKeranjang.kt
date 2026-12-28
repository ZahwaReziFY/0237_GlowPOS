package com.example.a0237_glowpos.domain.repositori

import com.example.a0237_glowpos.domain.model.Keranjang
import com.example.a0237_glowpos.domain.model.Nota

// Kontrak keranjang dan checkout di lapisan domain (Clean Architecture)
interface RepositoryKeranjang {

    // KSR-03 (Read): keranjang aktif yang tersimpan di server
    suspend fun getKeranjang(): Keranjang

    // KSR-02 (Create): tambah produk, atau jumlah +1 jika sudah ada
    suspend fun postItemKeranjang(produkId: Int): Keranjang

    // KSR-04 (Update): ubah jumlah item
    suspend fun editJumlahItem(itemId: Int, jumlah: Int): Keranjang

    // KSR-05 (Delete): hapus satu item
    suspend fun hapusItemKeranjang(itemId: Int): Keranjang

    // KSR-05 (Delete): kosongkan seluruh keranjang
    suspend fun kosongkanKeranjang()

    // KSR-06 s.d. KSR-10: bayar dan menerima nota.
    // metodePembayaran "CASH" atau "QRIS"; uangDiterima null untuk QRIS
    suspend fun postCheckout(metodePembayaran: String, uangDiterima: Int?): Nota
}
