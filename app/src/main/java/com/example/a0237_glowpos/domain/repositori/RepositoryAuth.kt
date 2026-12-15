package com.example.a0237_glowpos.domain.repositori

import com.example.a0237_glowpos.domain.model.Pengguna

// Kontrak autentikasi di lapisan domain (Clean Architecture).
// ViewModel hanya mengenal interface ini, bukan Retrofit atau DataStore
interface RepositoryAuth {

    // AUTH-01 s.d. AUTH-06
    suspend fun register(
        namaOwner: String,
        namaToko: String,
        email: String,
        password: String,
        konfirmasiPassword: String
    ): Result<Unit>

    // AUTH-07, AUTH-08: login lalu menyimpan access token dan refresh token
    suspend fun login(email: String, password: String): Result<Unit>

    // AUTH-13
    suspend fun profil(): Result<Pengguna>

    // AUTH-12: menonaktifkan refresh token di server lalu menghapus token
    suspend fun logout(): Result<Unit>

    // AUTH-11: apakah ada token tersimpan saat aplikasi dibuka
    suspend fun sudahLogin(): Boolean
}