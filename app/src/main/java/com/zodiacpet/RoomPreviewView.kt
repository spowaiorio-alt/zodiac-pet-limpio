package com.zodiacpet

import android.content.Context
import android.animation.ValueAnimator
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.view.View
import android.view.MotionEvent
import android.view.animation.LinearInterpolator
import android.view.animation.AccelerateDecelerateInterpolator
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.cos

/**
 * Vista ilustrada y ligera del refugio. Solo representa la personalización ya guardada:
 * no crea monedas, compras ni modifica el progreso del jugador.
 */
class RoomPreviewView(context: Context) : View(context) {
    private val density = resources.displayMetrics.density
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var roomName = "Refugio estelar"
    private var decoration = "✨ Estrellas suaves"
    private var accessory = "Sin accesorio"
    private var planetName = "Luminara"
    private var planetSymbol = "🌟"
    private var dayPeriod = "Noche"
    private var companion: ZodiacCreature? = null
    private var companionName = ""
    private var companionLevel = 1
    private var companionBondLevel = 1
    private var companionMood = "happy"
    private var effectsReduced = false
    private var onCompanionTap: (() -> Unit)? = null
    private var onRoomObjectTap: ((String) -> Unit)? = null
    private var companionTouchArmed = false
    private var roomObjectTouchArmed: String? = null
    private var affectionProgress = -1f
    private var affectionAnimator: ValueAnimator? = null
    private var idleAnimator: ValueAnimator? = null
    private var roomActionAnimator: ValueAnimator? = null
    private var roomActionOffsetX = 0f
    private var roomActionOffsetY = 0f
    private var roomActionProgress = 0f
    private var roomActionKind = ""
    private var idlePhase = 0f

    fun setOnCompanionTapListener(listener: (() -> Unit)?) {
        onCompanionTap = listener
        isClickable = listener != null || onRoomObjectTap != null
    }

    fun setOnRoomObjectTapListener(listener: ((String) -> Unit)?) {
        onRoomObjectTap = listener
        isClickable = listener != null || onCompanionTap != null
    }

    fun animateRoomInteraction(objectId: String) {
        if (effectsReduced) return
        val targetX = when (objectId) {
            "bed" -> dp(86.7f)
            "crystal" -> dp(-10.2f)
            else -> 0f
        }
        val targetY = when (objectId) {
            "bed" -> dp(-5.1f)
            "crystal" -> dp(-28.3f)
            else -> 0f
        }
        roomActionAnimator?.cancel()
        roomActionKind = objectId
        roomActionProgress = 0f
        roomActionAnimator = ValueAnimator.ofFloat(0f, 1f, 0f).apply {
            duration = 1050L
            interpolator = AccelerateDecelerateInterpolator()
            addUpdateListener {
                val progress = it.animatedValue as Float
                roomActionOffsetX = targetX * progress
                roomActionOffsetY = targetY * progress
                roomActionProgress = progress
                invalidate()
            }
            start()
        }
    }

    private fun roomObjectAt(x: Float, y: Float, cw: Float, ch: Float): String? {
        val bedX = cw * .805f
        val bedY = ch * .765f
        val bedRadius = dp(22f)
        if ((x - bedX) * (x - bedX) + (y - bedY) * (y - bedY) <= bedRadius * bedRadius) {
            return "bed"
        }
        val crystalX = cw * .52f
        val crystalY = ch * .65f
        val crystalRadius = dp(17f)
        if ((x - crystalX) * (x - crystalX) + (y - crystalY) * (y - crystalY) <= crystalRadius * crystalRadius) {
            return "crystal"
        }
        return null
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val scale = min(width / (340f * density), height / (202f * density))
        if (scale <= 0f || companion == null) return false
        val sceneX = event.x / scale
        val sceneY = event.y / scale
        val cw = width / scale
        val ch = height / scale
        val centerX = cw * .55f
        val centerY = ch * .79f
        val dx = sceneX - centerX
        val dy = sceneY - centerY
        val hitRadius = dp(27f)
        val insidePet = dx * dx + dy * dy <= hitRadius * hitRadius
        val objectAtPoint = roomObjectAt(sceneX, sceneY, cw, ch)

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                roomObjectTouchArmed = if (!insidePet) objectAtPoint else null
                companionTouchArmed = insidePet && objectAtPoint == null
                return companionTouchArmed || roomObjectTouchArmed != null
            }
            MotionEvent.ACTION_UP -> {
                val shouldPet = companionTouchArmed && insidePet && objectAtPoint == null
                val shouldUseObject = roomObjectTouchArmed != null &&
                    roomObjectTouchArmed == objectAtPoint
                val selectedObject = roomObjectTouchArmed
                companionTouchArmed = false
                roomObjectTouchArmed = null
                if (shouldPet) {
                    performClick()
                    return true
                }
                if (shouldUseObject && selectedObject != null) {
                    onRoomObjectTap?.invoke(selectedObject)
                    return true
                }
                return false
            }
            MotionEvent.ACTION_MOVE -> {
                if (!insidePet) companionTouchArmed = false
                if (objectAtPoint != roomObjectTouchArmed) roomObjectTouchArmed = null
                return companionTouchArmed || roomObjectTouchArmed != null
            }
            MotionEvent.ACTION_CANCEL -> {
                companionTouchArmed = false
                roomObjectTouchArmed = null
                return false
            }
        }
        return companionTouchArmed || roomObjectTouchArmed != null
    }

    override fun performClick(): Boolean {
        super.performClick()
        playAffectionEffect()
        onCompanionTap?.invoke()
        return true
    }

    private fun playAffectionEffect() {
        if (effectsReduced) {
            affectionProgress = -1f
            invalidate()
            return
        }
        affectionAnimator?.cancel()
        affectionProgress = 0f
        affectionAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 680L
            addUpdateListener {
                affectionProgress = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        startIdleAnimationIfNeeded()
    }

    override fun onDetachedFromWindow() {
        idleAnimator?.cancel()
        idleAnimator = null
        roomActionAnimator?.cancel()
        roomActionAnimator = null
        roomActionOffsetX = 0f
        roomActionOffsetY = 0f
        roomActionProgress = 0f
        roomActionKind = ""
        affectionAnimator?.cancel()
        affectionAnimator = null
        affectionProgress = -1f
        super.onDetachedFromWindow()
    }

    private fun startIdleAnimationIfNeeded() {
        if (!isAttachedToWindow || companion == null || effectsReduced || idleAnimator != null) return
        idleAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 3600L
            repeatCount = ValueAnimator.INFINITE
            interpolator = LinearInterpolator()
            addUpdateListener {
                idlePhase = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    private fun dp(value: Float) = value * density

    fun updateRoom(
        room: RoomState,
        planet: String,
        symbol: String,
        period: String,
        creature: ZodiacCreature?,
        petName: String,
        stats: PetStats,
        reducedEffects: Boolean = false,
        personalityId: String = "affectionate",
        bondLevel: Int = 1
    ) {
        effectsReduced = reducedEffects
        roomName = room.roomName
        decoration = room.decoration
        accessory = room.accessory
        planetName = planet
        planetSymbol = symbol
        dayPeriod = period
        companion = creature
        companionName = petName
        if (creature == null || effectsReduced) {
            idleAnimator?.cancel()
            idleAnimator = null
            idlePhase = 0f
        } else {
            startIdleAnimationIfNeeded()
        }
        if (effectsReduced) {
            roomActionAnimator?.cancel()
            roomActionAnimator = null
            roomActionOffsetX = 0f
            roomActionOffsetY = 0f
            roomActionProgress = 0f
            roomActionKind = ""
            affectionAnimator?.cancel()
            affectionAnimator = null
            affectionProgress = -1f
        }
        companionLevel = stats.level
        companionBondLevel = bondLevel.coerceIn(1, 10)
        companionMood = when {
            dayPeriod == "Noche" || stats.energy < 20 -> "tired"
            stats.hunger < 25 || stats.affection < 25 -> "sad"
            stats.happiness < 25 -> "sad"
            stats.happiness >= 45 -> when (personalityId) {
                "playful" -> "excited"
                "curious" -> "curious"
                "mysterious" -> "mystic"
                "calm" -> "content"
                else -> "happy"
            }
            else -> "happy"
        }
        invalidate()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val width = MeasureSpec.getSize(widthMeasureSpec)
        setMeasuredDimension(width, dp(202f).toInt())
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return
        val scale = min(w / (340f * density), h / (202f * density))
        canvas.save()
        canvas.scale(scale, scale)
        val cw = w / scale
        val ch = h / scale

        val cosmic = decoration.contains("cósmico", true) || decoration.contains("observatorio", true)
        val garden = decoration.contains("jardín", true)
        val palace = decoration.contains("palacio", true)
        val top = when {
            cosmic -> Color.rgb(22, 30, 78)
            garden -> Color.rgb(24, 67, 68)
            palace -> Color.rgb(65, 43, 91)
            else -> Color.rgb(37, 31, 76)
        }
        val bottom = when {
            cosmic -> Color.rgb(62, 42, 112)
            garden -> Color.rgb(39, 91, 76)
            palace -> Color.rgb(111, 70, 128)
            else -> Color.rgb(78, 51, 116)
        }

        paint.shader = LinearGradient(0f, 0f, 0f, ch, top, bottom, Shader.TileMode.CLAMP)
        canvas.drawRoundRect(RectF(0f, 0f, cw, ch), dp(18f), dp(18f), paint)
        paint.shader = null

        // Suelo con perspectiva suave.
        paint.color = Color.argb(95, 10, 8, 35)
        val floor = Path().apply {
            moveTo(0f, ch * .69f); lineTo(cw, ch * .69f)
            lineTo(cw, ch); lineTo(0f, ch); close()
        }
        canvas.drawPath(floor, paint)

        // Ventana panorámica y cielo del planeta activo.
        val window = RectF(cw * .36f, dp(22f), cw * .76f, ch * .66f)
        paint.color = Color.argb(210, 13, 15, 49)
        canvas.drawRoundRect(window, dp(14f), dp(14f), paint)
        val planetSky = when {
            planetName.contains("Nereida", true) -> Color.rgb(64, 174, 222)
            planetName.contains("Silvara", true) -> Color.rgb(87, 190, 137)
            planetName.contains("Ignis", true) -> Color.rgb(239, 119, 91)
            planetName.contains("Nebular", true) -> Color.rgb(166, 121, 244)
            else -> Color.rgb(255, 204, 133)
        }
        val skyColor = when (dayPeriod) {
            "Amanecer" -> Color.rgb(255, 151, 170)
            "Día" -> planetSky
            "Atardecer" -> Color.rgb(244, 133, 111)
            else -> Color.rgb(76, 83, 157)
        }
        paint.shader = LinearGradient(window.left, window.top, window.right, window.bottom,
            Color.rgb(24, 35, 83), skyColor, Shader.TileMode.CLAMP)
        canvas.drawRoundRect(RectF(window.left + dp(4f), window.top + dp(4f),
            window.right - dp(4f), window.bottom - dp(4f)), dp(11f), dp(11f), paint)
        paint.shader = null
        drawPlanetLandscape(canvas, window)

        // La luz del planeta se proyecta suavemente sobre el suelo del refugio.
        val floorLight = Path().apply {
            moveTo(window.left + dp(13f), window.bottom - dp(3f))
            lineTo(window.right - dp(13f), window.bottom - dp(3f))
            lineTo(cw * .84f, ch * .94f)
            lineTo(cw * .22f, ch * .94f)
            close()
        }
        paint.shader = LinearGradient(
            window.centerX(), window.bottom, window.centerX(), ch,
            Color.argb(48, Color.red(skyColor), Color.green(skyColor), Color.blue(skyColor)),
            Color.argb(0, Color.red(skyColor), Color.green(skyColor), Color.blue(skyColor)),
            Shader.TileMode.CLAMP
        )
        canvas.drawPath(floorLight, paint)
        paint.shader = null
        paint.color = Color.argb(170, 226, 224, 255)
        canvas.drawLine(window.centerX(), window.top, window.centerX(), window.bottom, paint)
        canvas.drawLine(window.left, window.centerY(), window.right, window.centerY(), paint)
        if (dayPeriod == "Noche") {
            paint.color = Color.rgb(238, 239, 255)
            canvas.drawCircle(window.centerX() + dp(24f), window.centerY() - dp(8f), dp(10f), paint)
            paint.color = Color.rgb(90, 94, 157)
            canvas.drawCircle(window.centerX() + dp(29f), window.centerY() - dp(12f), dp(9f), paint)
        } else {
            paint.color = skyColor
            canvas.drawCircle(window.centerX() + dp(24f), window.centerY() - dp(8f), dp(13f), paint)
        }
        paint.color = Color.argb(if (dayPeriod == "Noche") 225 else 95, 255, 255, 255)
        val starPoints = arrayOf(
            window.left + dp(18f) to window.top + dp(20f),
            window.left + dp(48f) to window.top + dp(42f),
            window.left + dp(83f) to window.top + dp(18f),
            window.left + dp(118f) to window.top + dp(55f)
        )
        starPoints.forEach { (x, y) -> canvas.drawCircle(x, y, dp(1.8f), paint) }
        if (dayPeriod == "Noche") {
            val nightStars = arrayOf(
                window.left + dp(28f) to window.top + dp(66f),
                window.left + dp(65f) to window.top + dp(78f),
                window.left + dp(104f) to window.top + dp(34f),
                window.left + dp(136f) to window.top + dp(72f),
                window.left + dp(145f) to window.top + dp(27f)
            )
            nightStars.forEach { (x, y) ->
                canvas.drawCircle(x, y, dp(1.5f), paint)
                canvas.drawLine(x - dp(3f), y, x + dp(3f), y, paint)
                canvas.drawLine(x, y - dp(3f), x, y + dp(3f), paint)
            }
        }

        // Estantería lateral.
        paint.color = Color.rgb(49, 35, 77)
        canvas.drawRoundRect(RectF(dp(15f), dp(65f), dp(82f), dp(153f)), dp(7f), dp(7f), paint)
        paint.color = Color.rgb(178, 137, 103)
        canvas.drawRect(dp(20f), dp(93f), dp(77f), dp(97f), paint)
        canvas.drawRect(dp(20f), dp(124f), dp(77f), dp(128f), paint)
        val bookColors = intArrayOf(Color.rgb(255, 177, 111), Color.rgb(122, 191, 231), Color.rgb(185, 144, 238))
        bookColors.forEachIndexed { index, color ->
            paint.color = color
            val x = dp(25f + index * 14f)
            canvas.drawRoundRect(RectF(x, dp(72f), x + dp(9f), dp(91f)), dp(2f), dp(2f), paint)
        }
        paint.color = Color.rgb(123, 207, 164)
        canvas.drawOval(RectF(dp(28f), dp(101f), dp(67f), dp(121f)), paint)
        paint.color = Color.rgb(69, 157, 113)
        canvas.drawRect(dp(45f), dp(111f), dp(49f), dp(143f), paint)

        // Elementos arquitectónicos propios de cada estilo de habitación.
        when {
            garden -> {
                // Maceta con flores luminosas junto a la ventana.
                paint.color = Color.rgb(115, 75, 59)
                canvas.drawRoundRect(RectF(dp(91f), dp(135f), dp(119f), dp(158f)), dp(5f), dp(5f), paint)
                paint.color = Color.rgb(83, 194, 132)
                canvas.drawLine(dp(105f), dp(139f), dp(105f), dp(112f), paint)
                canvas.drawLine(dp(105f), dp(128f), dp(94f), dp(116f), paint)
                canvas.drawLine(dp(105f), dp(126f), dp(116f), dp(113f), paint)
                paint.color = Color.rgb(255, 183, 219)
                canvas.drawCircle(dp(105f), dp(108f), dp(7f), paint)
                paint.color = Color.rgb(255, 225, 150)
                canvas.drawCircle(dp(105f), dp(108f), dp(2.5f), paint)
            }
            palace -> {
                // Columnas y capiteles de cristal para el palacio.
                paint.color = Color.rgb(206, 176, 239)
                canvas.drawRoundRect(RectF(dp(91f), dp(35f), dp(101f), dp(150f)), dp(4f), dp(4f), paint)
                canvas.drawRoundRect(RectF(dp(88f), dp(34f), dp(104f), dp(42f)), dp(3f), dp(3f), paint)
                canvas.drawRoundRect(RectF(dp(262f), dp(35f), dp(272f), dp(150f)), dp(4f), dp(4f), paint)
                canvas.drawRoundRect(RectF(dp(259f), dp(34f), dp(275f), dp(42f)), dp(3f), dp(3f), paint)
                paint.color = Color.argb(130, 255, 255, 255)
                canvas.drawLine(dp(96f), dp(48f), dp(96f), dp(137f), paint)
                canvas.drawLine(dp(267f), dp(48f), dp(267f), dp(137f), paint)
            }
            cosmic -> {
                // Pequeño telescopio junto al ventanal del observatorio.
                paint.color = Color.rgb(213, 184, 255)
                paint.strokeWidth = dp(5f)
                canvas.drawLine(dp(288f), dp(107f), dp(303f), dp(72f), paint)
                paint.strokeWidth = dp(2f)
                canvas.drawLine(dp(303f), dp(72f), dp(315f), dp(112f), paint)
                canvas.drawLine(dp(303f), dp(72f), dp(282f), dp(112f), paint)
                paint.strokeWidth = dp(1f)
                paint.color = Color.rgb(117, 205, 255)
                canvas.drawRoundRect(RectF(dp(281f), dp(55f), dp(312f), dp(69f)), dp(6f), dp(6f), paint)
                paint.color = Color.rgb(255, 220, 153)
                canvas.drawCircle(dp(310f), dp(62f), dp(5f), paint)
            }
        }

        // Alfombra central.
        paint.color = Color.argb(175, 118, 76, 177)
        canvas.drawOval(RectF(cw * .28f, ch * .72f, cw * .79f, ch * .98f), paint)
        paint.color = Color.argb(180, 225, 190, 255)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = dp(1.4f)
        canvas.drawOval(RectF(cw * .34f, ch * .76f, cw * .73f, ch * .94f), paint)
        paint.style = Paint.Style.FILL

        // Cama/refugio con cojín luminoso.
        val bed = RectF(cw * .67f, ch * .62f, cw * .94f, ch * .91f)
        paint.color = Color.rgb(45, 37, 82)
        canvas.drawRoundRect(bed, dp(12f), dp(12f), paint)
        paint.color = Color.rgb(130, 100, 188)
        canvas.drawRoundRect(RectF(bed.left + dp(5f), bed.top + dp(7f),
            bed.right - dp(5f), bed.bottom - dp(5f)), dp(9f), dp(9f), paint)
        paint.color = Color.rgb(245, 220, 255)
        canvas.drawRoundRect(RectF(bed.left + dp(10f), bed.top + dp(10f),
            bed.right - dp(10f), bed.top + dp(27f)), dp(7f), dp(7f), paint)
        paint.color = Color.argb((75 + 45 * kotlin.math.abs(sin(idlePhase * Math.PI * 2.0))).toInt(), 190, 160, 255)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = dp(1.2f)
        canvas.drawRoundRect(RectF(bed.left - dp(2f), bed.top - dp(2f), bed.right + dp(2f), bed.bottom + dp(2f)), dp(13f), dp(13f), paint)
        paint.style = Paint.Style.FILL

        // Cristal decorativo central.
        val crystal = Path().apply {
            moveTo(cw * .52f, ch * .57f)
            lineTo(cw * .56f, ch * .66f)
            lineTo(cw * .52f, ch * .73f)
            lineTo(cw * .48f, ch * .66f)
            close()
        }
        paint.color = Color.rgb(133, 222, 255)
        canvas.drawPath(crystal, paint)
        paint.color = Color.argb(130, 255, 255, 255)
        canvas.drawLine(cw * .52f, ch * .59f, cw * .52f, ch * .70f, paint)
        paint.color = Color.argb((105 + 75 * kotlin.math.abs(sin(idlePhase * Math.PI * 2.0))).toInt(), 135, 222, 255)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = dp(1.1f)
        canvas.drawCircle(cw * .52f, ch * .65f, dp(16f), paint)
        paint.style = Paint.Style.FILL

        // La criatura activa descansa en su alfombra, dentro de su propio hogar.
        companion?.let { drawCompanion(canvas, cw, ch, it) }
        if (affectionProgress >= 0f && companion != null) {
            drawAffectionEffect(canvas, cw, ch)
        }

        // Nombre del refugio y mundo actual.
        paint.typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
        paint.textSize = dp(12f)
        paint.color = Color.rgb(255, 232, 190)
        canvas.drawText(roomName.uppercase(), dp(14f), ch - dp(12f), paint)
        paint.textSize = dp(10f)
        paint.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        paint.color = Color.rgb(226, 218, 255)
        canvas.drawText("$planetSymbol $planetName", cw - dp(112f), dp(17f), paint)

        if (accessory != "Sin accesorio") {
            paint.textSize = dp(9f)
            paint.color = Color.rgb(255, 222, 145)
            canvas.drawText("✦ $accessory", cw - dp(125f), ch - dp(12f), paint)
        }

        // Marco fino para darle acabado de tarjeta de juego.
        paint.color = Color.argb(170, 176, 145, 237)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = dp(1f)
        canvas.drawRoundRect(RectF(.5f, .5f, cw - .5f, ch - .5f), dp(18f), dp(18f), paint)
        paint.style = Paint.Style.FILL
        canvas.restore()
    }


    private fun drawPlanetLandscape(canvas: Canvas, window: RectF) {
        val left = window.left + dp(4f)
        val right = window.right - dp(4f)
        val bottom = window.bottom - dp(4f)
        canvas.save()
        canvas.clipRect(left, window.top + dp(4f), right, bottom)

        when {
            planetName.contains("Nereida", true) -> {
                paint.color = Color.argb(185, 23, 92, 145)
                val ocean = Path().apply {
                    moveTo(left, bottom - dp(24f))
                    cubicTo(left + dp(42f), bottom - dp(39f), left + dp(82f), bottom - dp(12f), right, bottom - dp(29f))
                    lineTo(right, bottom); lineTo(left, bottom); close()
                }
                canvas.drawPath(ocean, paint)
                paint.color = Color.argb(190, 165, 238, 255)
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = dp(1.8f)
                for (i in 0..2) {
                    val y = bottom - dp(13f + i * 9f)
                    val wave = Path().apply {
                        moveTo(left + dp(i * 13f), y)
                        cubicTo(left + dp(38f), y - dp(7f), left + dp(75f), y + dp(7f), right, y - dp(2f))
                    }
                    canvas.drawPath(wave, paint)
                }
                paint.style = Paint.Style.FILL
            }
            planetName.contains("Silvara", true) -> {
                paint.color = Color.argb(205, 27, 104, 77)
                val hills = Path().apply {
                    moveTo(left, bottom - dp(17f))
                    lineTo(left + dp(38f), bottom - dp(48f))
                    lineTo(left + dp(68f), bottom - dp(18f))
                    lineTo(left + dp(108f), bottom - dp(42f))
                    lineTo(right, bottom - dp(20f))
                    lineTo(right, bottom); lineTo(left, bottom); close()
                }
                canvas.drawPath(hills, paint)
                paint.color = Color.argb(220, 115, 222, 153)
                for (i in 0..2) {
                    val x = left + dp(22f + i * 56f)
                    val tree = Path().apply {
                        moveTo(x, bottom - dp(12f))
                        lineTo(x - dp(9f), bottom - dp(29f))
                        lineTo(x - dp(3f), bottom - dp(29f))
                        lineTo(x - dp(7f), bottom - dp(41f))
                        lineTo(x + dp(7f), bottom - dp(41f))
                        lineTo(x + dp(3f), bottom - dp(29f))
                        lineTo(x + dp(9f), bottom - dp(29f))
                        close()
                    }
                    canvas.drawPath(tree, paint)
                }
            }
            planetName.contains("Ignis", true) -> {
                paint.color = Color.argb(220, 87, 39, 59)
                val volcano = Path().apply {
                    moveTo(left, bottom - dp(8f))
                    lineTo(left + dp(55f), bottom - dp(55f))
                    lineTo(left + dp(76f), bottom - dp(38f))
                    lineTo(right, bottom - dp(5f))
                    lineTo(right, bottom); lineTo(left, bottom); close()
                }
                canvas.drawPath(volcano, paint)
                paint.color = Color.rgb(255, 164, 83)
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = dp(2f)
                val lava = Path().apply {
                    moveTo(left + dp(55f), bottom - dp(54f))
                    cubicTo(left + dp(60f), bottom - dp(39f), left + dp(66f), bottom - dp(33f), left + dp(70f), bottom - dp(19f))
                }
                canvas.drawPath(lava, paint)
                paint.style = Paint.Style.FILL
                paint.color = Color.rgb(255, 213, 130)
                canvas.drawCircle(left + dp(55f), bottom - dp(58f), dp(2f), paint)
                canvas.drawCircle(left + dp(75f), bottom - dp(67f), dp(1.5f), paint)
            }
            planetName.contains("Nebular", true) -> {
                paint.color = Color.argb(185, 91, 65, 145)
                val island = Path().apply {
                    moveTo(left + dp(9f), bottom - dp(25f))
                    lineTo(left + dp(36f), bottom - dp(43f))
                    lineTo(left + dp(66f), bottom - dp(25f))
                    lineTo(left + dp(55f), bottom - dp(17f))
                    lineTo(left + dp(22f), bottom - dp(17f))
                    close()
                }
                canvas.drawPath(island, paint)
                paint.color = Color.argb(210, 197, 168, 255)
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = dp(1.5f)
                canvas.drawArc(left + dp(72f), bottom - dp(73f), left + dp(132f), bottom - dp(22f), 190f, 160f, false, paint)
                paint.style = Paint.Style.FILL
                paint.color = Color.rgb(197, 168, 255)
                canvas.drawCircle(left + dp(102f), bottom - dp(48f), dp(10f), paint)
            }
            else -> {
                paint.color = Color.argb(190, 107, 81, 130)
                val hills = Path().apply {
                    moveTo(left, bottom - dp(17f))
                    cubicTo(left + dp(38f), bottom - dp(48f), left + dp(78f), bottom - dp(8f), right, bottom - dp(30f))
                    lineTo(right, bottom); lineTo(left, bottom); close()
                }
                canvas.drawPath(hills, paint)
                paint.color = Color.argb(200, 255, 215, 145)
                canvas.drawCircle(left + dp(28f), bottom - dp(34f), dp(2f), paint)
                canvas.drawCircle(left + dp(111f), bottom - dp(48f), dp(2f), paint)
            }
        }
        canvas.restore()
    }

    private fun drawCompanion(canvas: Canvas, cw: Float, ch: Float, creature: ZodiacCreature) {
        val cx = cw * .55f + roomActionOffsetX
        val cy = ch * .79f + roomActionOffsetY
        val idleFrequency = when (companionMood) {
            "excited" -> 1.55
            "curious" -> 1.3
            "mystic" -> 0.82
            "content" -> 0.68
            else -> 1.0
        }
        val breathing = sin(idlePhase * Math.PI * 2.0 * idleFrequency).toFloat()
        val earMotion = when (companionMood) {
            "excited" -> 2.7f
            "curious" -> 2.2f
            "content" -> 0.8f
            else -> 1.8f
        }
        val earTwitch = sin(idlePhase * Math.PI * 4.0 * idleFrequency).toFloat() * dp(earMotion)
        val bobAmount = when (companionMood) {
            "excited" -> 3.3f
            "content" -> 1.1f
            "mystic" -> 1.5f
            else -> 2.1f
        }
        val bob = breathing * dp(bobAmount)
        val wingLift = breathing * dp(if (companionMood == "excited") 3.4f else 2.6f)
        val radius = dp(18f + (companionLevel - 1) * 1.2f)
        canvas.save()
        canvas.translate(0f, bob)
        val affectionBounce = if (affectionProgress in 0f..1f)
            sin(affectionProgress * Math.PI).toFloat() * .075f else 0f
        val breathScale = 1f + breathing * .018f + affectionBounce
        canvas.scale(breathScale, breathScale, cx, cy)
        val base = when (creature.color.lowercase()) {
            "dorado" -> Color.rgb(255, 190, 75)
            "coral" -> Color.rgb(242, 112, 117)
            "naranja estelar" -> Color.rgb(244, 135, 65)
            "azul galaxia" -> Color.rgb(65, 115, 205)
            "lavanda" -> Color.rgb(155, 125, 210)
            "turquesa" -> Color.rgb(55, 190, 180)
            "menta" -> Color.rgb(105, 205, 165)
            "verde esmeralda" -> Color.rgb(40, 145, 105)
            "rosa cuarzo", "rosa aurora" -> Color.rgb(225, 135, 185)
            "celeste" -> Color.rgb(100, 180, 230)
            "violeta", "índigo" -> Color.rgb(125, 85, 190)
            "plateado" -> Color.rgb(145, 160, 190)
            "arcoíris cósmico" -> Color.rgb(155, 115, 215)
            else -> Color.rgb(125, 105, 205)
        }
        val glow = when (creature.rarity) {
            "Celestial" -> Color.rgb(255, 244, 160)
            "Legendaria" -> Color.rgb(255, 204, 92)
            "Épica" -> Color.rgb(218, 157, 255)
            "Rara" -> Color.rgb(118, 216, 255)
            else -> Color.rgb(214, 204, 255)
        }

        paint.color = Color.argb(45, 10, 8, 30)
        canvas.drawOval(RectF(cx - radius * 1.3f, cy + radius * .72f,
            cx + radius * 1.3f, cy + radius * 1.15f), paint)
        paint.color = Color.argb(75, Color.red(glow), Color.green(glow), Color.blue(glow))
        canvas.drawCircle(cx, cy, radius * 1.65f, paint)

        // Cola y rasgos reconocibles de cada familia de criaturas.
        paint.color = base
        when {
            creature.species.contains("Fénix", true) ||
                creature.species.contains("Dragón", true) ||
                creature.species.contains("Grifo", true) ||
                creature.species.contains("Búho", true) -> {
                val wings = Path().apply {
                    moveTo(cx - radius * .55f, cy + radius * .05f)
                    cubicTo(cx - radius * 2.1f, cy - radius * 1.5f - wingLift, cx - radius * 2.0f, cy + radius * .7f - wingLift * .25f, cx - radius * .65f, cy + radius * .65f)
                    moveTo(cx + radius * .55f, cy + radius * .05f)
                    cubicTo(cx + radius * 2.1f, cy - radius * 1.5f - wingLift, cx + radius * 2.0f, cy + radius * .7f - wingLift * .25f, cx + radius * .65f, cy + radius * .65f)
                }
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = dp(4f)
                canvas.drawPath(wings, paint)
                paint.style = Paint.Style.FILL
            }
            creature.species.contains("Conejo", true) || creature.species.contains("Zorro", true) ||
                creature.species.contains("Gato", true) -> {
                val ears = Path().apply {
                    moveTo(cx - radius * .55f, cy - radius * .45f)
                    lineTo(cx - radius * .9f, cy - radius * 1.65f - earTwitch)
                    lineTo(cx - radius * .08f, cy - radius * .75f)
                    close()
                    moveTo(cx + radius * .55f, cy - radius * .45f)
                    lineTo(cx + radius * .9f, cy - radius * 1.65f + earTwitch)
                    lineTo(cx + radius * .08f, cy - radius * .75f)
                    close()
                }
                canvas.drawPath(ears, paint)
            }
        }
        if (creature.species.contains("Ballena", true) || creature.species.contains("Axolote", true)) {
            paint.color = Color.argb(220, 130, 225, 255)
            canvas.drawOval(RectF(cx - radius * 1.45f, cy - radius * .15f,
                cx - radius * .8f, cy + radius * .7f), paint)
            canvas.drawOval(RectF(cx + radius * .8f, cy - radius * .15f,
                cx + radius * 1.45f, cy + radius * .7f), paint)
        }

        // Rasgos propios de especies que no comparten alas ni orejas largas.
        paint.color = base
        when {
            creature.species.contains("Dragón", true) || creature.species.contains("Zorro", true) ||
                creature.species.contains("Gato", true) || creature.species.contains("Ciervo", true) -> {
                val tail = Path().apply {
                    moveTo(cx + radius * .72f, cy + radius * .42f)
                    cubicTo(cx + radius * 1.45f, cy + radius * .9f + breathing * dp(3f),
                        cx + radius * 1.55f, cy - radius * .15f + breathing * dp(2f),
                        cx + radius * 1.9f, cy + radius * .1f)
                }
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = dp(5f)
                canvas.drawPath(tail, paint)
                paint.style = Paint.Style.FILL
                canvas.drawCircle(cx + radius * 1.9f, cy + radius * .1f, dp(3f), paint)
            }
            creature.species.contains("Ballena", true) -> {
                val fin = Path().apply {
                    moveTo(cx + radius * .55f, cy + radius * .25f)
                    lineTo(cx + radius * 1.35f, cy - radius * .35f)
                    lineTo(cx + radius * 1.18f, cy + radius * .55f)
                    close()
                }
                canvas.drawPath(fin, paint)
            }
            creature.species.contains("Tortuga", true) -> {
                paint.color = Color.rgb(76, 123, 93)
                canvas.drawOval(RectF(cx - radius * .82f, cy - radius * .12f,
                    cx + radius * .82f, cy + radius * .72f), paint)
                paint.color = Color.rgb(166, 194, 126)
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = dp(1.2f)
                canvas.drawArc(cx - radius * .72f, cy - radius * .02f,
                    cx + radius * .72f, cy + radius * .62f, 180f, 180f, false, paint)
                paint.style = Paint.Style.FILL
            }
        }

        paint.color = base
        canvas.drawOval(RectF(cx - radius, cy - radius * .75f,
            cx + radius, cy + radius), paint)
        // Sombra inferior y contorno suave para dar volumen sin crear shaders por fotograma.
        paint.color = Color.argb(48, 24, 18, 52)
        canvas.drawArc(RectF(cx - radius * .96f, cy - radius * .72f,
            cx + radius * .96f, cy + radius), 0f, 180f, true, paint)
        paint.color = Color.argb(105,
            (Color.red(base) * .38f).toInt(),
            (Color.green(base) * .38f).toInt(),
            (Color.blue(base) * .38f).toInt())
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = dp(.9f)
        canvas.drawOval(RectF(cx - radius, cy - radius * .75f,
            cx + radius, cy + radius), paint)
        paint.style = Paint.Style.FILL
        paint.color = Color.argb(105, 255, 255, 255)
        canvas.drawOval(RectF(cx - radius * .55f, cy - radius * .58f,
            cx + radius * .45f, cy - radius * .12f), paint)

        // Cuernos, astas y branquias identifican a las criaturas zodiacales.
        paint.color = Color.rgb(255, 224, 171)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = dp(2.3f)
        when {
            creature.species.contains("Unicornio", true) -> {
                val horn = Path().apply {
                    moveTo(cx, cy - radius * .65f)
                    lineTo(cx + radius * .18f, cy - radius * 1.75f)
                    lineTo(cx + radius * .38f, cy - radius * .62f)
                }
                canvas.drawPath(horn, paint)
            }
            creature.species.contains("Dragón", true) -> {
                canvas.drawLine(cx - radius * .48f, cy - radius * .48f,
                    cx - radius * .92f, cy - radius * 1.15f, paint)
                canvas.drawLine(cx + radius * .48f, cy - radius * .48f,
                    cx + radius * .92f, cy - radius * 1.15f, paint)
            }
            creature.species.contains("Ciervo", true) -> {
                canvas.drawLine(cx - radius * .35f, cy - radius * .55f,
                    cx - radius * .65f, cy - radius * 1.25f, paint)
                canvas.drawLine(cx - radius * .65f, cy - radius * .92f,
                    cx - radius * 1.05f, cy - radius * 1.02f, paint)
                canvas.drawLine(cx + radius * .35f, cy - radius * .55f,
                    cx + radius * .65f, cy - radius * 1.25f, paint)
                canvas.drawLine(cx + radius * .65f, cy - radius * .92f,
                    cx + radius * 1.05f, cy - radius * 1.02f, paint)
            }
        }
        paint.style = Paint.Style.FILL
        if (creature.species.contains("Axolote", true)) {
            paint.color = Color.rgb(255, 158, 194)
            val gillPulse = sin(idlePhase * Math.PI * 2.0).toFloat()
            for (side in listOf(-1f, 1f)) {
                for (i in 0..2) {
                    val spread = 1.05f + i * .12f + gillPulse * .035f
                    val lift = gillPulse * dp(1.2f)
                    canvas.drawCircle(cx + side * radius * spread,
                        cy - radius * .18f + i * radius * .18f - lift, dp(2f), paint)
                }
            }
        }
        if (creature.species.contains("Ballena", true)) {
            val bubblePhase = (idlePhase * 3f) % 1f
            paint.color = Color.argb((190f * (1f - bubblePhase)).toInt(), 175, 235, 255)
            for (i in 0..2) {
                val rise = (bubblePhase + i * .28f) % 1f
                canvas.drawCircle(cx - radius * .12f + i * dp(3f),
                    cy - radius * (1.1f + rise * .85f), dp(1.2f + rise), paint)
            }
        }

        // Accesorio cosmético elegido para esta criatura.
        drawRoomAccessory(canvas, cx, cy, radius)

        // Chispas del elemento de nacimiento alrededor de su aura.
        val elementTint = when (creature.element.lowercase()) {
            "fuego" -> Color.rgb(255, 147, 91)
            "agua" -> Color.rgb(110, 213, 255)
            "tierra" -> Color.rgb(133, 215, 145)
            "aire" -> Color.rgb(200, 235, 255)
            else -> Color.rgb(210, 184, 255)
        }
        drawElementMotes(canvas, cx, cy, radius, creature.element, elementTint)

        // Ojos y expresión simplificados, pero vinculados al estado real.
        paint.color = Color.rgb(38, 28, 57)
        val blinking = idlePhase in .455f.. .49f
        if (companionMood == "tired" || companionMood == "content" || blinking) {
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = dp(if (companionMood == "content") 1.5f else 1.8f)
            canvas.drawArc(cx - radius * .49f, cy - radius * .22f, cx - radius * .17f, cy + radius * .08f, 15f, 150f, false, paint)
            canvas.drawArc(cx + radius * .17f, cy - radius * .22f, cx + radius * .49f, cy + radius * .08f, 15f, 150f, false, paint)
            paint.style = Paint.Style.FILL
        } else {
            val gaze = if (companionMood == "curious") dp(1.5f) else 0f
            canvas.drawCircle(cx - radius * .32f + gaze, cy - radius * .12f, dp(1.8f), paint)
            canvas.drawCircle(cx + radius * .32f + gaze, cy - radius * .12f, dp(1.8f), paint)
        }
        paint.color = Color.rgb(255, 230, 240)
        canvas.drawCircle(cx - radius * .55f, cy + radius * .2f, dp(2.2f), paint)
        canvas.drawCircle(cx + radius * .55f, cy + radius * .2f, dp(2.2f), paint)
        paint.color = Color.rgb(72, 39, 70)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = dp(1.3f)
        when (companionMood) {
            "excited" -> canvas.drawArc(cx - dp(4f), cy + dp(1f), cx + dp(4f), cy + dp(8f), 0f, 180f, false, paint)
            "sad" -> canvas.drawArc(cx - dp(4f), cy + dp(4f), cx + dp(4f), cy + dp(10f), 180f, 180f, false, paint)
            "curious" -> canvas.drawCircle(cx, cy + dp(5f), dp(1.5f), paint)
            "content" -> canvas.drawArc(cx - dp(4f), cy + dp(2f), cx + dp(4f), cy + dp(9f), 15f, 150f, false, paint)
            else -> canvas.drawLine(cx - dp(3f), cy + dp(5f), cx + dp(3f), cy + dp(5f), paint)
        }
        paint.style = Paint.Style.FILL

        paint.color = glow
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = dp(if (companionLevel >= 4) 2f else 1f)
        canvas.drawCircle(cx, cy, radius * 1.18f, paint)
        paint.style = Paint.Style.FILL

        if (companionMood == "mystic" || companionMood == "curious") {
            val sparkleAlpha = (150f + 100f * kotlin.math.abs(breathing)).toInt().coerceIn(0, 250)
            val sparkleColor = if (companionMood == "mystic") Color.rgb(220, 190, 255) else Color.rgb(150, 240, 235)
            paint.color = Color.argb(sparkleAlpha, Color.red(sparkleColor), Color.green(sparkleColor), Color.blue(sparkleColor))
            val sparkle = dp(if (companionMood == "mystic") 2.2f else 1.6f)
            canvas.drawCircle(cx - radius * 1.12f, cy - radius * 1.05f, sparkle, paint)
            canvas.drawCircle(cx + radius * 1.08f, cy - radius * 1.18f, sparkle * .8f, paint)
        }

        paint.textAlign = Paint.Align.CENTER
        paint.typeface = Typeface.create("sans-serif-bold", Typeface.BOLD)
        paint.textSize = dp(8.5f)
        paint.color = Color.rgb(255, 244, 218)
        canvas.drawText(companionName.ifBlank { creature.species }, cx, cy + radius * 1.65f, paint)
        paint.textSize = dp(7f)
        paint.color = Color.rgb(224, 216, 255)
        canvas.drawText(creature.species, cx, cy + radius * 2.05f, paint)
        paint.textSize = dp(7f)
        paint.color = when (companionBondLevel) {
            in 8..10 -> Color.rgb(255, 211, 125)
            in 5..7 -> Color.rgb(255, 158, 205)
            else -> Color.rgb(194, 184, 226)
        }
        canvas.drawText("♥ VÍNCULO $companionBondLevel", cx, cy + radius * 2.42f, paint)
        if (roomActionProgress > .04f) {
            paint.textAlign = Paint.Align.CENTER
            paint.textSize = dp(10f)
            paint.typeface = Typeface.create("sans-serif-bold", Typeface.BOLD)
            val actionAlpha = (235f * roomActionProgress).toInt().coerceIn(0, 235)
            paint.color = if (roomActionKind == "bed") {
                Color.argb(actionAlpha, 220, 224, 255)
            } else {
                Color.argb(actionAlpha, 255, 224, 145)
            }
            val actionGlyph = if (roomActionKind == "bed") "Zz" else "✦"
            canvas.drawText(actionGlyph, cx, cy - radius * 1.8f - dp(5f * roomActionProgress), paint)
        }
        paint.textAlign = Paint.Align.LEFT

        // Pequeños gestos ambientales según el ánimo, sin alterar estadísticas.
        when (companionMood) {
            "tired" -> {
                val rise = (idlePhase * 2f) % 1f
                paint.textAlign = Paint.Align.CENTER
                paint.textSize = dp(9f)
                paint.color = Color.argb((190 * (1f - rise)).toInt(), 224, 224, 255)
                canvas.drawText("Zz", cx + radius * 1.05f, cy - radius * (1.1f + rise * 1.2f), paint)
            }
            "excited" -> {
                val sparkleAlpha = (150 + 100 * kotlin.math.abs(breathing)).toInt().coerceIn(0, 250)
                paint.color = Color.argb(sparkleAlpha, 255, 224, 145)
                canvas.drawCircle(cx - radius * 1.5f, cy - radius * 1.55f, dp(2f + kotlin.math.abs(breathing)), paint)
                canvas.drawCircle(cx + radius * 1.55f, cy - radius * 1.35f, dp(1.6f + kotlin.math.abs(breathing)), paint)
            }
        }
        paint.textAlign = Paint.Align.LEFT
        canvas.restore()
    }



    private fun drawRoomAccessory(canvas: Canvas, cx: Float, cy: Float, radius: Float) {
        when (accessory.lowercase()) {
            "corona de estrellas" -> {
                val crown = Path().apply {
                    moveTo(cx - radius * .62f, cy - radius * .68f)
                    lineTo(cx - radius * .58f, cy - radius * 1.28f)
                    lineTo(cx - radius * .22f, cy - radius * .94f)
                    lineTo(cx, cy - radius * 1.42f)
                    lineTo(cx + radius * .22f, cy - radius * .94f)
                    lineTo(cx + radius * .58f, cy - radius * 1.28f)
                    lineTo(cx + radius * .62f, cy - radius * .68f)
                    close()
                }
                paint.color = Color.rgb(255, 205, 91)
                canvas.drawPath(crown, paint)
                paint.color = Color.rgb(255, 245, 190)
                canvas.drawCircle(cx - radius * .58f, cy - radius * 1.28f, dp(1.8f), paint)
                canvas.drawCircle(cx, cy - radius * 1.42f, dp(2.1f), paint)
                canvas.drawCircle(cx + radius * .58f, cy - radius * 1.28f, dp(1.8f), paint)
            }
            "alas de aurora" -> {
                val wings = Path().apply {
                    moveTo(cx - radius * .68f, cy - radius * .12f)
                    cubicTo(cx - radius * 1.25f, cy - radius * 1.25f,
                        cx - radius * 2.05f, cy - radius * .75f,
                        cx - radius * 1.45f, cy + radius * .48f)
                    cubicTo(cx - radius * 1.12f, cy + radius * .75f,
                        cx - radius * .88f, cy + radius * .48f,
                        cx - radius * .68f, cy - radius * .12f)
                    moveTo(cx + radius * .68f, cy - radius * .12f)
                    cubicTo(cx + radius * 1.25f, cy - radius * 1.25f,
                        cx + radius * 2.05f, cy - radius * .75f,
                        cx + radius * 1.45f, cy + radius * .48f)
                    cubicTo(cx + radius * 1.12f, cy + radius * .75f,
                        cx + radius * .88f, cy + radius * .48f,
                        cx + radius * .68f, cy - radius * .12f)
                }
                paint.color = Color.argb(145, 113, 231, 220)
                canvas.drawPath(wings, paint)
                paint.color = Color.argb(190, 210, 255, 244)
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = dp(1.1f)
                canvas.drawPath(wings, paint)
                paint.style = Paint.Style.FILL
            }
            "bufanda lunar" -> {
                val scarf = Path().apply {
                    moveTo(cx - radius * .78f, cy + radius * .32f)
                    cubicTo(cx - radius * .25f, cy + radius * .78f,
                        cx + radius * .35f, cy + radius * .78f,
                        cx + radius * .78f, cy + radius * .3f)
                }
                paint.color = Color.rgb(167, 202, 255)
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = dp(4.5f)
                canvas.drawPath(scarf, paint)
                val tail = Path().apply {
                    moveTo(cx + radius * .48f, cy + radius * .58f)
                    lineTo(cx + radius * .88f, cy + radius * 1.12f)
                    lineTo(cx + radius * .98f, cy + radius * .52f)
                }
                paint.strokeWidth = dp(3.5f)
                canvas.drawPath(tail, paint)
                paint.style = Paint.Style.FILL
            }
        }
    }

    private fun drawElementMotes(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        radius: Float,
        element: String,
        tint: Int
    ) {
        val phase = idlePhase * Math.PI * 2.0
        for (i in 0..3) {
            val angle = phase + i * (Math.PI / 2.0)
            val orbitX = radius * 1.85f
            val orbitY = radius * 1.45f
            val x = cx + cos(angle).toFloat() * orbitX
            val y = cy - dp(4f) + sin(angle * 1.25).toFloat() * orbitY
            val pulse = (0.65f + 0.35f * sin(angle * 2.0).toFloat()).coerceIn(.2f, 1f)
            paint.color = Color.argb((220f * pulse).toInt(), Color.red(tint), Color.green(tint), Color.blue(tint))
            when (element.lowercase()) {
                "agua" -> canvas.drawOval(RectF(x - dp(1.5f), y - dp(3f), x + dp(1.5f), y + dp(3f)), paint)
                "tierra" -> {
                    canvas.save()
                    canvas.rotate((i * 45f + idlePhase * 360f), x, y)
                    canvas.drawOval(RectF(x - dp(3f), y - dp(1.5f), x + dp(3f), y + dp(1.5f)), paint)
                    canvas.restore()
                }
                "aire" -> {
                    paint.style = Paint.Style.STROKE
                    paint.strokeWidth = dp(1.2f)
                    canvas.drawCircle(x, y, dp(2f), paint)
                    paint.style = Paint.Style.FILL
                }
                "fuego" -> {
                    canvas.drawCircle(x, y, dp(2f + pulse), paint)
                    canvas.drawCircle(x, y - dp(2.5f), dp(1f), paint)
                }
                else -> {
                    val star = Path().apply {
                        moveTo(x, y - dp(3f))
                        lineTo(x + dp(1.4f), y - dp(1.4f))
                        lineTo(x + dp(3f), y)
                        lineTo(x + dp(1.4f), y + dp(1.4f))
                        lineTo(x, y + dp(3f))
                        lineTo(x - dp(1.4f), y + dp(1.4f))
                        lineTo(x - dp(3f), y)
                        lineTo(x - dp(1.4f), y - dp(1.4f))
                        close()
                    }
                    canvas.drawPath(star, paint)
                }
            }
        }
    }

    private fun drawAffectionEffect(canvas: Canvas, cw: Float, ch: Float) {
        val progress = affectionProgress.coerceIn(0f, 1f)
        val cx = cw * .55f
        val cy = ch * .79f
        val alpha = ((1f - progress) * 245f).toInt().coerceIn(0, 245)
        paint.textAlign = Paint.Align.CENTER
        paint.typeface = Typeface.create("sans-serif", Typeface.BOLD)
        paint.textSize = dp(15f)
        paint.color = Color.argb(alpha, 255, 137, 190)
        for (i in 0..2) {
            val spread = (i - 1) * 18f
            val x = cx + dp(spread + spread * .18f * progress)
            val y = cy - dp(24f + 30f * progress + (i % 2) * 5f)
            canvas.drawText("♥", x, y, paint)
        }
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = dp(1.4f)
        paint.color = Color.argb(alpha, 255, 230, 170)
        val sparkleY = cy - dp(42f + 22f * progress)
        for (i in 0..1) {
            val sparkleX = cx + dp(if (i == 0) -35f else 35f)
            canvas.drawLine(sparkleX - dp(3f), sparkleY, sparkleX + dp(3f), sparkleY, paint)
            canvas.drawLine(sparkleX, sparkleY - dp(3f), sparkleX, sparkleY + dp(3f), paint)
        }
        paint.style = Paint.Style.FILL
        paint.textAlign = Paint.Align.LEFT
    }
}
