package com.example.a0237_glowpos.presentation.viewmodel

import kotlinx.coroutines.CancellationException
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0237_glowpos.domain.model.Kategori
import com.example.a0237_glowpos.domain.model.Produk
import com.example.a0237_glowpos.domain.repositori.RepositoryKategori
import com.example.a0237_glowpos.domain.repositori.RepositoryProduk
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.io.IOException

// Status memuat daftar produk (PRD-04, PRD-08, UMUM-02, UMUM-04)
sealed interface StatusUiProduk {
    data class Success(val produk: List<Produk> = listOf()) : StatusUiProduk
    data class Error(val pesan: String) : StatusUiProduk
    object Loading : StatusUiProduk
}

class ProdukViewModel(
    private val repositoryProduk: RepositoryProduk,
    private val repositoryKategori: RepositoryKategori
) : ViewModel() {

    var statusUiProduk: StatusUiProduk by mutableStateOf(StatusUiProduk.Loading)
        private set

    // Kata kunci nama atau merek (PRD-08)
    var kataKunci by mutableStateOf("")
        private set

    // Filter kategori, null berarti "Semua" (PRD-08)
    var kategoriTerpilih by mutableStateOf<Int?>(null)
        private set

    // Daftar kategori untuk tombol filter
    var daftarKategori by mutableStateOf<List<Kategori>>(emptyList())
        private set

    private var jobLoad: Job? = null

    // Dipanggil setiap kali halaman dibuka: muat kategori untuk filter, lalu produk
    fun loadHalaman() {
        jobLoad?.cancel()
        jobLoad = viewModelScope.launch {
            statusUiProduk = StatusUiProduk.Loading
            statusUiProduk = try {
                daftarKategori = repositoryKategori.getDataKategori(null)
                // Filter dikosongkan jika kategorinya sudah dihapus
                if (daftarKategori.none { it.id == kategoriTerpilih }) kategoriTerpilih = null
                StatusUiProduk.Success(ambilProduk())
            } catch (e: CancellationException) {
                // Dibatalkan (request lama diganti yang baru, atau halaman ditutup), bukan error
                throw e
            } catch (e: IOException) {
                StatusUiProduk.Error(PESAN_GAGAL_TERHUBUNG)
            } catch (e: Exception) {
                StatusUiProduk.Error(e.message ?: PESAN_ERROR_UMUM)
            }
        }
    }

    // Muat ulang produk saja, dipakai saat kata kunci atau filter berubah
    fun loadProduk() {
        jobLoad?.cancel()
        jobLoad = viewModelScope.launch {
            statusUiProduk = StatusUiProduk.Loading
            statusUiProduk = try {
                StatusUiProduk.Success(ambilProduk())
            } catch (e: CancellationException) {
                // Dibatalkan (request lama diganti yang baru, atau halaman ditutup), bukan error
                throw e
            } catch (e: IOException) {
                StatusUiProduk.Error(PESAN_GAGAL_TERHUBUNG)
            } catch (e: Exception) {
                StatusUiProduk.Error(e.message ?: PESAN_ERROR_UMUM)
            }
        }
    }

    private suspend fun ambilProduk(): List<Produk> =
        repositoryProduk.getDataProduk(kataKunci.trim().ifBlank { null }, kategoriTerpilih)

    fun updateKataKunci(teks: String) {
        kataKunci = teks
        loadProduk()
    }

    fun pilihKategori(idKategori: Int?) {
        kategoriTerpilih = idKategori
        loadProduk()
    }
}
