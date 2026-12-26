package com.example.a0237_glowpos.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0237_glowpos.domain.model.Produk
import com.example.a0237_glowpos.domain.repositori.RepositoryProduk
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiDetailProduk
import kotlinx.coroutines.launch
import java.io.IOException

// Status memuat detail produk (PRD-05)
sealed interface StatusUiDetailProduk {
    data class Success(val produk: Produk) : StatusUiDetailProduk
    data class Error(val pesan: String) : StatusUiDetailProduk
    object Loading : StatusUiDetailProduk
}

// Status menghapus produk (PRD-07)
sealed interface StatusUiHapusProduk {
    object Idle : StatusUiHapusProduk
    object Loading : StatusUiHapusProduk
    object Success : StatusUiHapusProduk
    data class Error(val pesan: String) : StatusUiHapusProduk
}

class DetailProdukViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryProduk: RepositoryProduk
) : ViewModel() {

    private val idProduk: Int =
        savedStateHandle.get<String>(DestinasiDetailProduk.itemIdArg)?.toIntOrNull()
            ?: error("idProduk tidak ditemukan di SavedStateHandle")

    var statusUiDetailProduk: StatusUiDetailProduk by mutableStateOf(StatusUiDetailProduk.Loading)
        private set

    var statusUiHapusProduk: StatusUiHapusProduk by mutableStateOf(StatusUiHapusProduk.Idle)
        private set

    // Dipanggil setiap kali halaman dibuka, supaya data terbaru tampil setelah diedit
    fun getSatuProduk() {
        viewModelScope.launch {
            statusUiDetailProduk = StatusUiDetailProduk.Loading
            statusUiDetailProduk = try {
                StatusUiDetailProduk.Success(repositoryProduk.getSatuProduk(idProduk))
            } catch (e: IOException) {
                StatusUiDetailProduk.Error(PESAN_GAGAL_TERHUBUNG)
            } catch (e: Exception) {
                StatusUiDetailProduk.Error(e.message ?: PESAN_ERROR_UMUM)
            }
        }
    }

    // PRD-07: dipanggil setelah pemilik menekan "Ya" di dialog konfirmasi
    fun hapusSatuProduk() {
        if (statusUiHapusProduk is StatusUiHapusProduk.Loading) return

        viewModelScope.launch {
            statusUiHapusProduk = StatusUiHapusProduk.Loading
            statusUiHapusProduk = try {
                repositoryProduk.hapusSatuProduk(idProduk)
                StatusUiHapusProduk.Success
            } catch (e: IOException) {
                StatusUiHapusProduk.Error(PESAN_GAGAL_TERHUBUNG)
            } catch (e: Exception) {
                // Contoh: "Produk sedang ada di keranjang"
                StatusUiHapusProduk.Error(e.message ?: PESAN_ERROR_UMUM)
            }
        }
    }

    fun resetStatusHapus() {
        statusUiHapusProduk = StatusUiHapusProduk.Idle
    }
}
