package com.example.a0237_glowpos.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0237_glowpos.domain.repositori.RepositoryAuth
import kotlinx.coroutines.launch

sealed interface StatusLogin {
    object Idle : StatusLogin
    object Loading : StatusLogin
    object Sukses : StatusLogin
    data class Error(val pesan: String) : StatusLogin
}

class LoginViewModel(private val repositoryAuth: RepositoryAuth) : ViewModel() {

    var uiStateLogin by mutableStateOf(UIStateLogin())
        private set

    var statusLogin: StatusLogin by mutableStateOf(StatusLogin.Idle)
        private set

    fun updateUiState(detailLogin: DetailLogin) {
        uiStateLogin = detailLogin.toUIStateLogin()
        // Pesan error hilang saat pengguna mulai mengetik lagi
        if (statusLogin is StatusLogin.Error) statusLogin = StatusLogin.Idle
    }

    // AUTH-07, AUTH-08: kirim email dan password ke server, simpan token jika berhasil
    fun login() {
        if (!uiStateLogin.isEntryValid || statusLogin is StatusLogin.Loading) return

        viewModelScope.launch {
            statusLogin = StatusLogin.Loading
            val detail = uiStateLogin.detailLogin
            statusLogin = repositoryAuth.login(
                email = detail.email.trim(),
                password = detail.password
            ).fold(
                onSuccess = { StatusLogin.Sukses },
                onFailure = { StatusLogin.Error(it.message ?: "Terjadi kesalahan") }
            )
        }
    }

    fun resetStatus() {
        statusLogin = StatusLogin.Idle
    }
}