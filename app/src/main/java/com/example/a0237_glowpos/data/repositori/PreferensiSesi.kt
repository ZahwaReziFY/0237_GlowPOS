package com.example.a0237_glowpos.data.repositori

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

// DataStore hanya dipakai untuk menyimpan token login (SRS 2.5, AUTH-08)
private val Context.dataStoreSesi: DataStore<Preferences> by preferencesDataStore(
    name = "sesi_glowpos"
)

class PreferensiSesi(private val context: Context) {

    companion object {
        private val KUNCI_ACCESS_TOKEN = stringPreferencesKey("access_token")
        private val KUNCI_REFRESH_TOKEN = stringPreferencesKey("refresh_token")
    }

    // Salinan token di memori, dibaca interceptor di setiap request
    @Volatile
    var accessTokenSaatIni: String? = null
        private set

    @Volatile
    var refreshTokenSaatIni: String? = null
        private set

    // Baca token dari DataStore ke memori, dipanggil saat aplikasi dibuka (AUTH-11).
    // Mengembalikan access token, atau null jika belum login
    suspend fun muatSesi(): String? {
        val data = context.dataStoreSesi.data.first()
        accessTokenSaatIni = data[KUNCI_ACCESS_TOKEN]
        refreshTokenSaatIni = data[KUNCI_REFRESH_TOKEN]
        return accessTokenSaatIni
    }

    // Simpan kedua token setelah login berhasil (AUTH-08)
    suspend fun simpanSesi(accessToken: String, refreshToken: String) {
        accessTokenSaatIni = accessToken
        refreshTokenSaatIni = refreshToken
        context.dataStoreSesi.edit {
            it[KUNCI_ACCESS_TOKEN] = accessToken
            it[KUNCI_REFRESH_TOKEN] = refreshToken
        }
    }

    // Simpan access token baru hasil refresh otomatis (AUTH-09)
    suspend fun perbaruiAccessToken(accessToken: String) {
        accessTokenSaatIni = accessToken
        context.dataStoreSesi.edit {
            it[KUNCI_ACCESS_TOKEN] = accessToken
        }
    }

    // Hapus semua token saat logout atau sesi berakhir (AUTH-10, AUTH-12)
    suspend fun hapusSesi() {
        accessTokenSaatIni = null
        refreshTokenSaatIni = null
        context.dataStoreSesi.edit { it.clear() }
    }
}