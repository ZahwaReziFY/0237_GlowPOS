package com.example.a0237_glowpos.domain.model

// Data owner yang sedang login, ditampilkan di halaman Profil (AUTH-13)
data class Pengguna(
    val id: Int,
    val namaOwner: String,
    val namaToko: String,
    val email: String
)