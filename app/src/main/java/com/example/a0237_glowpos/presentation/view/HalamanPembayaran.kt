package com.example.a0237_glowpos.presentation.view

import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarHost
import androidx.compose.animation.animateColorAsState
import androidx.compose.runtime.remember
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0237_glowpos.R
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiPembayaran
import com.example.a0237_glowpos.presentation.viewmodel.DetailPembayaran
import com.example.a0237_glowpos.presentation.viewmodel.METODE_QRIS
import com.example.a0237_glowpos.presentation.viewmodel.METODE_TUNAI
import com.example.a0237_glowpos.presentation.viewmodel.PembayaranViewModel
import com.example.a0237_glowpos.presentation.viewmodel.PenyediaViewModel
import com.example.a0237_glowpos.presentation.viewmodel.StatusUiCheckout
import com.example.a0237_glowpos.presentation.viewmodel.StatusUiTotal
import com.example.a0237_glowpos.presentation.viewmodel.UIStatePembayaran

// Halaman 11: Pembayaran (SRS Tabel 3, KSR-06 s.d. KSR-10)
@Composable
fun PembayaranScreen(
    navigateBack: () -> Unit,
    // Setelah checkout berhasil, nota ditampilkan (KSR-10)
    navigateToNota: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PembayaranViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val statusUiCheckout = viewModel.statusUiCheckout
    val snackbarHostState = remember { SnackbarHostState() }
    val labelCobaLagi = stringResource(R.string.coba_lagi)
    var tampilDialog by rememberSaveable { mutableStateOf(false) }
    val getar = LocalHapticFeedback.current

    LaunchedEffect(statusUiCheckout) {
        when (statusUiCheckout) {
            is StatusUiCheckout.Success -> {
                // Getaran konfirmasi saat transaksi berhasil disimpan
                getar.performHapticFeedback(HapticFeedbackType.Confirm)
                tampilDialog = false
                navigateToNota(statusUiCheckout.idNota)
            }
            // Contoh "Stok Toner Niacinamide 100 ml tidak mencukupi" (KSR-09) ditampilkan
            // dengan snackbar (SRS 4.1). "Coba Lagi" membuka dialog konfirmasi lagi (KSR-08)
            is StatusUiCheckout.Error -> {
                getar.performHapticFeedback(HapticFeedbackType.Reject)
                tampilDialog = false
                snackbarHostState.tampilkanPesan(statusUiCheckout.pesan, labelCobaLagi) { tampilDialog = true }
            }
            else -> Unit
        }
    }

    Scaffold(
        topBar = {
            TopBarKembali(
                judul = stringResource(DestinasiPembayaran.titleRes),
                navigateUp = navigateBack,
                modifier = Modifier.statusBarsPadding()
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier
    ) { innerPadding ->
        when (val status = viewModel.statusUiTotal) {
            is StatusUiTotal.Loading -> TampilanMemuat(Modifier.padding(innerPadding))
            is StatusUiTotal.Error -> TampilanGagal(
                pesan = status.pesan,
                onCobaLagi = viewModel::loadTotal,
                modifier = Modifier.padding(innerPadding)
            )
            is StatusUiTotal.Success -> PembayaranBody(
                total = status.total,
                uiStatePembayaran = viewModel.uiStatePembayaran,
                statusUiCheckout = statusUiCheckout,
                onValueChange = viewModel::updateUiState,
                onKonfirmasiClick = { tampilDialog = true },
                modifier = Modifier.padding(innerPadding)
            )
        }
    }

    // KSR-08: dialog konfirmasi sebelum pembayaran disimpan
    if (tampilDialog) {
        DialogKonfirmasi(
            pesan = stringResource(R.string.tanya_simpan_transaksi),
            onYa = viewModel::checkout,
            onBatal = { tampilDialog = false },
            sedangMemuat = statusUiCheckout is StatusUiCheckout.Loading,
            berbahaya = false
        )
    }
}

@Composable
fun PembayaranBody(
    total: Int,
    uiStatePembayaran: UIStatePembayaran,
    statusUiCheckout: StatusUiCheckout,
    onValueChange: (DetailPembayaran) -> Unit,
    onKonfirmasiClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val detail = uiStatePembayaran.detailPembayaran
    val qris = detail.metodePembayaran == METODE_QRIS
    val sedangMemuat = statusUiCheckout is StatusUiCheckout.Loading
    val jarak = dimensionResource(R.dimen.padding_medium)

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = dimensionResource(R.dimen.padding_large))
    ) {
        // Total belanja (KSR-06)
        KartuPutih {
            BarisNilai(label = stringResource(R.string.total), nilai = formatRupiah(total.toLong()))
        }
        Spacer(Modifier.height(jarak))

        KartuPutih {
            // Metode pembayaran wajib dipilih: Tunai atau QRIS (KSR-06)
            Text(
                text = stringResource(R.string.metode_pembayaran),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.padding_small)))
            Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_antar_item))) {
                PilihanMetode(
                    teks = stringResource(R.string.tunai),
                    terpilih = detail.metodePembayaran == METODE_TUNAI,
                    enabled = !sedangMemuat,
                    onClick = { onValueChange(detail.copy(metodePembayaran = METODE_TUNAI)) },
                    modifier = Modifier.weight(1f)
                )
                PilihanMetode(
                    teks = stringResource(R.string.qris),
                    terpilih = qris,
                    enabled = !sedangMemuat,
                    onClick = { onValueChange(detail.copy(metodePembayaran = METODE_QRIS)) },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(jarak))

            // KSR-07: Tunai -> uang diterima diisi; QRIS -> sama dengan total
            KolomIsian(
                label = stringResource(R.string.uang_diterima),
                value = if (qris) total.toString() else detail.uangDiterima,
                onValueChange = {
                    onValueChange(detail.copy(uangDiterima = it.filter { c -> c.isDigit() }.take(9)))
                },
                placeholder = "0",
                pesanError = uiStatePembayaran.errorUangDiterima,
                keyboardType = KeyboardType.Number,
                visualTransformation = PemisahRibuan,
                imeAction = ImeAction.Done,
                enabled = detail.metodePembayaran == METODE_TUNAI && !sedangMemuat
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.padding_small)))

            // Kembalian dihitung otomatis (KSR-07)
            BarisNilai(
                label = stringResource(R.string.kembalian),
                nilai = formatRupiah(uiStatePembayaran.kembalian.toLong()),
                angka = uiStatePembayaran.kembalian.toLong()
            )
        }

        Spacer(Modifier.height(jarak))

        TombolUtama(
            teks = stringResource(R.string.konfirmasi),
            onClick = onKonfirmasiClick,
            enabled = uiStatePembayaran.isEntryValid,
            sedangMemuat = sedangMemuat
        )
        Spacer(Modifier.height(jarak))
    }
}

// Label di kiri, nilai uang tebal di kanan
@Composable
fun BarisNilai(label: String, nilai: String, modifier: Modifier = Modifier, angka: Long = 0L) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        // Nilai berganti halus, misalnya kembalian saat uang diterima diketik
        TeksAngka(
            teks = nilai,
            nilai = angka,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

// Pilihan metode pembayaran: aktif berwarna gelap (prototype Figma)
@Composable
fun PilihanMetode(
    teks: String,
    terpilih: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sumber = remember { MutableInteractionSource() }
    // Warna pilihan berpindah dengan halus, 200 ms ease-out
    val warnaLatar by animateColorAsState(
        targetValue = if (terpilih) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
        animationSpec = tweenKeluar(DURASI_SINGKAT),
        label = "latar_metode"
    )
    Surface(
        onClick = onClick,
        enabled = enabled,
        interactionSource = sumber,
        shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_kecil)),
        color = warnaLatar,
        border = if (terpilih) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier.efekTekan(sumber)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 14.dp)) {
            Text(
                text = teks,
                style = MaterialTheme.typography.titleMedium,
                color = if (terpilih) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
