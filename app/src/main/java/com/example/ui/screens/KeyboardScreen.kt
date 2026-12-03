package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AirKeySettings
import com.example.model.ConnectionDiagnostics
import com.example.model.ConnectionMode
import com.example.model.ConnectionState
import com.example.model.KeyboardLanguage
import com.example.ui.components.LiquidGlassPanel
import com.example.ui.theme.AirKeyThemeStyle

@Composable
fun KeyboardScreen(
    theme: AirKeyThemeStyle,
    settings: AirKeySettings,
    connectionState: ConnectionState,
    diagnostics: ConnectionDiagnostics,
    latchedModifiers: Set<String>,
    capsLockOn: Boolean,
    fnModeOn: Boolean,
    tamilComposePreview: String,
    onKeyDownSound: () -> Unit,
    onKeyUpSound: () -> Unit,
    onKeyTap: (String) -> Unit,
    onTamilKeyTap: (String, Boolean) -> Unit,
    onToggleLanguage: () -> Unit,
    onSwitchToWifiForTamil: () -> Unit,
    onSwitchToTrackpad: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAiStudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentSwitchToTrackpad by rememberUpdatedState(onSwitchToTrackpad)
    val shiftActive = "shift" in latchedModifiers
    val isTamil = settings.keyboardLanguage == KeyboardLanguage.TAMIL

    val rows = remember(isTamil, fnModeOn, capsLockOn, shiftActive) {
        if (isTamil) {
            KeyboardLayouts.tamilRows
        } else {
            KeyboardLayouts.buildEnglishRows(
                fnModeOn = fnModeOn,
                capsLockOn = capsLockOn,
                shiftActive = shiftActive
            )
        }
    }

    // Double-tap anywhere on the keyboard background/frame returns to Trackpad + Shortcuts mode
    Box(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = { currentSwitchToTrackpad() }
                )
            }
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag("keyboard_mode_container")
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            // Sleek Double-Tap Gesture Header Bar with EN <-> தமிழ் Indicator, Latency & Compose Preview
            KeyboardHeaderBar(
                theme = theme,
                settings = settings,
                connectionState = connectionState,
                diagnostics = diagnostics,
                fnModeOn = fnModeOn,
                isTamil = isTamil,
                tamilComposePreview = tamilComposePreview,
                onToggleLanguage = onToggleLanguage,
                onDoubleTapZone = onSwitchToTrackpad,
                onOpenAiStudio = onOpenAiStudio,
                onOpenSettings = onOpenSettings
            )

            // Helpful clickable banner when Tamil Unicode mode is active over Bluetooth HID
            AnimatedVisibility(visible = isTamil && settings.connectionMode == ConnectionMode.BLUETOOTH_HID) {
                LiquidGlassPanel(
                    theme = theme,
                    glowIntensity = settings.glowIntensity * 0.5f,
                    cornerRadius = 10.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(30.dp)
                        .clickable(onClick = onSwitchToWifiForTamil)
                        .testTag("tamil_wifi_notice_banner")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Wifi,
                                contentDescription = "Switch to 5 GHz Wi-Fi for Tamil Unicode",
                                tint = theme.accentSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Tamil Unicode typing requires 5 GHz Wi-Fi mode (Bluetooth HID is ASCII-only)",
                                style = MaterialTheme.typography.labelSmall,
                                color = theme.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = "Switch to Wi-Fi →",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = theme.accentPrimary,
                            maxLines = 1
                        )
                    }
                }
            }

            // 6 Responsive Liquid Glass Keyboard Rows (English QWERTY or Full Tamil Unicode)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                rows.forEachIndexed { rowIndex, rowKeys ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        rowKeys.forEachIndexed { colIndex, spec ->
                            val isLatched = when {
                                spec.isLanguageKey -> isTamil
                                spec.code == "capslock" -> capsLockOn
                                spec.code == "fn" -> fnModeOn
                                else -> spec.code in latchedModifiers
                            }
                            LiquidGlassKeycap(
                                spec = spec,
                                theme = theme,
                                glowIntensity = settings.glowIntensity,
                                shiftActive = !isTamil && shiftActive,
                                isLatched = isLatched,
                                isTamilMode = isTamil,
                                indexSalt = rowIndex * 17 + colIndex,
                                onKeyDownSound = onKeyDownSound,
                                onKeyUpSound = onKeyUpSound,
                                onTap = {
                                    when {
                                        spec.isLanguageKey -> onToggleLanguage()
                                        isTamil -> onTamilKeyTap(spec.code, spec.isTamilVowelSign)
                                        else -> onKeyTap(spec.code)
                                    }
                                },
                                modifier = Modifier
                                    .weight(spec.weight)
                                    .fillMaxHeight()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KeyboardHeaderBar(
    theme: AirKeyThemeStyle,
    settings: AirKeySettings,
    connectionState: ConnectionState,
    diagnostics: ConnectionDiagnostics,
    fnModeOn: Boolean,
    isTamil: Boolean,
    tamilComposePreview: String,
    onToggleLanguage: () -> Unit,
    onDoubleTapZone: () -> Unit,
    onOpenAiStudio: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val currentSwitch by rememberUpdatedState(onDoubleTapZone)
    val connected = connectionState is ConnectionState.Connected
    val dotColor = when (connectionState) {
        is ConnectionState.Connected -> Color(0xFF38E58B)
        is ConnectionState.Connecting,
        is ConnectionState.Discovering,
        is ConnectionState.Reconnecting -> Color(0xFFFFC857)
        else -> Color(0xFFFF6B6B)
    }

    LiquidGlassPanel(
        theme = theme,
        glowIntensity = settings.glowIntensity * 0.6f,
        cornerRadius = 14.dp,
        modifier = Modifier
            .fillMaxWidth()
            .height(38.dp)
            .pointerInput(Unit) {
                detectTapGestures(onDoubleTap = { currentSwitch() })
            }
            .testTag("keyboard_double_tap_header")
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f, fill = false)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(dotColor)
                )
                Text(
                    text = if (isTamil) "AirKey தமிழ்" else "AirKey Keyboard",
                    style = MaterialTheme.typography.labelLarge,
                    color = theme.accentPrimary,
                    maxLines = 1
                )
                val targetName = when (connectionState) {
                    is ConnectionState.Connected -> connectionState.targetLabel
                    is ConnectionState.Discovering -> "Discovering Host…"
                    is ConnectionState.Reconnecting -> "Reconnecting #${connectionState.attempt}…"
                    else -> null
                }
                val rttSuffix = if (settings.connectionMode == ConnectionMode.WIFI_5GHZ &&
                    diagnostics.latencyMs != null && connected
                ) " • ${diagnostics.healthLabel} ~${diagnostics.latencyMs}ms" else ""
                Text(
                    text = "• ${settings.connectionMode.shortLabel}" +
                        (if (!targetName.isNullOrBlank()) " ($targetName)" else "") +
                        rttSuffix,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (connected) theme.textPrimary else theme.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!isTamil && fnModeOn) {
                    Text(
                        text = "• FN MEDIA",
                        style = MaterialTheme.typography.labelSmall,
                        color = theme.accentSecondary,
                        maxLines = 1
                    )
                }
            }

            if (isTamil && tamilComposePreview.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(theme.accentSecondary.copy(alpha = 0.20f))
                        .border(1.dp, theme.accentSecondary.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 3.dp)
                        .testTag("tamil_compose_preview_pill")
                ) {
                    Text(
                        text = tamilComposePreview,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = theme.textPrimary,
                        maxLines = 1
                    )
                }
            } else {
                Text(
                    text = if (isTamil) {
                        "தமிழ் விசைப்பலகை • Double-tap frame for Trackpad"
                    } else {
                        "Double-tap frame to return to Trackpad"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = theme.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Quick EN <-> தமிழ் Language Switcher Pill
                Box(
                    modifier = Modifier
                        .height(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (isTamil) theme.accentSecondary.copy(alpha = 0.24f)
                            else theme.accentPrimary.copy(alpha = 0.14f)
                        )
                        .border(
                            width = 1.dp,
                            color = (if (isTamil) theme.accentSecondary else theme.accentPrimary).copy(alpha = 0.45f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable(onClick = onToggleLanguage)
                        .padding(horizontal = 8.dp)
                        .testTag("keyboard_language_chip"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Language,
                            contentDescription = "Toggle English and Tamil keyboard",
                            tint = if (isTamil) theme.accentSecondary else theme.accentPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (isTamil) "தமிழ்" else "EN",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = theme.textPrimary
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .height(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(theme.accentPrimary.copy(alpha = 0.16f))
                        .border(1.dp, theme.accentPrimary.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                        .clickable(onClick = onDoubleTapZone)
                        .padding(horizontal = 8.dp)
                        .testTag("switch_trackpad_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.TouchApp,
                            contentDescription = stringResource(R.string.cd_trackpad_mode),
                            tint = theme.accentPrimary,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Pad",
                            style = MaterialTheme.typography.labelSmall,
                            color = theme.textPrimary
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(theme.accentPrimary.copy(alpha = 0.14f))
                        .clickable(onClick = onOpenAiStudio)
                        .testTag("keyboard_ai_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = stringResource(R.string.cd_ai_studio),
                        tint = theme.accentPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(theme.accentPrimary.copy(alpha = 0.14f))
                        .clickable(onClick = onOpenSettings)
                        .testTag("keyboard_settings_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = stringResource(R.string.cd_settings),
                        tint = theme.accentPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun LiquidGlassKeycap(
    spec: KeySpec,
    theme: AirKeyThemeStyle,
    glowIntensity: Float,
    shiftActive: Boolean,
    isLatched: Boolean,
    isTamilMode: Boolean,
    indexSalt: Int,
    onKeyDownSound: () -> Unit,
    onKeyUpSound: () -> Unit,
    onTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    var pressed by remember { mutableStateOf(false) }
    val currentOnKeyDownSound by rememberUpdatedState(onKeyDownSound)
    val currentOnKeyUpSound by rememberUpdatedState(onKeyUpSound)
    val currentOnTap by rememberUpdatedState(onTap)

    val cornerRadius = 11.dp
    val shape = RoundedCornerShape(cornerRadius)
    val baseGradient = when {
        spec.isLanguageKey -> listOf(
            theme.accentSecondary.copy(alpha = 0.28f),
            theme.keycapGradient.last()
        )
        spec.isTamilVowelSign -> listOf(
            theme.accentPrimary.copy(alpha = 0.22f),
            theme.keycapGradient.last()
        )
        theme.pillColors.size > 1 -> {
            val tint = theme.pillColors[indexSalt % theme.pillColors.size]
            listOf(tint, theme.keycapGradient.last())
        }
        else -> theme.keycapGradient
    }

    val activeGlow = when {
        pressed || isLatched -> 0.45f
        spec.isLanguageKey -> 0.22f
        else -> 0.12f
    }
    val borderBrush = when {
        pressed || isLatched || spec.isLanguageKey -> Brush.linearGradient(
            listOf(theme.accentPrimary, theme.accentSecondary, theme.accentPrimary)
        )
        spec.isTamilVowelSign -> Brush.linearGradient(
            listOf(theme.accentPrimary.copy(alpha = 0.72f), theme.borderColors.last())
        )
        else -> Brush.linearGradient(theme.borderColors)
    }

    val displayText = if (shiftActive && spec.shiftLabel != null) {
        spec.shiftLabel
    } else {
        spec.label
    }

    Box(
        modifier = modifier
            .drawBehind {
                val r = cornerRadius.toPx()
                val spread = (if (pressed || isLatched) 4.dp else 2.dp).toPx()
                drawRoundRect(
                    color = theme.glowColor.copy(
                        alpha = (activeGlow * glowIntensity).coerceIn(0f, 0.65f)
                    ),
                    topLeft = Offset(-spread / 2f, -spread / 2f),
                    size = Size(size.width + spread, size.height + spread),
                    cornerRadius = CornerRadius(r + spread / 2f, r + spread / 2f)
                )
            }
            .clip(shape)
            .background(
                if (pressed || isLatched) {
                    Brush.verticalGradient(listOf(theme.keycapPressed, baseGradient.last()))
                } else {
                    Brush.verticalGradient(baseGradient)
                }
            )
            .border(
                width = if (pressed || isLatched) 1.6.dp else 1.1.dp,
                brush = borderBrush,
                shape = shape
            )
            .drawBehind {
                // Glossy top specular edge on each 3D liquid glass keycap
                drawLine(
                    brush = Brush.horizontalGradient(
                        listOf(Color.Transparent, theme.glassSpecularTop, Color.Transparent)
                    ),
                    start = Offset(6.dp.toPx(), 1.8.dp.toPx()),
                    end = Offset(size.width - 6.dp.toPx(), 1.8.dp.toPx()),
                    strokeWidth = 1.4.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
            .pointerInput(spec.code, spec.label, isTamilMode) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = true)
                    down.consume()
                    pressed = true
                    currentOnKeyDownSound()
                    var upInside = true
                    var releasedNormally = false
                    try {
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id }
                            if (change == null) {
                                break
                            }
                            if (!change.pressed) {
                                releasedNormally = true
                                break
                            }
                            change.consume()
                            upInside = change.position.x >= -12f &&
                                change.position.y >= -12f &&
                                change.position.x <= size.width + 12f &&
                                change.position.y <= size.height + 12f
                        }
                    } finally {
                        pressed = false
                    }
                    if (releasedNormally) {
                        currentOnKeyUpSound()
                        if (upInside) {
                            currentOnTap()
                        }
                    }
                }
            }
            .testTag("key_${spec.code}"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 2.dp)
        ) {
            if (spec.shiftLabel != null && !shiftActive && spec.label.length == 1) {
                Text(
                    text = spec.shiftLabel,
                    fontSize = 9.sp,
                    lineHeight = 10.sp,
                    color = theme.textSecondary.copy(alpha = 0.72f),
                    maxLines = 1
                )
            }
            Text(
                text = displayText,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = when {
                        displayText.length >= 6 -> 9.5.sp
                        displayText.length >= 3 -> 11.sp
                        spec.isTamilVowelSign -> 14.sp
                        else -> 13.5.sp
                    },
                    fontWeight = if (isLatched || spec.isLanguageKey) FontWeight.Bold else FontWeight.SemiBold
                ),
                color = when {
                    isLatched || spec.isLanguageKey -> theme.accentPrimary
                    spec.isTamilVowelSign -> theme.accentSecondary
                    else -> theme.keycapText
                },
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Clip
            )
            if (isLatched && (spec.isModifier || spec.isLanguageKey)) {
                Spacer(modifier = Modifier.height(2.dp))
                Box(
                    modifier = Modifier
                        .width(14.dp)
                        .height(2.dp)
                        .clip(RoundedCornerShape(50))
                        .background(theme.accentPrimary)
                )
            }
        }
    }
}
