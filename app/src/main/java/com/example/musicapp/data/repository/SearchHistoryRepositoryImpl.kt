package com.example.musicapp.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.musicapp.domain.repository.SearchHistoryRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SearchHistoryRepositoryImpl @Inject constructor(
    @ApplicationContext context: Context
) : SearchHistoryRepository {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("music_app_prefs", Context.MODE_PRIVATE)

    override fun getHistory(): List<String> =
        prefs.getString(KEY, null)
            ?.split(SEPARATOR)
            ?.filter { it.isNotBlank() }
            ?: emptyList()

    override fun add(query: String) {
        val normalized = query.trim()
        if (normalized.isEmpty()) return
        val updated = getHistory().toMutableList().apply {
            removeAll { it.equals(normalized, ignoreCase = true) }
            add(0, normalized)
        }.take(MAX_ITEMS)
        prefs.edit().putString(KEY, updated.joinToString(SEPARATOR)).apply()
    }

    override fun clear() {
        prefs.edit().remove(KEY).apply()
    }

    private companion object {
        const val KEY = "search_history"
        const val SEPARATOR = ""
        const val MAX_ITEMS = 10
    }
}
