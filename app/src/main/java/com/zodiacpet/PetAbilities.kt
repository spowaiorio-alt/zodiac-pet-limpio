package com.zodiacpet

import android.content.Context

/** Dones persistentes de cada criatura: sus rasgos afectan actividades reales del juego. */
data class CreatureAbility(
    val id: String,
    val name: String,
    val description: String,
    val explorationCoins: Int = 0,
    val explorationExperience: Int = 0,
    val energyDiscount: Int = 0,
    val crystalChanceBonus: Int = 0,
    val gameCoins: Int = 0,
    val gameExperience: Int = 0
)

object PetAbilities {
    private val abilities = listOf(
        CreatureAbility("friendly_flame", "Llama amistosa", "Su calor anima a la criatura: obtiene monedas extra al explorar.", explorationCoins = 3, gameCoins = 2),
        CreatureAbility("solar_flash", "Destello solar", "Su luz inspira: gana experiencia adicional en las expediciones.", explorationExperience = 4, gameExperience = 3),
        CreatureAbility("healing_bubble", "Burbuja sanadora", "Una burbuja protectora reduce el esfuerzo de explorar.", energyDiscount = 3),
        CreatureAbility("lunar_mist", "Bruma lunar", "La niebla lunar encuentra cristales con mayor frecuencia.", crystalChanceBonus = 12),
        CreatureAbility("bright_petals", "Pétalos brillantes", "Sus pétalos atraen pequeñas recompensas durante los juegos.", gameCoins = 3),
        CreatureAbility("crystal_shield", "Escudo de cristal", "Su escudo ayuda a conservar energía durante los viajes.", energyDiscount = 2, explorationCoins = 1),
        CreatureAbility("gentle_breeze", "Brisa luminosa", "La brisa acompaña sus viajes y mejora su experiencia.", explorationExperience = 3, gameExperience = 2),
        CreatureAbility("stardust", "Polvo de estrellas", "El polvo estelar multiplica las pequeñas recompensas de juego.", gameCoins = 4),
        CreatureAbility("star_jump", "Salto estelar", "Sus saltos descubren monedas adicionales en cada expedición.", explorationCoins = 4),
        CreatureAbility("protective_aura", "Aura protectora", "Su aura reduce el esfuerzo y mejora la experiencia de viaje.", explorationExperience = 2, energyDiscount = 2)
    )

    fun get(context: Context): CreatureAbility {
        val gift = PetZodiac.getCurrent(context)?.gift.orEmpty()
        return abilities.firstOrNull { it.name.equals(gift, ignoreCase = true) }
            ?: CreatureAbility("cosmic_instinct", "Instinto cósmico", "Su instinto celestial acompaña cada aventura.", explorationCoins = 1, gameExperience = 1)
    }

    fun explorationEnergyCost(context: Context): Int =
        (10 - get(context).energyDiscount).coerceAtLeast(5)

    fun crystalChance(context: Context, base: Int = 28): Int =
        (base + get(context).crystalChanceBonus).coerceAtMost(70)
}
