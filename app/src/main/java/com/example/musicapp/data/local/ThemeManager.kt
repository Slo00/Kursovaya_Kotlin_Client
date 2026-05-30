package com.example.musicapp.data.local

import android.content.Context
import android.content.SharedPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Хранит и отдаёт выбранную тему (тёмная / светлая) с сохранением между запусками.
 */
@Singleton
class ThemeManager @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("music_app_prefs", Context.MODE_PRIVATE)

    private val _isDark = MutableStateFlow(prefs.getBoolean(KEY, true))
    val isDark: StateFlow<Boolean> = _isDark.asStateFlow()

    fun setDark(value: Boolean) {
        prefs.edit().putBoolean(KEY, value).apply()
        _isDark.value = value
    }

    fun toggle() = setDark(!_isDark.value)

    private companion object {
        const val KEY = "dark_theme"
    }
}
