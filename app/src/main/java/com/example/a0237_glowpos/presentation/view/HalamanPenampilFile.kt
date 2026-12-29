package com.example.a0237_glowpos.presentation.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0237_glowpos.R
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiPenampilFile
import com.example.a0237_glowpos.presentation.viewmodel.PenampilFileViewModel
import com.example.a0237_glowpos.presentation.viewmodel.PenyediaViewModel
import com.example.a0237_glowpos.presentation.viewmodel.StatusUiPenampilFile

// Halaman 18: Penampil File, isi CSV ditampilkan sebagai tabel (SRS Tabel 3, FILE-04)
@Composable
fun PenampilFileScreen(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PenampilFileViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    Scaffold(
        topBar = {
            TopBarKembali(
                judul = stringResource(DestinasiPenampilFile.titleRes),
                navigateUp = navigateBack,
                modifier = Modifier.statusBarsPadding()
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier
    ) { innerPadding ->
        when (val status = viewModel.statusUiPenampilFile) {
            is StatusUiPenampilFile.Loading -> TampilanMemuat(Modifier.padding(innerPadding))
            is StatusUiPenampilFile.Error -> TampilanGagal(
                pesan = status.pesan,
                onCobaLagi = viewModel::loadIsiFile,
                modifier = Modifier.padding(innerPadding)
            )
            is StatusUiPenampilFile.Success -> Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = dimensionResource(R.dimen.padding_large))
            ) {
                Text(
                    text = viewModel.namaFile,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(dimensionResource(R.dimen.padding_medium)))
                TabelCsv(baris = status.baris.filter { kolom -> kolom.any { it.isNotBlank() } })
                Spacer(Modifier.height(dimensionResource(R.dimen.padding_medium)))
            }
        }
    }
}

// Tabel CSV: baris pertama sebagai judul kolom (prototype Figma "Kolom | Nilai")
@Composable
fun TabelCsv(baris: List<List<String>>, modifier: Modifier = Modifier) {
    val jumlahKolom = baris.maxOfOrNull { it.size } ?: 0

    Card(
        shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_besar)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        baris.forEachIndexed { indeks, kolom ->
            val judul = indeks == 0
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (judul) Modifier.background(MaterialTheme.colorScheme.secondaryContainer) else Modifier
                    )
                    .padding(
                        horizontal = dimensionResource(R.dimen.padding_medium),
                        vertical = dimensionResource(R.dimen.jarak_antar_item)
                    )
            ) {
                for (i in 0 until jumlahKolom) {
                    Text(
                        text = kolom.getOrElse(i) { "" },
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (judul || i > 0) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (judul || i > 0) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        // Kolom pertama lebih sempit dari kolom nilai
                        modifier = Modifier.weight(if (i == 0) 1f else 1.4f)
                    )
                }
            }
            if (indeks < baris.lastIndex) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            }
        }
    }
}
