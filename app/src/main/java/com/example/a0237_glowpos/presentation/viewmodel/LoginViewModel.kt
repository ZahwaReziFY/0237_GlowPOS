package com.example.a0237_glowpos.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0237_glowpos.domain.repositori.RepositoryAuth
import kotlinx.coroutines.launch
import java.io.IOException

sealed interface StatusUiLogin {
    object Idle : StatusUiLogin
    object Loading : StatusUiLogin
    object Success : StatusUiLogin
    data class Error(val pesan: String) : StatusUiLogin
}

class LoginViewModel(private val repositoryAuth: RepositoryAuth) : ViewModel() {

    var uiStateLogin by mutableStateOf(UIStateLogin())
        private set

    var statusUiLogin: StatusUiLogin by mutableStateOf(StatusUiLogin.Idle)
        private set

    fun updateUiState(detailLogin: DetailLogin) {
        uiStateLogin = detailLogin.toUIStateLogin()
        // Pesan error hilang saat pengguna mulai mengetik lagi
        if (statusUiLogin is StatusUiLogin.Error) statusUiLogin = StatusUiLogin.Idle
    }

    // AUTH-07, AUTH-08: kirim email dan password ke server, simpan token jika berhasil
    fun login() {
        if (!uiStateLogin.isEntryValid || statusUiLogin is StatusUiLogin.Loading) return

        viewModelScope.launch {
            statusUiLogin = StatusUiLogin.Loading
            val detail = uiStateLogin.detailLogin
            statusUiLogin = try {
                repositoryAuth.postLogin(
                    email = detail.email.trim(),
                    password = detail.password
                )
                StatusUiLogin.Success
            } catch (e: IOException) {
                StatusUiLogin.Error(PESAN_GAGAL_TERHUBUNG)
            } catch (e: Exception) {
                // Contoh: "Email atau password salah"
                StatusUiLogin.Error(e.message ?: PESAN_ERROR_UMUM)
            }
        }
    }

    fun resetStatus() {
        statusUiLogin = StatusUiLogin.Idle
    }
}
