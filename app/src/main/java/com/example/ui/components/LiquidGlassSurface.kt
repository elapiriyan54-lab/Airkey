package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AirKeyThemeStyle
import com.example.ui.theme.ThemeBackgroundEngine

@Composable
fun AirKeyBackdrop(
    theme: AirKeyThemeStyle,
    glowIntensity: Float,
    customBackground: Bitmap?,
    modifier: Modifier = Modifier
) {
    // Non-blocking off-main-thread scene rendering with instant cache hit when prewarmed
    val sceneBitmap by produceState<Bitmap?>(
        initialValue = ThemeBackgroundEngine.getCachedOrNull(theme.id),
        key1 = theme.id
    ) {
        value = ThemeBackgroundEngine.getOrRenderSceneBitmap(theme)
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Instant zero-stall ambient radial-gradient GPU backdrop while sceneBitmap warms (~15ms)
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.linearGradient(colors = theme.backgroundColors)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(theme.accentPrimary.copy(alpha = 0.28f), Color.Transparent),
                    center = Offset(size.width * 0.28f, size.height * 0.24f),
                    radius = size.maxDimension * 0.55f
                ),
                center = Offset(size.width * 0.28f, size.height * 0.24f),
                radius = size.maxDimension * 0.55f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(theme.accentSecondary.copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(size.width * 0.78f, size.height * 0.74f),
                    radius = size.maxDimension * 0.52f
                ),
                center = Offset(size.width * 0.78f, size.height * 0.74f),
                radius = size.maxDimension * 0.52f
            )
        }

        val activeBmp = customBackground ?: sceneBitmap
        if (activeBmp != null) {
            val imageBitmap = remember(activeBmp) { activeBmp.asImageBitmap() }
            Image(
                bitmap = imageBitmap,
                contentDescription = if (customBackground != null) {
                    "Custom AI Wallpaper Background"
                } else {
                    "${theme.displayName} Background Scene"
                },
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }

        if (customBackground != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        if (theme.isLight) Color.White.copy(alpha = 0.16f)
                        else Color.Black.copy(alpha = 0.22f)
                    )
            )
        } else {
            val extraGlow = ((glowIntensity - 1.0f) * 0.12f).coerceIn(0f, 0.14f)
            if (extraGlow > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(theme.glowColor.copy(alpha = extraGlow))
                )
            }
        }
    }
}

@Composable
fun LiquidGlassPanel(
    theme: AirKeyThemeStyle,
    glowIntensity: Float,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    surfaceColor: Color = theme.glassSurface,
    borderWidth: Dp = 1.5.dp,
    isHighlighted: Boolean = false,
    showCornerScrews: Boolean = false,
    isPressed: Boolean = false,
    contentAlignment: Alignment = Alignment.TopStart,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val glowAlpha = (if (isHighlighted) 0.42f else 0.18f) * glowIntensity.coerceIn(0.2f, 1.5f)
    val topRimColor = if (isHighlighted) {
        theme.accentPrimary.copy(alpha = 0.92f)
    } else if (theme.isLight) {
        Color.White.copy(alpha = 0.92f)
    } else {
        theme.glassSpecularTop.copy(alpha = 0.85f)
    }
    val midRimColor = if (isHighlighted) {
        theme.accentSecondary.copy(alpha = 0.72f)
    } else {
        theme.borderColors.first().copy(alpha = 0.55f)
    }
    val bottomRimColor = if (theme.isLight) {
        Color(0x883A334D)
    } else {
        Color.Black.copy(alpha = 0.82f)
    }

    val topSurface = surfaceColor.copy(alpha = (surfaceColor.alpha + (if (theme.isLight) 0.14f else 0.10f)).coerceIn(0.24f, 0.96f))
    val bottomSurface = if (theme.isLight) {
        surfaceColor.copy(alpha = (surfaceColor.alpha * 0.88f).coerceIn(0.20f, 0.92f))
    } else {
        Color(
            red = (surfaceColor.red * 0.55f).coerceIn(0f, 1f),
            green = (surfaceColor.green * 0.55f).coerceIn(0f, 1f),
            blue = (surfaceColor.blue * 0.55f).coerceIn(0f, 1f),
            alpha = (surfaceColor.alpha + 0.16f).coerceIn(0.32f, 0.96f)
        )
    }

    Box(
        modifier = modifier
            .drawBehind {
                val radiusPx = cornerRadius.toPx()
                // Physical 3D cast drop shadow underneath raised hardware chassis
                if (!isPressed) {
                    val dropOffset = 3.5.dp.toPx()
                    drawRoundRect(
                        color = Color.Black.copy(alpha = if (theme.isLight) 0.22f else 0.52f),
                        topLeft = Offset(0f, dropOffset),
                        size = Size(size.width, size.height),
                        cornerRadius = CornerRadius(radiusPx, radiusPx)
                    )
                }
                // Subtle ambient glow aura on active/highlighted hardware surfaces
                val spread = (if (isHighlighted) 7.dp else 3.dp).toPx()
                drawRoundRect(
                    color = theme.glowColor.copy(alpha = glowAlpha.coerceIn(0f, 0.48f)),
                    topLeft = Offset(-spread / 2f, -spread / 2f),
                    size = Size(size.width + spread, size.height + spread),
                    cornerRadius = CornerRadius(radiusPx + spread / 2f, radiusPx + spread / 2f)
                )
            }
            .clip(shape)
            // Primary anodized / leather-tinted base surface gradient (top-lit -> deep shadow)
            .background(
                brush = Brush.verticalGradient(
                    colors = if (isPressed) {
                        listOf(bottomSurface, topSurface)
                    } else {
                        listOf(topSurface, surfaceColor, bottomSurface)
                    }
                )
            )
            // Tactile brushed-metal specular band across upper bevel
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (theme.isLight) 0.34f else 0.14f),
                        Color.Transparent,
                        Color.Black.copy(alpha = if (theme.isLight) 0.06f else 0.22f)
                    )
                )
            )
            // 3D Machined Bevel Rim: crisp bright top edge -> dark shaded bottom edge
            .border(
                width = borderWidth,
                brush = Brush.verticalGradient(
                    colors = if (isPressed) {
                        listOf(bottomRimColor, midRimColor, topRimColor)
                    } else {
                        listOf(topRimColor, midRimColor, bottomRimColor)
                    }
                ),
                shape = shape
            )
            .drawBehind {
                val rPx = cornerRadius.toPx()
                // Brushed horizontal micro-grain highlights
                val grainStep = 6.dp.toPx()
                var y = 6.dp.toPx()
                while (y < size.height - 6.dp.toPx()) {
                    drawLine(
                        color = Color.White.copy(alpha = if (theme.isLight) 0.045f else 0.025f),
                        start = Offset(8.dp.toPx(), y),
                        end = Offset(size.width - 8.dp.toPx(), y),
                        strokeWidth = 0.6.dp.toPx()
                    )
                    y += grainStep
                }
                // Machined top specular catchlight bar
                drawLine(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            topRimColor.copy(alpha = if (isPressed) 0.30f else 0.85f),
                            Color.Transparent
                        )
                    ),
                    start = Offset(rPx * 0.65f, 1.8.dp.toPx()),
                    end = Offset(size.width - rPx * 0.65f, 1.8.dp.toPx()),
                    strokeWidth = 1.6.dp.toPx(),
                    cap = StrokeCap.Round
                )
                // Recessed bottom chamfer shadow line
                if (!isPressed) {
                    drawLine(
                        color = Color.Black.copy(alpha = if (theme.isLight) 0.16f else 0.48f),
                        start = Offset(rPx * 0.5f, size.height - 1.5.dp.toPx()),
                        end = Offset(size.width - rPx * 0.5f, size.height - 1.5.dp.toPx()),
                        strokeWidth = 1.4.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
                // Optional machined hex/slotted metallic screws in the 4 corners of chassis panels
                if (showCornerScrews && size.width > 64.dp.toPx() && size.height > 32.dp.toPx()) {
                    val inset = 8.5.dp.toPx()
                    val screwR = 2.6.dp.toPx()
                    val corners = listOf(
                        Offset(inset, inset),
                        Offset(size.width - inset, inset),
                        Offset(inset, size.height - inset),
                        Offset(size.width - inset, size.height - inset)
                    )
                    corners.forEachIndexed { idx, c ->
                        drawCircle(
                            color = Color.Black.copy(alpha = 0.45f),
                            radius = screwR + 0.8.dp.toPx(),
                            center = Offset(c.x, c.y + 0.5.dp.toPx())
                        )
                        drawCircle(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.72f),
                                    theme.borderColors.first().copy(alpha = 0.85f),
                                    Color.Black.copy(alpha = 0.75f)
                                ),
                                start = Offset(c.x - screwR, c.y - screwR),
                                end = Offset(c.x + screwR, c.y + screwR)
                            ),
                            radius = screwR,
                            center = c
                        )
                        val slotOffset = if (idx % 2 == 0) screwR * 0.52f else -screwR * 0.52f
                        drawLine(
                            color = Color.Black.copy(alpha = 0.78f),
                            start = Offset(c.x - slotOffset, c.y - screwR * 0.52f),
                            end = Offset(c.x + slotOffset, c.y + screwR * 0.52f),
                            strokeWidth = 0.9.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }
            },
        contentAlignment = contentAlignment,
        content = content
    )
}

/**
 * Skeuomorphic milled/recessed hardware well (used for the active Trackpad slate, LCD telemetry readouts,
 * and toggle switch channels) featuring dark top/left inner shadow and bottom/right catchlight.
 */
@Composable
fun SkeuomorphicRecessedWell(
    theme: AirKeyThemeStyle,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 14.dp,
    fillColor: Color = if (theme.isLight) Color(0x40D7D2E6) else Color(0x7A06080D),
    contentAlignment: Alignment = Alignment.TopStart,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        fillColor.copy(alpha = (fillColor.alpha + 0.16f).coerceIn(0.25f, 0.85f)),
                        fillColor
                    )
                )
            )
            // Inset rim: dark shadow along top edge -> subtle specular catchlight along bottom rim
            .border(
                width = 1.2.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Black.copy(alpha = if (theme.isLight) 0.28f else 0.78f),
                        theme.borderColors.first().copy(alpha = 0.22f),
                        Color.White.copy(alpha = if (theme.isLight) 0.72f else 0.22f)
                    )
                ),
                shape = shape
            )
            .drawBehind {
                val rPx = cornerRadius.toPx()
                // Inner top depth shadow band
                drawLine(
                    color = Color.Black.copy(alpha = if (theme.isLight) 0.14f else 0.52f),
                    start = Offset(rPx * 0.45f, 1.5.dp.toPx()),
                    end = Offset(size.width - rPx * 0.45f, 1.5.dp.toPx()),
                    strokeWidth = 2.4.dp.toPx(),
                    cap = StrokeCap.Round
                )
                // Inner bottom edge catchlight
                drawLine(
                    color = Color.White.copy(alpha = if (theme.isLight) 0.55f else 0.14f),
                    start = Offset(rPx * 0.45f, size.height - 1.dp.toPx()),
                    end = Offset(size.width - rPx * 0.45f, size.height - 1.dp.toPx()),
                    strokeWidth = 1.dp.toPx(),
                    cap = StrokeCap.Round
                )
            },
        contentAlignment = contentAlignment,
        content = content
    )
}

/**
 * Physical spherical LED indicator jewel with glass highlight dome and dark bezel collar.
 */
@Composable
fun SkeuomorphicLedDot(
    color: Color,
    isLit: Boolean = true,
    size: Dp = 9.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val r = this.size.minDimension / 2f
        val c = Offset(this.size.width / 2f, this.size.height / 2f)
        // Outer recessed metallic collar
        drawCircle(
            color = Color.Black.copy(alpha = 0.65f),
            radius = r,
            center = c
        )
        if (isLit) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(color.copy(alpha = 0.55f), Color.Transparent),
                    center = c,
                    radius = r * 1.9f
                ),
                radius = r * 1.9f,
                center = c
            )
        }
        val activeColor = if (isLit) color else color.copy(alpha = 0.28f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = if (isLit) 0.92f else 0.25f),
                    activeColor,
                    Color.Black.copy(alpha = 0.65f)
                ),
                center = Offset(c.x - r * 0.25f, c.y - r * 0.25f),
                radius = r * 0.95f
            ),
            radius = r * 0.78f,
            center = c
        )
    }
}
