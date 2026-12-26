package com.example.a0237_glowpos.presentation.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.a0237_glowpos.R
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiBeranda
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiKasir
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiLaporan
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiNavigasi
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiNota
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiProduk

// Lima menu utama: Beranda, Produk, Kasir, Nota, dan Laporan (UMUM-01)
val daftarMenuUtama: List<DestinasiNavigasi> = listOf(
    DestinasiBeranda,
    DestinasiProduk,
    DestinasiKasir,
    DestinasiNota,
    DestinasiLaporan
)

// Bottom navigation bar berbentuk kapsul putih, menu aktif berwarna gelap
// (prototype Figma). Dipakai di halaman 4, 7, 10, 12, dan 14 (SRS 4.1)
@Composable
fun BottomNavigasiBar(
    menuAktif: DestinasiNavigasi,
    navigateToMenu: (DestinasiNavigasi) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 4.dp,
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(
                start = dimensionResource(R.dimen.padding_large),
                end = dimensionResource(R.dimen.padding_large),
                bottom = dimensionResource(R.dimen.padding_large)
            )
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .height(68.dp)
                .padding(horizontal = dimensionResource(R.dimen.padding_small))
        ) {
            daftarMenuUtama.forEach { menu ->
                val aktif = menu.route == menuAktif.route
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (aktif) MaterialTheme.colorScheme.primary else Color.Transparent)
                        .clickable { if (!aktif) navigateToMenu(menu) }
                        .padding(horizontal = 12.dp, vertical = 9.dp)
                ) {
                    Text(
                        text = stringResource(menu.titleRes),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (aktif) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }
        }
    }
}
