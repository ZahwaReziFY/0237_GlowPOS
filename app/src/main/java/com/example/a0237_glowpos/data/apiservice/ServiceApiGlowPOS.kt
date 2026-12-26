package com.example.a0237_glowpos.data.apiservice

import com.example.a0237_glowpos.data.modeldata.AccessTokenDto
import com.example.a0237_glowpos.data.modeldata.DashboardDto
import com.example.a0237_glowpos.data.modeldata.KategoriDto
import com.example.a0237_glowpos.data.modeldata.PenggunaDto
import com.example.a0237_glowpos.data.modeldata.ProdukDto
import com.example.a0237_glowpos.data.modeldata.RequestKategori
import com.example.a0237_glowpos.data.modeldata.RequestLogin
import com.example.a0237_glowpos.data.modeldata.RequestRefreshToken
import com.example.a0237_glowpos.data.modeldata.RequestRegister
import com.example.a0237_glowpos.data.modeldata.ResponseApi
import com.example.a0237_glowpos.data.modeldata.TokenLoginDto
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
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

    // ---------- Produk ----------

    // Daftar produk, pencarian nama/merek, dan filter kategori (PRD-04, PRD-08)
    @GET("produk")
    suspend fun getProduk(
        @Query("cari") cari: String?,
        @Query("kategori_id") kategoriId: Int?
    ): Response<ResponseApi<List<ProdukDto>>>

    // Detail satu produk (PRD-05)
    @GET("produk/{id}")
    suspend fun getSatuProduk(@Path("id") id: Int): Response<ResponseApi<ProdukDto>>

    // Menambah produk dengan foto opsional (PRD-01, PRD-03)
    @Multipart
    @POST("produk")
    suspend fun postProduk(
        @Part("nama_produk") namaProduk: RequestBody,
        @Part("merek") merek: RequestBody,
        @Part("kategori_id") kategoriId: RequestBody,
        @Part("ukuran") ukuran: RequestBody,
        @Part("harga_modal") hargaModal: RequestBody,
        @Part("harga_jual") hargaJual: RequestBody,
        @Part("stok") stok: RequestBody,
        @Part foto: MultipartBody.Part?
    ): Response<ResponseApi<ProdukDto>>

    // Mengubah produk, foto baru opsional (PRD-06)
    @Multipart
    @PUT("produk/{id}")
    suspend fun putProduk(
        @Path("id") id: Int,
        @Part("nama_produk") namaProduk: RequestBody,
        @Part("merek") merek: RequestBody,
        @Part("kategori_id") kategoriId: RequestBody,
        @Part("ukuran") ukuran: RequestBody,
        @Part("harga_modal") hargaModal: RequestBody,
        @Part("harga_jual") hargaJual: RequestBody,
        @Part("stok") stok: RequestBody,
        @Part foto: MultipartBody.Part?
    ): Response<ResponseApi<ProdukDto>>

    // Menghapus produk (PRD-07)
    @DELETE("produk/{id}")
    suspend fun deleteProduk(@Path("id") id: Int): Response<ResponseApi<Unit>>
}
