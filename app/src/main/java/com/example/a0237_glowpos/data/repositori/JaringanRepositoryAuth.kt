package com.example.a0237_glowpos.data.repositori

import com.example.a0237_glowpos.data.apiservice.ServiceApiGlowPOS
import com.example.a0237_glowpos.data.modeldata.RequestLogin
import com.example.a0237_glowpos.data.modeldata.RequestRefreshToken
import com.example.a0237_glowpos.data.modeldata.RequestRegister
import com.example.a0237_glowpos.data.modeldata.toPengguna
import com.example.a0237_glowpos.domain.model.Pengguna
import com.example.a0237_glowpos.domain.repositori.RepositoryAuth

// Implementasi RepositoryAuth yang memanggil REST API (lapisan data)
class JaringanRepositoryAuth(
    private val serviceApi: ServiceApiGlowPOS,
    private val preferensiSesi: PreferensiSesi
) : RepositoryAuth {

    override suspend fun postRegister(
        namaOwner: String,
        namaToko: String,
        email: String,
        password: String,
        konfirmasiPassword: String
    ) {
        val response = serviceApi.register(
            RequestRegister(namaOwner, namaToko, email, password, konfirmasiPassword)
        )
        if (!response.isSuccessful) throw Exception(ambilPesanError(response))
    }

    override suspend fun postLogin(email: String, password: String) {
        val response = serviceApi.login(RequestLogin(email, password))
        val token = response.body()?.data
        if (!response.isSuccessful || token == null) throw Exception(ambilPesanError(response))

        // Simpan access token dan refresh token di DataStore (AUTH-08)
        preferensiSesi.simpanSesi(token.accessToken, token.refreshToken)
    }

    override suspend fun getProfil(): Pengguna {
        val response = serviceApi.profil()
        val data = response.body()?.data
        if (!response.isSuccessful || data == null) throw Exception(ambilPesanError(response))
        return data.toPengguna()
    }

    override suspend fun postLogout() {
        // Server menonaktifkan refresh token (AUTH-12). Jika server tidak bisa
        // dihubungi, IOException dilempar sebelum token dihapus,
        // jadi pemilik tetap login
        val refreshToken = preferensiSesi.refreshTokenSaatIni
        if (!refreshToken.isNullOrBlank()) {
            serviceApi.logout(RequestRefreshToken(refreshToken))
        }

        // Lalu aplikasi menghapus token yang tersimpan
        preferensiSesi.hapusSesi()
    }

    override suspend fun cekSudahLogin(): Boolean {
        preferensiSesi.loadSesi()
        return !preferensiSesi.refreshTokenSaatIni.isNullOrBlank()
    }
}
