package com.example.a0237_glowpos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.a0237_glowpos.presentation.theme._0237_GlowPOSTheme
import com.example.a0237_glowpos.presentation.uicontroller.GlowPOSApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            _0237_GlowPOSTheme {
                GlowPOSApp()
            }
        }
    }
}