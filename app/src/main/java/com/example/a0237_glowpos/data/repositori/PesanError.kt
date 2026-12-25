package com.example.a0237_glowpos.data.repositori

import com.example.a0237_glowpos.data.modeldata.ResponseApi
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import retrofit2.Response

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
