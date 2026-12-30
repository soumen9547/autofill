package com.example.smartautofill

import android.content.Context
import org.json.JSONObject

object Store {
    private const val PREFS = "saved_autofill_values"
    private const val DATA = "entries"

    fun read(context: Context): Map<String, String> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(DATA, "{}") ?: "{}"
        return try {
            val json = JSONObject(raw)
            buildMap {
                val keys = json.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    put(key, json.optString(key, ""))
                }
            }
        } catch (_: Exception) {
            emptyMap()
        }
    }

    fun write(context: Context, values: Map<String, String>) {
        val json = JSONObject()
        values.forEach { (key, value) -> json.put(key, value) }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(DATA, json.toString()).apply()
    }
}
