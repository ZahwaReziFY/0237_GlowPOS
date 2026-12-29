package com.example.a0237_glowpos.presentation.view

import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import android.content.Context
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.a0237_glowpos.domain.model.FotoProduk
import com.example.a0237_glowpos.presentation.viewmodel.UKURAN_FOTO_MAKS
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

// Foto produk dari server (Coil), atau gambar default jika produk tidak punya foto
// atau foto gagal dimuat (PRD-04). model bisa berupa alamat foto atau ByteArray
// foto baru dari galeri
@Composable
fun GambarProduk(
    model: Any?,
    bentuk: Shape,
    modifier: Modifier = Modifier,
    ukuranIkon: Dp = 24.dp
) {
    // true setelah foto berhasil dimuat
    var fotoTampil by remember(model) { mutableStateOf(false) }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(bentuk)
            .background(
                if (fotoTampil) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.secondaryContainer
            )
    ) {
        // Gambar default, tampil selama foto belum ada atau gagal dimuat
        if (!fotoTampil) {
            Icon(
                imageVector = Icons.Filled.Image,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(ukuranIkon)
            )
        }
        if (model != null) {
            // Foto ditampilkan utuh tanpa terpotong, berapa pun rasio ukurannya.
            // Sisa ruang di samping atau atas-bawah berwarna putih
            AsyncImage(
                model = model,
                contentDescription = null,
                contentScale = ContentScale.Fit,
                onSuccess = { fotoTampil = true },
                onError = { fotoTampil = false },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

// Membaca foto yang dipilih dari galeri (PRD-03). Paling banyak dibaca
// 2 MB + 1 byte, cukup untuk mengetahui apakah foto melebihi 2 MB
suspend fun bacaFotoDariGaleri(context: Context, uri: Uri): FotoProduk? = withContext(Dispatchers.IO) {
    try {
        val mimeType = context.contentResolver.getType(uri) ?: ""
        val keluaran = ByteArrayOutputStream()
        context.contentResolver.openInputStream(uri)?.use { masukan ->
            val buffer = ByteArray(8 * 1024)
            var total = 0
            while (total <= UKURAN_FOTO_MAKS) {
                val dibaca = masukan.read(buffer)
                if (dibaca == -1) break
                keluaran.write(buffer, 0, dibaca)
                total += dibaca
            }
        } ?: return@withContext null
        FotoProduk(bytes = keluaran.toByteArray(), mimeType = mimeType)
    } catch (e: Exception) {
        null
    }
}
