package com.zodiacpet

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import android.view.View
import kotlin.math.min

/** Mascota vectorial nativa: dibujo ligero, sin imágenes externas ni dependencias. */
class ZodiacPetView(context: Context) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var species = "Gatito Astral"
    private var colorName = "Índigo"
    private var rarity = "Común"
    private var expression = "happy"
    private var accessory = ""
    private var aura = ""
    private var stage = 1
    private var hasCreature = false
    private var eyesClosed = false

    fun setCreatureData(creature: ZodiacCreature?, evolutionStage: Int, mood: String, roomAccessory: String, cosmetic: String) {
        hasCreature = creature != null
        creature?.let {
            species = it.species
            colorName = it.color
            rarity = it.rarity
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

        // Aura y órbita exterior
        paint.style = Paint.Style.FILL
        paint.shader = RadialGradient(75f, 76f, 72f, intArrayOf(Color.argb(105, 170, 125, 255), Color.argb(0, 80, 50, 160)), null, Shader.TileMode.CLAMP)
        canvas.drawCircle(75f, 76f, 72f, paint)
        paint.shader = null
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = if (rarity == "Celestial") 3.5f else 2.2f
        paint.color = rarityColor
        canvas.drawOval(12f, 22f, 138f, 128f, paint)
        canvas.drawCircle(18f, 47f, 3f, paint)
        canvas.drawCircle(128f, 103f, 3f, paint)

        // Detalles elementales que distinguen familias de criaturas.
        val elementColor = when {
            species.contains("Fénix", true) || species.contains("Dragón", true) -> Color.rgb(255, 165, 75)
            species.contains("Ballena", true) || species.contains("Lunar", true) -> Color.rgb(120, 220, 255)
            species.contains("Ciervo", true) || species.contains("Conejito", true) -> Color.rgb(145, 225, 165)
            species.contains("Búho", true) -> Color.rgb(205, 190, 255)
            else -> rarityColor
        }
        paint.style = Paint.Style.FILL
        paint.color = elementColor
        canvas.drawCircle(29f, 35f, 3f, paint)
        canvas.drawCircle(121f, 35f, 3f, paint)
        canvas.drawCircle(75f, 132f, 2.5f, paint)

        // Cola visible detrás del cuerpo
        paint.style = Paint.Style.STROKE
        paint.strokeCap = Paint.Cap.ROUND
        paint.strokeWidth = 13f
        paint.color = base
        val tail = Path().apply { moveTo(99f, 103f); cubicTo(139f, 112f, 132f, 69f, 111f, 78f) }
        canvas.drawPath(tail, paint)
        paint.strokeWidth = 3f
        paint.color = light
        canvas.drawPath(tail, paint)

        // Alas para criaturas aladas y evoluciones avanzadas
        if (species.contains("Fénix", true) || species.contains("Dragón", true) || stage >= 3) {
            paint.style = Paint.Style.FILL
            paint.color = lighten(base, 25)
            val wing = Path().apply { moveTo(47f, 80f); cubicTo(12f, 46f, 20f, 27f, 55f, 57f); close() }
            canvas.drawPath(wing, paint)
            val wing2 = Path().apply { moveTo(103f, 80f); cubicTo(138f, 46f, 130f, 27f, 95f, 57f); close() }
            canvas.drawPath(wing2, paint)
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 1.8f
            paint.color = Color.argb(210, 255, 245, 220)
            canvas.drawLine(39f, 65f, 51f, 69f, paint)
            canvas.drawLine(111f, 65f, 99f, 69f, paint)
            canvas.drawLine(34f, 54f, 48f, 62f, paint)
            canvas.drawLine(116f, 54f, 102f, 62f, paint)
            paint.style = Paint.Style.FILL
        }

        // Orejas según la especie
        paint.style = Paint.Style.FILL
        paint.color = base
        val ears = Path().apply {
            if (species.contains("Conejito", true) || species.contains("Gatito", true) || species.contains("Zorrito", true) || species.contains("Zorro", true)) {
                moveTo(45f, 57f); cubicTo(30f, 9f, 53f, 14f, 63f, 51f)
                moveTo(87f, 51f); cubicTo(97f, 14f, 120f, 9f, 105f, 57f)
            } else {
                moveTo(42f, 57f); lineTo(43f, 25f); lineTo(67f, 49f)
                moveTo(83f, 49f); lineTo(107f, 25f); lineTo(108f, 57f)
            }
            close()
        }
        canvas.drawPath(ears, paint)
        paint.color = lighten(base, 65)
        canvas.drawOval(46f, 34f, 56f, 53f, paint)
        canvas.drawOval(94f, 34f, 104f, 53f, paint)

        // Cuerpo y cabeza con volumen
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

        // Mejillas, ojos y expresión
        paint.color = Color.argb(105, 255, 125, 170)
        canvas.drawCircle(48f, 88f, 8f, paint)
        canvas.drawCircle(102f, 88f, 8f, paint)
        val sleepy = expression == "sleep" || expression == "tired" || eyesClosed
        paint.color = Color.rgb(35, 28, 65)
        if (sleepy) {
            paint.style = Paint.Style.STROKE; paint.strokeWidth = 3f
            canvas.drawArc(47f, 66f, 65f, 81f, 15f, 150f, false, paint)
            canvas.drawArc(85f, 66f, 103f, 81f, 15f, 150f, false, paint)
            paint.style = Paint.Style.FILL
        } else {
            canvas.drawOval(48f, 65f, 65f, 84f, paint)
            canvas.drawOval(85f, 65f, 102f, 84f, paint)
            paint.color = Color.WHITE
            canvas.drawCircle(54f, 69f, 4f, paint)
            canvas.drawCircle(91f, 69f, 4f, paint)
            paint.color = Color.argb(190, 150, 220, 255)
            canvas.drawCircle(58f, 79f, 2f, paint)
            canvas.drawCircle(95f, 79f, 2f, paint)
        }
        paint.color = Color.rgb(85, 45, 80)
        canvas.drawCircle(75f, 91f, 3f, paint)
        paint.style = Paint.Style.STROKE; paint.strokeWidth = 2f
        if (expression == "sad") canvas.drawArc(67f, 97f, 83f, 109f, 205f, 130f, false, paint)
        else if (expression == "excited") canvas.drawOval(69f, 97f, 81f, 108f, paint)
        else canvas.drawArc(67f, 94f, 83f, 108f, 20f, 140f, false, paint)
        paint.style = Paint.Style.FILL

        if (expression == "excited") {
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 2f
            paint.color = Color.rgb(255, 235, 145)
            canvas.drawArc(46f, 59f, 66f, 75f, 190f, 155f, false, paint)
            canvas.drawArc(84f, 59f, 104f, 75f, 195f, 155f, false, paint)
            paint.style = Paint.Style.FILL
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
        if (aura.isNotBlank() || rarity == "Legendaria" || rarity == "Celestial") {
            paint.color = rarityColor
            canvas.drawCircle(75f, 10f, 3f, paint)
            canvas.drawCircle(18f, 93f, 2.5f, paint)
            canvas.drawCircle(132f, 52f, 2.5f, paint)
        }
        canvas.restoreToCount(save)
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
