
package com.zodiacpet

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.view.Gravity
import android.view.MotionEvent
import android.view.WindowManager
import android.widget.Toast
import kotlin.random.Random
import kotlin.math.abs

class FloatingPetService : Service() {

    companion object {
        const val ACTION_GAME_VICTORY =
            "com.zodiacpet.GAME_VICTORY"

        const val ACTION_GAME_DEFEAT =
            "com.zodiacpet.GAME_DEFEAT"
    }

    private lateinit var windowManager: WindowManager
    private lateinit var petView: ZodiacPetView
    private lateinit var params: WindowManager.LayoutParams

    private val handler = Handler(Looper.getMainLooper())

    private var positionX = 80
    private var positionY = 250

    private var movingX = 2
    private var movingY = 2

    private var dragging = false
    private var downX = 0f
    private var downY = 0f
    private var lastTouchX = 0f
    private var lastTouchY = 0f

    private var lastInteraction = System.currentTimeMillis()
    private var lastBoredMessage = 0L
    private var lastMoodMessage = 0L
    private var lastMood = ""

    private var lastKnownLevel = -1
    private var lastEvolutionKey: String? = null
    private var lastPeriod = ""

    private var lastHunger = -1
    private var lastEnergy = -1
    private var lastHappiness = -1
    private var lastAffection = -1

    private var activePersonality = "affectionate"
    private var reactionActive = false

    private val petName: String
        get() = getSharedPreferences(
            "zodiac_pet_data",
            MODE_PRIVATE
        ).getString("pet_name", "Compañero") ?: "Compañero"

    private val reactionResetTask = Runnable {
        reactionActive = false

        if (::petView.isInitialized) {
            updatePetAppearance()
        }
    }

    private val movementTask = object : Runnable {
        override fun run() {
            if (!dragging && ::petView.isInitialized) {
                movePet()
            }
            handler.postDelayed(this, 45)
        }
    }

    private val appearanceTask = object : Runnable {
        override fun run() {
            if (::petView.isInitialized) {
                updatePetAppearance()
            }
            handler.postDelayed(this, 5000)
        }
    }

    private val personalityTask = object : Runnable {
        override fun run() {
            checkPersonality()
            handler.postDelayed(this, 5000)
        }
    }

    private val lifeAnimationTask = object : Runnable {
        override fun run() {
            if (::petView.isInitialized && !dragging && !reactionActive && !PetTime.isReducedEffects(this@FloatingPetService)) {
                when (activePersonality) {
                    "playful" -> when (Random.nextInt(100)) {
                        in 0..10 -> blinkPet()
                        in 11..25 -> breathePet()
                        in 26..55 -> elementalIdle()
                        else -> speciesIdle()
                    }
                    "calm" -> when (Random.nextInt(100)) {
                        in 0..20 -> blinkPet()
                        in 21..70 -> breathePet()
                        in 71..85 -> elementalIdle()
                        else -> speciesIdle()
                    }
                    "curious" -> when (Random.nextInt(100)) {
                        in 0..20 -> blinkPet()
                        in 21..35 -> breathePet()
                        in 36..60 -> elementalIdle()
                        else -> speciesIdle()
                    }
                    "mysterious" -> when (Random.nextInt(100)) {
                        in 0..15 -> blinkPet()
                        in 16..30 -> breathePet()
                        in 31..70 -> elementalIdle()
                        else -> speciesIdle()
                    }
                    else -> when (Random.nextInt(100)) {
                        in 0..34 -> blinkPet()
                        in 35..59 -> breathePet()
                        in 60..79 -> elementalIdle()
                        else -> speciesIdle()
                    }
                }
            }

            handler.postDelayed(
                this,
                if (PetTime.isReducedEffects(this@FloatingPetService)) 15000L else Random.nextLong(3500, 6501)
            )
        }
    }

    override fun onCreate() {
        super.onCreate()

        createNotificationChannel()
        startForeground(1, createNotification())

        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        activePersonality =
            PetCharacter.getPersonality(this).id

        setInitialMovement()

        lastPeriod = PetTime.getPeriod()

        createPet()
        updatePetAppearance()

        handler.post(movementTask)
        handler.post(appearanceTask)
        handler.post(personalityTask)
        handler.postDelayed(lifeAnimationTask, 2500)
    }

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        when (intent?.action) {

            ACTION_GAME_VICTORY -> {
                reactToVictory()
            }

            ACTION_GAME_DEFEAT -> {
                reactToDefeat()
            }
        }

        return START_STICKY
    }

    private fun reactToVictory() {

        if (!::petView.isInitialized) return

        lastInteraction = System.currentTimeMillis()

        activePersonality =
            PetCharacter.getPersonality(this).id

        reactionActive = true

        handler.removeCallbacks(reactionResetTask)

        petView.setReaction("excited")

        celebratePet()

        showMessage(
            PetPersonality.gameVictory(petName)
        )

        handler.postDelayed(reactionResetTask, 3500)
    }

    private fun reactToDefeat() {

        if (!::petView.isInitialized) return

        lastInteraction = System.currentTimeMillis()

        reactionActive = true

        handler.removeCallbacks(reactionResetTask)

        petView.setReaction("sad")

        encouragePet()

        showMessage(
            PetPersonality.gameDefeat(petName)
        )

        handler.postDelayed(reactionResetTask, 3500)
    }

    private fun createPet() {

        petView = ZodiacPetView(this).apply {
            elevation = 12f
            contentDescription = "Mascota $petName"
        }

        params = WindowManager.LayoutParams(
            160,
            160,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                @Suppress("DEPRECATION")
                WindowManager.LayoutParams.TYPE_PHONE
            },
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = positionX
            y = positionY
        }

        petView.setOnTouchListener { _, event ->

            when (event.action) {

                MotionEvent.ACTION_DOWN -> {
                    dragging = true

                    downX = event.rawX
                    downY = event.rawY

                    lastTouchX = event.rawX
                    lastTouchY = event.rawY

                    true
                }

                MotionEvent.ACTION_MOVE -> {

                    val deltaX = (event.rawX - lastTouchX).toInt()
                    val deltaY = (event.rawY - lastTouchY).toInt()

                    params.x += deltaX
                    params.y += deltaY

                    positionX = params.x
                    positionY = params.y

                    lastTouchX = event.rawX
                    lastTouchY = event.rawY

                    try {
                        windowManager.updateViewLayout(petView, params)
                    } catch (_: Exception) {
                    }

                    true
                }

                MotionEvent.ACTION_UP -> {

                    val distance = abs(event.rawX - downX) +
                            abs(event.rawY - downY)

                    dragging = false
                    lastInteraction = System.currentTimeMillis()

                    if (distance < 15f) {
                        onPetTouched()
                    }

                    true
                }

                MotionEvent.ACTION_CANCEL -> {
                    dragging = false
                    true
                }

                else -> true
            }
        }

        windowManager.addView(petView, params)
    }

    private fun onPetTouched() {

        val previousBondLevel = PetBond.bondLevel(this)
        PetNeeds.pet(this)
        PetBond.record(this, "Una caricia a la mascota flotante")
        val currentBondLevel = PetBond.bondLevel(this)
        val bondLevelReached = currentBondLevel > previousBondLevel
        val progressUpdate = PetProgress.recordAction(this, PetProgress.PET)

        lastInteraction = System.currentTimeMillis()

        activePersonality =
            PetCharacter.getPersonality(this).id

        lastMood = PetMood.getMood(this)
        lastMoodMessage = lastInteraction

        animatePet()

        updatePetAppearance()

        val message = when (activePersonality) {
            "affectionate" ->
                PetPersonality.affection(petName)

            else ->
                PetCharacter.getGreeting(this, petName)
        }

        val reaction = PetCharacter.getReaction(this)

        val speciesMessage = PetCharacter.getSpeciesGreeting(this, petName)
        val rewardMessages = mutableListOf<String>()
        if (progressUpdate.completedMissions.isNotEmpty()) {
            rewardMessages.add("Misión: ${progressUpdate.completedMissions.joinToString()}")
        }
        if (progressUpdate.unlockedAchievements.isNotEmpty()) {
            rewardMessages.add("Logro: ${progressUpdate.unlockedAchievements.joinToString()}")
        }
        if (progressUpdate.coinsEarned > 0) rewardMessages.add("+${progressUpdate.coinsEarned} monedas")
        if (progressUpdate.experienceEarned > 0) rewardMessages.add("+${progressUpdate.experienceEarned} XP")
        if (bondLevelReached) rewardMessages.add("💗 ¡El vínculo con $petName alcanzó el nivel $currentBondLevel!")
        val rewardMessage = rewardMessages.takeIf { it.isNotEmpty() }?.joinToString(" · ")
        showMessage(listOfNotNull("$message $speciesMessage $reaction", rewardMessage).joinToString("\n"))
    }

    private fun animatePet() {

        if (!::petView.isInitialized) return
        petView.stopIdleMotion()
        petView.animate().cancel()

        // Cada personalidad responde al contacto con un gesto distinto.
        petView.scaleX = 1f
        petView.scaleY = 1f
        petView.rotation = 0f
        petView.translationY = 0f

        val animator = petView.animate()
        val stats = PetNeeds.getStats(this)
        val bondLevel = PetBond.bondLevel(this)
        val bondGrowth = ((bondLevel - 1).coerceIn(0, 9) / 9f)
        when {
            PetTime.isNight() || stats.energy < 20 -> animator
                .translationY(2f).scaleX(1.02f).scaleY(0.96f)
                .setDuration(430)
            stats.hunger < 25 || stats.affection < 25 || stats.happiness < 25 -> animator
                .rotation(-3f).scaleX(0.98f).scaleY(1.02f)
                .translationY(1f).setDuration(440)
            else -> when (activePersonality) {
                "playful" -> animator
                    .translationY(-17f - bondGrowth * 5f).scaleX(0.94f).scaleY(1.12f + bondGrowth * .06f)
                    .rotation(-5f).setDuration((230L + bondLevel * 12L))
                "calm" -> animator
                    .scaleX(1.07f + bondGrowth * .05f).scaleY(1.07f + bondGrowth * .05f)
                    .translationY(-2f - bondGrowth * 3f).setDuration(520L + bondLevel * 18L)
                "curious" -> animator
                    .rotation(-10f - bondGrowth * 3f).translationY(-5f - bondGrowth * 3f)
                    .scaleX(1.04f + bondGrowth * .04f).scaleY(1.04f + bondGrowth * .04f).setDuration(310L + bondLevel * 14L)
                "mysterious" -> animator
                    .rotation(8f).scaleX(1.12f + bondGrowth * .05f).scaleY(0.96f)
                    .translationY(-7f - bondGrowth * 4f).setDuration(440L + bondLevel * 16L)
                else -> animator
                    .scaleX(1.18f + bondGrowth * .07f).scaleY(1.18f + bondGrowth * .07f)
                    .translationY(-4f - bondGrowth * 4f).setDuration(190L + bondLevel * 15L)
            }
        }

        animator.withEndAction {
            if (::petView.isInitialized) {
                petView.animate().scaleX(1f).scaleY(1f)
                    .rotation(0f).translationY(0f)
                    .setDuration(260).start()
            }
        }.start()
    }

    private fun breathePet() {

        if (!::petView.isInitialized) return
        petView.stopIdleMotion()


        petView.animate().cancel()

        petView.scaleX = 1f
        petView.scaleY = 1f
        petView.translationY = 0f
        petView.rotation = 0f

        petView.animate()
            .scaleX(1.035f)
            .scaleY(1.045f)
            .translationY(-3f)
            .setDuration(900)
            .withEndAction {
                if (::petView.isInitialized) {
                    petView.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .translationY(0f)
                        .setDuration(900)
                        .start()
                }
            }
            .start()
    }

    /** Cada rama de evolución tiene un gesto propio, usando animaciones nativas livianas. */
    private fun elementalIdle() {
        if (!::petView.isInitialized) return
        val creature = PetZodiac.getCurrent(this)
        val level = PetNeeds.getStats(this).level
        val branch = creature?.let { PetEvolution.getState(this, it, level).branchId } ?: "cosmic"
        petView.animate().cancel()
        petView.playIdleMotion(branch)
        petView.scaleX = 1f
        petView.scaleY = 1f
        petView.rotation = 0f
        petView.translationY = 0f

        val animator = petView.animate()
        when (branch) {
            "guardian" -> animator.scaleX(1.12f).scaleY(1.12f).translationY(-3f).setDuration(650)
            "adventurer" -> animator.rotation(13f).translationY(-12f).setDuration(420)
            "flame" -> animator.scaleX(1.16f).scaleY(0.92f).translationY(-15f).setDuration(380)
            "tide" -> animator.rotation(-7f).translationY(-9f).setDuration(850)
            "grove" -> animator.rotation(5f).translationY(-4f).setDuration(1000)
            "breeze" -> animator.rotation(-11f).translationY(-18f).setDuration(700)
            else -> animator.rotation(8f).scaleX(1.08f).scaleY(1.08f).translationY(-11f).setDuration(600)
        }
        animator.withEndAction {
            if (::petView.isInitialized) {
                petView.stopIdleMotion()
                if (!dragging && !reactionActive) {
                    petView.animate().scaleX(1f).scaleY(1f).rotation(0f)
                        .translationY(0f).setDuration(550).start()
                }
            }
        }.start()
    }

    private fun blinkPet() {
        if (!::petView.isInitialized) return
        // El parpadeo se dibuja en los ojos; el cuerpo no se comprime.
        petView.blink()
    }
    /** Gesto breve según especie: cada criatura tiene un lenguaje corporal propio. */
    private fun speciesIdle() {
        if (!::petView.isInitialized || dragging || reactionActive) return
        val creature = PetZodiac.getCurrent(this) ?: return
        val stats = PetNeeds.getStats(this)
        val branch = PetEvolution.getState(this, creature, stats.level).branchId

        petView.stopIdleMotion()
        petView.animate().cancel()
        petView.scaleX = 1f
        petView.scaleY = 1f
        petView.rotation = 0f
        petView.translationY = 0f

        val animator = petView.animate()
        when {
            stats.energy < 20 || PetTime.isNight() -> {
                // Con sueño, la mascota baja el ritmo y adopta una postura relajada.
                animator.translationY(3f).scaleX(1.02f).scaleY(0.96f)
                    .setDuration(1050)
            }
            stats.happiness < 25 || stats.affection < 25 -> {
                // Si está triste, se recoge suavemente en lugar de hacer un gesto enérgico.
                animator.rotation(-3f).scaleX(0.97f).scaleY(1.01f)
                    .setDuration(820)
            }
            stats.happiness >= 45 && stats.energy >= 35 && Random.nextInt(100) < 35 -> {
                // Una parte de los gestos espontáneos refleja el carácter elegido.
                // El resto queda libre para conservar los movimientos propios de cada especie.
                when (activePersonality) {
                    "playful" -> animator.translationY(-15f).scaleX(0.93f)
                        .scaleY(1.11f).rotation(-4f).setDuration(390)
                    "calm" -> animator.scaleX(1.045f).scaleY(1.045f)
                        .translationY(-2f).setDuration(1050)
                    "curious" -> animator.rotation(-9f).translationY(-5f)
                        .scaleX(1.035f).scaleY(1.02f).setDuration(470)
                    "mysterious" -> {
                        petView.playIdleMotion(branch)
                        animator.rotation(7f).translationY(-8f)
                            .scaleX(1.08f).scaleY(0.97f).setDuration(760)
                    }
                    else -> animator.scaleX(1.07f).scaleY(1.07f)
                        .translationY(-3f).setDuration(620)
                }
            }
            stats.happiness >= 85 && stats.energy >= 55 -> {
                // Cuando está feliz y descansada, celebra con un pequeño saltito.
                animator.translationY(-13f).scaleX(0.96f).scaleY(1.08f)
                    .setDuration(380)
            }
            creature.species.contains("Dragón", true) ||
                creature.species.contains("Fénix", true) ||
                creature.species.contains("Grifo", true) -> {
                petView.playIdleMotion(branch)
                animator.translationY(-10f).rotation(-5f)
                    .scaleX(1.06f).scaleY(0.96f).setDuration(620)
            }
            creature.species.contains("Búho", true) -> {
                animator.rotation(-9f).translationY(-3f).setDuration(420)
            }
            creature.species.contains("Ciervo", true) ||
                creature.species.contains("Unicornio", true) -> {
                animator.rotation(4f).translationY(-6f)
                    .scaleX(1.02f).scaleY(1.03f).setDuration(720)
            }
            creature.species.contains("Axolote", true) ||
                creature.species.contains("Ballena", true) -> {
                petView.playIdleMotion(branch)
                animator.translationY(-5f).scaleX(1.045f)
                    .scaleY(0.98f).setDuration(850)
            }
            creature.species.contains("Tortuga", true) -> {
                animator.scaleX(0.94f).scaleY(1.045f)
                    .translationY(2f).setDuration(760)
            }
            creature.species.contains("Conejo", true) -> {
                animator.translationY(-14f).scaleX(0.94f)
                    .scaleY(1.09f).setDuration(360)
            }
            creature.species.contains("Zorro", true) ||
                creature.species.contains("Gato", true) -> {
                petView.playIdleMotion(branch)
                animator.rotation(6f).translationY(-4f)
                    .setDuration(560)
            }
            else -> {
                petView.playIdleMotion(branch)
                animator.translationY(-7f).scaleX(1.035f)
                    .scaleY(1.035f).setDuration(650)
            }
        }
        animator.withEndAction {
            if (::petView.isInitialized) {
                petView.stopIdleMotion()
                if (!dragging && !reactionActive) {
                    petView.animate().scaleX(1f).scaleY(1f).rotation(0f)
                        .translationY(0f).setDuration(420).start()
                }
            }
        }.start()
    }


    private fun celebratePet() {

        if (!::petView.isInitialized) return
        petView.stopIdleMotion()


        petView.animate().cancel()

        petView.scaleX = 1f
        petView.scaleY = 1f
        petView.rotation = 0f
        petView.translationY = 0f

        petView.animate()
            .scaleX(1.35f)
            .scaleY(1.35f)
            .rotation(360f)
            .setDuration(650)
            .withEndAction {
                if (::petView.isInitialized) {
                    petView.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .rotation(0f)
                        .setDuration(350)
                        .start()
                }
            }
            .start()
    }

    private fun encouragePet() {

        if (!::petView.isInitialized) return
        petView.stopIdleMotion()


        petView.animate().cancel()

        petView.scaleX = 1f
        petView.scaleY = 1f
        petView.rotation = 0f
        petView.translationY = 0f

        petView.animate()
            .translationY(-12f)
            .scaleX(0.90f)
            .scaleY(1.10f)
            .setDuration(250)
            .withEndAction {
                if (::petView.isInitialized) {
                    petView.animate()
                        .translationY(0f)
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(300)
                        .start()
                }
            }
            .start()
    }

    private fun checkNeedsChanges() {

        val stats = PetNeeds.getStats(this)

        if (lastHunger == -1) {
            lastHunger = stats.hunger
            lastEnergy = stats.energy
            lastHappiness = stats.happiness
            lastAffection = stats.affection
            return
        }

        val improved =
            stats.hunger > lastHunger ||
            stats.energy > lastEnergy ||
            stats.happiness > lastHappiness ||
            stats.affection > lastAffection

        if (improved) {
            animatePet()
        }

        lastHunger = stats.hunger
        lastEnergy = stats.energy
        lastHappiness = stats.happiness
        lastAffection = stats.affection
    }

    private fun checkPersonality() {

        val selectedPersonality = PetCharacter.getPersonality(this).id
        if (selectedPersonality != activePersonality) {
            activePersonality = selectedPersonality
            val speed = getMovementSpeed()
            movingX = if (movingX >= 0) speed else -speed
            movingY = if (movingY >= 0) speed else -speed
            if (::petView.isInitialized) updatePetAppearance()
        }

        val currentPeriod = PetTime.getPeriod()

        if (currentPeriod != lastPeriod) {
            lastPeriod = currentPeriod
            showMessage(PetTime.getGreeting())
            updatePetAppearance()
        }

        val now = System.currentTimeMillis()
        val idleTime = now - lastInteraction

        if (
            idleTime >= 120000 &&
            now - lastBoredMessage >= 120000
        ) {
            showMessage(PetPersonality.bored(petName))
            lastBoredMessage = now
        }

        val currentMood = PetMood.getMood(this)

        val moodChanged = currentMood != lastMood
        val enoughTimePassed = now - lastMoodMessage >= 300000

        if (moodChanged || enoughTimePassed) {

            val message = PetMood.getMessage(this, petName)

            showMessage(message)

            lastMood = currentMood
            lastMoodMessage = now

            updatePetAppearance()
        }
    }

    private fun updatePetAppearance() {

        if (reactionActive) return

        val stats = PetNeeds.getStats(this)

        checkNeedsChanges()

        if (lastKnownLevel == -1) {
            lastKnownLevel = stats.level
        } else if (stats.level > lastKnownLevel) {

            lastKnownLevel = stats.level

            if (!PetZodiac.hasCreature(this)) {
                celebratePet()
            }

            showMessage(
                PetPersonality.levelUp(petName, stats.stage)
            )
        }

        val expression = when {
            PetTime.isNight() || stats.energy < 20 -> "😴"
            stats.hunger < 25 -> "🥺"
            stats.happiness < 25 -> "😢"
            stats.affection < 25 -> "🥺"
            stats.level >= 4 -> "🤩"
            stats.happiness >= 85 -> "🤩"
            stats.happiness >= 60 -> "😊"
            stats.happiness >= 40 -> "🙂"
            else -> "😐"
        }

        val creature = PetZodiac.getCurrent(this)
        if (creature != null) {
            val evolution = PetEvolution.getState(this, creature, stats.level)
            val evolutionKey = "${evolution.stage}_${evolution.branchId}"
            if (lastEvolutionKey == null) {
                lastEvolutionKey = evolutionKey
            } else if (lastEvolutionKey != evolutionKey) {
                lastEvolutionKey = evolutionKey
                celebratePet()
                showMessage("¡${petName} evolucionó! ${evolution.title} ${evolution.emblem}")
            }
            val accessory = PetUniverse.getRoom(this).accessory
            val aura = PetEconomy.equippedCosmetic(this)?.glyph.orEmpty()
            val mood = when {
                PetTime.isNight() || stats.energy < 20 -> "sleep"
                stats.hunger < 25 || stats.affection < 25 -> "sad"
                stats.happiness < 25 -> "sad"
                stats.happiness >= 45 -> when (activePersonality) {
                    "playful" -> "excited"
                    "curious" -> "curious"
                    "mysterious" -> "mystic"
                    "calm" -> "content"
                    else -> "happy"
                }
                else -> "neutral"
            }
            petView.setCreatureData(creature, evolution.stage, mood, accessory, aura)
        } else {
            petView.setCreatureData(null, 1, if (expression == "😴") "sleep" else "happy", "", "")
        }

        val creatureDescription = creature?.let {
            val evolution = PetEvolution.getState(this, it, stats.level)
            "${it.species}, rareza ${it.rarity}, elemento ${it.element}, evolución ${evolution.title}"
        } ?: "compañero estelar"
        petView.contentDescription =
            "$petName, $creatureDescription, ${stats.stage}, nivel ${stats.level}, " +
                    "${PetTime.getPeriod()}, ${PetMood.getMood(this)}"
    }


    private fun getMovementSpeed(): Int {
        return when (activePersonality) {
            "affectionate" -> 2
            "playful" -> 6
            "calm" -> 1
            "curious" -> 4
            "mysterious" -> 3
            else -> 3
        }
    }

    private fun getDirectionChangeChance(): Int {
        return when (activePersonality) {
            "affectionate" -> 1
            "playful" -> 7
            "calm" -> 1
            "curious" -> 9
            "mysterious" -> 4
            else -> 3
        }
    }

    private fun setInitialMovement() {

        val speed = getMovementSpeed()

        movingX = if (Random.nextBoolean()) speed else -speed
        movingY = if (Random.nextBoolean()) speed else -speed
    }

    private fun movePet() {

        val screenWidth = resources.displayMetrics.widthPixels
        val screenHeight = resources.displayMetrics.heightPixels

        val maxX = (screenWidth - 160).coerceAtLeast(0)
        val maxY = (screenHeight - 215).coerceAtLeast(0)

        val speed = getMovementSpeed()

        positionX += movingX
        positionY += movingY

        if (positionX <= 0 || positionX >= maxX) {
            movingX = if (movingX > 0) -speed else speed
            positionX = positionX.coerceIn(0, maxX)
        }

        if (positionY <= 0 || positionY >= maxY) {
            movingY = if (movingY > 0) -speed else speed
            positionY = positionY.coerceIn(0, maxY)
        }

        if (
            Random.nextInt(100) <
            getDirectionChangeChance()
        ) {

            movingX = if (Random.nextBoolean()) speed else -speed
            movingY = if (Random.nextBoolean()) speed else -speed
        }

        params.x = positionX
        params.y = positionY

        try {
            windowManager.updateViewLayout(petView, params)
        } catch (_: Exception) {
        }
    }

    private fun showMessage(message: String) {
        Toast.makeText(
            this,
            message,
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun createNotificationChannel() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val channel = NotificationChannel(
                "zodiac_pet_channel",
                "Zodiac Pet",
                NotificationManager.IMPORTANCE_LOW
            )

            val manager =
                getSystemService(NotificationManager::class.java)

            manager.createNotificationChannel(channel)
        }
    }

    private fun createNotification(): Notification {

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            Notification.Builder(this, "zodiac_pet_channel")
                .setContentTitle("Zodiac Pet")
                .setContentText("$petName te está acompañando")
                .setSmallIcon(android.R.drawable.star_big_on)
                .setOngoing(true)
                .build()

        } else {

            @Suppress("DEPRECATION")
            Notification.Builder(this)
                .setContentTitle("Zodiac Pet")
                .setContentText("$petName te está acompañando")
                .setSmallIcon(android.R.drawable.star_big_on)
                .setOngoing(true)
                .build()
        }
    }

    override fun onDestroy() {

        handler.removeCallbacks(movementTask)
        handler.removeCallbacks(appearanceTask)
        handler.removeCallbacks(personalityTask)
        handler.removeCallbacks(lifeAnimationTask)
        handler.removeCallbacks(reactionResetTask)

        if (::petView.isInitialized) {
            petView.stopIdleMotion()
            petView.animate().cancel()

            try {
                windowManager.removeView(petView)
            } catch (_: Exception) {
            }
        }

        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }
}
