package com.zodiacpet

import android.content.Context
import java.time.LocalDate
import java.time.temporal.WeekFields
import java.util.Locale

/** Desafío semanal local, renovable y con cobro único. No requiere anuncios ni conexión. */
data class WeeklyEventStatus(
    val weekId: String,
    val title: String,
    val feed: Int,
    val play: Int,
    val pet: Int,
    val explore: Int,
    val claimed: Boolean,
    val completed: Boolean
)

object PetWeeklyEvent {
    private const val PREFS = "zodiac_pet_data"
    private fun weekId(): String {
        val date = LocalDate.now()
        val fields = WeekFields.of(Locale.getDefault())
        return "%04d-%02d".format(date.get(fields.weekBasedYear()), date.get(fields.weekOfWeekBasedYear()))
    }
    private fun key(week: String, action: String) = "weekly_${week}_$action"

    @Synchronized
    fun recordAction(context: Context, action: String, amount: Int = 1) {
        if (amount <= 0 || action !in listOf(PetProgress.FEED, PetProgress.PLAY, PetProgress.PET, PetProgress.EXPLORE)) return
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val week = weekId()
        val k = key(week, action)
        p.edit().putInt(k, (p.getInt(k, 0) + amount).coerceAtMost(10000)).apply()
    }

    fun status(context: Context): WeeklyEventStatus {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val week = weekId()
        val feed = p.getInt(key(week, PetProgress.FEED), 0)
        val play = p.getInt(key(week, PetProgress.PLAY), 0)
        val pet = p.getInt(key(week, PetProgress.PET), 0)
        val explore = p.getInt(key(week, PetProgress.EXPLORE), 0)
        return WeeklyEventStatus(week, "Constelación de la amistad", feed, play, pet, explore,
            p.getBoolean("weekly_${week}_claimed", false), feed >= 5 && play >= 3 && pet >= 5 && explore >= 1)
    }

    @Synchronized
    fun claim(context: Context): Boolean {
        val status = status(context)
        if (!status.completed || status.claimed) return false
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val coins = p.getInt("pet_coins", 20).coerceAtLeast(0)
        val gems = p.getInt("player_gems", 0).coerceAtLeast(0)
        return p.edit()
            .putBoolean("weekly_${status.weekId}_claimed", true)
            .putInt("pet_coins", (coins.toLong() + 50).coerceAtMost(Int.MAX_VALUE.toLong()).toInt())
            .putInt("player_gems", (gems.toLong() + 2).coerceAtMost(Int.MAX_VALUE.toLong()).toInt())
            .commit()
    }
}
