package com.example.a0237_glowpos.presentation.view

import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import com.example.a0237_glowpos.presentation.viewmodel.METODE_TUNAI
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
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
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0237_glowpos.R
import com.example.a0237_glowpos.domain.model.Nota
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiDetailNota
import com.example.a0237_glowpos.presentation.viewmodel.DetailNotaViewModel
import com.example.a0237_glowpos.presentation.viewmodel.PenyediaViewModel
import com.example.a0237_glowpos.presentation.viewmodel.StatusUiAksiNota
import com.example.a0237_glowpos.presentation.viewmodel.StatusUiDetailNota

// Halaman 13: Detail Nota (SRS Tabel 3, NOTA-03 s.d. NOTA-05, KSR-10)
@Composable
fun DetailNotaScreen(
    navigateBack: () -> Unit,
    // Kembali ke Riwayat Nota dengan pesan "Nota berhasil dihapus"
    navigateBackDenganPesan: (String) -> Unit,
    modifier: Modifier = Modifier,
    // Pesan snackbar, contoh "Pembayaran berhasil" setelah checkout
    pesanAwal: String? = null,
    viewModel: DetailNotaViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val snackbarHostState = remember { SnackbarHostState() }
    // Snackbar dijalankan di cakupan halaman, supaya tidak ikut berhenti saat
    // status direset (kunci LaunchedEffect berubah)
    val cakupan = rememberCoroutineScope()
    val labelCobaLagi = stringResource(R.string.coba_lagi)
    var tampilDialogBatal by rememberSaveable { mutableStateOf(false) }
    var tampilDialogHapus by rememberSaveable { mutableStateOf(false) }
    val statusUiAksi = viewModel.statusUiAksiNota
    val pesanDibatalkan = stringResource(R.string.nota_dibatalkan)
    val pesanDihapus = stringResource(R.string.nota_dihapus)
    // Dibuka langsung setelah checkout berhasil (KSR-10)
    val dariCheckout = rememberSaveable { !pesanAwal.isNullOrBlank() }

    LaunchedEffect(pesanAwal) {
        if (!pesanAwal.isNullOrBlank()) snackbarHostState.showSnackbar(pesanAwal)
    }

    LaunchedEffect(statusUiAksi) {
        when (statusUiAksi) {
            // NOTA-04: status menjadi BATAL dan halaman menampilkan data terbaru
            is StatusUiAksiNota.Dibatalkan -> {
                tampilDialogBatal = false
                viewModel.resetStatusAksi()
                cakupan.launch {
                    snackbarHostState.showSnackbar(pesanDibatalkan)
                }
            }
            is StatusUiAksiNota.Dihapus -> {
                tampilDialogHapus = false
                navigateBackDenganPesan(pesanDihapus)
            }
            is StatusUiAksiNota.Error -> {
                val dariBatal = tampilDialogBatal
                tampilDialogBatal = false
                tampilDialogHapus = false
                viewModel.resetStatusAksi()
                // "Coba Lagi" membuka lagi dialog yang tadi dipakai
                cakupan.launch {
                    snackbarHostState.tampilkanPesan(statusUiAksi.pesan, labelCobaLagi) {
                        if (dariBatal) {
                            tampilDialogBatal = true
                        } else {
                            tampilDialogHapus = true
                        }
                    }
                }
            }
            else -> Unit
        }
    }

    Scaffold(
        topBar = {
            TopBarKembali(
                judul = stringResource(DestinasiDetailNota.titleRes),
                navigateUp = navigateBack,
                modifier = Modifier.statusBarsPadding()
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier
    ) { innerPadding ->
        when (val status = viewModel.statusUiDetailNota) {
            is StatusUiDetailNota.Loading -> TampilanMemuat(Modifier.padding(innerPadding))
            is StatusUiDetailNota.Error -> TampilanGagal(
                pesan = status.pesan,
                onCobaLagi = viewModel::getSatuNota,
                modifier = Modifier.padding(innerPadding)
            )
            is StatusUiDetailNota.Success -> DetailNotaBody(
                nota = status.nota,
                tampilBerhasil = dariCheckout && status.nota.status != STATUS_BATAL,
                onBatalkanClick = {
                    viewModel.resetAlasanBatal()
                    tampilDialogBatal = true
                },
                onHapusClick = { tampilDialogHapus = true },
                modifier = Modifier.padding(innerPadding)
            )
        }
    }

    // NOTA-04: dialog pembatalan dengan alasan
    if (tampilDialogBatal) {
        DialogBatalNota(
            alasan = viewModel.alasanBatal,
            pesanError = viewModel.errorAlasanBatal,
            alasanValid = viewModel.alasanValid,
            onAlasanChange = viewModel::updateAlasanBatal,
            onYa = viewModel::batalkanNota,
            onBatal = { tampilDialogBatal = false },
            sedangMemuat = statusUiAksi is StatusUiAksiNota.Loading
        )
    }

    // NOTA-05, UMUM-06: dialog konfirmasi hapus nota BATAL
    if (tampilDialogHapus) {
        DialogKonfirmasi(
            pesan = stringResource(R.string.tanya_hapus_nota),
            onYa = viewModel::hapusSatuNota,
            onBatal = { tampilDialogHapus = false },
            sedangMemuat = statusUiAksi is StatusUiAksiNota.Loading
        )
    }
}

@Composable
fun DetailNotaBody(
    nota: Nota,
    onBatalkanClick: () -> Unit,
    onHapusClick: () -> Unit,
    modifier: Modifier = Modifier,
    tampilBerhasil: Boolean = false
) {
    val batal = nota.status == STATUS_BATAL
    val jarak = dimensionResource(R.dimen.padding_medium)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = dimensionResource(R.dimen.padding_large))
    ) {
        if (tampilBerhasil) {
            KartuPembayaranBerhasil(nota = nota)
            Spacer(Modifier.height(jarak))
        }

        // NOTA-03: data pembayaran
        KartuPutih {
            BarisNota(stringResource(R.string.label_nomor), nota.nomorNota)
            GarisNota()
            BarisNota(stringResource(R.string.waktu_pembayaran), formatTanggalWaktu(nota.tanggalTransaksi))
            GarisNota()
            BarisNota(stringResource(R.string.label_metode), labelMetode(nota.metodePembayaran))
            GarisNota()
            BarisNota(stringResource(R.string.uang_diterima), formatRupiah(nota.uangDiterima.toLong()))
            GarisNota()
            BarisNota(stringResource(R.string.kembalian), formatRupiah(nota.kembalian.toLong()))
            // Untuk nota BATAL juga ditampilkan alasan dan waktu pembatalan
            if (batal) {
                GarisNota()
                BarisNota(stringResource(R.string.alasan_pembatalan), nota.alasanBatal ?: "-")
                GarisNota()
                BarisNota(stringResource(R.string.waktu_pembatalan), formatTanggalWaktu(nota.tanggalBatal))
            }
            GarisNota()
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = dimensionResource(R.dimen.padding_small))
            ) {
                Text(
                    text = stringResource(R.string.label_status),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                BadgeStatusNota(status = nota.status)
            }
        }
        Spacer(Modifier.height(jarak))

        // NOTA-03: item (salinan nama, merek, harga, jumlah, subtotal) dan total
        KartuPutih {
            nota.items.forEach { item ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = dimensionResource(R.dimen.padding_small))
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.namaProduk,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(
                                R.string.item_nota,
                                item.merek,
                                item.jumlah,
                                formatRupiah(item.hargaJual.toLong())
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.width(dimensionResource(R.dimen.padding_small)))
                    Text(
                        text = formatRupiah(item.subtotal.toLong()),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                GarisNota()
            }
            Spacer(Modifier.height(dimensionResource(R.dimen.padding_small)))
            BarisNilai(label = stringResource(R.string.total), nilai = formatRupiah(nota.totalHarga.toLong()))
        }
        Spacer(Modifier.height(jarak))

        // LUNAS -> "Batalkan" (NOTA-04); BATAL -> "Hapus" (NOTA-05)
        TombolKapsul(
            teks = stringResource(if (batal) R.string.hapus else R.string.batalkan),
            onClick = if (batal) onHapusClick else onBatalkanClick,
            warnaLatar = MaterialTheme.colorScheme.error,
            warnaTeks = MaterialTheme.colorScheme.onError,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(jarak))
    }
}

@Composable
private fun BarisNota(label: String, nilai: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = dimensionResource(R.dimen.padding_small))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.width(dimensionResource(R.dimen.padding_medium)))
        Text(
            text = nilai,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun GarisNota() {
    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
}

// NOTA-04: dialog "Batalkan nota ini?" dengan kolom alasan 5–255 karakter
// (prototype Figma frame 21). Tombol "Ya" aktif jika alasan sudah benar
@Composable
fun DialogBatalNota(
    alasan: String,
    pesanError: String?,
    alasanValid: Boolean,
    onAlasanChange: (String) -> Unit,
    onYa: () -> Unit,
    onBatal: () -> Unit,
    sedangMemuat: Boolean
) {
    Dialog(onDismissRequest = { if (!sedangMemuat) onBatal() }) {
        Surface(
            shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_besar)),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.munculDialog()
        ) {
            Column(modifier = Modifier.padding(dimensionResource(R.dimen.padding_large))) {
                Text(
                    text = stringResource(R.string.tanya_batalkan_nota),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(dimensionResource(R.dimen.padding_medium)))
                KolomIsian(
                    label = stringResource(R.string.alasan_pembatalan),
                    value = alasan,
                    onValueChange = onAlasanChange,
                    placeholder = stringResource(R.string.placeholder_alasan),
                    pesanError = pesanError,
                    imeAction = ImeAction.Done,
                    enabled = !sedangMemuat
                )
                Spacer(Modifier.height(dimensionResource(R.dimen.padding_medium)))
                Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))) {
                    TombolKapsul(
                        teks = stringResource(R.string.batal),
                        onClick = onBatal,
                        enabled = !sedangMemuat,
                        warnaLatar = MaterialTheme.colorScheme.surfaceVariant,
                        warnaTeks = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    TombolUtama(
                        teks = stringResource(R.string.ya),
                        onClick = onYa,
                        enabled = alasanValid,
                        sedangMemuat = sedangMemuat,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

// Kartu sukses setelah checkout: tanda centang, "Pembayaran berhasil",
// dan kembalian untuk pembayaran tunai. Muncul dengan skala 0.92 -> 1
@Composable
fun KartuPembayaranBerhasil(nota: Nota, modifier: Modifier = Modifier) {
    KartuPutih(modifier = modifier.munculDialog()) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            IkonStatus(
                ikon = Icons.Filled.Check,
                warnaLatar = MaterialTheme.colorScheme.secondary,
                warnaIkon = MaterialTheme.colorScheme.onSecondary,
                modifier = Modifier.size(56.dp)
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.padding_small)))
            Text(
                text = stringResource(R.string.pembayaran_berhasil),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (nota.metodePembayaran == METODE_TUNAI) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.kembalian),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = formatRupiah(nota.kembalian.toLong()),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
