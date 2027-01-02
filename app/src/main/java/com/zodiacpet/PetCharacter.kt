
package com.zodiacpet

import android.content.Context

data class PetPersonalityType(
    val id: String,
    val name: String,
    val description: String
)

object PetCharacter {

    private const val PREFS = "zodiac_pet_data"
    private const val PERSONALITY_KEY = "pet_personality"

    val personalities = listOf(

        PetPersonalityType(
            "affectionate",
            "Cariñosa 💜",
            "Le encantan las caricias y estar cerca de ti."
        ),

        PetPersonalityType(
            "playful",
            "Juguetona 🎮",
            "Siempre tiene ganas de jugar y divertirse."
        ),

        PetPersonalityType(
            "calm",
            "Tranquila 🌙",
            "Disfruta descansar y vivir sin apuros."
        ),

        PetPersonalityType(
            "curious",
            "Curiosa 🔭",
            "Le encanta explorar y descubrir cosas nuevas."
        ),

        PetPersonalityType(
            "mysterious",
            "Misteriosa ✨",
            "Tiene un espíritu cósmico y reacciones especiales."
        )
    )

    fun getPersonality(context: Context): PetPersonalityType {

        val savedId = context.getSharedPreferences(
            PREFS,
            Context.MODE_PRIVATE
        ).getString(PERSONALITY_KEY, "affectionate")

        return personalities.find {
            it.id == savedId
        } ?: personalities[0]
    }

    fun selectPersonality(
        context: Context,
        personalityId: String
    ): Boolean {

        val exists = personalities.any {
            it.id == personalityId
        }

        if (!exists) return false

        context.getSharedPreferences(
            PREFS,
            Context.MODE_PRIVATE
        ).edit()
            .putString(PERSONALITY_KEY, personalityId)
            .apply()

        return true
    }

    fun getGreeting(context: Context, name: String): String {

        return when (getPersonality(context).id) {

            "affectionate" ->
                "💜 ¡$name está feliz de estar contigo!"

            "playful" ->
                "🎮 ¡$name quiere jugar contigo!"

            "calm" ->
                "🌙 ¡$name disfruta de un momento tranquilo!"

            "curious" ->
                "🔭 ¡$name quiere explorar el universo!"

            "mysterious" ->
                "✨ ¡$name ha descubierto un secreto cósmico!"

            else ->
                "⭐ ¡Hola, $name!"
        }
    }

    /** Frase corta propia de cada especie al recibir una caricia. */
    fun getSpeciesGreeting(context: Context, name: String): String {
        val species = PetZodiac.getCurrent(context)?.species ?: return "¡Gracias por estar aquí! ⭐"
        return when {
            species.contains("Fénix", true) -> "¡Mis plumas brillan cuando estás cerca, $name! 🔥"
            species.contains("Dragón", true) -> "¡Una chispa de alegría para ti, $name! 🐉"
            species.contains("Zorro", true) -> "¡Mira cómo se alegra mi colita, $name! 🦊"
            species.contains("Ballena", true) -> "¡Estoy haciendo burbujas de felicidad, $name! 🫧"
            species.contains("Axolote", true) -> "¡Mis branquias bailan de alegría, $name! 💗"
            species.contains("Conejo", true) -> "¡Te dedico mi saltito más feliz, $name! 🐰"
            species.contains("Ciervo", true) -> "¡Mis astas brillan de alegría al verte, $name! 🌿"
            species.contains("Gato", true) -> "¡Qué gusto verte! Casi puedo ronronear, $name. 🐱"
            species.contains("Búho", true) -> "¡Te vi llegar entre las estrellas, $name! 🦉"
            species.contains("Grifo", true) -> "¡Mis alas están listas para una aventura contigo, $name! 🪽"
            species.contains("Unicornio", true) -> "¡Un destello mágico solo para ti, $name! 🦄"
            species.contains("Tortuga", true) -> "¡Siempre tengo tiempo para compartir contigo, $name! 🐢"
            else -> "¡Me encanta compartir este momento contigo, $name! ✨"
        }
    }

    fun getReaction(context: Context): String {

        val reactions = when (getPersonality(context).id) {

            "affectionate" -> listOf(
                "🥰",
                "💜",
                "💕",
                "😘"
            )

            "playful" -> listOf(
                "🎮",
                "😆",
                "🤩",
                "🎉"
            )

            "calm" -> listOf(
                "😌",
                "🌙",
                "☁️",
                "🪷"
            )

            "curious" -> listOf(
                "👀",
                "🔭",
                "🪐",
                "🌟"
            )

            "mysterious" -> listOf(
                "🔮",
                "🌌",
                "✨",
                "🌠"
            )

            else -> listOf("⭐")
        }

        return reactions.random()
    }
}
