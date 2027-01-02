package com.zodiacpet

import android.content.Context
import java.util.UUID
import kotlin.random.Random

/** Identidad permanente de la primera criatura nacida en Zodiac Pet. */
data class ZodiacCreature(
    val id: String,
    val species: String,
    val symbol: String,
    val element: String,
    val rarity: String,
    val color: String,
    val eyes: String,
    val mark: String,
    val gift: String,
    val bornAt: Long
)

object PetZodiac {
    private const val PREFS = "zodiac_pet_data"
    private const val CURRENT_ID = "zodiac_creature_id"
    private const val COLLECTION = "zodiac_collection"

    private data class Egg(
        val id: String,
        val title: String,
        val element: String,
        val symbol: String,
        val species: List<String>,
        val colors: List<String>,
        val gifts: List<String>
    )

    private val eggs = listOf(
        Egg("fire", "Huevo Solar", "Fuego", "🔥",
            listOf("Fénix Solar", "Dragón de Brasa"),
            listOf("Dorado", "Coral", "Naranja estelar"),
            listOf("Llama amistosa", "Destello solar")),
        Egg("water", "Huevo Lunar", "Agua", "🌙",
            listOf("Zorrito Lunar", "Ballena Celeste", "Axolote Mágico"),
            listOf("Azul galaxia", "Lavanda", "Turquesa"),
            listOf("Burbuja sanadora", "Bruma lunar", "Pulso acuático")),
        Egg("earth", "Huevo Cristal", "Tierra", "💎",
            listOf("Conejito Cristal", "Ciervo Musgo", "Tortuga Ancestral"),
            listOf("Menta", "Verde esmeralda", "Rosa cuarzo"),
            listOf("Pétalos brillantes", "Escudo de cristal", "Raíz protectora")),
        Egg("air", "Huevo Aurora", "Aire", "🌈",
            listOf("Gatito Aurora", "Búho de Nubes", "Grifo Imperial"),
            listOf("Rosa aurora", "Celeste", "Violeta"),
            listOf("Brisa luminosa", "Polvo de estrellas", "Vuelo majestuoso")),
        Egg("cosmic", "Huevo Cósmico", "Éter", "✨",
            listOf("Dragón Nebular", "Gatito Astral", "Zorrito Estelar", "Unicornio de Aurora"),
            listOf("Índigo", "Plateado", "Arcoíris cósmico"),
            listOf("Salto estelar", "Aura protectora", "Luz de cometa", "Destello arcoíris"))
    )

    fun getCurrent(context: Context): ZodiacCreature? {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val id = p.getString(CURRENT_ID, null) ?: return null
        if (id.isBlank()) return null
        return ZodiacCreature(
            id = id,
            species = p.getString("z_species", "Criatura estelar") ?: "Criatura estelar",
            symbol = p.getString("z_symbol", "✨") ?: "✨",
            element = p.getString("z_element", "Éter") ?: "Éter",
            rarity = p.getString("z_rarity", "Común") ?: "Común",
            color = p.getString("z_color", "Índigo") ?: "Índigo",
            eyes = p.getString("z_eyes", "Ojos brillantes") ?: "Ojos brillantes",
            mark = p.getString("z_mark", "Marca estelar") ?: "Marca estelar",
            gift = p.getString("z_gift", "Aura luminosa") ?: "Aura luminosa",
            bornAt = p.getLong("z_born_at", 0L)
        )
    }

    fun hasCreature(context: Context): Boolean = getCurrent(context) != null

    /** Solo permite el primer nacimiento; así no se puede repetir para buscar rarezas. */
    fun hatch(context: Context, eggId: String?, allowReplacing: Boolean = false): ZodiacCreature? {
        if (hasCreature(context) && !allowReplacing) return null
        val egg = eggs.firstOrNull { it.id == eggId } ?: eggs.random()
        val random = Random(System.currentTimeMillis())
        val rarityRoll = random.nextInt(1000)
        val rarity = when {
            rarityRoll < 8 -> "Celestial"
            rarityRoll < 38 -> "Legendaria"
            rarityRoll < 118 -> "Épica"
            rarityRoll < 278 -> "Rara"
            rarityRoll < 548 -> "Poco común"
            else -> "Común"
        }
        val creature = ZodiacCreature(
            id = UUID.randomUUID().toString(),
            species = egg.species.random(),
            symbol = egg.symbol,
            element = egg.element,
            rarity = rarity,
            color = egg.colors.random(),
            eyes = listOf("Ojos galaxia", "Ojos de cristal", "Ojos brillantes", "Ojos aurora").random(),
            mark = listOf("Estrella en la frente", "Lunas en las mejillas", "Constelación en el lomo", "Runas luminosas").random(),
            gift = egg.gifts.random(),
            bornAt = System.currentTimeMillis()
        )
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val collection = p.getStringSet(COLLECTION, emptySet())?.toMutableSet() ?: mutableSetOf()
        getCurrent(context)?.let { previous ->
            saveProfile(context, previous)
            collection.add(previous.id)
        }
        collection.add(creature.id)
        p.edit()
            .putString(CURRENT_ID, creature.id)
            .putString("z_species", creature.species)
            .putString("z_symbol", creature.symbol)
            .putString("z_element", creature.element)
            .putString("z_rarity", creature.rarity)
            .putString("z_color", creature.color)
            .putString("z_eyes", creature.eyes)
            .putString("z_mark", creature.mark)
            .putString("z_gift", creature.gift)
            .putLong("z_born_at", creature.bornAt)
            .putStringSet(COLLECTION, collection)
            .apply()
        saveProfile(context, creature)
        return creature
    }

    private fun profileKey(id: String, field: String) = "creature_${id}_$field"

    private fun saveProfile(context: Context, creature: ZodiacCreature) {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        p.edit()
            .putString(profileKey(creature.id, "species"), creature.species)
            .putString(profileKey(creature.id, "symbol"), creature.symbol)
            .putString(profileKey(creature.id, "element"), creature.element)
            .putString(profileKey(creature.id, "rarity"), creature.rarity)
            .putString(profileKey(creature.id, "color"), creature.color)
            .putString(profileKey(creature.id, "eyes"), creature.eyes)
            .putString(profileKey(creature.id, "mark"), creature.mark)
            .putString(profileKey(creature.id, "gift"), creature.gift)
            .putLong(profileKey(creature.id, "bornAt"), creature.bornAt)
            .apply()
    }

    private fun readProfile(context: Context, id: String): ZodiacCreature? {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val species = p.getString(profileKey(id, "species"), null) ?: return null
        return ZodiacCreature(
            id = id,
            species = species,
            symbol = p.getString(profileKey(id, "symbol"), "✨") ?: "✨",
            element = p.getString(profileKey(id, "element"), "Éter") ?: "Éter",
            rarity = p.getString(profileKey(id, "rarity"), "Común") ?: "Común",
            color = p.getString(profileKey(id, "color"), "Índigo") ?: "Índigo",
            eyes = p.getString(profileKey(id, "eyes"), "Ojos brillantes") ?: "Ojos brillantes",
            mark = p.getString(profileKey(id, "mark"), "Marca estelar") ?: "Marca estelar",
            gift = p.getString(profileKey(id, "gift"), "Aura luminosa") ?: "Aura luminosa",
            bornAt = p.getLong(profileKey(id, "bornAt"), 0L)
        )
    }

    private fun currentSnapshot(context: Context): ZodiacCreature? = getCurrent(context)

    fun getCollection(context: Context): List<ZodiacCreature> {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val ids = p.getStringSet(COLLECTION, emptySet())?.toList().orEmpty()
        val active = currentSnapshot(context)
        if (active != null) saveProfile(context, active)
        return ids.mapNotNull { id -> readProfile(context, id) ?: active?.takeIf { it.id == id } }
            .distinctBy { it.id }
    }

    fun switchActive(context: Context, creatureId: String): Boolean {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val target = readProfile(context, creatureId) ?: return false
        currentSnapshot(context)?.let { saveProfile(context, it) }
        p.edit()
            .putString(CURRENT_ID, target.id)
            .putString("z_species", target.species)
            .putString("z_symbol", target.symbol)
            .putString("z_element", target.element)
            .putString("z_rarity", target.rarity)
            .putString("z_color", target.color)
            .putString("z_eyes", target.eyes)
            .putString("z_mark", target.mark)
            .putString("z_gift", target.gift)
            .putLong("z_born_at", target.bornAt)
            .apply()
        return true
    }

    /** Desbloquea una criatura adicional; requiere nivel 3 y 120 monedas. */
    fun hatchAdditional(context: Context, eggId: String?): Pair<ZodiacCreature?, String> {
        if (!hasCreature(context)) return null to "Primero debe nacer tu primera criatura."
        val stats = PetNeeds.getStats(context)
        if (stats.level < 3) return null to "Necesitas alcanzar el nivel 3 para abrir otro huevo."
        if (stats.coins < 120) return null to "Necesitas 120 monedas estelares para abrir otro huevo."
        val egg = eggs.firstOrNull { it.id == eggId } ?: eggs.random()
        val random = Random(System.currentTimeMillis())
        val roll = random.nextInt(1000)
        val rarity = when {
            roll < 8 -> "Celestial"
            roll < 38 -> "Legendaria"
            roll < 118 -> "Épica"
            roll < 278 -> "Rara"
            roll < 548 -> "Poco común"
            else -> "Común"
        }
        val creature = ZodiacCreature(
            id = UUID.randomUUID().toString(), species = egg.species.random(),
            symbol = egg.symbol, element = egg.element, rarity = rarity,
            color = egg.colors.random(),
            eyes = listOf("Ojos galaxia", "Ojos de cristal", "Ojos brillantes", "Ojos aurora").random(),
            mark = listOf("Estrella en la frente", "Lunas en las mejillas", "Constelación en el lomo", "Runas luminosas").random(),
            gift = egg.gifts.random(), bornAt = System.currentTimeMillis()
        )
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val ids = p.getStringSet(COLLECTION, emptySet())?.toMutableSet() ?: mutableSetOf()
        ids.add(creature.id)
        p.edit().putInt("pet_coins", stats.coins - 120).putStringSet(COLLECTION, ids).apply()
        saveProfile(context, creature)
        return creature to "¡Una nueva criatura se unió a tu colección! Se gastaron 120 monedas."
    }

    fun eggTitles(): List<String> = eggs.map { "${it.symbol} ${it.title} · ${it.element}" }
    fun eggIdAt(index: Int): String? = eggs.getOrNull(index)?.id

    fun collectionCount(context: Context): Int = getCollection(context).size
}
