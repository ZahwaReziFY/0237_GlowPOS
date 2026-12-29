package com.example.a0237_glowpos.presentation.view

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.PointOfSale
import androidx.compose.material.icons.outlined.Receipt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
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

// Ikon tiap menu: terisi saat aktif, garis saat tidak aktif
private fun ikonMenu(menu: DestinasiNavigasi, aktif: Boolean): ImageVector = when (menu) {
    DestinasiProduk -> if (aktif) Icons.Filled.Inventory2 else Icons.Outlined.Inventory2
    DestinasiKasir -> if (aktif) Icons.Filled.PointOfSale else Icons.Outlined.PointOfSale
    DestinasiNota -> if (aktif) Icons.Filled.Receipt else Icons.Outlined.Receipt
    DestinasiLaporan -> if (aktif) Icons.Filled.BarChart else Icons.Outlined.BarChart
    else -> if (aktif) Icons.Filled.Home else Icons.Outlined.Home
}

// Bottom navigation bar: kartu putih bersudut membulat, setiap tab berisi ikon
// di atas tulisan, tab aktif diberi latar kapsul. Dipakai di halaman 4, 7, 10, 12,
// dan 14 (SRS 4.1)
@Composable
fun BottomNavigasiBar(
    menuAktif: DestinasiNavigasi,
    navigateToMenu: (DestinasiNavigasi) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 6.dp,
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(
                start = dimensionResource(R.dimen.padding_large),
                end = dimensionResource(R.dimen.padding_large),
                bottom = dimensionResource(R.dimen.padding_medium)
            )
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_extra_small)),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(dimensionResource(R.dimen.padding_small))
        ) {
            daftarMenuUtama.forEach { menu ->
                val aktif = menu.route == menuAktif.route
                ItemTab(
                    menu = menu,
                    aktif = aktif,
                    onClick = { if (!aktif) navigateToMenu(menu) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ItemTab(
    menu: DestinasiNavigasi,
    aktif: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sumber = remember { MutableInteractionSource() }

    // Kapsul dan warna berpindah dengan halus, 250 ms ease-out
    val warnaLatar by animateColorAsState(
        targetValue = if (aktif) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent,
        animationSpec = tweenKeluar(DURASI_NORMAL),
        label = "latar_tab"
    )
    val warnaIsi by animateColorAsState(
        targetValue = if (aktif) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tweenKeluar(DURASI_NORMAL),
        label = "isi_tab"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .efekTekan(sumber)
            .clip(RoundedCornerShape(20.dp))
            .background(warnaLatar)
            .clickable(interactionSource = sumber, indication = ripple(), onClick = onClick)
            .padding(vertical = dimensionResource(R.dimen.padding_small))
    ) {
        Icon(
            imageVector = ikonMenu(menu, aktif),
            contentDescription = null,
            tint = warnaIsi,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.height(dimensionResource(R.dimen.padding_extra_small)))
        Text(
            text = stringResource(menu.titleRes),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (aktif) FontWeight.Bold else FontWeight.Medium,
            color = warnaIsi,
            maxLines = 1
        )
    }
}
