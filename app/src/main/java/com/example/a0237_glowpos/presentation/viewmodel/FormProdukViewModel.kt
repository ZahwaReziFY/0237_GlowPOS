package com.example.a0237_glowpos.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0237_glowpos.domain.model.FotoProduk
import com.example.a0237_glowpos.domain.model.Kategori
import com.example.a0237_glowpos.domain.repositori.RepositoryKategori
import com.example.a0237_glowpos.domain.repositori.RepositoryProduk
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiFormProduk
import kotlinx.coroutines.launch
import java.io.IOException

// Status memuat kategori untuk dropdown dan data produk lama (saat edit)
sealed interface StatusUiAmbilProduk {
    object Success : StatusUiAmbilProduk
    data class Error(val pesan: String) : StatusUiAmbilProduk
    object Loading : StatusUiAmbilProduk
}

// Status menyimpan produk (PRD-01, PRD-06)
sealed interface StatusUiSimpanProduk {
    object Idle : StatusUiSimpanProduk
    object Loading : StatusUiSimpanProduk
    object Success : StatusUiSimpanProduk
    data class Error(val pesan: String) : StatusUiSimpanProduk
}

// PRD-03: format dan ukuran foto
private val FORMAT_FOTO_BOLEH = listOf("image/jpeg", "image/png")
const val UKURAN_FOTO_MAKS = 2 * 1024 * 1024
private const val PESAN_FORMAT_FOTO = "Format foto harus JPG, JPEG, atau PNG"
private const val PESAN_UKURAN_FOTO = "Ukuran foto maksimal 2 MB"

// PRD-06: pesan dari server yang ditampilkan di bawah kolom harga
private const val PESAN_HARGA_TERKUNCI = "Harga tidak dapat diubah karena produk sedang ada di keranjang"

class FormProdukViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryProduk: RepositoryProduk,
    private val repositoryKategori: RepositoryKategori
) : ViewModel() {

    // Ada id -> edit, tidak ada id -> tambah
    private val idProduk: Int? =
        savedStateHandle.get<String>(DestinasiFormProduk.itemIdArg)?.toIntOrNull()

    val modeEdit: Boolean = idProduk != null

    var uiStateProduk by mutableStateOf(UIStateProduk())
        private set

    // Pilihan dropdown kategori (PRD-01, PRD-02)
    var daftarKategori by mutableStateOf<List<Kategori>>(emptyList())
        private set

    // Foto lama di server (saat edit) dan foto baru dari galeri (PRD-03, PRD-06)
    var fotoLamaUrl by mutableStateOf<String?>(null)
        private set
    var fotoBaru by mutableStateOf<FotoProduk?>(null)
        private set
    var errorFoto by mutableStateOf<String?>(null)
        private set

    var statusUiAmbilProduk: StatusUiAmbilProduk by mutableStateOf(StatusUiAmbilProduk.Loading)
        private set

    var statusUiSimpanProduk: StatusUiSimpanProduk by mutableStateOf(StatusUiSimpanProduk.Idle)
        private set

    private var produkSudahDimuat = false

    // Dipanggil setiap kali halaman dibuka, supaya kategori yang baru ditambah
    // dari halaman Kategori langsung muncul di dropdown (PRD-02)
    fun loadData() {
        viewModelScope.launch {
            statusUiAmbilProduk = StatusUiAmbilProduk.Loading
            statusUiAmbilProduk = try {
                daftarKategori = repositoryKategori.getDataKategori(null)

                // Data produk lama hanya dimuat sekali, supaya isian yang sudah diubah tidak hilang
                if (idProduk != null && !produkSudahDimuat) {
                    val produk = repositoryProduk.getSatuProduk(idProduk)
                    uiStateProduk = produk.toDetailProduk().toUIStateProduk()
                    fotoLamaUrl = produk.fotoUrl
                    produkSudahDimuat = true
                }
                StatusUiAmbilProduk.Success
            } catch (e: IOException) {
                StatusUiAmbilProduk.Error(PESAN_GAGAL_TERHUBUNG)
            } catch (e: Exception) {
                StatusUiAmbilProduk.Error(e.message ?: PESAN_ERROR_UMUM)
            }
        }
    }

    fun updateUiState(detailProduk: DetailProduk) {
        uiStateProduk = detailProduk.toUIStateProduk()
        if (statusUiSimpanProduk is StatusUiSimpanProduk.Error) {
            statusUiSimpanProduk = StatusUiSimpanProduk.Idle
        }
    }

    // PRD-03: file selain JPG, JPEG, PNG atau lebih dari 2 MB ditolak aplikasi
    fun pilihFoto(foto: FotoProduk) {
        when {
            foto.mimeType !in FORMAT_FOTO_BOLEH -> errorFoto = PESAN_FORMAT_FOTO
            foto.bytes.size > UKURAN_FOTO_MAKS -> errorFoto = PESAN_UKURAN_FOTO
            else -> {
                fotoBaru = foto
                errorFoto = null
            }
        }
    }

    // PRD-01 (tambah) atau PRD-06 (edit)
    fun simpanProduk() {
        if (!uiStateProduk.isEntryValid || statusUiSimpanProduk is StatusUiSimpanProduk.Loading) return

        viewModelScope.launch {
            statusUiSimpanProduk = StatusUiSimpanProduk.Loading
            val input = uiStateProduk.detailProduk.toInputProduk()

            statusUiSimpanProduk = try {
                if (idProduk == null) {
                    repositoryProduk.postDataProduk(input, fotoBaru)
                } else {
                    repositoryProduk.editSatuProduk(idProduk, input, fotoBaru)
                }
                StatusUiSimpanProduk.Success
            } catch (e: IOException) {
                StatusUiSimpanProduk.Error(PESAN_GAGAL_TERHUBUNG)
            } catch (e: Exception) {
                val pesan = e.message ?: PESAN_ERROR_UMUM
                when (pesan) {
                    // Tampil di bawah kolom harga modal dan harga jual (PRD-06, prototype Figma)
                    PESAN_HARGA_TERKUNCI -> {
                        uiStateProduk = uiStateProduk.copy(
                            errorProduk = uiStateProduk.errorProduk.copy(hargaModal = pesan, hargaJual = pesan),
                            isEntryValid = false
                        )
                        StatusUiSimpanProduk.Idle
                    }
                    // Penolakan foto dari server tampil di bawah pemilih foto (PRD-03)
                    PESAN_FORMAT_FOTO, PESAN_UKURAN_FOTO -> {
                        errorFoto = pesan
                        fotoBaru = null
                        StatusUiSimpanProduk.Idle
                    }
                    else -> StatusUiSimpanProduk.Error(pesan)
                }
            }
        }
    }
}
