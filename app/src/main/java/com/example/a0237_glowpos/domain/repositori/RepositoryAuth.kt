package com.example.a0237_glowpos.domain.repositori

import com.example.a0237_glowpos.domain.model.Pengguna

// Kontrak autentikasi di lapisan domain (Clean Architecture).
// ViewModel hanya mengenal interface ini, bukan Retrofit atau DataStore.
// Jika gagal, fungsi melempar Exception berisi pesan dari server,
// atau IOException jika server tidak bisa dihubungi
interface RepositoryAuth {

    // AUTH-01 s.d. AUTH-06
    suspend fun postRegister(
        namaOwner: String,
        namaToko: String,
        email: String,
        password: String,
        konfirmasiPassword: String
    )

    // AUTH-07, AUTH-08: login lalu menyimpan access token dan refresh token
    suspend fun postLogin(email: String, password: String)

    // AUTH-13
    suspend fun getProfil(): Pengguna

    // AUTH-12: menonaktifkan refresh token di server lalu menghapus token
    suspend fun postLogout()

    // AUTH-11: apakah ada token tersimpan saat aplikasi dibuka
    suspend fun cekSudahLogin(): Boolean
}
