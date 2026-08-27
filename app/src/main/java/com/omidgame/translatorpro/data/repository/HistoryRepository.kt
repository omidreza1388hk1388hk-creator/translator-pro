package com.omidgame.translatorpro.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.omidgame.translatorpro.data.model.HistoryItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * تاریخچه و علاقه‌مندی‌ها را در یک SharedPreferences عادی (غیرخصوصی) ذخیره می‌کند —
 * این داده متعلق به بخش عمومیِ مترجم است، نه بخش خصوصی، پس نیازی به رمزنگاری اضافه ندارد.
 * برای دیتاست بزرگ‌تر می‌توانید به Room مهاجرت کنید.
 */
class HistoryRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("translation_history", Context.MODE_PRIVATE)

    private val _items = MutableStateFlow(loadFromDisk())
    val items: StateFlow<List<HistoryItem>> = _items.asStateFlow()

    fun add(item: HistoryItem) {
        val updated = listOf(item) + _items.value
        _items.value = updated.take(500)
        persist()
    }

    fun toggleFavorite(id: String) {
        _items.value = _items.value.map {
            if (it.id == id) it.copy(isFavorite = !it.isFavorite) else it
        }
        persist()
    }

    fun clearHistory() {
        _items.value = _items.value.filter { it.isFavorite }
        persist()
    }

    private fun persist() {
        val arr = JSONArray()
        _items.value.forEach { item ->
            arr.put(JSONObject().apply {
                put("id", item.id)
                put("original", item.originalText)
                put("translated", item.translatedText)
                put("source", item.sourceLang)
                put("target", item.targetLang)
                put("timestamp", item.timestamp)
                put("favorite", item.isFavorite)
            })
        }
        prefs.edit().putString("items", arr.toString()).apply()
    }

    private fun loadFromDisk(): List<HistoryItem> {
        val raw = prefs.getString("items", null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                HistoryItem(
                    id = o.getString("id"),
                    originalText = o.getString("original"),
                    translatedText = o.getString("translated"),
                    sourceLang = o.getString("source"),
                    targetLang = o.getString("target"),
                    timestamp = o.getLong("timestamp"),
                    isFavorite = o.optBoolean("favorite", false)
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    companion object {
        fun newId(): String = UUID.randomUUID().toString()
    }
}
