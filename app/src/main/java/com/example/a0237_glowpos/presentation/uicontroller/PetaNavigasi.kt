package com.example.a0237_glowpos.presentation.uicontroller

import androidx.lifecycle.Lifecycle
import com.example.a0237_glowpos.presentation.view.tweenKeluar
import com.example.a0237_glowpos.presentation.view.daftarMenuUtama
import com.example.a0237_glowpos.presentation.view.DURASI_SINGKAT
import com.example.a0237_glowpos.presentation.view.DURASI_PANJANG
import com.example.a0237_glowpos.presentation.view.DURASI_NORMAL
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.fadeOut
import androidx.compose.animation.fadeIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.a0237_glowpos.R
import com.example.a0237_glowpos.data.repositori.AplikasiGlowPOS
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiBeranda
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiDetailLaporan
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiDetailNota
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiDetailProduk
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiFileExport
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiFormKategori
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiFormLaporan
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiFormProduk
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiKasir
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiKategori
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiLaporan
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiLogin
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiNavigasi
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiNota
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiPembayaran
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiPenampilFile
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiProduk
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiProfil
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiRegister
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiSplash
import com.example.a0237_glowpos.presentation.view.BerandaScreen
import com.example.a0237_glowpos.presentation.view.DetailLaporanScreen
import com.example.a0237_glowpos.presentation.view.DetailNotaScreen
import com.example.a0237_glowpos.presentation.view.DetailProdukScreen
import com.example.a0237_glowpos.presentation.view.FileExportScreen
import com.example.a0237_glowpos.presentation.view.FormKategoriScreen
import com.example.a0237_glowpos.presentation.view.FormLaporanScreen
import com.example.a0237_glowpos.presentation.view.FormProdukScreen
import com.example.a0237_glowpos.presentation.view.KasirScreen
import com.example.a0237_glowpos.presentation.view.KategoriScreen
import com.example.a0237_glowpos.presentation.view.LaporanScreen
import com.example.a0237_glowpos.presentation.view.LoginScreen
import com.example.a0237_glowpos.presentation.view.NotaScreen
import com.example.a0237_glowpos.presentation.view.PembayaranScreen
import com.example.a0237_glowpos.presentation.view.PenampilFileScreen
import com.example.a0237_glowpos.presentation.view.ProdukScreen
import com.example.a0237_glowpos.presentation.view.ProfilScreen
import com.example.a0237_glowpos.presentation.view.RegisterScreen
import com.example.a0237_glowpos.presentation.view.SplashScreen

// Kunci untuk mengirim pesan snackbar ke halaman Login
private const val KUNCI_PESAN_LOGIN = "pesan_login"

// Kunci untuk mengirim pesan snackbar ke halaman sebelumnya,
// contoh "Kategori berhasil ditambahkan"
private const val KUNCI_PESAN = "pesan"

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

// Kembali satu layar, tapi tidak pernah mengosongkan tumpukan layar.
// Ketukan kedua saat halaman masih berpindah diabaikan, supaya tidak mundur dua kali
private fun NavHostController.kembaliAman() {
    val halamanAktif = currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED
    if (halamanAktif && previousBackStackEntry != null) popBackStack()
}

// Kembali satu layar sambil membawa pesan snackbar untuk halaman sebelumnya
private fun NavHostController.kembaliDenganPesan(pesan: String) {
    previousBackStackEntry?.savedStateHandle?.set(KUNCI_PESAN, pesan)
    kembaliAman()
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

// Pindah antarmenu bottom navigation bar (UMUM-01). Beranda selalu menjadi
// halaman paling bawah, jadi tombol Back dari menu lain kembali ke Beranda
private fun NavHostController.keMenuUtama(menu: DestinasiNavigasi) {
    navigate(menu.route) {
        popUpTo(DestinasiBeranda.route) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

// true jika berpindah dari satu menu bottom navigation ke menu lain
private fun antarMenuUtama(dari: String?, ke: String?): Boolean {
    val ruteMenu = daftarMenuUtama.map { it.route }
    return dari in ruteMenu && ke in ruteMenu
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
        modifier = modifier,
        // Halaman baru memudar masuk dan bergeser sedikit dari kanan, 300 ms ease-out.
        // Antarmenu bottom navigation cukup memudar
        enterTransition = {
            if (antarMenuUtama(initialState.destination.route, targetState.destination.route)) {
                fadeIn(tweenKeluar(DURASI_NORMAL))
            } else {
                fadeIn(tweenKeluar(DURASI_PANJANG)) +
                    slideInHorizontally(tweenKeluar(DURASI_PANJANG)) { lebar -> lebar / 10 }
            }
        },
        // Antarmenu bottom navigation: halaman lama tetap terlihat sampai halaman baru
        // selesai memudar masuk, supaya bottom bar tidak ikut berkedip
        exitTransition = {
            if (antarMenuUtama(initialState.destination.route, targetState.destination.route)) {
                // Baru hilang setelah halaman baru selesai muncul (250 ms)
                fadeOut(tweenKeluar(durasi = 1, jeda = DURASI_NORMAL))
            } else {
                fadeOut(tweenKeluar(DURASI_SINGKAT))
            }
        },
        popEnterTransition = { fadeIn(tweenKeluar(DURASI_PANJANG)) },
        popExitTransition = {
            fadeOut(tweenKeluar(DURASI_SINGKAT)) +
                slideOutHorizontally(tweenKeluar(DURASI_SINGKAT)) { lebar -> lebar / 10 }
        }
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
                navigateToProfil = { navController.navigate(DestinasiProfil.route) },
                // Tombol pintas "Kasir" (DSB-03)
                navigateToKasir = { navController.keMenuUtama(DestinasiKasir) },
                navigateToMenu = { navController.keMenuUtama(it) }
            )
        }

        // ---------- KASIR DAN PEMBAYARAN ----------
        composable(DestinasiKasir.route) {
            KasirScreen(
                navigateToPembayaran = { navController.navigate(DestinasiPembayaran.route) },
                navigateToMenu = { navController.keMenuUtama(it) }
            )
        }

        composable(DestinasiPembayaran.route) {
            val pesanBerhasil = stringResource(R.string.pembayaran_berhasil)
            PembayaranScreen(
                navigateBack = { navController.kembaliAman() },
                // KSR-10: setelah checkout berhasil, nota ditampilkan.
                // Halaman Pembayaran ditutup, jadi tombol kembali dari nota menuju Kasir
                navigateToNota = { idNota ->
                    navController.navigate("${DestinasiDetailNota.route}/$idNota") {
                        popUpTo(DestinasiKasir.route)
                    }
                    navController.currentBackStackEntry?.savedStateHandle?.set(KUNCI_PESAN, pesanBerhasil)
                }
            )
        }

        // ---------- NOTA ----------
        composable(DestinasiNota.route) { entry ->
            val pesanAwal = remember { entry.savedStateHandle.remove<String>(KUNCI_PESAN) }
            NotaScreen(
                navigateToItemDetail = { navController.navigate("${DestinasiDetailNota.route}/$it") },
                navigateToMenu = { navController.keMenuUtama(it) },
                pesanAwal = pesanAwal
            )
        }

        composable(
            DestinasiDetailNota.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetailNota.itemIdArg) { type = NavType.StringType })
        ) { entry ->
            val pesanAwal = remember { entry.savedStateHandle.remove<String>(KUNCI_PESAN) }
            DetailNotaScreen(
                navigateBack = { navController.kembaliAman() },
                navigateBackDenganPesan = { navController.kembaliDenganPesan(it) },
                pesanAwal = pesanAwal
            )
        }

        // ---------- LAPORAN ----------
        composable(DestinasiLaporan.route) { entry ->
            val pesanAwal = remember { entry.savedStateHandle.remove<String>(KUNCI_PESAN) }
            LaporanScreen(
                navigateToItemEntry = { navController.navigate(DestinasiFormLaporan.route) },
                navigateToItemDetail = { navController.navigate("${DestinasiDetailLaporan.route}/$it") },
                // Tautan ke halaman File Export (SRS Tabel 3 no. 14)
                navigateToFileExport = { navController.navigate(DestinasiFileExport.route) },
                navigateToMenu = { navController.keMenuUtama(it) },
                pesanAwal = pesanAwal
            )
        }

        composable(
            DestinasiDetailLaporan.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetailLaporan.itemIdArg) { type = NavType.StringType })
        ) { entry ->
            val pesanAwal = remember { entry.savedStateHandle.remove<String>(KUNCI_PESAN) }
            DetailLaporanScreen(
                navigateBack = { navController.kembaliAman() },
                navigateToEditItem = { navController.navigate("${DestinasiFormLaporan.route}/$it") },
                navigateBackDenganPesan = { navController.kembaliDenganPesan(it) },
                pesanAwal = pesanAwal
            )
        }

        // Form Laporan untuk membuat laporan baru (tanpa id)
        composable(DestinasiFormLaporan.route) {
            FormLaporanScreen(
                navigateBack = { navController.kembaliAman() },
                navigateBackDenganPesan = { navController.kembaliDenganPesan(it) }
            )
        }

        // Form Laporan untuk mengubah judul (dengan id)
        composable(
            DestinasiFormLaporan.routeWithArgs,
            arguments = listOf(navArgument(DestinasiFormLaporan.itemIdArg) { type = NavType.StringType })
        ) {
            FormLaporanScreen(
                navigateBack = { navController.kembaliAman() },
                navigateBackDenganPesan = { navController.kembaliDenganPesan(it) }
            )
        }

        // ---------- FILE EXPORT DAN PENAMPIL FILE ----------
        composable(DestinasiFileExport.route) {
            FileExportScreen(
                navigateBack = { navController.kembaliAman() },
                navigateToPenampilFile = { navController.navigate("${DestinasiPenampilFile.route}/$it") }
            )
        }

        composable(
            DestinasiPenampilFile.routeWithArgs,
            arguments = listOf(navArgument(DestinasiPenampilFile.itemIdArg) { type = NavType.StringType })
        ) {
            PenampilFileScreen(navigateBack = { navController.kembaliAman() })
        }

        // ---------- PRODUK ----------
        composable(DestinasiProduk.route) { entry ->
            val pesanAwal = remember { entry.savedStateHandle.remove<String>(KUNCI_PESAN) }
            ProdukScreen(
                navigateToItemEntry = { navController.navigate(DestinasiFormProduk.route) },
                navigateToItemDetail = { navController.navigate("${DestinasiDetailProduk.route}/$it") },
                // Tautan ke Daftar Kategori (SRS Tabel 3 no. 7)
                navigateToKategori = { navController.navigate(DestinasiKategori.route) },
                navigateToMenu = { navController.keMenuUtama(it) },
                pesanAwal = pesanAwal
            )
        }

        composable(
            DestinasiDetailProduk.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetailProduk.itemIdArg) { type = NavType.StringType })
        ) { entry ->
            val pesanAwal = remember { entry.savedStateHandle.remove<String>(KUNCI_PESAN) }
            DetailProdukScreen(
                navigateBack = { navController.kembaliAman() },
                navigateToEditItem = { navController.navigate("${DestinasiFormProduk.route}/$it") },
                navigateBackDenganPesan = { navController.kembaliDenganPesan(it) },
                pesanAwal = pesanAwal
            )
        }

        // Form Produk untuk tambah (tanpa id)
        composable(DestinasiFormProduk.route) {
            FormProdukScreen(
                navigateBack = { navController.kembaliAman() },
                navigateBackDenganPesan = { navController.kembaliDenganPesan(it) },
                navigateToKategori = { navController.navigate(DestinasiKategori.route) }
            )
        }

        // Form Produk untuk edit (dengan id)
        composable(
            DestinasiFormProduk.routeWithArgs,
            arguments = listOf(navArgument(DestinasiFormProduk.itemIdArg) { type = NavType.StringType })
        ) {
            FormProdukScreen(
                navigateBack = { navController.kembaliAman() },
                navigateBackDenganPesan = { navController.kembaliDenganPesan(it) },
                navigateToKategori = { navController.navigate(DestinasiKategori.route) }
            )
        }

        // ---------- KATEGORI ----------
        composable(DestinasiKategori.route) { entry ->
            val pesanAwal = remember { entry.savedStateHandle.remove<String>(KUNCI_PESAN) }
            KategoriScreen(
                navigateBack = { navController.kembaliAman() },
                navigateToItemEntry = { navController.navigate(DestinasiFormKategori.route) },
                navigateToItemUpdate = { navController.navigate("${DestinasiFormKategori.route}/$it") },
                pesanAwal = pesanAwal
            )
        }

        // Form Kategori untuk tambah (tanpa id)
        composable(DestinasiFormKategori.route) {
            FormKategoriScreen(
                navigateBack = { navController.kembaliAman() },
                navigateBackDenganPesan = { navController.kembaliDenganPesan(it) }
            )
        }

        // Form Kategori untuk edit (dengan id)
        composable(
            DestinasiFormKategori.routeWithArgs,
            arguments = listOf(navArgument(DestinasiFormKategori.itemIdArg) { type = NavType.StringType })
        ) {
            FormKategoriScreen(
                navigateBack = { navController.kembaliAman() },
                navigateBackDenganPesan = { navController.kembaliDenganPesan(it) }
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
