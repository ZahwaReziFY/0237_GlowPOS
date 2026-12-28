package com.example.a0237_glowpos.presentation.uicontroller.route

import com.example.a0237_glowpos.R

// Halaman 18: Penampil File, menampilkan isi CSV (SRS Tabel 3)
object DestinasiPenampilFile : DestinasiNavigasi {
    override val route = "penampil_file"
    override val titleRes = R.string.judul_penampil_file
    const val itemIdArg = "namaFile"
    val routeWithArgs = "$route/{$itemIdArg}"
}
