package com.example.a0237_glowpos.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0237_glowpos.domain.repositori.RepositoryAuth
import kotlinx.coroutines.launch

// Halaman tujuan setelah Splash (SRS Tabel 3 no. 1)
sealed interface StatusUiSplash {
    object Loading : StatusUiSplash
    object Beranda : StatusUiSplash
    object Login : StatusUiSplash
}

class SplashViewModel(private val repositoryAuth: RepositoryAuth) : ViewModel() {

    var statusUiSplash: StatusUiSplash by mutableStateOf(StatusUiSplash.Loading)
        private set

    init {
        cekToken()
    }

    // AUTH-11: jika token tersimpan, langsung ke Beranda; jika tidak, ke Login.
    // Jika ternyata refresh token sudah tidak berlaku, request pertama di Beranda
    // akan ditolak dan aplikasi kembali ke Login (AUTH-10)
    fun cekToken() {
        viewModelScope.launch {
            statusUiSplash = try {
                if (repositoryAuth.cekSudahLogin()) StatusUiSplash.Beranda else StatusUiSplash.Login
            } catch (e: Exception) {
                StatusUiSplash.Login
            }
        }
    }
}
