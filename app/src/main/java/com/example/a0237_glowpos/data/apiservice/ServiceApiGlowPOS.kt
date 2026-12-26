package com.example.a0237_glowpos.data.apiservice

import com.example.a0237_glowpos.data.modeldata.AccessTokenDto
import com.example.a0237_glowpos.data.modeldata.DashboardDto
import com.example.a0237_glowpos.data.modeldata.KategoriDto
import com.example.a0237_glowpos.data.modeldata.PenggunaDto
import com.example.a0237_glowpos.data.modeldata.RequestKategori
import com.example.a0237_glowpos.data.modeldata.RequestLogin
import com.example.a0237_glowpos.data.modeldata.RequestRefreshToken
import com.example.a0237_glowpos.data.modeldata.RequestRegister
import com.example.a0237_glowpos.data.modeldata.ResponseApi
import com.example.a0237_glowpos.data.modeldata.TokenLoginDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

// Daftar endpoint REST API GlowPOS (SRS Tabel 5).
// Alamat dasar "http://10.0.2.2:3000/api/" diatur di ContainerApp
interface ServiceApiGlowPOS {

    // ---------- Autentikasi (tanpa access token) ----------

    // Mendaftarkan akun owner baru (AUTH-01 s.d. AUTH-06)
    @POST("auth/register")
    suspend fun register(@Body request: RequestRegister): Response<ResponseApi<PenggunaDto>>

    // Login, menerima access token dan refresh token (AUTH-07, AUTH-08)
    @POST("auth/login")
    suspend fun login(@Body request: RequestLogin): Response<ResponseApi<TokenLoginDto>>

    // Meminta access token baru dengan refresh token (AUTH-09)
    @POST("auth/refresh")
    suspend fun refresh(@Body request: RequestRefreshToken): Response<ResponseApi<AccessTokenDto>>

    // ---------- Autentikasi (dengan access token) ----------

    // Menonaktifkan refresh token di server (AUTH-12)
    @POST("auth/logout")
    suspend fun logout(@Body request: RequestRefreshToken): Response<ResponseApi<Unit>>

    // Mengambil profil owner yang sedang login (AUTH-13)
    @GET("auth/profil")
    suspend fun profil(): Response<ResponseApi<PenggunaDto>>

    // ---------- Dashboard ----------

    // Omzet dan transaksi hari ini, serta produk stok menipis (DSB-01, DSB-02)
    @GET("dashboard")
    suspend fun dashboard(): Response<ResponseApi<DashboardDto>>

    // ---------- Kategori ----------

    // Daftar kategori urut abjad dan pencarian nama (KAT-02, KAT-05)
    @GET("kategori")
    suspend fun getKategori(@Query("cari") cari: String?): Response<ResponseApi<List<KategoriDto>>>

    // Satu kategori untuk form edit
    @GET("kategori/{id}")
    suspend fun getSatuKategori(@Path("id") id: Int): Response<ResponseApi<KategoriDto>>

    // Menambah kategori (KAT-01)
    @POST("kategori")
    suspend fun postKategori(@Body request: RequestKategori): Response<ResponseApi<KategoriDto>>

    // Mengubah kategori (KAT-03)
    @PUT("kategori/{id}")
    suspend fun putKategori(
        @Path("id") id: Int,
        @Body request: RequestKategori
    ): Response<ResponseApi<KategoriDto>>

    // Menghapus kategori (KAT-04)
    @DELETE("kategori/{id}")
    suspend fun deleteKategori(@Path("id") id: Int): Response<ResponseApi<Unit>>
}
