package com.example.a0237_glowpos.data.remote.dto

import kotlinx.serialization.Serializable

// Format response yang sama untuk semua endpoint (SRS 4.4):
// { "success": true/false, "message": "...", "data": ... }
@Serializable
data class ResponseApi<T>(
    val success: Boolean = false,
    val message: String = "",
    val data: T? = null
)