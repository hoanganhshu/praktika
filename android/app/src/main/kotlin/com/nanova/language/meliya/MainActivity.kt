package com.nanova.language.meliya

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.nanova.language.meliya.core.theme.PraktikaColors
import com.nanova.language.meliya.core.theme.PraktikaTheme
import com.nanova.language.meliya.presentation.navigation.PraktikaNavHost
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PraktikaTheme(darkTheme = true) {
                Box(Modifier.fillMaxSize().background(PraktikaColors.DarkBackground)) {
                    PraktikaNavHost()
                }
            }
        }
    }
}
