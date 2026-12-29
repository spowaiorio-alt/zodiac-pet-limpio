package com.zodiacpet

import android.content.Context
import java.util.Calendar

/** Ciclo ambiental local: cambia según la hora del dispositivo, sin tareas en segundo plano. */
object PetTime {
    private const val PREFS = "zodiac_pet_data"
    private const val REDUCED_EFFECTS = "environment_reduced_effects"
    private const val ACTIVE_PLANET = "environment_active_planet"

    fun getPeriod(): String = when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
        in 5..7 -> "Amanecer"
        in 8..16 -> "Día"
        in 17..20 -> "Atardecer"
        else -> "Noche"
    }

    fun isNight(): Boolean = getPeriod() == "Noche"

    fun getSkySymbol(): String = when (getPeriod()) {
        "Amanecer" -> "🌅"
        "Día" -> "☀️"
        "Atardecer" -> "🌇"
        else -> "🌙"
    }

    fun getGreeting(): String = when (getPeriod()) {
        "Amanecer" -> "🌅 ¡Está amaneciendo! Un nuevo día mágico comienza."
        "Día" -> "☀️ ¡Buenos días! Hoy será un día mágico."
        "Atardecer" -> "🌇 El cielo se tiñe de colores. ¡Qué hermoso atardecer!"
        else -> "🌙 ¡Buenas noches! Es hora de descansar."
    }

    fun getAppearance(): String = "${getSkySymbol()}\n✨"

    fun getMessage(): String = when (getPeriod()) {
        "Amanecer" -> listOf("¡Despertamos con el sol! 🌅", "El cielo empieza a brillar. ✨").random()
        "Día" -> listOf("¡Qué hermoso día! ☀️", "¡Vamos a jugar! 🎮", "¡Tengo energía para aventuras! 🪐").random()
        "Atardecer" -> listOf("Me encanta ver los colores del cielo. 🌇", "Pronto aparecerán las estrellas. ✨").random()
        else -> listOf("¡Qué noche tan hermosa! 🌙", "Las estrellas me dan sueño. ✨", "Me encanta mirar el cielo nocturno. 🌌").random()
    }

    fun isReducedEffects(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(REDUCED_EFFECTS, false)

    fun setReducedEffects(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(REDUCED_EFFECTS, enabled).apply()
    }

    fun getActivePlanetName(context: Context): String {
        val id = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(ACTIVE_PLANET, "luminara") ?: "luminara"
        return PetUniverse.planets.firstOrNull { it.id == id }?.name ?: "Luminara"
    }

    fun getActivePlanetSymbol(context: Context): String {
        val id = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(ACTIVE_PLANET, "luminara") ?: "luminara"
        return PetUniverse.planets.firstOrNull { it.id == id }?.symbol ?: "🌟"
    }

    fun setActivePlanet(context: Context, planetId: String) {
        if (PetUniverse.planets.any { it.id == planetId }) {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(ACTIVE_PLANET, planetId).apply()
        }
    }
}
