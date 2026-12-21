package com.example.smartstudy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color
import com.example.smartstudy.navigation.SmartStudyApp

private val SmartStudyColors = darkColorScheme(
    primary = Color(0xFF818CF8),
    onPrimary = Color(0xFF101216),
    background = Color(0xFF101216),
    surface = Color(0xFF1C2027),
    onBackground = Color(0xFFF4F4F5),
    onSurface = Color(0xFFF4F4F5),
    onSurfaceVariant = Color(0xFFA1A1AA)
)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme(
                colorScheme = SmartStudyColors
            ) {
                SmartStudyApp()
            }
        }
    }
}