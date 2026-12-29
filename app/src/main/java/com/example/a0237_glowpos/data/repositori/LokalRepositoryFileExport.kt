package com.example.a0237_glowpos.data.repositori

import com.example.a0237_glowpos.domain.model.JENIS_HARIAN
import com.example.a0237_glowpos.domain.model.JENIS_BULANAN
import com.example.a0237_glowpos.domain.model.NAMA_FILE_BULANAN
import android.content.Context
import com.example.a0237_glowpos.domain.model.FileExport
import com.example.a0237_glowpos.domain.repositori.RepositoryFileExport
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

// Implementasi RepositoryFileExport di penyimpanan pribadi aplikasi (lapisan data).
// Lokasi: filesDir/export/akun_<id>/ sehingga setiap akun punya folder sendiri (FILE-02)
class LokalRepositoryFileExport(
    private val context: Context
) : RepositoryFileExport {

    // Nama file yang boleh dibuka, supaya tidak bisa keluar dari folder akun
    private val polaNamaFile = Regex("^[A-Za-z0-9_.-]+\\.csv$")

    private fun folderAkun(idPengguna: Int): File =
        File(context.filesDir, "export/akun_$idPengguna").apply { mkdirs() }

    private fun fileAkun(idPengguna: Int, namaFile: String): File {
        if (!polaNamaFile.matches(namaFile) || namaFile.contains("..")) {
            throw Exception("File tidak ditemukan")
        }
        return File(folderAkun(idPengguna), namaFile)
    }

    override suspend fun simpanFileCsv(
        idPengguna: Int,
        namaFile: String,
        baris: List<List<String>>
    ) = withContext(Dispatchers.IO) {
        try {
            // BOM UTF-8 di awal supaya tanda "·" terbaca benar saat dibuka di Excel
            val isi = "\uFEFF" + baris.joinToString("\r\n") { kolom -> kolom.joinToString(",") { keSelCsv(it) } }
            fileAkun(idPengguna, namaFile).writeText(isi, Charsets.UTF_8)
        } catch (e: Exception) {
            throw Exception("Gagal menyimpan file")
        }
    }

    override suspend fun getDaftarFile(idPengguna: Int): List<FileExport> = withContext(Dispatchers.IO) {
        val daftar = folderAkun(idPengguna).listFiles { file -> file.isFile && file.name.endsWith(".csv") }
            ?: emptyArray()
        daftar.map { file ->
            FileExport(
                namaFile = file.name,
                jenis = if (file.name.contains("_${NAMA_FILE_BULANAN}_")) JENIS_BULANAN else JENIS_HARIAN,
                ukuranByte = file.length(),
                disimpanPada = file.lastModified()
            )
        }.sortedByDescending { it.disimpanPada }
    }

    override suspend fun bacaFileCsv(idPengguna: Int, namaFile: String): List<List<String>> =
        withContext(Dispatchers.IO) {
            val file = fileAkun(idPengguna, namaFile)
            if (!file.exists()) throw Exception("File tidak ditemukan")
            val isi = try {
                file.readText(Charsets.UTF_8).removePrefix("\uFEFF")
            } catch (e: Exception) {
                throw Exception("File tidak dapat dibaca")
            }
            bacaBarisCsv(isi)
        }

    override suspend fun hapusFile(idPengguna: Int, namaFile: String) = withContext(Dispatchers.IO) {
        val file = fileAkun(idPengguna, namaFile)
        if (!file.exists() || !file.delete()) throw Exception("File tidak dapat dihapus")
    }

    // Nilai yang berisi koma, tanda kutip, atau baris baru diapit tanda kutip
    private fun keSelCsv(nilai: String): String {
        val perluKutip = nilai.contains(',') || nilai.contains('"') || nilai.contains('\n') || nilai.contains('\r')
        return if (perluKutip) "\"" + nilai.replace("\"", "\"\"") + "\"" else nilai
    }

    // Membaca teks CSV menjadi baris dan kolom, termasuk nilai yang diapit tanda kutip
    private fun bacaBarisCsv(teks: String): List<List<String>> {
        val hasil = mutableListOf<List<String>>()
        var baris = mutableListOf<String>()
        val sel = StringBuilder()
        var dalamKutip = false
        var i = 0
        while (i < teks.length) {
            val c = teks[i]
            when {
                dalamKutip && c == '"' && i + 1 < teks.length && teks[i + 1] == '"' -> {
                    sel.append('"')
                    i++
                }
                c == '"' -> dalamKutip = !dalamKutip
                !dalamKutip && c == ',' -> {
                    baris.add(sel.toString())
                    sel.clear()
                }
                !dalamKutip && (c == '\n' || c == '\r') -> {
                    if (c == '\r' && i + 1 < teks.length && teks[i + 1] == '\n') i++
                    baris.add(sel.toString())
                    sel.clear()
                    hasil.add(baris)
                    baris = mutableListOf()
                }
                else -> sel.append(c)
            }
            i++
        }
        if (sel.isNotEmpty() || baris.isNotEmpty()) {
            baris.add(sel.toString())
            hasil.add(baris)
        }
        return hasil
    }
}
