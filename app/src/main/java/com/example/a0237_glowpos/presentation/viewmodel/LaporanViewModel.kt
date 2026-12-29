package com.example.a0237_glowpos.presentation.viewmodel

import kotlinx.coroutines.CancellationException
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0237_glowpos.domain.model.RingkasanLaporan
import com.example.a0237_glowpos.domain.repositori.RepositoryLaporan
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.io.IOException

// Status memuat daftar laporan (LAP-04, LAP-08)
sealed interface StatusUiLaporan {
    data class Success(val laporan: List<RingkasanLaporan> = listOf()) : StatusUiLaporan
    data class Error(val pesan: String) : StatusUiLaporan
    object Loading : StatusUiLaporan
}

class LaporanViewModel(private val repositoryLaporan: RepositoryLaporan) : ViewModel() {

    var statusUiLaporan: StatusUiLaporan by mutableStateOf(StatusUiLaporan.Loading)
        private set

    // Pencarian judul dan filter jenis, null berarti "Semua" (LAP-08)
    var kataKunci by mutableStateOf("")
        private set
    var jenisTerpilih by mutableStateOf<String?>(null)
        private set

    private var jobLoad: Job? = null

    // Dipanggil setiap kali halaman dibuka
    fun loadLaporan() {
        jobLoad?.cancel()
        jobLoad = viewModelScope.launch {
            statusUiLaporan = StatusUiLaporan.Loading
            statusUiLaporan = try {
                StatusUiLaporan.Success(
                    repositoryLaporan.getDataLaporan(kataKunci.trim().ifBlank { null }, jenisTerpilih)
                )
            } catch (e: CancellationException) {
                // Dibatalkan (request lama diganti yang baru, atau halaman ditutup), bukan error
                throw e
            } catch (e: IOException) {
                StatusUiLaporan.Error(PESAN_GAGAL_TERHUBUNG)
            } catch (e: Exception) {
                StatusUiLaporan.Error(e.message ?: PESAN_ERROR_UMUM)
            }
        }
    }

    fun updateKataKunci(teks: String) {
        kataKunci = teks
        loadLaporan()
    }

    fun pilihJenis(jenis: String?) {
        jenisTerpilih = jenis
        loadLaporan()
    }
}
