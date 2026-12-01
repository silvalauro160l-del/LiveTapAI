package com.livetapai.app.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

data class SessionRecord(
    val startedAt: Long,
    val plannedMinutes: Int,
    val elapsedSeconds: Int,
    val actions: Int,
    val completed: Boolean,
)

/** Histórico das últimas sessões (somente local; guarda apenas números e datas). */
class HistoryRepository(context: Context) {
    private val prefs = context.getSharedPreferences("history", Context.MODE_PRIVATE)
    private val _records = MutableStateFlow(load())
    val records: StateFlow<List<SessionRecord>> = _records.asStateFlow()

    private fun load(): List<SessionRecord> = try {
        val arr = JSONArray(prefs.getString("items", "[]"))
        (0 until arr.length()).map {
            val o = arr.getJSONObject(it)
            SessionRecord(o.getLong("s"), o.getInt("p"), o.getInt("e"), o.getInt("a"), o.getBoolean("c"))
        }
    } catch (e: Exception) {
        emptyList()
    }

    private fun save(list: List<SessionRecord>) {
        val arr = JSONArray()
        list.forEach {
            arr.put(JSONObject().put("s", it.startedAt).put("p", it.plannedMinutes)
                .put("e", it.elapsedSeconds).put("a", it.actions).put("c", it.completed))
        }
        prefs.edit().putString("items", arr.toString()).apply()
    }

    fun add(record: SessionRecord) {
        val list = (listOf(record) + _records.value).take(50)
        _records.value = list
        save(list)
    }

    fun clear() {
        _records.value = emptyList()
        save(emptyList())
    }
}
