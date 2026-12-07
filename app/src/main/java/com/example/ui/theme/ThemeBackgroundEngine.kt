package com.example.ui.theme

import android.graphics.Bitmap
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import android.util.LruCache
import androidx.compose.ui.graphics.toArgb
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Pipeline 2: High-Detail Scene Background Image Renderer.
 * Generates vivid, multi-layered 1280x720 scene Bitmaps (ocean waves + 3D refracted
 * droplets, botanical leaves + dew, swirling obsidian marble & gold dust, cyber plasma
 * grid, aurora curtains, volcanic magma fissures, pastel bubbles, etc.) and caches them
 * in memory so every theme renders immediately with zero flat-color fallbacks.
 */
object ThemeBackgroundEngine {

    private const val WIDTH = 1280
    private const val HEIGHT = 720
    private const val THUMB_WIDTH = 240
    private const val THUMB_HEIGHT = 135

    private val cache = LruCache<String, Bitmap>(4)
    private val previewCache = LruCache<String, Bitmap>(12)
    private val cacheLock = Any()
    private val previewLock = Any()
    private val prewarmScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    fun getCachedOrNull(themeId: String): Bitmap? = synchronized(cacheLock) {
        cache.get(themeId)
    }

    fun getCachedThumbnailOrNull(themeId: String): Bitmap? = synchronized(previewLock) {
        previewCache.get(themeId)
    }

    /**
     * Synchronous lookup/render helper (safe on background threads and deterministic Robolectric tests).
     */
    fun getOrRenderImmediate(theme: AirKeyThemeStyle): Bitmap {
        synchronized(cacheLock) {
            cache.get(theme.id)?.let { return it }
        }
        val rendered = renderSceneBitmap(theme, WIDTH, HEIGHT)
        synchronized(cacheLock) {
            cache.get(theme.id)?.let { return it }
            cache.put(theme.id, rendered)
        }
        return rendered
    }

    /**
     * Lightweight 240x135 preview bitmap cached across all 11 themes (~1.4 MB total) so Settings -> Themes
     * scrolls smoothly with zero GC thrashing or bitmap eviction storms.
     */
    fun getOrRenderThumbnailImmediate(theme: AirKeyThemeStyle): Bitmap {
        synchronized(previewLock) {
            previewCache.get(theme.id)?.let { return it }
        }
        val rendered = renderSceneBitmap(theme, THUMB_WIDTH, THUMB_HEIGHT)
        synchronized(previewLock) {
            previewCache.get(theme.id)?.let { return it }
            previewCache.put(theme.id, rendered)
        }
        return rendered
    }

    suspend fun getOrRenderSceneBitmap(theme: AirKeyThemeStyle): Bitmap = withContext(Dispatchers.Default) {
        getOrRenderImmediate(theme)
    }

    suspend fun getOrRenderThumbnailBitmap(theme: AirKeyThemeStyle): Bitmap = withContext(Dispatchers.Default) {
        getOrRenderThumbnailImmediate(theme)
    }

    fun prewarmSingleThemeAsync(theme: AirKeyThemeStyle) {
        if (getCachedOrNull(theme.id) != null) return
        prewarmScope.launch {
            getOrRenderImmediate(theme)
        }
    }

    private fun renderSceneBitmap(theme: AirKeyThemeStyle, targetWidth: Int, targetHeight: Int): Bitmap {
        val bmp = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val w = targetWidth.toFloat()
        val h = targetHeight.toFloat()

        // Base multi-stop studio gradient
        val bgColors = theme.backgroundColors.map { it.toArgb() }.toIntArray()
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, w, h, bgColors, null, Shader.TileMode.CLAMP)
        }
        canvas.drawRect(0f, 0f, w, h, bgPaint)

        when (theme.pattern) {
            BackdropPattern.LIQUID_GOLD -> renderLiquidGoldScene(canvas, w, h, theme)
            BackdropPattern.OCEAN_WATER -> renderOceanWaterScene(canvas, w, h, theme)
            BackdropPattern.PASTEL_ORBS -> renderSoftPastelScene(canvas, w, h)
            BackdropPattern.MATTE_CARBON -> renderMatteCarbonScene(canvas, w, h)
            BackdropPattern.FOREST_LEAVES -> renderForestNatureScene(canvas, w, h)
            BackdropPattern.NEON_PLASMA -> renderNeonCyberScene(canvas, w, h)
            BackdropPattern.AURORA_RIBBONS -> renderAuroraScene(canvas, w, h)
            BackdropPattern.EMERALD_JEWEL -> renderEmeraldGoldScene(canvas, w, h)
            BackdropPattern.HONEY_AMBER -> renderAmberHoneyScene(canvas, w, h)
            BackdropPattern.BERRY_BUBBLES -> renderBerryMagentaScene(canvas, w, h)
            BackdropPattern.LAVA_EMBERS -> renderFieryLavaScene(canvas, w, h)
        }

        // Physical tactile surface grain & machined seam inlays per material family
        drawSkeuomorphicMaterialOverlay(canvas, w, h, theme)

        // Photographic vignette for depth & tactile bevel contrast
        val vignetteColor: Int = if (theme.isLight) 0x24B0A8C8 else 0x82000000.toInt()
        val vignette = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                w * 0.5f, h * 0.5f, w * 0.72f,
                intArrayOf(0x00000000, vignetteColor),
                floatArrayOf(0.50f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w, h, vignette)
        return bmp
    }

    private fun drawSkeuomorphicMaterialOverlay(
        canvas: Canvas,
        w: Float,
        h: Float,
        theme: AirKeyThemeStyle
    ) {
        val scale = (w / WIDTH.toFloat()).coerceIn(0.18f, 1f)
        when (theme.pattern) {
            // Brushed anodized aluminum / graphite metal horizontal hairline grain
            BackdropPattern.LIQUID_GOLD,
            BackdropPattern.OCEAN_WATER,
            BackdropPattern.AURORA_RIBBONS -> {
                val grainPaint = Paint().apply {
                    strokeWidth = (1.1f * scale).coerceAtLeast(0.75f)
                }
                val rng = Random(theme.id.hashCode())
                val step = (3.5f * (1f / scale.coerceAtLeast(0.45f))).coerceAtLeast(3.5f)
                var y = 0f
                while (y < h) {
                    grainPaint.color = if (rng.nextBoolean()) 0x0CFFFFFF else 0x10000000
                    canvas.drawLine(0f, y, w, y, grainPaint)
                    y += step
                }
            }
            // Stitched full-grain saddle / morocco leather texture + perimeter saddle stitch
            BackdropPattern.HONEY_AMBER,
            BackdropPattern.BERRY_BUBBLES -> {
                val pebbleRng = Random(theme.id.hashCode() + 19)
                val pebblePaint = Paint(Paint.ANTI_ALIAS_FLAG)
                val count = (280 * scale).toInt().coerceAtLeast(48)
                repeat(count) {
                    pebblePaint.color = if (it % 2 == 0) 0x10FFFFFF else 0x1A000000
                    canvas.drawCircle(
                        pebbleRng.nextFloat() * w,
                        pebbleRng.nextFloat() * h,
                        (1.8f + pebbleRng.nextFloat() * 3.5f) * scale.coerceAtLeast(0.4f),
                        pebblePaint
                    )
                }
                val inset = (22f * scale).coerceAtLeast(5f)
                val stitchPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = (2.2f * scale).coerceAtLeast(1.1f)
                    color = (theme.accentPrimary.toArgb() and 0x00FFFFFF) or 0x66000000
                    pathEffect = android.graphics.DashPathEffect(
                        floatArrayOf((12f * scale).coerceAtLeast(4f), (9f * scale).coerceAtLeast(3f)),
                        0f
                    )
                }
                val corner = (26f * scale).coerceAtLeast(6f)
                canvas.drawRoundRect(inset, inset, w - inset, h - inset, corner, corner, stitchPaint)
            }
            // Forged basalt / hammered copper micro-pitting & matte slate grain
            BackdropPattern.LAVA_EMBERS,
            BackdropPattern.MATTE_CARBON,
            BackdropPattern.EMERALD_JEWEL -> {
                val pitRng = Random(theme.id.hashCode() + 31)
                val pitPaint = Paint(Paint.ANTI_ALIAS_FLAG)
                val count = (240 * scale).toInt().coerceAtLeast(44)
                repeat(count) {
                    pitPaint.color = if (it % 3 == 0) 0x12FFFFFF else 0x1C000000
                    canvas.drawCircle(
                        pitRng.nextFloat() * w,
                        pitRng.nextFloat() * h,
                        (1.2f + pitRng.nextFloat() * 2.8f) * scale.coerceAtLeast(0.4f),
                        pitPaint
                    )
                }
            }
            else -> Unit
        }
    }

    private fun renderLiquidGoldScene(canvas: Canvas, w: Float, h: Float, theme: AirKeyThemeStyle) {
        val gold = theme.accentPrimary.toArgb()
        val champagne = theme.accentSecondary.toArgb()
        drawSoftGlowOrb(canvas, w * 0.22f, h * 0.24f, w * 0.45f, 0x66C89632)
        drawSoftGlowOrb(canvas, w * 0.78f, h * 0.72f, w * 0.44f, 0x55FFE39A)
        drawSoftGlowOrb(canvas, w * 0.52f, h * 0.48f, w * 0.34f, 0x33D49B35)

        // Sculpted swirling black marble folds + luminous liquid gold ribbons
        for (layer in 0..7) {
            val path = Path()
            val yBase = h * (0.08f + layer * 0.13f)
            path.moveTo(-40f, yBase + 35f)
            path.cubicTo(
                w * 0.26f, yBase - 165f + layer * 22f,
                w * 0.64f, yBase + 185f - layer * 18f,
                w + 40f, yBase - 55f
            )
            val glowRibbon = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = (28f - layer * 2.4f).coerceAtLeast(6f)
                maskFilter = BlurMaskFilter(16f, BlurMaskFilter.Blur.NORMAL)
                shader = LinearGradient(
                    0f, yBase - 90f, w, yBase + 90f,
                    intArrayOf(0x00000000, 0x77D4A039, 0xCCFFE7A3.toInt(), 0x55B87E1E, 0x00000000),
                    null, Shader.TileMode.CLAMP
                )
            }
            canvas.drawPath(path, glowRibbon)

            val sharpVein = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 3.2f
                shader = LinearGradient(
                    0f, 0f, w, 0f,
                    intArrayOf(0x00000000, gold, champagne, gold, 0x00000000),
                    null, Shader.TileMode.CLAMP
                )
            }
            canvas.drawPath(path, sharpVein)
        }

        // Gold foil bokeh particles
        val rng = Random(77)
        val speckPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        repeat(150) {
            val px = rng.nextFloat() * w
            val py = rng.nextFloat() * h
            val r = 1.4f + rng.nextFloat() * 4.8f
            speckPaint.color = if (it % 3 == 0) champagne else gold
            speckPaint.alpha = 55 + rng.nextInt(175)
            canvas.drawCircle(px, py, r, speckPaint)
        }
    }

    private fun renderOceanWaterScene(canvas: Canvas, w: Float, h: Float, theme: AirKeyThemeStyle) {
        drawSoftGlowOrb(canvas, w * 0.50f, h * 0.05f, w * 0.58f, 0x556CE8FF)

        // Underwater sunbeams & caustic light shafts
        for (i in 0..9) {
            val rayPath = Path().apply {
                val xTop = w * (0.04f + i * 0.11f)
                moveTo(xTop, 0f)
                lineTo(xTop + 95f, 0f)
                lineTo(xTop + 310f, h)
                lineTo(xTop + 70f, h)
                close()
            }
            val rayPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, 0f, 0f, h,
                    intArrayOf(0x4CB3F5FF, 0x1E4AC8EB, 0x00000000),
                    null, Shader.TileMode.CLAMP
                )
            }
            canvas.drawPath(rayPath, rayPaint)
        }

        // Layered ocean wave crests
        for (band in 0..6) {
            val wave = Path()
            val baseY = h * (0.12f + band * 0.14f)
            wave.moveTo(0f, baseY)
            for (step in 1..18) {
                val x = w * (step / 18f)
                val y = baseY + sin(step * 0.85 + band * 1.1).toFloat() * (26f + band * 4f)
                wave.lineTo(x, y)
            }
            wave.lineTo(w, h)
            wave.lineTo(0f, h)
            wave.close()

            val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, baseY - 30f, 0f, h,
                    intArrayOf(0x366AE2FF, 0x420B5282, 0x52031E38),
                    null, Shader.TileMode.CLAMP
                )
            }
            canvas.drawPath(wave, fillPaint)

            val crestPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 3.0f
                color = 0x88CCF7FF.toInt()
            }
            val crestOnly = Path().apply {
                moveTo(0f, baseY)
                for (step in 1..18) {
                    val x = w * (step / 18f)
                    val y = baseY + sin(step * 0.85 + band * 1.1).toFloat() * (26f + band * 4f)
                    lineTo(x, y)
                }
            }
            canvas.drawPath(crestOnly, crestPaint)
        }

        // Concentric water ripples
        drawRippleRings(canvas, w * 0.34f, h * 0.52f, 235f, 0x77B8F4FF.toInt())
        drawRippleRings(canvas, w * 0.78f, h * 0.30f, 170f, 0x6696EBFF)

        // Realistic 3D glass water droplets across the screen
        val rng = Random(2026)
        repeat(42) {
            val cx = w * (0.04f + rng.nextFloat() * 0.92f)
            val cy = h * (0.05f + rng.nextFloat() * 0.90f)
            val radius = 8f + rng.nextFloat() * 28f
            drawWaterDroplet(canvas, cx, cy, radius, theme.accentPrimary.toArgb())
        }
    }

    private fun renderSoftPastelScene(canvas: Canvas, w: Float, h: Float) {
        drawSoftGlowOrb(canvas, w * 0.16f, h * 0.24f, w * 0.42f, 0xB8F9B8D4.toInt())
        drawSoftGlowOrb(canvas, w * 0.54f, h * 0.55f, w * 0.44f, 0xB8ADEBF5.toInt())
        drawSoftGlowOrb(canvas, w * 0.84f, h * 0.24f, w * 0.38f, 0xB8D5C4FA.toInt())
        drawSoftGlowOrb(canvas, w * 0.30f, h * 0.86f, w * 0.40f, 0xB8FCD6BA.toInt())

        for (i in 0..4) {
            val ribbon = Path().apply {
                moveTo(-40f, h * (0.14f + i * 0.2f))
                cubicTo(
                    w * 0.33f, h * (0.04f + i * 0.18f),
                    w * 0.66f, h * (0.50f + i * 0.14f),
                    w + 40f, h * (0.26f + i * 0.18f)
                )
            }
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 54f
                maskFilter = BlurMaskFilter(26f, BlurMaskFilter.Blur.NORMAL)
                color = 0x66FFFFFF
            }
            canvas.drawPath(ribbon, paint)
        }

        val bubbles = listOf(
            Triple(0.11f, 0.78f, 82f),
            Triple(0.89f, 0.74f, 70f),
            Triple(0.76f, 0.16f, 52f),
            Triple(0.24f, 0.14f, 40f),
            Triple(0.56f, 0.84f, 46f),
            Triple(0.42f, 0.24f, 32f)
        )
        bubbles.forEach { (rx, ry, r) ->
            drawWaterDroplet(canvas, w * rx, h * ry, r, 0xFFD9C7FA.toInt())
        }
    }

    private fun renderMatteCarbonScene(canvas: Canvas, w: Float, h: Float) {
        drawSoftGlowOrb(canvas, w * 0.26f, h * 0.16f, w * 0.50f, 0x447B9CFF)
        drawSoftGlowOrb(canvas, w * 0.82f, h * 0.82f, w * 0.45f, 0x336D8EFF)

        // Crisp woven carbon fiber diagonal twill mesh
        val lightFiber = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x26FFFFFF
            strokeWidth = 2.0f
        }
        val darkFiber = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x38000000
            strokeWidth = 2.0f
        }
        val step = if (w < 400f) 10f else 14f
        var x = 0f
        while (x < w) {
            var y = 0f
            while (y < h) {
                val parity = ((x / step).toInt() + (y / step).toInt()) % 2 == 0
                if (parity) {
                    canvas.drawLine(x, y, x + step * 0.75f, y + step * 0.75f, lightFiber)
                } else {
                    canvas.drawLine(x + step * 0.75f, y, x, y + step * 0.75f, darkFiber)
                }
                y += step
            }
            x += step
        }

        // Studio metallic light sheen across top-left to bottom-right
        val sheenPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, w, h,
                intArrayOf(0x28FFFFFF, 0x00000000, 0x1A9BB8FF),
                floatArrayOf(0f, 0.48f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w, h, sheenPaint)
    }

    private fun renderForestNatureScene(canvas: Canvas, w: Float, h: Float) {
        drawSoftGlowOrb(canvas, w * 0.65f, h * 0.12f, w * 0.52f, 0x70B8F57A)
        drawSoftGlowOrb(canvas, w * 0.22f, h * 0.78f, w * 0.48f, 0x552E7D3E)
        drawSoftGlowOrb(canvas, w * 0.48f, h * 0.46f, w * 0.36f, 0x389CF57A)

        // Canopy sunbeams
        for (i in 0..4) {
            val shaft = Path().apply {
                val sx = w * (0.35f + i * 0.12f)
                moveTo(sx, 0f)
                lineTo(sx + 75f, 0f)
                lineTo(sx - 180f, h)
                lineTo(sx - 275f, h)
                close()
            }
            val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(0f, 0f, 0f, h, intArrayOf(0x38DCFFAD, 0x00000000), null, Shader.TileMode.CLAMP)
            }
            canvas.drawPath(shaft, p)
        }

        // Layered botanical leaves with veins
        val leafSpecs = listOf(
            LeafSpec(w * 0.08f, h * 0.25f, 240f, 32f, 0xAA2E6F3A.toInt(), 0xCC9CF07A.toInt()),
            LeafSpec(w * 0.16f, h * 0.76f, 280f, -24f, 0xBB1E572A.toInt(), 0xBBA5F582.toInt()),
            LeafSpec(w * 0.86f, h * 0.22f, 255f, 148f, 0xAA2B6B38.toInt(), 0xBBA5F582.toInt()),
            LeafSpec(w * 0.90f, h * 0.78f, 230f, -155f, 0xBB1A4B24.toInt(), 0xCC8FE86E.toInt()),
            LeafSpec(w * 0.52f, h * 0.90f, 200f, -72f, 0x99286333.toInt(), 0xAAB4FA93.toInt()),
            LeafSpec(w * 0.46f, h * 0.10f, 185f, 75f, 0x8830743D.toInt(), 0xAAB4FA93.toInt()),
            LeafSpec(w * 0.34f, h * 0.46f, 160f, -15f, 0x772E6E3B, 0x999CF07A.toInt()),
            LeafSpec(w * 0.68f, h * 0.56f, 175f, 162f, 0x77235C2F, 0x999CF07A.toInt())
        )
        leafSpecs.forEach { drawBotanicalLeaf(canvas, it) }

        // Morning dew droplets
        val rng = Random(909)
        repeat(32) {
            val dx = w * (0.04f + rng.nextFloat() * 0.92f)
            val dy = h * (0.05f + rng.nextFloat() * 0.90f)
            drawWaterDroplet(canvas, dx, dy, 7f + rng.nextFloat() * 19f, 0xFF9DF28A.toInt())
        }
    }

    private fun renderNeonCyberScene(canvas: Canvas, w: Float, h: Float) {
        drawSoftGlowOrb(canvas, w * 0.18f, h * 0.32f, w * 0.48f, 0x77FF2A85)
        drawSoftGlowOrb(canvas, w * 0.82f, h * 0.60f, w * 0.50f, 0x7700E5FF)
        drawSoftGlowOrb(canvas, w * 0.50f, h * 0.50f, w * 0.30f, 0x448E44FF)

        val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x5500E5FF
            strokeWidth = 2.0f
        }
        val horizonY = h * 0.48f
        val vanishX = w * 0.5f
        for (i in -12..12) {
            canvas.drawLine(vanishX + i * 24f, horizonY, vanishX + i * 175f, h, gridPaint)
        }
        for (r in 1..9) {
            val t = r / 9f
            val y = horizonY + (h - horizonY) * (t * t)
            gridPaint.color = if (r % 2 == 0) 0x5500E5FF else 0x4DFF2A85
            canvas.drawLine(0f, y, w, y, gridPaint)
        }

        for (k in 0..4) {
            val arc = Path().apply {
                moveTo(-20f, h * (0.16f + k * 0.15f))
                cubicTo(w * 0.3f, h * (0.04f + k * 0.18f), w * 0.7f, h * (0.74f - k * 0.14f), w + 20f, h * (0.28f + k * 0.14f))
            }
            val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 14f
                maskFilter = BlurMaskFilter(16f, BlurMaskFilter.Blur.NORMAL)
                shader = LinearGradient(0f, 0f, w, 0f, intArrayOf(0xCCFF2A85.toInt(), 0xCC00E5FF.toInt()), null, Shader.TileMode.CLAMP)
            }
            canvas.drawPath(arc, glowPaint)
            val core = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 2.4f
                color = 0xAAFFFFFF.toInt()
            }
            canvas.drawPath(arc, core)
        }
    }

    private fun renderAuroraScene(canvas: Canvas, w: Float, h: Float) {
        drawSoftGlowOrb(canvas, w * 0.25f, h * 0.25f, w * 0.48f, 0x667B61FF)
        drawSoftGlowOrb(canvas, w * 0.75f, h * 0.45f, w * 0.48f, 0x554CE0D2)

        for (curtain in 0..5) {
            val path = Path().apply {
                moveTo(0f, h * (0.20f + curtain * 0.11f))
                for (i in 1..14) {
                    val x = w * (i / 14f)
                    val y = h * (0.25f + curtain * 0.09f) + sin(i * 0.7 + curtain).toFloat() * 85f
                    lineTo(x, y)
                }
            }
            val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 74f
                maskFilter = BlurMaskFilter(34f, BlurMaskFilter.Blur.NORMAL)
                shader = LinearGradient(
                    0f, 0f, w, h * 0.65f,
                    intArrayOf(0x00000000, 0x888C62FF.toInt(), 0x884CE0D2.toInt(), 0x77D16BFF, 0x00000000),
                    null, Shader.TileMode.CLAMP
                )
            }
            canvas.drawPath(path, p)
        }

        val rng = Random(4242)
        val starPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        repeat(170) {
            starPaint.color = 0xFFFFFFFF.toInt()
            starPaint.alpha = 65 + rng.nextInt(190)
            canvas.drawCircle(rng.nextFloat() * w, rng.nextFloat() * h, 1f + rng.nextFloat() * 2.5f, starPaint)
        }
    }

    private fun renderEmeraldGoldScene(canvas: Canvas, w: Float, h: Float) {
        drawSoftGlowOrb(canvas, w * 0.5f, h * 0.45f, w * 0.58f, 0x77167855)
        drawSoftGlowOrb(canvas, w * 0.2f, h * 0.2f, w * 0.35f, 0x44F0CB75)

        val facetPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val facets = listOf(
            floatArrayOf(0f, 0f, w * 0.45f, 0f, w * 0.22f, h * 0.55f),
            floatArrayOf(w, 0f, w * 0.55f, 0f, w * 0.78f, h * 0.62f),
            floatArrayOf(0f, h, w * 0.35f, h, w * 0.18f, h * 0.45f),
            floatArrayOf(w, h, w * 0.60f, h, w * 0.85f, h * 0.38f),
            floatArrayOf(w * 0.25f, h * 0.15f, w * 0.72f, h * 0.18f, w * 0.5f, h * 0.72f)
        )
        facets.forEachIndexed { idx, pts ->
            val p = Path().apply {
                moveTo(pts[0], pts[1])
                lineTo(pts[2], pts[3])
                lineTo(pts[4], pts[5])
                close()
            }
            facetPaint.color = if (idx % 2 == 0) 0x3338B886 else 0x26F0CB75
            canvas.drawPath(p, facetPaint)
        }
        val goldVein = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3.0f
            color = 0x88F0CB75.toInt()
        }
        canvas.drawLine(0f, h * 0.35f, w * 0.65f, h, goldVein)
        canvas.drawLine(w * 0.35f, 0f, w, h * 0.72f, goldVein)
        canvas.drawLine(0f, h * 0.75f, w * 0.8f, 0f, goldVein)
    }

    private fun renderAmberHoneyScene(canvas: Canvas, w: Float, h: Float) {
        drawSoftGlowOrb(canvas, w * 0.28f, h * 0.24f, w * 0.54f, 0x77FFB833)
        drawSoftGlowOrb(canvas, w * 0.78f, h * 0.76f, w * 0.50f, 0x66D95D00)
        drawSoftGlowOrb(canvas, w * 0.50f, h * 0.52f, w * 0.36f, 0x33FFD166)
        for (i in 0..5) {
            val wave = Path().apply {
                moveTo(-20f, h * (0.12f + i * 0.16f))
                cubicTo(w * 0.34f, h * (0.02f + i * 0.18f), w * 0.66f, h * (0.52f + i * 0.14f), w + 20f, h * (0.20f + i * 0.17f))
            }
            val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 30f
                maskFilter = BlurMaskFilter(20f, BlurMaskFilter.Blur.NORMAL)
                shader = LinearGradient(
                    0f, 0f, w, 0f,
                    intArrayOf(0x00000000, 0x77E8841A, 0xAAFFE294.toInt(), 0x55C25506, 0x00000000),
                    null, Shader.TileMode.CLAMP
                )
            }
            canvas.drawPath(wave, glowPaint)
            val rim = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 2.4f
                color = 0x88FFE6A3.toInt()
            }
            canvas.drawPath(wave, rim)
        }
        val rng = Random(515)
        repeat(32) {
            drawWaterDroplet(canvas, w * rng.nextFloat(), h * rng.nextFloat(), 8f + rng.nextFloat() * 22f, 0xFFFFCF61.toInt())
        }
    }

    private fun renderBerryMagentaScene(canvas: Canvas, w: Float, h: Float) {
        drawSoftGlowOrb(canvas, w * 0.22f, h * 0.28f, w * 0.50f, 0x77E836A3)
        drawSoftGlowOrb(canvas, w * 0.78f, h * 0.68f, w * 0.50f, 0x669E47FF)
        drawSoftGlowOrb(canvas, w * 0.48f, h * 0.48f, w * 0.34f, 0x33FF7AD6)
        for (i in 0..4) {
            val silk = Path().apply {
                moveTo(-30f, h * (0.16f + i * 0.18f))
                cubicTo(w * 0.30f, h * (0.04f + i * 0.16f), w * 0.70f, h * (0.58f - i * 0.12f), w + 30f, h * (0.28f + i * 0.14f))
            }
            val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 34f
                maskFilter = BlurMaskFilter(22f, BlurMaskFilter.Blur.NORMAL)
                shader = LinearGradient(
                    0f, 0f, w, 0f,
                    intArrayOf(0x00000000, 0x66FF4DB8, 0x77C77DFF, 0x00000000),
                    null, Shader.TileMode.CLAMP
                )
            }
            canvas.drawPath(silk, p)
        }
        val rng = Random(808)
        repeat(36) {
            drawWaterDroplet(canvas, w * rng.nextFloat(), h * rng.nextFloat(), 9f + rng.nextFloat() * 26f, 0xFFFF8CE0.toInt())
        }
        val sparkle = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xCCFFFFFF.toInt(); strokeWidth = 1.8f }
        repeat(28) {
            val sx = w * rng.nextFloat()
            val sy = h * rng.nextFloat()
            val sr = 4f + rng.nextFloat() * 6f
            canvas.drawLine(sx - sr, sy, sx + sr, sy, sparkle)
            canvas.drawLine(sx, sy - sr, sx, sy + sr, sparkle)
        }
    }

    private fun renderFieryLavaScene(canvas: Canvas, w: Float, h: Float) {
        drawSoftGlowOrb(canvas, w * 0.5f, h * 0.85f, w * 0.62f, 0x88FF3B00.toInt())
        drawSoftGlowOrb(canvas, w * 0.2f, h * 0.25f, w * 0.40f, 0x66FF8800)

        val rng = Random(666)
        for (v in 0..9) {
            val path = Path()
            var cx = w * (v / 9f)
            var cy = h
            path.moveTo(cx, cy)
            repeat(7) {
                cx += (rng.nextFloat() - 0.5f) * 145f
                cy -= h / 7f
                path.lineTo(cx, cy)
            }
            val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 16f
                maskFilter = BlurMaskFilter(14f, BlurMaskFilter.Blur.NORMAL)
                color = 0xAAFF4500.toInt()
            }
            val core = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 3.2f
                color = 0xEEFFC34D.toInt()
            }
            canvas.drawPath(path, glow)
            canvas.drawPath(path, core)
        }

        val emberPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        repeat(120) {
            emberPaint.color = if (it % 2 == 0) 0xFFFFB733.toInt() else 0xFFFF4500.toInt()
            emberPaint.alpha = 90 + rng.nextInt(165)
            canvas.drawCircle(rng.nextFloat() * w, rng.nextFloat() * h, 1.6f + rng.nextFloat() * 4.2f, emberPaint)
        }
    }

    private fun drawSoftGlowOrb(canvas: Canvas, cx: Float, cy: Float, radius: Float, color: Int) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx, cy, radius,
                intArrayOf(color, 0x00000000),
                floatArrayOf(0f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(cx, cy, radius, paint)
    }

    private fun drawRippleRings(canvas: Canvas, cx: Float, cy: Float, maxR: Float, color: Int) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            this.color = color
        }
        for (i in 1..4) {
            paint.strokeWidth = (4.5f - i * 0.7f)
            paint.alpha = (130 - i * 24).coerceAtLeast(24)
            canvas.drawCircle(cx, cy, maxR * (i / 4f), paint)
        }
    }

    private fun drawWaterDroplet(canvas: Canvas, cx: Float, cy: Float, r: Float, tintColor: Int) {
        val shadow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x48000000
            maskFilter = BlurMaskFilter(r * 0.25f, BlurMaskFilter.Blur.NORMAL)
        }
        canvas.drawCircle(cx + r * 0.12f, cy + r * 0.18f, r * 0.96f, shadow)

        val body = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx - r * 0.25f, cy - r * 0.25f, r * 1.15f,
                intArrayOf(0x44FFFFFF, (tintColor and 0x00FFFFFF) or 0x55000000, 0x88FFFFFF.toInt()),
                floatArrayOf(0f, 0.7f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(cx, cy, r, body)

        val rim = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = (r * 0.09f).coerceAtLeast(1.4f)
            color = 0x99FFFFFF.toInt()
        }
        canvas.drawCircle(cx, cy, r, rim)

        val spec = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xDDFFFFFF.toInt() }
        canvas.drawCircle(cx - r * 0.34f, cy - r * 0.34f, r * 0.20f, spec)
    }

    private data class LeafSpec(
        val cx: Float,
        val cy: Float,
        val length: Float,
        val angleDeg: Float,
        val fillColor: Int,
        val veinColor: Int
    )

    private fun drawBotanicalLeaf(canvas: Canvas, spec: LeafSpec) {
        canvas.save()
        canvas.translate(spec.cx, spec.cy)
        canvas.rotate(spec.angleDeg)

        val l = spec.length
        val w = l * 0.42f
        val leafPath = Path().apply {
            moveTo(-l * 0.5f, 0f)
            cubicTo(-l * 0.15f, -w, l * 0.25f, -w * 0.85f, l * 0.5f, 0f)
            cubicTo(l * 0.25f, w * 0.85f, -l * 0.15f, w, -l * 0.5f, 0f)
            close()
        }

        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                -l * 0.5f, -w, l * 0.5f, w,
                intArrayOf(spec.fillColor, spec.veinColor and 0x77FFFFFF),
                null, Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(leafPath, fill)

        val vein = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2.2f
            color = spec.veinColor
        }
        canvas.drawLine(-l * 0.46f, 0f, l * 0.46f, 0f, vein)
        for (i in -2..2) {
            val vx = i * (l * 0.14f)
            canvas.drawLine(vx, 0f, vx + l * 0.11f, -w * 0.46f, vein)
            canvas.drawLine(vx, 0f, vx + l * 0.11f, w * 0.46f, vein)
        }
        canvas.restore()
    }
}
