package com.zodiacpet

import android.content.Context

/** Evoluciones persistentes: la rama depende de la forma de cuidar a la criatura. */
data class PetEvolutionState(
    val stage: Int,
    val branchId: String,
    val title: String,
    val emblem: String,
    val description: String
)

object PetEvolution {
    private const val PREFS = "zodiac_pet_data"
    private const val STAGE_KEY = "evolution_stage"
    private const val BRANCH_KEY = "evolution_branch"

    fun getState(context: Context, creature: ZodiacCreature, level: Int): PetEvolutionState {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val stageKey = "${STAGE_KEY}_${creature.id}"
        val branchKey = "${BRANCH_KEY}_${creature.id}"
        val stage = when {
            level >= 4 -> 4
            level >= 3 -> 3
            level >= 2 -> 2
            else -> 1
        }

        // La rama se decide una sola vez al alcanzar el nivel 3 y no vuelve a cambiar.
        var branch = prefs.getString(branchKey, null)
        if (branch == null && prefs.getString("zodiac_creature_id", null) == creature.id) {
            branch = prefs.getString(BRANCH_KEY, null)
        }
        if (stage >= 3 && branch.isNullOrBlank()) {
            val affection = PetProgress.getTotalActions(context, PetProgress.PET)
            val play = PetProgress.getTotalActions(context, PetProgress.PLAY)
            val feeding = PetProgress.getTotalActions(context, PetProgress.FEED)
            val exploring = PetProgress.getTotalActions(context, PetProgress.EXPLORE)
            val victories = PetProgress.getTotalActions(context, PetProgress.GAME_WIN)
            val sleeping = PetProgress.getTotalActions(context, PetProgress.SLEEP)
            // Se evalúan hábitos reales; las ramas elementales siguen siendo el desempate.
            branch = when {
                affection >= maxOf(play, feeding, exploring, victories, sleeping) + 2 -> "guardian"
                exploring >= maxOf(affection, play, feeding, victories, sleeping) + 2 -> "star_seeker"
                feeding >= maxOf(affection, play, exploring, victories, sleeping) + 2 -> "nurturer"
                victories >= maxOf(affection, play, feeding, exploring, sleeping) + 2 -> "champion"
                sleeping >= maxOf(affection, play, feeding, exploring, victories) + 2 -> "dreamkeeper"
                play >= affection + 2 -> "adventurer"
                creature.element.equals("Fuego", true) -> "flame"
                creature.element.equals("Agua", true) -> "tide"
                creature.element.equals("Tierra", true) -> "grove"
                creature.element.equals("Aire", true) -> "breeze"
                else -> "cosmic"
            }
            prefs.edit().putString(branchKey, branch).apply()
        }

        val safeBranch = branch ?: "cosmic"
        val details = when (safeBranch) {
            "guardian" -> Triple("Guardián del vínculo", "💖", "Una evolución nacida del cariño y las caricias.")
            "adventurer" -> Triple("Explorador estelar", "🚀", "Una evolución nacida de los juegos y aventuras.")
            "star_seeker" -> Triple("Navegante de constelaciones", "🔭", "Su curiosidad y sus expediciones abrieron caminos entre las estrellas.")
            "nurturer" -> Triple("Guardián de la vida", "🌱", "Su dedicación a los cuidados despertó una energía protectora.")
            "champion" -> Triple("Campeón astral", "🏆", "Sus victorias y desafíos forjaron un espíritu indomable.")
            "dreamkeeper" -> Triple("Soñador lunar", "🌙", "El descanso y la serenidad despertaron su poder interior.")
            "flame" -> Triple("Dragón de supernova", "🔥", "Su energía de fuego despierta una forma radiante.")
            "tide" -> Triple("Oráculo de mareas", "🌊", "Su energía de agua fluye en una forma serena.")
            "grove" -> Triple("Espíritu del bosque", "🌿", "Su energía de tierra florece con fuerza.")
            "breeze" -> Triple("Alma de aurora", "🌬️", "Su energía de aire se vuelve ligera y veloz.")
            else -> Triple("Viajero cósmico", "🌌", "Su esencia zodiacal alcanza una nueva dimensión.")
        }
        val title = when (stage) {
            1 -> "Semilla cósmica"
            2 -> "Despertar estelar"
            3 -> details.first
            else -> "${details.first} supremo"
        }
        val emblem = when (stage) {
            1 -> "✦"
            2 -> "✨"
            3 -> details.second
            else -> "🌟"
        }
        val description = when (stage) {
            1 -> "Tu criatura está creciendo."
            2 -> "Su primera evolución ha despertado."
            else -> details.third
        }
        val previousStage = prefs.getInt(stageKey, 0)
        prefs.edit().putInt(stageKey, stage).apply()
        if (stage > previousStage && previousStage > 0) {
            PetMemoryAlbum.add(
                context,
                creature.id,
                "¡${creature.species} alcanzó una nueva evolución: $title! $emblem"
            )
        }
        return PetEvolutionState(stage, safeBranch, title, emblem, description)
    }
}
