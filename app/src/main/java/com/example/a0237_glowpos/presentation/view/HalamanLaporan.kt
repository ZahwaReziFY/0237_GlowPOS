package com.example.a0237_glowpos.presentation.view

import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0237_glowpos.R
import com.example.a0237_glowpos.domain.model.RingkasanLaporan
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiLaporan
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiNavigasi
import com.example.a0237_glowpos.domain.model.JENIS_BULANAN
import com.example.a0237_glowpos.domain.model.JENIS_HARIAN
import com.example.a0237_glowpos.presentation.viewmodel.LaporanViewModel
import com.example.a0237_glowpos.presentation.viewmodel.PenyediaViewModel
import com.example.a0237_glowpos.presentation.viewmodel.StatusUiLaporan

// Halaman 14: Daftar Laporan (SRS Tabel 3, LAP-04, LAP-08)
@Composable
fun LaporanScreen(
    navigateToItemEntry: () -> Unit,
    navigateToItemDetail: (Int) -> Unit,
    navigateToFileExport: () -> Unit,
    navigateToMenu: (DestinasiNavigasi) -> Unit,
    modifier: Modifier = Modifier,
    // Pesan snackbar, contoh "Laporan berhasil dibuat"
    pesanAwal: String? = null,
    viewModel: LaporanViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val penanda = rememberPenandaMuncul()

    // Daftar dimuat ulang setiap kali halaman dibuka
    LaunchedEffect(Unit) {
        viewModel.loadLaporan()
    }

    LaunchedEffect(pesanAwal) {
        if (!pesanAwal.isNullOrBlank()) snackbarHostState.showSnackbar(pesanAwal)
    }

    Scaffold(
        topBar = {
            Text(
                text = stringResource(DestinasiLaporan.titleRes),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(
                        horizontal = dimensionResource(R.dimen.padding_large),
                        vertical = dimensionResource(R.dimen.padding_medium)
                    )
            )
        },
        bottomBar = {
            Column {
                // Tombol "Buat Laporan" (SRS Tabel 3 no. 14, LAP-01)
                TombolUtama(
                    teks = stringResource(R.string.buat_laporan),
                    onClick = navigateToItemEntry,
                    modifier = Modifier.padding(
                        start = dimensionResource(R.dimen.padding_large),
                        end = dimensionResource(R.dimen.padding_large),
                        bottom = dimensionResource(R.dimen.padding_small)
                    )
                )
                BottomNavigasiBar(menuAktif = DestinasiLaporan, navigateToMenu = navigateToMenu)
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // LAP-08: cari judul laporan
            KolomCari(
                value = viewModel.kataKunci,
                onValueChange = viewModel::updateKataKunci,
                placeholder = stringResource(R.string.cari_laporan),
                modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.padding_large))
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.jarak_antar_item)))

            // LAP-08: filter jenis Semua, Harian, Bulanan
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small)),
                contentPadding = PaddingValues(horizontal = dimensionResource(R.dimen.padding_large))
            ) {
                item {
                    ChipFilter(
                        teks = stringResource(R.string.semua),
                        terpilih = viewModel.jenisTerpilih == null,
                        onClick = { viewModel.pilihJenis(null) }
                    )
                }
                item {
                    ChipFilter(
                        teks = stringResource(R.string.harian),
                        terpilih = viewModel.jenisTerpilih == JENIS_HARIAN,
                        onClick = { viewModel.pilihJenis(JENIS_HARIAN) }
                    )
                }
                item {
                    ChipFilter(
                        teks = stringResource(R.string.bulanan),
                        terpilih = viewModel.jenisTerpilih == JENIS_BULANAN,
                        onClick = { viewModel.pilihJenis(JENIS_BULANAN) }
                    )
                }
            }

            // Tautan ke halaman File Export (SRS Tabel 3 no. 14, prototype Figma)
            Row(
                horizontalArrangement = Arrangement.End,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = dimensionResource(R.dimen.padding_small))
            ) {
                TextButton(onClick = navigateToFileExport) {
                    Text(
                        text = stringResource(R.string.tautan_file_export),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            when (val status = viewModel.statusUiLaporan) {
                is StatusUiLaporan.Loading -> TampilanMemuat()
                is StatusUiLaporan.Error -> TampilanGagal(pesan = status.pesan, onCobaLagi = viewModel::loadLaporan)
                is StatusUiLaporan.Success -> {
                    if (status.laporan.isEmpty()) {
                        // "Belum ada laporan" atau "Laporan tidak ditemukan" (UMUM-03)
                        val sedangMenyaring = viewModel.kataKunci.isNotBlank() || viewModel.jenisTerpilih != null
                        TampilanKosong(
                            pesan = stringResource(
                                if (sedangMenyaring) R.string.laporan_tidak_ditemukan else R.string.belum_ada_laporan
                            )
                        )
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium)),
                            contentPadding = PaddingValues(
                                start = dimensionResource(R.dimen.padding_large),
                                end = dimensionResource(R.dimen.padding_large),
                                bottom = dimensionResource(R.dimen.padding_medium)
                            ),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            // Muncul bergantian, jeda 50 ms per item
                            itemsIndexed(items = status.laporan, key = { _, laporan -> laporan.id }) { indeks, laporan ->
                                KartuLaporan(
                                    laporan = laporan,
                                    onClick = { navigateToItemDetail(laporan.id) },
                                    modifier = Modifier.munculBertahap(indeks, laporan.id, penanda)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// Satu laporan: judul, jenis, periode, total omzet (LAP-04)
@Composable
fun KartuLaporan(
    laporan: RingkasanLaporan,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sumber = remember { MutableInteractionSource() }
    Card(
        onClick = onClick,
        interactionSource = sumber,
        shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_besar)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .efekTekan(sumber)
            .fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(dimensionResource(R.dimen.padding_medium))
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = laporan.judul,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(
                        R.string.tiga_keterangan,
                        labelJenis(laporan.jenis),
                        formatPeriode(laporan.jenis, laporan.tanggalMulai),
                        formatRupiah(laporan.totalOmzet)
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
