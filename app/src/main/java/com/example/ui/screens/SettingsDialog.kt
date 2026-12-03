package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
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
import com.example.ui.theme.AirKeyThemeStyle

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
    httpServerUrl: String?,
    pcServerStatusMessage: String?,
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
    onToggleWifiHttpServer: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var hostnameInput by remember(settings.preferredHostname) { mutableStateOf(settings.preferredHostname) }
    var ipInput by remember(settings.ipAddress) { mutableStateOf(settings.ipAddress) }
    var portInput by remember(settings.port) { mutableStateOf(settings.port.toString()) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.58f))
                .padding(horizontal = 20.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            LiquidGlassPanel(
                theme = theme,
                glowIntensity = settings.glowIntensity,
                cornerRadius = 24.dp,
                surfaceColor = if (theme.isLight) Color(0xF2FFFFFF) else Color(0xEC0E1016),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("settings_dialog_panel")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp)
                ) {
                    // Header + 4 Landscape Tabs + Close Button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = null,
                                tint = theme.accentPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "AirKey Settings",
                                style = MaterialTheme.typography.titleMedium,
                                color = theme.textPrimary
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            SettingsTabChip(
                                title = "Connection",
                                selected = selectedTab == 0,
                                theme = theme,
                                onClick = { selectedTab = 0 },
                                testTag = "settings_tab_connection"
                            )
                            SettingsTabChip(
                                title = "Touch & Sound",
                                selected = selectedTab == 1,
                                theme = theme,
                                onClick = { selectedTab = 1 },
                                testTag = "settings_tab_touch_sound"
                            )
                            SettingsTabChip(
                                title = "Themes (11)",
                                selected = selectedTab == 2,
                                theme = theme,
                                onClick = { selectedTab = 2 },
                                testTag = "settings_tab_themes"
                            )
                            SettingsTabChip(
                                title = "Shortcuts & PC",
                                selected = selectedTab == 3,
                                theme = theme,
                                onClick = { selectedTab = 3 },
                                testTag = "settings_tab_shortcuts_pc"
                            )
                        }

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

                    Spacer(modifier = Modifier.height(10.dp))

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
    Box(
        modifier = Modifier
            .height(36.dp)
            .clip(RoundedCornerShape(50))
            .background(
                if (selected) theme.accentPrimary.copy(alpha = 0.25f)
                else theme.textPrimary.copy(alpha = 0.06f)
            )
            .border(
                width = 1.dp,
                color = if (selected) theme.accentPrimary else theme.textSecondary.copy(alpha = 0.25f),
                shape = RoundedCornerShape(50)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) theme.accentPrimary else theme.textSecondary,
            maxLines = 1
        )
    }
}
