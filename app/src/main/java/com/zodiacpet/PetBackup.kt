package com.zodiacpet

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest

/** Exporta y restaura todos los datos locales de Zodiac Pet en un archivo JSON validado. */
object PetBackup {
    private const val PREFS = "zodiac_pet_data"
    private const val FORMAT = "zodiac-pet-backup"
    private const val VERSION = 1

    fun create(context: Context): String {
        val all = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).all
        val data = JSONObject()
        all.toSortedMap().forEach { (key, value) ->
            val entry = JSONObject()
            when (value) {
                is String -> entry.put("type", "string").put("value", value)
                is Boolean -> entry.put("type", "boolean").put("value", value)
                is Int -> entry.put("type", "int").put("value", value)
                is Long -> entry.put("type", "long").put("value", value)
                is Float -> entry.put("type", "float").put("value", value.toDouble())
                is Set<*> -> {
                    entry.put("type", "string_set")
                    val values = JSONArray()
                    value.filterIsInstance<String>().sorted().forEach { values.put(it) }
                    entry.put("value", values)
                }
                else -> return@forEach
            }
            data.put(key, entry)
        }
        val content = data.toString()
        return JSONObject()
            .put("format", FORMAT)
            .put("version", VERSION)
            .put("createdAt", System.currentTimeMillis())
            .put("checksum", sha256(content))
            .put("data", data)
            .toString(2)
    }

    /** Valida formato e integridad antes de tocar las preferencias actuales. */
    fun restore(context: Context, backupText: String): Int {
        require(backupText.length <= 5_000_000) { "El respaldo es demasiado grande." }
        val root = JSONObject(backupText)
        require(root.optString("format") == FORMAT) { "Este archivo no es un respaldo de Zodiac Pet." }
        require(root.optInt("version", -1) == VERSION) { "La versión del respaldo no es compatible." }
        val data = root.optJSONObject("data") ?: throw IllegalArgumentException("El respaldo está incompleto.")
        require(root.optString("checksum") == sha256(data.toString())) { "El respaldo está dañado o fue modificado." }

        val editor = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().clear()
        val keys = data.keys()
        var count = 0
        while (keys.hasNext()) {
            val key = keys.next()
            val entry = data.optJSONObject(key) ?: throw IllegalArgumentException("Dato inválido en el respaldo.")
            val value = entry.opt("value")
            when (entry.optString("type")) {
                "string" -> editor.putString(key, value as? String ?: "")
                "boolean" -> editor.putBoolean(key, value as? Boolean ?: false)
                "int" -> editor.putInt(key, (value as? Number)?.toInt() ?: 0)
                "long" -> editor.putLong(key, (value as? Number)?.toLong() ?: 0L)
                "float" -> editor.putFloat(key, (value as? Number)?.toFloat() ?: 0f)
                "string_set" -> {
                    val array = value as? JSONArray ?: throw IllegalArgumentException("Colección inválida.")
                    val set = mutableSetOf<String>()
                    for (i in 0 until array.length()) set.add(array.getString(i))
                    editor.putStringSet(key, set)
                }
                else -> throw IllegalArgumentException("Tipo de dato no compatible.")
            }
            count++
        }
        check(editor.commit()) { "No se pudieron guardar los datos restaurados." }
        return count
    }

    private fun sha256(value: String): String = MessageDigest.getInstance("SHA-256")
        .digest(value.toByteArray(Charsets.UTF_8))
        .joinToString("") { "%02x".format(it.toInt() and 0xff) }
}
