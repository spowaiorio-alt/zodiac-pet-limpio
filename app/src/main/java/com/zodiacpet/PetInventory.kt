
package com.zodiacpet

import android.content.Context

data class InventoryStats(
    val food: Int,
    val toys: Int,
    val crystals: Int
)

object PetInventory {

    private const val PREFS = "zodiac_pet_data"

    private const val FOOD = "inventory_food"
    private const val TOYS = "inventory_toys"
    private const val CRYSTALS = "inventory_crystals"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun getInventory(context: Context): InventoryStats {
        val p = prefs(context)

        return InventoryStats(
            food = p.getInt(FOOD, 0),
            toys = p.getInt(TOYS, 0),
            crystals = p.getInt(CRYSTALS, 0)
        )
    }

    private fun buyItem(
        context: Context,
        price: Int,
        itemKey: String
    ): Boolean {

        val p = prefs(context)
        val coins = p.getInt("pet_coins", 20)

        if (coins < price) return false

        p.edit()
            .putInt("pet_coins", coins - price)
            .putInt(itemKey, p.getInt(itemKey, 0) + 1)
            .apply()

        return true
    }

    fun buyFood(context: Context): Boolean {
        return buyItem(context, 5, FOOD)
    }

    fun buyToy(context: Context): Boolean {
        return buyItem(context, 8, TOYS)
    }

    fun buyCrystal(context: Context): Boolean {
        return buyItem(context, 6, CRYSTALS)
    }

    fun useFood(context: Context): Boolean {
        val p = prefs(context)
        val quantity = p.getInt(FOOD, 0)
        if (quantity <= 0) return false
        p.edit().putInt(FOOD, quantity - 1).apply()
        PetNeeds.applyEffects(context, hunger = 30, happiness = 3, experience = 5)
        return true
    }

    fun useToy(context: Context): Boolean {
        val p = prefs(context)
        val quantity = p.getInt(TOYS, 0)
        if (quantity <= 0) return false
        p.edit().putInt(TOYS, quantity - 1).apply()
        PetNeeds.applyEffects(context, happiness = 25, affection = 5, energy = -5, experience = 12)
        return true
    }

    fun useCrystal(context: Context): Boolean {
        val p = prefs(context)
        val quantity = p.getInt(CRYSTALS, 0)
        if (quantity <= 0) return false
        p.edit().putInt(CRYSTALS, quantity - 1).apply()
        PetNeeds.applyEffects(context, energy = 35)
        return true
    }
}
