package com.example.a0237_glowpos.presentation.viewmodel

import com.example.a0237_glowpos.domain.model.InputProduk
import com.example.a0237_glowpos.domain.model.Kategori
import com.example.a0237_glowpos.domain.model.Produk

// ===================== STATE FORM LOGIN =====================

// Isi kolom form Login
data class DetailLogin(
    val email: String = "",
    val password: String = ""
)

data class UIStateLogin(
    val detailLogin: DetailLogin = DetailLogin(),
    val isEntryValid: Boolean = false
)

// Tombol "Masuk" aktif jika email dan password sudah diisi (UMUM-05).
// Benar atau tidaknya email dan password dicek oleh server (AUTH-07)
fun DetailLogin.toUIStateLogin(): UIStateLogin {
    return UIStateLogin(
        detailLogin = this,
        isEntryValid = email.isNotBlank() && password.isNotEmpty()
    )
}

// ===================== STATE FORM REGISTER =====================

// Isi kolom form Register (AUTH-01)
data class DetailRegister(
    val namaOwner: String = "",
    val namaToko: String = "",
    val email: String = "",
    val password: String = "",
    val konfirmasiPassword: String = ""
)

// Pesan error di bawah setiap kolom (UMUM-05)
data class ErrorRegister(
    val namaOwner: String? = null,
    val namaToko: String? = null,
    val email: String? = null,
    val password: String? = null,
    val konfirmasiPassword: String? = null
) {
    val adaError: Boolean
        get() = listOf(namaOwner, namaToko, email, password, konfirmasiPassword).any { it != null }
}

data class UIStateRegister(
    val detailRegister: DetailRegister = DetailRegister(),
    val errorRegister: ErrorRegister = ErrorRegister(),
    val isEntryValid: Boolean = false
)

// Aturan sama dengan validasi di backend (SEC-05)
private val REGEX_NAMA_OWNER = Regex("^[A-Za-z .']+$")       // huruf, spasi, apostrof, titik
private val REGEX_NAMA_TOKO = Regex("^[A-Za-z0-9 &.'-]+$")   // huruf, angka, spasi, & . ' -
private val REGEX_EMAIL = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$") // nama@domain.com

private fun Char.adalahHuruf() = this in 'A'..'Z' || this in 'a'..'z'

// Pesan error hanya muncul setelah kolom mulai diisi
fun DetailRegister.toUIStateRegister(): UIStateRegister {
    val owner = namaOwner.trim()
    val toko = namaToko.trim()
    val mail = email.trim()

    val error = ErrorRegister(
        // AUTH-02
        namaOwner = when {
            owner.isEmpty() -> null
            !REGEX_NAMA_OWNER.matches(owner) -> "Nama hanya boleh berisi huruf"
            owner.length !in 3..100 -> "Nama owner harus 3–100 karakter"
            else -> null
        },
        // AUTH-03
        namaToko = when {
            toko.isEmpty() -> null
            toko.length !in 3..100 -> "Nama toko harus 3–100 karakter"
            !REGEX_NAMA_TOKO.matches(toko) ->
                "Nama toko hanya boleh berisi huruf, angka, spasi, dan simbol & . ' -"
            else -> null
        },
        // AUTH-04 ("Email sudah terdaftar" dicek oleh server)
        email = when {
            mail.isEmpty() -> null
            mail.length > 150 || !REGEX_EMAIL.matches(mail) -> "Format email tidak valid"
            else -> null
        },
        // AUTH-05
        password = when {
            password.isEmpty() -> null
            password.length < 8 || password.none { it.adalahHuruf() } || password.none { it.isDigit() } ->
                "Password minimal 8 karakter dan berisi huruf serta angka"
            else -> null
        },
        konfirmasiPassword = if (konfirmasiPassword.isNotEmpty() && konfirmasiPassword != password) {
            "Konfirmasi password tidak sama"
        } else null
    )

    return UIStateRegister(
        detailRegister = this,
        errorRegister = error,
        // Tombol "Daftar" aktif jika semua kolom terisi dan tidak ada error (AUTH-01, UMUM-05)
        isEntryValid = owner.isNotEmpty() && toko.isNotEmpty() && mail.isNotEmpty() &&
                password.isNotEmpty() && konfirmasiPassword.isNotEmpty() && !error.adaError
    )
}

// ===================== STATE FORM KATEGORI =====================

// Isi kolom Form Kategori (KAT-01, KAT-03)
data class DetailKategori(
    val namaKategori: String = "",
    val deskripsi: String = ""
)

// Pesan error di bawah setiap kolom (UMUM-05)
data class ErrorKategori(
    val namaKategori: String? = null,
    val deskripsi: String? = null
)

data class UIStateKategori(
    val detailKategori: DetailKategori = DetailKategori(),
    val errorKategori: ErrorKategori = ErrorKategori(),
    val isEntryValid: Boolean = false
)

// KAT-01: nama wajib, maksimal 50 karakter; deskripsi opsional, maksimal 255 karakter.
// "Kategori sudah ada" dicek oleh server
fun DetailKategori.toUIStateKategori(): UIStateKategori {
    val nama = namaKategori.trim()
    val error = ErrorKategori(
        namaKategori = if (nama.length > 50) "Nama kategori maksimal 50 karakter" else null,
        deskripsi = if (deskripsi.trim().length > 255) "Deskripsi maksimal 255 karakter" else null
    )
    return UIStateKategori(
        detailKategori = this,
        errorKategori = error,
        // Tombol "Simpan" aktif jika nama terisi dan tidak ada error
        isEntryValid = nama.isNotEmpty() && error.namaKategori == null && error.deskripsi == null
    )
}

fun Kategori.toDetailKategori(): DetailKategori = DetailKategori(
    namaKategori = namaKategori,
    deskripsi = deskripsi ?: ""
)

// ===================== STATE FORM PRODUK =====================

// Isi kolom Form Produk (PRD-01). Harga dan stok disimpan sebagai teks
// karena diketik di kolom isian
data class DetailProduk(
    val namaProduk: String = "",
    val merek: String = "",
    val kategoriId: Int? = null,
    val ukuran: String = "",
    val hargaModal: String = "",
    val hargaJual: String = "",
    val stok: String = ""
)

// Pesan error di bawah setiap kolom (UMUM-05)
data class ErrorProduk(
    val namaProduk: String? = null,
    val merek: String? = null,
    val ukuran: String? = null,
    val hargaModal: String? = null,
    val hargaJual: String? = null,
    val stok: String? = null
) {
    val adaError: Boolean
        get() = listOf(namaProduk, merek, ukuran, hargaModal, hargaJual, stok).any { it != null }
}

data class UIStateProduk(
    val detailProduk: DetailProduk = DetailProduk(),
    val errorProduk: ErrorProduk = ErrorProduk(),
    val isEntryValid: Boolean = false
)

// Aturan sama dengan PRD-01 dan validasi di backend
fun DetailProduk.toUIStateProduk(): UIStateProduk {
    val nama = namaProduk.trim()
    val mrk = merek.trim()
    val modal = hargaModal.toIntOrNull()
    val jual = hargaJual.toIntOrNull()
    val jumlahStok = stok.toIntOrNull()

    val error = ErrorProduk(
        namaProduk = if (nama.length > 100) "Nama produk maksimal 100 karakter" else null,
        merek = if (mrk.length > 50) "Merek maksimal 50 karakter" else null,
        ukuran = if (ukuran.trim().length > 20) "Ukuran maksimal 20 karakter" else null,
        hargaModal = when {
            hargaModal.isEmpty() -> null
            modal == null || modal < 1 -> "Harga modal harus bilangan bulat lebih dari 0"
            else -> null
        },
        hargaJual = when {
            hargaJual.isEmpty() -> null
            jual == null -> "Harga jual harus bilangan bulat"
            modal != null && jual < modal -> "Harga jual tidak boleh lebih kecil dari harga modal"
            else -> null
        },
        stok = if (stok.isNotEmpty() && jumlahStok == null) "Stok harus bilangan bulat 0 atau lebih" else null
    )

    return UIStateProduk(
        detailProduk = this,
        errorProduk = error,
        // Tombol "Simpan" aktif jika semua kolom wajib terisi dan tidak ada error (UMUM-05)
        isEntryValid = nama.isNotEmpty() && mrk.isNotEmpty() && kategoriId != null &&
                modal != null && jual != null && jumlahStok != null && !error.adaError
    )
}

fun Produk.toDetailProduk(): DetailProduk = DetailProduk(
    namaProduk = namaProduk,
    merek = merek,
    kategoriId = kategoriId,
    ukuran = ukuran ?: "",
    hargaModal = hargaModal.toString(),
    hargaJual = hargaJual.toString(),
    stok = stok.toString()
)

// Dipanggil setelah form valid, jadi angka dan kategori pasti terisi
fun DetailProduk.toInputProduk(): InputProduk = InputProduk(
    namaProduk = namaProduk.trim(),
    merek = merek.trim(),
    kategoriId = kategoriId ?: 0,
    ukuran = ukuran.trim().ifBlank { null },
    hargaModal = hargaModal.toIntOrNull() ?: 0,
    hargaJual = hargaJual.toIntOrNull() ?: 0,
    stok = stok.toIntOrNull() ?: 0
)

// ===================== STATE PEMBAYARAN =====================

// Metode pembayaran yang dikirim ke server (KSR-06)
const val METODE_TUNAI = "CASH"
const val METODE_QRIS = "QRIS"

// Isian halaman Pembayaran. Uang diterima disimpan sebagai teks karena diketik
data class DetailPembayaran(
    val metodePembayaran: String? = null,
    val uangDiterima: String = ""
)

data class UIStatePembayaran(
    val detailPembayaran: DetailPembayaran = DetailPembayaran(),
    val errorUangDiterima: String? = null,
    val kembalian: Int = 0,
    val isEntryValid: Boolean = false
)

// KSR-07: Tunai -> uang diterima wajib dan >= total, kembalian dihitung otomatis.
// QRIS -> uang diterima sama dengan total dan kembalian 0
fun DetailPembayaran.toUIStatePembayaran(total: Int): UIStatePembayaran {
    val uang = uangDiterima.toIntOrNull()
    val tunai = metodePembayaran == METODE_TUNAI

    val error = if (tunai && uangDiterima.isNotEmpty() && (uang == null || uang < total)) {
        "Uang diterima kurang dari total"
    } else null

    return UIStatePembayaran(
        detailPembayaran = this,
        errorUangDiterima = error,
        kembalian = if (tunai && uang != null && uang >= total) uang - total else 0,
        // Metode wajib dipilih (KSR-06)
        isEntryValid = when (metodePembayaran) {
            METODE_QRIS -> true
            METODE_TUNAI -> uang != null && uang >= total
            else -> false
        }
    )
}

// ===================== ALASAN BATAL NOTA =====================

// NOTA-04: alasan pembatalan wajib diisi, 5–255 karakter
fun validasiAlasanBatal(alasan: String): String? {
    val teks = alasan.trim()
    return when {
        teks.isEmpty() -> null
        teks.length < 5 -> "Alasan pembatalan wajib diisi, minimal 5 karakter"
        teks.length > 255 -> "Alasan pembatalan maksimal 255 karakter"
        else -> null
    }
}

// ===================== FORM LAPORAN =====================

// Jenis laporan yang dikirim ke server (LAP-01)
const val JENIS_HARIAN = "HARIAN"
const val JENIS_BULANAN = "BULANAN"

// LAP-05: judul wajib, maksimal 100 karakter
fun validasiJudulLaporan(judul: String): String? {
    val teks = judul.trim()
    return when {
        teks.isEmpty() -> "Judul laporan wajib diisi"
        teks.length > 100 -> "Judul laporan maksimal 100 karakter"
        else -> null
    }
}
