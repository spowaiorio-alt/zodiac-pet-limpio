
package com.zodiacpet

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.graphics.Color
import android.view.Gravity
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import kotlin.random.Random

class MiniGameActivity : Activity() {

    private var starsCaught = 0
    private var timeLeft = 30
    private var gameFinished = false

    private val handler = Handler(Looper.getMainLooper())

    private lateinit var counterText: TextView
    private lateinit var timerText: TextView
    private lateinit var starButton: Button
    private lateinit var infoText: TextView
    private lateinit var playArea: FrameLayout

    private fun getPetName(): String {
        val preferences = getSharedPreferences(
            "zodiac_pet_data",
            MODE_PRIVATE
        )

        return preferences.getString("pet_name", "Compañero")
            ?.takeIf { it.isNotBlank() }
            ?: "Compañero"
    }

    private fun notifyFloatingPet(action: String) {

        val intent = Intent(
            this,
            FloatingPetService::class.java
        ).apply {
            this.action = action
        }

        try {
            startService(intent)
        } catch (e: Exception) {
            Toast.makeText(
                this,
                "No se pudo enviar la reacción a la mascota.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private val timerRunnable = object : Runnable {
        override fun run() {
            if (gameFinished) return

            timeLeft--
            updateTimer()

            if (timeLeft <= 0) {
                loseGame()
            } else {
                handler.postDelayed(this, 1000)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        PetMiniGame.startRound(this)

        createGameScreen()
        updateCounter()

        handler.postDelayed(timerRunnable, 1000)
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    private fun getStarSize(): Int {
        return when {
            starsCaught < 3 -> 85
            starsCaught < 7 -> 65
            else -> 45
        }
    }

    private fun createGameScreen() {

        val gameLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(25, 30, 25, 30)
            setBackgroundColor(Color.rgb(25, 12, 55))
        }

        val title = TextView(this).apply {
            text = "🌌 ATRAPA ESTRELLAS"
            textSize = 27f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        val description = TextView(this).apply {
            text = "¡Atrapa 10 estrellas en 30 segundos!"
            textSize = 16f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(5, 15, 5, 15)
        }

        counterText = TextView(this).apply {
            textSize = 25f
            setTextColor(Color.YELLOW)
            gravity = Gravity.CENTER
            setPadding(10, 10, 10, 10)
        }

        timerText = TextView(this).apply {
            textSize = 23f
            setTextColor(Color.GREEN)
            gravity = Gravity.CENTER
            setPadding(10, 10, 10, 15)
        }

        playArea = FrameLayout(this).apply {
            setBackgroundColor(Color.rgb(42, 23, 78))
        }

        val playAreaParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            dp(320)
        )

        starButton = Button(this).apply {
            text = "⭐"
            textSize = 42f

            setOnClickListener {
                catchStar()
            }
        }

        playArea.addView(
            starButton,
            FrameLayout.LayoutParams(
                dp(85),
                dp(85),
                Gravity.CENTER
            )
        )

        infoText = TextView(this).apply {
            text = "¡Toca la estrella para atraparla!"
            textSize = 17f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(10, 20, 10, 20)
        }

        val closeButton = Button(this).apply {
            text = "VOLVER"
            setOnClickListener {
                finish()
            }
        }

        gameLayout.addView(title)
        gameLayout.addView(description)
        gameLayout.addView(counterText)
        gameLayout.addView(timerText)
        gameLayout.addView(playArea, playAreaParams)
        gameLayout.addView(infoText)
        gameLayout.addView(closeButton)

        setContentView(gameLayout)

        playArea.post {
            moveStar()
        }

        updateTimer()
    }

    private fun catchStar() {

        if (gameFinished) return

        starsCaught++
        updateCounter()

        if (starsCaught >= PetMiniGame.getStarsToWin()) {
            winGame()
            return
        }

        infoText.text = when {
            starsCaught < 3 ->
                "¡Muy bien! ¡Sigue atrapando estrellas!"

            starsCaught < 7 ->
                "¡Ahora son más pequeñas! ✨"

            else ->
                "¡Último esfuerzo! ¡Son diminutas! 🌟"
        }

        starButton.text = listOf(
            "⭐",
            "🌟",
            "✨",
            "💫"
        ).random()

        moveStar()
    }

    private fun moveStar() {

        playArea.post {

            if (gameFinished) return@post

            val size = dp(getStarSize())

            val maxX = (playArea.width - size).coerceAtLeast(0)
            val maxY = (playArea.height - size).coerceAtLeast(0)

            val randomX = Random.nextInt(maxX + 1)
            val randomY = Random.nextInt(maxY + 1)

            val params = FrameLayout.LayoutParams(
                size,
                size
            )

            params.leftMargin = randomX
            params.topMargin = randomY

            starButton.layoutParams = params
        }
    }

    private fun updateCounter() {
        counterText.text =
            "⭐ $starsCaught / ${PetMiniGame.getStarsToWin()}"
    }

    private fun updateTimer() {

        timerText.text = "⏱️ Tiempo: $timeLeft segundos"

        timerText.setTextColor(
            if (timeLeft <= 10) Color.RED else Color.GREEN
        )
    }

    private fun winGame() {

        if (gameFinished) return

        gameFinished = true
        handler.removeCallbacks(timerRunnable)

        starButton.isEnabled = false

        val reward = PetMiniGame.completeRound(
            this,
            starsCaught
        )

        if (reward != null) {
            PetBond.record(this, "Victoria en Atrapa Estrellas")

            val progressUpdate = PetProgress.recordAction(this, PetProgress.GAME_WIN)
            val progressMessages = buildList {
                progressUpdate.completedMissions.forEach { add("Misión completada: $it") }
                progressUpdate.unlockedAchievements.forEach { add("Logro desbloqueado: $it") }
            }

            val petMessage = PetPersonality.gameVictory(getPetName())

            infoText.text =
                "$petMessage\n\n" +
                "+${reward.coins} monedas ⭐\n" +
                "+${reward.experience} experiencia ✨\n" +
                "+${reward.happiness} felicidad 💜" +
                if (progressMessages.isNotEmpty()) "\n\n" + progressMessages.joinToString("\n") else ""

            starButton.text = "🏆"

            notifyFloatingPet(
                FloatingPetService.ACTION_GAME_VICTORY
            )

            Toast.makeText(
                this,
                "¡Has ganado 12 monedas estelares!",
                Toast.LENGTH_LONG
            ).show()

        } else {
            infoText.text = "Esta partida ya fue completada."
            starButton.text = "🏆"
        }
    }

    private fun loseGame() {

        if (gameFinished) return

        gameFinished = true
        handler.removeCallbacks(timerRunnable)

        starButton.isEnabled = false
        starButton.text = "⌛"

        val petMessage = PetPersonality.gameDefeat(getPetName())

        infoText.text =
            "$petMessage\n\n" +
            "Atrapaste $starsCaught estrellas.\n" +
            "¡Inténtalo otra vez! 💜"

        notifyFloatingPet(
            FloatingPetService.ACTION_GAME_DEFEAT
        )

        Toast.makeText(
            this,
            "¡Se terminó el tiempo!",
            Toast.LENGTH_LONG
        ).show()
    }

    override fun onDestroy() {
        handler.removeCallbacks(timerRunnable)
        super.onDestroy()
    }
}
