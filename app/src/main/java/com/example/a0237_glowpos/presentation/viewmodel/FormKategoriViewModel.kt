package com.example.a0237_glowpos.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0237_glowpos.domain.repositori.RepositoryKategori
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiFormKategori
import kotlinx.coroutines.launch
import java.io.IOException

// Status mengambil data kategori lama untuk diedit
sealed interface StatusUiAmbilKategori {
    object Success : StatusUiAmbilKategori
    data class Error(val pesan: String) : StatusUiAmbilKategori
    object Loading : StatusUiAmbilKategori
}

// Status menyimpan kategori (KAT-01, KAT-03)
sealed interface StatusUiSimpanKategori {
    object Idle : StatusUiSimpanKategori
    object Loading : StatusUiSimpanKategori
    object Success : StatusUiSimpanKategori
    data class Error(val pesan: String) : StatusUiSimpanKategori
}

// Pesan dari server yang ditampilkan di bawah kolom Nama kategori (KAT-01)
private const val PESAN_KATEGORI_SUDAH_ADA = "Kategori sudah ada"

class FormKategoriViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryKategori: RepositoryKategori
) : ViewModel() {

    // Ada id -> edit, tidak ada id -> tambah
    private val idKategori: Int? =
        savedStateHandle.get<String>(DestinasiFormKategori.itemIdArg)?.toIntOrNull()

    val modeEdit: Boolean = idKategori != null

    var uiStateKategori by mutableStateOf(UIStateKategori())
        private set

    var statusUiAmbilKategori: StatusUiAmbilKategori by mutableStateOf(
        if (modeEdit) StatusUiAmbilKategori.Loading else StatusUiAmbilKategori.Success
    )
        private set

    var statusUiSimpanKategori: StatusUiSimpanKategori by mutableStateOf(StatusUiSimpanKategori.Idle)
        private set

    init {
        if (modeEdit) loadKategori()
    }

    // Isi form dengan data kategori yang akan diedit (KAT-03)
    fun loadKategori() {
        val id = idKategori ?: return
        viewModelScope.launch {
            statusUiAmbilKategori = StatusUiAmbilKategori.Loading
            statusUiAmbilKategori = try {
                val kategori = repositoryKategori.getSatuKategori(id)
                uiStateKategori = kategori.toDetailKategori().toUIStateKategori()
                StatusUiAmbilKategori.Success
            } catch (e: IOException) {
                StatusUiAmbilKategori.Error(PESAN_GAGAL_TERHUBUNG)
            } catch (e: Exception) {
                StatusUiAmbilKategori.Error(e.message ?: PESAN_ERROR_UMUM)
            }
        }
    }

    fun updateUiState(detailKategori: DetailKategori) {
        uiStateKategori = detailKategori.toUIStateKategori()
        if (statusUiSimpanKategori is StatusUiSimpanKategori.Error) {
            statusUiSimpanKategori = StatusUiSimpanKategori.Idle
        }
    }

    // KAT-01 (tambah) atau KAT-03 (edit)
    fun simpanKategori() {
        if (!uiStateKategori.isEntryValid || statusUiSimpanKategori is StatusUiSimpanKategori.Loading) return

        viewModelScope.launch {
            statusUiSimpanKategori = StatusUiSimpanKategori.Loading
            val detail = uiStateKategori.detailKategori
            val nama = detail.namaKategori.trim()
            val deskripsi = detail.deskripsi.trim().ifBlank { null }

            statusUiSimpanKategori = try {
                if (idKategori == null) {
                    repositoryKategori.postDataKategori(nama, deskripsi)
                } else {
                    repositoryKategori.editSatuKategori(idKategori, nama, deskripsi)
                }
                StatusUiSimpanKategori.Success
            } catch (e: IOException) {
                StatusUiSimpanKategori.Error(PESAN_GAGAL_TERHUBUNG)
            } catch (e: Exception) {
                val pesan = e.message ?: PESAN_ERROR_UMUM
                if (pesan == PESAN_KATEGORI_SUDAH_ADA) {
                    // Tampilkan di bawah kolom Nama kategori dan nonaktifkan tombol Simpan
                    uiStateKategori = uiStateKategori.copy(
                        errorKategori = uiStateKategori.errorKategori.copy(namaKategori = pesan),
                        isEntryValid = false
                    )
                    StatusUiSimpanKategori.Idle
                } else {
                    StatusUiSimpanKategori.Error(pesan)
                }
            }
        }
    }
}
