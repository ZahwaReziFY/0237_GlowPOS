package com.example.a0237_glowpos.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0237_glowpos.domain.repositori.RepositoryAuth
import kotlinx.coroutines.launch

// Halaman tujuan setelah Splash (SRS Tabel 3 no. 1)
sealed interface TujuanSplash {
    object Memeriksa : TujuanSplash
    object Beranda : TujuanSplash
    object Login : TujuanSplash
}

class SplashViewModel(private val repositoryAuth: RepositoryAuth) : ViewModel() {

    var tujuan: TujuanSplash by mutableStateOf(TujuanSplash.Memeriksa)
        private set

    init {
        periksaToken()
    }

    // AUTH-11: jika token tersimpan, langsung ke Beranda; jika tidak, ke Login.
    // Jika ternyata refresh token sudah tidak berlaku, request pertama di Beranda
    // akan ditolak dan aplikasi kembali ke Login (AUTH-10)
    private fun periksaToken() {
        viewModelScope.launch {
            tujuan = if (repositoryAuth.sudahLogin()) TujuanSplash.Beranda else TujuanSplash.Login
        }
    }
}
