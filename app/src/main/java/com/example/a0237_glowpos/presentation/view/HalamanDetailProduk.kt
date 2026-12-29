package com.example.a0237_glowpos.presentation.view

import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import com.example.a0237_glowpos.domain.model.Produk
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiDetailProduk
import com.example.a0237_glowpos.presentation.viewmodel.DetailProdukViewModel
import com.example.a0237_glowpos.presentation.viewmodel.PenyediaViewModel
import com.example.a0237_glowpos.presentation.viewmodel.StatusUiDetailProduk
import com.example.a0237_glowpos.presentation.viewmodel.StatusUiHapusProduk

// Halaman 8: Detail Produk (SRS Tabel 3, PRD-05, PRD-07)
@Composable
fun DetailProdukScreen(
    navigateBack: () -> Unit,
    navigateToEditItem: (Int) -> Unit,
    // Kembali ke Daftar Produk dengan pesan "Produk berhasil dihapus"
    navigateBackDenganPesan: (String) -> Unit,
    modifier: Modifier = Modifier,
    // Pesan snackbar dari Form Produk, contoh "Produk berhasil diubah"
    pesanAwal: String? = null,
    viewModel: DetailProdukViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val snackbarHostState = remember { SnackbarHostState() }
    // Snackbar dijalankan di cakupan halaman, supaya tidak ikut berhenti saat
    // status direset (kunci LaunchedEffect berubah)
    val cakupan = rememberCoroutineScope()
    val labelCobaLagi = stringResource(R.string.coba_lagi)
    var tampilDialogHapus by rememberSaveable { mutableStateOf(false) }
    val statusUiHapus = viewModel.statusUiHapusProduk
    val pesanDihapus = stringResource(R.string.produk_dihapus)

    // Dimuat ulang setiap kali halaman dibuka, supaya perubahan dari form langsung tampil
    LaunchedEffect(Unit) {
        viewModel.getSatuProduk()
    }

    LaunchedEffect(pesanAwal) {
        if (!pesanAwal.isNullOrBlank()) snackbarHostState.showSnackbar(pesanAwal)
    }

    LaunchedEffect(statusUiHapus) {
        when (statusUiHapus) {
            is StatusUiHapusProduk.Success -> {
                tampilDialogHapus = false
                navigateBackDenganPesan(pesanDihapus)
            }
            // Contoh "Produk sedang ada di keranjang" (PRD-07)
            is StatusUiHapusProduk.Error -> {
                tampilDialogHapus = false
                viewModel.resetStatusHapus()
                // "Coba Lagi" membuka dialog konfirmasi hapus lagi
                cakupan.launch {
                    snackbarHostState.tampilkanPesan(statusUiHapus.pesan, labelCobaLagi) { tampilDialogHapus = true }
                }
            }
            else -> Unit
        }
    }

    Scaffold(
        topBar = {
            TopBarKembali(
                judul = stringResource(DestinasiDetailProduk.titleRes),
                navigateUp = navigateBack,
                modifier = Modifier.statusBarsPadding()
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier
    ) { innerPadding ->
        when (val status = viewModel.statusUiDetailProduk) {
            is StatusUiDetailProduk.Loading -> TampilanMemuat(Modifier.padding(innerPadding))
            is StatusUiDetailProduk.Error -> TampilanGagal(
                pesan = status.pesan,
                onCobaLagi = viewModel::getSatuProduk,
                modifier = Modifier.padding(innerPadding)
            )
            is StatusUiDetailProduk.Success -> DetailProdukBody(
                produk = status.produk,
                onEditClick = { navigateToEditItem(status.produk.id) },
                onHapusClick = { tampilDialogHapus = true },
                modifier = Modifier.padding(innerPadding)
            )
        }
    }

    // PRD-07, UMUM-06: dialog konfirmasi sebelum menghapus
    if (tampilDialogHapus) {
        DialogKonfirmasi(
            pesan = stringResource(R.string.tanya_hapus_produk),
            onYa = viewModel::hapusSatuProduk,
            onBatal = { tampilDialogHapus = false },
            sedangMemuat = statusUiHapus is StatusUiHapusProduk.Loading
        )
    }
}

@Composable
fun DetailProdukBody(
    produk: Produk,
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
        GambarProduk(
            model = produk.fotoUrl,
            bentuk = RoundedCornerShape(dimensionResource(R.dimen.sudut_besar)),
            ukuranIkon = 48.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
        )
        Spacer(Modifier.height(jarak))

        Text(
            text = produk.namaProduk,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(Modifier.height(jarak))

        // PRD-05: semua data produk, termasuk harga modal
        KartuPutih {
            BarisDetail(stringResource(R.string.label_merek), produk.merek)
            GarisDetail()
            BarisDetail(stringResource(R.string.label_kategori), produk.namaKategori)
            GarisDetail()
            BarisDetail(
                stringResource(R.string.label_ukuran),
                produk.ukuran?.takeIf { it.isNotBlank() } ?: stringResource(R.string.tanpa_ukuran)
            )
            GarisDetail()
            BarisDetail(stringResource(R.string.label_harga_modal), formatRupiah(produk.hargaModal.toLong()))
            GarisDetail()
            BarisDetail(stringResource(R.string.label_harga_jual), formatRupiah(produk.hargaJual.toLong()))
            GarisDetail()
            BarisDetail(stringResource(R.string.label_stok), produk.stok.toString())
        }
        Spacer(Modifier.height(jarak))

        // Tombol "Edit" dan "Hapus" (SRS Tabel 3 no. 8)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TombolUtama(
                teks = stringResource(R.string.edit),
                onClick = onEditClick,
                modifier = Modifier.weight(1f)
            )
            TombolKapsul(
                teks = stringResource(R.string.hapus),
                onClick = onHapusClick,
                warnaLatar = MaterialTheme.colorScheme.error,
                warnaTeks = MaterialTheme.colorScheme.onError,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(jarak))
    }
}

// Satu baris: label di kiri, isi di kanan (prototype Figma)
@Composable
private fun BarisDetail(label: String, nilai: String) {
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
        Spacer(Modifier.height(0.dp))
        Text(
            text = nilai,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun GarisDetail() {
    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
}
