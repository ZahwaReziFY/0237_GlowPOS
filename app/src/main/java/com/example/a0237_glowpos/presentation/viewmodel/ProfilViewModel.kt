package com.example.a0237_glowpos.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0237_glowpos.domain.model.Pengguna
import com.example.a0237_glowpos.domain.repositori.RepositoryAuth
import kotlinx.coroutines.launch

// Status memuat profil (AUTH-13, UMUM-02, UMUM-04)
sealed interface StatusProfil {
    object Loading : StatusProfil
    data class Sukses(val pengguna: Pengguna) : StatusProfil
    data class Error(val pesan: String) : StatusProfil
}

// Status logout (AUTH-12)
sealed interface StatusLogout {
    object Idle : StatusLogout
    object Loading : StatusLogout
    object Sukses : StatusLogout
    data class Error(val pesan: String) : StatusLogout
}

class ProfilViewModel(private val repositoryAuth: RepositoryAuth) : ViewModel() {

    var statusProfil: StatusProfil by mutableStateOf(StatusProfil.Loading)
        private set

    var statusLogout: StatusLogout by mutableStateOf(StatusLogout.Idle)
        private set

    init {
        muatProfil()
    }

    // AUTH-13: ambil nama owner, nama toko, dan email dari server.
    // Dipanggil lagi oleh tombol "Coba Lagi" jika server tidak bisa dihubungi
    fun muatProfil() {
        viewModelScope.launch {
            statusProfil = StatusProfil.Loading
            statusProfil = repositoryAuth.profil().fold(
                onSuccess = { StatusProfil.Sukses(it) },
                onFailure = { StatusProfil.Error(it.message ?: "Terjadi kesalahan") }
            )
        }
    }

    // AUTH-12: dipanggil setelah pemilik menekan "Ya" di dialog konfirmasi
    fun logout() {
        if (statusLogout is StatusLogout.Loading) return

        viewModelScope.launch {
            statusLogout = StatusLogout.Loading
            statusLogout = repositoryAuth.logout().fold(
                onSuccess = { StatusLogout.Sukses },
                onFailure = { StatusLogout.Error(it.message ?: "Terjadi kesalahan") }
            )
        }
    }

    fun resetStatusLogout() {
        statusLogout = StatusLogout.Idle
    }
}
