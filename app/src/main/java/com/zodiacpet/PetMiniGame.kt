
package com.zodiacpet

import android.content.Context

data class MiniGameReward(
    val coins: Int,
    val experience: Int,
    val happiness: Int,
    val energy: Int
)

object PetMiniGame {

    private const val PREFS = "zodiac_pet_data"
    private const val STARS_TO_WIN = 10
    private const val ROUND_COMPLETED = "mini_game_round_completed"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun getStarsToWin(): Int {
        return STARS_TO_WIN
    }

    // Prepara una nueva partida.
    fun startRound(context: Context) {
        prefs(context).edit()
            .putBoolean(ROUND_COMPLETED, false)
            .apply()
    }

    // Entrega los premios una sola vez por partida.
    @Synchronized
    fun completeRound(
        context: Context,
        starsCaught: Int
    ): MiniGameReward? {

        if (starsCaught != STARS_TO_WIN) {
            return null
        }

        val p = prefs(context)

        // Evita cobrar dos veces la misma partida.
        if (p.getBoolean(ROUND_COMPLETED, false)) {
            return null
        }

        // Marcamos la partida como completada antes de entregar premios.
        if (!p.edit().putBoolean(ROUND_COMPLETED, true).commit()) {
            return null
        }

        val ability = PetAbilities.get(context)
        val reward = MiniGameReward(
            coins = 12 + ability.gameCoins,
            experience = 20 + ability.gameExperience,
            happiness = 10,
            energy = 5
        )

        val coins = p.getInt("pet_coins", 20)
        p.edit()
            .putInt("pet_coins", coins + reward.coins)
            .putInt("pet_games_played", p.getInt("pet_games_played", 0) + 1)
            .apply()
        PetNeeds.applyEffects(
            context,
            happiness = reward.happiness,
            energy = -reward.energy,
            experience = reward.experience
        )

        return reward
    }

    fun getGamesPlayed(context: Context): Int {
        return prefs(context).getInt("pet_games_played", 0)
    }
}
