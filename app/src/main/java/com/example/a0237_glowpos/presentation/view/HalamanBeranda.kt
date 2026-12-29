package com.example.a0237_glowpos.presentation.view

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.remember
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0237_glowpos.R
import com.example.a0237_glowpos.domain.model.ProdukStokMenipis
import com.example.a0237_glowpos.domain.model.RingkasanDashboard
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiBeranda
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiNavigasi
import com.example.a0237_glowpos.presentation.viewmodel.BerandaViewModel
import com.example.a0237_glowpos.presentation.viewmodel.PenyediaViewModel
import com.example.a0237_glowpos.presentation.viewmodel.StatusUiDashboard

// Halaman 4: Dashboard (Beranda) (SRS Tabel 3, DSB-01 s.d. DSB-04)
@Composable
fun BerandaScreen(
    navigateToProfil: () -> Unit,
    navigateToKasir: () -> Unit,
    navigateToMenu: (DestinasiNavigasi) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BerandaViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    // DSB-04: data dimuat ulang setiap kali halaman Beranda dibuka
    LaunchedEffect(Unit) {
        viewModel.loadDashboard()
    }

    Scaffold(
        topBar = { BerandaTopBar(navigateToProfil = navigateToProfil) },
        bottomBar = {
            BottomNavigasiBar(menuAktif = DestinasiBeranda, navigateToMenu = navigateToMenu)
        },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier
    ) { innerPadding ->
        when (val status = viewModel.statusUiDashboard) {
            is StatusUiDashboard.Loading -> TampilanMemuat(Modifier.padding(innerPadding))
            is StatusUiDashboard.Error -> TampilanGagal(
                pesan = status.pesan,
                onCobaLagi = viewModel::loadDashboard,
                modifier = Modifier.padding(innerPadding)
            )
            is StatusUiDashboard.Success -> BerandaBody(
                dashboard = status.dashboard,
                navigateToKasir = navigateToKasir,
                contentPadding = innerPadding
            )
        }
    }
}

// Sapaan dan ikon untuk membuka halaman Profil (DSB-03, prototype Figma)
@Composable
fun BerandaTopBar(
    navigateToProfil: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sumber = remember { MutableInteractionSource() }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(
                horizontal = dimensionResource(R.dimen.padding_large),
                vertical = dimensionResource(R.dimen.padding_medium)
            )
    ) {
        Text(
            text = stringResource(R.string.halo_owner),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f)
        )
        IconButton(
            onClick = navigateToProfil,
            interactionSource = sumber,
            modifier = Modifier
                .efekTekan(sumber)
                .size(40.dp)
                .background(MaterialTheme.colorScheme.secondary, CircleShape)
        ) {
            Icon(
                imageVector = Icons.Filled.Person,
                contentDescription = stringResource(R.string.judul_profil),
                tint = MaterialTheme.colorScheme.onSecondary
            )
        }
    }
}

@Composable
fun BerandaBody(
    dashboard: RingkasanDashboard,
    navigateToKasir: () -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val jarak = dimensionResource(R.dimen.padding_medium)
    val penanda = rememberPenandaMuncul()

    LazyColumn(
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(jarak),
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = dimensionResource(R.dimen.padding_large))
    ) {
        // DSB-01: omzet dan jumlah transaksi LUNAS hari ini
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                KartuRingkasan(
                    label = stringResource(R.string.omzet_hari_ini),
                    nilai = formatRupiah(dashboard.omzetHariIni),
                    warnaLatar = MaterialTheme.colorScheme.primary,
                    warnaLabel = MaterialTheme.colorScheme.tertiary,
                    warnaNilai = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.weight(1f)
                )
                KartuRingkasan(
                    label = stringResource(R.string.transaksi_hari_ini),
                    nilai = dashboard.jumlahTransaksiHariIni.toString(),
                    warnaLatar = MaterialTheme.colorScheme.tertiary,
                    warnaLabel = MaterialTheme.colorScheme.onTertiary,
                    warnaNilai = MaterialTheme.colorScheme.onTertiary,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // DSB-03: tombol pintas ke halaman Kasir
        item {
            TombolUtama(teks = stringResource(R.string.menu_kasir), onClick = navigateToKasir)
        }

        // DSB-02: produk dengan stok kurang dari atau sama dengan 5
        item {
            Text(
                text = stringResource(R.string.judul_stok_menipis),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        if (dashboard.stokMenipis.isEmpty()) {
            // Tidak ada produk stok menipis (DSB-02, UMUM-03)
            item {
                KartuPutih {
                    Text(
                        text = stringResource(R.string.semua_stok_aman),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            // Muncul bergantian, jeda 50 ms per item
            itemsIndexed(items = dashboard.stokMenipis, key = { _, produk -> produk.id }) { indeks, produk ->
                ItemStokMenipis(
                    produk = produk,
                    modifier = Modifier.munculBertahap(indeks, produk.id, penanda)
                )
            }
        }

        item { Spacer(Modifier.height(dimensionResource(R.dimen.padding_small))) }
    }
}

// Kartu ringkasan omzet atau jumlah transaksi (prototype Figma)
@Composable
fun KartuRingkasan(
    label: String,
    nilai: String,
    warnaLatar: Color,
    warnaLabel: Color,
    warnaNilai: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_besar)),
        colors = CardDefaults.cardColors(containerColor = warnaLatar),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(dimensionResource(R.dimen.padding_medium))) {
            Text(text = label, style = MaterialTheme.typography.labelMedium, color = warnaLabel)
            Spacer(Modifier.height(6.dp))
            Text(text = nilai, style = MaterialTheme.typography.titleLarge, color = warnaNilai)
        }
    }
}

// Satu produk: nama, merek, stok, dan label stok (DSB-02)
@Composable
fun ItemStokMenipis(
    produk: ProdukStokMenipis,
    modifier: Modifier = Modifier
) {
    val stokHabis = produk.stok == 0

    Card(
        shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_besar)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(dimensionResource(R.dimen.padding_medium))
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = produk.namaProduk,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(R.string.merek_dan_stok, produk.merek, produk.stok),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(12.dp))

            // Stok 0 -> "Stok habis", stok 1–5 -> "Stok menipis" (DSB-02)
            Box(
                modifier = Modifier
                    .background(
                        color = if (stokHabis) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.tertiary,
                        shape = CircleShape
                    )
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = stringResource(if (stokHabis) R.string.label_stok_habis else R.string.label_stok_menipis),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (stokHabis) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onTertiary
                )
            }
        }
    }
}
