package com.zodiacpet

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import android.view.View
import android.view.animation.LinearInterpolator
import kotlin.math.min
import kotlin.math.sin

/** Mascota vectorial nativa: dibujo ligero, sin imágenes externas ni dependencias. */
class ZodiacPetView(context: Context) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var species = "Gatito Astral"
    private var colorName = "Índigo"
    private var element = "Éter"
    private var rarity = "Común"
    private var expression = "happy"
    private var accessory = ""
    private var aura = ""
    private var stage = 1
    private var branchId = "cosmic"
    private var hasCreature = false
    private var eyesClosed = false
    private var motionPhase = 0f
    private var motionAnimator: ValueAnimator? = null

    fun setCreatureData(creature: ZodiacCreature?, evolutionStage: Int, mood: String, roomAccessory: String, cosmetic: String) {
        hasCreature = creature != null
        creature?.let {
            species = it.species
            colorName = it.color
            element = it.element
            rarity = it.rarity
            val prefs = context.getSharedPreferences("zodiac_pet_data", Context.MODE_PRIVATE)
            branchId = prefs.getString("evolution_branch_${it.id}", prefs.getString("evolution_branch", "cosmic")) ?: "cosmic"
        }
        stage = evolutionStage
        expression = mood
        accessory = roomAccessory
        aura = cosmetic
        invalidate()
    }

    fun setReaction(mood: String) {
        expression = mood
        invalidate()
    }

    /** Movimiento secundario de alas y cola, sincronizado con la personalidad evolutiva. */
    fun playIdleMotion(branchId: String) {
        motionAnimator?.cancel()
        val duration = when (branchId) {
            "flame", "adventurer", "champion" -> 520L
            "tide", "dreamkeeper", "guardian" -> 1050L
            else -> 780L
        }
        motionAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
            this.duration = duration
            repeatCount = 1
            repeatMode = ValueAnimator.REVERSE
            interpolator = LinearInterpolator()
            addUpdateListener { animator ->
                motionPhase = sin((animator.animatedValue as Float) * Math.PI).toFloat()
                invalidate()
            }
            start()
        }
    }

    fun stopIdleMotion() {
        motionAnimator?.cancel()
        motionAnimator = null
        motionPhase = 0f
        invalidate()
    }

    /** Parpadeo localizado: el cuerpo conserva su forma. */
    fun blink() {
        if (expression == "sleep" || expression == "tired") return
        eyesClosed = true
        invalidate()
        postDelayed({ eyesClosed = false; invalidate() }, 145L)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val side = min(width, height).toFloat()
        if (side <= 0f) return
        val save = canvas.save()
        canvas.translate((width - side) / 2f, (height - side) / 2f)
        canvas.scale(side / 150f, side / 150f)
        val base = creatureColor()
        val light = lighten(base, 55)
        val rarityColor = when (rarity) {
            "Celestial" -> Color.rgb(255, 245, 170)
            "Legendaria" -> Color.rgb(255, 205, 95)
            "Épica" -> Color.rgb(220, 160, 255)
            "Rara" -> Color.rgb(125, 220, 255)
            "Poco común" -> Color.rgb(155, 235, 185)
            else -> Color.rgb(225, 220, 255)
        }

        // Aura cromática: cada rareza irradia su propio color y presencia.
        val glowAlpha = when (rarity) {
            "Celestial" -> 145
            "Legendaria" -> 125
            "Épica" -> 108
            "Rara" -> 92
            "Poco común" -> 78
            else -> 58
        }
        paint.style = Paint.Style.FILL
        paint.shader = RadialGradient(
            75f, 76f, 72f,
            intArrayOf(
                Color.argb(glowAlpha, Color.red(rarityColor), Color.green(rarityColor), Color.blue(rarityColor)),
                Color.argb(glowAlpha / 3, Color.red(rarityColor), Color.green(rarityColor), Color.blue(rarityColor)),
                Color.TRANSPARENT
            ),
            floatArrayOf(0f, 0.58f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(75f, 76f, 72f, paint)
        paint.shader = null
        // La etapa avanzada amplía la presencia del halo sin alterar el tamaño táctil.
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = if (rarity == "Celestial") 3.5f else 2.2f
        paint.color = rarityColor
        canvas.drawOval(12f, 22f, 138f, 128f, paint)
        if (stage >= 3) {
            paint.strokeWidth = if (stage == 4) 1.8f else 1.2f
            paint.color = Color.argb(if (stage == 4) 190 else 125,
                Color.red(rarityColor), Color.green(rarityColor), Color.blue(rarityColor))
            canvas.drawOval(16f, 26f, 134f, 124f, paint)
        }
        paint.style = Paint.Style.FILL
        paint.color = rarityColor
        canvas.drawCircle(18f, 47f, 3f, paint)
        canvas.drawCircle(128f, 103f, 3f, paint)

        // Detalles elementales que distinguen familias de criaturas.
        val elementColor = when (element.lowercase()) {
            "fuego" -> Color.rgb(255, 145, 65)
            "agua" -> Color.rgb(95, 205, 255)
            "tierra" -> Color.rgb(125, 205, 125)
            "aire" -> Color.rgb(180, 225, 255)
            else -> Color.rgb(205, 175, 255)
        }
        paint.style = Paint.Style.FILL
        paint.color = elementColor
        canvas.drawCircle(29f, 35f, 3f, paint)
        canvas.drawCircle(121f, 35f, 3f, paint)
        canvas.drawCircle(75f, 132f, 2.5f, paint)

        // Efectos ambientales propios del elemento natal de la criatura.
        paint.style = Paint.Style.STROKE
        paint.strokeCap = Paint.Cap.ROUND
        paint.strokeJoin = Paint.Join.ROUND
        paint.strokeWidth = 2.8f
        paint.color = elementColor
        when (element.lowercase()) {
            "fuego" -> {
                for (i in 0..2) {
                    val x = 43f + i * 32f
                    val flame = Path().apply {
                        moveTo(x, 127f)
                        cubicTo(x - 8f, 116f - motionPhase * 3f, x + 9f, 112f, x, 101f - motionPhase * 4f)
                    }
                    canvas.drawPath(flame, paint)
                }
                paint.style = Paint.Style.FILL
                paint.color = Color.rgb(255, 210, 105)
                canvas.drawCircle(43f, 119f, 2f, paint)
                canvas.drawCircle(107f, 119f, 2f, paint)
            }
            "agua" -> {
                paint.strokeWidth = 2.2f
                canvas.drawArc(13f, 46f, 34f, 78f, 205f, 245f, false, paint)
                canvas.drawArc(116f, 83f, 139f, 116f, 20f, 245f, false, paint)
                paint.style = Paint.Style.FILL
                canvas.drawCircle(25f, 91f - motionPhase * 5f, 3f, paint)
                canvas.drawCircle(126f, 48f + motionPhase * 4f, 2.5f, paint)
                canvas.drawCircle(113f, 25f, 1.8f, paint)
            }
            "tierra" -> {
                val leafLeft = Path().apply {
                    moveTo(22f, 104f); cubicTo(8f, 89f, 15f, 78f, 34f, 85f)
                    cubicTo(36f, 99f, 30f, 105f, 22f, 104f); close()
                }
                val leafRight = Path().apply {
                    moveTo(128f, 104f); cubicTo(142f, 89f, 135f, 78f, 116f, 85f)
                    cubicTo(114f, 99f, 120f, 105f, 128f, 104f); close()
                }
                paint.style = Paint.Style.FILL
                canvas.drawPath(leafLeft, paint)
                canvas.drawPath(leafRight, paint)
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 1.4f
                canvas.drawLine(19f, 91f, 31f, 99f, paint)
                canvas.drawLine(131f, 91f, 119f, 99f, paint)
            }
            "aire" -> {
                paint.strokeWidth = 2.1f
                canvas.drawArc(9f, 39f, 48f, 91f, 205f + motionPhase * 12f, 125f, false, paint)
                canvas.drawArc(102f, 58f, 141f, 110f, 20f - motionPhase * 12f, 125f, false, paint)
                canvas.drawArc(40f, 7f, 110f, 36f, 190f, 160f, false, paint)
                paint.style = Paint.Style.FILL
                canvas.drawCircle(24f, 52f, 2f, paint)
                canvas.drawCircle(127f, 76f, 2f, paint)
            }
            else -> {
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 1.8f
                canvas.drawCircle(22f, 72f, 7f + motionPhase * 2f, paint)
                canvas.drawCircle(128f, 67f, 5f + motionPhase * 1.5f, paint)
                paint.style = Paint.Style.FILL
                val sparkle = Path().apply {
                    moveTo(28f, 22f); lineTo(31f, 29f); lineTo(38f, 32f)
                    lineTo(31f, 35f); lineTo(28f, 42f); lineTo(25f, 35f)
                    lineTo(18f, 32f); lineTo(25f, 29f); close()
                }
                canvas.drawPath(sparkle, paint)
                canvas.drawCircle(118f, 113f, 2.5f, paint)
            }
        }
        paint.style = Paint.Style.FILL

        // Cada etapa cambia la escala de la criatura sin alterar el marco de rareza.
        val evolutionScale = when (stage.coerceIn(1, 4)) {
            1 -> 0.86f
            2 -> 0.93f
            3 -> 1.0f
            else -> 1.045f
        }
        canvas.save()
        canvas.scale(evolutionScale, evolutionScale, 75f, 82f)

        // Cola adaptada a la anatomía de cada especie.
        paint.style = Paint.Style.STROKE
        paint.strokeCap = Paint.Cap.ROUND
        paint.strokeWidth = when {
            species.contains("Tortuga", true) -> 7f
            species.contains("Búho", true) -> 8f
            species.contains("Ballena", true) -> 15f
            else -> 13f
        }
        paint.color = base
        val tail = Path().apply {
            when {
                species.contains("Tortuga", true) -> {
                    moveTo(101f, 112f); cubicTo(117f, 115f, 121f, 124f, 128f, 120f)
                }
                species.contains("Axolote", true) -> {
                    moveTo(96f, 108f); cubicTo(113f, 110f, 123f, 104f, 132f, 99f)
                }
                species.contains("Ballena", true) -> {
                    moveTo(99f, 103f); cubicTo(127f, 109f, 135f, 93f, 133f, 78f)
                    moveTo(133f, 78f); cubicTo(124f, 67f, 116f, 70f, 111f, 78f)
                    moveTo(133f, 78f); cubicTo(143f, 67f, 149f, 72f, 148f, 84f)
                }
                species.contains("Ciervo", true) -> {
                    moveTo(99f, 103f); cubicTo(126f, 112f, 132f, 89f, 120f, 82f)
                }
                species.contains("Unicornio", true) -> {
                    moveTo(99f, 103f); cubicTo(128f, 111f, 139f, 91f, 128f, 78f)
                }
                species.contains("Búho", true) -> {
                    moveTo(99f, 105f); cubicTo(116f, 112f, 119f, 105f, 124f, 99f)
                }
                species.contains("Conejito", true) -> {
                    moveTo(99f, 105f); cubicTo(119f, 111f, 126f, 98f, 118f, 91f)
                }
                else -> {
                    moveTo(99f, 103f); cubicTo(139f, 112f, 132f, 69f, 111f, 78f)
                }
            }
        }
        canvas.save()
        canvas.rotate(motionPhase * 22f, 105f, 90f)
        canvas.drawPath(tail, paint)
        paint.strokeWidth = 2.8f
        paint.color = light
        canvas.drawPath(tail, paint)
        canvas.restore()

        // Solo las especies aladas desarrollan alas; crecer no cambia su anatomía.
        val hasNaturalWings = species.contains("Fénix", true) ||
            species.contains("Dragón", true) || species.contains("Grifo", true) ||
            species.contains("Búho", true)
        if (hasNaturalWings) {
            paint.style = Paint.Style.FILL
            paint.color = lighten(base, 25)
            canvas.save()
            canvas.rotate(-motionPhase * 19f, 48f, 70f)
            val wing = Path().apply { moveTo(47f, 80f); cubicTo(12f, 46f, 20f, 27f, 55f, 57f); close() }
            canvas.drawPath(wing, paint)
            val wing2 = Path().apply { moveTo(103f, 80f); cubicTo(138f, 46f, 130f, 27f, 95f, 57f); close() }
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 1.8f
            paint.color = Color.argb(210, 255, 245, 220)
            canvas.drawLine(39f, 65f, 51f, 69f, paint)
            canvas.drawLine(34f, 54f, 48f, 62f, paint)
            canvas.restore()
            canvas.save()
            canvas.rotate(motionPhase * 19f, 102f, 70f)
            paint.style = Paint.Style.FILL
            paint.color = lighten(base, 25)
            canvas.drawPath(wing2, paint)
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 1.8f
            paint.color = Color.argb(210, 255, 245, 220)
            canvas.drawLine(111f, 65f, 99f, 69f, paint)
            canvas.drawLine(116f, 54f, 102f, 62f, paint)
            canvas.restore()
            paint.style = Paint.Style.FILL
        }

        // Siluetas distintivas: cada familia tiene una anatomía propia.
        paint.style = Paint.Style.STROKE
        paint.strokeCap = Paint.Cap.ROUND
        paint.strokeJoin = Paint.Join.ROUND
        paint.strokeWidth = 5.5f
        paint.color = darken(base)
        when {
            species.contains("Ciervo", true) -> {
                val antlers = Path().apply {
                    moveTo(57f, 51f); cubicTo(42f, 37f, 48f, 25f, 39f, 18f)
                    moveTo(45f, 31f); lineTo(33f, 28f)
                    moveTo(93f, 51f); cubicTo(108f, 37f, 102f, 25f, 111f, 18f)
                    moveTo(105f, 31f); lineTo(117f, 28f)
                }
                canvas.drawPath(antlers, paint)
                paint.strokeWidth = 2f
                paint.color = lighten(base, 75)
                canvas.drawPath(antlers, paint)
            }
            species.contains("Dragón", true) || species.contains("Nebular", true) -> {
                val horns = Path().apply {
                    moveTo(49f, 55f); cubicTo(34f, 42f, 39f, 26f, 29f, 23f)
                    moveTo(101f, 55f); cubicTo(116f, 42f, 111f, 26f, 121f, 23f)
                }
                canvas.drawPath(horns, paint)
                paint.style = Paint.Style.FILL
                paint.color = rarityColor
                canvas.drawCircle(29f, 23f, 3f, paint)
                canvas.drawCircle(121f, 23f, 3f, paint)
            }
            species.contains("Grifo", true) -> {
                paint.style = Paint.Style.FILL
                // Pico curvo y pecho plumoso: silueta de ave rapaz, no de felino.
                paint.color = Color.rgb(235, 185, 95)
                val beak = Path().apply {
                    moveTo(68f, 78f); cubicTo(72f, 81f, 82f, 80f, 82f, 84f)
                    cubicTo(81f, 91f, 75f, 98f, 72f, 101f)
                    cubicTo(75f, 91f, 69f, 89f, 68f, 78f); close()
                }
                canvas.drawPath(beak, paint)
                paint.color = lighten(base, 65)
                canvas.drawOval(34f, 92f, 116f, 132f, paint)
                // Plumas superpuestas en el pecho.
                paint.color = Color.argb(185, 255, 239, 195)
                for (i in 0..3) {
                    val x = 57f + i * 12f
                    val feather = Path().apply {
                        moveTo(x, 98f); cubicTo(x - 5f, 108f, x - 2f, 116f, x + 2f, 120f)
                        cubicTo(x + 7f, 110f, x + 5f, 103f, x, 98f); close()
                    }
                    canvas.drawPath(feather, paint)
                }
                // Garras doradas visibles bajo el cuerpo.
                paint.color = Color.rgb(245, 195, 95)
                for (x in listOf(52f, 98f)) {
                    val talon = Path().apply {
                        moveTo(x - 5f, 119f); lineTo(x + 5f, 119f)
                        lineTo(x + 2f, 132f); lineTo(x, 127f); lineTo(x - 2f, 132f); close()
                    }
                    canvas.drawPath(talon, paint)
                }
                paint.color = rarityColor
                canvas.drawCircle(75f, 91f, 2.5f, paint)
            }
            species.contains("Unicornio", true) -> {
                paint.style = Paint.Style.FILL
                // Cuerno en espiral y crin fluida que cae por un costado.
                paint.color = Color.rgb(255, 235, 190)
                val horn = Path().apply {
                    moveTo(69f, 52f); lineTo(75f, 8f); lineTo(82f, 52f); close()
                }
                canvas.drawPath(horn, paint)
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 2f
                paint.color = Color.rgb(255, 170, 220)
                canvas.drawLine(71f, 42f, 79f, 31f, paint)
                canvas.drawLine(73f, 29f, 77f, 23f, paint)
                paint.style = Paint.Style.FILL
                paint.color = Color.rgb(255, 205, 235)
                canvas.drawOval(38f, 43f, 58f, 69f, paint)
                canvas.drawOval(92f, 43f, 112f, 69f, paint)
                val mane = Path().apply {
                    moveTo(43f, 48f); cubicTo(26f, 58f, 35f, 76f, 24f, 91f)
                    cubicTo(42f, 87f, 49f, 69f, 55f, 57f); close()
                    moveTo(48f, 47f); cubicTo(42f, 34f, 51f, 28f, 61f, 39f)
                    cubicTo(59f, 47f, 55f, 52f, 48f, 47f); close()
                }
                paint.color = Color.rgb(255, 150, 215)
                canvas.drawPath(mane, paint)
                paint.color = Color.rgb(175, 205, 255)
                canvas.drawLine(34f, 67f, 29f, 84f, paint)
            }
            species.contains("Axolote", true) -> {
                // Branquias externas ramificadas, rasgo inconfundible del ajolote.
                paint.style = Paint.Style.STROKE
                paint.strokeCap = Paint.Cap.ROUND
                paint.strokeWidth = 3.2f
                paint.color = Color.rgb(255, 145, 185)
                for (side in listOf(-1f, 1f)) {
                    val x = if (side < 0f) 39f else 111f
                    for (i in 0..2) {
                        val y = 65f + i * 8f
                        val gill = Path().apply {
                            val gillSway = motionPhase * side * (1.5f + i * 0.35f)
                            moveTo(x, y + 8f)
                            cubicTo(x + side * 4f + gillSway, y + 3f, x + side * 7f + gillSway, y - 1f, x + side * 10f + gillSway, y - 5f)
                            moveTo(x + side * 4f, y + 3f)
                            lineTo(x + side * 11f + gillSway, y + 1f)
                        }
                        canvas.drawPath(gill, paint)
                    }
                }
                paint.style = Paint.Style.FILL
                paint.color = lighten(base, 70)
                canvas.drawOval(52f, 93f, 98f, 119f, paint)
                // Aleta caudal ondulada.
                paint.color = Color.argb(210, 255, 165, 200)
                val fin = Path().apply {
                    moveTo(94f, 108f); cubicTo(112f, 98f, 120f, 105f, 133f, 94f)
                    cubicTo(128f, 113f, 114f, 121f, 96f, 116f); close()
                }
                canvas.drawPath(fin, paint)
                paint.color = Color.rgb(255, 190, 210)
                canvas.drawOval(69f, 91f, 81f, 98f, paint)
            }
            species.contains("Tortuga", true) -> {
                // Caparazón abombado con placas hexagonales y cuatro patas cortas.
                paint.style = Paint.Style.FILL
                paint.color = darken(base)
                canvas.drawOval(35f, 85f, 115f, 132f, paint)
                paint.color = lighten(base, 55)
                canvas.drawOval(43f, 89f, 107f, 125f, paint)
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 2f
                paint.color = rarityColor
                val shell = Path().apply {
                    moveTo(75f, 91f); lineTo(88f, 97f); lineTo(88f, 110f)
                    lineTo(75f, 118f); lineTo(62f, 110f); lineTo(62f, 97f); close()
                    moveTo(62f, 97f); lineTo(50f, 94f); lineTo(45f, 105f); lineTo(62f, 110f)
                    moveTo(88f, 97f); lineTo(100f, 94f); lineTo(105f, 105f); lineTo(88f, 110f)
                    moveTo(62f, 110f); lineTo(55f, 121f); lineTo(75f, 125f)
                    moveTo(88f, 110f); lineTo(95f, 121f); lineTo(75f, 125f)
                }
                canvas.drawPath(shell, paint)
                paint.style = Paint.Style.FILL
                paint.color = base
                canvas.drawOval(31f, 111f, 51f, 132f, paint)
                canvas.drawOval(99f, 111f, 119f, 132f, paint)
                canvas.drawOval(48f, 119f, 65f, 137f, paint)
                canvas.drawOval(85f, 119f, 102f, 137f, paint)
            }
            species.contains("Fénix", true) -> {
                paint.style = Paint.Style.FILL
                paint.color = Color.rgb(255, 174, 66)
                val crest = Path().apply {
                    moveTo(62f, 49f); cubicTo(48f, 26f, 58f, 17f, 70f, 37f)
                    cubicTo(73f, 18f, 89f, 19f, 86f, 47f); close()
                }
                canvas.drawPath(crest, paint)
                paint.color = Color.rgb(255, 225, 125)
                canvas.drawCircle(73f, 39f, 3f, paint)
            }
        }
        paint.style = Paint.Style.FILL

        // Orejas según la especie
        paint.style = Paint.Style.FILL
        paint.color = base
        // Las orejas acompañan el movimiento de reposo con una flexión sutil.
        val earSway = motionPhase * if (species.contains("Conejito", true)) 3.2f else 1.8f
        val ears = Path().apply {
            if (species.contains("Conejito", true) || species.contains("Gatito", true) || species.contains("Zorrito", true) || species.contains("Zorro", true)) {
                moveTo(45f, 57f); cubicTo(30f + earSway, 9f, 53f + earSway, 14f, 63f, 51f)
                moveTo(87f, 51f); cubicTo(97f - earSway, 14f, 120f - earSway, 9f, 105f, 57f)
            } else {
                moveTo(42f, 57f); lineTo(43f + earSway, 25f); lineTo(67f, 49f)
                moveTo(83f, 49f); lineTo(107f - earSway, 25f); lineTo(108f, 57f)
            }
            close()
        }
        canvas.drawPath(ears, paint)
        // Interior de orejas y penachos: solo aparecen donde corresponde a la anatomía.
        when {
            species.contains("Conejito", true) -> {
                paint.color = Color.rgb(245, 155, 185)
                canvas.drawOval(43f + earSway * 0.35f, 27f, 53f + earSway, 51f, paint)
                canvas.drawOval(97f - earSway, 27f, 107f - earSway * 0.35f, 51f, paint)
            }
            species.contains("Gatito", true) || species.contains("Zorrito", true) || species.contains("Zorro", true) -> {
                paint.color = lighten(base, 65)
                val innerLeft = Path().apply {
                    moveTo(45f, 48f); lineTo(45f + earSway, 27f); lineTo(57f, 49f); close()
                }
                val innerRight = Path().apply {
                    moveTo(93f, 49f); lineTo(105f - earSway, 27f); lineTo(105f, 48f); close()
                }
                canvas.drawPath(innerLeft, paint)
                canvas.drawPath(innerRight, paint)
                paint.color = Color.rgb(245, 170, 190)
                canvas.drawCircle(49f + earSway * 0.4f, 43f, 2f, paint)
                canvas.drawCircle(101f - earSway * 0.4f, 43f, 2f, paint)
            }
            species.contains("Ciervo", true) -> {
                paint.color = Color.rgb(225, 175, 145)
                canvas.drawOval(45f, 34f, 54f, 51f, paint)
                canvas.drawOval(96f, 34f, 105f, 51f, paint)
            }
            species.contains("Búho", true) || species.contains("Grifo", true) -> {
                paint.color = lighten(base, 72)
                val featherTufts = Path().apply {
                    moveTo(42f, 51f); cubicTo(34f, 34f, 39f, 25f, 49f, 43f)
                    moveTo(108f, 51f); cubicTo(116f, 34f, 111f, 25f, 101f, 43f)
                }
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 3f
                paint.strokeCap = Paint.Cap.ROUND
                canvas.drawPath(featherTufts, paint)
                paint.style = Paint.Style.FILL
            }
        }

        // Respiración sutil: el cuerpo se expande y relaja durante el gesto de reposo.
        val breathing = motionPhase * 0.018f
        canvas.save()
        canvas.scale(1f + breathing, 1f - breathing * 0.45f, 75f, 83f)
        paint.color = Color.argb(100, 25, 20, 65)
        canvas.drawOval(35f, 91f, 115f, 137f, paint)
        paint.shader = RadialGradient(58f, 57f, 65f, intArrayOf(light, base, darken(base)), floatArrayOf(0f, .68f, 1f), Shader.TileMode.CLAMP)
        canvas.drawOval(31f, 42f, 119f, 124f, paint)
        paint.shader = null
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2.5f
        paint.color = rarityColor
        canvas.drawOval(31f, 42f, 119f, 124f, paint)
        paint.style = Paint.Style.FILL
        canvas.restore()

        // Placas, vientre y rasgos anatómicos propios de cada especie.
        when {
            species.contains("Dragón", true) -> {
                paint.shader = RadialGradient(75f, 101f, 25f,
                    intArrayOf(lighten(base, 82), lighten(base, 28), Color.TRANSPARENT),
                    null, Shader.TileMode.CLAMP)
                canvas.drawOval(57f, 91f, 93f, 119f, paint)
                paint.shader = null
                paint.color = darken(base)
                val muzzle = Path().apply {
                    moveTo(59f, 88f); cubicTo(63f, 98f, 87f, 98f, 91f, 88f)
                    cubicTo(85f, 105f, 65f, 105f, 59f, 88f); close()
                }
                canvas.drawPath(muzzle, paint)
                paint.color = rarityColor
                canvas.drawCircle(64f, 101f, 2f, paint)
                canvas.drawCircle(86f, 101f, 2f, paint)
                paint.color = lighten(base, 90)
                for (i in 0..2) {
                    val x = 65f + i * 10f
                    val scale = Path().apply {
                        moveTo(x, 47f); lineTo(x + 5f, 38f); lineTo(x + 10f, 48f); close()
                    }
                    canvas.drawPath(scale, paint)
                }
            }
            species.contains("Fénix", true) -> {
                paint.color = Color.argb(210, 255, 195, 80)
                val bib = Path().apply {
                    moveTo(58f, 92f); cubicTo(62f, 119f, 88f, 119f, 92f, 92f)
                    cubicTo(82f, 104f, 68f, 104f, 58f, 92f); close()
                }
                canvas.drawPath(bib, paint)
                paint.color = Color.rgb(255, 245, 190)
                canvas.drawCircle(75f, 108f, 3f, paint)
            }
            species.contains("Grifo", true) -> {
                paint.color = Color.rgb(245, 195, 105)
                val beak = Path().apply {
                    moveTo(69f, 83f); lineTo(81f, 83f); lineTo(75f, 96f); close()
                }
                canvas.drawPath(beak, paint)
                paint.color = lighten(base, 85)
                canvas.drawOval(54f, 96f, 96f, 120f, paint)
            }
            species.contains("Unicornio", true) -> {
                paint.color = Color.rgb(255, 220, 240)
                canvas.drawOval(54f, 96f, 96f, 120f, paint)
                paint.color = Color.rgb(255, 190, 225)
                canvas.drawArc(42f, 43f, 108f, 83f, 190f, 160f, false, paint)
            }
            species.contains("Axolote", true) -> {
                paint.color = lighten(base, 65)
                canvas.drawOval(53f, 91f, 97f, 118f, paint)
                paint.color = Color.rgb(255, 135, 175)
                canvas.drawCircle(75f, 97f, 3f, paint)
            }
            species.contains("Tortuga", true) -> {
                paint.color = lighten(base, 70)
                canvas.drawOval(57f, 91f, 93f, 117f, paint)
                paint.color = Color.rgb(70, 105, 75)
                canvas.drawCircle(75f, 98f, 2f, paint)
            }
            species.contains("Ciervo", true) -> {
                // Hocico suave y motas claras para una identidad de cervatillo.
                paint.color = lighten(base, 72)
                canvas.drawOval(59f, 91f, 91f, 116f, paint)
                paint.color = Color.rgb(245, 225, 190)
                for (x in listOf(52f, 63f, 87f, 98f)) {
                    canvas.drawCircle(x, 79f + (if (x == 52f || x == 98f) 3f else 0f), 2.1f, paint)
                }
                paint.color = Color.rgb(105, 65, 65)
                canvas.drawCircle(75f, 97f, 2.4f, paint)
                paint.color = Color.argb(145, 255, 255, 255)
                canvas.drawCircle(73f, 95f, 1f, paint)
            }
            species.contains("Búho", true) -> {
                paint.color = Color.argb(115, 255, 235, 180)
                canvas.drawOval(39f, 61f, 72f, 96f, paint)
                canvas.drawOval(78f, 61f, 111f, 96f, paint)
                paint.color = Color.rgb(245, 190, 90)
                val beak = Path().apply {
                    moveTo(70f, 88f); lineTo(80f, 88f); lineTo(75f, 98f); close()
                }
                canvas.drawPath(beak, paint)
            }
            species.contains("Ballena", true) -> {
                paint.color = lighten(base, 70)
                canvas.drawOval(43f, 91f, 107f, 119f, paint)
                paint.color = Color.argb(170, 120, 225, 255)
                val waterSpout = Path().apply {
                    moveTo(69f, 45f); cubicTo(58f, 31f, 68f, 25f, 65f, 17f)
                    moveTo(78f, 45f); cubicTo(91f, 31f, 80f, 25f, 86f, 17f)
                }
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 3f
                canvas.drawPath(waterSpout, paint)
                paint.style = Paint.Style.FILL
            }
            species.contains("Zorrito", true) || species.contains("Zorro", true) -> {
                paint.color = lighten(base, 72)
                val muzzle = Path().apply {
                    moveTo(57f, 87f); cubicTo(61f, 100f, 89f, 100f, 93f, 87f)
                    cubicTo(86f, 111f, 64f, 111f, 57f, 87f); close()
                }
                canvas.drawPath(muzzle, paint)
                paint.color = Color.rgb(55, 42, 58)
                canvas.drawCircle(75f, 96f, 3.5f, paint)
                paint.color = Color.argb(150, 255, 255, 255)
                canvas.drawCircle(73f, 94f, 1.2f, paint)
            }
            species.contains("Conejito", true) -> {
                paint.color = lighten(base, 72)
                canvas.drawOval(58f, 91f, 92f, 119f, paint)
                paint.color = Color.rgb(235, 145, 170)
                canvas.drawCircle(75f, 94f, 3f, paint)
            }
            else -> {
                paint.color = Color.argb(55, 255, 255, 255)
                canvas.drawOval(53f, 101f, 97f, 119f, paint)
            }
        }

        // La anatomía gana rasgos propios en cada etapa, además de crecer.
        drawEvolutionStage(canvas, base, rarityColor)

        // Brillo especular: da sensación de material pulido y volumen.
        paint.shader = RadialGradient(51f, 57f, 31f,
            intArrayOf(Color.argb(125, 255, 255, 255), Color.argb(0, 255, 255, 255)),
            null, Shader.TileMode.CLAMP)
        canvas.drawOval(36f, 47f, 91f, 104f, paint)
        paint.shader = null

        // La personalidad también se expresa en el rostro, no solo en el movimiento.
        val cheekColor = when (expression) {
            "excited" -> Color.argb(155, 255, 105, 155)
            "curious" -> Color.argb(115, 90, 220, 225)
            "mystic" -> Color.argb(135, 190, 145, 255)
            "content" -> Color.argb(85, 145, 220, 175)
            "sad" -> Color.argb(65, 125, 175, 255)
            "tired", "sleep" -> Color.argb(75, 155, 145, 205)
            else -> Color.argb(105, 255, 125, 170)
        }
        paint.color = cheekColor
        val cheekSize = if (expression == "excited") 9f else 8f
        canvas.drawCircle(48f, 88f, cheekSize, paint)
        canvas.drawCircle(102f, 88f, cheekSize, paint)
        val sleepy = expression == "sleep" || expression == "tired" || eyesClosed
        paint.color = Color.rgb(35, 28, 65)
        if (sleepy || expression == "content") {
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = if (expression == "content") 2.6f else 3f
            canvas.drawArc(47f, 66f, 65f, 81f, 15f, 150f, false, paint)
            canvas.drawArc(85f, 66f, 103f, 81f, 15f, 150f, false, paint)
            paint.style = Paint.Style.FILL
        } else {
            val gazeOffset = when (expression) {
                "excited" -> -1.2f
                "sad" -> 1.2f
                "curious" -> 3.2f
                "mystic" -> -0.5f
                else -> 0f
            }
            when {
                species.contains("Búho", true) -> {
                    paint.color = Color.argb(235, 255, 242, 205)
                    canvas.drawOval(44f, 61f, 68f, 88f, paint)
                    canvas.drawOval(82f, 61f, 106f, 88f, paint)
                    paint.color = Color.rgb(42, 35, 72)
                    canvas.drawCircle(57f + gazeOffset, 75f, 7f, paint)
                    canvas.drawCircle(95f + gazeOffset, 75f, 7f, paint)
                }
                species.contains("Gatito", true) || species.contains("Zorrito", true) || species.contains("Zorro", true) -> {
                    canvas.drawOval(51f, 64f, 62f, 85f, paint)
                    canvas.drawOval(88f, 64f, 99f, 85f, paint)
                    paint.color = Color.WHITE
                    canvas.drawCircle(54f + gazeOffset, 69f, 2.8f, paint)
                    canvas.drawCircle(91f + gazeOffset, 69f, 2.8f, paint)
                }
                else -> {
                    canvas.drawOval(48f, 65f, 65f, 84f, paint)
                    canvas.drawOval(85f, 65f, 102f, 84f, paint)
                    paint.color = Color.WHITE
                    canvas.drawCircle(54f + gazeOffset, 69f, 4f, paint)
                    canvas.drawCircle(91f + gazeOffset, 69f, 4f, paint)
                }
            }
            paint.color = Color.argb(190, 150, 220, 255)
            canvas.drawCircle(58f + gazeOffset, 79f, 2f, paint)
            canvas.drawCircle(95f + gazeOffset, 79f, 2f, paint)
        }
        // Cejas: curiosidad elevada, alegría abierta y calma relajada.
        if (expression == "sad" || expression == "excited" || expression == "curious" || expression == "mystic") {
            paint.style = Paint.Style.STROKE
            paint.strokeCap = Paint.Cap.ROUND
            paint.strokeWidth = 2.4f
            paint.color = Color.rgb(65, 48, 92)
            when (expression) {
                "sad" -> {
                    canvas.drawLine(48f, 61f, 63f, 65f, paint)
                    canvas.drawLine(87f, 65f, 102f, 61f, paint)
                }
                "curious" -> {
                    canvas.drawArc(47f, 54f, 65f, 66f, 190f, 155f, false, paint)
                    canvas.drawLine(87f, 61f, 102f, 61f, paint)
                }
                else -> {
                    canvas.drawArc(47f, 56f, 65f, 66f, 190f, 155f, false, paint)
                    canvas.drawArc(85f, 56f, 103f, 66f, 195f, 155f, false, paint)
                }
            }
            paint.style = Paint.Style.FILL
        }
        paint.color = Color.rgb(85, 45, 80)
        canvas.drawCircle(75f, 91f, 3f, paint)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2f
        when (expression) {
            "sad" -> canvas.drawArc(67f, 97f, 83f, 109f, 205f, 130f, false, paint)
            "excited" -> canvas.drawOval(69f, 97f, 81f, 108f, paint)
            "curious" -> canvas.drawCircle(75f, 103f, 3.2f, paint)
            else -> canvas.drawArc(67f, 94f, 83f, 108f, 20f, 140f, false, paint)
        }
        paint.style = Paint.Style.FILL

        if (expression == "excited" || expression == "mystic") {
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 2f
            paint.color = if (expression == "mystic") Color.rgb(210, 180, 255) else Color.rgb(255, 235, 145)
            canvas.drawArc(46f, 59f, 66f, 75f, 190f, 155f, false, paint)
            canvas.drawArc(84f, 59f, 104f, 75f, 195f, 155f, false, paint)
            paint.style = Paint.Style.FILL
            if (expression == "mystic") {
                canvas.drawCircle(42f, 51f, 2.2f, paint)
                canvas.drawCircle(108f, 53f, 2.2f, paint)
            }
        }

        // Iris y reflejos adicionales para una mirada más viva.
        if (!sleepy) {
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 1.5f
            paint.color = rarityColor
            canvas.drawOval(46f, 63f, 67f, 86f, paint)
            canvas.drawOval(83f, 63f, 104f, 86f, paint)
            paint.style = Paint.Style.FILL
            paint.color = Color.argb(180, 255, 255, 255)
            canvas.drawCircle(51f, 74f, 1.5f, paint)
            canvas.drawCircle(88f, 74f, 1.5f, paint)
        }

        // Rasgos faciales secundarios que refuerzan la identidad de cada especie.
        when {
            species.contains("Gatito", true) -> {
                paint.style = Paint.Style.STROKE
                paint.strokeCap = Paint.Cap.ROUND
                paint.strokeWidth = 1.4f
                paint.color = Color.argb(190, 245, 235, 255)
                canvas.drawLine(43f, 91f, 25f, 87f, paint)
                canvas.drawLine(44f, 96f, 25f, 98f, paint)
                canvas.drawLine(107f, 91f, 125f, 87f, paint)
                canvas.drawLine(106f, 96f, 125f, 98f, paint)
                paint.style = Paint.Style.FILL
            }
            species.contains("Conejito", true) -> {
                paint.color = Color.WHITE
                canvas.drawRoundRect(70f, 100f, 75f, 108f, 1.5f, 1.5f, paint)
                canvas.drawRoundRect(76f, 100f, 81f, 108f, 1.5f, 1.5f, paint)
                paint.color = Color.argb(90, 255, 145, 175)
                canvas.drawOval(68f, 99f, 76f, 102f, paint)
                canvas.drawOval(75f, 99f, 83f, 102f, paint)
            }
            species.contains("Ballena", true) -> {
                paint.color = Color.argb(180, 35, 105, 150)
                canvas.drawOval(70f, 48f, 80f, 53f, paint)
                paint.color = Color.argb(150, 255, 255, 255)
                canvas.drawOval(72f, 48f, 75f, 50f, paint)
            }
            species.contains("Axolote", true) -> {
                paint.style = Paint.Style.STROKE
                paint.strokeCap = Paint.Cap.ROUND
                paint.strokeWidth = 1.8f
                paint.color = Color.rgb(125, 75, 100)
                canvas.drawArc(66f, 95f, 84f, 105f, 15f, 150f, false, paint)
                paint.style = Paint.Style.FILL
                paint.color = Color.argb(150, 255, 255, 255)
                canvas.drawCircle(67f, 96f, 1.2f, paint)
                canvas.drawCircle(83f, 96f, 1.2f, paint)
            }
        }

        // Marca zodiacal luminosa en la frente
        paint.color = Color.rgb(255, 235, 145)
        val star = Path().apply {
            moveTo(75f, 48f); lineTo(79f, 56f); lineTo(88f, 57f); lineTo(81f, 63f)
            lineTo(83f, 72f); lineTo(75f, 67f); lineTo(67f, 72f); lineTo(69f, 63f)
            lineTo(62f, 57f); lineTo(71f, 56f); close()
        }
        canvas.drawPath(star, paint)

        // Marca secundaria propia para varias especies.
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1.7f
        paint.color = elementColor
        when {
            species.contains("Fénix", true) -> {
                canvas.drawArc(59f, 112f, 91f, 132f, 200f, 140f, false, paint)
                canvas.drawLine(75f, 113f, 75f, 128f, paint)
            }
            species.contains("Dragón", true) -> {
                canvas.drawLine(57f, 116f, 67f, 124f, paint); canvas.drawLine(67f, 124f, 75f, 116f, paint)
                canvas.drawLine(75f, 116f, 83f, 124f, paint); canvas.drawLine(83f, 124f, 93f, 116f, paint)
            }
            species.contains("Ciervo", true) -> canvas.drawCircle(75f, 116f, 6f, paint)
            species.contains("Búho", true) -> { canvas.drawCircle(58f, 52f, 4f, paint); canvas.drawCircle(92f, 52f, 4f, paint) }
            species.contains("Ballena", true) -> canvas.drawArc(62f, 110f, 88f, 128f, 10f, 160f, false, paint)
            else -> canvas.drawCircle(75f, 116f, 4f, paint)
        }
        paint.style = Paint.Style.FILL

        // La tercera etapa revela una identidad visual ligada a la personalidad elegida.
        drawEvolutionBranch(canvas, base, elementColor)

        // Accesorios sencillos dibujados, sin depender de glifos
        if (accessory == "Corona de estrellas" || stage >= 4) {
            paint.color = Color.rgb(255, 211, 92)
            val crown = Path().apply { moveTo(49f, 43f); lineTo(45f, 27f); lineTo(61f, 36f); lineTo(75f, 20f); lineTo(89f, 36f); lineTo(105f, 27f); lineTo(101f, 43f); close() }
            canvas.drawPath(crown, paint)
            paint.color = Color.WHITE; canvas.drawCircle(75f, 32f, 3f, paint)
        } else if (accessory == "Bufanda lunar") {
            paint.color = Color.rgb(135, 205, 255)
            canvas.drawRoundRect(47f, 105f, 103f, 115f, 5f, 5f, paint)
        }
        if (accessory == "Alas de aurora") {
            paint.color = Color.argb(190, 170, 235, 255)
            canvas.drawCircle(25f, 77f, 9f, paint); canvas.drawCircle(125f, 77f, 9f, paint)
        }
        // Partículas y chispas adicionales según rareza.
        if (rarity == "Rara" || rarity == "Épica" || rarity == "Legendaria" || rarity == "Celestial") {
            paint.color = Color.argb(210, 255, 255, 255)
            canvas.drawCircle(38f, 25f, 1.8f, paint)
            canvas.drawCircle(112f, 84f, 1.7f, paint)
            canvas.drawCircle(27f, 112f, 1.5f, paint)
            paint.color = rarityColor
            canvas.drawCircle(121f, 119f, 2.2f, paint)
            canvas.drawCircle(23f, 67f, 2.2f, paint)
        }
        // Motivos elementales flotantes: pequeñas siluetas alrededor de la mascota.
        paint.color = elementColor
        when (element.lowercase()) {
            "fuego" -> {
                val leftFlame = Path().apply {
                    moveTo(17f, 82f); cubicTo(7f, 70f, 22f, 66f, 18f, 57f)
                    cubicTo(32f, 69f, 29f, 77f, 17f, 82f); close()
                }
                val rightFlame = Path().apply {
                    moveTo(133f, 76f); cubicTo(123f, 64f, 138f, 60f, 134f, 51f)
                    cubicTo(148f, 63f, 145f, 71f, 133f, 76f); close()
                }
                canvas.drawPath(leftFlame, paint)
                canvas.drawPath(rightFlame, paint)
            }
            "agua" -> {
                canvas.drawCircle(18f, 82f, 3f, paint)
                canvas.drawCircle(132f, 73f, 2.5f, paint)
                canvas.drawCircle(20f, 56f, 1.8f, paint)
            }
            "tierra" -> {
                val leaf = Path().apply {
                    moveTo(16f, 82f); cubicTo(4f, 69f, 15f, 62f, 27f, 70f)
                    cubicTo(26f, 79f, 21f, 83f, 16f, 82f); close()
                }
                canvas.drawPath(leaf, paint)
                canvas.save()
                canvas.scale(-1f, 1f, 75f, 75f)
                canvas.drawPath(leaf, paint)
                canvas.restore()
            }
            "aire" -> {
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 1.8f
                canvas.drawArc(5f, 63f, 30f, 88f, 205f, 230f, false, paint)
                canvas.drawArc(120f, 48f, 145f, 73f, 25f, 230f, false, paint)
                paint.style = Paint.Style.FILL
            }
            else -> {
                val mote = Path().apply {
                    moveTo(18f, 57f); lineTo(21f, 64f); lineTo(28f, 67f)
                    lineTo(21f, 70f); lineTo(18f, 77f); lineTo(15f, 70f)
                    lineTo(8f, 67f); lineTo(15f, 64f); close()
                }
                canvas.drawPath(mote, paint)
                canvas.save()
                canvas.scale(-1f, 1f, 75f, 75f)
                canvas.drawPath(mote, paint)
                canvas.restore()
            }
        }
        paint.style = Paint.Style.FILL

        if (rarity == "Legendaria" || rarity == "Celestial") {
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 1.2f
            paint.color = Color.argb(150, Color.red(rarityColor), Color.green(rarityColor), Color.blue(rarityColor))
            canvas.drawCircle(75f, 76f, 59f, paint)
            canvas.drawCircle(75f, 76f, 64f, paint)
            paint.style = Paint.Style.FILL
        }
        if (rarity == "Celestial") {
            paint.color = Color.argb(225, 255, 250, 210)
            val celestialStar = Path().apply {
                moveTo(75f, 5f); lineTo(78f, 13f); lineTo(86f, 16f)
                lineTo(78f, 19f); lineTo(75f, 27f); lineTo(72f, 19f)
                lineTo(64f, 16f); lineTo(72f, 13f); close()
            }
            canvas.drawPath(celestialStar, paint)
        }

        if (aura.isNotBlank() || rarity == "Legendaria" || rarity == "Celestial") {
            paint.color = rarityColor
            canvas.drawCircle(75f, 10f, 3f, paint)
            canvas.drawCircle(18f, 93f, 2.5f, paint)
            canvas.drawCircle(132f, 52f, 2.5f, paint)
        }

        // Señales visuales de progreso: cada evolución gana un detalle propio.
        when (stage.coerceIn(1, 4)) {
            2 -> {
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 2f
                paint.color = Color.argb(175, 190, 225, 255)
                canvas.drawArc(48f, 108f, 102f, 132f, 15f, 150f, false, paint)
                paint.style = Paint.Style.FILL
                paint.color = Color.WHITE
                canvas.drawCircle(48f, 112f, 2f, paint)
                canvas.drawCircle(102f, 112f, 2f, paint)
            }
            3 -> {
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 2.2f
                paint.color = rarityColor
                canvas.drawArc(20f, 39f, 130f, 137f, 205f, 130f, false, paint)
                paint.style = Paint.Style.FILL
                canvas.drawCircle(24f, 88f, 3f, paint)
                canvas.drawCircle(126f, 88f, 3f, paint)
            }
            4 -> {
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 2.4f
                paint.color = Color.argb(205, Color.red(rarityColor), Color.green(rarityColor), Color.blue(rarityColor))
                canvas.drawOval(16f, 15f, 134f, 139f, paint)
                canvas.drawArc(27f, 7f, 123f, 143f, 205f, 130f, false, paint)
                paint.style = Paint.Style.FILL
                paint.color = Color.WHITE
                canvas.drawCircle(75f, 13f, 3f, paint)
                canvas.drawCircle(23f, 76f, 2.5f, paint)
                canvas.drawCircle(127f, 76f, 2.5f, paint)
            }
        }
        canvas.restore()
        canvas.restoreToCount(save)
    }

    /** Cambios anatómicos visibles para bebé, joven, adulto y legendario. */
    private fun drawEvolutionStage(canvas: Canvas, base: Int, rarityColor: Int) {
        val currentStage = stage.coerceIn(1, 4)
        paint.shader = null
        paint.style = Paint.Style.FILL
        paint.strokeCap = Paint.Cap.ROUND
        paint.strokeJoin = Paint.Join.ROUND

        when (currentStage) {
            1 -> {
                // Bebé: mechón suave y pequeñas motas de nacimiento.
                paint.color = lighten(base, 85)
                val tuft = Path().apply {
                    moveTo(66f, 48f); cubicTo(62f, 37f, 69f, 34f, 73f, 43f)
                    cubicTo(77f, 32f, 86f, 38f, 82f, 49f); close()
                }
                canvas.drawPath(tuft, paint)
                paint.color = Color.argb(175, 255, 245, 220)
                canvas.drawCircle(43f, 91f, 2f, paint)
                canvas.drawCircle(107f, 91f, 2f, paint)
            }
            2 -> {
                // Joven: pequeñas marcas de crecimiento en hombros y frente.
                paint.color = rarityColor
                canvas.drawCircle(39f, 103f, 3f, paint)
                canvas.drawCircle(111f, 103f, 3f, paint)
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 2f
                canvas.drawArc(59f, 37f, 91f, 57f, 195f, 150f, false, paint)
            }
            3 -> {
                // Adulto: placas y líneas de energía integradas al cuerpo.
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 2.3f
                paint.color = lighten(base, 75)
                canvas.drawArc(39f, 88f, 111f, 132f, 18f, 144f, false, paint)
                canvas.drawLine(48f, 111f, 55f, 117f, paint)
                canvas.drawLine(102f, 111f, 95f, 117f, paint)
                paint.style = Paint.Style.FILL
                paint.color = rarityColor
                canvas.drawCircle(75f, 43f, 3f, paint)
            }
            4 -> {
                // Legendario: el rasgo principal de cada especie se vuelve majestuoso.
                paint.color = rarityColor
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 3.2f
                when {
                    species.contains("Dragón", true) -> {
                        val horns = Path().apply {
                            moveTo(48f, 53f); cubicTo(27f, 37f, 31f, 14f, 20f, 10f)
                            moveTo(102f, 53f); cubicTo(123f, 37f, 119f, 14f, 130f, 10f)
                        }
                        canvas.drawPath(horns, paint)
                        canvas.drawCircle(20f, 10f, 3f, paint)
                        canvas.drawCircle(130f, 10f, 3f, paint)
                    }
                    species.contains("Ciervo", true) -> {
                        val antlers = Path().apply {
                            moveTo(55f, 48f); cubicTo(34f, 29f, 42f, 10f, 30f, 7f)
                            moveTo(43f, 24f); lineTo(25f, 19f)
                            moveTo(95f, 48f); cubicTo(116f, 29f, 108f, 10f, 120f, 7f)
                            moveTo(107f, 24f); lineTo(125f, 19f)
                        }
                        canvas.drawPath(antlers, paint)
                    }
                    species.contains("Unicornio", true) -> {
                        canvas.drawLine(75f, 48f, 75f, 3f, paint)
                        canvas.drawArc(22f, 31f, 128f, 117f, 205f, 130f, false, paint)
                        paint.strokeWidth = 2f
                        canvas.drawLine(67f, 15f, 83f, 10f, paint)
                        canvas.drawLine(69f, 27f, 81f, 22f, paint)
                    }
                    species.contains("Axolote", true) -> {
                        for (side in listOf(-1f, 1f)) {
                            val x = if (side < 0f) 39f else 111f
                            for (i in 0..2) {
                                val y = 64f + i * 8f
                                val gill = Path().apply {
                                    moveTo(x, y + 8f)
                                    cubicTo(x + side * 9f, y + 1f, x + side * 13f, y - 7f, x + side * 17f, y - 10f)
                                }
                                canvas.drawPath(gill, paint)
                            }
                        }
                        paint.style = Paint.Style.FILL
                        canvas.drawCircle(22f, 67f, 3f, paint)
                        canvas.drawCircle(128f, 67f, 3f, paint)
                    }
                    species.contains("Tortuga", true) -> {
                        canvas.drawOval(39f, 84f, 111f, 133f, paint)
                        canvas.drawLine(75f, 88f, 75f, 126f, paint)
                        canvas.drawLine(48f, 103f, 102f, 103f, paint)
                        paint.style = Paint.Style.FILL
                        canvas.drawCircle(75f, 104f, 4f, paint)
                    }
                    species.contains("Ballena", true) -> {
                        val spout = Path().apply {
                            moveTo(69f, 44f); cubicTo(53f, 24f, 62f, 10f, 57f, 4f)
                            moveTo(75f, 43f); cubicTo(75f, 21f, 88f, 16f, 87f, 4f)
                            moveTo(81f, 44f); cubicTo(99f, 27f, 102f, 16f, 105f, 9f)
                        }
                        canvas.drawPath(spout, paint)
                        paint.style = Paint.Style.FILL
                        canvas.drawCircle(57f, 4f, 3f, paint)
                        canvas.drawCircle(87f, 4f, 3f, paint)
                        canvas.drawCircle(105f, 9f, 2.5f, paint)
                    }
                    species.contains("Fénix", true) -> {
                        val crown = Path().apply {
                            moveTo(57f, 48f); cubicTo(43f, 25f, 51f, 8f, 66f, 35f)
                            cubicTo(69f, 9f, 84f, 7f, 84f, 37f)
                            cubicTo(98f, 14f, 108f, 30f, 93f, 51f)
                        }
                        canvas.drawPath(crown, paint)
                    }
                    species.contains("Grifo", true) || species.contains("Búho", true) -> {
                        val crest = Path().apply {
                            moveTo(58f, 49f); cubicTo(47f, 28f, 52f, 14f, 67f, 39f)
                            moveTo(75f, 44f); cubicTo(72f, 17f, 88f, 10f, 91f, 42f)
                            moveTo(92f, 49f); cubicTo(105f, 27f, 116f, 31f, 105f, 52f)
                        }
                        canvas.drawPath(crest, paint)
                    }
                    species.contains("Zorrito", true) || species.contains("Zorro", true) || species.contains("Gatito", true) || species.contains("Conejito", true) -> {
                        val earGlow = Path().apply {
                            moveTo(47f, 54f); lineTo(39f, 18f); lineTo(61f, 48f)
                            moveTo(89f, 48f); lineTo(111f, 18f); lineTo(103f, 54f)
                        }
                        canvas.drawPath(earGlow, paint)
                        canvas.drawCircle(39f, 18f, 3f, paint)
                        canvas.drawCircle(111f, 18f, 3f, paint)
                    }
                    else -> {
                        canvas.drawArc(29f, 22f, 121f, 137f, 205f, 130f, false, paint)
                        paint.style = Paint.Style.FILL
                        canvas.drawCircle(75f, 42f, 4f, paint)
                    }
                }
            }
        }
        paint.shader = null
        paint.style = Paint.Style.FILL
    }

    /** Insignias y rasgos propios de cada camino evolutivo. */
    private fun drawEvolutionBranch(canvas: Canvas, base: Int, elementColor: Int) {
        paint.style = Paint.Style.FILL
        paint.strokeCap = Paint.Cap.ROUND
        paint.strokeJoin = Paint.Join.ROUND
        when (branchId) {
            "guardian" -> {
                paint.color = Color.rgb(255, 135, 180)
                val heart = Path().apply {
                    moveTo(75f, 124f); cubicTo(54f, 110f, 59f, 99f, 69f, 103f)
                    cubicTo(73f, 104f, 75f, 108f, 75f, 108f)
                    cubicTo(84f, 97f, 99f, 104f, 91f, 115f); close()
                }
                canvas.drawPath(heart, paint)
                paint.color = Color.WHITE
                canvas.drawCircle(70f, 108f, 1.7f, paint)
            }
            "adventurer" -> {
                paint.color = Color.rgb(255, 205, 95)
                val compass = Path().apply {
                    moveTo(75f, 111f); lineTo(80f, 121f); lineTo(75f, 118f)
                    lineTo(70f, 121f); close()
                }
                canvas.drawPath(compass, paint)
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 1.8f
                canvas.drawArc(59f, 105f, 91f, 133f, 205f, 130f, false, paint)
            }
            "star_seeker" -> {
                paint.color = Color.rgb(165, 220, 255)
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 1.7f
                canvas.drawArc(35f, 26f, 115f, 126f, 205f, 235f, false, paint)
                paint.style = Paint.Style.FILL
                canvas.drawCircle(42f, 43f, 3f, paint)
                canvas.drawCircle(111f, 87f, 2.5f, paint)
                canvas.drawCircle(75f, 127f, 2f, paint)
            }
            "nurturer" -> {
                paint.color = Color.rgb(125, 215, 145)
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 2.5f
                val vine = Path().apply {
                    moveTo(39f, 111f); cubicTo(29f, 91f, 40f, 82f, 35f, 67f)
                    moveTo(111f, 111f); cubicTo(121f, 91f, 110f, 82f, 115f, 67f)
                }
                canvas.drawPath(vine, paint)
                paint.style = Paint.Style.FILL
                val leaf = Path().apply {
                    moveTo(35f, 82f); cubicTo(20f, 70f, 24f, 62f, 40f, 70f); close()
                    moveTo(115f, 82f); cubicTo(130f, 70f, 126f, 62f, 110f, 70f); close()
                }
                canvas.drawPath(leaf, paint)
            }
            "champion" -> {
                paint.color = Color.rgb(255, 195, 75)
                val crest = Path().apply {
                    moveTo(59f, 116f); lineTo(75f, 108f); lineTo(91f, 116f)
                    lineTo(87f, 129f); lineTo(75f, 135f); lineTo(63f, 129f); close()
                }
                canvas.drawPath(crest, paint)
                paint.color = Color.WHITE
                canvas.drawCircle(75f, 120f, 2.5f, paint)
            }
            "dreamkeeper" -> {
                paint.color = Color.rgb(175, 175, 255)
                canvas.drawCircle(112f, 45f, 9f, paint)
                paint.color = base
                canvas.drawCircle(116f, 41f, 8f, paint)
                paint.color = Color.rgb(225, 220, 255)
                canvas.drawCircle(39f, 119f, 2f, paint)
            }
            "flame" -> {
                paint.color = Color.rgb(255, 150, 65)
                val flame = Path().apply {
                    moveTo(75f, 132f); cubicTo(57f, 118f, 72f, 112f, 69f, 101f)
                    cubicTo(88f, 114f, 91f, 121f, 75f, 132f); close()
                }
                canvas.drawPath(flame, paint)
                paint.color = Color.rgb(255, 225, 130)
                canvas.drawCircle(75f, 122f, 3f, paint)
            }
            "tide" -> {
                paint.color = Color.rgb(105, 210, 255)
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 3f
                canvas.drawArc(18f, 77f, 39f, 109f, 245f, 210f, false, paint)
                canvas.drawArc(111f, 77f, 132f, 109f, 85f, 210f, false, paint)
                paint.style = Paint.Style.FILL
                canvas.drawCircle(30f, 115f, 2.5f, paint)
                canvas.drawCircle(120f, 115f, 2.5f, paint)
            }
            "grove" -> {
                paint.color = Color.rgb(125, 210, 125)
                val sprout = Path().apply {
                    moveTo(75f, 128f); lineTo(75f, 111f)
                    moveTo(75f, 119f); cubicTo(57f, 104f, 55f, 119f, 72f, 123f)
                    moveTo(75f, 116f); cubicTo(93f, 100f, 96f, 115f, 78f, 122f)
                }
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 3f
                canvas.drawPath(sprout, paint)
            }
            "breeze" -> {
                paint.color = Color.rgb(185, 230, 255)
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 2.4f
                canvas.drawArc(14f, 91f, 54f, 125f, 195f, 150f, false, paint)
                canvas.drawArc(96f, 91f, 136f, 125f, 195f, 150f, false, paint)
                canvas.drawLine(52f, 124f, 62f, 119f, paint)
                canvas.drawLine(98f, 119f, 108f, 124f, paint)
            }
            else -> {
                paint.color = elementColor
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 1.8f
                canvas.drawArc(27f, 18f, 123f, 139f, 210f, 120f, false, paint)
                paint.style = Paint.Style.FILL
                canvas.drawCircle(34f, 49f, 2.5f, paint)
                canvas.drawCircle(116f, 105f, 2.5f, paint)
            }
        }
        paint.style = Paint.Style.FILL
    }

    private fun creatureColor(): Int = when (colorName.lowercase()) {
        "dorado" -> Color.rgb(255, 190, 75)
        "coral" -> Color.rgb(242, 112, 117)
        "naranja estelar" -> Color.rgb(244, 135, 65)
        "azul galaxia" -> Color.rgb(65, 115, 205)
        "lavanda" -> Color.rgb(155, 125, 210)
        "turquesa" -> Color.rgb(55, 190, 180)
        "menta" -> Color.rgb(105, 205, 165)
        "verde esmeralda" -> Color.rgb(40, 145, 105)
        "rosa cuarzo" -> Color.rgb(225, 145, 185)
        "rosa aurora" -> Color.rgb(225, 115, 185)
        "celeste" -> Color.rgb(100, 180, 230)
        "violeta" -> Color.rgb(125, 85, 190)
        "plateado" -> Color.rgb(145, 160, 190)
        "arcoíris cósmico" -> Color.rgb(125, 105, 205)
        else -> Color.rgb(95, 85, 180)
    }

    private fun lighten(color: Int, amount: Int) = Color.rgb((Color.red(color) + amount).coerceAtMost(255), (Color.green(color) + amount).coerceAtMost(255), (Color.blue(color) + amount).coerceAtMost(255))
    private fun darken(color: Int) = Color.rgb((Color.red(color) * .55f).toInt(), (Color.green(color) * .55f).toInt(), (Color.blue(color) * .55f).toInt())
}
