package com.example.a0237_glowpos.presentation.view

import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import com.example.a0237_glowpos.domain.model.Pengguna
import com.example.a0237_glowpos.presentation.viewmodel.PenyediaViewModel
import com.example.a0237_glowpos.presentation.viewmodel.ProfilViewModel
import com.example.a0237_glowpos.presentation.viewmodel.StatusUiLogout
import com.example.a0237_glowpos.presentation.viewmodel.StatusUiProfil

// Halaman 19: Profil (SRS Tabel 3, AUTH-12, AUTH-13)
@Composable
fun ProfilScreen(
    navigateBack: () -> Unit,
    navigateToLogin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProfilViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val statusUiLogout = viewModel.statusUiLogout
    val snackbarHostState = remember { SnackbarHostState() }
    // Snackbar dijalankan di cakupan halaman, supaya tidak ikut berhenti saat
    // status direset (kunci LaunchedEffect berubah)
    val cakupan = rememberCoroutineScope()
    val labelCobaLagi = stringResource(R.string.coba_lagi)
    var tampilDialogLogout by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(statusUiLogout) {
        when (statusUiLogout) {
            // Logout berhasil -> kembali ke Login (AUTH-12)
            is StatusUiLogout.Success -> {
                tampilDialogLogout = false
                viewModel.resetStatusLogout()
                navigateToLogin()
            }
            // Gagal, contoh server tidak bisa dihubungi -> tampilkan dengan snackbar
            is StatusUiLogout.Error -> {
                tampilDialogLogout = false
                viewModel.resetStatusLogout()
                cakupan.launch {
                    snackbarHostState.tampilkanPesan(statusUiLogout.pesan, labelCobaLagi, onCobaLagi = viewModel::logout)
                }
            }
            else -> Unit
        }
    }

    Scaffold(
        topBar = {
            TopBarKembali(
                judul = stringResource(R.string.judul_profil),
                navigateUp = navigateBack,
                modifier = Modifier.statusBarsPadding()
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier
    ) { innerPadding ->
        when (val status = viewModel.statusUiProfil) {
            is StatusUiProfil.Loading -> TampilanMemuat(Modifier.padding(innerPadding))
            is StatusUiProfil.Error -> TampilanGagal(
                pesan = status.pesan,
                onCobaLagi = viewModel::loadProfil,
                modifier = Modifier.padding(innerPadding)
            )
            is StatusUiProfil.Success -> IsiProfil(
                pengguna = status.pengguna,
                onLogoutClick = { tampilDialogLogout = true },
                modifier = Modifier.padding(innerPadding)
            )
        }
    }

    // Dialog konfirmasi sebelum logout (AUTH-12, SAFE-01)
    if (tampilDialogLogout) {
        DialogKonfirmasi(
            pesan = stringResource(R.string.tanya_logout),
            onYa = viewModel::logout,
            onBatal = { tampilDialogLogout = false },
            sedangMemuat = statusUiLogout is StatusUiLogout.Loading,
            berbahaya = false
        )
    }
}

@Composable
fun IsiProfil(
    pengguna: Pengguna,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = dimensionResource(R.dimen.padding_large))
    ) {
        // Foto profil (ikon), sesuai prototype Figma
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(72.dp)
                .background(MaterialTheme.colorScheme.surface, CircleShape)
        ) {
            Icon(
                imageVector = Icons.Filled.Person,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(36.dp)
            )
        }

        Spacer(Modifier.height(dimensionResource(R.dimen.padding_medium)))

        // Nama owner, nama toko, dan email, hanya dibaca (AUTH-13)
        KartuPutih {
            BarisProfil(label = stringResource(R.string.label_nama_owner), nilai = pengguna.namaOwner)
            GarisPemisah()
            BarisProfil(label = stringResource(R.string.label_nama_toko), nilai = pengguna.namaToko)
            GarisPemisah()
            BarisProfil(label = stringResource(R.string.label_email_hanya_dibaca), nilai = pengguna.email)
        }

        Spacer(Modifier.height(dimensionResource(R.dimen.padding_medium)))

        // Tombol "Logout" (AUTH-13)
        TombolUtama(teks = stringResource(R.string.logout), onClick = onLogoutClick)
    }
}

// Satu baris: label di kiri, isi di kanan (prototype Figma)
@Composable
private fun BarisProfil(label: String, nilai: String) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = dimensionResource(R.dimen.padding_small))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.size(dimensionResource(R.dimen.padding_medium)))
        Text(
            text = nilai,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun GarisPemisah() {
    HorizontalDivider(
        color = MaterialTheme.colorScheme.outline,
        modifier = Modifier.padding(vertical = dimensionResource(R.dimen.padding_small))
    )
}
