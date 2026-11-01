package com.example.praktika

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.praktika.core.theme.PraktikaTheme
import com.example.praktika.presentation.navigation.PraktikaNavHost

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PraktikaTheme(darkTheme = false) {
                PraktikaNavHost()
            }
        }
    }
}
