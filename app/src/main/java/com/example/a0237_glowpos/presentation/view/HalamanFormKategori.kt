package com.example.a0237_glowpos.presentation.view

import androidx.compose.runtime.remember
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarHost
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0237_glowpos.R
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiFormKategori
import com.example.a0237_glowpos.presentation.viewmodel.DetailKategori
import com.example.a0237_glowpos.presentation.viewmodel.FormKategoriViewModel
import com.example.a0237_glowpos.presentation.viewmodel.PenyediaViewModel
import com.example.a0237_glowpos.presentation.viewmodel.StatusUiAmbilKategori
import com.example.a0237_glowpos.presentation.viewmodel.StatusUiSimpanKategori
import com.example.a0237_glowpos.presentation.viewmodel.UIStateKategori

// Halaman 6: Form Kategori, tambah atau edit (SRS Tabel 3, KAT-01, KAT-03)
@Composable
fun FormKategoriScreen(
    navigateBack: () -> Unit,
    // Kembali ke Daftar Kategori dengan pesan snackbar
    navigateBackDenganPesan: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FormKategoriViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val labelCobaLagi = stringResource(R.string.coba_lagi)
    val statusUiSimpan = viewModel.statusUiSimpanKategori
    val pesanBerhasil = stringResource(
        if (viewModel.modeEdit) R.string.kategori_diubah else R.string.kategori_ditambahkan
    )

    // Berhasil disimpan -> kembali ke daftar dengan pesan berhasil (SRS 3.3.2)
    LaunchedEffect(statusUiSimpan) {
        if (statusUiSimpan is StatusUiSimpanKategori.Success) {
            navigateBackDenganPesan(pesanBerhasil)
        }
        // Error umum ditampilkan dengan snackbar (SRS 4.1), dengan tombol "Coba Lagi"
        // jika server tidak bisa dihubungi (UMUM-04)
        if (statusUiSimpan is StatusUiSimpanKategori.Error) {
            snackbarHostState.tampilkanPesan(statusUiSimpan.pesan, labelCobaLagi, onCobaLagi = viewModel::simpanKategori)
        }
    }

    Scaffold(
        topBar = {
            TopBarKembali(
                judul = stringResource(DestinasiFormKategori.titleRes),
                navigateUp = navigateBack,
                modifier = Modifier.statusBarsPadding()
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier
    ) { innerPadding ->
        when (val status = viewModel.statusUiAmbilKategori) {
            is StatusUiAmbilKategori.Loading -> TampilanMemuat(Modifier.padding(innerPadding))
            is StatusUiAmbilKategori.Error -> TampilanGagal(
                pesan = status.pesan,
                onCobaLagi = viewModel::loadKategori,
                modifier = Modifier.padding(innerPadding)
            )
            is StatusUiAmbilKategori.Success -> FormKategoriBody(
                uiStateKategori = viewModel.uiStateKategori,
                statusUiSimpan = statusUiSimpan,
                onValueChange = viewModel::updateUiState,
                onSaveClick = viewModel::simpanKategori,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@Composable
fun FormKategoriBody(
    uiStateKategori: UIStateKategori,
    statusUiSimpan: StatusUiSimpanKategori,
    onValueChange: (DetailKategori) -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val detail = uiStateKategori.detailKategori
    val error = uiStateKategori.errorKategori
    val sedangMemuat = statusUiSimpan is StatusUiSimpanKategori.Loading
    val jarak = dimensionResource(R.dimen.padding_medium)

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = dimensionResource(R.dimen.padding_large))
    ) {
        KartuPutih {
            // Nama wajib, maksimal 50 karakter (KAT-01)
            KolomIsian(
                label = stringResource(R.string.label_nama_kategori),
                value = detail.namaKategori,
                onValueChange = { onValueChange(detail.copy(namaKategori = it)) },
                placeholder = stringResource(R.string.label_nama_kategori),
                pesanError = error.namaKategori,
                enabled = !sedangMemuat
            )
            Spacer(Modifier.height(jarak))

            // Deskripsi opsional, maksimal 255 karakter (KAT-01)
            KolomIsian(
                label = stringResource(R.string.label_deskripsi),
                value = detail.deskripsi,
                onValueChange = { onValueChange(detail.copy(deskripsi = it)) },
                placeholder = stringResource(R.string.label_deskripsi),
                pesanError = error.deskripsi,
                imeAction = ImeAction.Done,
                enabled = !sedangMemuat,
                onDone = onSaveClick
            )

        }

        Spacer(Modifier.height(jarak))

        // Tombol "Simpan" nonaktif sampai kolom wajib terisi dengan benar (UMUM-05)
        TombolUtama(
            teks = stringResource(R.string.simpan),
            onClick = onSaveClick,
            enabled = uiStateKategori.isEntryValid,
            sedangMemuat = sedangMemuat
        )
    }
}
