package com.example.musicapp.fake

import com.example.musicapp.domain.repository.SearchHistoryRepository

class FakeSearchHistoryRepository : SearchHistoryRepository {

    private val items = mutableListOf<String>()

    override fun getHistory(): List<String> = items.toList()

    override fun add(query: String) {
        val normalized = query.trim()
        if (normalized.isEmpty()) return
        items.removeAll { it.equals(normalized, ignoreCase = true) }
        items.add(0, normalized)
        while (items.size > 10) items.removeAt(items.lastIndex)
    }

    override fun clear() {
        items.clear()
    }
}
