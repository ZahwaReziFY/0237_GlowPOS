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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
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
import com.example.a0237_glowpos.domain.model.Kategori
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiKategori
import com.example.a0237_glowpos.presentation.viewmodel.KategoriViewModel
import com.example.a0237_glowpos.presentation.viewmodel.PenyediaViewModel
import com.example.a0237_glowpos.presentation.viewmodel.StatusUiKategori

// Halaman 5: Daftar Kategori (SRS Tabel 3, KAT-02, KAT-04, KAT-05)
@Composable
fun KategoriScreen(
    navigateBack: () -> Unit,
    navigateToItemEntry: () -> Unit,
    navigateToItemUpdate: (Int) -> Unit,
    modifier: Modifier = Modifier,
    // Pesan snackbar dari Form Kategori, contoh "Kategori berhasil ditambahkan"
    pesanAwal: String? = null,
    viewModel: KategoriViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val snackbarHostState = remember { SnackbarHostState() }
    // Snackbar dijalankan di cakupan halaman, supaya tidak ikut berhenti saat
    // status direset (kunci LaunchedEffect berubah)
    val cakupan = rememberCoroutineScope()
    val labelCobaLagi = stringResource(R.string.coba_lagi)
    // Id kategori yang akan dihapus; tidak null berarti dialog konfirmasi tampil
    var idAkanDihapus by rememberSaveable { mutableStateOf<Int?>(null) }

    // Daftar dimuat ulang setiap kali halaman dibuka
    LaunchedEffect(Unit) {
        viewModel.loadKategori()
    }

    LaunchedEffect(pesanAwal) {
        if (!pesanAwal.isNullOrBlank()) snackbarHostState.showSnackbar(pesanAwal)
    }

    // Hasil hapus ditampilkan dengan snackbar (SRS 4.1)
    LaunchedEffect(viewModel.pesan) {
        val pesan = viewModel.pesan
        if (pesan != null) {
            val gagalDihapus = idAkanDihapus
            idAkanDihapus = null
            viewModel.hapusPesan()
            // "Coba Lagi" membuka lagi dialog konfirmasi hapus
            cakupan.launch {
                snackbarHostState.tampilkanPesan(pesan, labelCobaLagi) { idAkanDihapus = gagalDihapus }
            }
        }
    }

    Scaffold(
        topBar = {
            TopBarKembali(
                judul = stringResource(DestinasiKategori.titleRes),
                navigateUp = navigateBack,
                modifier = Modifier.statusBarsPadding()
            )
        },
        // Tombol tambah berupa floating action button "+" (SRS 4.1, KAT-01)
        floatingActionButton = {
            FloatingActionButton(
                onClick = navigateToItemEntry,
                shape = CircleShape,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.navigationBarsPadding()
            ) {
                Icon(imageVector = Icons.Filled.Add, contentDescription = stringResource(R.string.tambah))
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
            // KAT-05: cari kategori berdasarkan nama
            KolomCari(
                value = viewModel.kataKunci,
                onValueChange = viewModel::updateKataKunci,
                placeholder = stringResource(R.string.cari_kategori),
                modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.padding_large))
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.padding_medium)))

            when (val status = viewModel.statusUiKategori) {
                is StatusUiKategori.Loading -> TampilanMemuat()
                is StatusUiKategori.Error -> TampilanGagal(
                    pesan = status.pesan,
                    onCobaLagi = viewModel::loadKategori
                )
                is StatusUiKategori.Success -> {
                    if (status.kategori.isEmpty()) {
                        // KAT-02 "Belum ada kategori", KAT-05 "Kategori tidak ditemukan"
                        TampilanKosong(
                            pesan = stringResource(
                                if (viewModel.kataKunci.isBlank()) R.string.belum_ada_kategori
                                else R.string.kategori_tidak_ditemukan
                            )
                        )
                    } else {
                        DaftarKategori(
                            daftar = status.kategori,
                            onKategoriClick = { navigateToItemUpdate(it.id) },
                            onHapusClick = { idAkanDihapus = it.id }
                        )
                    }
                }
            }
        }
    }

    // KAT-04, UMUM-06: dialog konfirmasi sebelum menghapus
    val id = idAkanDihapus
    if (id != null) {
        DialogKonfirmasi(
            pesan = stringResource(R.string.tanya_hapus_kategori),
            onYa = { viewModel.hapusSatuKategori(id) },
            onBatal = { idAkanDihapus = null },
            sedangMemuat = viewModel.sedangMenghapus
        )
    }
}

@Composable
fun DaftarKategori(
    daftar: List<Kategori>,
    onKategoriClick: (Kategori) -> Unit,
    onHapusClick: (Kategori) -> Unit,
    modifier: Modifier = Modifier
) {
    val penanda = rememberPenandaMuncul()
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium)),
        contentPadding = PaddingValues(
            start = dimensionResource(R.dimen.padding_large),
            end = dimensionResource(R.dimen.padding_large),
            // Ruang di bawah daftar supaya item terakhir tidak tertutup tombol "+"
            bottom = dimensionResource(R.dimen.ruang_tombol_tambah)
        ),
        modifier = modifier.fillMaxSize()
    ) {
        // Muncul bergantian, jeda 50 ms per item
        itemsIndexed(items = daftar, key = { _, kategori -> kategori.id }) { indeks, kategori ->
            ItemKategori(
                kategori = kategori,
                onClick = { onKategoriClick(kategori) },
                onHapusClick = { onHapusClick(kategori) },
                modifier = Modifier.munculBertahap(indeks, kategori.id, penanda)
            )
        }
    }
}

// Satu kategori: nama, jumlah produk, dan tombol "Hapus" (KAT-02, prototype Figma)
@Composable
fun ItemKategori(
    kategori: Kategori,
    onClick: () -> Unit,
    onHapusClick: () -> Unit,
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
            modifier = Modifier.padding(
                start = dimensionResource(R.dimen.padding_medium),
                top = dimensionResource(R.dimen.padding_medium),
                bottom = dimensionResource(R.dimen.padding_medium)
            )
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = kategori.namaKategori,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(R.string.jumlah_produk, kategori.jumlahProduk),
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
