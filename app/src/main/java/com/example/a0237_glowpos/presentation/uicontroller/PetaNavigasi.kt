package com.example.a0237_glowpos.presentation.uicontroller

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiBeranda
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiLogin
import com.example.a0237_glowpos.presentation.view.BerandaScreen
import com.example.a0237_glowpos.presentation.view.LoginScreen

@Composable
fun GlowPOSApp(
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier
) {
    HostNavigasi(navController = navController, modifier = modifier)
}

// Navigasi antarhalaman dengan Navigation Compose (SRS 2.5)
@Composable
fun HostNavigasi(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = DestinasiLogin.route,
        modifier = modifier
    ) {
        // ---------- LOGIN ----------
        composable(DestinasiLogin.route) {
            LoginScreen(
                onLoginSukses = {
                    navController.navigate(DestinasiBeranda.route) {
                        // Hapus Login dari tumpukan, supaya tombol Back tidak kembali ke Login
                        popUpTo(DestinasiLogin.route) { inclusive = true }
                    }
                },
                // Halaman Register ditambahkan pada langkah berikutnya
                onKeRegister = { }
            )
        }

        // ---------- BERANDA ----------
        composable(DestinasiBeranda.route) {
            BerandaScreen()
        }
    }
}