package com.example.musicapp.presentation.theme

import androidx.lifecycle.ViewModel
import com.example.musicapp.data.local.ThemeManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class ThemeViewModel @Inject constructor(
    private val themeManager: ThemeManager
) : ViewModel() {

    val isDark: StateFlow<Boolean> = themeManager.isDark

    fun toggle() = themeManager.toggle()
}
