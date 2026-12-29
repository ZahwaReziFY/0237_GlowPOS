package com.example.a0237_glowpos.presentation.view

import androidx.compose.runtime.getValue
import androidx.compose.material3.ripple
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0237_glowpos.R
import com.example.a0237_glowpos.domain.model.Kategori
import com.example.a0237_glowpos.domain.model.Produk
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiNavigasi
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiProduk
import com.example.a0237_glowpos.presentation.viewmodel.PenyediaViewModel
import com.example.a0237_glowpos.presentation.viewmodel.ProdukViewModel
import com.example.a0237_glowpos.presentation.viewmodel.StatusUiProduk

// Halaman 7: Daftar Produk (SRS Tabel 3, PRD-04, PRD-08)
@Composable
fun ProdukScreen(
    navigateToItemEntry: () -> Unit,
    navigateToItemDetail: (Int) -> Unit,
    navigateToKategori: () -> Unit,
    navigateToMenu: (DestinasiNavigasi) -> Unit,
    modifier: Modifier = Modifier,
    // Pesan snackbar, contoh "Produk berhasil ditambahkan" atau "Produk berhasil dihapus"
    pesanAwal: String? = null,
    viewModel: ProdukViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val snackbarHostState = remember { SnackbarHostState() }

    // Daftar dimuat ulang setiap kali halaman dibuka
    LaunchedEffect(Unit) {
        viewModel.loadHalaman()
    }

    LaunchedEffect(pesanAwal) {
        if (!pesanAwal.isNullOrBlank()) snackbarHostState.showSnackbar(pesanAwal)
    }

    Scaffold(
        topBar = {
            Text(
                text = stringResource(DestinasiProduk.titleRes),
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
            BottomNavigasiBar(menuAktif = DestinasiProduk, navigateToMenu = navigateToMenu)
        },
        // Tombol tambah "+" (SRS 4.1, PRD-01)
        floatingActionButton = {
            FloatingActionButton(
                onClick = navigateToItemEntry,
                shape = CircleShape,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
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
            // PRD-08: cari nama atau merek
            KolomCari(
                value = viewModel.kataKunci,
                onValueChange = viewModel::updateKataKunci,
                placeholder = stringResource(R.string.cari_produk),
                modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.padding_large))
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.jarak_antar_item)))

            // PRD-08: filter kategori
            FilterKategori(
                daftarKategori = viewModel.daftarKategori,
                kategoriTerpilih = viewModel.kategoriTerpilih,
                onPilih = viewModel::pilihKategori
            )

            val status = viewModel.statusUiProduk

            // Jumlah produk dan tautan ke Daftar Kategori (SRS Tabel 3 no. 7)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = dimensionResource(R.dimen.padding_large), end = dimensionResource(R.dimen.padding_small))
            ) {
                Text(
                    text = if (status is StatusUiProduk.Success) {
                        stringResource(R.string.jumlah_produk, status.produk.size)
                    } else "",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = navigateToKategori) {
                    Text(
                        text = stringResource(R.string.kelola_kategori),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            when (status) {
                is StatusUiProduk.Loading -> TampilanMemuat()
                is StatusUiProduk.Error -> TampilanGagal(
                    pesan = status.pesan,
                    onCobaLagi = viewModel::loadHalaman
                )
                is StatusUiProduk.Success -> {
                    if (status.produk.isEmpty()) {
                        // "Belum ada produk" atau "Produk tidak ditemukan" (UMUM-03)
                        val sedangMenyaring = viewModel.kataKunci.isNotBlank() || viewModel.kategoriTerpilih != null
                        TampilanKosong(
                            pesan = stringResource(
                                if (sedangMenyaring) R.string.produk_tidak_ditemukan else R.string.belum_ada_produk
                            )
                        )
                    } else {
                        DaftarProduk(
                            daftar = status.produk,
                            onProdukClick = { navigateToItemDetail(it.id) }
                        )
                    }
                }
            }
        }
    }
}

// Tombol filter "Semua" dan setiap kategori (PRD-08, prototype Figma)
@Composable
fun FilterKategori(
    daftarKategori: List<Kategori>,
    kategoriTerpilih: Int?,
    onPilih: (Int?) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small)),
        contentPadding = PaddingValues(horizontal = dimensionResource(R.dimen.padding_large)),
        modifier = modifier
    ) {
        item {
            ChipFilter(
                teks = stringResource(R.string.semua),
                terpilih = kategoriTerpilih == null,
                onClick = { onPilih(null) }
            )
        }
        items(items = daftarKategori, key = { it.id }) { kategori ->
            ChipFilter(
                teks = kategori.namaKategori,
                terpilih = kategoriTerpilih == kategori.id,
                onClick = { onPilih(kategori.id) }
            )
        }
    }
}

@Composable
fun ChipFilter(
    teks: String,
    terpilih: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sumber = remember { MutableInteractionSource() }
    // Warna chip berpindah dengan halus, 200 ms ease-out
    val warnaLatar by animateColorAsState(
        targetValue = if (terpilih) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        animationSpec = tweenKeluar(DURASI_SINGKAT),
        label = "latar_chip"
    )
    Box(
        modifier = modifier
            .efekTekan(sumber)
            .clip(CircleShape)
            .background(warnaLatar)
            .clickable(interactionSource = sumber, indication = ripple(), onClick = onClick)
            .padding(horizontal = dimensionResource(R.dimen.padding_medium), vertical = dimensionResource(R.dimen.padding_small))
    ) {
        Text(
            text = teks,
            style = MaterialTheme.typography.labelLarge,
            color = if (terpilih) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun DaftarProduk(
    daftar: List<Produk>,
    onProdukClick: (Produk) -> Unit,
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
        itemsIndexed(items = daftar, key = { _, produk -> produk.id }) { indeks, produk ->
            ItemProduk(
                produk = produk,
                onClick = { onProdukClick(produk) },
                modifier = Modifier.munculBertahap(indeks, produk.id, penanda)
            )
        }
    }
}

// Teks "merek · ukuran · Stok n", ukuran dilewati jika kosong
@Composable
fun keteranganProduk(produk: Produk): String {
    val ukuran = produk.ukuran
    return if (ukuran.isNullOrBlank()) {
        stringResource(R.string.merek_dan_stok, produk.merek, produk.stok)
    } else {
        stringResource(R.string.merek_ukuran_stok, produk.merek, ukuran, produk.stok)
    }
}

// Satu produk: foto, nama, merek, ukuran, stok, harga jual, badge kategori dan stok (PRD-04)
@Composable
fun ItemProduk(
    produk: Produk,
    onClick: () -> Unit,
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
            modifier = Modifier.padding(dimensionResource(R.dimen.padding_medium))
        ) {
            GambarProduk(
                model = produk.fotoUrl,
                bentuk = RoundedCornerShape(dimensionResource(R.dimen.sudut_sedang)),
                modifier = Modifier.size(dimensionResource(R.dimen.ukuran_foto_produk))
            )
            Spacer(Modifier.width(dimensionResource(R.dimen.padding_medium)))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = produk.namaProduk,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = keteranganProduk(produk),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = formatRupiah(produk.hargaJual.toLong()),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    BadgeLabel(
                        teks = produk.namaKategori,
                        warnaLatar = MaterialTheme.colorScheme.secondaryContainer,
                        warnaTeks = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    BadgeStok(stok = produk.stok)
                }
            }
        }
    }
}
