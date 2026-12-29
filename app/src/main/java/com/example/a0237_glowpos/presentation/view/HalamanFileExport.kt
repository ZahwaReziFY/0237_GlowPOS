package com.example.a0237_glowpos.presentation.view

import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.a0237_glowpos.domain.model.FileExport
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiFileExport
import com.example.a0237_glowpos.presentation.viewmodel.FileExportViewModel
import com.example.a0237_glowpos.presentation.viewmodel.PenyediaViewModel
import com.example.a0237_glowpos.presentation.viewmodel.StatusUiFileExport

// Halaman 17: File Export (SRS Tabel 3, FILE-03, FILE-05)
@Composable
fun FileExportScreen(
    navigateBack: () -> Unit,
    navigateToPenampilFile: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FileExportViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val snackbarHostState = remember { SnackbarHostState() }
    // Snackbar dijalankan di cakupan halaman, supaya tidak ikut berhenti saat
    // status direset (kunci LaunchedEffect berubah)
    val cakupan = rememberCoroutineScope()
    val labelCobaLagi = stringResource(R.string.coba_lagi)
    val penanda = rememberPenandaMuncul()
    // Nama file yang akan dihapus; tidak null berarti dialog konfirmasi tampil
    var fileAkanDihapus by rememberSaveable { mutableStateOf<String?>(null) }

    // Daftar dimuat ulang setiap kali halaman dibuka
    LaunchedEffect(Unit) {
        viewModel.loadFile()
    }

    LaunchedEffect(viewModel.pesan) {
        val pesan = viewModel.pesan
        if (pesan != null) {
            val gagalDihapus = fileAkanDihapus
            fileAkanDihapus = null
            viewModel.hapusPesan()
            // "Coba Lagi" membuka lagi dialog konfirmasi hapus
            cakupan.launch {
                snackbarHostState.tampilkanPesan(pesan, labelCobaLagi) { fileAkanDihapus = gagalDihapus }
            }
        }
    }

    Scaffold(
        topBar = {
            TopBarKembali(
                judul = stringResource(DestinasiFileExport.titleRes),
                navigateUp = navigateBack,
                modifier = Modifier.statusBarsPadding()
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier
    ) { innerPadding ->
        when (val status = viewModel.statusUiFileExport) {
            is StatusUiFileExport.Loading -> TampilanMemuat(Modifier.padding(innerPadding))
            is StatusUiFileExport.Error -> TampilanGagal(
                pesan = status.pesan,
                onCobaLagi = viewModel::loadFile,
                modifier = Modifier.padding(innerPadding)
            )
            is StatusUiFileExport.Success -> {
                if (status.file.isEmpty()) {
                    // FILE-03: "Belum ada file export"
                    TampilanKosong(
                        pesan = stringResource(R.string.belum_ada_file),
                        modifier = Modifier.padding(innerPadding)
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium)),
                        contentPadding = PaddingValues(
                            start = dimensionResource(R.dimen.padding_large),
                            end = dimensionResource(R.dimen.padding_large),
                            bottom = dimensionResource(R.dimen.padding_medium)
                        ),
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        // Muncul bergantian, jeda 50 ms per item
                        itemsIndexed(items = status.file, key = { _, file -> file.namaFile }) { indeks, file ->
                            KartuFileExport(
                                file = file,
                                onClick = { navigateToPenampilFile(file.namaFile) },
                                onHapusClick = { fileAkanDihapus = file.namaFile },
                                modifier = Modifier.munculBertahap(indeks, file.namaFile, penanda)
                            )
                        }
                    }
                }
            }
        }
    }

    // FILE-05, UMUM-06: dialog konfirmasi hapus file
    val namaFile = fileAkanDihapus
    if (namaFile != null) {
        DialogKonfirmasi(
            pesan = stringResource(R.string.tanya_hapus_file),
            onYa = { viewModel.hapusFile(namaFile) },
            onBatal = { fileAkanDihapus = null },
            sedangMemuat = viewModel.sedangMenghapus
        )
    }
}

// Satu file: nama, jenis, ukuran, tanggal, dan tombol "Hapus" (FILE-03, prototype Figma)
@Composable
fun KartuFileExport(
    file: FileExport,
    onClick: () -> Unit,
    onHapusClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Ukuran dalam KB, dibulatkan ke atas, minimal 1 KB
    val ukuranKb = ((file.ukuranByte + 1023) / 1024).coerceAtLeast(1).toInt()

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
            modifier = Modifier.padding(
                start = dimensionResource(R.dimen.padding_medium),
                top = dimensionResource(R.dimen.padding_medium),
                bottom = dimensionResource(R.dimen.padding_medium)
            )
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = file.namaFile,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(
                        R.string.tiga_keterangan,
                        labelJenis(file.jenis),
                        stringResource(R.string.ukuran_kb, ukuranKb),
                        formatTanggalDariMillis(file.disimpanPada)
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            TextButton(onClick = onHapusClick) {
                Text(
                    text = stringResource(R.string.hapus),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
