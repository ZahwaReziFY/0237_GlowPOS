package com.example.a0237_glowpos.presentation.uicontroller.route

import com.example.a0237_glowpos.R

// Halaman 9: Form Produk, untuk tambah (tanpa id) dan edit (dengan id) (SRS Tabel 3)
object DestinasiFormProduk : DestinasiNavigasi {
    override val route = "form_produk"
    override val titleRes = R.string.judul_form_produk
    const val itemIdArg = "idProduk"
    val routeWithArgs = "$route/{$itemIdArg}"
}
