package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AirKeyThemeStyle
import com.example.ui.theme.ThemeBackgroundEngine

/**
 * Configures a Compose Dialog's Android Window once per window instance rather than on every
 * recomposition, preventing relayout loops, WindowInsets storms, and landscape flickering.
 */
@Composable
fun ConfigureLandscapeDialogWindow(dialogWindow: Window?) {
    LaunchedEffect(dialogWindow) {
        dialogWindow?.apply {
            setBackgroundDrawable(ColorDrawable(android.graphics.Color.TRANSPARENT))
            setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setDimAmount(0f)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                attributes = attributes.apply {
                    layoutInDisplayCutoutMode =
                        WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                }
            }
        }
    }
}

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

    val baseBrush = remember(theme.id) {
        Brush.linearGradient(colors = theme.backgroundColors)
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Instant zero-stall ambient radial-gradient GPU backdrop while sceneBitmap warms (~15ms)
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(brush = baseBrush)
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
    val shape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }
    val glowAlpha = ((if (isHighlighted) 0.42f else 0.18f) * glowIntensity.coerceIn(0.2f, 1.5f)).coerceIn(0f, 0.48f)

    val topRimColor = remember(theme.id, isHighlighted) {
        when {
            isHighlighted -> theme.accentPrimary.copy(alpha = 0.92f)
            theme.isLight -> Color.White.copy(alpha = 0.92f)
            else -> theme.glassSpecularTop.copy(alpha = 0.85f)
        }
    }
    val midRimColor = remember(theme.id, isHighlighted) {
        if (isHighlighted) theme.accentSecondary.copy(alpha = 0.72f)
        else theme.borderColors.first().copy(alpha = 0.55f)
    }
    val bottomRimColor = remember(theme.id) {
        if (theme.isLight) Color(0x883A334D) else Color.Black.copy(alpha = 0.82f)
    }

    val surfaceBrush = remember(theme.id, surfaceColor, isPressed) {
        val topSurface = surfaceColor.copy(
            alpha = (surfaceColor.alpha + (if (theme.isLight) 0.14f else 0.10f)).coerceIn(0.24f, 0.96f)
        )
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
        Brush.verticalGradient(
            colors = if (isPressed) listOf(bottomSurface, topSurface)
            else listOf(topSurface, surfaceColor, bottomSurface)
        )
    }

    val sheenBrush = remember(theme.isLight) {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = if (theme.isLight) 0.34f else 0.14f),
                Color.Transparent,
                Color.Black.copy(alpha = if (theme.isLight) 0.06f else 0.22f)
            )
        )
    }

    val borderBrush = remember(topRimColor, midRimColor, bottomRimColor, isPressed) {
        Brush.verticalGradient(
            colors = if (isPressed) listOf(bottomRimColor, midRimColor, topRimColor)
            else listOf(topRimColor, midRimColor, bottomRimColor)
        )
    }

    val catchlightBrush = remember(topRimColor, isPressed) {
        Brush.horizontalGradient(
            colors = listOf(
                Color.Transparent,
                topRimColor.copy(alpha = if (isPressed) 0.30f else 0.85f),
                Color.Transparent
            )
        )
    }

    val dropColor = remember(theme.isLight) {
        Color.Black.copy(alpha = if (theme.isLight) 0.22f else 0.52f)
    }
    val chamferShadowColor = remember(theme.isLight) {
        Color.Black.copy(alpha = if (theme.isLight) 0.16f else 0.48f)
    }
    val glowDrawColor = theme.glowColor.copy(alpha = glowAlpha)
    val screwMetallicColor = theme.borderColors.first().copy(alpha = 0.85f)

    Box(
        modifier = modifier
            .drawBehind {
                val radiusPx = cornerRadius.toPx()
                if (!isPressed) {
                    val dropOffset = 3.2.dp.toPx()
                    drawRoundRect(
                        color = dropColor,
                        topLeft = Offset(0f, dropOffset),
                        size = Size(size.width, size.height),
                        cornerRadius = CornerRadius(radiusPx, radiusPx)
                    )
                }
                val spread = (if (isHighlighted) 6.dp else 2.8.dp).toPx()
                drawRoundRect(
                    color = glowDrawColor,
                    topLeft = Offset(-spread / 2f, -spread / 2f),
                    size = Size(size.width + spread, size.height + spread),
                    cornerRadius = CornerRadius(radiusPx + spread / 2f, radiusPx + spread / 2f)
                )
            }
            .clip(shape)
            .background(brush = surfaceBrush)
            .background(brush = sheenBrush)
            .border(width = borderWidth, brush = borderBrush, shape = shape)
            .drawBehind {
                val rPx = cornerRadius.toPx()
                // Machined top specular catchlight bar
                drawLine(
                    brush = catchlightBrush,
                    start = Offset(rPx * 0.65f, 1.8.dp.toPx()),
                    end = Offset(size.width - rPx * 0.65f, 1.8.dp.toPx()),
                    strokeWidth = 1.5.dp.toPx(),
                    cap = StrokeCap.Round
                )
                // Recessed bottom chamfer shadow line
                if (!isPressed) {
                    drawLine(
                        color = chamferShadowColor,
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
                                    screwMetallicColor,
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
    val shape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }
    val fillBrush = remember(fillColor) {
        Brush.verticalGradient(
            colors = listOf(
                fillColor.copy(alpha = (fillColor.alpha + 0.16f).coerceIn(0.25f, 0.85f)),
                fillColor
            )
        )
    }
    val rimBrush = remember(theme.id) {
        Brush.verticalGradient(
            colors = listOf(
                Color.Black.copy(alpha = if (theme.isLight) 0.28f else 0.78f),
                theme.borderColors.first().copy(alpha = 0.22f),
                Color.White.copy(alpha = if (theme.isLight) 0.72f else 0.22f)
            )
        )
    }
    val topShadowColor = remember(theme.isLight) {
        Color.Black.copy(alpha = if (theme.isLight) 0.14f else 0.52f)
    }
    val bottomCatchlight = remember(theme.isLight) {
        Color.White.copy(alpha = if (theme.isLight) 0.55f else 0.14f)
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(brush = fillBrush)
            .border(width = 1.2.dp, brush = rimBrush, shape = shape)
            .drawBehind {
                val rPx = cornerRadius.toPx()
                drawLine(
                    color = topShadowColor,
                    start = Offset(rPx * 0.45f, 1.5.dp.toPx()),
                    end = Offset(size.width - rPx * 0.45f, 1.5.dp.toPx()),
                    strokeWidth = 2.4.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = bottomCatchlight,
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
 * Tactile beveled hardware plaque used for interactive rows, cards, devices, and list entries,
 * featuring GPU-only press depression (zero layout thrash), outer cast shadow, and top-lit rim.
 */
@Composable
fun SkeuomorphicPlaqueRow(
    theme: AirKeyThemeStyle,
    modifier: Modifier = Modifier,
    isActive: Boolean = false,
    cornerRadius: Dp = 13.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
    onClick: (() -> Unit)? = null,
    verticalAlignment: Alignment.Vertical = Alignment.CenterVertically,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.SpaceBetween,
    content: @Composable RowScope.() -> Unit
) {
    val shape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }
    val interactionSource = remember { MutableInteractionSource() }
    val rawPressed by interactionSource.collectIsPressedAsState()
    val pressed = onClick != null && rawPressed

    val bgBrush = remember(theme.id, isActive, pressed) {
        Brush.verticalGradient(
            when {
                pressed -> listOf(
                    theme.accentPrimary.copy(alpha = 0.10f),
                    theme.accentPrimary.copy(alpha = 0.24f)
                )
                isActive -> listOf(
                    theme.accentPrimary.copy(alpha = 0.24f),
                    theme.accentPrimary.copy(alpha = 0.10f)
                )
                else -> listOf(
                    theme.textPrimary.copy(alpha = if (theme.isLight) 0.08f else 0.10f),
                    theme.textPrimary.copy(alpha = if (theme.isLight) 0.03f else 0.04f)
                )
            }
        )
    }
    val rimBrush = remember(theme.id, isActive, pressed) {
        Brush.verticalGradient(
            when {
                pressed -> listOf(Color.Black.copy(alpha = 0.72f), theme.accentPrimary)
                isActive -> listOf(theme.accentPrimary, theme.accentSecondary.copy(alpha = 0.55f), Color.Black.copy(alpha = 0.70f))
                else -> listOf(theme.glassSpecularTop.copy(alpha = 0.48f), theme.borderColors.first().copy(alpha = 0.22f), Color.Black.copy(alpha = 0.62f))
            }
        )
    }
    val dropColor = remember(theme.isLight) {
        Color.Black.copy(alpha = if (theme.isLight) 0.14f else 0.38f)
    }

    Row(
        modifier = modifier
            .graphicsLayer {
                translationY = if (pressed) 1.5.dp.toPx() else 0f
            }
            .drawBehind {
                if (!pressed) {
                    val r = cornerRadius.toPx()
                    drawRoundRect(
                        color = dropColor,
                        topLeft = Offset(0f, 1.5.dp.toPx()),
                        size = Size(size.width, size.height),
                        cornerRadius = CornerRadius(r, r)
                    )
                }
            }
            .clip(shape)
            .background(brush = bgBrush)
            .border(
                width = if (isActive || pressed) 1.3.dp else 1.dp,
                brush = rimBrush,
                shape = shape
            )
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onClick
                    )
                } else {
                    Modifier
                }
            )
            .padding(contentPadding),
        verticalAlignment = verticalAlignment,
        horizontalArrangement = horizontalArrangement,
        content = content
    )
}

/**
 * Tactile Skeuomorphic Switch housing with recessed bezel and glowing LED indicator.
 */
@Composable
fun SkeuomorphicSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    theme: AirKeyThemeStyle,
    onCheckedChange: (Boolean) -> Unit,
    switchTestTag: String,
    modifier: Modifier = Modifier
) {
    SkeuomorphicPlaqueRow(
        theme = theme,
        isActive = checked,
        cornerRadius = 14.dp,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SkeuomorphicLedDot(
            color = theme.accentPrimary,
            isLit = checked,
            size = 8.dp
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = if (checked) theme.accentPrimary else theme.textPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = theme.textSecondary
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = theme.accentPrimary,
                checkedTrackColor = theme.accentPrimary.copy(alpha = 0.35f)
            ),
            modifier = Modifier.testTag(switchTestTag)
        )
    }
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
