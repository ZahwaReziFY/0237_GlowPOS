package com.example.a0237_glowpos.presentation.view

import kotlinx.coroutines.delay
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.runtime.remember
import androidx.compose.animation.core.Animatable
import android.os.SystemClock
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.Image
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import com.example.a0237_glowpos.presentation.theme.White
import com.example.a0237_glowpos.presentation.viewmodel.PenyediaViewModel
import com.example.a0237_glowpos.presentation.viewmodel.SplashViewModel
import com.example.a0237_glowpos.presentation.viewmodel.StatusUiSplash

// Splash tampil minimal 0,5 detik supaya logo sempat terlihat,
// walaupun pemeriksaan token selesai lebih cepat
private const val DURASI_SPLASH_MINIMAL = 500L

// Halaman 1: Splash, memeriksa token lalu membuka Beranda atau Login (SRS Tabel 3, AUTH-11)
@Composable
fun SplashScreen(
    navigateToBeranda: () -> Unit,
    navigateToLogin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SplashViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val statusUiSplash = viewModel.statusUiSplash
    val waktuMulai = remember { SystemClock.uptimeMillis() }

    // Logo dan nama aplikasi muncul dengan skala 0.9 -> 1 dan memudar masuk, 300 ms ease-out
    val munculLogo = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        munculLogo.animateTo(1f, tweenKeluar(DURASI_PANJANG))
    }

    LaunchedEffect(statusUiSplash) {
        if (statusUiSplash == StatusUiSplash.Loading) return@LaunchedEffect
        val sisaWaktu = DURASI_SPLASH_MINIMAL - (SystemClock.uptimeMillis() - waktuMulai)
        if (sisaWaktu > 0) delay(sisaWaktu)
        when (statusUiSplash) {
            StatusUiSplash.Beranda -> navigateToBeranda()
            StatusUiSplash.Login -> navigateToLogin()
            StatusUiSplash.Loading -> Unit
        }
    }

    // Latar Charcoal, logo monogram G, nama aplikasi putih, dan titik loading
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Charcoal),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.graphicsLayer {
                val skala = 0.9f + 0.1f * munculLogo.value
                scaleX = skala
                scaleY = skala
                alpha = munculLogo.value
            }
        ) {
            // Logo monogram G GlowPOS
            Image(
                painter = painterResource(R.drawable.logo_glowpos),
                contentDescription = null,
                modifier = Modifier.size(120.dp)
            )

            Spacer(Modifier.height(dimensionResource(R.dimen.padding_large)))

            Text(
                text = stringResource(R.string.app_name),
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                color = White
            )
        }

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
                    animation = tweenKeluar(durasi = DURASI_PANJANG, jeda = indeks * JEDA_STAGGER),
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
