package com.algovision.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.algovision.app.presentation.navigation.AlgoVisionApp
import com.algovision.app.presentation.theme.AlgoVisionTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AlgoVisionTheme {
                AlgoVisionApp()
            }
        }
    }
}
