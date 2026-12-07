package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.material.icons.filled.Eject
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
import androidx.compose.ui.graphics.graphicsLayer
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
import com.example.ui.components.SkeuomorphicLedDot
import com.example.ui.components.SkeuomorphicRecessedWell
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
    onOpenEject: () -> Unit = {},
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
            .padding(horizontal = 5.dp, vertical = 4.dp)
            .testTag("keyboard_mode_container")
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(4.dp)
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
                onOpenSettings = onOpenSettings,
                onOpenEject = onOpenEject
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

            // 6 Responsive 3D Mechanical Keycap Rows inside a Full-Expanse Milled Skeuomorphic Keyboard Tray
            SkeuomorphicRecessedWell(
                theme = theme,
                cornerRadius = 14.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    rows.forEachIndexed { rowIndex, rowKeys ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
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
    onOpenSettings: () -> Unit,
    onOpenEject: () -> Unit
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
        glowIntensity = settings.glowIntensity * 0.65f,
        cornerRadius = 12.dp,
        showCornerScrews = true,
        modifier = Modifier
            .fillMaxWidth()
            .height(36.dp)
            .pointerInput(Unit) {
                detectTapGestures(onDoubleTap = { currentSwitch() })
            }
            .testTag("keyboard_double_tap_header")
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            SkeuomorphicRecessedWell(
                theme = theme,
                cornerRadius = 8.dp,
                contentAlignment = Alignment.CenterStart,
                modifier = Modifier
                    .weight(1f, fill = false)
                    .height(26.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    modifier = Modifier.padding(horizontal = 10.dp)
                ) {
                    SkeuomorphicLedDot(
                        color = dotColor,
                        isLit = true,
                        size = 8.dp
                    )
                    Text(
                        text = if (isTamil) "AirKey தமிழ்" else "AirKey Deck",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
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
                            text = "• FN",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = theme.accentSecondary,
                            maxLines = 1
                        )
                    }
                }
            }

            if (isTamil && tamilComposePreview.isNotBlank()) {
                SkeuomorphicRecessedWell(
                    theme = theme,
                    cornerRadius = 8.dp,
                    fillColor = theme.accentSecondary.copy(alpha = 0.22f),
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .padding(horizontal = 6.dp)
                        .height(26.dp)
                        .testTag("tamil_compose_preview_pill")
                ) {
                    Text(
                        text = tamilComposePreview,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = theme.textPrimary,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 10.dp)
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
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(0.9f, fill = false)
                        .padding(horizontal = 8.dp)
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Physical Raised EN <-> தமிழ் Switcher Key
                val langInteraction = remember { MutableInteractionSource() }
                val langPressed by langInteraction.collectIsPressedAsState()
                val langRim = if (isTamil) theme.accentSecondary else theme.accentPrimary
                Box(
                    modifier = Modifier
                        .height(26.dp)
                        .graphicsLayer {
                            translationY = if (langPressed) 1.5.dp.toPx() else 0f
                        }
                        .drawBehind {
                            if (!langPressed) {
                                drawRoundRect(
                                    color = Color.Black.copy(alpha = if (theme.isLight) 0.2f else 0.48f),
                                    topLeft = Offset(0f, 1.5.dp.toPx()),
                                    size = Size(size.width, size.height),
                                    cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                                )
                            }
                        }
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            Brush.verticalGradient(
                                when {
                                    langPressed && isTamil -> listOf(theme.accentSecondary.copy(alpha = 0.14f), theme.accentSecondary.copy(alpha = 0.34f))
                                    langPressed -> listOf(theme.accentPrimary.copy(alpha = 0.10f), theme.accentPrimary.copy(alpha = 0.28f))
                                    isTamil -> listOf(theme.accentSecondary.copy(alpha = 0.34f), theme.accentSecondary.copy(alpha = 0.14f))
                                    else -> listOf(theme.accentPrimary.copy(alpha = 0.24f), theme.accentPrimary.copy(alpha = 0.10f))
                                }
                            )
                        )
                        .border(
                            width = 1.dp,
                            brush = Brush.verticalGradient(
                                if (langPressed) listOf(Color.Black.copy(alpha = 0.72f), langRim)
                                else listOf(langRim, Color.Black.copy(alpha = 0.65f))
                            ),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable(
                            interactionSource = langInteraction,
                            indication = null,
                            onClick = onToggleLanguage
                        )
                        .padding(horizontal = 8.dp)
                        .testTag("keyboard_language_chip"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        SkeuomorphicLedDot(
                            color = langRim,
                            isLit = isTamil,
                            size = 6.dp
                        )
                        Icon(
                            imageVector = Icons.Default.Language,
                            contentDescription = "Toggle English and Tamil keyboard",
                            tint = langRim,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (isTamil) "தமிழ்" else "EN",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = theme.textPrimary
                        )
                    }
                }

                val padInteraction = remember { MutableInteractionSource() }
                val padPressed by padInteraction.collectIsPressedAsState()
                Box(
                    modifier = Modifier
                        .height(26.dp)
                        .graphicsLayer {
                            translationY = if (padPressed) 1.5.dp.toPx() else 0f
                        }
                        .drawBehind {
                            if (!padPressed) {
                                drawRoundRect(
                                    color = Color.Black.copy(alpha = if (theme.isLight) 0.2f else 0.48f),
                                    topLeft = Offset(0f, 1.5.dp.toPx()),
                                    size = Size(size.width, size.height),
                                    cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                                )
                            }
                        }
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            Brush.verticalGradient(
                                if (padPressed) listOf(theme.accentPrimary.copy(alpha = 0.10f), theme.accentPrimary.copy(alpha = 0.28f))
                                else listOf(theme.accentPrimary.copy(alpha = 0.26f), theme.accentPrimary.copy(alpha = 0.10f))
                            )
                        )
                        .border(
                            width = 1.dp,
                            brush = Brush.verticalGradient(
                                if (padPressed) listOf(Color.Black.copy(alpha = 0.72f), theme.glassSpecularTop.copy(alpha = 0.6f))
                                else listOf(theme.glassSpecularTop.copy(alpha = 0.7f), Color.Black.copy(alpha = 0.65f))
                            ),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable(
                            interactionSource = padInteraction,
                            indication = null,
                            onClick = onDoubleTapZone
                        )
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
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = theme.textPrimary
                        )
                    }
                }

                val aiInteraction = remember { MutableInteractionSource() }
                val aiPressed by aiInteraction.collectIsPressedAsState()
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .graphicsLayer {
                            translationY = if (aiPressed) 1.5.dp.toPx() else 0f
                        }
                        .drawBehind {
                            if (!aiPressed) {
                                drawRoundRect(
                                    color = Color.Black.copy(alpha = if (theme.isLight) 0.2f else 0.48f),
                                    topLeft = Offset(0f, 1.5.dp.toPx()),
                                    size = Size(size.width, size.height),
                                    cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                                )
                            }
                        }
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            Brush.verticalGradient(
                                if (aiPressed) listOf(theme.accentPrimary.copy(alpha = 0.10f), theme.accentPrimary.copy(alpha = 0.28f))
                                else listOf(theme.accentPrimary.copy(alpha = 0.24f), theme.accentPrimary.copy(alpha = 0.10f))
                            )
                        )
                        .border(
                            width = 1.dp,
                            brush = Brush.verticalGradient(
                                if (aiPressed) listOf(Color.Black.copy(alpha = 0.72f), theme.glassSpecularTop.copy(alpha = 0.6f))
                                else listOf(theme.glassSpecularTop.copy(alpha = 0.65f), Color.Black.copy(alpha = 0.65f))
                            ),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable(
                            interactionSource = aiInteraction,
                            indication = null,
                            onClick = onOpenAiStudio
                        )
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

                val settingsInteraction = remember { MutableInteractionSource() }
                val settingsPressed by settingsInteraction.collectIsPressedAsState()
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .graphicsLayer {
                            translationY = if (settingsPressed) 1.5.dp.toPx() else 0f
                        }
                        .drawBehind {
                            if (!settingsPressed) {
                                drawRoundRect(
                                    color = Color.Black.copy(alpha = if (theme.isLight) 0.2f else 0.48f),
                                    topLeft = Offset(0f, 1.5.dp.toPx()),
                                    size = Size(size.width, size.height),
                                    cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                                )
                            }
                        }
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            Brush.verticalGradient(
                                if (settingsPressed) listOf(theme.accentPrimary.copy(alpha = 0.10f), theme.accentPrimary.copy(alpha = 0.28f))
                                else listOf(theme.accentPrimary.copy(alpha = 0.24f), theme.accentPrimary.copy(alpha = 0.10f))
                            )
                        )
                        .border(
                            width = 1.dp,
                            brush = Brush.verticalGradient(
                                if (settingsPressed) listOf(Color.Black.copy(alpha = 0.72f), theme.glassSpecularTop.copy(alpha = 0.6f))
                                else listOf(theme.glassSpecularTop.copy(alpha = 0.65f), Color.Black.copy(alpha = 0.65f))
                            ),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable(
                            interactionSource = settingsInteraction,
                            indication = null,
                            onClick = onOpenSettings
                        )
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

                val ejectInteraction = remember { MutableInteractionSource() }
                val ejectPressed by ejectInteraction.collectIsPressedAsState()
                val ejectTint = Color(0xFFFF5C77)
                Box(
                    modifier = Modifier
                        .height(26.dp)
                        .graphicsLayer {
                            translationY = if (ejectPressed) 1.5.dp.toPx() else 0f
                        }
                        .drawBehind {
                            if (!ejectPressed) {
                                drawRoundRect(
                                    color = Color.Black.copy(alpha = if (theme.isLight) 0.2f else 0.48f),
                                    topLeft = Offset(0f, 1.5.dp.toPx()),
                                    size = Size(size.width, size.height),
                                    cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                                )
                            }
                        }
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            Brush.verticalGradient(
                                if (ejectPressed) listOf(ejectTint.copy(alpha = 0.12f), ejectTint.copy(alpha = 0.34f))
                                else listOf(ejectTint.copy(alpha = 0.28f), ejectTint.copy(alpha = 0.12f))
                            )
                        )
                        .border(
                            width = 1.dp,
                            brush = Brush.verticalGradient(
                                if (ejectPressed) listOf(Color.Black.copy(alpha = 0.72f), ejectTint.copy(alpha = 0.7f))
                                else listOf(ejectTint.copy(alpha = 0.75f), Color.Black.copy(alpha = 0.65f))
                            ),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable(
                            interactionSource = ejectInteraction,
                            indication = null,
                            onClick = onOpenEject
                        )
                        .padding(horizontal = 8.dp)
                        .testTag("keyboard_eject_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Eject,
                            contentDescription = "Eject AirKey & Close PC Receiver",
                            tint = ejectTint,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Eject",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = theme.textPrimary,
                            maxLines = 1
                        )
                    }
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

    val cornerRadius = 10.dp
    val shape = remember { RoundedCornerShape(cornerRadius) }
    val baseGradient = remember(theme.id, spec.isLanguageKey, spec.isTamilVowelSign, indexSalt) {
        when {
            spec.isLanguageKey -> listOf(
                theme.accentSecondary.copy(alpha = 0.34f),
                theme.keycapGradient.last()
            )
            spec.isTamilVowelSign -> listOf(
                theme.accentPrimary.copy(alpha = 0.26f),
                theme.keycapGradient.last()
            )
            theme.pillColors.size > 1 -> {
                val tint = theme.pillColors[indexSalt % theme.pillColors.size]
                listOf(tint, theme.keycapGradient.last())
            }
            else -> theme.keycapGradient
        }
    }

    val activeGlow = when {
        pressed || isLatched -> 0.45f
        spec.isLanguageKey -> 0.22f
        else -> 0.10f
    }
    val borderBrush = remember(theme.id, pressed, isLatched, spec.isLanguageKey, spec.isTamilVowelSign) {
        val topRimColor = when {
            pressed || isLatched -> Color.Black.copy(alpha = 0.72f)
            spec.isLanguageKey -> theme.accentSecondary.copy(alpha = 0.92f)
            spec.isTamilVowelSign -> theme.accentPrimary.copy(alpha = 0.86f)
            else -> theme.glassSpecularTop.copy(alpha = 0.85f)
        }
        val bottomRimColor = when {
            pressed || isLatched -> theme.accentPrimary.copy(alpha = 0.85f)
            else -> Color.Black.copy(alpha = 0.82f)
        }
        Brush.verticalGradient(
            listOf(topRimColor, theme.borderColors.first().copy(alpha = 0.55f), bottomRimColor)
        )
    }
    val surfaceBrush = remember(theme.id, pressed, isLatched, baseGradient) {
        if (pressed || isLatched) {
            Brush.verticalGradient(listOf(theme.keycapPressed, baseGradient.last()))
        } else {
            Brush.verticalGradient(
                listOf(
                    baseGradient.first().copy(alpha = (baseGradient.first().alpha + 0.14f).coerceIn(0.28f, 0.94f)),
                    baseGradient.last()
                )
            )
        }
    }
    val dishBrush = remember(theme.isLight) {
        Brush.radialGradient(
            colors = listOf(
                Color.Black.copy(alpha = if (theme.isLight) 0.04f else 0.18f),
                Color.White.copy(alpha = if (theme.isLight) 0.16f else 0.06f)
            )
        )
    }
    val catchlightBrush = remember(theme.id) {
        Brush.horizontalGradient(
            listOf(Color.Transparent, theme.glassSpecularTop.copy(alpha = 0.85f), Color.Transparent)
        )
    }
    val skirtShadowColor = remember(theme.isLight) {
        Color.Black.copy(alpha = if (theme.isLight) 0.26f else 0.62f)
    }
    val bottomBevelColor = remember(theme.isLight) {
        Color.Black.copy(alpha = if (theme.isLight) 0.16f else 0.50f)
    }

    val displayText = if (shiftActive && spec.shiftLabel != null) {
        spec.shiftLabel
    } else {
        spec.label
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                translationY = if (pressed) 2.dp.toPx() else 0f
            }
            .drawBehind {
                val r = cornerRadius.toPx()
                if (!pressed) {
                    val skirtDrop = 2.8.dp.toPx()
                    drawRoundRect(
                        color = skirtShadowColor,
                        topLeft = Offset(0f, skirtDrop),
                        size = Size(size.width, size.height),
                        cornerRadius = CornerRadius(r, r)
                    )
                }
                val spread = (if (pressed || isLatched) 4.5.dp else 1.8.dp).toPx()
                drawRoundRect(
                    color = theme.glowColor.copy(
                        alpha = (activeGlow * glowIntensity).coerceIn(0f, 0.62f)
                    ),
                    topLeft = Offset(-spread / 2f, -spread / 2f),
                    size = Size(size.width + spread, size.height + spread),
                    cornerRadius = CornerRadius(r + spread / 2f, r + spread / 2f)
                )
            }
            .clip(shape)
            .background(surfaceBrush)
            .background(dishBrush)
            .border(
                width = if (pressed || isLatched) 1.5.dp else 1.1.dp,
                brush = borderBrush,
                shape = shape
            )
            .drawBehind {
                if (!pressed) {
                    drawLine(
                        brush = catchlightBrush,
                        start = Offset(5.dp.toPx(), 1.8.dp.toPx()),
                        end = Offset(size.width - 5.dp.toPx(), 1.8.dp.toPx()),
                        strokeWidth = 1.4.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
                drawLine(
                    color = bottomBevelColor,
                    start = Offset(4.dp.toPx(), size.height - 1.6.dp.toPx()),
                    end = Offset(size.width - 4.dp.toPx(), size.height - 1.6.dp.toPx()),
                    strokeWidth = 1.5.dp.toPx(),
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
            if (spec.isModifier || spec.isLanguageKey) {
                Spacer(modifier = Modifier.height(2.dp))
                SkeuomorphicLedDot(
                    color = if (spec.isLanguageKey) theme.accentSecondary else theme.accentPrimary,
                    isLit = isLatched,
                    size = 5.5.dp
                )
            }
        }
    }
}
