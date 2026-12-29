package com.example.a0237_glowpos.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0237_glowpos.domain.model.Nota
import com.example.a0237_glowpos.domain.repositori.RepositoryNota
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiDetailNota
import kotlinx.coroutines.launch
import java.io.IOException

// Status memuat detail nota (NOTA-03)
sealed interface StatusUiDetailNota {
    data class Success(val nota: Nota) : StatusUiDetailNota
    data class Error(val pesan: String) : StatusUiDetailNota
    object Loading : StatusUiDetailNota
}

// Status membatalkan atau menghapus nota (NOTA-04, NOTA-05)
sealed interface StatusUiAksiNota {
    object Idle : StatusUiAksiNota
    object Loading : StatusUiAksiNota
    object Dibatalkan : StatusUiAksiNota
    object Dihapus : StatusUiAksiNota
    data class Error(val pesan: String) : StatusUiAksiNota
}

class DetailNotaViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryNota: RepositoryNota
) : ViewModel() {

    private val idNota: Int =
        savedStateHandle.get<String>(DestinasiDetailNota.itemIdArg)?.toIntOrNull()
            ?: error("idNota tidak ditemukan di SavedStateHandle")

    var statusUiDetailNota: StatusUiDetailNota by mutableStateOf(StatusUiDetailNota.Loading)
        private set

    var statusUiAksiNota: StatusUiAksiNota by mutableStateOf(StatusUiAksiNota.Idle)
        private set

    // Isian alasan pembatalan di dialog (NOTA-04)
    var alasanBatal by mutableStateOf("")
        private set
    var errorAlasanBatal by mutableStateOf<String?>(null)
        private set
    val alasanValid: Boolean
        get() = alasanBatal.isNotBlank() && validasiAlasanBatal(alasanBatal) == null

    init {
        getSatuNota()
    }

    fun getSatuNota() {
        viewModelScope.launch {
            statusUiDetailNota = StatusUiDetailNota.Loading
            statusUiDetailNota = try {
                StatusUiDetailNota.Success(repositoryNota.getSatuNota(idNota))
            } catch (e: IOException) {
                StatusUiDetailNota.Error(PESAN_GAGAL_TERHUBUNG)
            } catch (e: Exception) {
                StatusUiDetailNota.Error(e.message ?: PESAN_ERROR_UMUM)
            }
        }
    }

    fun updateAlasanBatal(teks: String) {
        alasanBatal = teks
        errorAlasanBatal = validasiAlasanBatal(teks)
    }

    fun resetAlasanBatal() {
        alasanBatal = ""
        errorAlasanBatal = null
    }

    // NOTA-04: dipanggil setelah pemilik menekan "Ya" di dialog pembatalan.
    // Stok setiap item dikembalikan oleh server
    fun batalkanNota() {
        if (!alasanValid || statusUiAksiNota is StatusUiAksiNota.Loading) return

        viewModelScope.launch {
            statusUiAksiNota = StatusUiAksiNota.Loading
            statusUiAksiNota = try {
                val nota = repositoryNota.batalkanNota(idNota, alasanBatal.trim())
                statusUiDetailNota = StatusUiDetailNota.Success(nota)
                resetAlasanBatal()
                StatusUiAksiNota.Dibatalkan
            } catch (e: IOException) {
                StatusUiAksiNota.Error(PESAN_GAGAL_TERHUBUNG)
            } catch (e: Exception) {
                StatusUiAksiNota.Error(e.message ?: PESAN_ERROR_UMUM)
            }
        }
    }

    // NOTA-05: hanya nota BATAL, dipanggil setelah dialog konfirmasi
    fun hapusSatuNota() {
        if (statusUiAksiNota is StatusUiAksiNota.Loading) return

        viewModelScope.launch {
            statusUiAksiNota = StatusUiAksiNota.Loading
            statusUiAksiNota = try {
                repositoryNota.hapusSatuNota(idNota)
                StatusUiAksiNota.Dihapus
            } catch (e: IOException) {
                StatusUiAksiNota.Error(PESAN_GAGAL_TERHUBUNG)
            } catch (e: Exception) {
                // Contoh: "Nota lunas tidak dapat dihapus"
                StatusUiAksiNota.Error(e.message ?: PESAN_ERROR_UMUM)
            }
        }
    }

    fun resetStatusAksi() {
        statusUiAksiNota = StatusUiAksiNota.Idle
    }
}
