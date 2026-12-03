package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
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
    contentAlignment: Alignment = Alignment.TopStart,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val glowAlpha = (if (isHighlighted) 0.45f else 0.22f) * glowIntensity.coerceIn(0.2f, 1.5f)
    val activeBorder = if (isHighlighted) {
        listOf(theme.accentPrimary, theme.accentSecondary, theme.accentPrimary)
    } else {
        theme.borderColors
    }

    Box(
        modifier = modifier
            .drawBehind {
                val radiusPx = cornerRadius.toPx()
                val spread = (if (isHighlighted) 8.dp else 4.dp).toPx()
                drawRoundRect(
                    color = theme.glowColor.copy(alpha = glowAlpha.coerceIn(0f, 0.58f)),
                    topLeft = Offset(-spread / 2f, -spread / 2f),
                    size = Size(size.width + spread, size.height + spread),
                    cornerRadius = CornerRadius(radiusPx + spread / 2f, radiusPx + spread / 2f)
                )
            }
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        surfaceColor,
                        surfaceColor.copy(alpha = (surfaceColor.alpha * 0.78f).coerceIn(0.18f, 0.92f))
                    )
                )
            )
            // Subtle inner glass specular diagonal sheen so background scenes gleam underneath
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (theme.isLight) 0.24f else 0.10f),
                        Color.Transparent,
                        Color.White.copy(alpha = if (theme.isLight) 0.12f else 0.04f)
                    )
                )
            )
            .border(
                width = borderWidth,
                brush = Brush.linearGradient(
                    colors = activeBorder,
                    start = Offset.Zero,
                    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                ),
                shape = shape
            )
            .drawBehind {
                drawLine(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            theme.glassSpecularTop,
                            Color.Transparent
                        )
                    ),
                    start = Offset(cornerRadius.toPx() * 0.7f, 2.dp.toPx()),
                    end = Offset(size.width - cornerRadius.toPx() * 0.7f, 2.dp.toPx()),
                    strokeWidth = 1.6.dp.toPx(),
                    cap = StrokeCap.Round
                )
            },
        contentAlignment = contentAlignment,
        content = content
    )
}
