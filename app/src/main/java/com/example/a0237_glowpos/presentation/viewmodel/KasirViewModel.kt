package com.example.a0237_glowpos.presentation.viewmodel

import kotlinx.coroutines.CancellationException
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0237_glowpos.domain.model.ItemKeranjang
import com.example.a0237_glowpos.domain.model.Kategori
import com.example.a0237_glowpos.domain.model.Keranjang
import com.example.a0237_glowpos.domain.model.Produk
import com.example.a0237_glowpos.domain.repositori.RepositoryKategori
import com.example.a0237_glowpos.domain.repositori.RepositoryKeranjang
import com.example.a0237_glowpos.domain.repositori.RepositoryProduk
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.io.IOException

// Status memuat katalog produk (KSR-01)
sealed interface StatusUiKatalog {
    data class Success(val produk: List<Produk> = listOf()) : StatusUiKatalog
    data class Error(val pesan: String) : StatusUiKatalog
    object Loading : StatusUiKatalog
}

// Status memuat keranjang (KSR-03)
sealed interface StatusUiKeranjang {
    data class Success(val keranjang: Keranjang) : StatusUiKeranjang
    data class Error(val pesan: String) : StatusUiKeranjang
    object Loading : StatusUiKeranjang
}

class KasirViewModel(
    private val repositoryProduk: RepositoryProduk,
    private val repositoryKategori: RepositoryKategori,
    private val repositoryKeranjang: RepositoryKeranjang
) : ViewModel() {

    var statusUiKatalog: StatusUiKatalog by mutableStateOf(StatusUiKatalog.Loading)
        private set

    var statusUiKeranjang: StatusUiKeranjang by mutableStateOf(StatusUiKeranjang.Loading)
        private set

    // Pencarian nama atau merek dan filter kategori (KSR-01)
    var kataKunci by mutableStateOf("")
        private set
    var kategoriTerpilih by mutableStateOf<Int?>(null)
        private set
    var daftarKategori by mutableStateOf<List<Kategori>>(emptyList())
        private set

    // true selama keranjang sedang diubah, supaya ketukan tidak dikirim bersamaan
    var sedangMemproses by mutableStateOf(false)
        private set

    // Pesan snackbar, contoh "Jumlah melebihi stok tersedia"
    var pesan by mutableStateOf<String?>(null)
        private set

    private var jobKatalog: Job? = null

    // Dipanggil setiap kali halaman Kasir dibuka. Keranjang diambil dari server,
    // jadi tetap ada saat halaman dibuka kembali (KSR-03)
    fun loadHalaman() {
        jobKatalog?.cancel()
        jobKatalog = viewModelScope.launch {
            statusUiKatalog = StatusUiKatalog.Loading
            statusUiKatalog = try {
                daftarKategori = repositoryKategori.getDataKategori(null)
                if (daftarKategori.none { it.id == kategoriTerpilih }) kategoriTerpilih = null
                StatusUiKatalog.Success(ambilKatalog())
            } catch (e: CancellationException) {
                // Dibatalkan (request lama diganti yang baru, atau halaman ditutup), bukan error
                throw e
            } catch (e: IOException) {
                StatusUiKatalog.Error(PESAN_GAGAL_TERHUBUNG)
            } catch (e: Exception) {
                StatusUiKatalog.Error(e.message ?: PESAN_ERROR_UMUM)
            }
        }
        loadKeranjang()
    }

    // Katalog langsung tersaring saat mengetik atau memilih kategori (KSR-01)
    fun loadKatalog() {
        jobKatalog?.cancel()
        jobKatalog = viewModelScope.launch {
            statusUiKatalog = StatusUiKatalog.Loading
            statusUiKatalog = try {
                StatusUiKatalog.Success(ambilKatalog())
            } catch (e: CancellationException) {
                // Dibatalkan (request lama diganti yang baru, atau halaman ditutup), bukan error
                throw e
            } catch (e: IOException) {
                StatusUiKatalog.Error(PESAN_GAGAL_TERHUBUNG)
            } catch (e: Exception) {
                StatusUiKatalog.Error(e.message ?: PESAN_ERROR_UMUM)
            }
        }
    }

    private suspend fun ambilKatalog(): List<Produk> =
        repositoryProduk.getDataProduk(kataKunci.trim().ifBlank { null }, kategoriTerpilih)

    fun loadKeranjang() {
        viewModelScope.launch {
            statusUiKeranjang = StatusUiKeranjang.Loading
            statusUiKeranjang = try {
                StatusUiKeranjang.Success(repositoryKeranjang.getKeranjang())
            } catch (e: CancellationException) {
                // Dibatalkan (request lama diganti yang baru, atau halaman ditutup), bukan error
                throw e
            } catch (e: IOException) {
                StatusUiKeranjang.Error(PESAN_GAGAL_TERHUBUNG)
            } catch (e: Exception) {
                StatusUiKeranjang.Error(e.message ?: PESAN_ERROR_UMUM)
            }
        }
    }

    fun updateKataKunci(teks: String) {
        kataKunci = teks
        loadKatalog()
    }

    fun pilihKategori(idKategori: Int?) {
        kategoriTerpilih = idKategori
        loadKatalog()
    }

    // KSR-02: mengetuk produk -> masuk keranjang, atau jumlah +1 jika sudah ada.
    // Produk stok 0 tidak dapat ditambahkan (KSR-01)
    fun tambahKeKeranjang(produk: Produk) {
        if (produk.stok == 0) return
        ubahKeranjang { repositoryKeranjang.postItemKeranjang(produk.id) }
    }

    // KSR-04: tombol "+" dan "−", jumlah minimal 1
    fun tambahJumlah(item: ItemKeranjang) {
        ubahKeranjang { repositoryKeranjang.editJumlahItem(item.id, item.jumlah + 1) }
    }

    fun kurangiJumlah(item: ItemKeranjang) {
        if (item.jumlah <= 1) return
        ubahKeranjang { repositoryKeranjang.editJumlahItem(item.id, item.jumlah - 1) }
    }

    // KSR-05: hapus satu item, dipanggil setelah dialog konfirmasi
    fun hapusItem(itemId: Int) {
        ubahKeranjang { repositoryKeranjang.hapusItemKeranjang(itemId) }
    }

    // KSR-05: kosongkan seluruh keranjang, dipanggil setelah dialog konfirmasi
    fun kosongkanKeranjang() {
        ubahKeranjang {
            repositoryKeranjang.kosongkanKeranjang()
            Keranjang(id = null, totalHarga = 0, items = emptyList())
        }
    }

    private fun ubahKeranjang(aksi: suspend () -> Keranjang) {
        if (sedangMemproses) return

        viewModelScope.launch {
            sedangMemproses = true
            try {
                statusUiKeranjang = StatusUiKeranjang.Success(aksi())
            } catch (e: CancellationException) {
                // Dibatalkan (request lama diganti yang baru, atau halaman ditutup), bukan error
                throw e
            } catch (e: IOException) {
                pesan = PESAN_GAGAL_TERHUBUNG
            } catch (e: Exception) {
                pesan = e.message ?: PESAN_ERROR_UMUM
            }
            sedangMemproses = false
        }
    }

    fun hapusPesan() {
        pesan = null
    }
}
