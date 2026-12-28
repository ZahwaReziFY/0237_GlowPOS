package com.example.a0237_glowpos.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0237_glowpos.domain.repositori.RepositoryAuth
import com.example.a0237_glowpos.domain.repositori.RepositoryFileExport
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiPenampilFile
import kotlinx.coroutines.launch
import java.io.IOException

// Status membaca isi file CSV (FILE-04)
sealed interface StatusUiPenampilFile {
    data class Success(val baris: List<List<String>>) : StatusUiPenampilFile
    data class Error(val pesan: String) : StatusUiPenampilFile
    object Loading : StatusUiPenampilFile
}

class PenampilFileViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryAuth: RepositoryAuth,
    private val repositoryFileExport: RepositoryFileExport
) : ViewModel() {

    val namaFile: String = savedStateHandle.get<String>(DestinasiPenampilFile.itemIdArg) ?: ""

    var statusUiPenampilFile: StatusUiPenampilFile by mutableStateOf(StatusUiPenampilFile.Loading)
        private set

    init {
        loadIsiFile()
    }

    // FILE-04: aplikasi membuka dan membaca file sendiri, lalu menampilkannya sebagai tabel
    fun loadIsiFile() {
        viewModelScope.launch {
            statusUiPenampilFile = StatusUiPenampilFile.Loading
            statusUiPenampilFile = try {
                val idPengguna = repositoryAuth.getProfil().id
                StatusUiPenampilFile.Success(repositoryFileExport.bacaFileCsv(idPengguna, namaFile))
            } catch (e: IOException) {
                StatusUiPenampilFile.Error(PESAN_GAGAL_TERHUBUNG)
            } catch (e: Exception) {
                StatusUiPenampilFile.Error(e.message ?: PESAN_ERROR_UMUM)
            }
        }
    }
}
