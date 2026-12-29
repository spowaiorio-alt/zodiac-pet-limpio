package com.zodiacpet

import android.content.Context
import java.time.LocalDate

/** Perfil global del jugador y recuerdos independientes para cada criatura. */
object PetBond {
    private const val PREFS = "zodiac_pet_data"
    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    private fun creatureKey(id: String, field: String) = "creature_${id}_bond_$field"

    /** Conserva el vínculo anterior al actualizar una instalación existente: solo se migra a la primera criatura. */
    private fun migrateLegacyBond(context: Context, creatureId: String) {
        val p = prefs(context)
        if (p.getString("bond_legacy_migrated_to", null) != null) return
        val editor = p.edit()
            .putInt(creatureKey(creatureId, "total_interactions"), p.getInt("bond_total_interactions", 0))
            .putString(creatureKey(creatureId, "day"), p.getString("bond_day", ""))
            .putInt(creatureKey(creatureId, "today"), p.getInt("bond_today", 0))
        for (i in 1..3) {
            editor.putString(creatureKey(creatureId, "memory_$i"), p.getString("bond_memory_$i", ""))
        }
        editor.putString("bond_legacy_migrated_to", creatureId).apply()
    }

    fun record(context: Context, event: String) {
        val p = prefs(context)
        val creatureId = PetZodiac.getCurrent(context)?.id
        val today = LocalDate.now().toString()
        val editor = p.edit()
            .putInt("bond_total_interactions", p.getInt("bond_total_interactions", 0) + 1)
            .putString("bond_player_last_event", event)
        if (creatureId != null) {
            PetMemoryAlbum.add(context, creatureId, event)
            migrateLegacyBond(context, creatureId)
            val totalKey = creatureKey(creatureId, "total_interactions")
            val dayKey = creatureKey(creatureId, "day")
            val todayKey = creatureKey(creatureId, "today")
            val memory1 = creatureKey(creatureId, "memory_1")
            val line = "$today · $event"
            val todayCount = if (p.getString(dayKey, "") == today) p.getInt(todayKey, 0) + 1 else 1
            editor.putInt(totalKey, p.getInt(totalKey, 0) + 1)
                .putString(dayKey, today)
                .putInt(todayKey, todayCount)
                .putString(creatureKey(creatureId, "memory_3"), p.getString(creatureKey(creatureId, "memory_2"), ""))
                .putString(creatureKey(creatureId, "memory_2"), p.getString(memory1, ""))
                .putString(memory1, line)
        }
        editor.apply()
    }

    fun bondLevel(context: Context): Int {
        val id = PetZodiac.getCurrent(context)?.id ?: return 1
        migrateLegacyBond(context, id)
        return (prefs(context).getInt(creatureKey(id, "total_interactions"), 0) / 10 + 1).coerceAtMost(10)
    }

    /** Total de interacciones del jugador, sin importar qué criatura estuviera activa. */
    fun totalInteractions(context: Context): Int = prefs(context).getInt("bond_total_interactions", 0)

    fun creatureInteractions(context: Context): Int {
        val id = PetZodiac.getCurrent(context)?.id ?: return 0
        migrateLegacyBond(context, id)
        return prefs(context).getInt(creatureKey(id, "total_interactions"), 0)
    }

    fun joinedAt(context: Context): Long {
        val p = prefs(context)
        val existing = p.getLong("player_joined_at", 0L)
        if (existing > 0L) return existing
        val now = System.currentTimeMillis()
        p.edit().putLong("player_joined_at", now).apply()
        return now
    }

    fun memories(context: Context): List<String> {
        val id = PetZodiac.getCurrent(context)?.id ?: return emptyList()
        migrateLegacyBond(context, id)
        val p = prefs(context)
        return (1..3).mapNotNull { i ->
            p.getString(creatureKey(id, "memory_$i"), null)?.takeIf { it.isNotBlank() }
        }
    }
}
