package com.example.a0237_glowpos.presentation.uicontroller.route

import com.example.a0237_glowpos.R

// Halaman 16: Detail Laporan (SRS Tabel 3)
object DestinasiDetailLaporan : DestinasiNavigasi {
    override val route = "detail_laporan"
    override val titleRes = R.string.judul_detail_laporan
    const val itemIdArg = "idLaporan"
    val routeWithArgs = "$route/{$itemIdArg}"
}
