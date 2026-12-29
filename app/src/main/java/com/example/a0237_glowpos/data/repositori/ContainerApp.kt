package com.example.a0237_glowpos.data.repositori

import android.app.Application
import android.content.Context
import com.example.a0237_glowpos.data.apiservice.ServiceApiGlowPOS
import com.example.a0237_glowpos.data.modeldata.RequestRefreshToken
import com.example.a0237_glowpos.domain.repositori.RepositoryAuth
import com.example.a0237_glowpos.domain.repositori.RepositoryDashboard
import com.example.a0237_glowpos.domain.repositori.RepositoryFileExport
import com.example.a0237_glowpos.domain.repositori.RepositoryKategori
import com.example.a0237_glowpos.domain.repositori.RepositoryKeranjang
import com.example.a0237_glowpos.domain.repositori.RepositoryLaporan
import com.example.a0237_glowpos.domain.repositori.RepositoryNota
import com.example.a0237_glowpos.domain.repositori.RepositoryProduk
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

interface ContainerApp {
    val preferensiSesi: PreferensiSesi
    val serviceApi: ServiceApiGlowPOS
    val repositoryAuth: RepositoryAuth
    val repositoryDashboard: RepositoryDashboard
    val repositoryKategori: RepositoryKategori
    val repositoryProduk: RepositoryProduk
    val repositoryKeranjang: RepositoryKeranjang
    val repositoryNota: RepositoryNota
    val repositoryLaporan: RepositoryLaporan

    // File CSV di penyimpanan pribadi aplikasi (SRS 3.8)
    val repositoryFileExport: RepositoryFileExport

    // Klien HTTP yang sama dengan Retrofit, dipakai Coil untuk memuat foto produk
    // dengan header Authorization (foto hanya bisa dibuka setelah login)
    val okHttpClient: OkHttpClient

    // Dikirim saat refresh token tidak berlaku lagi (AUTH-10),
    // supaya aplikasi kembali ke halaman Login
    val sesiBerakhir: SharedFlow<Unit>
}

class DefaultContainerApp(context: Context) : ContainerApp {

    // Emulator : 10.0.2.2 = laptop (SRS 4.4)
    // HP fisik : ganti dengan IP laptop, contoh "http://192.168.1.10:3000/api/",
    //            lalu tambahkan IP itu di res/xml/network_security_config.xml
    private val baseUrl = "http://10.0.2.2:3000/api/"

    override val preferensiSesi: PreferensiSesi = PreferensiSesi(context)

    private val _sesiBerakhir = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    override val sesiBerakhir: SharedFlow<Unit> = _sesiBerakhir.asSharedFlow()

    private val json = Json {
        ignoreUnknownKeys = true      // abaikan kolom yang tidak dipakai aplikasi
        isLenient = true
        coerceInputValues = true      // null dari server -> pakai nilai default
        encodeDefaults = true
    }

    private val konverterJson = json.asConverterFactory("application/json".toMediaType())

    // Menampilkan metode, alamat, status, dan waktu request di Logcat (untuk debugging).
    // Isi request tidak ditampilkan, supaya password dan token tidak ikut tercetak
    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
    }

    // Klien khusus untuk refresh token, tanpa interceptor token dan autentikator
    private val klienRefresh = OkHttpClient.Builder()
        .addInterceptor(logging)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val serviceRefresh: ServiceApiGlowPOS = Retrofit.Builder()
        .baseUrl(baseUrl)
        .addConverterFactory(konverterJson)
        .client(klienRefresh)
        .build()
        .create(ServiceApiGlowPOS::class.java)

    // Endpoint yang boleh diakses tanpa access token (SEC-03)
    private val endpointTanpaToken = listOf("auth/register", "auth/login", "auth/refresh")

    // Tambahkan header "Authorization: Bearer <access token>" ke request lain (SRS 4.4)
    private val interceptorToken = Interceptor { chain ->
        val requestAsli = chain.request()
        val tanpaToken = endpointTanpaToken.any { requestAsli.url.encodedPath.endsWith(it) }
        if (tanpaToken) {
            return@Interceptor chain.proceed(requestAsli)
        }

        val token = preferensiSesi.accessTokenSaatIni
            ?: runBlocking { preferensiSesi.loadSesi() }

        val requestBaru = if (token.isNullOrBlank()) {
            requestAsli
        } else {
            requestAsli.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        }
        chain.proceed(requestBaru)
    }

    // Dipanggil otomatis oleh OkHttp saat server menjawab 401 (AUTH-09, AUTH-10)
    private val autentikatorToken = object : Authenticator {
        override fun authenticate(route: Route?, response: Response): Request? {
            // Request tanpa token (login, register, refresh) tidak di-refresh
            val tokenLama = response.request.header("Authorization")
                ?.removePrefix("Bearer ")
                ?: return null

            // Sudah dicoba ulang sekali dan tetap 401: berhenti
            if (response.priorResponse != null) return null

            synchronized(this) {
                // Access token mungkin sudah diperbarui oleh request lain
                val tokenSekarang = preferensiSesi.accessTokenSaatIni
                if (!tokenSekarang.isNullOrBlank() && tokenSekarang != tokenLama) {
                    return response.request.newBuilder()
                        .header("Authorization", "Bearer $tokenSekarang")
                        .build()
                }

                val refreshToken = preferensiSesi.refreshTokenSaatIni
                if (refreshToken.isNullOrBlank()) {
                    akhiriSesi()
                    return null
                }

                // Server tidak bisa dihubungi: jangan hapus sesi, biarkan request gagal
                val hasil = try {
                    runBlocking { serviceRefresh.refresh(RequestRefreshToken(refreshToken)) }
                } catch (e: Exception) {
                    return null
                }

                val tokenBaru = hasil.body()?.data?.accessToken
                if (!hasil.isSuccessful || tokenBaru.isNullOrBlank()) {
                    // Refresh token tidak valid atau kedaluwarsa (AUTH-10)
                    akhiriSesi()
                    return null
                }

                // Simpan access token baru, lalu ulangi request tadi (AUTH-09)
                runBlocking { preferensiSesi.editAccessToken(tokenBaru) }
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $tokenBaru")
                    .build()
            }
        }
    }

    private fun akhiriSesi() {
        runBlocking { preferensiSesi.hapusSesi() }
        _sesiBerakhir.tryEmit(Unit)
    }

    private val klien = OkHttpClient.Builder()
        .addInterceptor(interceptorToken)
        .addInterceptor(logging)
        .authenticator(autentikatorToken)
        .connectTimeout(15, TimeUnit.SECONDS)   // SRS 4.4: batas waktu 15 detik
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    override val okHttpClient: OkHttpClient get() = klien

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .addConverterFactory(konverterJson)
        .client(klien)
        .build()

    override val serviceApi: ServiceApiGlowPOS by lazy {
        retrofit.create(ServiceApiGlowPOS::class.java)
    }

    // Repository yang dipakai ViewModel
    override val repositoryAuth: RepositoryAuth by lazy {
        JaringanRepositoryAuth(serviceApi, preferensiSesi)
    }

    override val repositoryDashboard: RepositoryDashboard by lazy {
        JaringanRepositoryDashboard(serviceApi, baseUrl)
    }

    override val repositoryKategori: RepositoryKategori by lazy {
        JaringanRepositoryKategori(serviceApi)
    }

    override val repositoryProduk: RepositoryProduk by lazy {
        JaringanRepositoryProduk(serviceApi, baseUrl)
    }

    override val repositoryKeranjang: RepositoryKeranjang by lazy {
        JaringanRepositoryKeranjang(serviceApi)
    }

    override val repositoryNota: RepositoryNota by lazy {
        JaringanRepositoryNota(serviceApi)
    }

    override val repositoryLaporan: RepositoryLaporan by lazy {
        JaringanRepositoryLaporan(serviceApi)
    }

    override val repositoryFileExport: RepositoryFileExport = LokalRepositoryFileExport(context)
}

class AplikasiGlowPOS : Application(), SingletonImageLoader.Factory {
    lateinit var container: ContainerApp

    override fun onCreate() {
        super.onCreate()
        container = DefaultContainerApp(this)
    }

    // Coil memakai OkHttp dari container, jadi request foto produk
    // ikut membawa access token (GET /api/uploads/:namafile wajib login)
    override fun newImageLoader(context: PlatformContext): ImageLoader {
        return ImageLoader.Builder(context)
            .components {
                add(OkHttpNetworkFetcherFactory(callFactory = { container.okHttpClient }))
            }
            .build()
    }
}