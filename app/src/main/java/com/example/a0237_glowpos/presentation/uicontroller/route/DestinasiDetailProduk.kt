package com.example.a0237_glowpos.presentation.uicontroller.route

import com.example.a0237_glowpos.R

// Halaman 8: Detail Produk (SRS Tabel 3)
object DestinasiDetailProduk : DestinasiNavigasi {
    override val route = "detail_produk"
    override val titleRes = R.string.judul_detail_produk
    const val itemIdArg = "idProduk"
    val routeWithArgs = "$route/{$itemIdArg}"
}
