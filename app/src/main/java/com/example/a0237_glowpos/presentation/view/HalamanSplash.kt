package com.example.a0237_glowpos.presentation.view

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0237_glowpos.R
import com.example.a0237_glowpos.presentation.theme.Blush
import com.example.a0237_glowpos.presentation.theme.Charcoal
import com.example.a0237_glowpos.presentation.theme.RoseGold
import com.example.a0237_glowpos.presentation.theme.White
import com.example.a0237_glowpos.presentation.viewmodel.PenyediaViewModel
import com.example.a0237_glowpos.presentation.viewmodel.SplashViewModel
import com.example.a0237_glowpos.presentation.viewmodel.StatusUiSplash

// Halaman 1: Splash, memeriksa token lalu membuka Beranda atau Login (SRS Tabel 3, AUTH-11)
@Composable
fun SplashScreen(
    navigateToBeranda: () -> Unit,
    navigateToLogin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SplashViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val statusUiSplash = viewModel.statusUiSplash

    LaunchedEffect(statusUiSplash) {
        when (statusUiSplash) {
            StatusUiSplash.Beranda -> navigateToBeranda()
            StatusUiSplash.Login -> navigateToLogin()
            StatusUiSplash.Loading -> Unit
        }
    }

    // Tampilan sesuai prototype Figma "01 Splash": latar Charcoal,
    // logo lingkaran Rose gold dengan huruf "G", nama aplikasi putih, dan titik loading
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Charcoal),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(120.dp)
                .background(color = RoseGold, shape = CircleShape)
        ) {
            Text(
                text = "G",
                fontSize = 52.sp,
                fontWeight = FontWeight.Bold,
                color = Charcoal
            )
        }

        Spacer(Modifier.height(dimensionResource(R.dimen.padding_large)))

        Text(
            text = stringResource(R.string.app_name),
            fontSize = 34.sp,
            fontWeight = FontWeight.Bold,
            color = White
        )

        Spacer(Modifier.height(dimensionResource(R.dimen.padding_large)))

        // Indikator loading saat token diperiksa (UMUM-02)
        TitikLoading()
    }
}

// Tiga titik yang berkedip bergantian
@Composable
private fun TitikLoading() {
    val transisi = rememberInfiniteTransition(label = "titik_loading")
    Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))) {
        repeat(3) { indeks ->
            val transparansi by transisi.animateFloat(
                initialValue = 0.3f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 600, delayMillis = indeks * 200, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "titik_$indeks"
            )
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .alpha(transparansi)
                    .background(Blush, CircleShape)
            )
        }
    }
}
