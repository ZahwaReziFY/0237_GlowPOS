package com.example.a0237_glowpos.presentation.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0237_glowpos.R
import com.example.a0237_glowpos.domain.model.Laporan
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiDetailLaporan
import com.example.a0237_glowpos.presentation.viewmodel.DetailLaporanViewModel
import com.example.a0237_glowpos.presentation.viewmodel.PenyediaViewModel
import com.example.a0237_glowpos.presentation.viewmodel.StatusUiAksiLaporan
import com.example.a0237_glowpos.presentation.viewmodel.StatusUiDetailLaporan

// Halaman 16: Detail Laporan (SRS Tabel 3, LAP-03, LAP-04, LAP-06, LAP-07)
@Composable
fun DetailLaporanScreen(
    navigateBack: () -> Unit,
    navigateToEditItem: (Int) -> Unit,
    // Kembali ke Daftar Laporan dengan pesan "Laporan berhasil dihapus"
    navigateBackDenganPesan: (String) -> Unit,
    modifier: Modifier = Modifier,
    // Pesan snackbar, contoh "Judul laporan berhasil diubah"
    pesanAwal: String? = null,
    viewModel: DetailLaporanViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var tampilDialogHapus by rememberSaveable { mutableStateOf(false) }
    val statusUiAksi = viewModel.statusUiAksiLaporan
    val pesanDihitungUlang = stringResource(R.string.laporan_dihitung_ulang)
    val pesanDihapus = stringResource(R.string.laporan_dihapus)

    // Dimuat ulang setiap kali halaman dibuka, supaya judul baru langsung tampil
    LaunchedEffect(Unit) {
        viewModel.getSatuLaporan()
    }

    LaunchedEffect(pesanAwal) {
        if (!pesanAwal.isNullOrBlank()) snackbarHostState.showSnackbar(pesanAwal)
    }

    LaunchedEffect(statusUiAksi) {
        when (statusUiAksi) {
            is StatusUiAksiLaporan.DihitungUlang -> {
                viewModel.resetStatusAksi()
                snackbarHostState.showSnackbar(pesanDihitungUlang)
            }
            is StatusUiAksiLaporan.Dihapus -> {
                tampilDialogHapus = false
                navigateBackDenganPesan(pesanDihapus)
            }
            is StatusUiAksiLaporan.Error -> {
                tampilDialogHapus = false
                viewModel.resetStatusAksi()
                snackbarHostState.showSnackbar(statusUiAksi.pesan)
            }
            else -> Unit
        }
    }

    Scaffold(
        topBar = {
            TopBarKembali(
                judul = stringResource(DestinasiDetailLaporan.titleRes),
                navigateUp = navigateBack,
                modifier = Modifier.statusBarsPadding()
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier
    ) { innerPadding ->
        when (val status = viewModel.statusUiDetailLaporan) {
            is StatusUiDetailLaporan.Loading -> TampilanMemuat(Modifier.padding(innerPadding))
            is StatusUiDetailLaporan.Error -> TampilanGagal(
                pesan = status.pesan,
                onCobaLagi = viewModel::getSatuLaporan,
                modifier = Modifier.padding(innerPadding)
            )
            is StatusUiDetailLaporan.Success -> DetailLaporanBody(
                laporan = status.laporan,
                sedangMenghitung = statusUiAksi is StatusUiAksiLaporan.Loading && !tampilDialogHapus,
                onHitungUlangClick = viewModel::hitungUlangLaporan,
                onEditClick = { navigateToEditItem(status.laporan.id) },
                onHapusClick = { tampilDialogHapus = true },
                modifier = Modifier.padding(innerPadding)
            )
        }
    }

    // LAP-07, UMUM-06: dialog konfirmasi hapus
    if (tampilDialogHapus) {
        DialogKonfirmasi(
            pesan = stringResource(R.string.tanya_hapus_laporan),
            onYa = viewModel::hapusSatuLaporan,
            onBatal = { tampilDialogHapus = false },
            sedangMemuat = statusUiAksi is StatusUiAksiLaporan.Loading
        )
    }
}

@Composable
fun DetailLaporanBody(
    laporan: Laporan,
    sedangMenghitung: Boolean,
    onHitungUlangClick: () -> Unit,
    onEditClick: () -> Unit,
    onHapusClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val jarak = dimensionResource(R.dimen.padding_medium)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = dimensionResource(R.dimen.padding_large))
    ) {
        Text(
            text = laporan.judul,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(Modifier.height(jarak))

        // LAP-03: total omzet dan total laba
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            KartuRingkasan(
                label = stringResource(R.string.total_omzet),
                nilai = formatRupiah(laporan.totalOmzet),
                warnaLatar = MaterialTheme.colorScheme.primary,
                warnaLabel = MaterialTheme.colorScheme.tertiary,
                warnaNilai = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.weight(1f)
            )
            KartuRingkasan(
                label = stringResource(R.string.total_laba),
                nilai = formatRupiah(laporan.totalLaba),
                warnaLatar = MaterialTheme.colorScheme.tertiary,
                warnaLabel = MaterialTheme.colorScheme.onTertiary,
                warnaNilai = MaterialTheme.colorScheme.onTertiary,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(jarak))

        // LAP-03, LAP-04: jenis, periode, jumlah transaksi, item terjual, waktu perhitungan
        KartuPutih {
            BarisLaporan(stringResource(R.string.label_jenis), labelJenis(laporan.jenis))
            GarisLaporan()
            BarisLaporan(stringResource(R.string.label_periode), formatPeriode(laporan.jenis, laporan.tanggalMulai))
            GarisLaporan()
            BarisLaporan(stringResource(R.string.label_jumlah_transaksi), laporan.jumlahTransaksi.toString())
            GarisLaporan()
            BarisLaporan(stringResource(R.string.item_terjual), laporan.jumlahItemTerjual.toString())
            GarisLaporan()
            BarisLaporan(stringResource(R.string.dihitung_pada), formatTanggalWaktu(laporan.dihitungPada))
        }
        Spacer(Modifier.height(jarak))

        // LAP-03: 5 produk terlaris, atau "Belum ada penjualan"
        KartuPutih {
            Text(
                text = stringResource(R.string.produk_terlaris),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.padding_small)))
            if (laporan.produkTerlaris.isEmpty()) {
                Text(
                    text = stringResource(R.string.belum_ada_penjualan),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                laporan.produkTerlaris.forEachIndexed { indeks, produk ->
                    BarisLaporan(
                        stringResource(R.string.urutan_terlaris, indeks + 1, produk.namaProduk, produk.merek),
                        produk.jumlah.toString()
                    )
                }
            }
        }
        Spacer(Modifier.height(jarak))

        // LAP-06: hitung ulang dengan data transaksi terbaru
        Button(
            onClick = onHitungUlangClick,
            enabled = !sedangMenghitung,
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(dimensionResource(R.dimen.tinggi_tombol))
        ) {
            if (sedangMenghitung) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.onSecondary,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(22.dp)
                )
            } else {
                Text(stringResource(R.string.hitung_ulang), style = MaterialTheme.typography.titleMedium)
            }
        }
        Spacer(Modifier.height(12.dp))

        // LAP-05 "Edit" dan LAP-07 "Hapus"
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TombolUtama(
                teks = stringResource(R.string.edit),
                onClick = onEditClick,
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = onHapusClick,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(dimensionResource(R.dimen.tinggi_tombol))
            ) {
                Text(stringResource(R.string.hapus), style = MaterialTheme.typography.titleMedium)
            }
        }
        Spacer(Modifier.height(jarak))
    }
}

@Composable
private fun BarisLaporan(label: String, nilai: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = dimensionResource(R.dimen.padding_small))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(dimensionResource(R.dimen.padding_small)))
        Text(
            text = nilai,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun GarisLaporan() {
    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
}
