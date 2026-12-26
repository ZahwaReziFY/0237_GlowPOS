package com.example.a0237_glowpos.presentation.uicontroller.route

import com.example.a0237_glowpos.R

// Halaman 6: Form Kategori, untuk tambah (tanpa id) dan edit (dengan id) (SRS Tabel 3)
object DestinasiFormKategori : DestinasiNavigasi {
    override val route = "form_kategori"
    override val titleRes = R.string.judul_form_kategori
    const val itemIdArg = "idKategori"
    val routeWithArgs = "$route/{$itemIdArg}"
}
