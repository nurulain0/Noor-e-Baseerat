package com.noorebaseerat.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.*
import androidx.compose.ui.graphics.Color
import com.noorebaseerat.zainab.ZainabScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = Color(0xFF126B68), secondary = Color(0xFF355C70), background = Color(0xFFF5F8F8), surface = Color(0xFFFFFFFF), onSurface = Color(0xFF142D3B))) {
                ZainabScreen()
            }
        }
    }
}
