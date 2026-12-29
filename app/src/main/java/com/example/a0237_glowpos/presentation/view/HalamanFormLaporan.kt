package com.example.a0237_glowpos.presentation.view

import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarHost
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0237_glowpos.R
import com.example.a0237_glowpos.presentation.viewmodel.FormLaporanViewModel
import com.example.a0237_glowpos.presentation.viewmodel.JENIS_BULANAN
import com.example.a0237_glowpos.presentation.viewmodel.JENIS_HARIAN
import com.example.a0237_glowpos.presentation.viewmodel.PenyediaViewModel
import com.example.a0237_glowpos.presentation.viewmodel.StatusUiAmbilLaporan
import com.example.a0237_glowpos.presentation.viewmodel.StatusUiSimpanLaporan
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZoneOffset

// Halaman 15: Form Laporan. Buat (jenis dan periode) atau edit (judul)
// (SRS Tabel 3, LAP-01, LAP-05, prototype Figma frame 15 dan 22)
@Composable
fun FormLaporanScreen(
    navigateBack: () -> Unit,
    // Kembali ke halaman sebelumnya dengan pesan snackbar
    navigateBackDenganPesan: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FormLaporanViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val labelCobaLagi = stringResource(R.string.coba_lagi)
    val statusUiSimpan = viewModel.statusUiSimpanLaporan
    val pesanBerhasil = stringResource(
        if (viewModel.modeEdit) R.string.judul_laporan_diubah else R.string.laporan_dibuat
    )

    LaunchedEffect(statusUiSimpan) {
        if (statusUiSimpan is StatusUiSimpanLaporan.Success) {
            navigateBackDenganPesan(pesanBerhasil)
        }
        // Error umum ditampilkan dengan snackbar (SRS 4.1), dengan tombol "Coba Lagi"
        // jika server tidak bisa dihubungi (UMUM-04)
        if (statusUiSimpan is StatusUiSimpanLaporan.Error) {
            snackbarHostState.tampilkanPesan(statusUiSimpan.pesan, labelCobaLagi, onCobaLagi = viewModel::simpanLaporan)
        }
    }

    Scaffold(
        topBar = {
            TopBarKembali(
                judul = stringResource(
                    if (viewModel.modeEdit) R.string.ubah_judul_laporan else R.string.buat_laporan
                ),
                navigateUp = navigateBack,
                modifier = Modifier.statusBarsPadding()
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier
    ) { innerPadding ->
        when (val status = viewModel.statusUiAmbilLaporan) {
            is StatusUiAmbilLaporan.Loading -> TampilanMemuat(Modifier.padding(innerPadding))
            is StatusUiAmbilLaporan.Error -> TampilanGagal(
                pesan = status.pesan,
                onCobaLagi = viewModel::loadLaporan,
                modifier = Modifier.padding(innerPadding)
            )
            is StatusUiAmbilLaporan.Success -> Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = dimensionResource(R.dimen.padding_large))
            ) {
                val sedangMemuat = statusUiSimpan is StatusUiSimpanLaporan.Loading

                KartuPutih {
                    if (viewModel.modeEdit) {
                        FormUbahJudul(viewModel = viewModel, enabled = !sedangMemuat)
                    } else {
                        FormBuatLaporan(viewModel = viewModel, enabled = !sedangMemuat)
                    }

                }
                Spacer(Modifier.height(dimensionResource(R.dimen.padding_medium)))

                // Tombol "Simpan" nonaktif sampai isian benar (UMUM-05)
                TombolUtama(
                    teks = stringResource(R.string.simpan),
                    onClick = viewModel::simpanLaporan,
                    enabled = viewModel.isEntryValid,
                    sedangMemuat = sedangMemuat
                )
            }
        }
    }
}

// LAP-01: pilih jenis Harian (tanggal) atau Bulanan (bulan)
@Composable
private fun FormBuatLaporan(viewModel: FormLaporanViewModel, enabled: Boolean) {
    var tampilKalender by remember { mutableStateOf(false) }
    val hariIni = remember { LocalDate.now(ZoneId.of("Asia/Jakarta")) }
    // Pilihan bulan: bulan ini dan 35 bulan sebelumnya (tidak ada bulan di masa depan)
    val pilihanBulan = remember { (0L until 36L).map { YearMonth.from(hariIni).minusMonths(it) } }

    Text(
        text = stringResource(R.string.jenis_laporan),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurface
    )
    Spacer(Modifier.height(dimensionResource(R.dimen.padding_small)))
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        PilihanMetode(
            teks = stringResource(R.string.harian),
            terpilih = viewModel.jenis == JENIS_HARIAN,
            enabled = enabled,
            onClick = { viewModel.pilihJenis(JENIS_HARIAN) },
            modifier = Modifier.weight(1f)
        )
        PilihanMetode(
            teks = stringResource(R.string.bulanan),
            terpilih = viewModel.jenis == JENIS_BULANAN,
            enabled = enabled,
            onClick = { viewModel.pilihJenis(JENIS_BULANAN) },
            modifier = Modifier.weight(1f)
        )
    }
    Spacer(Modifier.height(dimensionResource(R.dimen.padding_medium)))

    if (viewModel.jenis == JENIS_HARIAN) {
        Text(
            text = stringResource(R.string.label_tanggal),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(dimensionResource(R.dimen.padding_small)))
        KolomPilih(
            teks = viewModel.tanggal?.let { formatTanggal(it) },
            placeholder = stringResource(R.string.pilih_tanggal),
            enabled = enabled,
            onClick = { tampilKalender = true }
        )
    } else {
        Text(
            text = stringResource(R.string.label_bulan),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(dimensionResource(R.dimen.padding_small)))
        var terbuka by remember { mutableStateOf(false) }
        // Daftar bulan muncul dari kolom yang diketuk (DropdownMenu Material 3)
        Box {
            KolomPilih(
                teks = viewModel.bulan?.let { formatBulan(it) },
                placeholder = stringResource(R.string.pilih_bulan),
                enabled = enabled,
                onClick = { terbuka = true }
            )
            DropdownMenu(expanded = terbuka, onDismissRequest = { terbuka = false }) {
                pilihanBulan.forEach { bulan ->
                    DropdownMenuItem(
                        text = { Text(formatBulan(bulan)) },
                        onClick = {
                            viewModel.pilihBulan(bulan)
                            terbuka = false
                        }
                    )
                }
            }
        }
    }

    // "Periode tidak boleh di masa depan" atau "Laporan untuk periode ini sudah ada" (LAP-01)
    val errorPeriode = viewModel.errorPeriode
    if (errorPeriode != null) {
        Text(
            text = errorPeriode,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = dimensionResource(R.dimen.padding_extra_small))
        )
    }

    if (tampilKalender) {
        DialogPilihTanggal(
            tanggalAwal = viewModel.tanggal ?: hariIni,
            batasAkhir = hariIni,
            onPilih = viewModel::pilihTanggal,
            onTutup = { tampilKalender = false }
        )
    }
}

// LAP-05: hanya judul yang bisa diubah; jenis dan periode hanya ditampilkan
@Composable
private fun FormUbahJudul(viewModel: FormLaporanViewModel, enabled: Boolean) {
    KolomIsian(
        label = stringResource(R.string.label_judul_laporan),
        value = viewModel.judul,
        onValueChange = viewModel::updateJudul,
        placeholder = stringResource(R.string.label_judul_laporan),
        pesanError = viewModel.errorJudul,
        imeAction = ImeAction.Done,
        enabled = enabled,
        onDone = viewModel::simpanLaporan
    )
    val laporan = viewModel.laporanLama
    if (laporan != null) {
        Spacer(Modifier.height(dimensionResource(R.dimen.padding_medium)))
        BarisNilaiKecil(stringResource(R.string.label_jenis), labelJenis(laporan.jenis))
        BarisNilaiKecil(stringResource(R.string.label_periode), formatPeriode(laporan.jenis, laporan.tanggalMulai))
    }
}

@Composable
private fun BarisNilaiKecil(label: String, nilai: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = dimensionResource(R.dimen.padding_extra_small))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(text = nilai, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
    }
}

// Kolom yang dibuka dengan ketukan, contoh "01 Des 2026 ▾" (prototype Figma)
@Composable
private fun KolomPilih(
    teks: String?,
    placeholder: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val sumber = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        enabled = enabled,
        interactionSource = sumber,
        shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_kecil)),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier
            .efekTekan(sumber)
            .fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.padding_medium), vertical = 16.dp)
        ) {
            Text(
                text = teks ?: placeholder,
                style = MaterialTheme.typography.bodyLarge,
                color = if (teks != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            Icon(imageVector = Icons.Filled.ArrowDropDown, contentDescription = null)
        }
    }
}

// Kalender untuk memilih tanggal laporan harian. Tanggal setelah hari ini
// tidak bisa dipilih (LAP-01)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DialogPilihTanggal(
    tanggalAwal: LocalDate,
    batasAkhir: LocalDate,
    onPilih: (LocalDate) -> Unit,
    onTutup: () -> Unit
) {
    val batasMillis = batasAkhir.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    val state = rememberDatePickerState(
        initialSelectedDateMillis = tanggalAwal.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean = utcTimeMillis <= batasMillis
        }
    )

    DatePickerDialog(
        onDismissRequest = onTutup,
        confirmButton = {
            TextButton(onClick = {
                state.selectedDateMillis?.let {
                    onPilih(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate())
                }
                onTutup()
            }) {
                Text(stringResource(R.string.pilih))
            }
        },
        dismissButton = {
            TextButton(onClick = onTutup) { Text(stringResource(R.string.batal)) }
        }
    ) {
        DatePicker(state = state)
    }
}
