package com.example.a0237_glowpos.presentation.view

import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarHost
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0237_glowpos.R
import com.example.a0237_glowpos.domain.model.Kategori
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiFormProduk
import com.example.a0237_glowpos.presentation.viewmodel.DetailProduk
import com.example.a0237_glowpos.presentation.viewmodel.FormProdukViewModel
import com.example.a0237_glowpos.presentation.viewmodel.PenyediaViewModel
import com.example.a0237_glowpos.presentation.viewmodel.StatusUiAmbilProduk
import com.example.a0237_glowpos.presentation.viewmodel.StatusUiSimpanProduk
import com.example.a0237_glowpos.presentation.viewmodel.UIStateProduk
import kotlinx.coroutines.launch

// Halaman 9: Form Produk, tambah atau edit (SRS Tabel 3, PRD-01 s.d. PRD-03, PRD-06)
@Composable
fun FormProdukScreen(
    navigateBack: () -> Unit,
    // Kembali ke halaman sebelumnya dengan pesan snackbar
    navigateBackDenganPesan: (String) -> Unit,
    // Tombol "Buka Kategori" saat toko belum punya kategori (PRD-02)
    navigateToKategori: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FormProdukViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val labelCobaLagi = stringResource(R.string.coba_lagi)
    val statusUiSimpan = viewModel.statusUiSimpanProduk
    val pesanBerhasil = stringResource(
        if (viewModel.modeEdit) R.string.produk_diubah else R.string.produk_ditambahkan
    )
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // PRD-03: foto dipilih dari galeri
    val pemilihFoto = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                bacaFotoDariGaleri(context, uri)?.let { viewModel.pilihFoto(it) }
            }
        }
    }

    // Kategori dimuat ulang setiap kali halaman dibuka (PRD-02)
    LaunchedEffect(Unit) {
        viewModel.loadData()
    }

    // Berhasil disimpan -> kembali dengan pesan berhasil
    LaunchedEffect(statusUiSimpan) {
        if (statusUiSimpan is StatusUiSimpanProduk.Success) {
            navigateBackDenganPesan(pesanBerhasil)
        }
        // Error umum ditampilkan dengan snackbar (SRS 4.1), dengan tombol "Coba Lagi"
        // jika server tidak bisa dihubungi (UMUM-04)
        if (statusUiSimpan is StatusUiSimpanProduk.Error) {
            snackbarHostState.tampilkanPesan(statusUiSimpan.pesan, labelCobaLagi, onCobaLagi = viewModel::simpanProduk)
        }
    }

    Scaffold(
        topBar = {
            TopBarKembali(
                judul = stringResource(DestinasiFormProduk.titleRes),
                navigateUp = navigateBack,
                modifier = Modifier.statusBarsPadding()
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier
    ) { innerPadding ->
        when (val status = viewModel.statusUiAmbilProduk) {
            is StatusUiAmbilProduk.Loading -> TampilanMemuat(Modifier.padding(innerPadding))
            is StatusUiAmbilProduk.Error -> TampilanGagal(
                pesan = status.pesan,
                onCobaLagi = viewModel::loadData,
                modifier = Modifier.padding(innerPadding)
            )
            is StatusUiAmbilProduk.Success -> FormProdukBody(
                uiStateProduk = viewModel.uiStateProduk,
                daftarKategori = viewModel.daftarKategori,
                fotoTampil = viewModel.fotoBaru?.bytes ?: viewModel.fotoLamaUrl,
                errorFoto = viewModel.errorFoto,
                statusUiSimpan = statusUiSimpan,
                onValueChange = viewModel::updateUiState,
                onPilihFotoClick = {
                    pemilihFoto.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                navigateToKategori = navigateToKategori,
                onSaveClick = viewModel::simpanProduk,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@Composable
fun FormProdukBody(
    uiStateProduk: UIStateProduk,
    daftarKategori: List<Kategori>,
    fotoTampil: Any?,
    errorFoto: String?,
    statusUiSimpan: StatusUiSimpanProduk,
    onValueChange: (DetailProduk) -> Unit,
    onPilihFotoClick: () -> Unit,
    navigateToKategori: () -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val detail = uiStateProduk.detailProduk
    val error = uiStateProduk.errorProduk
    val sedangMemuat = statusUiSimpan is StatusUiSimpanProduk.Loading
    val jarak = dimensionResource(R.dimen.padding_medium)

    val sumberFoto = remember { MutableInteractionSource() }

    // Hanya angka, supaya harga dan stok tidak bisa minus atau berisi huruf
    fun angka(teks: String) = teks.filter { it.isDigit() }.take(9)

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = dimensionResource(R.dimen.padding_large))
    ) {
        KartuPutih {
            // Nama produk: wajib, maksimal 100 karakter
            KolomIsian(
                label = stringResource(R.string.label_nama_produk),
                value = detail.namaProduk,
                onValueChange = { onValueChange(detail.copy(namaProduk = it)) },
                placeholder = stringResource(R.string.label_nama_produk),
                pesanError = error.namaProduk,
                enabled = !sedangMemuat
            )
            Spacer(Modifier.height(jarak))

            // Merek: wajib, maksimal 50 karakter
            KolomIsian(
                label = stringResource(R.string.label_merek),
                value = detail.merek,
                onValueChange = { onValueChange(detail.copy(merek = it)) },
                placeholder = stringResource(R.string.label_merek),
                pesanError = error.merek,
                enabled = !sedangMemuat
            )
            Spacer(Modifier.height(jarak))

            // Kategori: wajib, dari dropdown kategori milik toko (PRD-01, PRD-02)
            Text(
                text = stringResource(R.string.label_kategori),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.padding_small)))
            if (daftarKategori.isEmpty()) {
                BelumAdaKategori(navigateToKategori = navigateToKategori)
            } else {
                PilihanKategori(
                    daftarKategori = daftarKategori,
                    kategoriId = detail.kategoriId,
                    onPilih = { onValueChange(detail.copy(kategoriId = it)) },
                    enabled = !sedangMemuat
                )
            }
            Spacer(Modifier.height(jarak))

            // Ukuran: opsional, maksimal 20 karakter
            KolomIsian(
                label = stringResource(R.string.label_ukuran),
                value = detail.ukuran,
                onValueChange = { onValueChange(detail.copy(ukuran = it)) },
                placeholder = stringResource(R.string.placeholder_ukuran),
                pesanError = error.ukuran,
                enabled = !sedangMemuat
            )
            Spacer(Modifier.height(jarak))

            // Harga modal: wajib, lebih dari 0
            KolomIsian(
                label = stringResource(R.string.label_harga_modal),
                value = detail.hargaModal,
                onValueChange = { onValueChange(detail.copy(hargaModal = angka(it))) },
                placeholder = "0",
                pesanError = error.hargaModal,
                keyboardType = KeyboardType.Number,
                // Harga tampil dengan titik ribuan, contoh 85.000
                visualTransformation = PemisahRibuan,
                enabled = !sedangMemuat
            )
            Spacer(Modifier.height(jarak))

            // Harga jual: wajib, tidak boleh lebih kecil dari harga modal
            KolomIsian(
                label = stringResource(R.string.label_harga_jual),
                value = detail.hargaJual,
                onValueChange = { onValueChange(detail.copy(hargaJual = angka(it))) },
                placeholder = "0",
                pesanError = error.hargaJual,
                keyboardType = KeyboardType.Number,
                // Harga tampil dengan titik ribuan, contoh 85.000
                visualTransformation = PemisahRibuan,
                enabled = !sedangMemuat
            )
            Spacer(Modifier.height(jarak))

            // Stok: wajib, 0 atau lebih
            KolomIsian(
                label = stringResource(R.string.label_stok),
                value = detail.stok,
                onValueChange = { onValueChange(detail.copy(stok = angka(it))) },
                placeholder = "0",
                pesanError = error.stok,
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done,
                enabled = !sedangMemuat
            )
            Spacer(Modifier.height(jarak))

            // Foto: opsional, dari galeri, JPG/JPEG/PNG maksimal 2 MB (PRD-03)
            Text(
                text = stringResource(R.string.label_foto),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.padding_small)))
            if (fotoTampil != null) {
                GambarProduk(
                    model = fotoTampil,
                    bentuk = RoundedCornerShape(dimensionResource(R.dimen.sudut_sedang)),
                    ukuranIkon = 32.dp,
                    modifier = Modifier.size(96.dp)
                )
                Spacer(Modifier.height(dimensionResource(R.dimen.padding_small)))
            }
            OutlinedButton(
                onClick = onPilihFotoClick,
                enabled = !sedangMemuat,
                shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_kecil)),
                interactionSource = sumberFoto,
                modifier = Modifier
                    .efekTekan(sumberFoto)
                    .fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.pilih_foto),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            if (errorFoto != null) {
                Text(
                    text = errorFoto,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = dimensionResource(R.dimen.padding_extra_small))
                )
            }

        }

        Spacer(Modifier.height(jarak))

        // Tombol "Simpan" nonaktif sampai kolom wajib terisi dengan benar (UMUM-05)
        TombolUtama(
            teks = stringResource(R.string.simpan),
            onClick = onSaveClick,
            enabled = uiStateProduk.isEntryValid,
            sedangMemuat = sedangMemuat
        )
        Spacer(Modifier.height(jarak))
    }
}

// Dropdown kategori milik toko (PRD-01, prototype Figma "Pilih kategori ▾")
@Composable
fun PilihanKategori(
    daftarKategori: List<Kategori>,
    kategoriId: Int?,
    onPilih: (Int) -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    var terbuka by remember { mutableStateOf(false) }
    val namaTerpilih = daftarKategori.firstOrNull { it.id == kategoriId }?.namaKategori

    val sumber = remember { MutableInteractionSource() }

    // Menu dropdown muncul dari kolom yang diketuk (DropdownMenu Material 3)
    Box(modifier = modifier.fillMaxWidth()) {
        Surface(
            onClick = { terbuka = true },
            enabled = enabled,
            interactionSource = sumber,
            shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_kecil)),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier
                .efekTekan(sumber)
                .fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.padding_medium), vertical = dimensionResource(R.dimen.padding_medium))
            ) {
                Text(
                    text = namaTerpilih ?: stringResource(R.string.pilih_kategori),
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (namaTerpilih != null) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.weight(1f)
                )
                Icon(imageVector = Icons.Filled.ArrowDropDown, contentDescription = null)
            }
        }
        DropdownMenu(expanded = terbuka, onDismissRequest = { terbuka = false }) {
            daftarKategori.forEach { kategori ->
                DropdownMenuItem(
                    text = { Text(kategori.namaKategori) },
                    onClick = {
                        onPilih(kategori.id)
                        terbuka = false
                    }
                )
            }
        }
    }
}

// PRD-02: toko belum punya kategori -> pesan dan tombol ke halaman Kategori
@Composable
fun BelumAdaKategori(
    navigateToKategori: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.belum_ada_kategori),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.error
        )
        Spacer(Modifier.height(dimensionResource(R.dimen.padding_small)))
        TombolUtama(teks = stringResource(R.string.buka_kategori), onClick = navigateToKategori)
    }
}
