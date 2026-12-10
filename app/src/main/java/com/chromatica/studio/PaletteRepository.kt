package com.chromatica.studio

import android.content.Context
import org.json.JSONArray

object PaletteRepository {
    private const val PREFS = "chromatica_local"
    private const val KEY_SAVED = "saved_palettes"

    fun load(context: Context): List<List<String>> {
        return try {
            val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_SAVED, "[]") ?: "[]"
            val array = JSONArray(raw)
            (0 until array.length()).map { index ->
                val colors = array.getJSONArray(index)
                (0 until colors.length()).map { colors.getString(it) }
            }
        } catch (_: Exception) { emptyList() }
    }

    fun save(context: Context, palettes: List<List<String>>) {
        val array = JSONArray()
        palettes.forEach { colors ->
            val item = JSONArray()
            colors.forEach(item::put)
            array.put(item)
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY_SAVED, array.toString()).apply()
    }

    fun setting(context: Context, key: String, value: String? = null): String {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (value != null) prefs.edit().putString(key, value).apply()
        return prefs.getString(key, "") ?: ""
    }
}
