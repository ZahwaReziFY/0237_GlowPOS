package com.example.a0237_glowpos.presentation.viewmodel

import kotlinx.coroutines.CancellationException
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0237_glowpos.domain.model.Kategori
import com.example.a0237_glowpos.domain.repositori.RepositoryKategori
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.io.IOException

// Status memuat daftar kategori (KAT-02, KAT-05, UMUM-02, UMUM-04)
sealed interface StatusUiKategori {
    data class Success(val kategori: List<Kategori> = listOf()) : StatusUiKategori
    data class Error(val pesan: String) : StatusUiKategori
    object Loading : StatusUiKategori
}

// Pesan snackbar setelah kategori dihapus (SRS 4.1)
private const val PESAN_KATEGORI_DIHAPUS = "Kategori berhasil dihapus"

class KategoriViewModel(private val repositoryKategori: RepositoryKategori) : ViewModel() {

    var statusUiKategori: StatusUiKategori by mutableStateOf(StatusUiKategori.Loading)
        private set

    // Kata kunci pencarian (KAT-05)
    var kataKunci by mutableStateOf("")
        private set

    var sedangMenghapus by mutableStateOf(false)
        private set

    // Pesan untuk snackbar, contoh "Kategori masih digunakan oleh produk"
    var pesan by mutableStateOf<String?>(null)
        private set

    private var jobLoad: Job? = null

    // Dipanggil setiap kali halaman dibuka, supaya data baru dari form langsung tampil
    fun loadKategori() {
        // Batalkan request sebelumnya, supaya hasil pencarian lama tidak menimpa yang baru
        jobLoad?.cancel()
        jobLoad = viewModelScope.launch {
            statusUiKategori = StatusUiKategori.Loading
            statusUiKategori = try {
                StatusUiKategori.Success(repositoryKategori.getDataKategori(kataKunci.trim().ifBlank { null }))
            } catch (e: CancellationException) {
                // Dibatalkan (request lama diganti yang baru, atau halaman ditutup), bukan error
                throw e
            } catch (e: IOException) {
                StatusUiKategori.Error(PESAN_GAGAL_TERHUBUNG)
            } catch (e: Exception) {
                StatusUiKategori.Error(e.message ?: PESAN_ERROR_UMUM)
            }
        }
    }

    // KAT-05: daftar langsung diperbarui saat kata kunci diketik
    fun updateKataKunci(teks: String) {
        kataKunci = teks
        loadKategori()
    }

    // KAT-04: dipanggil setelah pemilik menekan "Ya" di dialog konfirmasi
    fun hapusSatuKategori(id: Int) {
        if (sedangMenghapus) return

        viewModelScope.launch {
            sedangMenghapus = true
            pesan = try {
                repositoryKategori.hapusSatuKategori(id)
                loadKategori()
                PESAN_KATEGORI_DIHAPUS
            } catch (e: CancellationException) {
                // Dibatalkan (request lama diganti yang baru, atau halaman ditutup), bukan error
                throw e
            } catch (e: IOException) {
                PESAN_GAGAL_TERHUBUNG
            } catch (e: Exception) {
                e.message ?: PESAN_ERROR_UMUM
            }
            sedangMenghapus = false
        }
    }

    fun hapusPesan() {
        pesan = null
    }
}
