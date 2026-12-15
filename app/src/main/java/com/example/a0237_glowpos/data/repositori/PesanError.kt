package com.example.a0237_glowpos.data.repositori

import com.example.a0237_glowpos.data.modeldata.ResponseApi
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import retrofit2.Response
import java.io.IOException

// Pesan saat server tidak bisa dihubungi (UMUM-04)
const val PESAN_GAGAL_TERHUBUNG = "Tidak dapat terhubung ke server"

private val jsonError = Json {
    ignoreUnknownKeys = true
    coerceInputValues = true
}

// Mengambil "message" dari response error backend, contoh:
// { "success": false, "message": "Email atau password salah", "data": null }
fun ambilPesanError(response: Response<*>): String {
    val teks = response.errorBody()?.string()
    val pesan = try {
        teks?.let { jsonError.decodeFromString<ResponseApi<JsonElement>>(it).message }
    } catch (e: Exception) {
        null
    }
    return if (pesan.isNullOrBlank()) "Terjadi kesalahan (${response.code()})" else pesan
}

// Menjalankan pemanggilan API dan membungkus hasilnya dalam Result:
// berhasil -> Result.success, gagal -> Result.failure berisi pesan untuk ditampilkan
suspend fun <T> panggilApi(blok: suspend () -> T): Result<T> {
    return try {
        Result.success(blok())
    } catch (e: CancellationException) {
        throw e
    } catch (e: IOException) {
        Result.failure(Exception(PESAN_GAGAL_TERHUBUNG))
    } catch (e: Exception) {
        Result.failure(Exception(e.message ?: "Terjadi kesalahan"))
    }
}