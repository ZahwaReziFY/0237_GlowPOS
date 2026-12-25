package com.example.a0237_glowpos.data.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import com.example.a0237_glowpos.domain.model.Pengguna

// ---------- Request ----------

// POST /auth/register (AUTH-01)
@Serializable
data class RequestRegister(
    @SerialName("nama_owner") val namaOwner: String,
    @SerialName("nama_toko") val namaToko: String,
    val email: String,
    val password: String,
    @SerialName("konfirmasi_password") val konfirmasiPassword: String
)

// POST /auth/login (AUTH-07)
@Serializable
data class RequestLogin(
    val email: String,
    val password: String
)

// POST /auth/refresh dan POST /auth/logout (AUTH-09, AUTH-12)
@Serializable
data class RequestRefreshToken(
    @SerialName("refresh_token") val refreshToken: String
)

// ---------- Response (isi "data") ----------

// Hasil login: access token 15 menit dan refresh token 7 hari (AUTH-08)
@Serializable
data class TokenLoginDto(
    @SerialName("access_token") val accessToken: String = "",
    @SerialName("refresh_token") val refreshToken: String = ""
)

// Hasil refresh: access token baru (AUTH-09)
@Serializable
data class AccessTokenDto(
    @SerialName("access_token") val accessToken: String = ""
)

// Hasil register dan GET /auth/profil (AUTH-13)
@Serializable
data class PenggunaDto(
    val id: Int = 0,
    @SerialName("nama_owner") val namaOwner: String = "",
    @SerialName("nama_toko") val namaToko: String = "",
    val email: String = ""
)

// Mengubah data dari API (lapisan data) menjadi model domain
fun PenggunaDto.toPengguna() = Pengguna(
    id = id,
    namaOwner = namaOwner,
    namaToko = namaToko,
    email = email
)