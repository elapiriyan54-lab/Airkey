package com.example

import android.content.Intent
import android.content.pm.ActivityInfo
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.WindowManager
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.AiStudioViewModel
import com.example.ai.configureAppCheck
import com.example.model.ConnectionMode
import com.example.model.ConnectionState
import com.example.model.InputMode
import com.example.ui.components.AirKeyBackdrop
import com.example.ui.screens.AiStudioDialog
import com.example.ui.screens.ClipboardSyncDialog
import com.example.ui.screens.EjectConfirmDialog
import com.example.ui.screens.KeyboardScreen
import com.example.ui.screens.SettingsDialog
import com.example.ui.screens.TouchpadScreen
import com.example.ui.theme.AirKeyTheme
import com.example.ui.theme.AirKeyThemes
import com.example.viewmodel.AirKeyViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Mandatory: Configure Firebase App Check with launch intent before UI/ViewModels
        configureAppCheck(this, intent)

        // Programmatic Landscape Lock + Edge-to-Edge Viewport Maximization
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
        WindowCompat.getInsetsController(window, window.decorView).apply {
            systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.statusBars())
        }

        setContent {
            val airKeyViewModel: AirKeyViewModel = viewModel()
            val aiStudioViewModel: AiStudioViewModel = viewModel()
            AirKeyRoot(
                airKeyViewModel = airKeyViewModel,
                aiStudioViewModel = aiStudioViewModel
            )
        }
    }
}

@Composable
private fun AirKeyRoot(
    airKeyViewModel: AirKeyViewModel,
    aiStudioViewModel: AiStudioViewModel
) {
    val context = LocalContext.current

    val settings by airKeyViewModel.settings.collectAsStateWithLifecycle()
    val connectionState by airKeyViewModel.connectionState.collectAsStateWithLifecycle()
    val diagnostics by airKeyViewModel.diagnostics.collectAsStateWithLifecycle()
    val discoveredLaptops by airKeyViewModel.discoveredLaptops.collectAsStateWithLifecycle()
    val isScanningWifi by airKeyViewModel.isScanningWifi.collectAsStateWithLifecycle()
    val bondedBtDevices by airKeyViewModel.bondedBtDevices.collectAsStateWithLifecycle()
    val btStatusHint by airKeyViewModel.btStatusHint.collectAsStateWithLifecycle()
    val httpServerUrl by airKeyViewModel.httpServerUrl.collectAsStateWithLifecycle()
    val pcServerStatusMessage by airKeyViewModel.pcServerStatusMessage.collectAsStateWithLifecycle()
    val shortcuts by airKeyViewModel.orderedShortcuts.collectAsStateWithLifecycle()
    val activeShortcutProfile by airKeyViewModel.activeShortcutProfile.collectAsStateWithLifecycle()
    val deckSubMode by airKeyViewModel.deckSubMode.collectAsStateWithLifecycle()
    val inputMode by airKeyViewModel.inputMode.collectAsStateWithLifecycle()
    val activeTooltip by airKeyViewModel.activeTooltipShortcut.collectAsStateWithLifecycle()
    val customBg by airKeyViewModel.customBackgroundBitmap.collectAsStateWithLifecycle()
    val founderPhoto by airKeyViewModel.founderPhotoBitmap.collectAsStateWithLifecycle()
    val latchedModifiers by airKeyViewModel.latchedModifiers.collectAsStateWithLifecycle()
    val capsLockOn by airKeyViewModel.capsLockOn.collectAsStateWithLifecycle()
    val fnModeOn by airKeyViewModel.fnModeOn.collectAsStateWithLifecycle()
    val tamilComposePreview by airKeyViewModel.tamilComposePreview.collectAsStateWithLifecycle()
    val contextMenuNavigatorVisible by airKeyViewModel.contextMenuNavigatorVisible.collectAsStateWithLifecycle()

    var showSettings by remember { mutableStateOf(false) }
    var showAiStudio by remember { mutableStateOf(false) }
    var showClipboardSync by remember { mutableStateOf(false) }
    var showEjectDialog by remember { mutableStateOf(false) }
    var isEjecting by remember { mutableStateOf(false) }
    var btPermissionTick by remember { mutableIntStateOf(0) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, airKeyViewModel) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> airKeyViewModel.onAppBackgrounded()
                Lifecycle.Event.ON_START -> airKeyViewModel.onAppForegrounded()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            airKeyViewModel.releaseAllActiveInputs(pauseTransport = false)
        }
    }

    val btPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        btPermissionTick++
        airKeyViewModel.onBluetoothPermissionsResult()
    }

    val hasBtPermissions = remember(btPermissionTick, settings.connectionMode) {
        airKeyViewModel.hasBluetoothPermissions()
    }

    val activeTheme = remember(settings.themeId) { AirKeyThemes.byId(settings.themeId) }

    BackHandler(
        enabled = inputMode == InputMode.KEYBOARD &&
            !showSettings &&
            !showAiStudio &&
            !showClipboardSync &&
            !showEjectDialog
    ) {
        airKeyViewModel.switchMode(InputMode.TRACKPAD)
    }

    AirKeyTheme(themeStyle = activeTheme) {
        Box(modifier = Modifier.fillMaxSize()) {
            AirKeyBackdrop(
                theme = activeTheme,
                glowIntensity = settings.glowIntensity,
                customBackground = customBg
            )

            Crossfade(
                targetState = inputMode,
                animationSpec = tween(durationMillis = 220),
                label = "AirKeyModeCrossfade"
            ) { mode ->
                when (mode) {
                    InputMode.TRACKPAD -> TouchpadScreen(
                        theme = activeTheme,
                        settings = settings,
                        connectionState = connectionState,
                        diagnostics = diagnostics,
                        shortcuts = shortcuts,
                        activeTooltipShortcut = activeTooltip,
                        deckSubMode = deckSubMode,
                        activeShortcutProfile = activeShortcutProfile,
                        onSelectDeckSubMode = airKeyViewModel::selectDeckSubMode,
                        onSelectShortcutProfile = airKeyViewModel::selectShortcutProfile,
                        onToggleSniperMode = airKeyViewModel::toggleSniperMode,
                        onMediaAction = airKeyViewModel::sendMediaAction,
                        onPresentationAction = airKeyViewModel::sendPresentationAction,
                        onOpenClipboardSync = { showClipboardSync = true },
                        onMove = airKeyViewModel::onTrackpadMove,
                        onTapClick = airKeyViewModel::onTrackpadTap,
                        onScroll = airKeyViewModel::onTrackpadScroll,
                        onTwoFingerTapKeyboard = { airKeyViewModel.switchMode(InputMode.KEYBOARD) },
                        onLeftButtonDown = airKeyViewModel::onLeftButtonDown,
                        onLeftButtonUp = airKeyViewModel::onLeftButtonUp,
                        onMiddleButtonClick = airKeyViewModel::onMiddleButtonClick,
                        onRightButtonClick = airKeyViewModel::onRightButtonClick,
                        contextMenuNavigatorVisible = contextMenuNavigatorVisible,
                        onContextMenuUp = airKeyViewModel::contextMenuNavigateUp,
                        onContextMenuDown = airKeyViewModel::contextMenuNavigateDown,
                        onContextMenuSubmenu = airKeyViewModel::contextMenuExpandSubmenu,
                        onContextMenuOk = airKeyViewModel::contextMenuConfirmOk,
                        onContextMenuEsc = airKeyViewModel::contextMenuCancelEsc,
                        onContextMenuQuickAction = airKeyViewModel::contextMenuQuickAction,
                        onDismissContextMenuNavigator = airKeyViewModel::dismissContextMenuNavigator,
                        onExecuteShortcut = airKeyViewModel::executeShortcut,
                        onShowShortcutTooltip = airKeyViewModel::showShortcutTooltip,
                        onDismissShortcutTooltip = airKeyViewModel::dismissShortcutTooltip,
                        onOpenSettings = { showSettings = true },
                        onOpenAiStudio = { showAiStudio = true },
                        onOpenEject = { showEjectDialog = true },
                        onQuickConnectToggle = {
                            if (connectionState is ConnectionState.Connected ||
                                connectionState is ConnectionState.Connecting ||
                                connectionState is ConnectionState.Discovering ||
                                connectionState is ConnectionState.Reconnecting
                            ) {
                                airKeyViewModel.disconnect()
                            } else if (settings.connectionMode == ConnectionMode.BLUETOOTH_HID &&
                                !airKeyViewModel.hasBluetoothPermissions()
                            ) {
                                val perms = airKeyViewModel.requiredBluetoothPermissions()
                                if (perms.isNotEmpty()) {
                                    btPermissionLauncher.launch(perms)
                                }
                                showSettings = true
                            } else {
                                airKeyViewModel.connectWithCurrentSettings()
                            }
                        },
                        onSwitchConnectionMode = { targetMode ->
                            if (targetMode == ConnectionMode.BLUETOOTH_HID &&
                                !airKeyViewModel.hasBluetoothPermissions()
                            ) {
                                val perms = airKeyViewModel.requiredBluetoothPermissions()
                                if (perms.isNotEmpty()) {
                                    btPermissionLauncher.launch(perms)
                                }
                            }
                            airKeyViewModel.switchConnectionMode(targetMode)
                        }
                    )

                    InputMode.KEYBOARD -> KeyboardScreen(
                        theme = activeTheme,
                        settings = settings,
                        connectionState = connectionState,
                        diagnostics = diagnostics,
                        latchedModifiers = latchedModifiers,
                        capsLockOn = capsLockOn,
                        fnModeOn = fnModeOn,
                        tamilComposePreview = tamilComposePreview,
                        onKeyDownSound = airKeyViewModel::onKeyboardKeyDownSound,
                        onKeyUpSound = airKeyViewModel::onKeyboardKeyUpSound,
                        onKeyTap = airKeyViewModel::onKeyboardKeyTap,
                        onTamilKeyTap = airKeyViewModel::onTamilKeyTap,
                        onToggleLanguage = airKeyViewModel::toggleKeyboardLanguage,
                        onSwitchToWifiForTamil = { airKeyViewModel.switchConnectionMode(ConnectionMode.WIFI_5GHZ) },
                        onSwitchToTrackpad = { airKeyViewModel.switchMode(InputMode.TRACKPAD) },
                        onOpenSettings = { showSettings = true },
                        onOpenAiStudio = { showAiStudio = true },
                        onOpenEject = { showEjectDialog = true }
                    )
                }
            }

            if (showSettings) {
                SettingsDialog(
                    theme = activeTheme,
                    settings = settings,
                    connectionState = connectionState,
                    diagnostics = diagnostics,
                    discoveredLaptops = discoveredLaptops,
                    isScanningWifi = isScanningWifi,
                    bondedBtDevices = bondedBtDevices,
                    btStatusHint = btStatusHint,
                    hasBluetoothPermissions = hasBtPermissions,
                    activeShortcutProfile = activeShortcutProfile,
                    shortcuts = shortcuts,
                    hasCustomBackground = customBg != null,
                    founderPhotoBitmap = founderPhoto,
                    hasCustomFounderPhoto = founderPhoto != null,
                    httpServerUrl = httpServerUrl,
                    pcServerStatusMessage = pcServerStatusMessage,
                    onDismiss = {
                        airKeyViewModel.clearPcServerStatusMessage()
                        showSettings = false
                    },
                    onSwitchConnectionMode = { targetMode ->
                        if (targetMode == ConnectionMode.BLUETOOTH_HID &&
                            !airKeyViewModel.hasBluetoothPermissions()
                        ) {
                            val perms = airKeyViewModel.requiredBluetoothPermissions()
                            if (perms.isNotEmpty()) {
                                btPermissionLauncher.launch(perms)
                            }
                        }
                        airKeyViewModel.switchConnectionMode(targetMode)
                    },
                    onRunWifiDiscovery = { airKeyViewModel.runWifiAutoDiscovery(autoConnect = true) },
                    onRunLatencyProbe = airKeyViewModel::runLatencyProbeNow,
                    onSelectDiscoveredLaptop = airKeyViewModel::connectToDiscoveredLaptop,
                    onConnectManualWifi = airKeyViewModel::connectManualWifi,
                    onDisconnect = airKeyViewModel::disconnect,
                    onRequestBluetoothPermissions = {
                        val perms = airKeyViewModel.requiredBluetoothPermissions()
                        if (perms.isNotEmpty()) {
                            btPermissionLauncher.launch(perms)
                        } else {
                            airKeyViewModel.onBluetoothPermissionsResult()
                        }
                    },
                    onOpenSystemBluetoothSettings = {
                        try {
                            context.startActivity(
                                Intent(Settings.ACTION_BLUETOOTH_SETTINGS).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                            )
                        } catch (_: Exception) {
                        }
                    },
                    onRefreshBluetoothDevices = airKeyViewModel::refreshBluetoothDevices,
                    onConnectBluetoothHost = airKeyViewModel::connectBluetoothHost,
                    onSensitivityChange = airKeyViewModel::updateSensitivity,
                    onSniperModeChange = airKeyViewModel::updateSniperMode,
                    onScrollSpeedChange = airKeyViewModel::updateScrollSpeed,
                    onGlowIntensityChange = airKeyViewModel::updateGlowIntensity,
                    onHapticsChange = airKeyViewModel::updateHaptics,
                    onSoundProfileChange = airKeyViewModel::updateSoundProfile,
                    onSoundVolumeChange = airKeyViewModel::updateSoundVolume,
                    onKeyUpSoundChange = airKeyViewModel::updateKeyUpSound,
                    onPreviewSound = airKeyViewModel::playPreviewKeySound,
                    onSelectTheme = airKeyViewModel::selectTheme,
                    onClearCustomBackground = airKeyViewModel::clearCustomBackground,
                    onSelectShortcutProfile = airKeyViewModel::selectShortcutProfile,
                    onMoveShortcutUp = airKeyViewModel::moveShortcutUp,
                    onMoveShortcutDown = airKeyViewModel::moveShortcutDown,
                    onPinShortcutTop = airKeyViewModel::pinShortcutToTop,
                    onResetShortcutsOrder = airKeyViewModel::resetShortcutsToGlobalPopularity,
                    onDownloadAllPcFiles = airKeyViewModel::downloadAllPcServerFiles,
                    onDownloadPyOnly = {
                        airKeyViewModel.downloadPcServerFile("pc_receiver.py", "text/x-python")
                    },
                    onDownloadBatOnly = {
                        airKeyViewModel.downloadPcServerFile("run_pc_server.bat", "application/octet-stream")
                    },
                    onSharePcFiles = {
                        airKeyViewModel.buildSharePcServerIntent()?.let { shareIntent ->
                            try {
                                context.startActivity(
                                    Intent.createChooser(shareIntent, "Send AirKey PC Server to Laptop")
                                )
                            } catch (_: Exception) {
                            }
                        }
                    },
                    onToggleWifiHttpServer = airKeyViewModel::toggleWifiHttpServer,
                    onPickFounderPhotoUri = airKeyViewModel::saveFounderPhotoFromUri,
                    onResetFounderPhoto = airKeyViewModel::clearFounderPhoto
                )
            }

            if (showClipboardSync) {
                ClipboardSyncDialog(
                    theme = activeTheme,
                    glowIntensity = settings.glowIntensity,
                    onSendClipboardToPc = airKeyViewModel::sendClipboardToPc,
                    onDismiss = { showClipboardSync = false }
                )
            }

            if (showAiStudio) {
                AiStudioDialog(
                    theme = activeTheme,
                    glowIntensity = settings.glowIntensity,
                    aiViewModel = aiStudioViewModel,
                    onApplyWallpaperPath = airKeyViewModel::setCustomBackgroundPath,
                    onSendTextToPc = airKeyViewModel::sendTypedPhraseToPc,
                    onDismiss = { showAiStudio = false }
                )
            }

            if (showEjectDialog) {
                EjectConfirmDialog(
                    theme = activeTheme,
                    glowIntensity = settings.glowIntensity,
                    isWifiConnected = settings.connectionMode == ConnectionMode.WIFI_5GHZ &&
                        connectionState is ConnectionState.Connected,
                    isEjecting = isEjecting,
                    onConfirmEject = {
                        isEjecting = true
                        airKeyViewModel.ejectSession {
                            isEjecting = false
                            showEjectDialog = false
                            val activity = context as? ComponentActivity
                            activity?.finishAffinity()
                            activity?.finishAndRemoveTask()
                        }
                    },
                    onDismiss = { showEjectDialog = false }
                )
            }
        }
    }
}
