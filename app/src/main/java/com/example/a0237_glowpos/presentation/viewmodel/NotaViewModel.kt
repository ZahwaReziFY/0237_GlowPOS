package com.example.a0237_glowpos.presentation.viewmodel

import kotlinx.coroutines.CancellationException
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0237_glowpos.domain.model.RingkasanNota
import com.example.a0237_glowpos.domain.repositori.RepositoryNota
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.io.IOException

// Status memuat riwayat nota (NOTA-02, NOTA-06)
sealed interface StatusUiNota {
    data class Success(val nota: List<RingkasanNota> = listOf()) : StatusUiNota
    data class Error(val pesan: String) : StatusUiNota
    object Loading : StatusUiNota
}

class NotaViewModel(private val repositoryNota: RepositoryNota) : ViewModel() {

    var statusUiNota: StatusUiNota by mutableStateOf(StatusUiNota.Loading)
        private set

    // Pencarian nomor nota dan filter status, null berarti "Semua" (NOTA-06)
    var kataKunci by mutableStateOf("")
        private set
    var statusTerpilih by mutableStateOf<String?>(null)
        private set

    private var jobLoad: Job? = null

    // Dipanggil setiap kali halaman dibuka
    fun loadNota() {
        jobLoad?.cancel()
        jobLoad = viewModelScope.launch {
            statusUiNota = StatusUiNota.Loading
            statusUiNota = try {
                StatusUiNota.Success(
                    repositoryNota.getDataNota(kataKunci.trim().ifBlank { null }, statusTerpilih)
                )
            } catch (e: CancellationException) {
                // Dibatalkan (request lama diganti yang baru, atau halaman ditutup), bukan error
                throw e
            } catch (e: IOException) {
                StatusUiNota.Error(PESAN_GAGAL_TERHUBUNG)
            } catch (e: Exception) {
                StatusUiNota.Error(e.message ?: PESAN_ERROR_UMUM)
            }
        }
    }

    fun updateKataKunci(teks: String) {
        kataKunci = teks
        loadNota()
    }

    fun pilihStatus(status: String?) {
        statusTerpilih = status
        loadNota()
    }
}
