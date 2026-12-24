package com.example.lunar

import org.json.JSONArray
import org.json.JSONObject

data class CustomEvent(
    val id: String,
    val name: String,
    val day: Int,
    val month: Int,
    val isLunar: Boolean,
    val note: String = "",
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("name", name)
        put("day", day)
        put("month", month)
        put("isLunar", isLunar)
        put("note", note)
    }

    companion object {
        fun listToJsonString(events: List<CustomEvent>): String {
            val arr = JSONArray()
            events.forEach { arr.put(it.toJson()) }
            return arr.toString()
        }

        fun listFromJsonString(raw: String?): List<CustomEvent> {
            if (raw.isNullOrBlank()) return emptyList()
            return try {
                val arr = JSONArray(raw)
                buildList {
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val name = obj.optString("name", "").trim()
                        if (name.isEmpty()) continue
                        add(
                            CustomEvent(
                                id = obj.optString("id", System.nanoTime().toString()),
                                name = name,
                                day = obj.optInt("day", 1).coerceIn(1, 31),
                                month = obj.optInt("month", 1).coerceIn(1, 12),
                                isLunar = obj.optBoolean("isLunar", false),
                                note = obj.optString("note", "").trim(),
                            )
                        )
                    }
                }
            } catch (_: Exception) {
                emptyList()
            }
        }
    }
}
