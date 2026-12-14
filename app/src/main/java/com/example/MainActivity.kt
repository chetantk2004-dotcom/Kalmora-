package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.KalamoraViewModel
import com.example.ui.navigation.KalamoraApp
import com.example.ui.theme.KalamoraTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: KalamoraViewModel = viewModel(
                factory = KalamoraViewModel.Factory(applicationContext)
            )
            val preferences by viewModel.userPreferences.collectAsStateWithLifecycle()

            KalamoraTheme(
                darkTheme = preferences.isDarkTheme,
                textScale = preferences.textSizeOption.scale
            ) {
                KalamoraApp(viewModel = viewModel)
            }
        }
    }
}
