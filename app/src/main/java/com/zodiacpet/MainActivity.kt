
package com.zodiacpet

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.res.ColorStateList
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private val requestOverlayCode = 501

    private lateinit var statsText: TextView
    private lateinit var experienceBar: ProgressBar
    private lateinit var hungerBar: ProgressBar
    private lateinit var energyBar: ProgressBar
    private lateinit var happinessBar: ProgressBar
    private lateinit var affectionBar: ProgressBar
    private lateinit var nameInput: EditText
    private lateinit var rewardText: TextView
    private lateinit var inventoryText: TextView
    private lateinit var walletText: TextView
    private lateinit var personalityText: TextView
    private lateinit var miniGameText: TextView
    private lateinit var missionText: TextView
    private lateinit var achievementText: TextView
    private lateinit var zodiacText: TextView
    private lateinit var universeText: TextView
    private lateinit var roomText: TextView
    private lateinit var roomPreview: RoomPreviewView

    private val prefs by lazy {
        getSharedPreferences("zodiac_pet_data", MODE_PRIVATE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        PetBond.joinedAt(this)

        createScreen()
        refreshAll()
    }

    override fun onResume() {
        super.onResume()

        if (::statsText.isInitialized) {
            refreshAll()
        }
    }

    private fun refreshAll() {
        refreshStats()
        refreshRewards()
        refreshInventory()
        refreshPersonality()
        refreshMiniGame()
        refreshProgress()
        refreshZodiac()
        refreshUniverse()
    }

    private fun createScreen() {

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(22, 26, 22, 30)
            background = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(Color.rgb(12, 10, 32), Color.rgb(27, 18, 58), Color.rgb(12, 14, 38))
            )
        }

        val title = TextView(this).apply {
            text = "✦ ZODIAC PET ✦"
            textSize = 30f
            typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
            setTextColor(Color.rgb(255, 226, 170))
            gravity = Gravity.CENTER
            setShadowLayer(18f, 0f, 0f, Color.rgb(135, 91, 255))
            setPadding(0, 8, 0, 2)
        }

        val subtitle = TextView(this).apply {
            text = "Tu compañero celestial"
            textSize = 16f
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            setTextColor(Color.rgb(204, 198, 232))
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 22)
        }

        nameInput = EditText(this).apply {
            hint = "Nombre de tu mascota"
            setText(prefs.getString("pet_name", ""))
            setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY)
            textSize = 16f
            setPadding(18, 12, 18, 12)
            background = GradientDrawable().apply {
                setColor(Color.rgb(35, 29, 67))
                cornerRadius = 18f
                setStroke(1, Color.rgb(111, 91, 170))
            }
        }

        val saveNameButton = makeButton("GUARDAR NOMBRE") {
            savePetName()
        }

        val zodiacTitle = makeTitle("🥚 NACIMIENTO ZODIACAL")

        zodiacText = TextView(this).apply {
            textSize = 16f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(12, 12, 12, 12)
        }

        val birthButton = makeButton("✨ DESCUBRIR MI HUEVO") {
            showBirthDialog()
        }

        val bestiaryButton = makeButton("📖 ABRIR MI BESTIARIO") {
            showBestiary()
        }
        val collectionButton = makeButton("🐾 MIS CRIATURAS · CAMBIAR COMPAÑERA") {
            showCollectionDialog()
        }
        val playerButton = makeButton("🌟 MI PERFIL Y RECUERDOS") {
            showPlayerProfile()
        }
        val albumButton = makeButton("📸 ÁLBUM DE MOMENTOS") { showMemoryAlbum() }
        val weeklyEventButton = makeButton("🌠 EVENTO SEMANAL") { showWeeklyEvent() }
        val backupExportButton = makeButton("💾 EXPORTAR RESPALDO") { exportBackup() }
        val backupImportButton = makeButton("♻️ RESTAURAR RESPALDO") { confirmRestoreBackup() }

        val universeTitle = makeTitle("🪐 UNIVERSO EXPLORABLE")
        universeText = TextView(this).apply {
            textSize = 15f
            setTextColor(Color.WHITE)
            setPadding(10, 12, 10, 12)
        }
        val exploreButton = makeButton("🚀 ELEGIR PLANETA Y EXPLORAR") {
            showPlanetDialog()
        }
        val environmentButton = makeButton("🌗 CICLO DEL CIELO Y RENDIMIENTO") {
            showEnvironmentSettings()
        }
        val roomTitle = makeTitle("🏡 MI HABITACIÓN Y VESTUARIO")
        roomText = TextView(this).apply {
            textSize = 14f
            setTextColor(Color.rgb(218, 211, 245))
            gravity = Gravity.CENTER
            setPadding(10, 8, 10, 8)
        }
        roomPreview = RoomPreviewView(this)
        roomPreview.setOnCompanionTapListener {
            val creature = PetZodiac.getCurrent(this)
            if (creature != null) {
                PetNeeds.pet(this)
                PetBond.record(this, "Una caricia en el refugio")
                showProgressUpdate(PetProgress.recordAction(this, PetProgress.PET))
                refreshAll()
                val companionLabel = prefs.getString("pet_name", "")?.takeIf { it.isNotBlank() }
                    ?: creature.species
                val speciesMessage = PetCharacter.getSpeciesGreeting(this, companionLabel)
                val personalityReaction = PetCharacter.getReaction(this)
                Toast.makeText(this, "$speciesMessage $personalityReaction", Toast.LENGTH_SHORT).show()
            }
        }
        roomPreview.setOnRoomObjectTapListener { objectId ->
            roomPreview.animateRoomInteraction(objectId)
            when (objectId) {
                "bed" -> {
                    PetNeeds.sleep(this)
                    PetBond.record(this, "Descanso en su cama del refugio")
                    showProgressUpdate(PetProgress.recordAction(this, PetProgress.SLEEP))
                    refreshAll()
                    Toast.makeText(this, "🌙 Tu mascota se acomodó para descansar.", Toast.LENGTH_SHORT).show()
                }
                "crystal" -> {
                    PetNeeds.play(this)
                    PetBond.record(this, "Jugó con el cristal mágico del refugio")
                    showProgressUpdate(PetProgress.recordAction(this, PetProgress.PLAY))
                    refreshAll()
                    Toast.makeText(this, "✨ ¡El cristal despertó su curiosidad!", Toast.LENGTH_SHORT).show()
                }
            }
        }
        val roomButton = makeButton("🎨 PERSONALIZAR HABITACIÓN") { showDecorationDialog() }
        val accessoryButton = makeButton("👑 ELEGIR ACCESORIO") { showAccessoryDialog() }

        val personalityTitle = makeTitle("🌟 PERSONALIDAD")

        val personalityOptions = PetCharacter.personalities.map {
            it.name
        }

        val personalitySpinner = Spinner(this).apply {
            adapter = ArrayAdapter(
                this@MainActivity,
                android.R.layout.simple_spinner_dropdown_item,
                personalityOptions
            ).apply {
                setDropDownViewResource(
                    android.R.layout.simple_spinner_dropdown_item
                )
            }

            val savedPersonality =
                PetCharacter.getPersonality(this@MainActivity)

            val savedIndex = PetCharacter.personalities.indexOfFirst {
                it.id == savedPersonality.id
            }

            setSelection(savedIndex.coerceAtLeast(0))
        }

        personalityText = TextView(this).apply {
            textSize = 15f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(10, 10, 10, 15)
        }

        personalitySpinner.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: android.view.View?,
                    position: Int,
                    id: Long
                ) {
                    val selected =
                        PetCharacter.personalities[position]

                    val currentId = PetCharacter.getPersonality(this@MainActivity).id
                    if (currentId != selected.id) {
                        PetCharacter.selectPersonality(
                            this@MainActivity,
                            selected.id
                        )
                        refreshAll()
                    } else {
                        refreshPersonality()
                    }
                }

                override fun onNothingSelected(
                    parent: AdapterView<*>?
                ) {
                }
            }

        val startButton = makeButton("DESPERTAR MI MASCOTA") {
            val name = nameInput.text.toString().trim()

            if (name.isEmpty()) {
                showMessage("Primero escribe el nombre de tu mascota.")
            } else if (!PetZodiac.hasCreature(this)) {
                showMessage("Primero elige un huevo y completa el nacimiento de tu criatura.")
                showBirthDialog()
            } else {
                savePetName()
                requestOverlayAndStart()
            }
        }

        val statsTitle = makeTitle("🌌 MI MASCOTA")

        statsText = TextView(this).apply {
            textSize = 16f
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            setTextColor(Color.rgb(245, 241, 255))
            gravity = Gravity.CENTER
            setPadding(20, 20, 20, 20)
            background = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(Color.rgb(54, 42, 94), Color.rgb(31, 29, 67))
            ).apply {
                cornerRadius = 24f
                setStroke(1, Color.rgb(133, 108, 194))
            }
            elevation = 5f
        }

        experienceBar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 500
            progress = 0
            progressTintList = ColorStateList.valueOf(Color.rgb(255, 211, 117))
            progressBackgroundTintList = ColorStateList.valueOf(Color.rgb(65, 58, 91))
            minimumHeight = dp(12)
        }

        val needsPanel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 14, 18, 16)
            background = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(Color.rgb(43, 35, 78), Color.rgb(27, 25, 58))
            ).apply {
                cornerRadius = 22f
                setStroke(1, Color.rgb(104, 88, 158))
            }
            elevation = 4f
        }
        hungerBar = makeNeedBar(needsPanel, "🍎 Hambre satisfecha", Color.rgb(255, 177, 91))
        energyBar = makeNeedBar(needsPanel, "⚡ Energía", Color.rgb(111, 205, 255))
        happinessBar = makeNeedBar(needsPanel, "💜 Felicidad", Color.rgb(222, 139, 255))
        affectionBar = makeNeedBar(needsPanel, "💖 Afecto", Color.rgb(255, 133, 184))

        val careTitle = makeTitle("💜 CUIDADOS")

        val feedButton = makeButton("🍎 ALIMENTAR") {
            PetNeeds.feed(this)
            PetBond.record(this, "Comida compartida con ${prefs.getString("pet_name", "tu criatura")}")
            showProgressUpdate(PetProgress.recordAction(this, PetProgress.FEED))
            refreshAll()
            showMessage("¡Tu mascota ha comido!")
        }

        val playButton = makeButton("🎮 JUGAR") {
            PetNeeds.play(this)
            PetBond.record(this, "Un rato de juegos")
            showProgressUpdate(PetProgress.recordAction(this, PetProgress.PLAY))
            refreshAll()
            showMessage("¡Qué divertido!")
        }

        val petButton = makeButton("💜 ACARICIAR") {
            PetNeeds.pet(this)
            PetBond.record(this, "Una caricia y un momento de cariño")
            showProgressUpdate(PetProgress.recordAction(this, PetProgress.PET))
            refreshAll()
            showMessage("¡Tu mascota se siente querida!")
        }

        val sleepButton = makeButton("🌙 DORMIR") {
            PetNeeds.sleep(this)
            PetBond.record(this, "Descanso compartido")
            showProgressUpdate(PetProgress.recordAction(this, PetProgress.SLEEP))
            refreshAll()
            showMessage("¡Tu mascota está descansando!")
        }

        // SALA DE JUEGOS

        val miniGameTitle = makeTitle("🎮 SALA DE JUEGOS")

        miniGameText = TextView(this).apply {
            textSize = 16f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(10, 10, 10, 15)
        }

        val miniGameButton = makeButton("⭐ JUGAR A ATRAPA ESTRELLAS") {
            startActivity(
                Intent(this, MiniGameActivity::class.java)
            )
        }

        val shopTitle = makeTitle("⭐ TIENDA ESTELAR")
        walletText = TextView(this).apply {
            textSize = 17f
            setTextColor(Color.rgb(255, 223, 160))
            gravity = Gravity.CENTER
            setPadding(10, 8, 10, 12)
        }
        val gemShopButton = makeButton("💎 ABRIR TIENDA DE GEMAS") { showGemShop() }

        val foodButton = makeButton("🍎 COMPRAR COMIDA - 5 MONEDAS") {
            if (PetNeeds.buyFood(this)) {
                showMessage("¡Comida guardada en el inventario!")
            } else {
                showMessage("No tienes suficientes monedas.")
            }
            refreshAll()
        }

        val toyButton = makeButton("🧸 COMPRAR JUGUETE - 8 MONEDAS") {
            if (PetNeeds.buyToy(this)) {
                showMessage("¡Juguete guardado en el inventario!")
            } else {
                showMessage("No tienes suficientes monedas.")
            }
            refreshAll()
        }

        val crystalButton = makeButton("💎 COMPRAR CRISTAL - 6 MONEDAS") {
            if (PetNeeds.buyCrystal(this)) {
                showMessage("¡Cristal guardado en el inventario!")
            } else {
                showMessage("No tienes suficientes monedas.")
            }
            refreshAll()
        }

        val inventoryTitle = makeTitle("🎒 MI INVENTARIO")

        inventoryText = TextView(this).apply {
            textSize = 17f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(10, 15, 10, 15)
        }

        val useFoodButton = makeButton("🍎 UTILIZAR COMIDA") {
            if (PetNeeds.useFood(this)) {
                showMessage("¡Tu mascota disfrutó su comida!")
            } else {
                showMessage("No tienes comida almacenada.")
            }
            refreshAll()
        }

        val useToyButton = makeButton("🧸 UTILIZAR JUGUETE") {
            if (PetNeeds.useToy(this)) {
                showMessage("¡Tu mascota se divirtió mucho!")
            } else {
                showMessage("No tienes juguetes almacenados.")
            }
            refreshAll()
        }

        val useCrystalButton = makeButton("💎 UTILIZAR CRISTAL") {
            if (PetNeeds.useCrystal(this)) {
                showMessage("¡La energía de tu mascota aumentó!")
            } else {
                showMessage("No tienes cristales almacenados.")
            }
            refreshAll()
        }

        val rewardsTitle = makeTitle("🎁 RECOMPENSAS DIARIAS")

        rewardText = TextView(this).apply {
            textSize = 17f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(10, 15, 10, 15)
        }

        val rewardButton = makeButton("⭐ RECLAMAR RECOMPENSA") {
            claimDailyReward()
        }

        val progressTitle = makeTitle("📜 MISIONES DIARIAS")
        missionText = TextView(this).apply {
            textSize = 15f
            setTextColor(Color.WHITE)
            setPadding(10, 12, 10, 12)
        }

        val achievementTitle = makeTitle("🏅 LOGROS")
        achievementText = TextView(this).apply {
            textSize = 15f
            setTextColor(Color.WHITE)
            setPadding(10, 12, 10, 12)
        }

        layout.addView(title)
        layout.addView(subtitle)

        // Cada sistema vive ahora en un panel propio, con jerarquía y separación visual.
        layout.addView(makePanel(statsTitle, statsText, experienceBar, needsPanel, startButton),
            LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))

        layout.addView(makePanel(
            makeTitle("🥚 NACIMIENTO Y COLECCIÓN"),
            nameInput, saveNameButton, zodiacText, birthButton, bestiaryButton,
            collectionButton, playerButton, albumButton
        ), LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))

        layout.addView(makePanel(
            makeTitle("🛡️ PROTECCIÓN DEL PROGRESO"),
            backupExportButton, backupImportButton
        ), LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))

        layout.addView(makePanel(
            universeTitle, universeText, exploreButton, environmentButton
        ), LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))

        layout.addView(makePanel(
            roomTitle, roomPreview, roomText, roomButton, accessoryButton
        ), LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))

        layout.addView(makePanel(
            personalityTitle, personalitySpinner, personalityText
        ), LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))

        layout.addView(makePanel(
            careTitle, makeCareActionGrid(feedButton, playButton, petButton, sleepButton)
        ), LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))

        layout.addView(makePanel(
            miniGameTitle, miniGameText, miniGameButton
        ), LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))

        layout.addView(makePanel(
            shopTitle, walletText, gemShopButton, foodButton, toyButton, crystalButton
        ), LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))

        layout.addView(makePanel(
            inventoryTitle, inventoryText, useFoodButton, useToyButton, useCrystalButton
        ), LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))

        layout.addView(makePanel(
            rewardsTitle, rewardText, rewardButton
        ), LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))

        layout.addView(makePanel(
            progressTitle, missionText, weeklyEventButton, achievementTitle, achievementText
        ), LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))

        val scrollView = ScrollView(this).apply {
            setBackgroundColor(Color.rgb(16, 13, 36))
            addView(layout)
        }

        setContentView(scrollView)
    }

    private fun exportBackup() {
        try {
            val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "application/json"
                putExtra(Intent.EXTRA_TITLE, "zodiac-pet-respaldo.json")
            }
            startActivityForResult(intent, 7101)
        } catch (e: Exception) {
            showMessage("No se pudo abrir el selector de archivos.")
        }
    }

    private fun confirmRestoreBackup() {
        AlertDialog.Builder(this)
            .setTitle("Restaurar progreso")
            .setMessage("La restauración reemplazará los datos actuales de Zodiac Pet por los del respaldo elegido. Si quieres conservar ambos, exporta primero un respaldo actual.")
            .setPositiveButton("Elegir respaldo") { _, _ ->
                val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "application/json"
                }
                startActivityForResult(intent, 7102)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun handleBackupResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (resultCode != RESULT_OK) return
        val uri = data?.data ?: return
        when (requestCode) {
            7101 -> {
                try {
                    val backup = PetBackup.create(this)
                    contentResolver.openOutputStream(uri)?.bufferedWriter(Charsets.UTF_8)?.use { it.write(backup) }
                        ?: throw IllegalStateException("No se pudo escribir el archivo.")
                    showMessage("Respaldo exportado correctamente.")
                } catch (e: Exception) {
                    showMessage("No se pudo crear el respaldo: ${e.message ?: "error"}")
                }
            }
            7102 -> {
                try {
                    val content = contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                        ?: throw IllegalStateException("No se pudo leer el archivo.")
                    AlertDialog.Builder(this)
                        .setTitle("Confirmar restauración")
                        .setMessage("El archivo se pudo leer. ¿Quieres reemplazar el progreso actual por este respaldo?")
                        .setPositiveButton("Restaurar") { _, _ ->
                            try {
                                val restored = PetBackup.restore(this, content)
                                refreshAll()
                                if (::nameInput.isInitialized) nameInput.setText(prefs.getString("pet_name", ""))
                                showMessage("Progreso restaurado. Datos recuperados: $restored.")
                            } catch (e: Exception) {
                                showMessage("No se restauró nada: ${e.message ?: "respaldo inválido"}")
                            }
                        }
                        .setNegativeButton("Cancelar", null)
                        .show()
                } catch (e: Exception) {
                    showMessage("No se pudo leer el respaldo: ${e.message ?: "error"}")
                }
            }
        }
    }

    /** Panel visual reutilizable para separar los sistemas del juego sin cambiar su lógica. */
    private fun makePanel(vararg children: android.view.View): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(14), dp(14), dp(6))
            background = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(Color.rgb(43, 34, 78), Color.rgb(25, 24, 55))
            ).apply {
                cornerRadius = dp(24).toFloat()
                setStroke(dp(1), Color.rgb(100, 82, 155))
            }
            elevation = dp(5).toFloat()
            children.forEachIndexed { index, child ->
                val childParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                if (index < children.lastIndex) childParams.bottomMargin = dp(9)
                addView(child, childParams)
            }
        }.also { panel ->
            panel.layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(14) }
        }
    }

    /** Acciones de cuidado en dos columnas para que sean fáciles de tocar en el teléfono. */
    private fun makeCareActionGrid(
        first: android.view.View,
        second: android.view.View,
        third: android.view.View,
        fourth: android.view.View
    ): LinearLayout {
        val grid = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        fun addRow(left: android.view.View, right: android.view.View) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            row.addView(left, LinearLayout.LayoutParams(0, dp(62), 1f).apply {
                marginEnd = dp(6)
            })
            row.addView(right, LinearLayout.LayoutParams(0, dp(62), 1f).apply {
                marginStart = dp(6)
            })
            grid.addView(row, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(8) })
        }
        addRow(first, second)
        addRow(third, fourth)
        return grid
    }

    private fun makeTitle(textValue: String): TextView {
        return TextView(this).apply {
            text = textValue
            textSize = 19f
            typeface = Typeface.create("sans-serif-bold", Typeface.BOLD)
            setTextColor(Color.rgb(255, 225, 174))
            gravity = Gravity.CENTER
            setPadding(14, 15, 14, 13)
            background = GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(Color.rgb(48, 35, 91), Color.rgb(35, 31, 75), Color.rgb(48, 35, 91))
            ).apply {
                cornerRadius = 20f
                setStroke(1, Color.rgb(100, 82, 155))
            }
            elevation = 3f
        }
    }

    private fun makeButton(
        textValue: String,
        action: () -> Unit
    ): Button {
        return Button(this).apply {
            text = textValue
            textSize = 14f
            typeface = Typeface.create("sans-serif-bold", Typeface.BOLD)
            isAllCaps = false
            setTextColor(Color.rgb(248, 244, 255))
            setPadding(18, 12, 18, 12)
            background = GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(Color.rgb(91, 62, 157), Color.rgb(63, 55, 133))
            ).apply {
                cornerRadius = 18f
                setStroke(1, Color.rgb(147, 119, 218))
            }
            elevation = 4f
            setOnClickListener {
                action()
            }
        }
    }

    private fun savePetName() {

        val name = nameInput.text.toString().trim()

        if (name.isEmpty()) {
            showMessage("Escribe un nombre para tu mascota.")
            return
        }

        prefs.edit()
            .putString("pet_name", name)
            .apply()

        showMessage("¡Tu mascota ahora se llama $name!")
        refreshStats()
    }

    private fun refreshZodiac() {
        val creature = PetZodiac.getCurrent(this)
        zodiacText.text = if (creature == null) {
            "Tu aventura comienza con un huevo misterioso.\nElige un elemento o deja que el universo decida."
        } else {
            "${creature.symbol} ${creature.species}\n" +
                "${creature.rarity} · Elemento ${creature.element}\n" +
                "Color: ${creature.color} · ${creature.eyes}\n" +
                "Marca: ${creature.mark}\n" +
                "✨ Don especial: ${PetAbilities.get(this).name}\n" +
                PetAbilities.get(this).description
        }
    }

    private fun showBirthDialog() {
        val alreadyHasCreature = PetZodiac.hasCreature(this)
        val current = PetZodiac.getCurrent(this)

        val choices = PetZodiac.eggTitles().toMutableList()
        choices.add("🎲 Sorpréndeme · Huevo aleatorio")

        val title = if (alreadyHasCreature) {
            "🥚 Elegir un nuevo huevo"
        } else {
            "✨ Elige tu primer huevo celestial"
        }
        val message = if (alreadyHasCreature) {
            "Tu compañera actual, ${current?.species ?: "criatura"}, se conservará en tu colección. Elegir otro huevo añadirá una nueva criatura y la convertirá en tu compañera activa."
        } else {
            "Cada huevo guarda criaturas, colores y dones distintos. Elige el que más te guste o deja que el universo decida."
        }

        AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setItems(choices.toTypedArray()) { _, which ->
                val eggId = if (which == PetZodiac.eggTitles().size) null
                    else PetZodiac.eggIdAt(which)

                val hatchSelectedEgg = {
                    val creature = PetZodiac.hatch(this, eggId, allowReplacing = true)
                    if (creature != null) {
                        PetBond.record(this, "Nacimiento de ${creature.species}")
                        refreshZodiac()
                        AlertDialog.Builder(this)
                            .setTitle("🌟 ¡Ha nacido una nueva vida!")
                            .setMessage(
                                "${creature.symbol} ${creature.species}\\n\\n" +
                                    "Rareza: ${creature.rarity}\\n" +
                                    "Elemento: ${creature.element}\\n" +
                                    "Color: ${creature.color}\\n" +
                                    "Ojos: ${creature.eyes}\\n" +
                                    "Marca: ${creature.mark}\\n" +
                                    "Don: ${creature.gift}\\n\\n" +
                                    "Tu criatura anterior permanece guardada en la colección."
                            )
                            .setPositiveButton("¡Qué maravilla!") { _, _ -> refreshAll() }
                            .show()
                    } else {
                        showMessage("No se pudo completar el nacimiento. Inténtalo nuevamente.")
                    }
                }

                if (alreadyHasCreature) {
                    AlertDialog.Builder(this)
                        .setTitle("✨ Confirmar nuevo nacimiento")
                        .setMessage("Se añadirá una nueva criatura a tu colección y pasará a ser tu compañera activa. Tu mascota actual y tu progreso se conservarán.")
                        .setPositiveButton("Abrir huevo") { _, _ -> hatchSelectedEgg() }
                        .setNegativeButton("Cancelar", null)
                        .show()
                } else {
                    hatchSelectedEgg()
                }
            }
            .setNegativeButton("Más tarde", null)
            .show()
    }

    private fun showBestiary() {
        val creatures = PetZodiac.getCollection(this)
        val activeId = PetZodiac.getCurrent(this)?.id
        val celestialCount = creatures.count { it.rarity == "Celestial" }
        val scroll = ScrollView(this).apply {
            isFillViewport = true
            setBackgroundColor(Color.rgb(17, 14, 39))
        }
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(18))
        }

        val summary = TextView(this).apply {
            text = "✦ ARCHIVO CELESTIAL ✦\n${creatures.size} criaturas descubiertas · $celestialCount celestiales"
            textSize = 17f
            typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
            setTextColor(Color.rgb(255, 226, 174))
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(16), dp(12), dp(16))
            background = GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(Color.rgb(67, 42, 111), Color.rgb(37, 43, 91))
            ).apply {
                cornerRadius = dp(18).toFloat()
                setStroke(dp(1), Color.rgb(142, 111, 220))
            }
        }
        content.addView(summary, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = dp(14) })

        content.addView(bestiarySectionTitle("🐾 CRIATURAS DESCUBIERTAS"))
        if (creatures.isEmpty()) {
            content.addView(bestiaryInfoCard("🥚 Tu bestiario está esperando su primer nacimiento. ¡Elegí un huevo y descubrí quién te acompañará!"))
        } else {
            creatures.sortedWith(compareBy<ZodiacCreature> { rarityRank(it.rarity) }.thenBy { it.species })
                .forEach { creature ->
                    val active = creature.id == activeId
                    val card = bestiaryCreatureCard(creature, active)
                    card.setOnClickListener { showCreatureDossier(creature, active) }
                    content.addView(card, LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { bottomMargin = dp(9) })
                }
        }

        content.addView(bestiarySectionTitle("🪐 EXPLORACIÓN DEL UNIVERSO"))
        val total = PetUniverse.totalDiscoveries(this)
        val possible = PetUniverse.totalPossibleDiscoveries()
        val mastered = PetUniverse.masteredPlanetsCount(this)
        content.addView(bestiaryInfoCard(
            "✨ Hallazgos: $total / $possible\n🏆 Mundos dominados: $mastered / ${PetUniverse.planets.size}\n\nCompleta los tres secretos de cada planeta para alcanzar su maestría."
        ))
        PetUniverse.planets.forEach { planet ->
            val found = PetUniverse.discoveriesForPlanet(this, planet.id)
            val masteredPlanet = PetUniverse.isPlanetMastered(this, planet.id)
            val details = if (found.isEmpty()) "Todavía no hay hallazgos en este mundo." else found.joinToString("\n") { "✦ $it" }
            content.addView(bestiaryInfoCard(
                "${planet.symbol} ${planet.name}  ·  ${found.size}/3${if (masteredPlanet) "  🏆" else ""}\n$details"
            ))
        }

        scroll.addView(content)
        AlertDialog.Builder(this)
            .setTitle("📖 Bestiario zodiacal")
            .setView(scroll)
            .setPositiveButton("Cerrar", null)
            .show()
    }

    private fun rarityRank(rarity: String): Int = when (rarity.lowercase()) {
        "celestial" -> 0
        "legendaria" -> 1
        "épica" -> 2
        "rara" -> 3
        "poco común" -> 4
        else -> 5
    }

    private fun rarityColor(rarity: String): Int = when (rarity.lowercase()) {
        "celestial" -> Color.rgb(255, 218, 128)
        "legendaria" -> Color.rgb(255, 151, 101)
        "épica" -> Color.rgb(190, 139, 255)
        "rara" -> Color.rgb(112, 190, 255)
        "poco común" -> Color.rgb(112, 220, 174)
        else -> Color.rgb(177, 179, 207)
    }

    private fun bestiarySectionTitle(value: String): TextView = TextView(this).apply {
        text = value
        textSize = 15f
        typeface = Typeface.create("sans-serif-bold", Typeface.BOLD)
        setTextColor(Color.rgb(255, 225, 174))
        setPadding(dp(4), dp(14), dp(4), dp(9))
    }

    private fun bestiaryCreatureCard(creature: ZodiacCreature, active: Boolean): TextView {
        val accent = rarityColor(creature.rarity)
        return TextView(this).apply {
            text = buildString {
                append(if (active) "⭐ COMPAÑERA ACTIVA\n" else "")
                append("${creature.symbol}  ${creature.species}\n")
                append("✦ ${creature.rarity.uppercase()}   ·   ${creature.element}\n")
                append("🎨 ${creature.color}   ·   👁 ${creature.eyes}\n")
                append("✧ ${creature.mark}\n")
                append("🎁 Don: ${creature.gift}\n")
                append("\nToca para ver su ficha completa")
            }
            textSize = 13f
            setTextColor(Color.rgb(238, 234, 255))
            setPadding(dp(15), dp(13), dp(15), dp(13))
            background = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(Color.rgb(47, 39, 78), Color.rgb(27, 27, 57))
            ).apply {
                cornerRadius = dp(17).toFloat()
                setStroke(dp(if (active) 2 else 1), if (active) Color.rgb(255, 218, 128) else accent)
            }
            isClickable = true
            isFocusable = true
        }
    }

    private fun bestiaryInfoCard(value: String): TextView = TextView(this).apply {
        text = value
        textSize = 13f
        setTextColor(Color.rgb(221, 216, 243))
        setPadding(dp(14), dp(12), dp(14), dp(12))
        background = GradientDrawable().apply {
            setColor(Color.rgb(31, 29, 59))
            cornerRadius = dp(15).toFloat()
            setStroke(dp(1), Color.rgb(77, 68, 116))
        }
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = dp(8) }
    }

    private fun showCreatureDossier(creature: ZodiacCreature, active: Boolean) {
        val born = if (creature.bornAt > 0L) {
            java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault())
                .format(java.util.Date(creature.bornAt))
        } else "Fecha desconocida"
        val message = """
            ${creature.symbol}  ${creature.species}
            ${creature.rarity} · Elemento ${creature.element}
            ${if (active) "⭐ Es tu compañera activa" else "🐾 Forma parte de tu colección"}

            🎨 Color: ${creature.color}
            👁 Ojos: ${creature.eyes}
            ✧ Marca: ${creature.mark}
            🎁 Don especial: ${creature.gift}
            📅 Nacimiento: $born
        """.trimIndent()
        AlertDialog.Builder(this)
            .setTitle("✨ Ficha de criatura")
            .setMessage(message)
            .setPositiveButton("Cerrar", null)
            .show()
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun showCollectionDialog() {
        val creatures = PetZodiac.getCollection(this)
        if (creatures.isEmpty()) {
            showMessage("Todavía no tienes criaturas. ¡Descubre tu primer huevo!")
            return
        }
        val activeId = PetZodiac.getCurrent(this)?.id
        val labels = creatures.map { creature ->
            val active = if (creature.id == activeId) "⭐ ACTIVA · " else ""
            "$active${creature.symbol} ${creature.species} · ${creature.rarity} · ${creature.element}"
        }.toMutableList()
        labels.add("＋ Abrir un huevo adicional · 120 monedas · requiere nivel 3")
        AlertDialog.Builder(this)
            .setTitle("🐾 Tu colección · ${creatures.size} criaturas")
            .setItems(labels.toTypedArray()) { _, which ->
                if (which < creatures.size) {
                    val selected = creatures[which]
                    if (PetZodiac.switchActive(this, selected.id)) {
                        refreshAll()
                        showMessage("${selected.species} ahora es tu compañera activa.")
                    }
                } else {
                    showAdditionalEggDialog()
                }
            }
            .setNegativeButton("Cerrar", null)
            .show()
    }

    private fun showAdditionalEggDialog() {
        val choices = PetZodiac.eggTitles().toTypedArray()
        AlertDialog.Builder(this)
            .setTitle("🥚 Nuevo nacimiento")
            .setMessage("Abrir otro huevo cuesta 120 monedas y requiere nivel 3. La criatura se guardará en tu colección sin reemplazar a tu compañera actual.")
            .setItems(choices) { _, which ->
                val (creature, message) = PetZodiac.hatchAdditional(this, PetZodiac.eggIdAt(which))
                if (creature != null) {
                    PetBond.record(this, "Nacimiento de ${creature.species}")
                    AlertDialog.Builder(this)
                        .setTitle("✨ ¡Nueva criatura descubierta!")
                        .setMessage("${creature.symbol} ${creature.species}\n${creature.rarity} · ${creature.element}\n${creature.color} · ${creature.gift}\n\n$message")
                        .setPositiveButton("¡Genial!") { _, _ -> refreshAll(); showCollectionDialog() }
                        .show()
                } else showMessage(message)
                refreshAll()
            }
            .setNegativeButton("Ahora no", null)
            .show()
    }

    private fun showPlayerProfile() {
        PetBond.joinedAt(this)
        val creature = PetZodiac.getCurrent(this)
        val date = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault())
            .format(java.util.Date(prefs.getLong("player_joined_at", System.currentTimeMillis())))
        val memories = PetBond.memories(this).ifEmpty { listOf("Todavía no hay recuerdos. ¡Comparte el primer momento!") }
        val message = """
            🌟 PERFIL DE EXPLORADOR
            Ingreso: $date
            Nivel: ${PetNeeds.getStats(this).level}
            Experiencia: ${PetNeeds.getStats(this).experience}/500
            Criaturas: ${PetZodiac.collectionCount(this)}
            Expediciones: ${PetUniverse.totalTrips(this)}
            Hallazgos: ${PetUniverse.totalDiscoveries(this)}/${PetUniverse.totalPossibleDiscoveries()}

            💜 VÍNCULO CON TU COMPAÑERA
            ${creature?.species ?: "Sin criatura"}
            Nivel de vínculo: ${PetBond.bondLevel(this)}/10
            Momentos compartidos con esta criatura: ${PetBond.creatureInteractions(this)}
Interacciones totales del jugador: ${PetBond.totalInteractions(this)}

            📔 RECUERDOS RECIENTES
            ${memories.joinToString("\n")}
        """.trimIndent()
        AlertDialog.Builder(this)
            .setTitle("🌌 Mi perfil Zodiac Pet")
            .setMessage(message)
            .setPositiveButton("Cerrar", null)
            .show()
    }

    private fun showMemoryAlbum() {
        val creature = PetZodiac.getCurrent(this)
        if (creature == null) {
            showMessage("Primero debe nacer tu criatura zodiacal.")
            return
        }
        val entries = PetMemoryAlbum.formattedEntries(this)
        val message = if (entries.isEmpty()) "Todavía no hay momentos registrados. ¡Alimenta, juega, explora y comparte experiencias!" else
            entries.joinToString("\n\n✦ ✦ ✦\n\n")
        AlertDialog.Builder(this)
            .setTitle("📸 Álbum de ${creature.species}")
            .setMessage(message)
            .setPositiveButton("Cerrar", null)
            .show()
    }

    private fun showWeeklyEvent() {
        val event = PetWeeklyEvent.status(this)
        val message = """🌠 ${event.title}

Alimenta: ${event.feed.coerceAtMost(5)}/5
Juega: ${event.play.coerceAtMost(3)}/3
Acaricia: ${event.pet.coerceAtMost(5)}/5
Explora: ${event.explore.coerceAtMost(1)}/1

Recompensa: 50 monedas + 2 gemas
${if (event.claimed) "Recompensa ya reclamada esta semana." else if (event.completed) "¡Desafío completado! Puedes reclamar tu premio." else "Completa las cuatro metas durante esta semana."}""".trimIndent()
        AlertDialog.Builder(this)
            .setTitle("🌌 Evento semanal")
            .setMessage(message)
            .setPositiveButton(if (event.completed && !event.claimed) "RECLAMAR PREMIO" else "ENTENDIDO") { _, _ ->
                if (event.completed && !event.claimed) {
                    if (PetWeeklyEvent.claim(this)) showMessage("¡Premio semanal recibido: 50 monedas y 2 gemas!")
                    else showMessage("No se pudo reclamar el premio. Inténtalo nuevamente.")
                    refreshAll()
                }
            }
            .setNegativeButton("Cerrar", null)
            .show()
    }

    private fun refreshUniverse() {
        if (!::universeText.isInitialized || !::roomText.isInitialized) return
        val unlocked = PetUniverse.unlockedPlanets(this)
        val locked = PetUniverse.planets.filterNot { it in unlocked }
        universeText.text = buildString {
            append("Expediciones totales: ${PetUniverse.totalTrips(this@MainActivity)}\n")
            append("Hallazgos únicos: ${PetUniverse.totalDiscoveries(this@MainActivity)}/${PetUniverse.totalPossibleDiscoveries()}\n")
            append("Maestrías planetarias: ${PetUniverse.masteredPlanetsCount(this@MainActivity)}/${PetUniverse.planets.size} 🏆\n")
            append("Viajes disponibles hoy: ${PetUniverse.getDailyTripsLeft(this@MainActivity)}/3\n")
            append("\n🌗 Cielo actual: ${PetTime.getPeriod()} ${PetTime.getSkySymbol()}\n")
            append("🪐 Ambiente: ${PetTime.getActivePlanetSymbol(this@MainActivity)} ${PetTime.getActivePlanetName(this@MainActivity)}\n")
            append("✨ Efectos reducidos: ${if (PetTime.isReducedEffects(this@MainActivity)) "Activados" else "Desactivados"}\n\n")
            append("Mundos descubiertos:\n")
            unlocked.forEach { append("${it.symbol} ${it.name} · ${it.element}\n") }
            if (locked.isNotEmpty()) {
                append("\nMundos sellados:\n")
                locked.forEach { append("🔒 ${it.name} · requiere ${it.unlockAt} expediciones\n") }
            }
        }
        val room = PetUniverse.getRoom(this)
        roomText.text = "🏡 ${room.roomName} · ${room.decoration}\n👑 ${room.accessory}\n💗 Mascota: acariciar  ·  🌙 Cama: descansar  ·  ✨ Cristal: jugar"
        roomPreview.updateRoom(
            room,
            PetTime.getActivePlanetName(this),
            PetTime.getActivePlanetSymbol(this),
            PetTime.getPeriod(),
            PetZodiac.getCurrent(this),
            prefs.getString("pet_name", "") ?: "",
            PetNeeds.getStats(this),
            PetTime.isReducedEffects(this),
            PetCharacter.getPersonality(this).id,
            PetBond.bondLevel(this)
        )
    }

    private fun showEnvironmentSettings() {
        val enabled = PetTime.isReducedEffects(this)
        AlertDialog.Builder(this)
            .setTitle("🌗 Ambiente y rendimiento")
            .setMessage("El cielo cambia con la hora local. El planeta mostrado corresponde al último mundo visitado.\n\nReducir efectos: ${if (enabled) "activado" else "desactivado"}.\n\nAl activarlo, la mascota reduce sus animaciones decorativas para ahorrar batería y recursos.")
            .setPositiveButton(if (enabled) "Desactivar ahorro" else "Activar ahorro") { _, _ ->
                PetTime.setReducedEffects(this, !enabled)
                refreshUniverse()
                showMessage(if (!enabled) "Modo de efectos reducidos activado." else "Animaciones normales restauradas.")
            }
            .setNegativeButton("Cerrar", null)
            .show()
    }

    private fun showPlanetDialog() {
        if (!PetZodiac.hasCreature(this)) {
            showMessage("Primero descubre tu huevo y deja que nazca tu mascota.")
            return
        }
        val planets = PetUniverse.unlockedPlanets(this)
        if (planets.isEmpty()) return
        val choices = planets.map { "${it.symbol} ${it.name} · ${it.element}" }.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle("🚀 Elige tu destino")
            .setItems(choices) { _, which ->
                val result = PetUniverse.explore(this, planets[which].id)
                if (result.success) {
                    PetBond.record(this, "Expedición en ${planets[which].name}")
                    showProgressUpdate(PetProgress.recordAction(this, PetProgress.EXPLORE))
                }
                AlertDialog.Builder(this)
                    .setTitle(if (result.success) "✨ Expedición completada" else "🌙 Expedición pausada")
                    .setMessage(result.message)
                    .setPositiveButton("Continuar") { _, _ -> refreshAll() }
                    .show()
            }
            .setNegativeButton("Volver", null)
            .show()
    }

    private fun showDecorationDialog() {
        val options = PetUniverse.decorationOptions()
        val choices = options.map { (name, price) -> "$name · ${if (price == 0) "Gratis" else "$price monedas"}" }.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle("🏡 Decora tu refugio")
            .setItems(choices) { _, which ->
                when (val result = PetUniverse.purchaseDecoration(this, which)) {
                    null -> showMessage("No se pudo seleccionar esa decoración.")
                    "insufficient" -> showMessage("No tienes suficientes monedas.")
                    else -> showMessage(if (result.startsWith("purchased:")) "¡Decoración comprada y equipada!" else "¡Decoración equipada!")
                }
                refreshAll()
            }
            .setNegativeButton("Cerrar", null)
            .show()
    }

    private fun showAccessoryDialog() {
        val options = PetUniverse.accessoryOptions()
        val choices = options.map { (name, price) -> "$name · ${if (price == 0) "Gratis" else "$price monedas"}" }.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle("👑 Accesorios de tu mascota")
            .setItems(choices) { _, which ->
                when (val result = PetUniverse.purchaseAccessory(this, which)) {
                    null -> showMessage("No se pudo seleccionar ese accesorio.")
                    "insufficient" -> showMessage("No tienes suficientes monedas.")
                    else -> showMessage(if (result.startsWith("purchased:")) "¡Accesorio comprado y equipado!" else "¡Accesorio equipado!")
                }
                refreshAll()
            }
            .setNegativeButton("Cerrar", null)
            .show()
    }

    private fun refreshPersonality() {

        val personality =
            PetCharacter.getPersonality(this)

        personalityText.text =
            "${personality.name}\n${personality.description}"
    }

    private fun refreshStats() {

        val stats = PetNeeds.getStats(this)
        val name = prefs.getString("pet_name", "Compañero")
            ?: "Compañero"
        val creature = PetZodiac.getCurrent(this)
        val creatureLine = creature?.let {
            "${it.symbol} ${it.species} · ${it.rarity} · ${it.element}"
        } ?: "🥚 Todavía no nació tu criatura zodiacal"
        val evolutionLine = creature?.let {
            val evolution = PetEvolution.getState(this, it, stats.level)
            "${evolution.emblem} Evolución: ${evolution.title}\n${evolution.description}"
        } ?: "Tu aventura comienza con un huevo celestial."

        statsText.text = """
            ✨ $name

            $creatureLine

            $evolutionLine

            🌌 ETAPA: ${stats.stage}     ⭐ NIVEL: ${stats.level}
            ✨ Experiencia: ${stats.experience} / 500
            💜 Vínculo: ${PetBond.bondLevel(this)} / 10
            🌟 Monedas estelares: ${stats.coins}
        """.trimIndent()

        experienceBar.progress = stats.experience.coerceIn(0, 500)
        hungerBar.progress = stats.hunger.coerceIn(0, 100)
        energyBar.progress = stats.energy.coerceIn(0, 100)
        happinessBar.progress = stats.happiness.coerceIn(0, 100)
        affectionBar.progress = stats.affection.coerceIn(0, 100)
    }

    private fun makeNeedBar(parent: LinearLayout, label: String, color: Int): ProgressBar {
        val title = TextView(this).apply {
            text = label
            textSize = 13f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(Color.rgb(240, 235, 255))
            setPadding(0, 8, 0, 3)
        }
        val bar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            progress = 0
            progressTintList = ColorStateList.valueOf(color)
            progressBackgroundTintList = ColorStateList.valueOf(Color.rgb(65, 58, 91))
            minimumHeight = 12
        }
        parent.addView(title, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ))
        parent.addView(bar, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 18
        ).apply { bottomMargin = 4 })
        return bar
    }

    private fun refreshInventory() {

        val inventory = PetInventory.getInventory(this)

        val owned = PetEconomy.ownedCosmetics(this)
        val ownedNames = PetEconomy.cosmetics.filter { it.id in owned }.joinToString(", ") { it.name }
        val equippedAura = PetEconomy.equippedCosmetic(this)?.name ?: "Ninguna"
        inventoryText.text = """
            🍎 Comida: ${inventory.food}

            🧸 Juguetes: ${inventory.toys}

            💎 Cristales: ${inventory.crystals}

            ✨ Cosméticos desbloqueados: ${ownedNames.ifBlank { "Ninguno todavía" }}

            🌟 Aura equipada en esta mascota: $equippedAura
        """.trimIndent()
        if (::walletText.isInitialized) {
            val wallet = PetEconomy.wallet(this)
            walletText.text = "⭐ ${wallet.coins} monedas     💎 ${wallet.gems} gemas"
        }
    }

    private fun refreshRewards() {

        val reward = PetRewards.getDailyReward(this)

        rewardText.text = if (reward.available) {
            """
            🎁 ¡Tienes una recompensa disponible!

            🔥 Próxima racha: ${reward.streak} días
            ⭐ Monedas que recibirás: ${reward.coins}
            💎 Gemas de racha: ${reward.gems}
            """.trimIndent()
        } else {
            """
            ✅ Ya reclamaste tu recompensa de hoy.

            🔥 Racha actual: ${reward.streak} días
            🌟 ¡Vuelve mañana!
            💎 Las rachas de 7 días otorgan 3 gemas gratuitas.
            """.trimIndent()
        }
    }

    private fun refreshMiniGame() {

        val gamesPlayed = PetMiniGame.getGamesPlayed(this)

        miniGameText.text = """
            ⭐ Objetivo: atrapar 10 estrellas.

            🏆 Partidas ganadas: $gamesPlayed

            🎁 Premio base: 12 monedas y 20 XP.
            ✨ Don de tu criatura: ${PetAbilities.get(this).name}
            ${PetAbilities.get(this).description}
        """.trimIndent()
    }

    private fun refreshProgress() {
        val missions = PetProgress.getDailyMissions(this)
        missionText.text = missions.joinToString("\n\n") { mission ->
            val mark = if (mission.completed) "✅" else "▫️"
            "$mark ${mission.title}\n${mission.description}\nProgreso: ${mission.progress}/${mission.target} · Premio: ${mission.coinsReward} monedas y ${mission.experienceReward} XP"
        }

        val achievements = PetProgress.getAchievements(this)
        achievementText.text = achievements.joinToString("\n\n") { achievement ->
            val mark = if (achievement.completed) "🏅" else "🔒"
            "$mark ${achievement.title}\n${achievement.description}\nProgreso: ${achievement.progress}/${achievement.target}"
        }
    }

    private fun showProgressUpdate(update: ProgressUpdate) {
        val messages = mutableListOf<String>()
        update.completedMissions.forEach { messages.add("Misión completada: $it") }
        update.unlockedAchievements.forEach { messages.add("¡Logro desbloqueado: $it!") }
        if (messages.isNotEmpty()) {
            Toast.makeText(this, messages.joinToString("\n"), Toast.LENGTH_LONG).show()
        }
    }

    private fun claimDailyReward() {

        val reward = PetRewards.claimDailyReward(this)

        if (reward == null) {
            showMessage("¡Ya reclamaste tu premio de hoy!")
        } else {
            val gemMessage = if (reward.gems > 0) " y ${reward.gems} gemas 💎" else ""
            showMessage("¡Ganaste ${reward.coins} monedas estelares$gemMessage!")
        }

        refreshAll()
    }

    private fun showGemShop() {
        if (!PetZodiac.hasCreature(this)) {
            showMessage("Primero debe nacer tu criatura para probar y equipar sus auras.")
            return
        }
        val owned = PetEconomy.ownedCosmetics(this)
        val equipped = PetEconomy.equippedCosmetic(this)?.id
        val options = PetEconomy.cosmetics.map { item ->
            val status = when {
                item.id == equipped -> " · EQUIPADO"
                item.id in owned -> " · CONSEGUIDO (tocar para equipar)"
                else -> " · ${item.price} gemas"
            }
            "${item.glyph} ${item.name}$status\n${item.description}"
        }.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle("💎 Tienda y vestuario mágico")
            .setMessage("Las gemas se consiguen jugando. Cada 7 días consecutivos recibes 3 gemas.\n\nLos cosméticos comprados se pueden equipar en cada criatura por separado. Toca un artículo conseguido para equiparlo o quitarlo.")
            .setItems(options) { _, which ->
                val item = PetEconomy.cosmetics[which]
                val current = PetEconomy.equippedCosmetic(this)?.id
                when {
                    item.id == current -> {
                        PetEconomy.equipCosmetic(this, null)
                        showMessage("Quitaste ${item.name} de esta mascota.")
                    }
                    item.id in owned -> {
                        PetEconomy.equipCosmetic(this, item.id)
                        showMessage("¡${item.name} equipada!")
                    }
                    PetEconomy.buyCosmetic(this, item.id) -> {
                        PetEconomy.equipCosmetic(this, item.id)
                        showMessage("¡Desbloqueaste y equipaste ${item.name}!")
                    }
                    else -> showMessage("Todavía no tienes suficientes gemas. Sigue jugando y completando tus rachas.")
                }
                refreshAll()
                if (Settings.canDrawOverlays(this)) startPetService()
            }
            .setNegativeButton("Cerrar", null)
            .show()
    }

    private fun requestOverlayAndStart() {

        if (!Settings.canDrawOverlays(this)) {

            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )

            startActivityForResult(intent, requestOverlayCode)

        } else {
            startPetService()
        }
    }

    @Deprecated("Se utiliza para recibir permisos y resultados del selector de documentos.")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == requestOverlayCode) {
            if (Settings.canDrawOverlays(this)) {
                startPetService()
            } else {
                showMessage("Necesitas permitir que Zodiac Pet se muestre sobre otras aplicaciones.")
            }
            return
        }

        handleBackupResult(requestCode, resultCode, data)
    }

    private fun startPetService() {
        // Protección adicional: nunca iniciar la mascota flotante sin una criatura nacida.
        if (!PetZodiac.hasCreature(this)) {
            showMessage("Tu criatura todavía no nació. Abre un huevo para comenzar.")
            showBirthDialog()
            return
        }

        val intent = Intent(this, FloatingPetService::class.java)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
    }

    private fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
