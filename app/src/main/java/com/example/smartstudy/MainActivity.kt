package com.example.smartstudy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.smartstudy.navigation.SmartStudyApp
import com.example.smartstudy.ui.theme.SmartStudyTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            SmartStudyTheme {
                SmartStudyApp()
            }
        }
    }
}