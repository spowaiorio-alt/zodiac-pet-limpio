
package com.zodiacpet

import kotlin.random.Random

object PetPersonality {

    fun greeting(name: String): String {
        val messages = listOf(
            "¡Hola, $name! ¡Qué alegría verte! 💜",
            "¡Te estaba esperando! ✨",
            "¡Hoy será un día mágico! 🌟",
            "¡Ven a jugar conmigo! 🪐",
            "¡Me encanta estar contigo! 💜"
        )

        return messages.random()
    }

    fun bored(name: String): String {
        val messages = listOf(
            "$name está aburrido. ¡Quiere jugar! 🥺",
            "¡Eh! ¿Jugamos un rato? 🎮",
            "$name necesita un poco de diversión. ✨",
            "¡No te olvides de mí! 💜"
        )

        return messages.random()
    }

    fun affection(name: String): String {
        val messages = listOf(
            "¡$name te quiere mucho! 💜",
            "¡Qué bonitas son tus caricias! ❤️",
            "¡Me haces muy feliz! 🥰",
            "¡Eres mi persona favorita! ✨"
        )

        return messages.random()
    }

    fun levelUp(name: String, stage: String): String {
        return "¡Increíble! ¡$name evolucionó! Ahora es: $stage 🌟"
    }

    fun hungry(name: String): String {
        val messages = listOf(
            "$name tiene hambre. ¿Le das comida? 🍎",
            "¡Tengo pancita vacía! 🥺",
            "¿Hay algo rico para mí? 🍓"
        )

        return messages.random()
    }

    fun sleepy(name: String): String {
        val messages = listOf(
            "$name tiene mucho sueño. 😴",
            "¡Necesito descansar un poquito! 🌙",
            "Zzz... ¡Buenas noches! ✨"
        )

        return messages.random()
    }

    fun gameVictory(name: String): String {
        val messages = listOf(
            "¡Lo logramos, $name! ¡Somos un gran equipo! 🏆💜",
            "¡Qué emoción! ¡Atrapamos todas las estrellas! 🌟",
            "¡Eres increíble! ¡Quiero jugar otra vez! 🎉",
            "¡Nuestra amistad nos da poderes mágicos! ✨"
        )

        return messages.random()
    }

    fun gameDefeat(name: String): String {
        val messages = listOf(
            "¡No te preocupes! La próxima vez lo lograremos, $name. 💜",
            "¡Ha sido divertido! ¡Intentémoslo otra vez! ⭐",
            "¡No te rindas! ¡Creo en ti! 🥰",
            "¡Hasta las estrellas necesitan varios intentos! ✨"
        )

        return messages.random()
    }

    fun randomReaction(): String {
        val reactions = listOf(
            "✨",
            "💜",
            "⭐",
            "🌟",
            "🪐",
            "💕",
            "🌙"
        )

        return reactions[Random.nextInt(reactions.size)]
    }
}
