
package com.zodiacpet

import android.content.Context
import java.time.LocalDate

data class DailyReward(
    val available: Boolean,
    val streak: Int,
    val coins: Int,
    val gems: Int
)

object PetRewards {

    private const val PREFS = "zodiac_pet_data"

    private const val LAST_REWARD = "last_daily_reward"
    private const val STREAK = "daily_reward_streak"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun getDailyReward(context: Context): DailyReward {

        val p = prefs(context)

        val today = LocalDate.now().toString()
        val yesterday = LocalDate.now().minusDays(1).toString()

        val lastReward = p.getString(LAST_REWARD, "") ?: ""
        val savedStreak = p.getInt(STREAK, 0)

        val currentStreak = when (lastReward) {
            today -> savedStreak
            yesterday -> savedStreak + 1
            else -> 1
        }

        val available = lastReward != today

        val rewardCoins = 10 + (currentStreak - 1).coerceAtMost(6) * 2

        val gems = if (currentStreak >= 7 && currentStreak % 7 == 0 && lastReward != today) 3 else 0
        return DailyReward(
            available = available,
            streak = currentStreak,
            coins = rewardCoins,
            gems = gems
        )
    }

    @Synchronized
    fun claimDailyReward(context: Context): DailyReward? {

        val p = prefs(context)

        val today = LocalDate.now().toString()
        val yesterday = LocalDate.now().minusDays(1).toString()

        val lastReward = p.getString(LAST_REWARD, "") ?: ""

        // Evita reclamar dos veces el mismo día.
        if (lastReward == today) {
            return null
        }

        val previousStreak = p.getInt(STREAK, 0)

        val newStreak = if (lastReward == yesterday) {
            previousStreak + 1
        } else {
            1
        }

        val rewardCoins =
            10 + (newStreak - 1).coerceAtMost(6) * 2

        // Fecha, racha, monedas y gemas se guardan en una sola operación para evitar premios duplicados o perdidos.
        val gems = if (newStreak >= 7 && newStreak % 7 == 0) 3 else 0
        val currentCoins = p.getInt("pet_coins", 20).coerceAtLeast(0)
        val currentGems = p.getInt("player_gems", 0).coerceAtLeast(0)
        val saved = p.edit()
            .putString(LAST_REWARD, today)
            .putInt(STREAK, newStreak)
            .putInt("pet_coins", (currentCoins.toLong() + rewardCoins).coerceAtMost(Int.MAX_VALUE.toLong()).toInt())
            .putInt("player_gems", (currentGems.toLong() + gems).coerceAtMost(Int.MAX_VALUE.toLong()).toInt())
            .commit()
        if (!saved) return null

        return DailyReward(
            available = true,
            streak = newStreak,
            coins = rewardCoins,
            gems = gems
        )
    }
}
