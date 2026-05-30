package com.example.musicapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.musicapp.presentation.navigation.MusicNavGraph
import com.example.musicapp.presentation.theme.MusicAppTheme
import com.example.musicapp.presentation.theme.ThemeViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val themeViewModel: ThemeViewModel = hiltViewModel()
            val isDark by themeViewModel.isDark.collectAsState()
            MusicAppTheme(darkTheme = isDark) {
                MusicNavGraph(
                    isDarkTheme = isDark,
                    onToggleTheme = { themeViewModel.toggle() }
                )
            }
        }
    }
}
