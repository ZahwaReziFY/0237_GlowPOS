package com.example.a0237_glowpos.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0237_glowpos.domain.repositori.RepositoryAuth
import kotlinx.coroutines.launch
import java.io.IOException

sealed interface StatusUiRegister {
    object Idle : StatusUiRegister
    object Loading : StatusUiRegister
    object Success : StatusUiRegister
    data class Error(val pesan: String) : StatusUiRegister
}

// Pesan dari server yang ditampilkan di bawah kolom Email (AUTH-04, prototype Figma)
private const val PESAN_EMAIL_TERDAFTAR = "Email sudah terdaftar"

class RegisterViewModel(private val repositoryAuth: RepositoryAuth) : ViewModel() {

    var uiStateRegister by mutableStateOf(UIStateRegister())
        private set

    var statusUiRegister: StatusUiRegister by mutableStateOf(StatusUiRegister.Idle)
        private set

    fun updateUiState(detailRegister: DetailRegister) {
        uiStateRegister = detailRegister.toUIStateRegister()
        if (statusUiRegister is StatusUiRegister.Error) statusUiRegister = StatusUiRegister.Idle
    }

    // AUTH-01 s.d. AUTH-06: kirim data ke server untuk membuat akun
    fun register() {
        if (!uiStateRegister.isEntryValid || statusUiRegister is StatusUiRegister.Loading) return

        viewModelScope.launch {
            statusUiRegister = StatusUiRegister.Loading
            val detail = uiStateRegister.detailRegister
            statusUiRegister = try {
                repositoryAuth.postRegister(
                    namaOwner = detail.namaOwner.trim(),
                    namaToko = detail.namaToko.trim(),
                    email = detail.email.trim(),
                    password = detail.password,
                    konfirmasiPassword = detail.konfirmasiPassword
                )
                StatusUiRegister.Success
            } catch (e: IOException) {
                StatusUiRegister.Error(PESAN_GAGAL_TERHUBUNG)
            } catch (e: Exception) {
                val pesan = e.message ?: PESAN_ERROR_UMUM
                if (pesan == PESAN_EMAIL_TERDAFTAR) {
                    // Tampilkan di bawah kolom Email dan nonaktifkan tombol Daftar
                    uiStateRegister = uiStateRegister.copy(
                        errorRegister = uiStateRegister.errorRegister.copy(email = pesan),
                        isEntryValid = false
                    )
                    StatusUiRegister.Idle
                } else {
                    StatusUiRegister.Error(pesan)
                }
            }
        }
    }

    fun resetStatus() {
        statusUiRegister = StatusUiRegister.Idle
    }
}
