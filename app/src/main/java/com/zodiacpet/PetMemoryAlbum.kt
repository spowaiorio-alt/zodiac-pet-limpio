package com.zodiacpet

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Álbum cronológico de momentos importantes, separado por criatura y limitado para cuidar el almacenamiento. */
data class PetMemoryEntry(val timestamp: Long, val description: String)

object PetMemoryAlbum {
    private const val PREFS = "zodiac_pet_data"
    private const val MAX_ENTRIES = 60

    private fun key(creatureId: String) = "creature_${creatureId}_memory_album"

    @Synchronized
    fun add(context: Context, creatureId: String, description: String, timestamp: Long = System.currentTimeMillis()) {
        if (creatureId.isBlank() || description.isBlank()) return
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val entries = prefs.getStringSet(key(creatureId), emptySet())?.toMutableSet() ?: mutableSetOf()
        val encoded = android.util.Base64.encodeToString(
            description.trim().take(180).toByteArray(Charsets.UTF_8),
            android.util.Base64.URL_SAFE or android.util.Base64.NO_WRAP or android.util.Base64.NO_PADDING
        )
        entries.add("$timestamp:$encoded")
        val trimmed = entries.sortedByDescending { it.substringBefore(':').toLongOrNull() ?: 0L }
            .take(MAX_ENTRIES).toSet()
        prefs.edit().putStringSet(key(creatureId), trimmed).apply()
    }

    fun entries(context: Context, creatureId: String? = PetZodiac.getCurrent(context)?.id): List<PetMemoryEntry> {
        if (creatureId.isNullOrBlank()) return emptyList()
        val values = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getStringSet(key(creatureId), emptySet())?.toList().orEmpty()
        return values.mapNotNull { value ->
            val timestamp = value.substringBefore(':').toLongOrNull() ?: return@mapNotNull null
            val encoded = value.substringAfter(':', "")
            try {
                val decoded = android.util.Base64.decode(encoded, android.util.Base64.URL_SAFE or android.util.Base64.NO_WRAP or android.util.Base64.NO_PADDING)
                PetMemoryEntry(timestamp, String(decoded, Charsets.UTF_8))
            } catch (_: IllegalArgumentException) { null }
        }.sortedByDescending { it.timestamp }
    }

    fun formattedEntries(context: Context): List<String> {
        val formatter = SimpleDateFormat("dd/MM/yyyy · HH:mm", Locale.getDefault())
        return entries(context).map { "${formatter.format(Date(it.timestamp))}\n${it.description}" }
    }
}
