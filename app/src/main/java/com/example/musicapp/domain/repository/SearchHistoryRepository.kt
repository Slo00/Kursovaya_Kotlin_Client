package com.example.musicapp.domain.repository

/**
 * Локальное хранилище истории поисковых запросов.
 * Элементы хранятся в порядке добавления (новые — первыми), не более 10 штук.
 */
interface SearchHistoryRepository {
    fun getHistory(): List<String>
    fun add(query: String)
    fun clear()
}
