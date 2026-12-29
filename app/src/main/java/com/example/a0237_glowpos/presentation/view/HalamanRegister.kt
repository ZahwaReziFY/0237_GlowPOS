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
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0237_glowpos.R
import com.example.a0237_glowpos.presentation.viewmodel.DetailRegister
import com.example.a0237_glowpos.presentation.viewmodel.PenyediaViewModel
import com.example.a0237_glowpos.presentation.viewmodel.RegisterViewModel
import com.example.a0237_glowpos.presentation.viewmodel.StatusUiRegister
import com.example.a0237_glowpos.presentation.viewmodel.UIStateRegister

// Halaman 3: Register (SRS Tabel 3)
@Composable
fun RegisterScreen(
    navigateToLogin: () -> Unit,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RegisterViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val labelCobaLagi = stringResource(R.string.coba_lagi)
    val statusUiRegister = viewModel.statusUiRegister

    // Registrasi berhasil -> kembali ke Login dengan pesan "Registrasi berhasil, silakan login"
    LaunchedEffect(statusUiRegister) {
        if (statusUiRegister is StatusUiRegister.Success) {
            viewModel.resetStatus()
            navigateToLogin()
        }
        // Error umum ditampilkan dengan snackbar (SRS 4.1), dengan tombol "Coba Lagi"
        // jika server tidak bisa dihubungi (UMUM-04)
        if (statusUiRegister is StatusUiRegister.Error) {
            snackbarHostState.tampilkanPesan(statusUiRegister.pesan, labelCobaLagi, onCobaLagi = viewModel::register)
        }
    }

    Scaffold(
        topBar = {
            TopBarKembali(
                judul = stringResource(R.string.judul_register),
                navigateUp = navigateBack,
                modifier = Modifier.statusBarsPadding()
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier
    ) { innerPadding ->
        FormRegister(
            uiStateRegister = viewModel.uiStateRegister,
            statusUiRegister = statusUiRegister,
            onValueChange = viewModel::updateUiState,
            onDaftarClick = viewModel::register,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Composable
fun FormRegister(
    uiStateRegister: UIStateRegister,
    statusUiRegister: StatusUiRegister,
    onValueChange: (DetailRegister) -> Unit,
    onDaftarClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val detail = uiStateRegister.detailRegister
    val error = uiStateRegister.errorRegister
    val sedangMemuat = statusUiRegister is StatusUiRegister.Loading
    val jarak = dimensionResource(R.dimen.padding_medium)

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = dimensionResource(R.dimen.padding_large))
    ) {
        // Logo monogram G GlowPOS
        LogoGlowPOS()
        Spacer(Modifier.height(jarak))

        // Semua kolom wajib diisi (AUTH-01), error tampil di bawah kolomnya (UMUM-05)
        KartuPutih {
            KolomIsian(
                label = stringResource(R.string.label_nama_owner),
                value = detail.namaOwner,
                onValueChange = { onValueChange(detail.copy(namaOwner = it)) },
                placeholder = stringResource(R.string.label_nama_owner),
                pesanError = error.namaOwner,
                enabled = !sedangMemuat
            )
            Spacer(Modifier.height(jarak))

            KolomIsian(
                label = stringResource(R.string.label_nama_toko),
                value = detail.namaToko,
                onValueChange = { onValueChange(detail.copy(namaToko = it)) },
                placeholder = stringResource(R.string.label_nama_toko),
                pesanError = error.namaToko,
                enabled = !sedangMemuat
            )
            Spacer(Modifier.height(jarak))

            KolomIsian(
                label = stringResource(R.string.label_email),
                value = detail.email,
                onValueChange = { onValueChange(detail.copy(email = it)) },
                placeholder = stringResource(R.string.label_email),
                pesanError = error.email,
                keyboardType = KeyboardType.Email,
                enabled = !sedangMemuat
            )
            Spacer(Modifier.height(jarak))

            KolomPassword(
                label = stringResource(R.string.label_password),
                value = detail.password,
                onValueChange = { onValueChange(detail.copy(password = it)) },
                placeholder = stringResource(R.string.label_password),
                pesanError = error.password,
                enabled = !sedangMemuat
            )
            Spacer(Modifier.height(jarak))

            KolomPassword(
                label = stringResource(R.string.label_konfirmasi_password),
                value = detail.konfirmasiPassword,
                onValueChange = { onValueChange(detail.copy(konfirmasiPassword = it)) },
                placeholder = stringResource(R.string.label_konfirmasi_password),
                pesanError = error.konfirmasiPassword,
                imeAction = ImeAction.Done,
                enabled = !sedangMemuat,
                onDone = onDaftarClick
            )

        }

        Spacer(Modifier.height(jarak))

        // Tombol "Daftar", aktif jika semua kolom valid (UMUM-05)
        TombolUtama(
            teks = stringResource(R.string.judul_register),
            onClick = onDaftarClick,
            enabled = uiStateRegister.isEntryValid,
            sedangMemuat = sedangMemuat
        )

        Spacer(Modifier.height(jarak))
    }
}
