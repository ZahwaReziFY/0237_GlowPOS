package com.example.a0237_glowpos.presentation.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.a0237_glowpos.data.repositori.AplikasiGlowPOS

// Mengambil AplikasiGlowPOS supaya ViewModel bisa memakai container
fun CreationExtras.aplikasiGlowPOS(): AplikasiGlowPOS =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as AplikasiGlowPOS)

// Pabrik semua ViewModel GlowPOS (pola sama dengan praktikum)
object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer {
            SplashViewModel(aplikasiGlowPOS().container.repositoryAuth)
        }
        initializer {
            LoginViewModel(aplikasiGlowPOS().container.repositoryAuth)
        }
        initializer {
            RegisterViewModel(aplikasiGlowPOS().container.repositoryAuth)
        }
        initializer {
            ProfilViewModel(aplikasiGlowPOS().container.repositoryAuth)
        }
        initializer {
            BerandaViewModel(aplikasiGlowPOS().container.repositoryDashboard)
        }
        initializer {
            KategoriViewModel(aplikasiGlowPOS().container.repositoryKategori)
        }
        initializer {
            FormKategoriViewModel(
                this.createSavedStateHandle(),
                aplikasiGlowPOS().container.repositoryKategori
            )
        }
        initializer {
            ProdukViewModel(
                aplikasiGlowPOS().container.repositoryProduk,
                aplikasiGlowPOS().container.repositoryKategori
            )
        }
        initializer {
            DetailProdukViewModel(
                this.createSavedStateHandle(),
                aplikasiGlowPOS().container.repositoryProduk
            )
        }
        initializer {
            FormProdukViewModel(
                this.createSavedStateHandle(),
                aplikasiGlowPOS().container.repositoryProduk,
                aplikasiGlowPOS().container.repositoryKategori
            )
        }
        initializer {
            KasirViewModel(
                aplikasiGlowPOS().container.repositoryProduk,
                aplikasiGlowPOS().container.repositoryKategori,
                aplikasiGlowPOS().container.repositoryKeranjang
            )
        }
        initializer {
            PembayaranViewModel(aplikasiGlowPOS().container.repositoryKeranjang)
        }
        initializer {
            NotaViewModel(aplikasiGlowPOS().container.repositoryNota)
        }
        initializer {
            DetailNotaViewModel(
                this.createSavedStateHandle(),
                aplikasiGlowPOS().container.repositoryNota
            )
        }
        initializer {
            LaporanViewModel(aplikasiGlowPOS().container.repositoryLaporan)
        }
        initializer {
            FormLaporanViewModel(
                this.createSavedStateHandle(),
                aplikasiGlowPOS().container.repositoryLaporan
            )
        }
        initializer {
            DetailLaporanViewModel(
                this.createSavedStateHandle(),
                aplikasiGlowPOS().container.repositoryLaporan,
                aplikasiGlowPOS().container.repositoryAuth,
                aplikasiGlowPOS().container.repositoryFileExport
            )
        }
        initializer {
            FileExportViewModel(
                aplikasiGlowPOS().container.repositoryAuth,
                aplikasiGlowPOS().container.repositoryFileExport
            )
        }
        initializer {
            PenampilFileViewModel(
                this.createSavedStateHandle(),
                aplikasiGlowPOS().container.repositoryAuth,
                aplikasiGlowPOS().container.repositoryFileExport
            )
        }
    }
}
