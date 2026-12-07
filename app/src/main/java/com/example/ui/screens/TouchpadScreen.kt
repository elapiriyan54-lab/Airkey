package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AdsClick
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.BluetoothConnected
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.DriveFileRenameOutline
import androidx.compose.material.icons.filled.Eject
import androidx.compose.material.icons.filled.FlipToFront
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.ScreenshotMonitor
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.ViewCarousel
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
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
import com.example.model.ContextMenuQuickAction
import com.example.model.DeckSubMode
import com.example.model.ShortcutIconType
import com.example.model.ShortcutProfile
import com.example.model.WindowsShortcut
import com.example.ui.components.LiquidGlassPanel
import com.example.ui.components.SkeuomorphicLedDot
import com.example.ui.components.SkeuomorphicRecessedWell
import com.example.ui.theme.AirKeyThemeStyle
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun TouchpadScreen(
    theme: AirKeyThemeStyle,
    settings: AirKeySettings,
    connectionState: ConnectionState,
    diagnostics: ConnectionDiagnostics,
    shortcuts: List<WindowsShortcut>,
    activeTooltipShortcut: WindowsShortcut?,
    deckSubMode: DeckSubMode,
    activeShortcutProfile: ShortcutProfile,
    onSelectDeckSubMode: (DeckSubMode) -> Unit,
    onSelectShortcutProfile: (ShortcutProfile) -> Unit,
    onToggleSniperMode: () -> Unit,
    onMediaAction: (String) -> Unit,
    onPresentationAction: (String) -> Unit,
    onOpenClipboardSync: () -> Unit,
    onMove: (Float, Float) -> Unit,
    onTapClick: () -> Unit,
    onScroll: (Float, Float) -> Unit,
    onTwoFingerTapKeyboard: () -> Unit,
    onLeftButtonDown: () -> Unit,
    onLeftButtonUp: () -> Unit,
    onMiddleButtonClick: () -> Unit = {},
    onRightButtonClick: () -> Unit,
    contextMenuNavigatorVisible: Boolean = false,
    onContextMenuUp: () -> Unit = {},
    onContextMenuDown: () -> Unit = {},
    onContextMenuSubmenu: () -> Unit = {},
    onContextMenuOk: () -> Unit = {},
    onContextMenuEsc: () -> Unit = {},
    onContextMenuQuickAction: (ContextMenuQuickAction) -> Unit = {},
    onDismissContextMenuNavigator: () -> Unit = {},
    onExecuteShortcut: (WindowsShortcut) -> Unit,
    onShowShortcutTooltip: (WindowsShortcut) -> Unit,
    onDismissShortcutTooltip: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAiStudio: () -> Unit,
    onOpenEject: () -> Unit,
    onQuickConnectToggle: () -> Unit,
    onSwitchConnectionMode: (ConnectionMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 5.dp, vertical = 4.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Compact Top Status Header (slim height to expand Touchpad upward)
            TopStatusHeader(
                theme = theme,
                settings = settings,
                connectionState = connectionState,
                diagnostics = diagnostics,
                onQuickConnectToggle = onQuickConnectToggle,
                onSwitchConnectionMode = onSwitchConnectionMode,
                onOpenClipboardSync = onOpenClipboardSync,
                onSwitchToKeyboard = onTwoFingerTapKeyboard,
                onOpenAiStudio = onOpenAiStudio,
                onOpenSettings = onOpenSettings,
                onOpenEject = onOpenEject
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Main Split Area: Left 68% Touchpad + 3-Button Mouse Bar | Right 32% Shortcuts / Media Deck
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // LEFT PANEL (~68%): Maximum interactive Touchpad + full-width Left / Middle-Scroll / Right buttons
                Column(
                    modifier = Modifier
                        .weight(0.68f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        PrecisionTouchpadSurface(
                            theme = theme,
                            glowIntensity = settings.glowIntensity,
                            sniperModeEnabled = settings.sniperModeEnabled,
                            onToggleSniperMode = onToggleSniperMode,
                            onMove = onMove,
                            onTapClick = onTapClick,
                            onScroll = onScroll,
                            onTwoFingerTap = onTwoFingerTapKeyboard,
                            modifier = Modifier.fillMaxSize()
                        )

                        androidx.compose.animation.AnimatedVisibility(
                            visible = contextMenuNavigatorVisible,
                            enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
                            exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 2 }),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            ContextMenuNavigatorBar(
                                theme = theme,
                                glowIntensity = settings.glowIntensity,
                                onUp = onContextMenuUp,
                                onDown = onContextMenuDown,
                                onSubmenu = onContextMenuSubmenu,
                                onConfirmOk = onContextMenuOk,
                                onCancelEsc = onContextMenuEsc,
                                onQuickAction = onContextMenuQuickAction,
                                onDismissOverlay = onDismissContextMenuNavigator
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        LeftClickGlassButton(
                            theme = theme,
                            glowIntensity = settings.glowIntensity,
                            onPressDown = onLeftButtonDown,
                            onPressUp = onLeftButtonUp,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .testTag("left_click_button")
                        )
                        MiddleScrollGlassButton(
                            theme = theme,
                            glowIntensity = settings.glowIntensity,
                            onMiddleClick = onMiddleButtonClick,
                            onScrollWheel = onScroll,
                            modifier = Modifier
                                .weight(0.76f)
                                .fillMaxHeight()
                                .testTag("middle_click_button")
                        )
                        RightClickGlassButton(
                            theme = theme,
                            glowIntensity = settings.glowIntensity,
                            onClick = onRightButtonClick,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .testTag("right_click_button")
                        )
                    }
                }

                // RIGHT PANEL (~32%): Switchable Hardware Macro Deck <-> Media & Presentation Remote
                LiquidGlassPanel(
                    theme = theme,
                    glowIntensity = settings.glowIntensity,
                    cornerRadius = 16.dp,
                    surfaceColor = theme.glassSecondarySurface,
                    showCornerScrews = true,
                    modifier = Modifier
                        .weight(0.32f)
                        .fillMaxHeight()
                        .testTag("shortcuts_panel")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 6.dp, vertical = 5.dp)
                    ) {
                        // Recessed 2-Position Hardware Rocker Channel (Shortcuts | Media & PPT)
                        SkeuomorphicRecessedWell(
                            theme = theme,
                            cornerRadius = 10.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(3.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                DeckLayerSwitchPill(
                                    label = "Shortcuts",
                                    icon = Icons.Default.Keyboard,
                                    selected = deckSubMode == DeckSubMode.SHORTCUTS,
                                    theme = theme,
                                    onClick = { onSelectDeckSubMode(DeckSubMode.SHORTCUTS) },
                                    testTag = "deck_tab_shortcuts",
                                    modifier = Modifier.weight(1f)
                                )
                                DeckLayerSwitchPill(
                                    label = "Media & PPT",
                                    icon = Icons.Default.MusicNote,
                                    selected = deckSubMode == DeckSubMode.MEDIA_PRESENTATION,
                                    theme = theme,
                                    onClick = { onSelectDeckSubMode(DeckSubMode.MEDIA_PRESENTATION) },
                                    testTag = "deck_tab_media",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        if (deckSubMode == DeckSubMode.SHORTCUTS) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                ShortcutProfileChipStrip(
                                    activeProfile = activeShortcutProfile,
                                    theme = theme,
                                    onSelectProfile = onSelectShortcutProfile,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Hold=Info",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = theme.textSecondary.copy(alpha = 0.85f),
                                    maxLines = 1
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .testTag("shortcuts_lazy_column"),
                                verticalArrangement = Arrangement.spacedBy(5.dp),
                                contentPadding = PaddingValues(bottom = 4.dp)
                            ) {
                                itemsIndexed(
                                    items = shortcuts,
                                    key = { _, item -> item.id }
                                ) { index, shortcut ->
                                    ShortcutGlassPill(
                                        shortcut = shortcut,
                                        index = index,
                                        theme = theme,
                                        glowIntensity = settings.glowIntensity,
                                        isHeld = activeTooltipShortcut?.id == shortcut.id,
                                        onTap = onExecuteShortcut,
                                        onLongPressStart = onShowShortcutTooltip,
                                        onLongPressEnd = onDismissShortcutTooltip
                                    )
                                }
                            }
                        } else {
                            MediaPresentationDeckPanel(
                                theme = theme,
                                glowIntensity = settings.glowIntensity,
                                onMediaAction = onMediaAction,
                                onPresentationAction = onPresentationAction,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }
        }

        // Press-and-Hold Floating Glass Tooltip Overlay
        AnimatedVisibility(
            visible = activeTooltipShortcut != null,
            enter = fadeIn() + scaleIn(initialScale = 0.94f),
            exit = fadeOut() + scaleOut(targetScale = 0.94f),
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 24.dp)
        ) {
            activeTooltipShortcut?.let { item ->
                LiquidGlassPanel(
                    theme = theme,
                    glowIntensity = (settings.glowIntensity * 1.25f).coerceAtMost(1.5f),
                    cornerRadius = 22.dp,
                    isHighlighted = true,
                    showCornerScrews = true,
                    surfaceColor = if (theme.isLight) Color(0xF0FFFFFF) else Color(0xEB101218),
                    modifier = Modifier
                        .widthIn(min = 280.dp, max = 440.dp)
                        .testTag("shortcut_tooltip_card")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            SkeuomorphicRecessedWell(
                                theme = theme,
                                cornerRadius = 10.dp,
                                fillColor = theme.accentPrimary.copy(alpha = 0.18f),
                                modifier = Modifier.size(36.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = shortcutIconFor(item.iconType),
                                    contentDescription = item.title,
                                    tint = theme.accentPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = item.label,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = theme.accentPrimary
                                )
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = theme.textPrimary
                                )
                            }
                        }
                        Text(
                            text = item.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = theme.textSecondary
                        )
                        Text(
                            text = "Release finger to close",
                            style = MaterialTheme.typography.labelSmall,
                            color = theme.accentSecondary.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DeckLayerSwitchPill(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    theme: AirKeyThemeStyle,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    Row(
        modifier = modifier
            .height(28.dp)
            .graphicsLayer {
                translationY = if (pressed) 1.dp.toPx() else 0f
            }
            .clip(RoundedCornerShape(9.dp))
            .background(
                if (selected || pressed) {
                    Brush.verticalGradient(
                        if (pressed) {
                            listOf(
                                theme.accentPrimary.copy(alpha = 0.14f),
                                theme.accentPrimary.copy(alpha = 0.34f)
                            )
                        } else {
                            listOf(
                                theme.accentPrimary.copy(alpha = 0.34f),
                                theme.accentPrimary.copy(alpha = 0.14f)
                            )
                        }
                    )
                } else {
                    Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                }
            )
            .then(
                if (selected || pressed) {
                    Modifier.border(
                        width = 1.1.dp,
                        brush = Brush.verticalGradient(
                            if (pressed) {
                                listOf(
                                    Color.Black.copy(alpha = 0.72f),
                                    theme.accentPrimary.copy(alpha = 0.65f),
                                    theme.glassSpecularTop.copy(alpha = 0.7f)
                                )
                            } else {
                                listOf(
                                    theme.glassSpecularTop.copy(alpha = 0.85f),
                                    theme.accentPrimary.copy(alpha = 0.7f),
                                    Color.Black.copy(alpha = 0.6f)
                                )
                            }
                        ),
                        shape = RoundedCornerShape(9.dp)
                    )
                } else Modifier
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 8.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (selected) {
            SkeuomorphicLedDot(color = theme.accentPrimary, isLit = true, size = 6.dp)
            Spacer(modifier = Modifier.width(5.dp))
        }
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) theme.accentPrimary else theme.textSecondary,
            modifier = Modifier.size(13.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (selected) theme.textPrimary else theme.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun TopStatusHeader(
    theme: AirKeyThemeStyle,
    settings: AirKeySettings,
    connectionState: ConnectionState,
    diagnostics: ConnectionDiagnostics,
    onQuickConnectToggle: () -> Unit,
    onSwitchConnectionMode: (ConnectionMode) -> Unit,
    onOpenClipboardSync: () -> Unit,
    onSwitchToKeyboard: () -> Unit,
    onOpenAiStudio: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenEject: () -> Unit
) {
    val isConnected = connectionState is ConnectionState.Connected
    val isConnecting = connectionState is ConnectionState.Connecting ||
        connectionState is ConnectionState.Discovering ||
        connectionState is ConnectionState.Reconnecting
    val isWifiMode = settings.connectionMode == ConnectionMode.WIFI_5GHZ
    val statusColor = when (connectionState) {
        is ConnectionState.Connected -> Color(0xFF38E58B)
        is ConnectionState.Connecting,
        is ConnectionState.Discovering,
        is ConnectionState.Reconnecting -> Color(0xFFFFC857)
        is ConnectionState.Error -> Color(0xFFFF5C77)
        is ConnectionState.Disconnected -> Color(0xFFFF6B6B)
    }
    val statusText = when (connectionState) {
        is ConnectionState.Connected -> {
            val label = connectionState.targetLabel
            if (label.isNotBlank()) label
            else stringResource(R.string.status_connected)
        }
        is ConnectionState.Connecting -> stringResource(R.string.status_connecting)
        is ConnectionState.Discovering -> connectionState.targetHint
        is ConnectionState.Reconnecting -> "Reconnecting #${connectionState.attempt}…"
        is ConnectionState.Error -> connectionState.message.take(22)
        is ConnectionState.Disconnected -> {
            if (isWifiMode) {
                if (settings.preferredHostname.isNotBlank()) "${settings.preferredHostname} (Tap)"
                else "Tap Auto-Discover"
            } else {
                "Tap Pair BT Host"
            }
        }
    }

    LiquidGlassPanel(
        theme = theme,
        glowIntensity = settings.glowIntensity * 0.7f,
        cornerRadius = 12.dp,
        showCornerScrews = true,
        modifier = Modifier
            .fillMaxWidth()
            .height(38.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier.weight(1f)
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_launcher_fg_art),
                    contentDescription = "AirKey Logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(24.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .border(
                            1.1.dp,
                            Brush.verticalGradient(
                                listOf(Color.White.copy(alpha = 0.65f), theme.accentPrimary, Color.Black.copy(alpha = 0.65f))
                            ),
                            RoundedCornerShape(7.dp)
                        )
                        .testTag("airkey_header_logo")
                )
                Text(
                    text = "AirKey",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = theme.accentPrimary,
                    maxLines = 1
                )

                // Raised Metallic Switchable Mode Rocker (UDP+WS 120Hz vs BT HID)
                val modeInteraction = remember { MutableInteractionSource() }
                val modePressed by modeInteraction.collectIsPressedAsState()
                Row(
                    modifier = Modifier
                        .height(28.dp)
                        .graphicsLayer {
                            translationY = if (modePressed) 1.5.dp.toPx() else 0f
                        }
                        .drawBehind {
                            if (!modePressed) {
                                drawRoundRect(
                                    color = Color.Black.copy(alpha = if (theme.isLight) 0.2f else 0.48f),
                                    topLeft = Offset(0f, 1.5.dp.toPx()),
                                    size = Size(size.width, size.height),
                                    cornerRadius = CornerRadius(9.dp.toPx(), 9.dp.toPx())
                                )
                            }
                        }
                        .clip(RoundedCornerShape(9.dp))
                        .background(
                            Brush.verticalGradient(
                                if (modePressed) {
                                    listOf(
                                        theme.textPrimary.copy(alpha = 0.05f),
                                        theme.textPrimary.copy(alpha = 0.16f)
                                    )
                                } else {
                                    listOf(
                                        theme.textPrimary.copy(alpha = 0.16f),
                                        theme.textPrimary.copy(alpha = 0.05f)
                                    )
                                }
                            )
                        )
                        .border(
                            1.1.dp,
                            Brush.verticalGradient(
                                if (modePressed) {
                                    listOf(
                                        Color.Black.copy(alpha = 0.68f),
                                        theme.borderColors.first().copy(alpha = 0.45f),
                                        theme.glassSpecularTop.copy(alpha = 0.6f)
                                    )
                                } else {
                                    listOf(
                                        theme.glassSpecularTop.copy(alpha = 0.72f),
                                        theme.borderColors.first().copy(alpha = 0.45f),
                                        Color.Black.copy(alpha = 0.6f)
                                    )
                                }
                            ),
                            RoundedCornerShape(9.dp)
                        )
                        .clickable(
                            interactionSource = modeInteraction,
                            indication = null
                        ) {
                            val next = if (isWifiMode) ConnectionMode.BLUETOOTH_HID else ConnectionMode.WIFI_5GHZ
                            onSwitchConnectionMode(next)
                        }
                        .padding(horizontal = 8.dp)
                        .testTag("connection_mode_toggle_pill"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (isWifiMode) Icons.Default.Wifi else Icons.Default.Bluetooth,
                        contentDescription = "Switch Connection Mode",
                        tint = theme.accentSecondary,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = settings.connectionMode.shortLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = theme.textPrimary,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }

                // Recessed Backlit Telemetry Readout with Spherical LED Lamp
                SkeuomorphicRecessedWell(
                    theme = theme,
                    cornerRadius = 9.dp,
                    fillColor = statusColor.copy(alpha = 0.12f),
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .height(28.dp)
                        .clickable(onClick = onQuickConnectToggle)
                        .testTag("connection_status_pill"),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        SkeuomorphicLedDot(
                            color = statusColor,
                            isLit = isConnected || isConnecting,
                            size = 8.dp
                        )
                        val statusIcon = when {
                            !isWifiMode && isConnected -> Icons.Default.BluetoothConnected
                            !isWifiMode -> Icons.Default.Bluetooth
                            isConnected || isConnecting -> Icons.Default.Wifi
                            else -> Icons.Default.WifiOff
                        }
                        Icon(
                            imageVector = statusIcon,
                            contentDescription = stringResource(R.string.cd_connection_indicator),
                            tint = statusColor,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.labelSmall,
                            color = theme.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Live Watchdog Health + Latency Recessed Meter
                val rttMs = diagnostics.latencyMs
                if (isWifiMode && isConnected && rttMs != null) {
                    val rttColor = when {
                        rttMs <= 25L -> Color(0xFF38E58B)
                        rttMs <= 45L -> Color(0xFFFFC857)
                        else -> Color(0xFFFF6B6B)
                    }
                    SkeuomorphicRecessedWell(
                        theme = theme,
                        cornerRadius = 9.dp,
                        fillColor = rttColor.copy(alpha = 0.14f),
                        modifier = Modifier
                            .height(26.dp)
                            .testTag("live_latency_badge"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${diagnostics.healthLabel} • ~${rttMs} ms",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = rttColor,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 7.dp)
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                HeaderIconButton(
                    icon = Icons.Default.ContentPaste,
                    label = "Paste",
                    contentDescription = "Clipboard Sync & Quick Paste",
                    theme = theme,
                    onClick = onOpenClipboardSync,
                    testTag = "open_clipboard_sync_button"
                )

                HeaderIconButton(
                    icon = Icons.Default.AutoAwesome,
                    label = "AI",
                    contentDescription = stringResource(R.string.cd_ai_studio),
                    theme = theme,
                    onClick = onOpenAiStudio,
                    testTag = "open_ai_studio_button"
                )

                HeaderIconButton(
                    icon = Icons.Default.Keyboard,
                    label = "Keys",
                    contentDescription = stringResource(R.string.cd_keyboard_mode),
                    theme = theme,
                    onClick = onSwitchToKeyboard,
                    testTag = "switch_keyboard_button"
                )

                HeaderIconButton(
                    icon = Icons.Default.Settings,
                    label = null,
                    contentDescription = stringResource(R.string.cd_settings),
                    theme = theme,
                    onClick = onOpenSettings,
                    testTag = "open_settings_button"
                )

                HeaderIconButton(
                    icon = Icons.Default.Eject,
                    label = "Eject",
                    contentDescription = "Eject AirKey & Close PC Receiver",
                    theme = theme,
                    tintOverride = Color(0xFFFF5C77),
                    onClick = onOpenEject,
                    testTag = "open_eject_dialog_button"
                )
            }
        }
    }
}

@Composable
private fun HeaderIconButton(
    icon: ImageVector,
    label: String?,
    contentDescription: String,
    theme: AirKeyThemeStyle,
    onClick: () -> Unit,
    testTag: String,
    tintOverride: Color? = null
) {
    val activeTint = tintOverride ?: theme.accentPrimary
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    Row(
        modifier = Modifier
            .height(30.dp)
            .graphicsLayer {
                translationY = if (pressed) 1.5.dp.toPx() else 0f
            }
            .drawBehind {
                if (!pressed) {
                    drawRoundRect(
                        color = Color.Black.copy(alpha = if (theme.isLight) 0.22f else 0.50f),
                        topLeft = Offset(0f, 1.8.dp.toPx()),
                        size = Size(size.width, size.height),
                        cornerRadius = CornerRadius(9.dp.toPx(), 9.dp.toPx())
                    )
                }
            }
            .clip(RoundedCornerShape(9.dp))
            .background(
                Brush.verticalGradient(
                    if (pressed) {
                        listOf(
                            activeTint.copy(alpha = 0.08f),
                            activeTint.copy(alpha = 0.28f)
                        )
                    } else {
                        listOf(
                            activeTint.copy(alpha = 0.26f),
                            activeTint.copy(alpha = 0.08f)
                        )
                    }
                )
            )
            .border(
                width = 1.1.dp,
                brush = Brush.verticalGradient(
                    if (pressed) {
                        listOf(
                            Color.Black.copy(alpha = 0.72f),
                            activeTint.copy(alpha = 0.5f),
                            Color.White.copy(alpha = if (theme.isLight) 0.8f else 0.35f)
                        )
                    } else {
                        listOf(
                            Color.White.copy(alpha = if (theme.isLight) 0.85f else 0.44f),
                            activeTint.copy(alpha = 0.48f),
                            Color.Black.copy(alpha = 0.65f)
                        )
                    }
                ),
                shape = RoundedCornerShape(9.dp)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 8.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = activeTint,
            modifier = Modifier.size(16.dp)
        )
        if (label != null) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = theme.textPrimary,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun PrecisionTouchpadSurface(
    theme: AirKeyThemeStyle,
    glowIntensity: Float,
    sniperModeEnabled: Boolean,
    onToggleSniperMode: () -> Unit,
    onMove: (Float, Float) -> Unit,
    onTapClick: () -> Unit,
    onScroll: (Float, Float) -> Unit,
    onTwoFingerTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentOnMove by rememberUpdatedState(onMove)
    val currentOnTap by rememberUpdatedState(onTapClick)
    val currentOnScroll by rememberUpdatedState(onScroll)
    val currentOnTwoFingerTap by rememberUpdatedState(onTwoFingerTap)

    var touchPoint by remember { mutableStateOf<Offset?>(null) }
    var rippleAlpha by remember { mutableFloatStateOf(0f) }

    LiquidGlassPanel(
        theme = theme,
        glowIntensity = glowIntensity * if (sniperModeEnabled) 1.25f else 1f,
        cornerRadius = 16.dp,
        isHighlighted = sniperModeEnabled,
        showCornerScrews = true,
        modifier = modifier.testTag("precision_touchpad_surface")
    ) {
        // Outer metallic housing frames a full-expanse milled recessed slate trackpad well
        SkeuomorphicRecessedWell(
            theme = theme,
            cornerRadius = 12.dp,
            fillColor = if (theme.isLight) Color(0x45DED9ED) else Color(0x6E06080D),
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp)
        ) {
            // Pointer gesture capture & precision engraved ruler/reticle canvas
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            val firstDown = awaitFirstDown(requireUnconsumed = false)
                            val startTime = System.currentTimeMillis()
                            var maxPointers = 1
                            var singleTravel = 0f
                            var twoFingerTravel = 0f
                            var isDragging = false
                            var isScrolling = false
                            var prevCentroid: Offset? = null

                            touchPoint = firstDown.position
                            rippleAlpha = 0.55f

                            val slop = viewConfiguration.touchSlop
                            val singleTapLimit = (slop * 0.8f).coerceAtLeast(12f)
                            val twoFingerScrollThreshold = (slop * 1.15f).coerceAtLeast(22f)

                            while (true) {
                                val event = awaitPointerEvent()
                                val pressed = event.changes.filter { it.pressed }
                                maxPointers = maxOf(maxPointers, event.changes.size, pressed.size)

                                if (pressed.size >= 2) {
                                    val p0 = pressed[0].position
                                    val p1 = pressed[1].position
                                    val centroid = Offset((p0.x + p1.x) / 2f, (p0.y + p1.y) / 2f)
                                    touchPoint = centroid
                                    rippleAlpha = 0.7f

                                    val last = prevCentroid
                                    if (last != null) {
                                        val delta = centroid - last
                                        twoFingerTravel += delta.getDistance()
                                        if (twoFingerTravel > twoFingerScrollThreshold) {
                                            isScrolling = true
                                        }
                                        if (isScrolling && (delta.x != 0f || delta.y != 0f)) {
                                            currentOnScroll(delta.x, delta.y)
                                            pressed.forEach { it.consume() }
                                        }
                                    }
                                    prevCentroid = centroid
                                } else if (pressed.size == 1 && maxPointers == 1) {
                                    prevCentroid = null
                                    val change = pressed.first()
                                    val delta = change.position - change.previousPosition
                                    touchPoint = change.position
                                    rippleAlpha = 0.55f
                                    singleTravel += delta.getDistance()
                                    if (singleTravel > singleTapLimit * 0.5f) {
                                        isDragging = true
                                    }
                                    if (isDragging && (delta.x != 0f || delta.y != 0f)) {
                                        currentOnMove(delta.x, delta.y)
                                        change.consume()
                                    }
                                } else if (pressed.isEmpty()) {
                                    break
                                } else {
                                    prevCentroid = null
                                }
                            }

                            val elapsed = System.currentTimeMillis() - startTime
                            touchPoint = null
                            rippleAlpha = 0f

                            if (maxPointers >= 2 && !isScrolling && twoFingerTravel <= twoFingerScrollThreshold && elapsed < 400L) {
                                currentOnTwoFingerTap()
                            } else if (maxPointers == 1 && !isDragging && singleTravel <= singleTapLimit && elapsed < 260L) {
                                currentOnTap()
                            }
                        }
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val cols = 4
                    val rows = 3
                    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 7f), 0f)

                    for (i in 1 until cols) {
                        val x = w * (i / cols.toFloat())
                        drawLine(
                            color = theme.gridLineColor.copy(alpha = 0.55f),
                            start = Offset(x, 12.dp.toPx()),
                            end = Offset(x, h - 12.dp.toPx()),
                            strokeWidth = 0.9.dp.toPx(),
                            pathEffect = dashEffect
                        )
                    }
                    for (j in 1 until rows) {
                        val y = h * (j / rows.toFloat())
                        drawLine(
                            color = theme.gridLineColor.copy(alpha = 0.55f),
                            start = Offset(12.dp.toPx(), y),
                            end = Offset(w - 12.dp.toPx(), y),
                            strokeWidth = 0.9.dp.toPx(),
                            pathEffect = dashEffect
                        )
                    }

                    // Etched precision calibration ticks along bottom rim
                    val tickCount = 24
                    for (t in 2 until tickCount - 1) {
                        val tx = w * (t / tickCount.toFloat())
                        val tickH = if (t % 4 == 0) 6.dp.toPx() else 3.dp.toPx()
                        drawLine(
                            color = theme.textSecondary.copy(alpha = 0.25f),
                            start = Offset(tx, h - tickH - 3.dp.toPx()),
                            end = Offset(tx, h - 3.dp.toPx()),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    // Center machined calibration reticle (expands with Sniper 0.25x ring)
                    val center = Offset(w / 2f, h / 2f)
                    drawCircle(
                        color = theme.accentPrimary.copy(alpha = if (sniperModeEnabled) 0.28f else 0.14f),
                        radius = (if (sniperModeEnabled) 32.dp else 22.dp).toPx(),
                        center = center
                    )
                    drawCircle(
                        color = theme.accentPrimary.copy(alpha = if (sniperModeEnabled) 0.72f else 0.35f),
                        radius = (if (sniperModeEnabled) 4.5.dp else 3.dp).toPx(),
                        center = center
                    )

                    val tp = touchPoint
                    if (tp != null && rippleAlpha > 0f) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    theme.accentPrimary.copy(alpha = rippleAlpha * 0.52f),
                                    Color.Transparent
                                ),
                                center = tp,
                                radius = 52.dp.toPx()
                            ),
                            center = tp,
                            radius = 52.dp.toPx()
                        )
                        drawCircle(
                            color = theme.accentSecondary.copy(alpha = 0.85f),
                            radius = 6.dp.toPx(),
                            center = tp
                        )
                    }
                }
            }

            // Compact top overlay row inside the recessed slate pad
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 7.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .height(24.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(theme.textPrimary.copy(alpha = 0.08f))
                            .border(
                                1.dp,
                                Brush.verticalGradient(
                                    listOf(Color.White.copy(alpha = 0.32f), Color.Black.copy(alpha = 0.55f))
                                ),
                                RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.TouchApp,
                            contentDescription = null,
                            tint = theme.accentPrimary,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = stringResource(R.string.label_touchpad),
                            style = MaterialTheme.typography.labelSmall,
                            color = theme.textPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    // Physical Illuminated Sniper 0.25x Hardware Switch
                    val sniperInteraction = remember { MutableInteractionSource() }
                    val sniperPressed by sniperInteraction.collectIsPressedAsState()
                    Row(
                        modifier = Modifier
                            .height(24.dp)
                            .graphicsLayer {
                                translationY = if (sniperPressed) 1.5.dp.toPx() else 0f
                            }
                            .drawBehind {
                                if (!sniperPressed) {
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
                                        sniperPressed && sniperModeEnabled -> listOf(theme.accentPrimary.copy(alpha = 0.16f), theme.accentPrimary.copy(alpha = 0.36f))
                                        sniperPressed -> listOf(theme.textPrimary.copy(alpha = 0.05f), theme.textPrimary.copy(alpha = 0.18f))
                                        sniperModeEnabled -> listOf(theme.accentPrimary.copy(alpha = 0.36f), theme.accentPrimary.copy(alpha = 0.16f))
                                        else -> listOf(theme.textPrimary.copy(alpha = 0.14f), theme.textPrimary.copy(alpha = 0.05f))
                                    }
                                )
                            )
                            .border(
                                width = if (sniperModeEnabled || sniperPressed) 1.3.dp else 1.dp,
                                brush = Brush.verticalGradient(
                                    if (sniperPressed) {
                                        listOf(
                                            Color.Black.copy(alpha = 0.72f),
                                            if (sniperModeEnabled) theme.accentPrimary else theme.glassSpecularTop.copy(alpha = 0.65f)
                                        )
                                    } else {
                                        listOf(
                                            if (sniperModeEnabled) theme.accentPrimary else theme.glassSpecularTop.copy(alpha = 0.65f),
                                            Color.Black.copy(alpha = 0.65f)
                                        )
                                    }
                                ),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable(
                                interactionSource = sniperInteraction,
                                indication = null,
                                onClick = onToggleSniperMode
                            )
                            .padding(horizontal = 8.dp)
                            .testTag("sniper_mode_toggle_pill"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        SkeuomorphicLedDot(
                            color = theme.accentPrimary,
                            isLit = sniperModeEnabled,
                            size = 7.dp
                        )
                        Icon(
                            imageVector = Icons.Default.CenterFocusStrong,
                            contentDescription = "Toggle Precision Sniper 0.25x Mode",
                            tint = if (sniperModeEnabled) theme.accentPrimary else theme.textSecondary,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = if (sniperModeEnabled) "Sniper 0.25x ON" else "Sniper 0.25x",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (sniperModeEnabled) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (sniperModeEnabled) theme.accentPrimary else theme.textPrimary,
                            maxLines = 1
                        )
                    }
                }

                Text(
                    text = "2-Finger Tap: Keyboard  •  2-Finger Swipe: Scroll",
                    style = MaterialTheme.typography.labelSmall,
                    color = theme.textSecondary.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun LeftClickGlassButton(
    theme: AirKeyThemeStyle,
    glowIntensity: Float,
    onPressDown: () -> Unit,
    onPressUp: () -> Unit,
    modifier: Modifier = Modifier
) {
    var pressed by remember { mutableStateOf(false) }
    val currentDown by rememberUpdatedState(onPressDown)
    val currentUp by rememberUpdatedState(onPressUp)

    DisposableEffect(Unit) {
        onDispose {
            if (pressed) {
                pressed = false
                currentUp()
            }
        }
    }

    // Physical sculpted 3D mouse paddle key with genuine press plunge
    LiquidGlassPanel(
        theme = theme,
        glowIntensity = glowIntensity,
        cornerRadius = 14.dp,
        isHighlighted = pressed,
        isPressed = pressed,
        surfaceColor = if (pressed) theme.keycapPressed else theme.glassSurface,
        contentAlignment = Alignment.Center,
        modifier = modifier
            .graphicsLayer {
                translationY = if (pressed) 2.dp.toPx() else 0f
            }
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    pressed = true
                    currentDown()
                    try {
                        while (true) {
                            val event = awaitPointerEvent()
                            if (event.changes.none { it.pressed }) {
                                break
                            }
                        }
                    } finally {
                        if (pressed) {
                            pressed = false
                            currentUp()
                        }
                    }
                }
            }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            SkeuomorphicLedDot(
                color = theme.accentPrimary,
                isLit = pressed,
                size = 7.dp
            )
            Icon(
                imageVector = Icons.Default.AdsClick,
                contentDescription = stringResource(R.string.label_left_click),
                tint = theme.accentPrimary,
                modifier = Modifier.size(17.dp)
            )
            Text(
                text = stringResource(R.string.label_left_click),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = theme.textPrimary,
                maxLines = 1
            )
            // Subtle machined tactile grip ridges
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                repeat(3) {
                    Box(
                        modifier = Modifier
                            .width(2.dp)
                            .height(10.dp)
                            .clip(RoundedCornerShape(1.dp))
                            .background(theme.textSecondary.copy(alpha = 0.25f))
                    )
                }
            }
        }
    }
}

@Composable
private fun MiddleScrollGlassButton(
    theme: AirKeyThemeStyle,
    glowIntensity: Float,
    onMiddleClick: () -> Unit,
    onScrollWheel: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var pressed by remember { mutableStateOf(false) }
    var scrolling by remember { mutableStateOf(false) }
    val currentMiddleClick by rememberUpdatedState(onMiddleClick)
    val currentScroll by rememberUpdatedState(onScrollWheel)

    // Physical knurled scroll wheel & middle-click switch
    LiquidGlassPanel(
        theme = theme,
        glowIntensity = glowIntensity,
        cornerRadius = 14.dp,
        isHighlighted = pressed || scrolling,
        isPressed = pressed,
        surfaceColor = if (pressed) theme.keycapPressed else theme.glassSecondarySurface,
        contentAlignment = Alignment.Center,
        modifier = modifier
            .graphicsLayer {
                translationY = if (pressed) 2.dp.toPx() else 0f
            }
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    pressed = true
                    scrolling = false
                    var travel = 0f
                    var cancelled = false
                    val slop = viewConfiguration.touchSlop * 0.65f
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id }
                        if (change == null || !change.pressed) {
                            break
                        }
                        val delta = change.position - change.previousPosition
                        travel += delta.getDistance()
                        if (travel > slop) {
                            scrolling = true
                        }
                        if (scrolling && (delta.x != 0f || delta.y != 0f)) {
                            currentScroll(delta.x * 1.35f, delta.y * 1.35f)
                            change.consume()
                        }
                        if (!scrolling && (
                            change.position.x < -10f || change.position.y < -10f ||
                                change.position.x > size.width + 10f || change.position.y > size.height + 10f
                            )
                        ) {
                            cancelled = true
                        }
                    }
                    val wasScrolling = scrolling
                    pressed = false
                    scrolling = false
                    if (!wasScrolling && !cancelled) {
                        currentMiddleClick()
                    }
                }
            }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 6.dp)
        ) {
            SkeuomorphicRecessedWell(
                theme = theme,
                cornerRadius = 6.dp,
                modifier = Modifier
                    .width(22.dp)
                    .height(26.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(2.5.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    repeat(5) { idx ->
                        Box(
                            modifier = Modifier
                                .width(14.dp)
                                .height(2.dp)
                                .clip(RoundedCornerShape(1.dp))
                                .background(
                                    if (scrolling || idx == 2) theme.accentPrimary.copy(alpha = 0.85f)
                                    else theme.textSecondary.copy(alpha = 0.45f)
                                )
                        )
                    }
                }
            }
            Text(
                text = if (scrolling) "SCROLLING" else "MID / SCROLL",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (scrolling) theme.accentPrimary else theme.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun RightClickGlassButton(
    theme: AirKeyThemeStyle,
    glowIntensity: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var pressed by remember { mutableStateOf(false) }
    val currentClick by rememberUpdatedState(onClick)

    LiquidGlassPanel(
        theme = theme,
        glowIntensity = glowIntensity,
        cornerRadius = 14.dp,
        isHighlighted = pressed,
        isPressed = pressed,
        surfaceColor = if (pressed) theme.keycapPressed else theme.glassSurface,
        contentAlignment = Alignment.Center,
        modifier = modifier
            .graphicsLayer {
                translationY = if (pressed) 2.dp.toPx() else 0f
            }
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    pressed = true
                    var cancelled = false
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id }
                        if (change == null || !change.pressed) {
                            break
                        }
                        if (change.position.x < 0f || change.position.y < 0f ||
                            change.position.x > size.width || change.position.y > size.height
                        ) {
                            cancelled = true
                        }
                    }
                    pressed = false
                    if (!cancelled) {
                        currentClick()
                    }
                }
            }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                repeat(3) {
                    Box(
                        modifier = Modifier
                            .width(2.dp)
                            .height(10.dp)
                            .clip(RoundedCornerShape(1.dp))
                            .background(theme.textSecondary.copy(alpha = 0.25f))
                    )
                }
            }
            Icon(
                imageVector = Icons.Default.TouchApp,
                contentDescription = stringResource(R.string.label_right_click),
                tint = theme.accentSecondary,
                modifier = Modifier.size(17.dp)
            )
            Text(
                text = stringResource(R.string.label_right_click),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = theme.textPrimary,
                maxLines = 1
            )
            SkeuomorphicLedDot(
                color = theme.accentSecondary,
                isLit = pressed,
                size = 7.dp
            )
        }
    }
}

@Composable
private fun ShortcutGlassPill(
    shortcut: WindowsShortcut,
    index: Int,
    theme: AirKeyThemeStyle,
    glowIntensity: Float,
    isHeld: Boolean,
    onTap: (WindowsShortcut) -> Unit,
    onLongPressStart: (WindowsShortcut) -> Unit,
    onLongPressEnd: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val currentOnTap by rememberUpdatedState(onTap)
    val currentOnLongStart by rememberUpdatedState(onLongPressStart)
    val currentOnLongEnd by rememberUpdatedState(onLongPressEnd)

    var longPressActive by remember { mutableStateOf(false) }

    DisposableEffect(shortcut.id) {
        onDispose {
            if (longPressActive) {
                longPressActive = false
                currentOnLongEnd()
            }
        }
    }

    val pillColor = theme.pillColors[index % theme.pillColors.size]
    val active = isHeld || longPressActive

    LiquidGlassPanel(
        theme = theme,
        glowIntensity = glowIntensity * 0.65f,
        cornerRadius = 12.dp,
        isHighlighted = active,
        isPressed = active,
        surfaceColor = if (isHeld) theme.keycapPressed else pillColor,
        borderWidth = 1.2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .graphicsLayer {
                translationY = if (active) 1.5.dp.toPx() else 0f
            }
            .testTag("shortcut_pill_${shortcut.id}")
            .pointerInput(shortcut.id) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val downPos = down.position
                    var movedToScroll = false
                    var holdActivated = false
                    var releasedNormally = false

                    val holdJob: Job = coroutineScope.launch {
                        delay(320L)
                        holdActivated = true
                        longPressActive = true
                        currentOnLongStart(shortcut)
                    }

                    try {
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id }
                            if (change == null) {
                                break
                            }
                            if (!holdActivated &&
                                (change.isConsumed || (change.position - downPos).getDistance() > viewConfiguration.touchSlop)
                            ) {
                                movedToScroll = true
                                holdJob.cancel()
                                break
                            }
                            if (holdActivated) {
                                change.consume()
                            }
                            if (!change.pressed) {
                                releasedNormally = true
                                break
                            }
                        }
                    } finally {
                        holdJob.cancel()
                        if (holdActivated) {
                            longPressActive = false
                            currentOnLongEnd()
                        } else if (releasedNormally && !movedToScroll) {
                            currentOnTap(shortcut)
                        }
                    }
                }
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp),
                modifier = Modifier.weight(1f)
            ) {
                // Recessed metallic keycap socket for shortcut icon
                SkeuomorphicRecessedWell(
                    theme = theme,
                    cornerRadius = 9.dp,
                    modifier = Modifier.size(30.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = shortcutIconFor(shortcut.iconType),
                        contentDescription = shortcut.title,
                        tint = theme.accentPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = shortcut.label,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = theme.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Text(
                text = shortcut.title,
                style = MaterialTheme.typography.labelSmall,
                color = theme.textSecondary.copy(alpha = 0.85f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

fun shortcutIconFor(type: ShortcutIconType): ImageVector = when (type) {
    ShortcutIconType.COPY -> Icons.Default.ContentCopy
    ShortcutIconType.PASTE -> Icons.Default.ContentPaste
    ShortcutIconType.CUT -> Icons.Default.ContentCut
    ShortcutIconType.UNDO -> Icons.AutoMirrored.Filled.Undo
    ShortcutIconType.REDO -> Icons.AutoMirrored.Filled.Redo
    ShortcutIconType.SELECT_ALL -> Icons.Default.SelectAll
    ShortcutIconType.SAVE -> Icons.Default.Save
    ShortcutIconType.SWITCH_WINDOW -> Icons.Default.FlipToFront
    ShortcutIconType.FIND -> Icons.Default.Search
    ShortcutIconType.CLOSE_TAB -> Icons.Default.Close
    ShortcutIconType.NEW_TAB -> Icons.Default.BookmarkAdd
    ShortcutIconType.REOPEN_TAB -> Icons.Default.Restore
    ShortcutIconType.DESKTOP -> Icons.Default.DesktopWindows
    ShortcutIconType.EXPLORER -> Icons.Default.FolderOpen
    ShortcutIconType.LOCK -> Icons.Default.Lock
    ShortcutIconType.SCREENSHOT -> Icons.Default.ScreenshotMonitor
    ShortcutIconType.CLOSE_APP -> Icons.Default.PowerSettingsNew
    ShortcutIconType.TASK_MANAGER -> Icons.Default.Memory
    ShortcutIconType.SECURITY -> Icons.Default.Security
    ShortcutIconType.RUN -> Icons.Default.PlayArrow
    ShortcutIconType.SETTINGS -> Icons.Default.Settings
    ShortcutIconType.TASK_VIEW -> Icons.Default.ViewCarousel
    ShortcutIconType.CLIPBOARD_HISTORY -> Icons.Default.History
    ShortcutIconType.RENAME -> Icons.Default.DriveFileRenameOutline
    ShortcutIconType.REFRESH -> Icons.Default.Refresh
    ShortcutIconType.PRINT_SCREEN -> Icons.Default.PhotoCamera
}

@Composable
private fun ContextMenuNavigatorBar(
    theme: AirKeyThemeStyle,
    glowIntensity: Float,
    onUp: () -> Unit,
    onDown: () -> Unit,
    onSubmenu: () -> Unit,
    onConfirmOk: () -> Unit,
    onCancelEsc: () -> Unit,
    onQuickAction: (ContextMenuQuickAction) -> Unit,
    onDismissOverlay: () -> Unit
) {
    LiquidGlassPanel(
        theme = theme,
        glowIntensity = (glowIntensity * 1.15f).coerceAtMost(1.45f),
        cornerRadius = 16.dp,
        isHighlighted = true,
        showCornerScrews = true,
        surfaceColor = if (theme.isLight) Color(0xEEFFFFFF) else Color(0xEC0D111A),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("context_menu_navigator_bar")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 9.dp, vertical = 7.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            // Row 1: Primary Hardware D-Pad + OK / Esc + Quick Dismiss
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(end = 2.dp)
                ) {
                    SkeuomorphicLedDot(
                        color = theme.accentSecondary,
                        isLit = true,
                        size = 7.dp
                    )
                    Text(
                        text = "Menu",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = theme.accentSecondary,
                        maxLines = 1
                    )
                }

                ContextNavKeyButton(
                    label = "Up",
                    icon = Icons.Default.KeyboardArrowUp,
                    contentDescription = "Move up in right-click menu",
                    theme = theme,
                    accent = theme.accentPrimary,
                    onClick = onUp,
                    testTag = "ctx_nav_up",
                    modifier = Modifier.weight(1f)
                )
                ContextNavKeyButton(
                    label = "Down",
                    icon = Icons.Default.KeyboardArrowDown,
                    contentDescription = "Move down in right-click menu",
                    theme = theme,
                    accent = theme.accentPrimary,
                    onClick = onDown,
                    testTag = "ctx_nav_down",
                    modifier = Modifier.weight(1f)
                )
                ContextNavKeyButton(
                    label = "Sub",
                    icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Expand submenu",
                    theme = theme,
                    accent = theme.accentSecondary,
                    onClick = onSubmenu,
                    testTag = "ctx_nav_right",
                    modifier = Modifier.weight(1f)
                )
                ContextNavKeyButton(
                    label = "OK",
                    icon = Icons.Default.Check,
                    contentDescription = "Confirm selected context item",
                    theme = theme,
                    accent = theme.accentPrimary,
                    emphasize = true,
                    onClick = onConfirmOk,
                    testTag = "ctx_nav_ok",
                    modifier = Modifier.weight(1.05f)
                )
                ContextNavKeyButton(
                    label = "Esc",
                    icon = Icons.Default.Close,
                    contentDescription = "Close right-click menu",
                    theme = theme,
                    accent = Color(0xFFFF5C77),
                    onClick = onCancelEsc,
                    testTag = "ctx_nav_esc",
                    modifier = Modifier.weight(0.95f)
                )
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(theme.textPrimary.copy(alpha = 0.08f))
                        .border(1.dp, theme.textSecondary.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
                        .clickable(onClick = onDismissOverlay)
                        .testTag("ctx_nav_hide"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Hide menu navigator overlay",
                        tint = theme.textSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            // Row 2: Common Windows Context Actions inside Recessed Key Strip
            SkeuomorphicRecessedWell(
                theme = theme,
                cornerRadius = 10.dp,
                fillColor = if (theme.isLight) Color(0x38D5D2E4) else Color(0x6E06080D),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 4.dp, vertical = 3.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ContextMenuQuickAction.entries.forEach { action ->
                        val actionIcon = when (action) {
                            ContextMenuQuickAction.OPEN -> Icons.Default.FolderOpen
                            ContextMenuQuickAction.RENAME -> Icons.Default.DriveFileRenameOutline
                            ContextMenuQuickAction.COPY -> Icons.Default.ContentCopy
                            ContextMenuQuickAction.CUT -> Icons.Default.ContentCut
                            ContextMenuQuickAction.DELETE -> Icons.Default.Delete
                            ContextMenuQuickAction.PROPERTIES -> Icons.Default.Info
                        }
                        val actionTint = when (action) {
                            ContextMenuQuickAction.DELETE -> Color(0xFFFF6B81)
                            ContextMenuQuickAction.OPEN -> theme.accentPrimary
                            else -> theme.accentSecondary
                        }
                        ContextQuickActionChip(
                            label = action.label,
                            icon = actionIcon,
                            tint = actionTint,
                            theme = theme,
                            onClick = { onQuickAction(action) },
                            testTag = "ctx_quick_${action.id}"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ContextNavKeyButton(
    label: String,
    icon: ImageVector,
    contentDescription: String,
    theme: AirKeyThemeStyle,
    accent: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
    emphasize: Boolean = false
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    Row(
        modifier = modifier
            .height(36.dp)
            .graphicsLayer {
                translationY = if (pressed) 1.5.dp.toPx() else 0f
            }
            .drawBehind {
                if (!pressed) {
                    drawRoundRect(
                        color = Color.Black.copy(alpha = if (theme.isLight) 0.22f else 0.55f),
                        topLeft = Offset(0f, 1.8.dp.toPx()),
                        size = Size(size.width, size.height),
                        cornerRadius = CornerRadius(9.dp.toPx(), 9.dp.toPx())
                    )
                }
            }
            .clip(RoundedCornerShape(9.dp))
            .background(
                Brush.verticalGradient(
                    when {
                        pressed -> listOf(accent.copy(alpha = 0.12f), accent.copy(alpha = 0.36f))
                        emphasize -> listOf(accent.copy(alpha = 0.38f), accent.copy(alpha = 0.16f))
                        else -> listOf(accent.copy(alpha = 0.24f), accent.copy(alpha = 0.09f))
                    }
                )
            )
            .border(
                width = if (emphasize || pressed) 1.3.dp else 1.dp,
                brush = Brush.verticalGradient(
                    if (pressed) {
                        listOf(Color.Black.copy(alpha = 0.72f), accent.copy(alpha = 0.75f))
                    } else {
                        listOf(theme.glassSpecularTop.copy(alpha = 0.8f), accent.copy(alpha = 0.48f), Color.Black.copy(alpha = 0.65f))
                    }
                ),
                shape = RoundedCornerShape(9.dp)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 6.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = accent,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (emphasize) FontWeight.Bold else FontWeight.SemiBold
            ),
            color = theme.textPrimary,
            maxLines = 1
        )
    }
}

@Composable
private fun ContextQuickActionChip(
    label: String,
    icon: ImageVector,
    tint: Color,
    theme: AirKeyThemeStyle,
    onClick: () -> Unit,
    testTag: String
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    Row(
        modifier = Modifier
            .height(29.dp)
            .graphicsLayer {
                translationY = if (pressed) 1.dp.toPx() else 0f
            }
            .clip(RoundedCornerShape(7.dp))
            .background(
                Brush.verticalGradient(
                    if (pressed) {
                        listOf(tint.copy(alpha = 0.10f), tint.copy(alpha = 0.30f))
                    } else {
                        listOf(tint.copy(alpha = 0.22f), tint.copy(alpha = 0.08f))
                    }
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    if (pressed) listOf(Color.Black.copy(alpha = 0.7f), tint.copy(alpha = 0.55f))
                    else listOf(theme.glassSpecularTop.copy(alpha = 0.68f), Color.Black.copy(alpha = 0.6f))
                ),
                shape = RoundedCornerShape(7.dp)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 8.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = theme.textPrimary,
            maxLines = 1
        )
    }
}
