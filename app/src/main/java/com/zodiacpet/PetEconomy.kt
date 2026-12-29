package com.zodiacpet

import android.content.Context

/** Economía local: monedas comunes y gemas gratuitas. Las compras reales quedan fuera de esta fase. */
object PetEconomy {
    private const val PREFS = "zodiac_pet_data"
    private const val COINS = "pet_coins"
    private const val GEMS = "player_gems"
    private const val OWNED_COSMETICS = "owned_gem_cosmetics"
    private const val EQUIPPED_COSMETIC_PREFIX = "creature_"

    data class Wallet(val coins: Int, val gems: Int)
    data class Cosmetic(val id: String, val name: String, val description: String, val price: Int, val glyph: String)

    val cosmetics = listOf(
        Cosmetic("aura_stardust", "Aura de polvo estelar", "Pequeñas estrellas rodean a tu criatura.", 5, "✨"),
        Cosmetic("aura_moonlight", "Aura de luz lunar", "Un resplandor plateado y sereno.", 8, "🌙"),
        Cosmetic("aura_comet", "Estela de cometa", "Una chispa brillante acompaña cada movimiento.", 10, "☄️")
    )

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun wallet(context: Context): Wallet {
        val p = prefs(context)
        return Wallet(p.getInt(COINS, 20).coerceAtLeast(0), p.getInt(GEMS, 0).coerceAtLeast(0))
    }

    @Synchronized
    fun addCoins(context: Context, amount: Int): Boolean {
        if (amount <= 0) return false
        val p = prefs(context)
        val current = p.getInt(COINS, 20).coerceAtLeast(0)
        return p.edit().putInt(COINS, (current.toLong() + amount).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()).commit()
    }

    @Synchronized
    fun addGems(context: Context, amount: Int): Boolean {
        if (amount <= 0) return false
        val p = prefs(context)
        val current = p.getInt(GEMS, 0).coerceAtLeast(0)
        return p.edit().putInt(GEMS, (current.toLong() + amount).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()).commit()
    }

    @Synchronized
    fun buyCosmetic(context: Context, id: String): Boolean {
        val item = cosmetics.firstOrNull { it.id == id } ?: return false
        val p = prefs(context)
        val owned = p.getStringSet(OWNED_COSMETICS, emptySet())?.toMutableSet() ?: mutableSetOf()
        if (id in owned) return false
        val gems = p.getInt(GEMS, 0).coerceAtLeast(0)
        if (gems < item.price) return false
        owned.add(id)
        return p.edit().putInt(GEMS, gems - item.price).putStringSet(OWNED_COSMETICS, owned).commit()
    }

    fun ownedCosmetics(context: Context): Set<String> =
        prefs(context).getStringSet(OWNED_COSMETICS, emptySet())?.toSet() ?: emptySet()

    private fun equippedKey(context: Context): String? {
        val creatureId = PetZodiac.getCurrent(context)?.id ?: return null
        return "${EQUIPPED_COSMETIC_PREFIX}${creatureId}_equipped_cosmetic"
    }

    /** Equipa un cosmético únicamente en la criatura activa. */
    @Synchronized
    fun equipCosmetic(context: Context, id: String?): Boolean {
        val key = equippedKey(context) ?: return false
        if (id != null && (id !in ownedCosmetics(context) || cosmetics.none { it.id == id })) return false
        return prefs(context).edit().putString(key, id ?: "").commit()
    }

    fun equippedCosmetic(context: Context): Cosmetic? {
        val key = equippedKey(context) ?: return null
        val id = prefs(context).getString(key, "") ?: ""
        return cosmetics.firstOrNull { it.id == id && it.id in ownedCosmetics(context) }
    }
}
