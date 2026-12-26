package com.example.a0237_glowpos.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0237_glowpos.domain.model.RingkasanDashboard
import com.example.a0237_glowpos.domain.repositori.RepositoryDashboard
import kotlinx.coroutines.launch
import java.io.IOException

// Status memuat data Dashboard (DSB-01, DSB-02, UMUM-02, UMUM-04)
sealed interface StatusUiDashboard {
    data class Success(val dashboard: RingkasanDashboard) : StatusUiDashboard
    data class Error(val pesan: String) : StatusUiDashboard
    object Loading : StatusUiDashboard
}

class BerandaViewModel(private val repositoryDashboard: RepositoryDashboard) : ViewModel() {

    var statusUiDashboard: StatusUiDashboard by mutableStateOf(StatusUiDashboard.Loading)
        private set

    // Tidak dipanggil di init, karena halaman Beranda memanggilnya setiap kali
    // halaman dibuka (DSB-04). Dipanggil juga oleh tombol "Coba Lagi" (UMUM-04)
    fun loadDashboard() {
        viewModelScope.launch {
            statusUiDashboard = StatusUiDashboard.Loading
            statusUiDashboard = try {
                StatusUiDashboard.Success(repositoryDashboard.getDataDashboard())
            } catch (e: IOException) {
                StatusUiDashboard.Error(PESAN_GAGAL_TERHUBUNG)
            } catch (e: Exception) {
                StatusUiDashboard.Error(e.message ?: PESAN_ERROR_UMUM)
            }
        }
    }
}
