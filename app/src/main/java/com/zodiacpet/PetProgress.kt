
package com.zodiacpet

import android.content.Context
import java.time.LocalDate

data class DailyMission(
    val id: String,
    val title: String,
    val description: String,
    val target: Int,
    val progress: Int,
    val coinsReward: Int,
    val experienceReward: Int,
    val completed: Boolean
)

data class PetAchievement(
    val id: String,
    val title: String,
    val description: String,
    val progress: Int,
    val target: Int,
    val completed: Boolean
)

data class ProgressUpdate(
    val completedMissions: List<String>,
    val unlockedAchievements: List<String>,
    val coinsEarned: Int,
    val experienceEarned: Int
)

object PetProgress {

    const val FEED = "feed"
    const val PLAY = "play"
    const val PET = "pet"
    const val SLEEP = "sleep"
    const val GAME_WIN = "game_win"
    const val EXPLORE = "explore"

    private const val PREFS = "zodiac_pet_data"
    private const val DAILY_DATE = "progress_daily_date"

    private data class MissionDefinition(
        val id: String,
        val title: String,
        val description: String,
        val action: String,
        val target: Int,
        val coins: Int,
        val experience: Int
    )

    private data class AchievementDefinition(
        val id: String,
        val title: String,
        val description: String,
        val counter: String,
        val target: Int,
        val coins: Int,
        val experience: Int
    )

    private val missions = listOf(
        MissionDefinition(
            "feed_once",
            "Pequeño chef",
            "Alimenta a tu mascota una vez.",
            FEED,
            1,
            5,
            5
        ),
        MissionDefinition(
            "pet_three",
            "Mucho cariño",
            "Acaricia a tu mascota tres veces.",
            PET,
            3,
            8,
            8
        ),
        MissionDefinition(
            "play_once",
            "Hora de jugar",
            "Juega una vez con tu mascota.",
            PLAY,
            1,
            8,
            10
        ),
        MissionDefinition(
            "sleep_once",
            "Dulces sueños",
            "Ayuda a tu mascota a descansar.",
            SLEEP,
            1,
            5,
            5
        ),
        MissionDefinition(
            "explore_once",
            "Explorador zodiacal",
            "Completa una expedición en un planeta.",
            EXPLORE,
            1,
            10,
            12
        ),
        MissionDefinition(
            "win_once",
            "Cazador de estrellas",
            "Gana una partida de Atrapa Estrellas.",
            GAME_WIN,
            1,
            12,
            15
        )
    )

    private val achievements = listOf(
        AchievementDefinition(
            "first_feed",
            "Primera comida",
            "Alimenta a tu mascota por primera vez.",
            FEED,
            1,
            10,
            10
        ),
        AchievementDefinition(
            "feed_master",
            "Chef celestial",
            "Alimenta a tu mascota diez veces.",
            FEED,
            10,
            25,
            20
        ),
        AchievementDefinition(
            "first_play",
            "Comienza la aventura",
            "Juega por primera vez.",
            PLAY,
            1,
            10,
            10
        ),
        AchievementDefinition(
            "play_master",
            "Gran aventurero",
            "Juega diez veces.",
            PLAY,
            10,
            30,
            25
        ),
        AchievementDefinition(
            "loving_friend",
            "Amigo inseparable",
            "Acaricia a tu mascota veinticinco veces.",
            PET,
            25,
            25,
            20
        ),
        AchievementDefinition(
            "first_expedition",
            "Primer viaje",
            "Explora tu primer planeta.",
            EXPLORE,
            1,
            15,
            15
        ),
        AchievementDefinition(
            "planet_hopper",
            "Viajero de mundos",
            "Completa diez expediciones.",
            EXPLORE,
            10,
            40,
            35
        ),
        AchievementDefinition(
            "first_victory",
            "Primera victoria",
            "Gana tu primera partida.",
            GAME_WIN,
            1,
            15,
            15
        ),
        AchievementDefinition(
            "star_champion",
            "Campeón estelar",
            "Gana diez partidas.",
            GAME_WIN,
            10,
            50,
            50
        ),
        AchievementDefinition(
            "master_explorer",
            "Cartógrafo cósmico",
            "Completa veinticinco expediciones.",
            EXPLORE,
            25,
            75,
            60
        ),
        AchievementDefinition(
            "gentle_guardian",
            "Guardián de los sueños",
            "Ayuda a tu criatura a descansar diez veces.",
            SLEEP,
            10,
            35,
            30
        ),
        AchievementDefinition(
            "star_caretaker",
            "Cuidador celestial",
            "Alimenta a tu criatura cincuenta veces.",
            FEED,
            50,
            60,
            45
        )
    )

    private fun prefs(context: Context) =
        context.getSharedPreferences(
            PREFS,
            Context.MODE_PRIVATE
        )

    private fun today(): String {
        return LocalDate.now().toString()
    }

    private fun prepareNewDay(context: Context) {

        val p = prefs(context)
        val currentDate = today()

        if (p.getString(DAILY_DATE, "") != currentDate) {

            val editor = p.edit()
            editor.putString(DAILY_DATE, currentDate)

            for (mission in missions) {
                editor.putBoolean(
                    "mission_${mission.id}_$currentDate",
                    false
                )
            }

            editor.apply()
        }
    }

    private fun dailyCount(
        context: Context,
        action: String
    ): Int {

        prepareNewDay(context)

        return prefs(context).getInt(
            "daily_${today()}_$action",
            0
        )
    }

    fun getDailyMissions(context: Context): List<DailyMission> {

        prepareNewDay(context)

        val p = prefs(context)
        val date = today()

        return missions.map { mission ->

            val progress = dailyCount(
                context,
                mission.action
            ).coerceAtMost(mission.target)

            val completed = p.getBoolean(
                "mission_${mission.id}_$date",
                false
            )

            DailyMission(
                id = mission.id,
                title = mission.title,
                description = mission.description,
                target = mission.target,
                progress = progress,
                coinsReward = mission.coins,
                experienceReward = mission.experience,
                completed = completed
            )
        }
    }

    fun getAchievements(context: Context): List<PetAchievement> {

        val p = prefs(context)

        return achievements.map { achievement ->

            val progress = p.getInt(
                "total_${achievement.counter}",
                0
            ).coerceAtMost(achievement.target)

            val completed = p.getBoolean(
                "achievement_${achievement.id}",
                false
            )

            PetAchievement(
                id = achievement.id,
                title = achievement.title,
                description = achievement.description,
                progress = progress,
                target = achievement.target,
                completed = completed
            )
        }
    }

    @Synchronized
    fun recordAction(
        context: Context,
        action: String,
        amount: Int = 1
    ): ProgressUpdate {

        if (amount <= 0) {
            return ProgressUpdate(
                emptyList(),
                emptyList(),
                0,
                0
            )
        }

        if (action !in listOf(
                FEED,
                PLAY,
                PET,
                SLEEP,
                GAME_WIN,
                EXPLORE
            )
        ) {
            return ProgressUpdate(
                emptyList(),
                emptyList(),
                0,
                0
            )
        }

        prepareNewDay(context)
        PetWeeklyEvent.recordAction(context, action, amount)

        val p = prefs(context)
        val date = today()

        val dailyKey = "daily_${date}_$action"
        val totalKey = "total_$action"
        val creatureId = p.getString("zodiac_creature_id", null)
        val creatureTotalKey = creatureId?.let { "creature_${it}_total_$action" }

        val newDailyCount = p.getInt(dailyKey, 0) + amount
        val newTotalCount = p.getInt(totalKey, 0) + amount
        val editor = p.edit()
            .putInt(dailyKey, newDailyCount)
            .putInt(totalKey, newTotalCount)
        if (!creatureTotalKey.isNullOrBlank()) {
            editor.putInt(creatureTotalKey, p.getInt(creatureTotalKey, 0) + amount)
        }
        editor.apply()

        val completedMissions = mutableListOf<String>()
        val unlockedAchievements = mutableListOf<String>()

        var coinsEarned = 0
        var experienceEarned = 0

        val missionEditor = p.edit()

        for (mission in missions) {

            if (mission.action != action) continue

            val completionKey =
                "mission_${mission.id}_$date"

            val alreadyCompleted =
                p.getBoolean(completionKey, false)

            if (
                !alreadyCompleted &&
                newDailyCount >= mission.target
            ) {

                missionEditor.putBoolean(
                    completionKey,
                    true
                )

                completedMissions.add(mission.title)

                coinsEarned += mission.coins
                experienceEarned += mission.experience
            }
        }

        missionEditor.apply()

        val achievementEditor = p.edit()

        for (achievement in achievements) {

            if (achievement.counter != action) continue

            val completionKey =
                "achievement_${achievement.id}"

            val alreadyUnlocked =
                p.getBoolean(completionKey, false)

            if (
                !alreadyUnlocked &&
                newTotalCount >= achievement.target
            ) {

                achievementEditor.putBoolean(
                    completionKey,
                    true
                )

                unlockedAchievements.add(
                    achievement.title
                )

                coinsEarned += achievement.coins
                experienceEarned += achievement.experience
            }
        }

        achievementEditor.apply()

        if (coinsEarned > 0) {

            val currentCoins =
                p.getInt("pet_coins", 20)

            p.edit()
                .putInt(
                    "pet_coins",
                    currentCoins + coinsEarned
                )
                .apply()
        }

        if (experienceEarned > 0) {
            PetNeeds.addExperience(
                context,
                experienceEarned
            )
        }

        return ProgressUpdate(
            completedMissions = completedMissions,
            unlockedAchievements = unlockedAchievements,
            coinsEarned = coinsEarned,
            experienceEarned = experienceEarned
        )
    }

    fun getTotalActions(
        context: Context,
        action: String
    ): Int {
        val p = prefs(context)
        val creatureId = p.getString("zodiac_creature_id", null)
        val key = creatureId?.let { "creature_${it}_total_$action" } ?: "total_$action"
        return p.getInt(key, 0)
    }

    fun getCompletedMissions(context: Context): Int {
        return getDailyMissions(context)
            .count { it.completed }
    }

    fun getUnlockedAchievements(context: Context): Int {
        return getAchievements(context)
            .count { it.completed }
    }
}
