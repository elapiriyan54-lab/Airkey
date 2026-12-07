package com.example.viewmodel

import android.app.Application
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.MechanicalSoundEngine
import com.example.data.PcServerExporter
import com.example.data.SettingsStore
import com.example.data.ShortcutRepository
import com.example.model.AirKeySettings
import com.example.model.BondedBtDevice
import com.example.model.ConnectionDiagnostics
import com.example.model.ConnectionMode
import com.example.model.ConnectionState
import com.example.model.ContextMenuQuickAction
import com.example.model.DeckSubMode
import com.example.model.DiscoveredLaptop
import com.example.model.InputCommand
import com.example.model.InputMode
import com.example.model.KeyboardLanguage
import com.example.model.MechanicalSoundProfile
import com.example.model.ShortcutProfile
import com.example.model.WindowsShortcut
import com.example.network.BluetoothHidManager
import com.example.network.InputDispatchEngine
import com.example.network.UdpFastLaneClient
import com.example.network.WebSocketManager
import com.example.network.WifiDiscoveryManager
import com.example.ui.theme.AirKeyThemes
import com.example.ui.theme.ThemeBackgroundEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class AirKeyViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsStore = SettingsStore(application)
    private val initialSettings = settingsStore.readInitialSettingsSync()

    // Pipeline 1: Strictly decoupled low-latency SoundPool audio engine
    private val soundEngine = MechanicalSoundEngine(application)

    @Volatile
    private var userPausedWifiWatchdog = false

    // Pipeline 3: Dual transports + non-blocking queued input dispatcher
    private val webSocketManager: WebSocketManager = WebSocketManager(
        onAutoReconnectExhausted = {
            if (!userPausedWifiWatchdog && _settings.value.connectionMode == ConnectionMode.WIFI_5GHZ) {
                runWifiAutoDiscovery(autoConnect = true)
            }
        }
    )
    private val wifiDiscoveryManager = WifiDiscoveryManager(application)
    private val bluetoothHidManager = BluetoothHidManager(application)
    private val udpFastLaneClient = UdpFastLaneClient()
    private val inputDispatchEngine = InputDispatchEngine(
        webSocketManager = webSocketManager,
        bluetoothHidManager = bluetoothHidManager,
        udpFastLaneClient = udpFastLaneClient
    )

    // Bundled Windows companion server exporter & 5 GHz Wi-Fi HTTP share server
    private val pcServerExporter = PcServerExporter(application)

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val manager = application.getSystemService(VibratorManager::class.java)
        manager?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        application.getSystemService(Vibrator::class.java)
    }

    private val _settings = MutableStateFlow(initialSettings)
    val settings: StateFlow<AirKeySettings> = _settings.asStateFlow()

    val connectionState: StateFlow<ConnectionState> = combine(
        _settings,
        webSocketManager.connectionState,
        bluetoothHidManager.connectionState
    ) { cfg, wsState, btState ->
        when (cfg.connectionMode) {
            ConnectionMode.WIFI_5GHZ -> wsState
            ConnectionMode.BLUETOOTH_HID -> btState
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ConnectionState.Disconnected
    )

    val diagnostics: StateFlow<ConnectionDiagnostics> = combine(
        _settings,
        webSocketManager.diagnostics,
        inputDispatchEngine.metrics,
        bluetoothHidManager.statusHint
    ) { cfg, wsDiag, queueMetrics, btHint ->
        if (cfg.connectionMode == ConnectionMode.WIFI_5GHZ) {
            wsDiag.copy(
                totalPacketsSent = queueMetrics.totalDispatched,
                coalescedMoveEvents = queueMetrics.coalescedMoves,
                coalescedScrollEvents = queueMetrics.coalescedScrolls,
                transportTag = "UDP+WS 120Hz",
                tickRateHz = 120
            )
        } else {
            ConnectionDiagnostics(
                latencyMs = null,
                avgLatencyMs = null,
                jitterMs = null,
                totalPacketsSent = queueMetrics.totalDispatched,
                coalescedMoveEvents = queueMetrics.coalescedMoves,
                coalescedScrollEvents = queueMetrics.coalescedScrolls,
                activeEndpoint = "Bluetooth HID (L2CAP)",
                transportTag = "BT HID",
                tickRateHz = 120,
                reconnectAttempts = 0,
                pingStatusText = "Driverless HID",
                warningHint = if (btHint.contains("unsupported", ignoreCase = true) ||
                    btHint.contains("blocked", ignoreCase = true)
                ) btHint else null
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ConnectionDiagnostics()
    )

    val discoveredLaptops: StateFlow<List<DiscoveredLaptop>> = wifiDiscoveryManager.discoveredLaptops
    val isScanningWifi: StateFlow<Boolean> = wifiDiscoveryManager.isScanning
    val bondedBtDevices: StateFlow<List<BondedBtDevice>> = bluetoothHidManager.bondedDevices
    val btStatusHint: StateFlow<String> = bluetoothHidManager.statusHint
    val httpServerUrl: StateFlow<String?> = pcServerExporter.httpServerUrl

    private val _pcServerStatusMessage = MutableStateFlow<String?>(null)
    val pcServerStatusMessage: StateFlow<String?> = _pcServerStatusMessage.asStateFlow()

    val activeShortcutProfile: StateFlow<ShortcutProfile> = _settings
        .map { ShortcutProfile.byId(it.activeShortcutProfileId) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ShortcutProfile.byId(initialSettings.activeShortcutProfileId)
        )

    val orderedShortcuts: StateFlow<List<WindowsShortcut>> = _settings
        .map { cfg ->
            ShortcutRepository.resolveShortcutsForProfile(
                profile = ShortcutProfile.byId(cfg.activeShortcutProfileId),
                customOrdersByProfile = cfg.profileShortcutOrders,
                legacyGeneralOrder = cfg.shortcutOrder
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ShortcutRepository.resolveShortcutsForProfile(
                profile = ShortcutProfile.byId(initialSettings.activeShortcutProfileId),
                customOrdersByProfile = initialSettings.profileShortcutOrders,
                legacyGeneralOrder = initialSettings.shortcutOrder
            )
        )

    private val _inputMode = MutableStateFlow(InputMode.TRACKPAD)
    val inputMode: StateFlow<InputMode> = _inputMode.asStateFlow()

    private val _deckSubMode = MutableStateFlow(DeckSubMode.SHORTCUTS)
    val deckSubMode: StateFlow<DeckSubMode> = _deckSubMode.asStateFlow()

    private val _activeTooltipShortcut = MutableStateFlow<WindowsShortcut?>(null)
    val activeTooltipShortcut: StateFlow<WindowsShortcut?> = _activeTooltipShortcut.asStateFlow()

    private val _customBackgroundBitmap = MutableStateFlow<Bitmap?>(null)
    val customBackgroundBitmap: StateFlow<Bitmap?> = _customBackgroundBitmap.asStateFlow()

    private val _founderPhotoBitmap = MutableStateFlow<Bitmap?>(null)
    val founderPhotoBitmap: StateFlow<Bitmap?> = _founderPhotoBitmap.asStateFlow()

    private val _latchedModifiers = MutableStateFlow<Set<String>>(emptySet())
    val latchedModifiers: StateFlow<Set<String>> = _latchedModifiers.asStateFlow()

    private val _capsLockOn = MutableStateFlow(false)
    val capsLockOn: StateFlow<Boolean> = _capsLockOn.asStateFlow()

    private val _fnModeOn = MutableStateFlow(false)
    val fnModeOn: StateFlow<Boolean> = _fnModeOn.asStateFlow()

    private val _tamilComposePreview = MutableStateFlow("")
    val tamilComposePreview: StateFlow<String> = _tamilComposePreview.asStateFlow()

    private val _contextMenuNavigatorVisible = MutableStateFlow(false)
    val contextMenuNavigatorVisible: StateFlow<Boolean> = _contextMenuNavigatorVisible.asStateFlow()

    private var lastTamilConsonantOrCluster: String = ""
    private var lastLoadedBgPath: String? = null
    private var lastLoadedFounderPath: String? = null
    private var sensitivitySaveJob: Job? = null
    private var scrollSaveJob: Job? = null
    private var glowSaveJob: Job? = null
    private var volumeSaveJob: Job? = null

    init {
        // Non-blocking background prewarm of ONLY the saved theme scene (zero main-thread stall)
        ThemeBackgroundEngine.prewarmSingleThemeAsync(AirKeyThemes.byId(initialSettings.themeId))

        inputDispatchEngine.activeMode = initialSettings.connectionMode
        soundEngine.configure(
            profile = initialSettings.soundProfile,
            volume = initialSettings.soundVolume,
            keyUpEnabled = initialSettings.keyUpSoundEnabled
        )

        viewModelScope.launch {
            loadCustomBackground(initialSettings.customBackgroundPath)
            loadFounderPhoto(initialSettings.founderPhotoPath)
        }

        // Keep DataStore in sync while preserving synchronous atomic updates
        viewModelScope.launch {
            settingsStore.settingsFlow.collect { cfg ->
                _settings.value = cfg
                inputDispatchEngine.activeMode = cfg.connectionMode
                soundEngine.configure(
                    profile = cfg.soundProfile,
                    volume = cfg.soundVolume,
                    keyUpEnabled = cfg.keyUpSoundEnabled
                )
                if (cfg.customBackgroundPath != lastLoadedBgPath) {
                    loadCustomBackground(cfg.customBackgroundPath)
                }
                if (cfg.founderPhotoPath != lastLoadedFounderPath) {
                    loadFounderPhoto(cfg.founderPhotoPath)
                }
            }
        }

        // Initial startup auto-setup based on saved connection mode
        viewModelScope.launch {
            if (initialSettings.connectionMode == ConnectionMode.WIFI_5GHZ) {
                runWifiAutoDiscovery(autoConnect = true)
            } else if (bluetoothHidManager.hasRequiredPermissions()) {
                bluetoothHidManager.initializeAndRegister()
            }
        }

        startWifiWatchdogLoop()
    }

    private fun startWifiWatchdogLoop() {
        viewModelScope.launch {
            while (isActive) {
                delay(6_500L)
                val cfg = _settings.value
                if (cfg.connectionMode == ConnectionMode.WIFI_5GHZ && !userPausedWifiWatchdog) {
                    val state = webSocketManager.connectionState.value
                    if ((state is ConnectionState.Error || state is ConnectionState.Disconnected) &&
                        !wifiDiscoveryManager.isScanning.value
                    ) {
                        runWifiAutoDiscovery(autoConnect = true)
                    }
                }
            }
        }
    }

    private suspend fun loadCustomBackground(path: String) {
        if (path == lastLoadedBgPath) return
        lastLoadedBgPath = path
        if (path.isBlank()) {
            _customBackgroundBitmap.value = null
            return
        }
        val decoded = withContext(Dispatchers.IO) {
            val file = File(path)
            if (file.exists()) BitmapFactory.decodeFile(file.absolutePath) else null
        }
        _customBackgroundBitmap.value = decoded
    }

    private suspend fun loadFounderPhoto(path: String) {
        if (path == lastLoadedFounderPath) return
        lastLoadedFounderPath = path
        if (path.isBlank()) {
            _founderPhotoBitmap.value = null
            return
        }
        val decoded = withContext(Dispatchers.IO) {
            try {
                val file = File(path)
                if (file.exists()) BitmapFactory.decodeFile(file.absolutePath) else null
            } catch (_: Exception) {
                null
            }
        }
        _founderPhotoBitmap.value = decoded
    }

    fun switchMode(mode: InputMode) {
        if (_inputMode.value != mode) {
            _activeTooltipShortcut.value = null
            _contextMenuNavigatorVisible.value = false
            _inputMode.value = mode
            soundEngine.playModeSwitch()
            performHapticTick(heavy = true)
        }
    }

    fun selectDeckSubMode(mode: DeckSubMode) {
        if (_deckSubMode.value != mode) {
            _activeTooltipShortcut.value = null
            _deckSubMode.value = mode
            soundEngine.playModeSwitch()
            performHapticTick()
        }
    }

    fun toggleKeyboardLanguage() {
        val next = if (_settings.value.keyboardLanguage == KeyboardLanguage.ENGLISH) {
            KeyboardLanguage.TAMIL
        } else {
            KeyboardLanguage.ENGLISH
        }
        lastTamilConsonantOrCluster = ""
        _tamilComposePreview.value = ""
        _latchedModifiers.value = emptySet()
        _settings.value = _settings.value.copy(keyboardLanguage = next)
        soundEngine.playModeSwitch()
        performHapticTick(heavy = true)
        viewModelScope.launch {
            settingsStore.updateKeyboardLanguage(next)
        }
    }

    fun switchConnectionMode(mode: ConnectionMode) {
        if (_settings.value.connectionMode == mode) return
        soundEngine.playModeSwitch()
        performHapticTick(heavy = true)
        _settings.value = _settings.value.copy(connectionMode = mode)
        inputDispatchEngine.activeMode = mode
        viewModelScope.launch {
            if (mode == ConnectionMode.BLUETOOTH_HID) {
                userPausedWifiWatchdog = true
                udpFastLaneClient.clearTarget()
                webSocketManager.disconnect()
                settingsStore.updateConnectionMode(mode)
                if (bluetoothHidManager.hasRequiredPermissions()) {
                    bluetoothHidManager.initializeAndRegister()
                } else {
                    bluetoothHidManager.refreshBondedDevices()
                }
            } else {
                userPausedWifiWatchdog = false
                bluetoothHidManager.disconnectHost()
                settingsStore.updateConnectionMode(mode)
                runWifiAutoDiscovery(autoConnect = true)
            }
        }
    }

    fun runWifiAutoDiscovery(autoConnect: Boolean = true) {
        if (autoConnect) {
            userPausedWifiWatchdog = false
        }
        viewModelScope.launch {
            val currentWs = webSocketManager.connectionState.value
            if (currentWs is ConnectionState.Disconnected || currentWs is ConnectionState.Error) {
                webSocketManager.notifyDiscoveringHost("Scanning 5 GHz Wi-Fi…")
            }
            val results = wifiDiscoveryManager.discoverLaptops()
            if (autoConnect && results.isNotEmpty()) {
                val preferred = _settings.value.preferredHostname.trim()
                val match = if (preferred.isNotBlank()) {
                    results.firstOrNull { it.hostname.equals(preferred, ignoreCase = true) }
                        ?: results.first()
                } else {
                    results.first()
                }
                _settings.value = _settings.value.copy(
                    ipAddress = match.ip,
                    port = match.port,
                    preferredHostname = match.hostname
                )
                settingsStore.updateConnection(match.ip, match.port, match.hostname)
                if (_settings.value.connectionMode == ConnectionMode.WIFI_5GHZ) {
                    withContext(Dispatchers.IO) {
                        udpFastLaneClient.setTarget(match.ip, match.udpPort)
                    }
                    webSocketManager.connect(match.ip, match.port, match.hostname)
                }
            } else if (autoConnect && results.isEmpty() && _settings.value.connectionMode == ConnectionMode.WIFI_5GHZ) {
                webSocketManager.markDiscoveryStandby("No pc_receiver found on 5 GHz Wi-Fi — watchdog retrying…")
            }
        }
    }

    fun connectToDiscoveredLaptop(laptop: DiscoveredLaptop) {
        userPausedWifiWatchdog = false
        _settings.value = _settings.value.copy(
            connectionMode = ConnectionMode.WIFI_5GHZ,
            ipAddress = laptop.ip,
            port = laptop.port,
            preferredHostname = laptop.hostname
        )
        inputDispatchEngine.activeMode = ConnectionMode.WIFI_5GHZ
        viewModelScope.launch {
            settingsStore.updateConnectionMode(ConnectionMode.WIFI_5GHZ)
            settingsStore.updateConnection(laptop.ip, laptop.port, laptop.hostname)
            withContext(Dispatchers.IO) {
                udpFastLaneClient.setTarget(laptop.ip, laptop.udpPort)
            }
            webSocketManager.connect(laptop.ip, laptop.port, laptop.hostname)
        }
    }

    fun connectManualWifi(ip: String, port: Int, hostname: String? = null) {
        userPausedWifiWatchdog = false
        val cleanHost = hostname?.trim().takeIf { !it.isNullOrBlank() }
        val cleanIp = ip.trim()
        _settings.value = _settings.value.copy(
            connectionMode = ConnectionMode.WIFI_5GHZ,
            ipAddress = cleanIp,
            port = port,
            preferredHostname = cleanHost ?: _settings.value.preferredHostname
        )
        inputDispatchEngine.activeMode = ConnectionMode.WIFI_5GHZ
        viewModelScope.launch {
            settingsStore.updateConnectionMode(ConnectionMode.WIFI_5GHZ)
            settingsStore.updateConnection(cleanIp, port, cleanHost)
            withContext(Dispatchers.IO) {
                udpFastLaneClient.setTarget(cleanIp, UdpFastLaneClient.DEFAULT_UDP_PORT)
            }
            webSocketManager.connect(
                ip = cleanIp,
                port = port,
                hostname = cleanHost ?: _settings.value.preferredHostname.ifBlank { null }
            )
        }
    }

    fun connectWithCurrentSettings() {
        val current = _settings.value
        if (current.connectionMode == ConnectionMode.WIFI_5GHZ) {
            userPausedWifiWatchdog = false
            viewModelScope.launch {
                webSocketManager.notifyDiscoveringHost("Scanning 5 GHz Wi-Fi…")
                val discovered = wifiDiscoveryManager.discoverLaptops(timeoutMs = 1000L)
                if (discovered.isNotEmpty()) {
                    val match = discovered.firstOrNull {
                        current.preferredHostname.isNotBlank() &&
                            it.hostname.equals(current.preferredHostname, ignoreCase = true)
                    } ?: discovered.first()
                    _settings.value = _settings.value.copy(
                        ipAddress = match.ip,
                        port = match.port,
                        preferredHostname = match.hostname
                    )
                    settingsStore.updateConnection(match.ip, match.port, match.hostname)
                    withContext(Dispatchers.IO) {
                        udpFastLaneClient.setTarget(match.ip, match.udpPort)
                    }
                    webSocketManager.connect(match.ip, match.port, match.hostname)
                } else {
                    withContext(Dispatchers.IO) {
                        udpFastLaneClient.setTarget(
                            current.ipAddress,
                            UdpFastLaneClient.DEFAULT_UDP_PORT
                        )
                    }
                    webSocketManager.connect(
                        ip = current.ipAddress,
                        port = current.port,
                        hostname = current.preferredHostname.ifBlank { null }
                    )
                }
            }
        } else {
            bluetoothHidManager.initializeAndRegister()
            val firstBonded = bluetoothHidManager.bondedDevices.value.firstOrNull()
            if (firstBonded != null) {
                bluetoothHidManager.connectToHost(firstBonded.address)
            }
        }
    }

    fun disconnect() {
        releaseAllActiveInputs(pauseTransport = false)
        if (_settings.value.connectionMode == ConnectionMode.WIFI_5GHZ) {
            userPausedWifiWatchdog = true
            udpFastLaneClient.clearTarget()
            webSocketManager.disconnect()
        } else {
            bluetoothHidManager.disconnectHost()
        }
    }

    fun releaseAllActiveInputs(pauseTransport: Boolean = false) {
        _latchedModifiers.value = emptySet()
        _activeTooltipShortcut.value = null
        _contextMenuNavigatorVisible.value = false
        lastTamilConsonantOrCluster = ""
        inputDispatchEngine.clearPendingState(pauseLoop = pauseTransport)
        if (_settings.value.connectionMode == ConnectionMode.WIFI_5GHZ) {
            if (webSocketManager.isConnected()) {
                webSocketManager.sendReleaseAll()
            }
        } else {
            bluetoothHidManager.releaseAllInputs()
        }
    }

    fun onAppBackgrounded() {
        releaseAllActiveInputs(pauseTransport = true)
    }

    fun onAppForegrounded() {
        inputDispatchEngine.resumeLoop()
    }

    fun runLatencyProbeNow() {
        if (_settings.value.connectionMode == ConnectionMode.WIFI_5GHZ) {
            webSocketManager.sendPingNow()
        }
    }

    fun requiredBluetoothPermissions(): Array<String> = bluetoothHidManager.requiredPermissions()

    fun hasBluetoothPermissions(): Boolean = bluetoothHidManager.hasRequiredPermissions()

    fun onBluetoothPermissionsResult() {
        bluetoothHidManager.refreshBondedDevices()
        if (bluetoothHidManager.hasRequiredPermissions()) {
            bluetoothHidManager.initializeAndRegister()
        }
    }

    fun refreshBluetoothDevices() {
        bluetoothHidManager.refreshBondedDevices()
        if (bluetoothHidManager.hasRequiredPermissions()) {
            bluetoothHidManager.initializeAndRegister()
        }
    }

    fun connectBluetoothHost(address: String) {
        _settings.value = _settings.value.copy(connectionMode = ConnectionMode.BLUETOOTH_HID)
        inputDispatchEngine.activeMode = ConnectionMode.BLUETOOTH_HID
        viewModelScope.launch {
            settingsStore.updateConnectionMode(ConnectionMode.BLUETOOTH_HID)
            bluetoothHidManager.connectToHost(address)
        }
    }

    fun updateSensitivity(value: Float) {
        _settings.value = _settings.value.copy(sensitivity = value)
        sensitivitySaveJob?.cancel()
        sensitivitySaveJob = viewModelScope.launch {
            delay(200L)
            settingsStore.updateSensitivity(value)
        }
    }

    fun toggleSniperMode() {
        updateSniperMode(!_settings.value.sniperModeEnabled)
    }

    fun updateSniperMode(enabled: Boolean) {
        _settings.value = _settings.value.copy(sniperModeEnabled = enabled)
        soundEngine.playModeSwitch()
        performHapticTick(heavy = true)
        viewModelScope.launch { settingsStore.updateSniperMode(enabled) }
    }

    fun updateScrollSpeed(value: Float) {
        _settings.value = _settings.value.copy(scrollSpeed = value)
        scrollSaveJob?.cancel()
        scrollSaveJob = viewModelScope.launch {
            delay(200L)
            settingsStore.updateScrollSpeed(value)
        }
    }

    fun updateGlowIntensity(value: Float) {
        _settings.value = _settings.value.copy(glowIntensity = value)
        glowSaveJob?.cancel()
        glowSaveJob = viewModelScope.launch {
            delay(200L)
            settingsStore.updateGlowIntensity(value)
        }
    }

    fun updateHaptics(enabled: Boolean) {
        _settings.value = _settings.value.copy(hapticsEnabled = enabled)
        viewModelScope.launch { settingsStore.updateHaptics(enabled) }
    }

    fun updateSoundProfile(profile: MechanicalSoundProfile) {
        _settings.value = _settings.value.copy(soundProfile = profile)
        soundEngine.configure(
            profile = profile,
            volume = _settings.value.soundVolume,
            keyUpEnabled = _settings.value.keyUpSoundEnabled
        )
        if (profile != MechanicalSoundProfile.SILENT_OFF) {
            soundEngine.playKeyDown()
        }
        viewModelScope.launch { settingsStore.updateSoundProfile(profile) }
    }

    fun updateSoundVolume(volume: Float) {
        _settings.value = _settings.value.copy(soundVolume = volume)
        soundEngine.configure(
            profile = _settings.value.soundProfile,
            volume = volume,
            keyUpEnabled = _settings.value.keyUpSoundEnabled
        )
        volumeSaveJob?.cancel()
        volumeSaveJob = viewModelScope.launch {
            delay(200L)
            settingsStore.updateSoundVolume(volume)
        }
    }

    fun updateKeyUpSound(enabled: Boolean) {
        _settings.value = _settings.value.copy(keyUpSoundEnabled = enabled)
        soundEngine.configure(
            profile = _settings.value.soundProfile,
            volume = _settings.value.soundVolume,
            keyUpEnabled = enabled
        )
        viewModelScope.launch { settingsStore.updateKeyUpSound(enabled) }
    }

    fun playPreviewKeySound() {
        soundEngine.playKeyDown()
    }

    fun selectTheme(themeId: String) {
        // 1. Atomic synchronous write guarantees persistence even on immediate app kill
        settingsStore.commitThemeSync(themeId)
        // 2. Non-blocking background render if not already cached
        ThemeBackgroundEngine.prewarmSingleThemeAsync(AirKeyThemes.byId(themeId))
        // 3. Instant UI update on exact tap frame
        _settings.value = _settings.value.copy(themeId = themeId)
        soundEngine.playModeSwitch()
        performHapticTick()
        viewModelScope.launch {
            settingsStore.updateTheme(themeId)
        }
    }

    fun setCustomBackgroundPath(path: String) {
        _settings.value = _settings.value.copy(customBackgroundPath = path)
        viewModelScope.launch {
            settingsStore.updateCustomBackgroundPath(path)
            loadCustomBackground(path)
        }
    }

    fun clearCustomBackground() {
        _settings.value = _settings.value.copy(customBackgroundPath = "")
        _customBackgroundBitmap.value = null
        viewModelScope.launch {
            settingsStore.updateCustomBackgroundPath("")
        }
    }

    fun saveFounderPhotoFromUri(uri: Uri) {
        viewModelScope.launch {
            val savedPath = withContext(Dispatchers.IO) {
                try {
                    val ctx = getApplication<Application>()
                    val target = File(ctx.filesDir, "founder_photo.jpg")
                    ctx.contentResolver.openInputStream(uri)?.use { input ->
                        FileOutputStream(target).use { output ->
                            input.copyTo(output)
                        }
                    } ?: return@withContext null
                    val decoded = BitmapFactory.decodeFile(target.absolutePath)
                    if (decoded == null) {
                        target.delete()
                        null
                    } else {
                        target.absolutePath
                    }
                } catch (_: Exception) {
                    null
                }
            }
            if (!savedPath.isNullOrBlank()) {
                _settings.value = _settings.value.copy(founderPhotoPath = savedPath)
                settingsStore.updateFounderPhotoPath(savedPath)
                loadFounderPhoto(savedPath)
            }
        }
    }

    fun clearFounderPhoto() {
        val oldPath = _settings.value.founderPhotoPath
        _settings.value = _settings.value.copy(founderPhotoPath = "")
        _founderPhotoBitmap.value = null
        viewModelScope.launch {
            if (oldPath.isNotBlank()) {
                withContext(Dispatchers.IO) {
                    try { File(oldPath).delete() } catch (_: Exception) {}
                }
            }
            settingsStore.updateFounderPhotoPath("")
        }
    }

    fun selectShortcutProfile(profile: ShortcutProfile) {
        if (_settings.value.activeShortcutProfileId == profile.id) return
        _activeTooltipShortcut.value = null
        _settings.value = _settings.value.copy(activeShortcutProfileId = profile.id)
        soundEngine.playModeSwitch()
        performHapticTick()
        viewModelScope.launch { settingsStore.updateActiveShortcutProfile(profile) }
    }

    private fun persistActiveProfileOrder(updatedIds: List<String>) {
        val currentCfg = _settings.value
        val activeProfileId = currentCfg.activeShortcutProfileId
        val nextProfileOrders = currentCfg.profileShortcutOrders.toMutableMap()
        if (updatedIds.isEmpty()) {
            nextProfileOrders.remove(activeProfileId)
        } else {
            nextProfileOrders[activeProfileId] = updatedIds
        }
        val nextLegacyGeneral = if (activeProfileId == ShortcutProfile.GENERAL_WINDOWS.id) {
            updatedIds
        } else {
            currentCfg.shortcutOrder
        }
        _settings.value = currentCfg.copy(
            shortcutOrder = nextLegacyGeneral,
            profileShortcutOrders = nextProfileOrders
        )
        viewModelScope.launch {
            settingsStore.updateProfileShortcutOrders(nextProfileOrders)
            if (activeProfileId == ShortcutProfile.GENERAL_WINDOWS.id) {
                settingsStore.updateShortcutOrder(updatedIds)
            }
        }
    }

    fun moveShortcutUp(shortcutId: String) {
        val currentIds = orderedShortcuts.value.map { it.id }.toMutableList()
        val index = currentIds.indexOf(shortcutId)
        if (index > 0) {
            val item = currentIds.removeAt(index)
            currentIds.add(index - 1, item)
            persistActiveProfileOrder(currentIds)
            performHapticTick()
        }
    }

    fun moveShortcutDown(shortcutId: String) {
        val currentIds = orderedShortcuts.value.map { it.id }.toMutableList()
        val index = currentIds.indexOf(shortcutId)
        if (index in 0 until currentIds.lastIndex) {
            val item = currentIds.removeAt(index)
            currentIds.add(index + 1, item)
            persistActiveProfileOrder(currentIds)
            performHapticTick()
        }
    }

    fun pinShortcutToTop(shortcutId: String) {
        val currentIds = orderedShortcuts.value.map { it.id }.toMutableList()
        if (currentIds.remove(shortcutId)) {
            currentIds.add(0, shortcutId)
            persistActiveProfileOrder(currentIds)
            performHapticTick(heavy = true)
        }
    }

    fun resetShortcutsToGlobalPopularity() {
        persistActiveProfileOrder(emptyList())
        performHapticTick(heavy = true)
    }

    fun showShortcutTooltip(shortcut: WindowsShortcut) {
        _activeTooltipShortcut.value = shortcut
        performHapticTick(heavy = true)
    }

    fun dismissShortcutTooltip() {
        _activeTooltipShortcut.value = null
    }

    fun executeShortcut(shortcut: WindowsShortcut) {
        soundEngine.playKeyDown()
        inputDispatchEngine.enqueue(InputCommand.Shortcut(shortcut.keys))
        performHapticTick()
    }

    fun sendMediaAction(action: String) {
        soundEngine.playKeyDown()
        inputDispatchEngine.enqueue(InputCommand.MediaControl(action))
        performHapticTick()
    }

    fun sendPresentationAction(action: String) {
        soundEngine.playKeyDown()
        inputDispatchEngine.enqueue(InputCommand.PresentationControl(action))
        performHapticTick()
    }

    fun onTrackpadMove(rawDx: Float, rawDy: Float) {
        val sens = _settings.value.effectiveSensitivity
        inputDispatchEngine.enqueue(InputCommand.Move(rawDx * sens, rawDy * sens))
    }

    fun onTrackpadTap() {
        _contextMenuNavigatorVisible.value = false
        soundEngine.playMouseClickDown()
        inputDispatchEngine.enqueue(InputCommand.LeftClick)
        performHapticTick()
    }

    fun onTrackpadScroll(rawDx: Float, rawDy: Float) {
        val speed = _settings.value.scrollSpeed
        inputDispatchEngine.enqueue(InputCommand.Scroll(rawDx * speed, rawDy * speed))
    }

    fun onLeftButtonDown() {
        _contextMenuNavigatorVisible.value = false
        soundEngine.playMouseClickDown()
        inputDispatchEngine.enqueue(InputCommand.LeftDown)
        performHapticTick()
    }

    fun onLeftButtonUp() {
        soundEngine.playMouseClickUp()
        inputDispatchEngine.enqueue(InputCommand.LeftUp)
    }

    fun onMiddleButtonClick() {
        _contextMenuNavigatorVisible.value = false
        soundEngine.playMouseClickDown()
        inputDispatchEngine.enqueue(InputCommand.MiddleClick)
        performHapticTick()
    }

    fun onRightButtonClick() {
        soundEngine.playMouseClickDown()
        inputDispatchEngine.enqueue(InputCommand.RightClick)
        _contextMenuNavigatorVisible.value = true
        performHapticTick()
    }

    fun dismissContextMenuNavigator() {
        _contextMenuNavigatorVisible.value = false
    }

    fun contextMenuNavigateUp() {
        soundEngine.playKeyDown()
        inputDispatchEngine.enqueue(InputCommand.KeyPress("up"))
        performHapticTick()
    }

    fun contextMenuNavigateDown() {
        soundEngine.playKeyDown()
        inputDispatchEngine.enqueue(InputCommand.KeyPress("down"))
        performHapticTick()
    }

    fun contextMenuExpandSubmenu() {
        soundEngine.playKeyDown()
        inputDispatchEngine.enqueue(InputCommand.KeyPress("right"))
        performHapticTick()
    }

    fun contextMenuConfirmOk() {
        soundEngine.playKeyDown()
        inputDispatchEngine.enqueue(InputCommand.KeyPress("enter"))
        _contextMenuNavigatorVisible.value = false
        performHapticTick(heavy = true)
    }

    fun contextMenuCancelEsc() {
        soundEngine.playKeyDown()
        inputDispatchEngine.enqueue(InputCommand.KeyPress("esc"))
        _contextMenuNavigatorVisible.value = false
        performHapticTick()
    }

    fun contextMenuQuickAction(action: ContextMenuQuickAction) {
        soundEngine.playKeyDown()
        inputDispatchEngine.enqueue(action.command)
        _contextMenuNavigatorVisible.value = false
        performHapticTick(heavy = true)
    }

    fun onKeyboardKeyDownSound() {
        soundEngine.playKeyDown()
    }

    fun onKeyboardKeyUpSound() {
        soundEngine.playKeyUp()
    }

    fun onKeyboardKeyTap(keyCode: String) {
        performHapticTick()
        when (keyCode) {
            "lang_switch" -> toggleKeyboardLanguage()
            "shift", "ctrl", "alt", "win" -> {
                val updated = _latchedModifiers.value.toMutableSet()
                if (!updated.add(keyCode)) {
                    updated.remove(keyCode)
                }
                _latchedModifiers.value = updated
            }
            "capslock" -> {
                _capsLockOn.value = !_capsLockOn.value
                inputDispatchEngine.enqueue(InputCommand.KeyPress("capslock", emptyList()))
            }
            "fn" -> {
                _fnModeOn.value = !_fnModeOn.value
            }
            else -> {
                val activeMods = _latchedModifiers.value.toList()
                val effectiveKey = if (
                    keyCode.length == 1 &&
                    keyCode[0].isLetter() &&
                    _capsLockOn.value &&
                    "shift" !in activeMods
                ) {
                    keyCode.uppercase()
                } else {
                    keyCode
                }
                inputDispatchEngine.enqueue(InputCommand.KeyPress(effectiveKey, activeMods))
                if (activeMods.isNotEmpty()) {
                    _latchedModifiers.value = emptySet()
                }
            }
        }
    }

    /**
     * Handles Tamil Unicode keyboard taps (vowels, consonants, Grantha clusters, vowel signs/pulli,
     * and navigation/control keys) and streams exact Unicode codepoints to Windows.
     */
    fun onTamilKeyTap(token: String, isVowelSign: Boolean) {
        performHapticTick()
        when (token) {
            "lang_switch" -> toggleKeyboardLanguage()
            "esc", "backspace", "delete", "enter", "space", "left", "right" -> {
                lastTamilConsonantOrCluster = ""
                if (token == "backspace" || token == "enter" || token == "space") {
                    _tamilComposePreview.value = ""
                }
                inputDispatchEngine.enqueue(InputCommand.KeyPress(token, emptyList()))
            }
            else -> {
                if (isVowelSign) {
                    if (lastTamilConsonantOrCluster.isNotEmpty()) {
                        val combined = lastTamilConsonantOrCluster + token
                        _tamilComposePreview.value = "$lastTamilConsonantOrCluster + $token → $combined"
                        lastTamilConsonantOrCluster = ""
                    } else {
                        _tamilComposePreview.value = token
                    }
                } else {
                    lastTamilConsonantOrCluster = token
                    _tamilComposePreview.value = token
                }
                inputDispatchEngine.enqueue(InputCommand.TypeText(token))
            }
        }
    }

    fun sendTypedPhraseToPc(text: String) {
        if (text.isBlank()) return
        inputDispatchEngine.enqueue(InputCommand.TypeText(text))
        performHapticTick()
    }

    fun sendClipboardToPc(text: String): Pair<Boolean, String> {
        if (text.isBlank()) {
            return false to "Clipboard text is empty."
        }
        return if (_settings.value.connectionMode == ConnectionMode.WIFI_5GHZ) {
            if (!webSocketManager.isConnected()) {
                false to "Not connected to laptop over 5 GHz Wi-Fi. Connect first."
            } else {
                val sent = webSocketManager.sendClipboardSync(text)
                if (sent) {
                    performHapticTick()
                    true to "Pasted ${text.length} chars to laptop clipboard & cursor."
                } else {
                    false to "Failed to send clipboard — check laptop connection."
                }
            }
        } else {
            if (!bluetoothHidManager.isConnected()) {
                false to "Not connected to laptop over Bluetooth HID."
            } else if (text.any { it.code > 127 }) {
                false to "Tamil / Unicode paste requires 5 GHz Wi-Fi mode (BT HID is ASCII-only)."
            } else {
                inputDispatchEngine.enqueue(InputCommand.TypeText(text))
                performHapticTick()
                true to "Typed ${text.length} ASCII chars via Bluetooth HID."
            }
        }
    }

    fun ejectSession(onComplete: () -> Unit) {
        userPausedWifiWatchdog = true
        _latchedModifiers.value = emptySet()
        _activeTooltipShortcut.value = null
        _contextMenuNavigatorVisible.value = false
        lastTamilConsonantOrCluster = ""
        inputDispatchEngine.clearPendingState(pauseLoop = true)
        performHapticTick(heavy = true)
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                if (_settings.value.connectionMode == ConnectionMode.WIFI_5GHZ) {
                    udpFastLaneClient.clearTarget()
                    webSocketManager.sendEjectAndAwaitAck(timeoutMs = 350L)
                } else {
                    bluetoothHidManager.releaseAllInputs()
                    bluetoothHidManager.disconnectHost()
                }
                pcServerExporter.stopWifiHttpServer()
                inputDispatchEngine.shutdown()
            }
            onComplete()
        }
    }

    fun downloadPcServerFile(assetName: String, mimeType: String) {
        viewModelScope.launch {
            val result = pcServerExporter.saveAssetToDownloads(assetName, mimeType)
            _pcServerStatusMessage.value = result.getOrElse {
                "Export failed: ${it.localizedMessage ?: "Unknown error"}"
            }
            performHapticTick()
        }
    }

    fun downloadAllPcServerFiles() {
        viewModelScope.launch {
            val r1 = pcServerExporter.saveAssetToDownloads("pc_receiver.py", "text/x-python")
            val r2 = pcServerExporter.saveAssetToDownloads("run_pc_server.bat", "application/octet-stream")
            _pcServerStatusMessage.value = if (r1.isSuccess && r2.isSuccess) {
                "Saved pc_receiver.py & run_pc_server.bat to Downloads/AirKey/"
            } else {
                r1.exceptionOrNull()?.localizedMessage
                    ?: r2.exceptionOrNull()?.localizedMessage
                    ?: "Could not save files"
            }
            performHapticTick(heavy = true)
        }
    }

    fun buildSharePcServerIntent(): Intent? = pcServerExporter.buildSharePcServerIntent()

    fun toggleWifiHttpServer() {
        pcServerExporter.toggleWifiHttpServer(viewModelScope)
        performHapticTick()
    }

    fun clearPcServerStatusMessage() {
        _pcServerStatusMessage.value = null
    }

    fun performHapticTick(heavy: Boolean = false) {
        if (!_settings.value.hapticsEnabled) return
        val vib = vibrator ?: return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val effectId = if (heavy) {
                    VibrationEffect.EFFECT_HEAVY_CLICK
                } else {
                    VibrationEffect.EFFECT_TICK
                }
                vib.vibrate(VibrationEffect.createPredefined(effectId))
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(if (heavy) 24L else 12L)
            }
        } catch (_: Exception) {
        }
    }

    override fun onCleared() {
        releaseAllActiveInputs(pauseTransport = true)
        soundEngine.release()
        inputDispatchEngine.shutdown()
        udpFastLaneClient.shutdown()
        webSocketManager.shutdown()
        bluetoothHidManager.shutdown()
        pcServerExporter.stopWifiHttpServer()
        super.onCleared()
    }
}
