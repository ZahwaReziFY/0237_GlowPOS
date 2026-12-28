package com.example.a0237_glowpos.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0237_glowpos.domain.model.FileExport
import com.example.a0237_glowpos.domain.repositori.RepositoryAuth
import com.example.a0237_glowpos.domain.repositori.RepositoryFileExport
import kotlinx.coroutines.launch
import java.io.IOException

// Status memuat daftar file export (FILE-03)
sealed interface StatusUiFileExport {
    data class Success(val file: List<FileExport> = listOf()) : StatusUiFileExport
    data class Error(val pesan: String) : StatusUiFileExport
    object Loading : StatusUiFileExport
}

// Pesan snackbar setelah file dihapus (SRS 4.1)
private const val PESAN_FILE_DIHAPUS = "File berhasil dihapus"

class FileExportViewModel(
    private val repositoryAuth: RepositoryAuth,
    private val repositoryFileExport: RepositoryFileExport
) : ViewModel() {

    var statusUiFileExport: StatusUiFileExport by mutableStateOf(StatusUiFileExport.Loading)
        private set

    var sedangMenghapus by mutableStateOf(false)
        private set

    // Pesan untuk snackbar
    var pesan by mutableStateOf<String?>(null)
        private set

    // Id akun yang sedang login, menentukan folder file (FILE-03)
    private var idPengguna: Int? = null

    private suspend fun ambilIdPengguna(): Int =
        idPengguna ?: repositoryAuth.getProfil().id.also { idPengguna = it }

    // Dipanggil setiap kali halaman dibuka
    fun loadFile() {
        viewModelScope.launch {
            statusUiFileExport = StatusUiFileExport.Loading
            statusUiFileExport = try {
                StatusUiFileExport.Success(repositoryFileExport.getDaftarFile(ambilIdPengguna()))
            } catch (e: IOException) {
                StatusUiFileExport.Error(PESAN_GAGAL_TERHUBUNG)
            } catch (e: Exception) {
                StatusUiFileExport.Error(e.message ?: PESAN_ERROR_UMUM)
            }
        }
    }

    // FILE-05: dipanggil setelah pemilik menekan "Ya" di dialog konfirmasi
    fun hapusFile(namaFile: String) {
        if (sedangMenghapus) return

        viewModelScope.launch {
            sedangMenghapus = true
            pesan = try {
                repositoryFileExport.hapusFile(ambilIdPengguna(), namaFile)
                loadFile()
                PESAN_FILE_DIHAPUS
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
