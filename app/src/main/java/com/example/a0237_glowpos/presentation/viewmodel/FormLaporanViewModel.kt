package com.example.a0237_glowpos.presentation.viewmodel

import com.example.a0237_glowpos.presentation.view.ZONA_WIB
import com.example.a0237_glowpos.domain.model.JENIS_HARIAN
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0237_glowpos.domain.model.Laporan
import com.example.a0237_glowpos.domain.repositori.RepositoryLaporan
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiFormLaporan
import kotlinx.coroutines.launch
import java.io.IOException
import java.time.LocalDate
import java.time.YearMonth

// Status mengambil laporan lama untuk diedit judulnya
sealed interface StatusUiAmbilLaporan {
    object Success : StatusUiAmbilLaporan
    data class Error(val pesan: String) : StatusUiAmbilLaporan
    object Loading : StatusUiAmbilLaporan
}

// Status menyimpan laporan (LAP-01, LAP-05)
sealed interface StatusUiSimpanLaporan {
    object Idle : StatusUiSimpanLaporan
    object Loading : StatusUiSimpanLaporan
    object Success : StatusUiSimpanLaporan
    data class Error(val pesan: String) : StatusUiSimpanLaporan
}

// Pesan dari server yang ditampilkan di bawah kolom periode (LAP-01)
private const val PESAN_PERIODE_MASA_DEPAN = "Periode tidak boleh di masa depan"
private const val PESAN_LAPORAN_SUDAH_ADA = "Laporan untuk periode ini sudah ada"

class FormLaporanViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryLaporan: RepositoryLaporan
) : ViewModel() {

    // Ada id -> ubah judul, tidak ada id -> buat laporan baru
    private val idLaporan: Int? =
        savedStateHandle.get<String>(DestinasiFormLaporan.itemIdArg)?.toIntOrNull()

    val modeEdit: Boolean = idLaporan != null

    // Hari ini menurut WIB, untuk menolak periode di masa depan (LAP-01)
    private val hariIni: LocalDate = LocalDate.now(ZONA_WIB)

    // ---------- Buat laporan (LAP-01) ----------
    var jenis by mutableStateOf(JENIS_HARIAN)
        private set
    var tanggal by mutableStateOf<LocalDate?>(null)
        private set
    var bulan by mutableStateOf<YearMonth?>(null)
        private set
    var errorPeriode by mutableStateOf<String?>(null)
        private set

    // ---------- Ubah judul (LAP-05) ----------
    var laporanLama by mutableStateOf<Laporan?>(null)
        private set
    var judul by mutableStateOf("")
        private set
    var errorJudul by mutableStateOf<String?>(null)
        private set

    var statusUiAmbilLaporan: StatusUiAmbilLaporan by mutableStateOf(
        if (modeEdit) StatusUiAmbilLaporan.Loading else StatusUiAmbilLaporan.Success
    )
        private set

    var statusUiSimpanLaporan: StatusUiSimpanLaporan by mutableStateOf(StatusUiSimpanLaporan.Idle)
        private set

    // Tombol "Simpan" aktif jika isian benar (UMUM-05)
    val isEntryValid: Boolean
        get() = if (modeEdit) {
            validasiJudulLaporan(judul) == null
        } else {
            errorPeriode == null && when (jenis) {
                JENIS_HARIAN -> tanggal != null
                else -> bulan != null
            }
        }

    init {
        if (modeEdit) loadLaporan()
    }

    fun loadLaporan() {
        val id = idLaporan ?: return
        viewModelScope.launch {
            statusUiAmbilLaporan = StatusUiAmbilLaporan.Loading
            statusUiAmbilLaporan = try {
                val laporan = repositoryLaporan.getSatuLaporan(id)
                laporanLama = laporan
                judul = laporan.judul
                StatusUiAmbilLaporan.Success
            } catch (e: IOException) {
                StatusUiAmbilLaporan.Error(PESAN_GAGAL_TERHUBUNG)
            } catch (e: Exception) {
                StatusUiAmbilLaporan.Error(e.message ?: PESAN_ERROR_UMUM)
            }
        }
    }

    fun pilihJenis(jenisBaru: String) {
        jenis = jenisBaru
        errorPeriode = cekPeriode()
        resetErrorSimpan()
    }

    fun pilihTanggal(tanggalBaru: LocalDate) {
        tanggal = tanggalBaru
        errorPeriode = cekPeriode()
        resetErrorSimpan()
    }

    fun pilihBulan(bulanBaru: YearMonth) {
        bulan = bulanBaru
        errorPeriode = cekPeriode()
        resetErrorSimpan()
    }

    fun updateJudul(teks: String) {
        judul = teks
        errorJudul = validasiJudulLaporan(teks)
        resetErrorSimpan()
    }

    // LAP-01: periode tidak boleh di masa depan
    private fun cekPeriode(): String? {
        val diMasaDepan = when (jenis) {
            JENIS_HARIAN -> tanggal?.isAfter(hariIni) == true
            else -> bulan?.isAfter(YearMonth.from(hariIni)) == true
        }
        return if (diMasaDepan) PESAN_PERIODE_MASA_DEPAN else null
    }

    private fun resetErrorSimpan() {
        if (statusUiSimpanLaporan is StatusUiSimpanLaporan.Error) {
            statusUiSimpanLaporan = StatusUiSimpanLaporan.Idle
        }
    }

    fun simpanLaporan() {
        if (!isEntryValid || statusUiSimpanLaporan is StatusUiSimpanLaporan.Loading) return

        viewModelScope.launch {
            statusUiSimpanLaporan = StatusUiSimpanLaporan.Loading
            statusUiSimpanLaporan = try {
                if (idLaporan == null) {
                    // Periode dikirim "YYYY-MM-DD" (harian) atau "YYYY-MM" (bulanan)
                    val periode = if (jenis == JENIS_HARIAN) tanggal.toString() else bulan.toString()
                    repositoryLaporan.postDataLaporan(jenis, periode)
                } else {
                    repositoryLaporan.editJudulLaporan(idLaporan, judul.trim())
                }
                StatusUiSimpanLaporan.Success
            } catch (e: IOException) {
                StatusUiSimpanLaporan.Error(PESAN_GAGAL_TERHUBUNG)
            } catch (e: Exception) {
                val pesan = e.message ?: PESAN_ERROR_UMUM
                if (pesan == PESAN_PERIODE_MASA_DEPAN || pesan == PESAN_LAPORAN_SUDAH_ADA) {
                    // Tampil di bawah kolom periode
                    errorPeriode = pesan
                    StatusUiSimpanLaporan.Idle
                } else {
                    StatusUiSimpanLaporan.Error(pesan)
                }
            }
        }
    }
}
