package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.PremiumGradientBackground
import com.example.ui.screens.MainContainer
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MainViewModel = viewModel()
            
            // Dynamic Theme selection mapping
            val themeOverride by viewModel.isDarkThemeForce.collectAsState()
            val isDark = themeOverride ?: isSystemInDarkTheme()

            MyApplicationTheme(darkTheme = isDark) {
                var showSplash by remember { mutableStateOf(true) }

                PremiumGradientBackground(isDark = isDark, modifier = Modifier.fillMaxSize()) {
                    if (showSplash) {
                        SplashScreen(onSplashComplete = { showSplash = false })
                    } else {
                        MainContainer(viewModel = viewModel, isDark = isDark)
                    }
                }
            }
        }
    }
}
