package com.example.a0237_glowpos.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0237_glowpos.domain.repositori.RepositoryAuth
import kotlinx.coroutines.launch

sealed interface StatusRegister {
    object Idle : StatusRegister
    object Loading : StatusRegister
    object Sukses : StatusRegister
    data class Error(val pesan: String) : StatusRegister
}

// Pesan dari server yang ditampilkan di bawah kolom Email (AUTH-04, prototype Figma)
private const val PESAN_EMAIL_TERDAFTAR = "Email sudah terdaftar"

class RegisterViewModel(private val repositoryAuth: RepositoryAuth) : ViewModel() {

    var uiStateRegister by mutableStateOf(UIStateRegister())
        private set

    var statusRegister: StatusRegister by mutableStateOf(StatusRegister.Idle)
        private set

    fun updateUiState(detailRegister: DetailRegister) {
        uiStateRegister = detailRegister.toUIStateRegister()
        if (statusRegister is StatusRegister.Error) statusRegister = StatusRegister.Idle
    }

    // AUTH-01 s.d. AUTH-06: kirim data ke server untuk membuat akun
    fun register() {
        if (!uiStateRegister.isEntryValid || statusRegister is StatusRegister.Loading) return

        viewModelScope.launch {
            statusRegister = StatusRegister.Loading
            val detail = uiStateRegister.detailRegister
            statusRegister = repositoryAuth.register(
                namaOwner = detail.namaOwner.trim(),
                namaToko = detail.namaToko.trim(),
                email = detail.email.trim(),
                password = detail.password,
                konfirmasiPassword = detail.konfirmasiPassword
            ).fold(
                onSuccess = { StatusRegister.Sukses },
                onFailure = { error ->
                    val pesan = error.message ?: "Terjadi kesalahan"
                    if (pesan == PESAN_EMAIL_TERDAFTAR) {
                        // Tampilkan di bawah kolom Email dan nonaktifkan tombol Daftar
                        uiStateRegister = uiStateRegister.copy(
                            errorRegister = uiStateRegister.errorRegister.copy(email = pesan),
                            isEntryValid = false
                        )
                        StatusRegister.Idle
                    } else {
                        StatusRegister.Error(pesan)
                    }
                }
            )
        }
    }

    fun resetStatus() {
        statusRegister = StatusRegister.Idle
    }
}