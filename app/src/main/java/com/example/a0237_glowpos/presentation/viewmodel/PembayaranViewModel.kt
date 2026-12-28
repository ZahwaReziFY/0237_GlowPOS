package com.example.a0237_glowpos.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0237_glowpos.domain.repositori.RepositoryKeranjang
import kotlinx.coroutines.launch
import java.io.IOException

// Status memuat total belanja (KSR-06)
sealed interface StatusUiTotal {
    data class Success(val total: Int) : StatusUiTotal
    data class Error(val pesan: String) : StatusUiTotal
    object Loading : StatusUiTotal
}

// Status checkout (KSR-08 s.d. KSR-10). Berhasil membawa id nota untuk ditampilkan
sealed interface StatusUiCheckout {
    object Idle : StatusUiCheckout
    object Loading : StatusUiCheckout
    data class Success(val idNota: Int) : StatusUiCheckout
    data class Error(val pesan: String) : StatusUiCheckout
}

class PembayaranViewModel(private val repositoryKeranjang: RepositoryKeranjang) : ViewModel() {

    var statusUiTotal: StatusUiTotal by mutableStateOf(StatusUiTotal.Loading)
        private set

    var uiStatePembayaran by mutableStateOf(UIStatePembayaran())
        private set

    var statusUiCheckout: StatusUiCheckout by mutableStateOf(StatusUiCheckout.Idle)
        private set

    private var total = 0

    init {
        loadTotal()
    }

    // Total belanja diambil dari keranjang di server (KSR-06)
    fun loadTotal() {
        viewModelScope.launch {
            statusUiTotal = StatusUiTotal.Loading
            statusUiTotal = try {
                total = repositoryKeranjang.getKeranjang().totalHarga
                uiStatePembayaran = uiStatePembayaran.detailPembayaran.toUIStatePembayaran(total)
                StatusUiTotal.Success(total)
            } catch (e: IOException) {
                StatusUiTotal.Error(PESAN_GAGAL_TERHUBUNG)
            } catch (e: Exception) {
                StatusUiTotal.Error(e.message ?: PESAN_ERROR_UMUM)
            }
        }
    }

    fun updateUiState(detailPembayaran: DetailPembayaran) {
        uiStatePembayaran = detailPembayaran.toUIStatePembayaran(total)
        if (statusUiCheckout is StatusUiCheckout.Error) statusUiCheckout = StatusUiCheckout.Idle
    }

    // KSR-08: dipanggil setelah pemilik menekan "Ya" di dialog konfirmasi
    fun checkout() {
        if (!uiStatePembayaran.isEntryValid || statusUiCheckout is StatusUiCheckout.Loading) return

        viewModelScope.launch {
            statusUiCheckout = StatusUiCheckout.Loading
            val detail = uiStatePembayaran.detailPembayaran
            val metode = detail.metodePembayaran ?: return@launch
            // QRIS hanya dicatat sebagai metode pembayaran (KSR-07)
            val uang = if (metode == METODE_TUNAI) detail.uangDiterima.toIntOrNull() else null

            statusUiCheckout = try {
                val nota = repositoryKeranjang.postCheckout(metode, uang)
                StatusUiCheckout.Success(nota.id)
            } catch (e: IOException) {
                StatusUiCheckout.Error(PESAN_GAGAL_TERHUBUNG)
            } catch (e: Exception) {
                // Contoh: "Stok Toner Niacinamide 100 ml tidak mencukupi" (KSR-09)
                StatusUiCheckout.Error(e.message ?: PESAN_ERROR_UMUM)
            }
        }
    }
}
