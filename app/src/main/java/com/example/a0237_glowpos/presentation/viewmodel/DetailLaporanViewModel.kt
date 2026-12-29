package com.example.a0237_glowpos.presentation.viewmodel

import com.example.a0237_glowpos.presentation.view.ZONA_WIB
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0237_glowpos.domain.model.Laporan
import com.example.a0237_glowpos.domain.repositori.RepositoryAuth
import com.example.a0237_glowpos.domain.repositori.RepositoryFileExport
import com.example.a0237_glowpos.domain.repositori.RepositoryLaporan
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiDetailLaporan
import kotlinx.coroutines.launch
import java.io.IOException
import java.time.ZonedDateTime

// Status memuat detail laporan (LAP-03, LAP-04)
sealed interface StatusUiDetailLaporan {
    data class Success(val laporan: Laporan) : StatusUiDetailLaporan
    data class Error(val pesan: String) : StatusUiDetailLaporan
    object Loading : StatusUiDetailLaporan
}

// Status hitung ulang, export, atau hapus laporan (LAP-06, LAP-07, FILE-01)
sealed interface StatusUiAksiLaporan {
    object Idle : StatusUiAksiLaporan
    object Loading : StatusUiAksiLaporan
    object DihitungUlang : StatusUiAksiLaporan
    object Diekspor : StatusUiAksiLaporan
    object Dihapus : StatusUiAksiLaporan
    data class Error(val pesan: String) : StatusUiAksiLaporan
}

class DetailLaporanViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryLaporan: RepositoryLaporan,
    private val repositoryAuth: RepositoryAuth,
    private val repositoryFileExport: RepositoryFileExport
) : ViewModel() {

    private val idLaporan: Int =
        savedStateHandle.get<String>(DestinasiDetailLaporan.itemIdArg)?.toIntOrNull()
            ?: error("idLaporan tidak ditemukan di SavedStateHandle")

    var statusUiDetailLaporan: StatusUiDetailLaporan by mutableStateOf(StatusUiDetailLaporan.Loading)
        private set

    var statusUiAksiLaporan: StatusUiAksiLaporan by mutableStateOf(StatusUiAksiLaporan.Idle)
        private set

    // Dipanggil setiap kali halaman dibuka, supaya judul baru langsung tampil
    fun getSatuLaporan() {
        viewModelScope.launch {
            statusUiDetailLaporan = StatusUiDetailLaporan.Loading
            statusUiDetailLaporan = try {
                StatusUiDetailLaporan.Success(repositoryLaporan.getSatuLaporan(idLaporan))
            } catch (e: IOException) {
                StatusUiDetailLaporan.Error(PESAN_GAGAL_TERHUBUNG)
            } catch (e: Exception) {
                StatusUiDetailLaporan.Error(e.message ?: PESAN_ERROR_UMUM)
            }
        }
    }

    // LAP-06: hitung ulang dengan data transaksi terbaru
    fun hitungUlangLaporan() {
        if (statusUiAksiLaporan is StatusUiAksiLaporan.Loading) return

        viewModelScope.launch {
            statusUiAksiLaporan = StatusUiAksiLaporan.Loading
            statusUiAksiLaporan = try {
                val laporan = repositoryLaporan.hitungUlangLaporan(idLaporan)
                statusUiDetailLaporan = StatusUiDetailLaporan.Success(laporan)
                StatusUiAksiLaporan.DihitungUlang
            } catch (e: IOException) {
                StatusUiAksiLaporan.Error(PESAN_GAGAL_TERHUBUNG)
            } catch (e: Exception) {
                StatusUiAksiLaporan.Error(e.message ?: PESAN_ERROR_UMUM)
            }
        }
    }

    // FILE-01, FILE-02: simpan laporan sebagai file CSV di folder akun yang sedang login.
    // Nama toko dan id akun diambil dari profil
    fun exportCsv() {
        val laporan = (statusUiDetailLaporan as? StatusUiDetailLaporan.Success)?.laporan ?: return
        if (statusUiAksiLaporan is StatusUiAksiLaporan.Loading) return

        viewModelScope.launch {
            statusUiAksiLaporan = StatusUiAksiLaporan.Loading
            statusUiAksiLaporan = try {
                val pengguna = repositoryAuth.getProfil()
                val waktuExport = ZonedDateTime.now(ZONA_WIB)
                repositoryFileExport.simpanFileCsv(
                    idPengguna = pengguna.id,
                    namaFile = namaFileExport(laporan.jenis, waktuExport),
                    baris = barisCsvLaporan(laporan, pengguna.namaToko, waktuExport)
                )
                StatusUiAksiLaporan.Diekspor
            } catch (e: IOException) {
                StatusUiAksiLaporan.Error(PESAN_GAGAL_TERHUBUNG)
            } catch (e: Exception) {
                StatusUiAksiLaporan.Error(e.message ?: PESAN_ERROR_UMUM)
            }
        }
    }

    // LAP-07: dipanggil setelah dialog konfirmasi
    fun hapusSatuLaporan() {
        if (statusUiAksiLaporan is StatusUiAksiLaporan.Loading) return

        viewModelScope.launch {
            statusUiAksiLaporan = StatusUiAksiLaporan.Loading
            statusUiAksiLaporan = try {
                repositoryLaporan.hapusSatuLaporan(idLaporan)
                StatusUiAksiLaporan.Dihapus
            } catch (e: IOException) {
                StatusUiAksiLaporan.Error(PESAN_GAGAL_TERHUBUNG)
            } catch (e: Exception) {
                StatusUiAksiLaporan.Error(e.message ?: PESAN_ERROR_UMUM)
            }
        }
    }

    fun resetStatusAksi() {
        statusUiAksiLaporan = StatusUiAksiLaporan.Idle
    }
}
