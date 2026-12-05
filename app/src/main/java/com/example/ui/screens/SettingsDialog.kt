package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Build
import android.view.ViewGroup
import android.view.WindowManager
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.example.R
import com.example.model.AirKeySettings
import com.example.model.BondedBtDevice
import com.example.model.ConnectionDiagnostics
import com.example.model.ConnectionMode
import com.example.model.ConnectionState
import com.example.model.DiscoveredLaptop
import com.example.model.MechanicalSoundProfile
import com.example.model.ShortcutProfile
import com.example.model.WindowsShortcut
import com.example.ui.components.LiquidGlassPanel
import com.example.ui.components.SkeuomorphicLedDot
import com.example.ui.components.SkeuomorphicRecessedWell
import com.example.ui.theme.AirKeyThemeStyle

private data class SettingsTabMeta(
    val title: String,
    val testTag: String
)

@Composable
fun SettingsDialog(
    theme: AirKeyThemeStyle,
    settings: AirKeySettings,
    connectionState: ConnectionState,
    diagnostics: ConnectionDiagnostics,
    discoveredLaptops: List<DiscoveredLaptop>,
    isScanningWifi: Boolean,
    bondedBtDevices: List<BondedBtDevice>,
    btStatusHint: String,
    hasBluetoothPermissions: Boolean,
    activeShortcutProfile: ShortcutProfile,
    shortcuts: List<WindowsShortcut>,
    hasCustomBackground: Boolean,
    founderPhotoBitmap: Bitmap?,
    hasCustomFounderPhoto: Boolean,
    httpServerUrl: String?,
    pcServerStatusMessage: String?,
    initialTab: Int = 0,
    onDismiss: () -> Unit,
    onSwitchConnectionMode: (ConnectionMode) -> Unit,
    onRunWifiDiscovery: () -> Unit,
    onRunLatencyProbe: () -> Unit,
    onSelectDiscoveredLaptop: (DiscoveredLaptop) -> Unit,
    onConnectManualWifi: (String, Int, String) -> Unit,
    onDisconnect: () -> Unit,
    onRequestBluetoothPermissions: () -> Unit,
    onOpenSystemBluetoothSettings: () -> Unit,
    onRefreshBluetoothDevices: () -> Unit,
    onConnectBluetoothHost: (String) -> Unit,
    onSensitivityChange: (Float) -> Unit,
    onSniperModeChange: (Boolean) -> Unit,
    onScrollSpeedChange: (Float) -> Unit,
    onGlowIntensityChange: (Float) -> Unit,
    onHapticsChange: (Boolean) -> Unit,
    onSoundProfileChange: (MechanicalSoundProfile) -> Unit,
    onSoundVolumeChange: (Float) -> Unit,
    onKeyUpSoundChange: (Boolean) -> Unit,
    onPreviewSound: () -> Unit,
    onSelectTheme: (String) -> Unit,
    onClearCustomBackground: () -> Unit,
    onSelectShortcutProfile: (ShortcutProfile) -> Unit,
    onMoveShortcutUp: (String) -> Unit,
    onMoveShortcutDown: (String) -> Unit,
    onPinShortcutTop: (String) -> Unit,
    onResetShortcutsOrder: () -> Unit,
    onDownloadAllPcFiles: () -> Unit,
    onDownloadPyOnly: () -> Unit,
    onDownloadBatOnly: () -> Unit,
    onSharePcFiles: () -> Unit,
    onToggleWifiHttpServer: () -> Unit,
    onPickFounderPhotoUri: (Uri) -> Unit,
    onResetFounderPhoto: () -> Unit
) {
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 5)) }
    var hostnameInput by remember(settings.preferredHostname) { mutableStateOf(settings.preferredHostname) }
    var ipInput by remember(settings.ipAddress) { mutableStateOf(settings.ipAddress) }
    var portInput by remember(settings.port) { mutableStateOf(settings.port.toString()) }

    val tabManualTitle = stringResource(R.string.tab_user_manual)
    val tabAboutTitle = stringResource(R.string.tab_founder_about)
    val tabs = remember(tabManualTitle, tabAboutTitle) {
        listOf(
            SettingsTabMeta("Connection", "settings_tab_connection"),
            SettingsTabMeta("Touch & Sound", "settings_tab_touch_sound"),
            SettingsTabMeta("Themes (11)", "settings_tab_themes"),
            SettingsTabMeta("Shortcuts & PC", "settings_tab_shortcuts_pc"),
            SettingsTabMeta(tabManualTitle, "settings_tab_user_manual"),
            SettingsTabMeta(tabAboutTitle, "settings_tab_founder_qubit")
        )
    }
    val tabListState = rememberLazyListState()
    LaunchedEffect(selectedTab) {
        tabListState.animateScrollToItem(selectedTab)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        val dialogWindow = (LocalView.current.parent as? DialogWindowProvider)?.window
        SideEffect {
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

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.58f))
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            LiquidGlassPanel(
                theme = theme,
                glowIntensity = settings.glowIntensity,
                cornerRadius = 24.dp,
                showCornerScrews = true,
                surfaceColor = if (theme.isLight) Color(0xF2FFFFFF) else Color(0xEC0E1016),
                modifier = Modifier
                    .fillMaxWidth(0.96f)
                    .fillMaxHeight(0.94f)
                    .widthIn(max = 1040.dp)
                    .testTag("settings_dialog_panel")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    // Slim Title Bar + Full-Width Recessed Skeuomorphic Tab Rail (prevents clipping in landscape)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            SkeuomorphicRecessedWell(
                                theme = theme,
                                cornerRadius = 9.dp,
                                fillColor = theme.accentPrimary.copy(alpha = 0.16f),
                                modifier = Modifier.size(30.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Tune,
                                    contentDescription = null,
                                    tint = theme.accentPrimary,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                            Text(
                                text = "AirKey Settings",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = theme.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Tactile Metallic Qubit Developer Nameplate Badge (jumps directly to About · Qubit)
                        val qubitInteraction = remember { MutableInteractionSource() }
                        val qubitPressed by qubitInteraction.collectIsPressedAsState()
                        Row(
                            modifier = Modifier
                                .height(30.dp)
                                .offset(y = if (qubitPressed) 1.dp else 0.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(
                                    Brush.verticalGradient(
                                        if (qubitPressed) listOf(theme.accentSecondary.copy(alpha = 0.12f), theme.accentSecondary.copy(alpha = 0.30f))
                                        else listOf(theme.accentSecondary.copy(alpha = 0.24f), theme.accentSecondary.copy(alpha = 0.08f))
                                    )
                                )
                                .border(
                                    width = 1.dp,
                                    brush = Brush.verticalGradient(
                                        if (qubitPressed) listOf(Color.Black.copy(alpha = 0.7f), theme.accentSecondary.copy(alpha = 0.7f))
                                        else listOf(theme.accentSecondary.copy(alpha = 0.75f), Color.Black.copy(alpha = 0.65f))
                                    ),
                                    shape = RoundedCornerShape(9.dp)
                                )
                                .clickable(
                                    interactionSource = qubitInteraction,
                                    indication = null
                                ) { selectedTab = 5 }
                                .padding(horizontal = 10.dp)
                                .testTag("settings_header_qubit_pill"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            SkeuomorphicLedDot(
                                color = theme.accentSecondary,
                                isLit = selectedTab == 5,
                                size = 6.dp
                            )
                            Text(
                                text = "${stringResource(R.string.brand_company_name)} • ${stringResource(R.string.brand_developer_credit)}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = theme.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("close_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close Settings",
                                tint = theme.textPrimary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Full-width recessed hardware channel for all 6 Settings tabs
                    SkeuomorphicRecessedWell(
                        theme = theme,
                        cornerRadius = 13.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        LazyRow(
                            state = tabListState,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp, vertical = 4.dp)
                                .testTag("settings_tabs_row"),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            contentPadding = PaddingValues(horizontal = 2.dp)
                        ) {
                            itemsIndexed(tabs) { index, tab ->
                                SettingsTabChip(
                                    title = tab.title,
                                    selected = selectedTab == index,
                                    theme = theme,
                                    onClick = { selectedTab = index },
                                    testTag = tab.testTag
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        when (selectedTab) {
                            0 -> ConnectionTabContent(
                            theme = theme,
                            settings = settings,
                            connectionState = connectionState,
                            diagnostics = diagnostics,
                            discoveredLaptops = discoveredLaptops,
                            isScanningWifi = isScanningWifi,
                            bondedBtDevices = bondedBtDevices,
                            btStatusHint = btStatusHint,
                            hasBluetoothPermissions = hasBluetoothPermissions,
                            hostnameInput = hostnameInput,
                            ipInput = ipInput,
                            portInput = portInput,
                            onHostnameChange = { hostnameInput = it },
                            onIpChange = { ipInput = it },
                            onPortChange = { portInput = it.filter { ch -> ch.isDigit() } },
                            onSwitchConnectionMode = onSwitchConnectionMode,
                            onRunWifiDiscovery = onRunWifiDiscovery,
                            onRunLatencyProbe = onRunLatencyProbe,
                            onSelectDiscoveredLaptop = onSelectDiscoveredLaptop,
                            onConnectManualWifi = {
                                val parsedPort = portInput.toIntOrNull()?.coerceIn(1, 65535) ?: 8765
                                onConnectManualWifi(ipInput, parsedPort, hostnameInput)
                            },
                            onDisconnect = onDisconnect,
                            onRequestBluetoothPermissions = onRequestBluetoothPermissions,
                            onOpenSystemBluetoothSettings = onOpenSystemBluetoothSettings,
                            onRefreshBluetoothDevices = onRefreshBluetoothDevices,
                            onConnectBluetoothHost = onConnectBluetoothHost
                        )

                        1 -> TouchAndSoundTabContent(
                            theme = theme,
                            settings = settings,
                            onSensitivityChange = onSensitivityChange,
                            onSniperModeChange = onSniperModeChange,
                            onScrollSpeedChange = onScrollSpeedChange,
                            onGlowIntensityChange = onGlowIntensityChange,
                            onHapticsChange = onHapticsChange,
                            onSoundProfileChange = onSoundProfileChange,
                            onSoundVolumeChange = onSoundVolumeChange,
                            onKeyUpSoundChange = onKeyUpSoundChange,
                            onPreviewSound = onPreviewSound
                        )

                        2 -> ThemesSelectorTabContent(
                            activeTheme = theme,
                            hasCustomBackground = hasCustomBackground,
                            onSelectTheme = onSelectTheme,
                            onClearCustomBackground = onClearCustomBackground
                        )

                        3 -> ShortcutsAndPcServerTabContent(
                            theme = theme,
                            activeShortcutProfile = activeShortcutProfile,
                            shortcuts = shortcuts,
                            httpServerUrl = httpServerUrl,
                            pcServerStatusMessage = pcServerStatusMessage,
                            onSelectShortcutProfile = onSelectShortcutProfile,
                            onMoveUp = onMoveShortcutUp,
                            onMoveDown = onMoveShortcutDown,
                            onPinTop = onPinShortcutTop,
                            onResetDefault = onResetShortcutsOrder,
                            onDownloadAllPcFiles = onDownloadAllPcFiles,
                            onDownloadPyOnly = onDownloadPyOnly,
                            onDownloadBatOnly = onDownloadBatOnly,
                            onSharePcFiles = onSharePcFiles,
                            onToggleWifiHttpServer = onToggleWifiHttpServer
                        )

                        4 -> UserManualTabContent(
                            theme = theme,
                            onJumpToFounderTab = { selectedTab = 5 },
                            onJumpToShortcutsPcTab = { selectedTab = 3 }
                        )

                            5 -> FounderAndCompanyTabContent(
                                theme = theme,
                                founderPhotoBitmap = founderPhotoBitmap,
                                hasCustomFounderPhoto = hasCustomFounderPhoto,
                                onPickFounderPhotoUri = onPickFounderPhotoUri,
                                onResetFounderPhoto = onResetFounderPhoto,
                                onOpenUserManual = { selectedTab = 4 }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsTabChip(
    title: String,
    selected: Boolean,
    theme: AirKeyThemeStyle,
    onClick: () -> Unit,
    testTag: String
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    Box(
        modifier = Modifier
            .height(33.dp)
            .offset(y = if (pressed) 1.5.dp else 0.dp)
            .drawBehind {
                if (!pressed && selected) {
                    drawRoundRect(
                        color = Color.Black.copy(alpha = if (theme.isLight) 0.2f else 0.45f),
                        topLeft = Offset(0f, 1.5.dp.toPx()),
                        size = Size(size.width, size.height),
                        cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                    )
                }
            }
            .clip(RoundedCornerShape(10.dp))
            .background(
                Brush.verticalGradient(
                    when {
                        pressed -> listOf(theme.accentPrimary.copy(alpha = 0.14f), theme.accentPrimary.copy(alpha = 0.34f))
                        selected -> listOf(theme.accentPrimary.copy(alpha = 0.36f), theme.accentPrimary.copy(alpha = 0.14f))
                        else -> listOf(theme.textPrimary.copy(alpha = 0.12f), theme.textPrimary.copy(alpha = 0.04f))
                    }
                )
            )
            .border(
                width = if (selected || pressed) 1.3.dp else 1.dp,
                brush = Brush.verticalGradient(
                    when {
                        pressed -> listOf(Color.Black.copy(alpha = 0.72f), theme.accentPrimary)
                        selected -> listOf(theme.accentPrimary, Color.Black.copy(alpha = 0.72f))
                        else -> listOf(theme.glassSpecularTop.copy(alpha = 0.55f), Color.Black.copy(alpha = 0.68f))
                    }
                ),
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 10.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            SkeuomorphicLedDot(
                color = theme.accentPrimary,
                isLit = selected,
                size = 6.dp
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (selected) theme.accentPrimary else theme.textSecondary,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}
