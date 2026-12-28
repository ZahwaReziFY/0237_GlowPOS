package com.example.a0237_glowpos.presentation.uicontroller.route

import com.example.a0237_glowpos.R

// Halaman 15: Form Laporan, untuk buat (tanpa id) dan edit judul (dengan id) (SRS Tabel 3)
object DestinasiFormLaporan : DestinasiNavigasi {
    override val route = "form_laporan"
    override val titleRes = R.string.buat_laporan
    const val itemIdArg = "idLaporan"
    val routeWithArgs = "$route/{$itemIdArg}"
}
