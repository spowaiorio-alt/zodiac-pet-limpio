package com.zodiacpet

import android.content.Context

/** Estado emocional combinado: necesidades reales + temperamento elegido por el jugador. */
object PetMood {

    fun getMessage(context: Context, name: String): String {
        val stats = PetNeeds.getStats(context)
        val personality = PetCharacter.getPersonality(context).id

        return when {
            PetTime.isNight() || stats.energy < 20 -> when (personality) {
                "playful" -> "😴 ¡Hasta los más juguetones necesitan descansar!"
                "curious" -> "🌙 $name quiere dormir para soñar con nuevos mundos."
                else -> "😴 ¡$name está agotado! Necesita descansar."
            }
            stats.hunger < 25 -> when (personality) {
                "calm" -> "🌙 $name tiene hambre y necesita una comida tranquila."
                "playful" -> "🍓 ¡Pausa para recargar energía! $name tiene hambre."
                else -> "🍎 ¡$name tiene mucha hambre! ¿Puedes darle algo rico?"
            }
            stats.affection < 25 -> "💜 ¡$name necesita cariño! Acércate y dale unas caricias."
            stats.happiness < 25 -> when (personality) {
                "mysterious" -> "🌌 Una pequeña nube cubre la luz de $name."
                "calm" -> "🌧️ $name necesita compañía y un momento de calma."
                else -> "🥺 ¡$name está un poquito triste! Quiere jugar contigo."
            }
            stats.hunger < 45 -> "🍎 ¡$name tiene un poquito de hambre!"
            stats.energy < 45 -> "🌙 ¡$name empieza a tener sueño!"
            stats.happiness < 45 -> when (personality) {
                "playful" -> "🎮 ¡$name busca una aventura divertida!"
                "curious" -> "🔭 $name quiere descubrir algo nuevo."
                else -> "✨ ¡$name quiere compartir un momento contigo!"
            }
            else -> when (personality) {
                "affectionate" -> listOf("💜 ¡$name está feliz de estar a tu lado!", "🥰 ¡$name te manda mucho cariño!", "💕 ¡Tu compañía ilumina a $name!")
                "playful" -> listOf("🎮 ¡$name está listo para jugar!", "🤩 ¡A $name le sobra energía para una aventura!", "🎉 ¡$name quiere divertirse contigo!")
                "calm" -> listOf("🌙 $name disfruta de la tranquilidad contigo.", "🪷 ¡$name está en paz y se siente protegido!", "☁️ Un momento sereno para $name.")
                "curious" -> listOf("🔭 ¡$name está buscando nuevos secretos!", "🪐 $name sueña con explorar otro planeta.", "✨ ¡Hay algo nuevo que descubrir!")
                "mysterious" -> listOf("🔮 ¡$name percibe una energía cósmica!", "🌌 Las estrellas tienen un mensaje para $name.", "🌠 ¡Una pequeña sorpresa podría aparecer!")
                else -> listOf("🌟 ¡$name está feliz de estar contigo!", "💜 ¡$name te quiere muchísimo!", "🪐 ¡$name disfruta de su aventura cósmica!")
            }.random()
        }
    }

    fun getMood(context: Context): String {
        val stats = PetNeeds.getStats(context)
        val personality = PetCharacter.getPersonality(context).id
        return when {
            PetTime.isNight() || stats.energy < 20 -> "Cansado 😴"
            stats.hunger < 25 -> "Hambriento 🍎"
            stats.affection < 25 -> "Necesita cariño 💜"
            stats.happiness < 25 -> "Triste 🥺"
            stats.hunger < 45 -> "Con hambre 🍎"
            stats.energy < 45 -> "Con sueño 🌙"
            stats.happiness < 45 -> when (personality) {
                "playful" -> "Busca jugar 🎮"
                "curious" -> "Curioso 🔭"
                else -> "Aburrido ✨"
            }
            else -> when (personality) {
                "affectionate" -> "Cariñoso 💜"
                "playful" -> "Juguetón 🎮"
                "calm" -> "Tranquilo 🌙"
                "curious" -> "Curioso 🔭"
                "mysterious" -> "Enigmático 🔮"
                else -> "Feliz 😊"
            }
        }
    }
}
