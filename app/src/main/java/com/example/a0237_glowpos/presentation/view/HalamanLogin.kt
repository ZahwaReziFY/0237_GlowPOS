package com.example.a0237_glowpos.presentation.view

import com.example.a0237_glowpos.presentation.viewmodel.PESAN_GAGAL_TERHUBUNG
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0237_glowpos.R
import com.example.a0237_glowpos.presentation.viewmodel.DetailLogin
import com.example.a0237_glowpos.presentation.viewmodel.LoginViewModel
import com.example.a0237_glowpos.presentation.viewmodel.PenyediaViewModel
import com.example.a0237_glowpos.presentation.viewmodel.StatusUiLogin
import com.example.a0237_glowpos.presentation.viewmodel.UIStateLogin

// Halaman 2: Login (SRS Tabel 3)
@Composable
fun LoginScreen(
    navigateToBeranda: () -> Unit,
    navigateToRegister: () -> Unit,
    modifier: Modifier = Modifier,
    // Pesan snackbar saat halaman dibuka, contoh "Sesi berakhir, silakan login kembali"
    pesanAwal: String? = null,
    viewModel: LoginViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val statusUiLogin = viewModel.statusUiLogin
    val labelCobaLagi = stringResource(R.string.coba_lagi)
    val snackbarHostState = remember { SnackbarHostState() }

    // Tampilkan pesan awal dengan snackbar (SRS 4.1)
    LaunchedEffect(pesanAwal) {
        if (!pesanAwal.isNullOrBlank()) snackbarHostState.showSnackbar(pesanAwal)
    }

    // Login berhasil -> buka Beranda
    LaunchedEffect(statusUiLogin) {
        if (statusUiLogin is StatusUiLogin.Success) {
            viewModel.resetStatus()
            navigateToBeranda()
        }
        // Server tidak bisa dihubungi -> snackbar dengan tombol "Coba Lagi" (SRS 4.1, UMUM-04)
        if (statusUiLogin is StatusUiLogin.Error && statusUiLogin.pesan == PESAN_GAGAL_TERHUBUNG) {
            snackbarHostState.tampilkanPesan(statusUiLogin.pesan, labelCobaLagi, onCobaLagi = viewModel::login)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier
    ) { innerPadding ->
        FormLogin(
            uiStateLogin = viewModel.uiStateLogin,
            statusUiLogin = statusUiLogin,
            onValueChange = viewModel::updateUiState,
            onLoginClick = viewModel::login,
            navigateToRegister = navigateToRegister,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Composable
fun FormLogin(
    uiStateLogin: UIStateLogin,
    statusUiLogin: StatusUiLogin,
    onValueChange: (DetailLogin) -> Unit,
    onLoginClick: () -> Unit,
    navigateToRegister: () -> Unit,
    modifier: Modifier = Modifier
) {
    val detail = uiStateLogin.detailLogin
    val sedangMemuat = statusUiLogin is StatusUiLogin.Loading

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = dimensionResource(R.dimen.padding_large)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(dimensionResource(R.dimen.padding_extra_large) * 2))

        // Logo monogram G GlowPOS
        LogoGlowPOS(ukuranLogo = 48.dp)
        Spacer(Modifier.height(dimensionResource(R.dimen.padding_large)))

        KartuPutih {
            KolomIsian(
                label = stringResource(R.string.label_email),
                value = detail.email,
                onValueChange = { onValueChange(detail.copy(email = it)) },
                placeholder = stringResource(R.string.placeholder_email),
                keyboardType = KeyboardType.Email,
                enabled = !sedangMemuat
            )

            Spacer(Modifier.height(dimensionResource(R.dimen.padding_medium)))

            KolomPassword(
                label = stringResource(R.string.label_password),
                value = detail.password,
                onValueChange = { onValueChange(detail.copy(password = it)) },
                placeholder = stringResource(R.string.placeholder_password),
                imeAction = ImeAction.Done,
                enabled = !sedangMemuat,
                onDone = onLoginClick
            )

            // AUTH-07: "Email atau password salah" tampil di bawah form
            if (statusUiLogin is StatusUiLogin.Error && statusUiLogin.pesan != PESAN_GAGAL_TERHUBUNG) {
                Text(
                    text = statusUiLogin.pesan,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = dimensionResource(R.dimen.padding_small))
                )
            }
        }

        Spacer(Modifier.height(dimensionResource(R.dimen.padding_medium)))

        // Tombol "Masuk", aktif jika email dan password terisi (UMUM-05)
        TombolUtama(
            teks = stringResource(R.string.judul_login),
            onClick = onLoginClick,
            enabled = uiStateLogin.isEntryValid,
            sedangMemuat = sedangMemuat
        )

        TextButton(onClick = navigateToRegister, enabled = !sedangMemuat) {
            Text(
                text = stringResource(R.string.belum_punya_akun),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
    }
}