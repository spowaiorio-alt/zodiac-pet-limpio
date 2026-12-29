package com.zodiacpet

import android.content.Context
import java.time.LocalDate
import kotlin.random.Random

data class ZodiacPlanet(
    val id: String,
    val name: String,
    val element: String,
    val description: String,
    val unlockAt: Int,
    val symbol: String
)

data class ExplorationResult(
    val success: Boolean,
    val message: String,
    val coins: Int = 0,
    val crystals: Int = 0,
    val experience: Int = 0,
    val discovery: String? = null,
    val firstDiscovery: Boolean = false
)

data class RoomState(val roomName: String, val decoration: String, val accessory: String)

/** Sistemas locales de exploración, descubrimientos y personalización de habitación. */
object PetUniverse {
    private const val PREFS = "zodiac_pet_data"
    private const val DAILY_TRIPS = "universe_daily_trips"
    private const val DAILY_DATE = "universe_daily_date"
    private const val TOTAL_TRIPS = "universe_total_trips"
    private const val ENERGY_COST = 10

    val planets = listOf(
        ZodiacPlanet("luminara", "Luminara", "Luz", "Praderas de cristal y luciérnagas estelares.", 0, "🌟"),
        ZodiacPlanet("nereida", "Nereida", "Agua", "Océanos suspendidos y ruinas lunares.", 2, "🌊"),
        ZodiacPlanet("silvara", "Silvara", "Naturaleza", "Bosques flotantes llenos de semillas mágicas.", 4, "🌿"),
        ZodiacPlanet("ignis", "Ignis", "Fuego", "Volcanes luminosos y cuevas de rubí.", 6, "🔥"),
        ZodiacPlanet("nebular", "Nebular", "Éter", "Un mundo secreto entre constelaciones.", 9, "🌌")
    )

    private val decorations = listOf(
        "Refugio estelar" to 0,
        "Jardín lunar" to 35,
        "Observatorio cósmico" to 60,
        "Palacio de cristal" to 100
    )
    private val accessories = listOf(
        "Sin accesorio" to 0,
        "Corona de estrellas" to 25,
        "Alas de aurora" to 45,
        "Bufanda lunar" to 30
    )

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun tripsToday(context: Context): Int {
        val p = prefs(context)
        val today = LocalDate.now().toString()
        if (p.getString(DAILY_DATE, "") != today) {
            p.edit().putString(DAILY_DATE, today).putInt(DAILY_TRIPS, 0).apply()
            return 0
        }
        return p.getInt(DAILY_TRIPS, 0)
    }

    fun totalTrips(context: Context): Int = prefs(context).getInt(TOTAL_TRIPS, 0)

    fun unlockedPlanets(context: Context): List<ZodiacPlanet> {
        val trips = totalTrips(context)
        return planets.filter { trips >= it.unlockAt }
    }

    fun explore(context: Context, planetId: String): ExplorationResult {
        if (!PetZodiac.hasCreature(context)) {
            return ExplorationResult(false, "Primero debe nacer tu criatura zodiacal para comenzar a explorar.")
        }
        val planet = planets.firstOrNull { it.id == planetId }
            ?: return ExplorationResult(false, "No encontramos ese planeta.")
        val total = totalTrips(context)
        if (total < planet.unlockAt) {
            return ExplorationResult(false, "Este planeta todavía está sellado. Completa más expediciones para descubrirlo.")
        }
        val todayTrips = tripsToday(context)
        if (todayTrips >= 3) {
            return ExplorationResult(false, "Tu criatura ya realizó las tres expediciones de hoy. ¡Mañana habrá nuevas aventuras!")
        }
        val stats = PetNeeds.getStats(context)
        val ability = PetAbilities.get(context)
        val energyCost = PetAbilities.explorationEnergyCost(context)
        if (stats.energy < energyCost) {
            return ExplorationResult(false, "Tu mascota necesita al menos $energyCost puntos de energía para explorar. Déjala descansar.")
        }

        val p = prefs(context)
        val coins = Random.nextInt(8, 17) + ability.explorationCoins
        val crystals = if (Random.nextInt(100) < PetAbilities.crystalChance(context)) 1 else 0
        val discoveries = when (planet.id) {
            "luminara" -> listOf("Una luciérnaga de cristal", "Un mapa de constelaciones", "Una flor de luz")
            "nereida" -> listOf("Una perla de marea", "Un caracol lunar", "Una fuente escondida")
            "silvara" -> listOf("Una semilla ancestral", "Una pluma verde", "Un claro secreto")
            "ignis" -> listOf("Un fragmento de rubí", "Una chispa de fénix", "Una piedra solar")
            else -> listOf("Un fragmento de nebulosa", "Un eco estelar", "Una runa celestial")
        }
        val discovery = discoveries.random()
        val discoveryKey = "planet_discovery_${planet.id}_$discovery"
        val firstDiscovery = !p.getBoolean(discoveryKey, false)
        val discoveryBonus = if (firstDiscovery) 5 else 0
        val planetDiscoveryCount = discoveriesForPlanet(context, planet.id).size + if (firstDiscovery) 1 else 0
        val masteryKey = "planet_mastery_reward_${planet.id}"
        val masteryUnlocked = planetDiscoveryCount >= 3 && !p.getBoolean(masteryKey, false)
        val masteryCoins = if (masteryUnlocked) 30 else 0
        val masteryCrystals = if (masteryUnlocked) 1 else 0
        val totalCoins = coins + discoveryBonus + masteryCoins
        val nextTrips = todayTrips + 1
        p.edit()
            .putInt(DAILY_TRIPS, nextTrips)
            .putInt(TOTAL_TRIPS, total + 1)
            .putInt("pet_coins", stats.coins + totalCoins)
            .putInt("inventory_crystals", p.getInt("inventory_crystals", 0) + crystals + masteryCrystals)
            .putBoolean(discoveryKey, true)
            .apply()
        if (masteryUnlocked) p.edit().putBoolean(masteryKey, true).apply()
        val tripExperience = 12 + ability.explorationExperience + if (masteryUnlocked) 25 else 0
        PetNeeds.applyEffects(context, energy = -energyCost, experience = tripExperience)
        PetTime.setActivePlanet(context, planet.id)
        val creatureId = PetZodiac.getCurrent(context)?.id
        if (creatureId != null) {
            val moment = if (firstDiscovery) "Primer descubrimiento en ${planet.name}: $discovery" else "Expedición en ${planet.name}: $discovery"
            PetMemoryAlbum.add(context, creatureId, moment)
        }
        val unlock = planets.firstOrNull { it.unlockAt == total + 1 }
        val bonus = if (crystals > 0) " También encontraste un cristal." else ""
        val discoveryText = if (firstDiscovery) " ¡Primer descubrimiento en este planeta: +$discoveryBonus monedas!" else ""
        val masteryText = if (masteryUnlocked) " 🏆 ¡COMPLETASTE ${planet.name.uppercase()}! Encontraste sus tres secretos: +30 monedas, +1 cristal y +25 XP." else ""
        val unlockText = if (unlock != null) " ¡Se desbloqueó ${unlock.name}!" else ""
        val abilityText = if (ability.explorationCoins > 0 || ability.explorationExperience > 0 || ability.energyDiscount > 0 || ability.crystalChanceBonus > 0) "\n✨ Don de ${ability.name}: ${ability.description}" else ""
        return ExplorationResult(true, "En ${planet.name} descubriste: $discovery. Ganaste $totalCoins monedas y $tripExperience XP.$discoveryText$masteryText$bonus$unlockText$abilityText", totalCoins, crystals + masteryCrystals, tripExperience, discovery, firstDiscovery)
    }

    private fun activeAccessoryKey(context: Context): String? =
        PetZodiac.getCurrent(context)?.id?.let { "creature_${it}_accessory" }

    fun getRoom(context: Context): RoomState {
        val p = prefs(context)
        val key = activeAccessoryKey(context)
        val legacy = p.getString("pet_accessory", "Sin accesorio") ?: "Sin accesorio"
        val accessory = if (key == null) legacy else {
            if (!p.contains(key)) {
                val editor = p.edit().putString(key, if (!p.getBoolean("accessory_legacy_migrated", false)) legacy else "Sin accesorio")
                editor.putBoolean("accessory_legacy_migrated", true).apply()
            }
            p.getString(key, "Sin accesorio") ?: "Sin accesorio"
        }
        return RoomState(
            p.getString("room_name", "Refugio estelar") ?: "Refugio estelar",
            p.getString("room_decoration", "✨ Estrellas suaves") ?: "✨ Estrellas suaves",
            accessory
        )
    }

    fun decorationOptions(): List<Pair<String, Int>> = decorations
    fun accessoryOptions(): List<Pair<String, Int>> = accessories

    fun purchaseDecoration(context: Context, index: Int): String? {
        val item = decorations.getOrNull(index) ?: return null
        val p = prefs(context)
        val owned = p.getStringSet("owned_decorations", setOf("Refugio estelar"))?.toMutableSet() ?: mutableSetOf("Refugio estelar")
        if (item.first in owned) {
            p.edit().putString("room_name", item.first).putString("room_decoration", "✨ ${item.first}").apply()
            return "equipped:${item.first}"
        }
        val coins = p.getInt("pet_coins", 20)
        if (coins < item.second) return "insufficient"
        owned.add(item.first)
        p.edit().putStringSet("owned_decorations", owned).putInt("pet_coins", coins - item.second).putString("room_name", item.first).putString("room_decoration", "✨ ${item.first}").apply()
        return "purchased:${item.first}"
    }

    fun purchaseAccessory(context: Context, index: Int): String? {
        val item = accessories.getOrNull(index) ?: return null
        val p = prefs(context)
        val owned = p.getStringSet("owned_accessories", setOf("Sin accesorio"))?.toMutableSet() ?: mutableSetOf("Sin accesorio")
        val accessoryKey = activeAccessoryKey(context) ?: "pet_accessory"
        if (item.first in owned) {
            p.edit().putString(accessoryKey, item.first).apply()
            return "equipped:${item.first}"
        }
        val coins = p.getInt("pet_coins", 20)
        if (coins < item.second) return "insufficient"
        owned.add(item.first)
        p.edit().putStringSet("owned_accessories", owned).putInt("pet_coins", coins - item.second).putString(accessoryKey, item.first).apply()
        return "purchased:${item.first}"
    }

    fun getDailyTripsLeft(context: Context): Int = (3 - tripsToday(context)).coerceAtLeast(0)

    /** Hallazgos únicos guardados permanentemente por planeta. */
    fun discoveriesForPlanet(context: Context, planetId: String): List<String> {
        val p = prefs(context)
        val planet = planets.firstOrNull { it.id == planetId } ?: return emptyList()
        val possible = when (planet.id) {
            "luminara" -> listOf("Una luciérnaga de cristal", "Un mapa de constelaciones", "Una flor de luz")
            "nereida" -> listOf("Una perla de marea", "Un caracol lunar", "Una fuente escondida")
            "silvara" -> listOf("Una semilla ancestral", "Una pluma verde", "Un claro secreto")
            "ignis" -> listOf("Un fragmento de rubí", "Una chispa de fénix", "Una piedra solar")
            else -> listOf("Un fragmento de nebulosa", "Un eco estelar", "Una runa celestial")
        }
        return possible.filter { p.getBoolean("planet_discovery_${planet.id}_$it", false) }
    }

    fun totalDiscoveries(context: Context): Int = planets.sumOf {
        discoveriesForPlanet(context, it.id).size
    }

    fun totalPossibleDiscoveries(): Int = planets.size * 3

    /** Progreso de secretos por planeta, con recompensa de maestría cobrada una sola vez. */
    fun planetMasteryProgress(context: Context, planetId: String): Int =
        discoveriesForPlanet(context, planetId).size.coerceAtMost(3)

    fun isPlanetMastered(context: Context, planetId: String): Boolean =
        planetMasteryProgress(context, planetId) >= 3

    fun masteredPlanetsCount(context: Context): Int =
        planets.count { isPlanetMastered(context, it.id) }
}
