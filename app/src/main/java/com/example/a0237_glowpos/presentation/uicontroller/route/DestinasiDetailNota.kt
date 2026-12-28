package com.example.a0237_glowpos.presentation.uicontroller.route

import com.example.a0237_glowpos.R

// Halaman 13: Detail Nota (SRS Tabel 3)
object DestinasiDetailNota : DestinasiNavigasi {
    override val route = "detail_nota"
    override val titleRes = R.string.judul_detail_nota
    const val itemIdArg = "idNota"
    val routeWithArgs = "$route/{$itemIdArg}"
}
