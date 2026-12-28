package com.example.a0237_glowpos.domain.repositori

import com.example.a0237_glowpos.domain.model.FileExport

// Kontrak file lokal di lapisan domain (Clean Architecture).
// Setiap akun punya folder sendiri, ditentukan oleh idPengguna (FILE-02, FILE-03)
interface RepositoryFileExport {

    // FILE-01, FILE-02: simpan baris-baris CSV ke file
    suspend fun simpanFileCsv(idPengguna: Int, namaFile: String, baris: List<List<String>>)

    // FILE-03: daftar file milik akun, terbaru di atas
    suspend fun getDaftarFile(idPengguna: Int): List<FileExport>

    // FILE-04: buka dan baca file, hasilnya baris-baris tabel
    suspend fun bacaFileCsv(idPengguna: Int, namaFile: String): List<List<String>>

    // FILE-05: hapus file
    suspend fun hapusFile(idPengguna: Int, namaFile: String)
}
