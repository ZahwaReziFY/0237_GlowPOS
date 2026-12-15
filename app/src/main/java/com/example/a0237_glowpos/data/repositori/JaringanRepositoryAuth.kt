package com.example.a0237_glowpos.data.repositori

import com.example.a0237_glowpos.data.apiservice.ServiceApiGlowPOS
import com.example.a0237_glowpos.data.modeldata.RequestLogin
import com.example.a0237_glowpos.data.modeldata.RequestRefreshToken
import com.example.a0237_glowpos.data.modeldata.RequestRegister
import com.example.a0237_glowpos.data.modeldata.keDomain
import com.example.a0237_glowpos.domain.model.Pengguna
import com.example.a0237_glowpos.domain.repositori.RepositoryAuth

// Implementasi RepositoryAuth yang memanggil REST API (lapisan data)
class JaringanRepositoryAuth(
    private val serviceApi: ServiceApiGlowPOS,
    private val preferensiSesi: PreferensiSesi
) : RepositoryAuth {

    override suspend fun register(
        namaOwner: String,
        namaToko: String,
        email: String,
        password: String,
        konfirmasiPassword: String
    ): Result<Unit> = panggilApi {
        val response = serviceApi.register(
            RequestRegister(namaOwner, namaToko, email, password, konfirmasiPassword)
        )
        if (!response.isSuccessful) throw Exception(ambilPesanError(response))
        Unit
    }

    override suspend fun login(email: String, password: String): Result<Unit> = panggilApi {
        val response = serviceApi.login(RequestLogin(email, password))
        val token = response.body()?.data
        if (!response.isSuccessful || token == null) throw Exception(ambilPesanError(response))

        // Simpan access token dan refresh token di DataStore (AUTH-08)
        preferensiSesi.simpanSesi(token.accessToken, token.refreshToken)
    }

    override suspend fun profil(): Result<Pengguna> = panggilApi {
        val response = serviceApi.profil()
        val data = response.body()?.data
        if (!response.isSuccessful || data == null) throw Exception(ambilPesanError(response))
        data.keDomain()
    }

    override suspend fun logout(): Result<Unit> = panggilApi {
        // Server menonaktifkan refresh token (AUTH-12). Jika server tidak bisa
        // dihubungi, panggilApi mengembalikan "Tidak dapat terhubung ke server"
        // dan token di aplikasi tidak dihapus
        val refreshToken = preferensiSesi.refreshTokenSaatIni
        if (!refreshToken.isNullOrBlank()) {
            serviceApi.logout(RequestRefreshToken(refreshToken))
        }

        // Lalu aplikasi menghapus token yang tersimpan
        preferensiSesi.hapusSesi()
    }

    override suspend fun sudahLogin(): Boolean {
        preferensiSesi.muatSesi()
        return !preferensiSesi.refreshTokenSaatIni.isNullOrBlank()
    }
}