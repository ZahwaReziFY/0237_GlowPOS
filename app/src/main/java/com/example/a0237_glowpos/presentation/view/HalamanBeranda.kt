package com.example.a0237_glowpos.presentation.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.a0237_glowpos.R

// Halaman 4: Dashboard (Beranda) (SRS Tabel 3).
// Sementara hanya judul; isi omzet dan stok menipis (DSB-01 s.d. DSB-04) menyusul
@Composable
fun BerandaScreen(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(R.string.menu_beranda),
            style = MaterialTheme.typography.headlineMedium
        )
    }
}