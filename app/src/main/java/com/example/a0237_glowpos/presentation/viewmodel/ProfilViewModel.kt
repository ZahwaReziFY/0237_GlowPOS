package com.example.a0237_glowpos.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0237_glowpos.domain.model.Pengguna
import com.example.a0237_glowpos.domain.repositori.RepositoryAuth
import kotlinx.coroutines.launch
import java.io.IOException

// Status memuat profil (AUTH-13, UMUM-02, UMUM-04)
sealed interface StatusUiProfil {
    data class Success(val pengguna: Pengguna) : StatusUiProfil
    data class Error(val pesan: String) : StatusUiProfil
    object Loading : StatusUiProfil
}

// Status logout (AUTH-12)
sealed interface StatusUiLogout {
    object Idle : StatusUiLogout
    object Loading : StatusUiLogout
    object Success : StatusUiLogout
    data class Error(val pesan: String) : StatusUiLogout
}

class ProfilViewModel(private val repositoryAuth: RepositoryAuth) : ViewModel() {

    var statusUiProfil: StatusUiProfil by mutableStateOf(StatusUiProfil.Loading)
        private set

    var statusUiLogout: StatusUiLogout by mutableStateOf(StatusUiLogout.Idle)
        private set

    init {
        loadProfil()
    }

    // AUTH-13: ambil nama owner, nama toko, dan email dari server.
    // Dipanggil lagi oleh tombol "Coba Lagi" jika server tidak bisa dihubungi
    fun loadProfil() {
        viewModelScope.launch {
            statusUiProfil = StatusUiProfil.Loading
            statusUiProfil = try {
                StatusUiProfil.Success(repositoryAuth.getProfil())
            } catch (e: IOException) {
                StatusUiProfil.Error(PESAN_GAGAL_TERHUBUNG)
            } catch (e: Exception) {
                StatusUiProfil.Error(e.message ?: PESAN_ERROR_UMUM)
            }
        }
    }

    // AUTH-12: dipanggil setelah pemilik menekan "Ya" di dialog konfirmasi
    fun logout() {
        if (statusUiLogout is StatusUiLogout.Loading) return

        viewModelScope.launch {
            statusUiLogout = StatusUiLogout.Loading
            statusUiLogout = try {
                repositoryAuth.postLogout()
                StatusUiLogout.Success
            } catch (e: IOException) {
                StatusUiLogout.Error(PESAN_GAGAL_TERHUBUNG)
            } catch (e: Exception) {
                StatusUiLogout.Error(e.message ?: PESAN_ERROR_UMUM)
            }
        }
    }

    fun resetStatusLogout() {
        statusUiLogout = StatusUiLogout.Idle
    }
}
