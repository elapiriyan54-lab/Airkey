package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.BluetoothConnected
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.LinkOff
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VerticalAlignTop
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiTethering
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AirKeySettings
import com.example.model.BondedBtDevice
import com.example.model.ConnectionDiagnostics
import com.example.model.ConnectionMode
import com.example.model.ConnectionState
import com.example.model.DiscoveredLaptop
import com.example.model.MechanicalSoundProfile
import com.example.model.ShortcutProfile
import com.example.model.WindowsShortcut
import com.example.ui.components.SkeuomorphicLedDot
import com.example.ui.components.SkeuomorphicRecessedWell
import com.example.ui.theme.AirKeyThemeStyle
import com.example.ui.theme.AirKeyThemes
import com.example.ui.theme.ThemeBackgroundEngine
import java.util.Locale

@Composable
internal fun ConnectionTabContent(
    theme: AirKeyThemeStyle,
    settings: AirKeySettings,
    connectionState: ConnectionState,
    diagnostics: ConnectionDiagnostics,
    discoveredLaptops: List<DiscoveredLaptop>,
    isScanningWifi: Boolean,
    bondedBtDevices: List<BondedBtDevice>,
    btStatusHint: String,
    hasBluetoothPermissions: Boolean,
    hostnameInput: String,
    ipInput: String,
    portInput: String,
    onHostnameChange: (String) -> Unit,
    onIpChange: (String) -> Unit,
    onPortChange: (String) -> Unit,
    onSwitchConnectionMode: (ConnectionMode) -> Unit,
    onRunWifiDiscovery: () -> Unit,
    onRunLatencyProbe: () -> Unit,
    onSelectDiscoveredLaptop: (DiscoveredLaptop) -> Unit,
    onConnectManualWifi: () -> Unit,
    onDisconnect: () -> Unit,
    onRequestBluetoothPermissions: () -> Unit,
    onOpenSystemBluetoothSettings: () -> Unit,
    onRefreshBluetoothDevices: () -> Unit,
    onConnectBluetoothHost: (String) -> Unit
) {
    val isConnected = connectionState is ConnectionState.Connected
    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = theme.accentPrimary,
        unfocusedBorderColor = theme.textSecondary.copy(alpha = 0.4f),
        focusedTextColor = theme.textPrimary,
        unfocusedTextColor = theme.textPrimary,
        focusedLabelColor = theme.accentPrimary,
        unfocusedLabelColor = theme.textSecondary
    )

    Column(modifier = Modifier.fillMaxSize()) {
        // Dual Mode Switcher inside Recessed Hardware Channel
        SkeuomorphicRecessedWell(
            theme = theme,
            cornerRadius = 14.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(5.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ConnectionMode.entries.forEach { mode ->
                    val active = settings.connectionMode == mode
                    val modeInteraction = remember { MutableInteractionSource() }
                    val modePressed by modeInteraction.collectIsPressedAsState()
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .offset(y = if (modePressed) 1.5.dp else 0.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                Brush.verticalGradient(
                                    when {
                                        modePressed -> listOf(theme.accentPrimary.copy(alpha = 0.14f), theme.accentPrimary.copy(alpha = 0.34f))
                                        active -> listOf(theme.accentPrimary.copy(alpha = 0.32f), theme.accentPrimary.copy(alpha = 0.14f))
                                        else -> listOf(theme.textPrimary.copy(alpha = 0.08f), Color.Transparent)
                                    }
                                )
                            )
                            .border(
                                width = if (active || modePressed) 1.3.dp else 0.9.dp,
                                brush = Brush.verticalGradient(
                                    when {
                                        modePressed -> listOf(Color.Black.copy(alpha = 0.72f), theme.accentPrimary)
                                        active -> listOf(theme.accentPrimary, Color.Black.copy(alpha = 0.72f))
                                        else -> listOf(theme.glassSpecularTop.copy(alpha = 0.45f), Color.Black.copy(alpha = 0.55f))
                                    }
                                ),
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable(
                                interactionSource = modeInteraction,
                                indication = null
                            ) { onSwitchConnectionMode(mode) }
                            .padding(horizontal = 12.dp)
                            .testTag("mode_radio_${mode.name}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        SkeuomorphicLedDot(
                            color = theme.accentPrimary,
                            isLit = active,
                            size = 7.dp
                        )
                        Spacer(modifier = Modifier.width(7.dp))
                        Icon(
                            imageVector = if (mode == ConnectionMode.WIFI_5GHZ) Icons.Default.Wifi else Icons.Default.Bluetooth,
                            contentDescription = null,
                            tint = if (active) theme.accentPrimary else theme.textSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(7.dp))
                        Text(
                            text = mode.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (active) theme.textPrimary else theme.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (settings.connectionMode == ConnectionMode.WIFI_5GHZ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Left: Zero-IP UDP Discovery + Hostname Picker
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "UDP Auto-Discovery (:8766 → :8765/:8767)",
                            style = MaterialTheme.typography.titleMedium,
                            color = theme.accentPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = onRunWifiDiscovery,
                            enabled = !isScanningWifi,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = theme.accentPrimary,
                                contentColor = if (theme.isLight) Color.White else Color.Black
                            ),
                            modifier = Modifier
                                .height(40.dp)
                                .testTag("wifi_autodiscover_button")
                        ) {
                            if (isScanningWifi) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = if (theme.isLight) Color.White else Color.Black
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Radar,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isScanningWifi) "Scanning..." else "Auto-Discover", maxLines = 1)
                        }
                    }

                    if (discoveredLaptops.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(theme.textPrimary.copy(alpha = 0.04f))
                                .border(1.dp, theme.textSecondary.copy(alpha = 0.2f), RoundedCornerShape(14.dp))
                                .verticalScroll(rememberScrollState())
                                .padding(14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Run pc_receiver.py on your Windows laptop over 5 GHz Wi-Fi / Hotspot, then tap Auto-Discover. Your laptop's Hostname & current DHCP IP will appear here.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = theme.textSecondary
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .testTag("discovered_laptops_list"),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            itemsIndexed(discoveredLaptops, key = { _, it -> "${it.hostname}@${it.ip}" }) { _, laptop ->
                                val isActiveTarget = (connectionState as? ConnectionState.Connected)
                                    ?.targetLabel?.contains(laptop.ip) == true
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(54.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            if (isActiveTarget) theme.accentPrimary.copy(alpha = 0.18f)
                                            else theme.textPrimary.copy(alpha = 0.06f)
                                        )
                                        .border(
                                            1.dp,
                                            if (isActiveTarget) theme.accentPrimary else theme.borderColors.first().copy(alpha = 0.35f),
                                            RoundedCornerShape(14.dp)
                                        )
                                        .clickable { onSelectDiscoveredLaptop(laptop) }
                                        .padding(horizontal = 12.dp)
                                        .testTag("discovered_laptop_${laptop.hostname}"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Computer,
                                            contentDescription = null,
                                            tint = theme.accentPrimary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Column {
                                            Text(
                                                text = laptop.hostname,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = theme.textPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "WS ${laptop.ip}:${laptop.port} • UDP :${laptop.udpPort}" +
                                                    (laptop.discoveryLatencyMs?.let { " • ${it}ms" } ?: ""),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = theme.textSecondary
                                            )
                                        }
                                    }
                                    Text(
                                        text = if (isActiveTarget) "Connected" else "Tap to Connect",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isActiveTarget) Color(0xFF38E58B) else theme.accentPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                // Right: Manual / Saved Hostname + IP Fallback
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Saved Laptop & Manual Fallback",
                        style = MaterialTheme.typography.titleMedium,
                        color = theme.accentPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    OutlinedTextField(
                        value = hostnameInput,
                        onValueChange = onHostnameChange,
                        label = { Text("Preferred Laptop Hostname", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        singleLine = true,
                        colors = textFieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("hostname_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = ipInput,
                            onValueChange = onIpChange,
                            label = { Text("IP Address", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            singleLine = true,
                            colors = textFieldColors,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                            modifier = Modifier
                                .weight(0.68f)
                                .testTag("ip_address_input")
                        )
                        OutlinedTextField(
                            value = portInput,
                            onValueChange = onPortChange,
                            label = { Text("Port", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            singleLine = true,
                            colors = textFieldColors,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .weight(0.32f)
                                .testTag("port_input")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onConnectManualWifi,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = theme.accentPrimary,
                                contentColor = if (theme.isLight) Color.White else Color.Black
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("connect_ws_button")
                        ) {
                            Icon(Icons.Default.Link, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isConnected) "Reconnect" else "Connect", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = onDisconnect,
                            enabled = isConnected ||
                                connectionState is ConnectionState.Connecting ||
                                connectionState is ConnectionState.Discovering ||
                                connectionState is ConnectionState.Reconnecting,
                            modifier = Modifier
                                .weight(0.95f)
                                .height(48.dp)
                                .testTag("disconnect_ws_button")
                        ) {
                            Icon(Icons.Default.LinkOff, contentDescription = null, tint = theme.textPrimary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Disconnect", color = theme.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }

                    val statusLabel = when (connectionState) {
                        is ConnectionState.Connected -> "Connected: ${connectionState.targetLabel}"
                        is ConnectionState.Connecting -> "Connecting over 5 GHz Wi-Fi..."
                        is ConnectionState.Discovering -> "Discovering laptop via UDP :8766 (${connectionState.targetHint})"
                        is ConnectionState.Reconnecting -> "Reconnecting (Attempt #${connectionState.attempt}) to ${connectionState.targetLabel}..."
                        is ConnectionState.Error -> "Error: ${connectionState.message}"
                        is ConnectionState.Disconnected -> "Disconnected. Tap Auto-Discover or Connect."
                    }
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        color = when (connectionState) {
                            is ConnectionState.Error -> Color(0xFFFF6B81)
                            is ConnectionState.Discovering,
                            is ConnectionState.Reconnecting -> Color(0xFFFFC857)
                            else -> theme.textSecondary
                        }
                    )

                    // Live Latency & Transport Diagnostics Recessed Instrument Readout
                    SkeuomorphicRecessedWell(
                        theme = theme,
                        cornerRadius = 14.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("latency_diagnostics_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "120Hz Avionics Transport & RTT",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = theme.accentPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedButton(
                                    onClick = onRunLatencyProbe,
                                    enabled = isConnected,
                                    modifier = Modifier
                                        .height(34.dp)
                                        .testTag("test_latency_button"),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                                ) {
                                    Text("Ping Now", style = MaterialTheme.typography.labelSmall, color = theme.textPrimary, maxLines = 1)
                                }
                            }
                            val rttText = diagnostics.latencyMs?.let { "${it} ms" } ?: "--"
                            val avgText = diagnostics.avgLatencyMs?.let { "${it} ms" } ?: "--"
                            val jitterText = diagnostics.jitterMs?.let { "${it} ms" } ?: "--"
                            Text(
                                text = "Health: ${diagnostics.healthLabel} • RTT: $rttText • Avg: $avgText • Jitter: $jitterText",
                                style = MaterialTheme.typography.labelSmall,
                                color = theme.textPrimary
                            )
                            Text(
                                text = "${diagnostics.transportTag} (${diagnostics.tickRateHz}Hz) • ${diagnostics.totalPacketsSent} sent • Coalesced: ${diagnostics.coalescedMoveEvents}m/${diagnostics.coalescedScrollEvents}s",
                                style = MaterialTheme.typography.labelSmall,
                                color = theme.textSecondary
                            )
                            diagnostics.warningHint?.let { hint ->
                                Text(
                                    text = hint,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFFFC857)
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // Mode B: Driverless Bluetooth HID
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!hasBluetoothPermissions) {
                        Button(
                            onClick = onRequestBluetoothPermissions,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = theme.accentPrimary,
                                contentColor = if (theme.isLight) Color.White else Color.Black
                            ),
                            modifier = Modifier
                                .height(44.dp)
                                .testTag("grant_bt_permissions_button")
                        ) {
                            Text("Grant Bluetooth Permissions")
                        }
                    }
                    OutlinedButton(
                        onClick = onOpenSystemBluetoothSettings,
                        modifier = Modifier
                            .height(44.dp)
                            .testTag("open_bt_settings_button")
                    ) {
                        Icon(Icons.Default.Bluetooth, contentDescription = null, tint = theme.accentPrimary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Pair Laptop in System BT", color = theme.textPrimary)
                    }
                    OutlinedButton(
                        onClick = onRefreshBluetoothDevices,
                        modifier = Modifier
                            .height(44.dp)
                            .testTag("refresh_bt_devices_button")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, tint = theme.textPrimary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Refresh", color = theme.textPrimary)
                    }
                    OutlinedButton(
                        onClick = onDisconnect,
                        enabled = isConnected || connectionState is ConnectionState.Connecting,
                        modifier = Modifier
                            .height(44.dp)
                            .testTag("disconnect_bt_button")
                    ) {
                        Text("Disconnect", color = theme.textPrimary)
                    }
                }

                Text(
                    text = btStatusHint,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (connectionState is ConnectionState.Error) Color(0xFFFF6B81) else theme.textSecondary
                )

                if (bondedBtDevices.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(theme.textPrimary.copy(alpha = 0.04f))
                            .border(1.dp, theme.textSecondary.copy(alpha = 0.2f), RoundedCornerShape(14.dp))
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No paired laptops found. Tap 'Pair Laptop in System BT', pair your Windows PC via Bluetooth, then tap Refresh and select your PC below (zero PC software required).",
                            style = MaterialTheme.typography.bodyMedium,
                            color = theme.textSecondary
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .testTag("bonded_bt_devices_list"),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        itemsIndexed(bondedBtDevices, key = { _, it -> it.address }) { _, dev ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (dev.isConnected) theme.accentPrimary.copy(alpha = 0.18f)
                                        else theme.textPrimary.copy(alpha = 0.06f)
                                    )
                                    .border(
                                        1.dp,
                                        if (dev.isConnected) theme.accentPrimary else theme.borderColors.first().copy(alpha = 0.35f),
                                        RoundedCornerShape(14.dp)
                                    )
                                    .clickable { onConnectBluetoothHost(dev.address) }
                                    .padding(horizontal = 14.dp)
                                    .testTag("bt_device_${dev.address}"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = if (dev.isConnected) Icons.Default.BluetoothConnected else Icons.Default.Computer,
                                        contentDescription = null,
                                        tint = if (dev.isConnected) Color(0xFF38E58B) else theme.accentPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Column {
                                        Text(
                                            text = dev.name,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = theme.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = dev.address,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = theme.textSecondary
                                        )
                                    }
                                }
                                Text(
                                    text = if (dev.isConnected) "HID Active" else "Tap to Connect",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (dev.isConnected) Color(0xFF38E58B) else theme.accentPrimary,
                                    fontWeight = FontWeight.Bold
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
internal fun TouchAndSoundTabContent(
    theme: AirKeyThemeStyle,
    settings: AirKeySettings,
    onSensitivityChange: (Float) -> Unit,
    onSniperModeChange: (Boolean) -> Unit,
    onScrollSpeedChange: (Float) -> Unit,
    onGlowIntensityChange: (Float) -> Unit,
    onHapticsChange: (Boolean) -> Unit,
    onSoundProfileChange: (MechanicalSoundProfile) -> Unit,
    onSoundVolumeChange: (Float) -> Unit,
    onKeyUpSoundChange: (Boolean) -> Unit,
    onPreviewSound: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Left: Touchpad Precision & Glass Polish
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Pointer Precision & Visual Polish",
                style = MaterialTheme.typography.titleMedium,
                color = theme.accentPrimary
            )

            SettingsLabeledSlider(
                label = "Cursor Sensitivity",
                valueText = String.format(
                    Locale.US,
                    if (settings.sniperModeEnabled) "%.2fx (0.25x Sniper)" else "%.1fx",
                    settings.effectiveSensitivity
                ),
                value = settings.sensitivity,
                range = 0.5f..4.0f,
                theme = theme,
                onValueChange = onSensitivityChange,
                testTag = "sensitivity_slider"
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (settings.sniperModeEnabled) theme.accentPrimary.copy(alpha = 0.16f)
                        else theme.textPrimary.copy(alpha = 0.05f)
                    )
                    .border(
                        width = 1.dp,
                        color = if (settings.sniperModeEnabled) theme.accentPrimary.copy(alpha = 0.7f) else Color.Transparent,
                        shape = RoundedCornerShape(14.dp)
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Precision / Sniper Mode (0.25x)",
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (settings.sniperModeEnabled) theme.accentPrimary else theme.textPrimary
                    )
                    Text(
                        "Locks fine pixel-accurate tracking (also toggleable on Touchpad)",
                        style = MaterialTheme.typography.labelSmall,
                        color = theme.textSecondary
                    )
                }
                Switch(
                    checked = settings.sniperModeEnabled,
                    onCheckedChange = onSniperModeChange,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = theme.accentPrimary,
                        checkedTrackColor = theme.accentPrimary.copy(alpha = 0.35f)
                    ),
                    modifier = Modifier.testTag("sniper_mode_settings_switch")
                )
            }

            SettingsLabeledSlider(
                label = "Two-Finger Scroll Speed",
                valueText = String.format(Locale.US, "%.1fx", settings.scrollSpeed),
                value = settings.scrollSpeed,
                range = 0.5f..4.0f,
                theme = theme,
                onValueChange = onScrollSpeedChange,
                testTag = "scroll_speed_slider"
            )

            SettingsLabeledSlider(
                label = "Liquid Glass Glow Intensity",
                valueText = String.format(Locale.US, "%.0f%%", settings.glowIntensity * 100f),
                value = settings.glowIntensity,
                range = 0.2f..1.5f,
                theme = theme,
                onValueChange = onGlowIntensityChange,
                testTag = "glow_intensity_slider"
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(theme.textPrimary.copy(alpha = 0.05f))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Haptic Vibration", style = MaterialTheme.typography.bodyLarge, color = theme.textPrimary)
                    Text("Tactile pulse on clicks, keys, and mode switches", style = MaterialTheme.typography.labelSmall, color = theme.textSecondary)
                }
                Switch(
                    checked = settings.hapticsEnabled,
                    onCheckedChange = onHapticsChange,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = theme.accentPrimary,
                        checkedTrackColor = theme.accentPrimary.copy(alpha = 0.35f)
                    ),
                    modifier = Modifier.testTag("haptics_toggle_switch")
                )
            }
        }

        // Right: Pipeline 1 — Mechanical Switch Sound Engine
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Mechanical Switch Acoustics",
                    style = MaterialTheme.typography.titleMedium,
                    color = theme.accentPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(
                    onClick = onPreviewSound,
                    modifier = Modifier
                        .height(34.dp)
                        .testTag("test_switch_sound_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, tint = theme.accentPrimary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Test Click", color = theme.textPrimary, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                }
            }

            MechanicalSoundProfile.entries.forEach { profile ->
                val selected = settings.soundProfile == profile
                val soundInteraction = remember { MutableInteractionSource() }
                val soundPressed by soundInteraction.collectIsPressedAsState()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .offset(y = if (soundPressed) 1.5.dp else 0.dp)
                        .drawBehind {
                            if (!soundPressed) {
                                drawRoundRect(
                                    color = Color.Black.copy(alpha = if (theme.isLight) 0.14f else 0.38f),
                                    topLeft = Offset(0f, 1.5.dp.toPx()),
                                    size = Size(size.width, size.height),
                                    cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx())
                                )
                            }
                        }
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.verticalGradient(
                                when {
                                    soundPressed -> listOf(theme.accentPrimary.copy(alpha = 0.12f), theme.accentPrimary.copy(alpha = 0.28f))
                                    selected -> listOf(theme.accentPrimary.copy(alpha = 0.24f), theme.accentPrimary.copy(alpha = 0.10f))
                                    else -> listOf(theme.textPrimary.copy(alpha = 0.09f), theme.textPrimary.copy(alpha = 0.03f))
                                }
                            )
                        )
                        .border(
                            width = if (selected || soundPressed) 1.4.dp else 1.dp,
                            brush = Brush.verticalGradient(
                                when {
                                    soundPressed -> listOf(Color.Black.copy(alpha = 0.72f), theme.accentPrimary)
                                    selected -> listOf(theme.accentPrimary, Color.Black.copy(alpha = 0.7f))
                                    else -> listOf(theme.glassSpecularTop.copy(alpha = 0.45f), Color.Black.copy(alpha = 0.55f))
                                }
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable(
                            interactionSource = soundInteraction,
                            indication = null
                        ) { onSoundProfileChange(profile) }
                        .padding(horizontal = 12.dp)
                        .testTag("sound_profile_${profile.id}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(9.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        SkeuomorphicLedDot(
                            color = theme.accentPrimary,
                            isLit = selected,
                            size = 7.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = profile.displayName,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) theme.accentPrimary else theme.textPrimary
                            )
                            Text(
                                text = profile.subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = theme.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (selected) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Selected Sound Profile",
                            tint = theme.accentPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            SettingsLabeledSlider(
                label = "Mechanical Key Volume",
                valueText = String.format(Locale.US, "%.0f%%", settings.soundVolume * 100f),
                value = settings.soundVolume,
                range = 0f..1f,
                theme = theme,
                onValueChange = onSoundVolumeChange,
                testTag = "sound_volume_slider"
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(theme.textPrimary.copy(alpha = 0.05f))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Key-Up Return Acoustic", style = MaterialTheme.typography.bodyLarge, color = theme.textPrimary)
                    Text("Play subtle upstroke click when releasing keycaps", style = MaterialTheme.typography.labelSmall, color = theme.textSecondary)
                }
                Switch(
                    checked = settings.keyUpSoundEnabled,
                    onCheckedChange = onKeyUpSoundChange,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = theme.accentPrimary,
                        checkedTrackColor = theme.accentPrimary.copy(alpha = 0.35f)
                    ),
                    modifier = Modifier.testTag("key_up_sound_switch")
                )
            }
        }
    }
}

@Composable
internal fun ThemesSelectorTabContent(
    activeTheme: AirKeyThemeStyle,
    hasCustomBackground: Boolean,
    onSelectTheme: (String) -> Unit,
    onClearCustomBackground: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SkeuomorphicRecessedWell(
                theme = activeTheme,
                cornerRadius = 11.dp,
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SkeuomorphicLedDot(
                        color = activeTheme.accentPrimary,
                        isLit = true,
                        size = 8.dp
                    )
                    Icon(
                        imageVector = Icons.Default.Palette,
                        contentDescription = null,
                        tint = activeTheme.accentPrimary,
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = "Active Material: ${activeTheme.displayName} • ${activeTheme.subtitle}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = activeTheme.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (hasCustomBackground) {
                OutlinedButton(
                    onClick = onClearCustomBackground,
                    modifier = Modifier.height(36.dp)
                ) {
                    Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = activeTheme.accentPrimary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Clear AI Wallpaper", color = activeTheme.textPrimary, maxLines = 1)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 190.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 8.dp),
            modifier = Modifier
                .fillMaxSize()
                .testTag("themes_grid")
        ) {
            items(AirKeyThemes.allThemes, key = { it.id }) { item ->
                val isSelected = item.id == activeTheme.id
                val cardInteraction = remember { MutableInteractionSource() }
                val cardPressed by cardInteraction.collectIsPressedAsState()
                val sceneBmp by produceState(
                    initialValue = ThemeBackgroundEngine.getCachedOrNull(item.id),
                    key1 = item.id
                ) {
                    value = ThemeBackgroundEngine.getOrRenderSceneBitmap(item)
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(76.dp)
                        .offset(y = if (cardPressed) 1.5.dp else 0.dp)
                        .drawBehind {
                            if (!cardPressed) {
                                drawRoundRect(
                                    color = Color.Black.copy(alpha = if (item.isLight) 0.22f else 0.56f),
                                    topLeft = Offset(0f, 3.dp.toPx()),
                                    size = Size(size.width, size.height),
                                    cornerRadius = CornerRadius(15.dp.toPx(), 15.dp.toPx())
                                )
                            }
                        }
                        .clip(RoundedCornerShape(15.dp))
                        .background(Brush.linearGradient(item.backgroundColors))
                        .border(
                            width = if (isSelected || cardPressed) 2.2.dp else 1.2.dp,
                            brush = Brush.verticalGradient(
                                when {
                                    cardPressed -> listOf(Color.Black.copy(alpha = 0.78f), item.accentPrimary)
                                    isSelected -> listOf(item.accentPrimary, item.accentSecondary, Color.Black.copy(alpha = 0.75f))
                                    else -> listOf(Color.White.copy(alpha = 0.55f), Color.Black.copy(alpha = 0.78f))
                                }
                            ),
                            shape = RoundedCornerShape(15.dp)
                        )
                        .clickable(
                            interactionSource = cardInteraction,
                            indication = null
                        ) { onSelectTheme(item.id) }
                        .testTag("theme_card_${item.id}")
                ) {
                    sceneBmp?.let { bmp ->
                        val img = remember(bmp) { bmp.asImageBitmap() }
                        Image(
                            bitmap = img,
                            contentDescription = "${item.displayName} Preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        if (item.isLight) Color.White.copy(alpha = 0.44f) else item.glassSurface.copy(alpha = 0.70f),
                                        if (item.isLight) Color.White.copy(alpha = 0.24f) else item.glassSecondarySurface.copy(alpha = 0.44f)
                                    )
                                )
                            )
                            .drawBehind {
                                // Top anodized catchlight bar on each theme plaque
                                drawLine(
                                    color = Color.White.copy(alpha = if (item.isLight) 0.75f else 0.38f),
                                    start = Offset(10.dp.toPx(), 1.5.dp.toPx()),
                                    end = Offset(size.width - 10.dp.toPx(), 1.5.dp.toPx()),
                                    strokeWidth = 1.3.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                // Machined metallic material medallion swatch
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(Brush.linearGradient(listOf(item.accentPrimary, item.accentSecondary)))
                                        .border(
                                            width = 1.6.dp,
                                            brush = Brush.verticalGradient(
                                                listOf(Color.White.copy(alpha = 0.85f), Color.Black.copy(alpha = 0.65f))
                                            ),
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    SkeuomorphicLedDot(
                                        color = item.accentPrimary,
                                        isLit = isSelected,
                                        size = 8.dp
                                    )
                                }
                                Column {
                                    Text(
                                        text = item.displayName,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                        color = item.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = item.subtitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = item.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Active Theme",
                                    tint = item.accentPrimary,
                                    modifier = Modifier.size(20.dp)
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
internal fun ShortcutsAndPcServerTabContent(
    theme: AirKeyThemeStyle,
    activeShortcutProfile: ShortcutProfile,
    shortcuts: List<WindowsShortcut>,
    httpServerUrl: String?,
    pcServerStatusMessage: String?,
    onSelectShortcutProfile: (ShortcutProfile) -> Unit,
    onMoveUp: (String) -> Unit,
    onMoveDown: (String) -> Unit,
    onPinTop: (String) -> Unit,
    onResetDefault: () -> Unit,
    onDownloadAllPcFiles: () -> Unit,
    onDownloadPyOnly: () -> Unit,
    onDownloadBatOnly: () -> Unit,
    onSharePcFiles: () -> Unit,
    onToggleWifiHttpServer: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Left (~56%): Shortcut Popularity Order Customizer
        Column(
            modifier = Modifier
                .weight(0.56f)
                .fillMaxHeight()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Shortcut Priority (${activeShortcutProfile.displayName})",
                        style = MaterialTheme.typography.titleMedium,
                        color = theme.accentPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = activeShortcutProfile.subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = theme.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = onResetDefault,
                    modifier = Modifier
                        .height(34.dp)
                        .testTag("reset_shortcuts_order_button")
                ) {
                    Icon(Icons.Default.RestartAlt, contentDescription = null, tint = theme.accentPrimary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Reset Profile", color = theme.textPrimary, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            ShortcutProfileChipStrip(
                activeProfile = activeShortcutProfile,
                theme = theme,
                onSelectProfile = onSelectShortcutProfile
            )

            Spacer(modifier = Modifier.height(6.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("shortcut_priority_list"),
                verticalArrangement = Arrangement.spacedBy(5.dp),
                contentPadding = PaddingValues(bottom = 6.dp)
            ) {
                itemsIndexed(shortcuts, key = { _, item -> item.id }) { index, shortcut ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(theme.textPrimary.copy(alpha = 0.06f))
                            .border(1.dp, theme.borderColors.first().copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "#${index + 1}",
                                style = MaterialTheme.typography.labelMedium,
                                color = theme.accentPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Icon(shortcutIconFor(shortcut.iconType), contentDescription = null, tint = theme.accentSecondary, modifier = Modifier.size(16.dp))
                            Text(
                                text = shortcut.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = theme.textPrimary,
                                maxLines = 1
                            )
                            Text(
                                text = shortcut.title,
                                style = MaterialTheme.typography.labelSmall,
                                color = theme.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { onPinTop(shortcut.id) },
                                enabled = index > 0,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("pin_top_${shortcut.id}")
                            ) {
                                Icon(
                                    Icons.Default.VerticalAlignTop,
                                    contentDescription = "Pin ${shortcut.label} to Top",
                                    tint = if (index > 0) theme.accentPrimary else theme.textSecondary.copy(alpha = 0.3f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(
                                onClick = { onMoveUp(shortcut.id) },
                                enabled = index > 0,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("move_up_${shortcut.id}")
                            ) {
                                Icon(
                                    Icons.Default.ArrowUpward,
                                    contentDescription = "Move ${shortcut.label} Up",
                                    tint = if (index > 0) theme.textPrimary else theme.textSecondary.copy(alpha = 0.3f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(
                                onClick = { onMoveDown(shortcut.id) },
                                enabled = index < shortcuts.lastIndex,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("move_down_${shortcut.id}")
                            ) {
                                Icon(
                                    Icons.Default.ArrowDownward,
                                    contentDescription = "Move ${shortcut.label} Down",
                                    tint = if (index < shortcuts.lastIndex) theme.textPrimary else theme.textSecondary.copy(alpha = 0.3f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Right (~44%): Windows PC Server Download & 5 GHz HTTP Transfer Bay
        SkeuomorphicRecessedWell(
            theme = theme,
            cornerRadius = 16.dp,
            modifier = Modifier
                .weight(0.44f)
                .fillMaxHeight()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
            Text(
                text = "PC Server Download & Setup",
                style = MaterialTheme.typography.titleMedium,
                color = theme.accentPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "Get the Windows companion receiver script (pc_receiver.py) and one-click launcher (run_pc_server.bat) directly from this app.",
                style = MaterialTheme.typography.labelSmall,
                color = theme.textSecondary
            )

            Button(
                onClick = onDownloadAllPcFiles,
                colors = ButtonDefaults.buttonColors(
                    containerColor = theme.accentPrimary,
                    contentColor = if (theme.isLight) Color.White else Color.Black
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .testTag("download_pc_server_all_button")
            ) {
                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Download Both to Downloads/AirKey", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedButton(
                    onClick = onDownloadPyOnly,
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .testTag("download_pc_py_button")
                ) {
                    Text("pc_receiver.py", color = theme.textPrimary, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = onDownloadBatOnly,
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .testTag("download_pc_bat_button")
                ) {
                    Text("run_pc_server.bat", color = theme.textPrimary, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }

            OutlinedButton(
                onClick = onSharePcFiles,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .testTag("share_pc_server_button")
            ) {
                Icon(Icons.Default.Share, contentDescription = null, tint = theme.accentPrimary, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Share Both Files to PC", color = theme.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }

            OutlinedButton(
                onClick = onToggleWifiHttpServer,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .testTag("toggle_wifi_http_server_button")
            ) {
                Icon(
                    imageVector = Icons.Default.WifiTethering,
                    contentDescription = null,
                    tint = if (httpServerUrl != null) Color(0xFF38E58B) else theme.accentSecondary,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (httpServerUrl != null) "Stop Phone Transfer Server" else "Host Over 5 GHz Wi-Fi (HTTP :8770)",
                    color = theme.textPrimary,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (httpServerUrl != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0x2238E58B))
                        .border(1.dp, Color(0x6638E58B), RoundedCornerShape(10.dp))
                        .padding(8.dp)
                ) {
                    Text(
                        text = "Open in laptop browser:\n$httpServerUrl",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF9DF5C4)
                    )
                }
            }

            if (!pcServerStatusMessage.isNullOrBlank()) {
                Text(
                    text = pcServerStatusMessage,
                    style = MaterialTheme.typography.labelSmall,
                    color = theme.accentSecondary
                )
            }
            }
        }
    }
}

@Composable
private fun SettingsLabeledSlider(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    theme: AirKeyThemeStyle,
    onValueChange: (Float) -> Unit,
    testTag: String
) {
    SkeuomorphicRecessedWell(
        theme = theme,
        cornerRadius = 14.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = label, style = MaterialTheme.typography.bodyLarge, color = theme.textPrimary)
                Text(text = valueText, style = MaterialTheme.typography.labelMedium, color = theme.accentPrimary)
            }
            Slider(
                value = value,
                onValueChange = onValueChange,
                valueRange = range,
                colors = SliderDefaults.colors(
                    thumbColor = theme.accentPrimary,
                    activeTrackColor = theme.accentPrimary,
                    inactiveTrackColor = theme.textSecondary.copy(alpha = 0.25f)
                ),
                modifier = Modifier.testTag(testTag)
            )
        }
    }
}
