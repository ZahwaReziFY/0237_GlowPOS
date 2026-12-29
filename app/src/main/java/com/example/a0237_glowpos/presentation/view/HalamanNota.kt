package com.example.a0237_glowpos.presentation.view

import com.example.a0237_glowpos.domain.model.STATUS_BATAL
import com.example.a0237_glowpos.domain.model.STATUS_LUNAS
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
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
import com.example.a0237_glowpos.domain.model.RingkasanNota
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiNavigasi
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiNota
import com.example.a0237_glowpos.presentation.viewmodel.NotaViewModel
import com.example.a0237_glowpos.presentation.viewmodel.PenyediaViewModel
import com.example.a0237_glowpos.presentation.viewmodel.StatusUiNota

// Halaman 12: Riwayat Nota (SRS Tabel 3, NOTA-02, NOTA-06)
@Composable
fun NotaScreen(
    navigateToItemDetail: (Int) -> Unit,
    navigateToMenu: (DestinasiNavigasi) -> Unit,
    modifier: Modifier = Modifier,
    // Pesan snackbar, contoh "Nota berhasil dihapus"
    pesanAwal: String? = null,
    viewModel: NotaViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val penanda = rememberPenandaMuncul()

    // Riwayat dimuat ulang setiap kali halaman dibuka
    LaunchedEffect(Unit) {
        viewModel.loadNota()
    }

    LaunchedEffect(pesanAwal) {
        if (!pesanAwal.isNullOrBlank()) snackbarHostState.showSnackbar(pesanAwal)
    }

    Scaffold(
        topBar = {
            Text(
                text = stringResource(DestinasiNota.titleRes),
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
            BottomNavigasiBar(menuAktif = DestinasiNota, navigateToMenu = navigateToMenu)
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
            // NOTA-06: cari nomor nota
            KolomCari(
                value = viewModel.kataKunci,
                onValueChange = viewModel::updateKataKunci,
                placeholder = stringResource(R.string.cari_nota),
                modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.padding_large))
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.jarak_antar_item)))

            // NOTA-06: filter status Semua, LUNAS, BATAL
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small)),
                contentPadding = PaddingValues(horizontal = dimensionResource(R.dimen.padding_large))
            ) {
                item {
                    ChipFilter(
                        teks = stringResource(R.string.semua),
                        terpilih = viewModel.statusTerpilih == null,
                        onClick = { viewModel.pilihStatus(null) }
                    )
                }
                item {
                    ChipFilter(
                        teks = stringResource(R.string.status_lunas),
                        terpilih = viewModel.statusTerpilih == STATUS_LUNAS,
                        onClick = { viewModel.pilihStatus(STATUS_LUNAS) }
                    )
                }
                item {
                    ChipFilter(
                        teks = stringResource(R.string.status_batal),
                        terpilih = viewModel.statusTerpilih == STATUS_BATAL,
                        onClick = { viewModel.pilihStatus(STATUS_BATAL) }
                    )
                }
            }
            Spacer(Modifier.height(dimensionResource(R.dimen.padding_medium)))

            when (val status = viewModel.statusUiNota) {
                is StatusUiNota.Loading -> TampilanMemuat()
                is StatusUiNota.Error -> TampilanGagal(pesan = status.pesan, onCobaLagi = viewModel::loadNota)
                is StatusUiNota.Success -> {
                    if (status.nota.isEmpty()) {
                        // "Belum ada nota" atau "Nota tidak ditemukan" (UMUM-03)
                        val sedangMenyaring = viewModel.kataKunci.isNotBlank() || viewModel.statusTerpilih != null
                        TampilanKosong(
                            pesan = stringResource(
                                if (sedangMenyaring) R.string.nota_tidak_ditemukan else R.string.belum_ada_nota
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
                            itemsIndexed(items = status.nota, key = { _, nota -> nota.id }) { indeks, nota ->
                                KartuNota(
                                    nota = nota,
                                    onClick = { navigateToItemDetail(nota.id) },
                                    modifier = Modifier.munculBertahap(indeks, nota.id, penanda)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// Satu nota: nomor, tanggal dan jam, metode, total, dan status (NOTA-02)
@Composable
fun KartuNota(
    nota: RingkasanNota,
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
                    text = nota.nomorNota,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(
                        R.string.tiga_keterangan,
                        formatTanggalWaktu(nota.tanggalTransaksi),
                        labelMetode(nota.metodePembayaran),
                        formatRupiah(nota.totalHarga.toLong())
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(dimensionResource(R.dimen.padding_small)))
            BadgeStatusNota(status = nota.status)
        }
    }
}

// Badge LUNAS atau BATAL
@Composable
fun BadgeStatusNota(status: String, modifier: Modifier = Modifier) {
    val batal = status == STATUS_BATAL
    BadgeLabel(
        teks = stringResource(if (batal) R.string.status_batal else R.string.status_lunas),
        warnaLatar = if (batal) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.tertiary,
        warnaTeks = if (batal) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onTertiary,
        modifier = modifier
    )
}
