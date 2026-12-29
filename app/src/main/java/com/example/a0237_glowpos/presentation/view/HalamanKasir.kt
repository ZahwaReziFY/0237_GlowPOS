package com.example.a0237_glowpos.presentation.view

import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.ripple
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0237_glowpos.R
import com.example.a0237_glowpos.domain.model.ItemKeranjang
import com.example.a0237_glowpos.domain.model.Produk
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiKasir
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiNavigasi
import com.example.a0237_glowpos.presentation.viewmodel.KasirViewModel
import com.example.a0237_glowpos.presentation.viewmodel.PenyediaViewModel
import com.example.a0237_glowpos.presentation.viewmodel.StatusUiKatalog
import com.example.a0237_glowpos.presentation.viewmodel.StatusUiKeranjang

// Halaman 10: Kasir, katalog produk dan keranjang (SRS Tabel 3, KSR-01 s.d. KSR-06)
@Composable
fun KasirScreen(
    navigateToPembayaran: () -> Unit,
    navigateToMenu: (DestinasiNavigasi) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: KasirViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val labelCobaLagi = stringResource(R.string.coba_lagi)
    val pesanStokHabis = stringResource(R.string.stok_produk_habis)
    val penanda = rememberPenandaMuncul()
    val getar = LocalHapticFeedback.current
    val cakupan = rememberCoroutineScope()
    var idItemAkanDihapus by rememberSaveable { mutableStateOf<Int?>(null) }
    var tampilDialogKosongkan by rememberSaveable { mutableStateOf(false) }

    val keranjang = (viewModel.statusUiKeranjang as? StatusUiKeranjang.Success)?.keranjang

    // Katalog dan keranjang dimuat setiap kali halaman dibuka (KSR-03)
    LaunchedEffect(Unit) {
        viewModel.loadHalaman()
    }

    // Contoh "Jumlah melebihi stok tersedia" (KSR-02, KSR-04)
    LaunchedEffect(viewModel.pesan) {
        val pesan = viewModel.pesan
        if (pesan != null) {
            viewModel.hapusPesan()
            // Getaran tolak, misalnya saat jumlah melebihi stok
            getar.performHapticFeedback(HapticFeedbackType.Reject)
            // "Coba Lagi" memuat ulang katalog dan keranjang dari server
            cakupan.launch {
                snackbarHostState.tampilkanPesan(pesan, labelCobaLagi, onCobaLagi = viewModel::loadHalaman)
            }
        }
    }

    Scaffold(
        topBar = {
            Text(
                text = stringResource(DestinasiKasir.titleRes),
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
            Column {
                // Total belanja dan tombol "Bayar", nonaktif saat keranjang kosong (KSR-06)
                BarisTotalBayar(
                    total = keranjang?.totalHarga ?: 0,
                    bayarAktif = !keranjang?.items.isNullOrEmpty() && !viewModel.sedangMemproses,
                    onBayarClick = navigateToPembayaran
                )
                BottomNavigasiBar(menuAktif = DestinasiKasir, navigateToMenu = navigateToMenu)
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier
    ) { innerPadding ->
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_antar_item)),
            contentPadding = PaddingValues(bottom = dimensionResource(R.dimen.padding_medium)),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // KSR-01: cari nama atau merek dan filter kategori
            item {
                KolomCari(
                    value = viewModel.kataKunci,
                    onValueChange = viewModel::updateKataKunci,
                    placeholder = stringResource(R.string.cari_produk),
                    modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.padding_large))
                )
            }
            item {
                FilterKategori(
                    daftarKategori = viewModel.daftarKategori,
                    kategoriTerpilih = viewModel.kategoriTerpilih,
                    onPilih = viewModel::pilihKategori
                )
            }

            // Katalog produk dua kolom (prototype Figma)
            when (val status = viewModel.statusUiKatalog) {
                is StatusUiKatalog.Loading -> item { KotakStatus { TampilanMemuat() } }
                is StatusUiKatalog.Error -> item {
                    KotakStatus {
                        TampilanGagal(pesan = status.pesan, onCobaLagi = viewModel::loadHalaman)
                    }
                }
                is StatusUiKatalog.Success -> {
                    if (status.produk.isEmpty()) {
                        val sedangMenyaring = viewModel.kataKunci.isNotBlank() || viewModel.kategoriTerpilih != null
                        item {
                            KotakStatus {
                                TampilanKosong(
                                    pesan = stringResource(
                                        if (sedangMenyaring) R.string.produk_tidak_ditemukan else R.string.belum_ada_produk
                                    )
                                )
                            }
                        }
                    } else {
                        // Baris katalog muncul bergantian, jeda 50 ms per baris
                        itemsIndexed(status.produk.chunked(2)) { indeks, baris ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_antar_item)),
                                modifier = Modifier
                                    .munculBertahap(indeks, "katalog_${baris.first().id}", penanda)
                                    .padding(horizontal = dimensionResource(R.dimen.padding_large))
                            ) {
                                baris.forEach { produk ->
                                    KartuKatalog(
                                        produk = produk,
                                        enabled = !viewModel.sedangMemproses,
                                        // Getaran ringan saat produk ditambahkan ke keranjang
                                        onClick = {
                                            getar.performHapticFeedback(HapticFeedbackType.ContextClick)
                                            viewModel.tambahKeKeranjang(produk)
                                        },
                                        // Produk stok 0 tetap tidak masuk keranjang (KSR-01),
                                        // tetapi kasir diberi tahu lewat getaran dan snackbar
                                        onStokHabisClick = {
                                            getar.performHapticFeedback(HapticFeedbackType.Reject)
                                            cakupan.launch {
                                                snackbarHostState.currentSnackbarData?.dismiss()
                                                snackbarHostState.showSnackbar(pesanStokHabis.format(produk.namaProduk))
                                            }
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (baris.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // KSR-03: keranjang
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = dimensionResource(R.dimen.padding_large), end = dimensionResource(R.dimen.padding_small))
                ) {
                    Text(
                        text = stringResource(R.string.keranjang),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.weight(1f)
                    )
                    // KSR-05: kosongkan seluruh keranjang
                    TextButton(
                        onClick = { tampilDialogKosongkan = true },
                        enabled = !keranjang?.items.isNullOrEmpty() && !viewModel.sedangMemproses
                    ) {
                        Text(
                            text = stringResource(R.string.kosongkan),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            when (val status = viewModel.statusUiKeranjang) {
                is StatusUiKeranjang.Loading -> item { KotakStatus { TampilanMemuat() } }
                is StatusUiKeranjang.Error -> item {
                    KotakStatus {
                        TampilanGagal(pesan = status.pesan, onCobaLagi = viewModel::loadKeranjang)
                    }
                }
                is StatusUiKeranjang.Success -> {
                    if (status.keranjang.items.isEmpty()) {
                        item {
                            KartuPutih(modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.padding_large))) {
                                Text(
                                    text = stringResource(R.string.keranjang_kosong),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        // Item keranjang muncul bergantian, jeda 50 ms per item
                        itemsIndexed(items = status.keranjang.items, key = { _, item -> item.id }) { indeks, item ->
                            KartuItemKeranjang(
                                item = item,
                                enabled = !viewModel.sedangMemproses,
                                onKurangiClick = {
                                    getar.performHapticFeedback(HapticFeedbackType.ContextClick)
                                    viewModel.kurangiJumlah(item)
                                },
                                onTambahClick = {
                                    getar.performHapticFeedback(HapticFeedbackType.ContextClick)
                                    viewModel.tambahJumlah(item)
                                },
                                onHapusClick = { idItemAkanDihapus = item.id },
                                // Item lain bergeser halus saat ada item ditambah atau dihapus
                                modifier = Modifier
                                    .animateItem(
                                        fadeInSpec = null,
                                        placementSpec = tweenKeluar(DURASI_NORMAL),
                                        fadeOutSpec = tweenKeluar(DURASI_SINGKAT)
                                    )
                                    .munculBertahap(indeks, "keranjang_${item.id}", penanda)
                                    .padding(horizontal = dimensionResource(R.dimen.padding_large))
                            )
                        }
                    }
                }
            }
        }
    }

    // KSR-05, UMUM-06: dialog konfirmasi hapus item
    val idItem = idItemAkanDihapus
    if (idItem != null) {
        DialogKonfirmasi(
            pesan = stringResource(R.string.tanya_hapus_item),
            onYa = {
                viewModel.hapusItem(idItem)
                idItemAkanDihapus = null
            },
            onBatal = { idItemAkanDihapus = null }
        )
    }

    // KSR-05, UMUM-06: dialog konfirmasi kosongkan keranjang
    if (tampilDialogKosongkan) {
        DialogKonfirmasi(
            pesan = stringResource(R.string.tanya_kosongkan_keranjang),
            onYa = {
                viewModel.kosongkanKeranjang()
                tampilDialogKosongkan = false
            },
            onBatal = { tampilDialogKosongkan = false }
        )
    }
}

// Wadah dengan tinggi tetap untuk loading, error, atau pesan kosong di dalam daftar
@Composable
private fun KotakStatus(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
    ) {
        content()
    }
}

// Satu produk di katalog: foto, nama, merek, ukuran, harga jual, stok (KSR-01)
@Composable
fun KartuKatalog(
    produk: Produk,
    enabled: Boolean,
    onClick: () -> Unit,
    onStokHabisClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val stokHabis = produk.stok == 0
    val sumber = remember { MutableInteractionSource() }

    Card(
        // Produk stok 0 ditandai dan tidak dapat ditambahkan (KSR-01)
        onClick = if (stokHabis) onStokHabisClick else onClick,
        enabled = enabled,
        interactionSource = sumber,
        shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_besar)),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            disabledContainerColor = MaterialTheme.colorScheme.surface,
            disabledContentColor = MaterialTheme.colorScheme.onSurface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp, disabledElevation = 2.dp),
        modifier = modifier
            .efekTekan(sumber)
            .alpha(if (stokHabis) 0.6f else 1f)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            GambarProduk(
                model = produk.fotoUrl,
                bentuk = RoundedCornerShape(dimensionResource(R.dimen.sudut_sedang)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(96.dp)
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.padding_small)))
            Text(
                text = produk.namaProduk,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = produk.ukuran?.takeIf { it.isNotBlank() }
                    ?.let { stringResource(R.string.dua_keterangan, produk.merek, it) }
                    ?: produk.merek,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = formatRupiah(produk.hargaJual.toLong()),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.padding_extra_small)))
            if (stokHabis) {
                BadgeStok(stok = 0)
            } else {
                Text(
                    text = stringResource(R.string.stok_n, produk.stok),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// Satu item keranjang: nama, merek, harga jual, tombol "−"/"+", jumlah, subtotal (KSR-03, KSR-04)
@Composable
fun KartuItemKeranjang(
    item: ItemKeranjang,
    enabled: Boolean,
    onKurangiClick: () -> Unit,
    onTambahClick: () -> Unit,
    onHapusClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sumberHapus = remember { MutableInteractionSource() }
    KartuPutih(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.namaProduk,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(R.string.dua_keterangan, item.merek, formatRupiah(item.hargaJual.toLong())),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = stringResource(R.string.hapus),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier
                        .padding(top = dimensionResource(R.dimen.padding_extra_small))
                        .efekTekan(sumberHapus)
                        .clickable(
                            interactionSource = sumberHapus,
                            indication = ripple(),
                            enabled = enabled,
                            onClick = onHapusClick
                        )
                )
            }
            Spacer(Modifier.width(dimensionResource(R.dimen.padding_small)))
            Column(horizontalAlignment = Alignment.End) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Jumlah minimal 1 (KSR-04)
                    TombolJumlah(
                        ikon = { Icon(Icons.Filled.Remove, stringResource(R.string.kurangi_jumlah)) },
                        enabled = enabled && item.jumlah > 1,
                        onClick = onKurangiClick
                    )
                    TeksAngka(
                        teks = item.jumlah.toString(),
                        nilai = item.jumlah.toLong(),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.padding_small))
                    )
                    TombolJumlah(
                        ikon = { Icon(Icons.Filled.Add, stringResource(R.string.tambah_jumlah)) },
                        enabled = enabled,
                        onClick = onTambahClick
                    )
                }
                Spacer(Modifier.height(dimensionResource(R.dimen.padding_extra_small)))
                TeksAngka(
                    teks = formatRupiah(item.subtotal.toLong()),
                    nilai = item.subtotal.toLong(),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun TombolJumlah(
    ikon: @Composable () -> Unit,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val sumber = remember { MutableInteractionSource() }
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier
            .efekTekan(sumber)
            .size(32.dp)
    ) {
        IconButton(onClick = onClick, enabled = enabled, interactionSource = sumber) {
            ikon()
        }
    }
}

// Total belanja dan tombol "Bayar" di atas bottom navigation bar (KSR-06)
@Composable
fun BarisTotalBayar(
    total: Int,
    bayarAktif: Boolean,
    onBayarClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = dimensionResource(R.dimen.padding_large))
            .padding(bottom = dimensionResource(R.dimen.padding_small))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = dimensionResource(R.dimen.padding_small))
        ) {
            Text(
                text = stringResource(R.string.total),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f)
            )
            TeksAngka(
                teks = formatRupiah(total.toLong()),
                nilai = total.toLong(),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        TombolUtama(teks = stringResource(R.string.bayar), onClick = onBayarClick, enabled = bayarAktif)
    }
}
