
package com.zodiacpet

import android.content.Context

data class PetStats(
    val hunger: Int,
    val energy: Int,
    val happiness: Int,
    val affection: Int,
    val coins: Int,
    val experience: Int,
    val level: Int,
    val stage: String
)

object PetNeeds {

    private const val PREFS = "zodiac_pet_data"

    private const val HUNGER = "pet_hunger"
    private const val ENERGY = "pet_energy"
    private const val HAPPINESS = "pet_happiness"
    private const val AFFECTION = "pet_affection"
    private const val COINS = "pet_coins"
    private const val EXPERIENCE = "pet_experience"
    private const val LAST_UPDATE = "pet_last_update"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun limit(value: Int): Int = value.coerceIn(0, 100)

    /** Las necesidades y la experiencia pertenecen a cada criatura. Las monedas siguen siendo del jugador. */
    private fun creatureId(context: Context): String? =
        prefs(context).getString("zodiac_creature_id", null)?.takeIf { it.isNotBlank() }

    private fun key(context: Context, base: String): String {
        val id = creatureId(context) ?: return base
        return "creature_${id}_$base"
    }

    /** Migra los datos antiguos de la mascota principal sin perder su progreso. */
    private fun ensureCreatureStats(context: Context) {
        val p = prefs(context)
        val id = creatureId(context) ?: return
        val hungerKey = "creature_${id}_$HUNGER"
        if (p.contains(hungerKey)) return
        val migrateLegacy = !p.getBoolean("pet_stats_legacy_migrated", false)
        val editor = p.edit()
            .putInt(hungerKey, if (migrateLegacy) p.getInt(HUNGER, 80) else 80)
            .putInt("creature_${id}_$ENERGY", if (migrateLegacy) p.getInt(ENERGY, 80) else 80)
            .putInt("creature_${id}_$HAPPINESS", if (migrateLegacy) p.getInt(HAPPINESS, 80) else 80)
            .putInt("creature_${id}_$AFFECTION", if (migrateLegacy) p.getInt(AFFECTION, 50) else 50)
            .putInt("creature_${id}_$EXPERIENCE", if (migrateLegacy) p.getInt(EXPERIENCE, 0) else 0)
            .putLong("creature_${id}_$LAST_UPDATE", if (migrateLegacy) p.getLong(LAST_UPDATE, System.currentTimeMillis()) else System.currentTimeMillis())
            .putBoolean("pet_stats_legacy_migrated", true)
        editor.apply()
    }

    // Sistema central de experiencia

    fun addExperience(context: Context, amount: Int) {
        if (amount <= 0) return

        val p = prefs(context)
        ensureCreatureStats(context)
        val experienceKey = key(context, EXPERIENCE)
        val current = p.getInt(experienceKey, 0)
        p.edit().putInt(experienceKey, current + amount).apply()
    }

    private fun change(
        context: Context,
        hunger: Int = 0,
        energy: Int = 0,
        happiness: Int = 0,
        affection: Int = 0,
        coins: Int = 0
    ) {
        val p = prefs(context)
        ensureCreatureStats(context)
        val hungerKey = key(context, HUNGER)
        val energyKey = key(context, ENERGY)
        val happinessKey = key(context, HAPPINESS)
        val affectionKey = key(context, AFFECTION)
        val newHunger = limit(p.getInt(hungerKey, 80) + hunger)
        val newEnergy = limit(p.getInt(energyKey, 80) + energy)
        val newHappiness = limit(p.getInt(happinessKey, 80) + happiness)
        val newAffection = limit(p.getInt(affectionKey, 50) + affection)
        val newCoins = (p.getInt(COINS, 20) + coins).coerceAtLeast(0)
        p.edit()
            .putInt(hungerKey, newHunger)
            .putInt(energyKey, newEnergy)
            .putInt(happinessKey, newHappiness)
            .putInt(affectionKey, newAffection)
            .putInt(COINS, newCoins)
            .apply()
    }

    private fun update(context: Context) {
        val p = prefs(context)
        ensureCreatureStats(context)
        val lastKey = key(context, LAST_UPDATE)
        val now = System.currentTimeMillis()
        val last = p.getLong(lastKey, now)

        val elapsed = (now - last).coerceAtLeast(0L)
        val minutes = elapsed / 60000L

        if (minutes >= 1) {
            val hungerLoss = (minutes / 30).toInt()
            val energyLoss = (minutes / 45).toInt()
            val happinessLoss = (minutes / 60).toInt()

            if (hungerLoss > 0 || energyLoss > 0 || happinessLoss > 0) {
                change(
                    context,
                    hunger = -hungerLoss,
                    energy = -energyLoss,
                    happiness = -happinessLoss
                )
            }

            p.edit().putLong(lastKey, last + minutes * 60000L).apply()
        }
    }

    fun getStats(context: Context): PetStats {
        update(context)

        val p = prefs(context)
        ensureCreatureStats(context)
        val experience = p.getInt(key(context, EXPERIENCE), 0)

        val level: Int
        val stage: String

        when {
            experience >= 500 -> {
                level = 4
                stage = "Guardián celestial"
            }

            experience >= 250 -> {
                level = 3
                stage = "Criatura astral"
            }

            experience >= 100 -> {
                level = 2
                stage = "Pequeña estrella"
            }

            else -> {
                level = 1
                stage = "Semilla cósmica"
            }
        }

        return PetStats(
            hunger = p.getInt(key(context, HUNGER), 80),
            energy = p.getInt(key(context, ENERGY), 80),
            happiness = p.getInt(key(context, HAPPINESS), 80),
            affection = p.getInt(key(context, AFFECTION), 50),
            coins = p.getInt(COINS, 20),
            experience = experience,
            level = level,
            stage = stage
        )
    }

    /** Aplica efectos a la criatura activa y suma experiencia a su progreso individual. */
    fun applyEffects(
        context: Context,
        hunger: Int = 0,
        energy: Int = 0,
        happiness: Int = 0,
        affection: Int = 0,
        coins: Int = 0,
        experience: Int = 0
    ) {
        change(context, hunger, energy, happiness, affection, coins)
        if (experience > 0) addExperience(context, experience)
    }

    // Cuidados de la mascota

    fun feed(context: Context) {
        change(
            context,
            hunger = 25,
            happiness = 5
        )
        addExperience(context, 5)
    }

    fun play(context: Context) {
        change(
            context,
            hunger = -8,
            energy = -12,
            happiness = 18,
            affection = 5,
            coins = 3
        )
        addExperience(context, 12)
    }

    fun pet(context: Context) {
        change(
            context,
            happiness = 10,
            affection = 8
        )
        addExperience(context, 8)
    }

    fun sleep(context: Context) {
        change(
            context,
            energy = 35,
            happiness = 3
        )
        addExperience(context, 5)
    }

    // Compras

    fun buyFood(context: Context): Boolean {
        return PetInventory.buyFood(context)
    }

    fun buyToy(context: Context): Boolean {
        return PetInventory.buyToy(context)
    }

    fun buyCrystal(context: Context): Boolean {
        return PetInventory.buyCrystal(context)
    }

    // Uso de objetos

    fun useFood(context: Context): Boolean {
        return PetInventory.useFood(context)
    }

    fun useToy(context: Context): Boolean {
        return PetInventory.useToy(context)
    }

    fun useCrystal(context: Context): Boolean {
        return PetInventory.useCrystal(context)
    }
}
