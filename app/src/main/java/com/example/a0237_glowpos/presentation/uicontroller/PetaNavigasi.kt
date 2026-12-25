package com.example.a0237_glowpos.presentation.uicontroller

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.a0237_glowpos.R
import com.example.a0237_glowpos.data.repositori.AplikasiGlowPOS
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiBeranda
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiLogin
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiProfil
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiRegister
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiSplash
import com.example.a0237_glowpos.presentation.view.BerandaScreen
import com.example.a0237_glowpos.presentation.view.LoginScreen
import com.example.a0237_glowpos.presentation.view.ProfilScreen
import com.example.a0237_glowpos.presentation.view.RegisterScreen
import com.example.a0237_glowpos.presentation.view.SplashScreen

// Kunci untuk mengirim pesan snackbar ke halaman Login
private const val KUNCI_PESAN_LOGIN = "pesan_login"

@Composable
fun GlowPOSApp(
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier
) {
    val container = (LocalContext.current.applicationContext as AplikasiGlowPOS).container
    val pesanSesiBerakhir = stringResource(R.string.sesi_berakhir)

    // AUTH-10: refresh token tidak berlaku -> hapus semua halaman, buka Login
    // dengan pesan "Sesi berakhir, silakan login kembali"
    LaunchedEffect(Unit) {
        container.sesiBerakhir.collect {
            navController.keLogin(pesan = pesanSesiBerakhir)
        }
    }

    HostNavigasi(navController = navController, modifier = modifier)
}

// Kembali satu layar, tapi tidak pernah mengosongkan tumpukan layar
private fun NavHostController.kembaliAman() {
    if (previousBackStackEntry != null) popBackStack()
}

// Hapus semua halaman lalu buka Login, dengan pesan snackbar jika ada
private fun NavHostController.keLogin(pesan: String? = null) {
    navigate(DestinasiLogin.route) {
        popUpTo(graph.id) { inclusive = true }
    }
    if (pesan != null) {
        currentBackStackEntry?.savedStateHandle?.set(KUNCI_PESAN_LOGIN, pesan)
    }
}

// Navigasi antarhalaman dengan Navigation Compose (SRS 2.5)
@Composable
fun HostNavigasi(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = DestinasiSplash.route,
        modifier = modifier
    ) {
        // ---------- SPLASH ----------
        composable(DestinasiSplash.route) {
            SplashScreen(
                // Token tersimpan -> langsung ke Beranda (AUTH-11)
                navigateToBeranda = {
                    navController.navigate(DestinasiBeranda.route) {
                        popUpTo(DestinasiSplash.route) { inclusive = true }
                    }
                },
                // Belum login -> ke Login
                navigateToLogin = {
                    navController.navigate(DestinasiLogin.route) {
                        popUpTo(DestinasiSplash.route) { inclusive = true }
                    }
                }
            )
        }

        // ---------- LOGIN ----------
        composable(DestinasiLogin.route) { entry ->
            // Pesan dari halaman lain, contoh "Registrasi berhasil, silakan login".
            // Langsung dihapus supaya tidak tampil dua kali
            val pesanAwal = remember {
                entry.savedStateHandle.remove<String>(KUNCI_PESAN_LOGIN)
            }
            LoginScreen(
                navigateToBeranda = {
                    navController.navigate(DestinasiBeranda.route) {
                        // Hapus Login dari tumpukan, supaya tombol Back tidak kembali ke Login
                        popUpTo(DestinasiLogin.route) { inclusive = true }
                    }
                },
                navigateToRegister = { navController.navigate(DestinasiRegister.route) },
                pesanAwal = pesanAwal
            )
        }

        // ---------- REGISTER ----------
        composable(DestinasiRegister.route) {
            val pesanBerhasil = stringResource(R.string.registrasi_berhasil)
            RegisterScreen(
                navigateToLogin = {
                    // Kembali ke Login dan tampilkan pesan berhasil (SRS 3.1.2)
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set(KUNCI_PESAN_LOGIN, pesanBerhasil)
                    navController.kembaliAman()
                },
                navigateBack = { navController.kembaliAman() }
            )
        }

        // ---------- BERANDA ----------
        composable(DestinasiBeranda.route) {
            BerandaScreen(
                navigateToProfil = { navController.navigate(DestinasiProfil.route) }
            )
        }

        // ---------- PROFIL ----------
        composable(DestinasiProfil.route) {
            ProfilScreen(
                navigateBack = { navController.kembaliAman() },
                // Setelah logout, hapus semua halaman lalu buka Login (AUTH-12)
                navigateToLogin = { navController.keLogin() }
            )
        }
    }
}
