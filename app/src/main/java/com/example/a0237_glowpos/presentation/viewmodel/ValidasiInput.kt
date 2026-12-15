package com.example.a0237_glowpos.presentation.viewmodel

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