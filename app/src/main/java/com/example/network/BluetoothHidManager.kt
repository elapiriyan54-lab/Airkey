package com.example.network

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothHidDevice
import android.bluetooth.BluetoothHidDeviceAppQosSettings
import android.bluetooth.BluetoothHidDeviceAppSdpSettings
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import com.example.model.BondedBtDevice
import com.example.model.ConnectionState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.Executors
import kotlin.math.roundToInt

private const val TAG = "BluetoothHidManager"

private const val REPORT_ID_MOUSE = 1
private const val REPORT_ID_KEYBOARD = 2
private const val REPORT_ID_CONSUMER = 3

/**
 * Mode B: Driverless Bluetooth HID Peripheral (Composite Mouse + Keyboard + Consumer Media).
 * Uses Android's native BluetoothHidDevice API (Android 9 / API 28+) with zero PC software required.
 */
class BluetoothHidManager(private val context: Context) {

    private val bluetoothManager =
        context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
    private val bluetoothAdapter: BluetoothAdapter? = bluetoothManager?.adapter

    private val callbackExecutor = Executors.newSingleThreadExecutor()

    private val _connectionState = MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)
    val connectionState: StateFlow<ConnectionState> = _connectionState.asStateFlow()

    private val _bondedDevices = MutableStateFlow<List<BondedBtDevice>>(emptyList())
    val bondedDevices: StateFlow<List<BondedBtDevice>> = _bondedDevices.asStateFlow()

    private val _statusHint = MutableStateFlow(
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            "Bluetooth HID requires Android 9 (API 28) or newer. Use 5 GHz Wi-Fi mode on this device."
        } else {
            "Pair your laptop in Android Bluetooth settings, then tap it below to connect."
        }
    )
    val statusHint: StateFlow<String> = _statusHint.asStateFlow()

    private var hidDevice: BluetoothHidDevice? = null
    private var connectedHost: BluetoothDevice? = null
    private var pendingHostAddress: String? = null
    private var isAppRegistered = false
    private var currentMouseButtons: Int = 0
    private var scrollRemainderY = 0f
    private var scrollRemainderX = 0f

    fun requiredPermissions(): Array<String> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            arrayOf(
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.BLUETOOTH_ADVERTISE,
                Manifest.permission.BLUETOOTH_SCAN
            )
        } else {
            emptyArray()
        }
    }

    fun hasRequiredPermissions(): Boolean {
        return requiredPermissions().all { perm ->
            ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED
        }
    }

    @SuppressLint("MissingPermission")
    fun refreshBondedDevices() {
        val adapter = bluetoothAdapter
        if (adapter == null) {
            _statusHint.value = "Bluetooth adapter unavailable on this device."
            _bondedDevices.value = emptyList()
            return
        }
        if (!adapter.isEnabled) {
            _statusHint.value = "Turn on Bluetooth in system settings to pair with your laptop."
            _bondedDevices.value = emptyList()
            return
        }
        if (!hasRequiredPermissions()) {
            _statusHint.value = "Grant Bluetooth permissions to discover and connect paired laptops."
            return
        }

        val list = try {
            adapter.bondedDevices.orEmpty().map { dev ->
                BondedBtDevice(
                    name = dev.name ?: "Bluetooth Host",
                    address = dev.address,
                    isConnected = connectedHost?.address == dev.address
                )
            }.sortedBy { it.name.lowercase() }
        } catch (e: SecurityException) {
            Log.e(TAG, "Missing Bluetooth permission", e)
            emptyList()
        }
        _bondedDevices.value = list
    }

    @SuppressLint("MissingPermission")
    fun initializeAndRegister() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            _connectionState.value = ConnectionState.Error("Bluetooth HID requires Android 9+")
            return
        }
        val adapter = bluetoothAdapter
        if (adapter == null || !adapter.isEnabled) {
            _connectionState.value = ConnectionState.Error("Enable Bluetooth first")
            return
        }
        if (!hasRequiredPermissions()) {
            _connectionState.value = ConnectionState.Error("Bluetooth permissions required")
            return
        }

        refreshBondedDevices()

        if (hidDevice != null && isAppRegistered) {
            return
        }

        try {
            val ok = adapter.getProfileProxy(
                context,
                profileListener,
                BluetoothProfile.HID_DEVICE
            )
            if (!ok) {
                _statusHint.value = "This phone's Bluetooth stack restricted HID_DEVICE profile. Use 5 GHz Wi-Fi mode."
                _connectionState.value = ConnectionState.Error("HID profile unsupported on ROM")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to open HID_DEVICE profile proxy", e)
            _statusHint.value = "Bluetooth HID failed to start on this ROM. Use 5 GHz Wi-Fi mode."
            _connectionState.value = ConnectionState.Error(e.localizedMessage ?: "HID init error")
        }
    }

    @SuppressLint("MissingPermission")
    fun connectToHost(address: String) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return
        if (!hasRequiredPermissions()) {
            _connectionState.value = ConnectionState.Error("Bluetooth permissions required")
            return
        }
        val hid = hidDevice
        if (hid == null || !isAppRegistered) {
            pendingHostAddress = address
            _connectionState.value = ConnectionState.Connecting
            initializeAndRegister()
            _statusHint.value = "Registering Bluetooth HID profile… connecting automatically once ready."
            return
        }
        pendingHostAddress = null
        val target = bluetoothAdapter?.bondedDevices?.firstOrNull { it.address == address }
        if (target == null) {
            _connectionState.value = ConnectionState.Error("Laptop not found in paired devices")
            return
        }
        _connectionState.value = ConnectionState.Connecting
        try {
            val initiated = hid.connect(target)
            if (!initiated) {
                _connectionState.value = ConnectionState.Error("Could not initiate HID link")
                _statusHint.value = "Ensure the laptop has Bluetooth on, or remove & re-pair your phone."
            }
        } catch (e: Exception) {
            _connectionState.value = ConnectionState.Error(e.localizedMessage ?: "BT connect failed")
        }
    }

    fun isConnected(): Boolean = connectedHost != null

    fun releaseAllInputs() {
        currentMouseButtons = 0
        scrollRemainderX = 0f
        scrollRemainderY = 0f
        if (connectedHost != null && hidDevice != null) {
            sendMouseReport(0, 0, 0, 0, 0)
            sendKeyboardReport(0, emptyList())
        }
    }

    @SuppressLint("MissingPermission")
    fun disconnectHost() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return
        try {
            releaseAllInputs()
            val host = connectedHost
            if (host != null && hasRequiredPermissions()) {
                hidDevice?.disconnect(host)
            }
        } catch (_: Exception) {
        } finally {
            connectedHost = null
            _connectionState.value = ConnectionState.Disconnected
            refreshBondedDevices()
        }
    }

    @SuppressLint("MissingPermission")
    fun sendMove(dx: Float, dy: Float) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return
        val stepX = dx.roundToInt().coerceIn(-127, 127)
        val stepY = dy.roundToInt().coerceIn(-127, 127)
        if (stepX == 0 && stepY == 0) return
        sendMouseReport(currentMouseButtons, stepX, stepY, 0, 0)
    }

    fun sendLeftDown() {
        currentMouseButtons = currentMouseButtons or 0x01
        sendMouseReport(currentMouseButtons, 0, 0, 0, 0)
    }

    fun sendLeftUp() {
        currentMouseButtons = currentMouseButtons and 0x01.inv()
        sendMouseReport(currentMouseButtons, 0, 0, 0, 0)
    }

    fun sendLeftClick() {
        sendMouseReport(currentMouseButtons or 0x01, 0, 0, 0, 0)
        sleepBtReportGap()
        sendMouseReport(currentMouseButtons and 0x01.inv(), 0, 0, 0, 0)
    }

    fun sendMiddleClick() {
        sendMouseReport(currentMouseButtons or 0x04, 0, 0, 0, 0)
        sleepBtReportGap()
        sendMouseReport(currentMouseButtons and 0x04.inv(), 0, 0, 0, 0)
    }

    fun sendRightClick() {
        sendMouseReport(currentMouseButtons or 0x02, 0, 0, 0, 0)
        sleepBtReportGap()
        sendMouseReport(currentMouseButtons and 0x02.inv(), 0, 0, 0, 0)
    }

    fun sendScroll(dx: Float, dy: Float) {
        scrollRemainderY += dy * 0.12f
        scrollRemainderX += dx * 0.12f
        val vWheel = scrollRemainderY.toInt().coerceIn(-127, 127)
        val hWheel = scrollRemainderX.toInt().coerceIn(-127, 127)
        if (vWheel != 0) scrollRemainderY -= vWheel
        if (hWheel != 0) scrollRemainderX -= hWheel
        if (vWheel != 0 || hWheel != 0) {
            sendMouseReport(currentMouseButtons, 0, 0, vWheel, hWheel)
        }
    }

    fun sendShortcut(keys: List<String>) {
        var modMask = 0
        val hidCodes = mutableListOf<Byte>()
        keys.forEach { raw ->
            val modBit = modifierBit(raw)
            if (modBit != 0) {
                modMask = modMask or modBit
            } else {
                usageCodeForKey(raw)?.let { code ->
                    if (hidCodes.size < 6) hidCodes.add(code)
                }
            }
        }
        sendKeyboardReport(modMask, hidCodes)
        sleepBtReportGap()
        sendKeyboardReport(0, emptyList())
    }

    fun sendKeyPress(key: String, modifiers: List<String> = emptyList()) {
        val consumerCode = consumerUsageForKey(key)
        if (consumerCode != null) {
            sendConsumerReport(consumerCode)
            sleepBtReportGap()
            sendConsumerReport(0)
            return
        }

        var modMask = 0
        modifiers.forEach { modMask = modMask or modifierBit(it) }

        val usage = if (key.length == 1 && key[0].isUpperCase()) {
            modMask = modMask or 0x02 // Left Shift
            usageCodeForKey(key.lowercase())
        } else {
            shiftedSymbolUsage(key)?.let { (baseUsage, needsShift) ->
                if (needsShift) modMask = modMask or 0x02
                baseUsage
            } ?: usageCodeForKey(key)
        }

        if (usage != null) {
            sendKeyboardReport(modMask, listOf(usage))
            sleepBtReportGap()
            sendKeyboardReport(0, emptyList())
        } else if (modMask != 0) {
            sendKeyboardReport(modMask, emptyList())
            sleepBtReportGap()
            sendKeyboardReport(0, emptyList())
        }
    }

    private fun sleepBtReportGap() {
        try {
            Thread.sleep(5L)
        } catch (_: InterruptedException) {
        }
    }

    fun sendTypeText(text: String): Boolean {
        if (connectedHost == null || hidDevice == null) return false
        var sentAny = false
        text.forEach { ch ->
            when {
                ch == '\n' -> {
                    sendKeyPress("enter", emptyList())
                    sentAny = true
                }
                ch == '\t' -> {
                    sendKeyPress("tab", emptyList())
                    sentAny = true
                }
                ch.code <= 127 -> {
                    sendKeyPress(ch.toString(), emptyList())
                    sentAny = true
                }
            }
        }
        return sentAny
    }

    fun sendMediaControl(action: String) {
        when (action.lowercase()) {
            "playpause", "prevtrack", "nexttrack", "volumemute", "volumeup", "volumedown" -> {
                sendKeyPress(action.lowercase(), emptyList())
            }
        }
    }

    fun sendPresentationControl(action: String) {
        when (action.lowercase()) {
            "start" -> sendKeyPress("f5", emptyList())
            "from_current" -> sendShortcut(listOf("shift", "f5"))
            "prev_slide" -> sendKeyPress("left", emptyList())
            "next_slide" -> sendKeyPress("right", emptyList())
            "black_screen" -> sendKeyPress("b", emptyList())
            "exit" -> sendKeyPress("esc", emptyList())
        }
    }

    @SuppressLint("MissingPermission")
    private fun sendMouseReport(buttons: Int, dx: Int, dy: Int, vWheel: Int, hWheel: Int) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return
        val hid = hidDevice ?: return
        val host = connectedHost ?: return
        if (!hasRequiredPermissions()) return
        val report = byteArrayOf(
            buttons.toByte(),
            dx.coerceIn(-127, 127).toByte(),
            dy.coerceIn(-127, 127).toByte(),
            vWheel.coerceIn(-127, 127).toByte(),
            hWheel.coerceIn(-127, 127).toByte()
        )
        try {
            hid.sendReport(host, REPORT_ID_MOUSE, report)
        } catch (e: Exception) {
            Log.e(TAG, "HID mouse report error", e)
        }
    }

    @SuppressLint("MissingPermission")
    private fun sendKeyboardReport(modifierMask: Int, keyCodes: List<Byte>) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return
        val hid = hidDevice ?: return
        val host = connectedHost ?: return
        if (!hasRequiredPermissions()) return
        val report = ByteArray(8)
        report[0] = modifierMask.toByte()
        report[1] = 0
        for (i in 0 until minOf(6, keyCodes.size)) {
            report[2 + i] = keyCodes[i]
        }
        try {
            hid.sendReport(host, REPORT_ID_KEYBOARD, report)
        } catch (e: Exception) {
            Log.e(TAG, "HID keyboard report error", e)
        }
    }

    @SuppressLint("MissingPermission")
    private fun sendConsumerReport(usage: Int) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return
        val hid = hidDevice ?: return
        val host = connectedHost ?: return
        if (!hasRequiredPermissions()) return
        val report = byteArrayOf(
            (usage and 0xFF).toByte(),
            ((usage shr 8) and 0xFF).toByte()
        )
        try {
            hid.sendReport(host, REPORT_ID_CONSUMER, report)
        } catch (e: Exception) {
            Log.e(TAG, "HID consumer report error", e)
        }
    }

    private val profileListener = @RequiresApi(Build.VERSION_CODES.P)
    object : BluetoothProfile.ServiceListener {
        @SuppressLint("MissingPermission")
        override fun onServiceConnected(profile: Int, proxy: BluetoothProfile) {
            if (profile != BluetoothProfile.HID_DEVICE) return
            val hid = proxy as? BluetoothHidDevice ?: return
            hidDevice = hid

            val sdp = BluetoothHidDeviceAppSdpSettings(
                "AirKey Touchpad & Keyboard",
                "Wireless Touchpad, Shortcut Deck & QWERTY Keyboard",
                "AirKey",
                BluetoothHidDevice.SUBCLASS1_COMBO,
                COMPOSITE_HID_DESCRIPTOR
            )
            val qos = BluetoothHidDeviceAppQosSettings(
                BluetoothHidDeviceAppQosSettings.SERVICE_BEST_EFFORT,
                800,
                9,
                0,
                11250,
                BluetoothHidDeviceAppQosSettings.MAX
            )
            try {
                if (hasRequiredPermissions()) {
                    hid.registerApp(sdp, null, qos, callbackExecutor, hidCallback)
                }
            } catch (e: Exception) {
                Log.e(TAG, "registerApp failed", e)
                _statusHint.value = "This device ROM blocked Bluetooth HID registration. Use 5 GHz Wi-Fi mode."
                _connectionState.value = ConnectionState.Error("HID registration failed")
            }
        }

        override fun onServiceDisconnected(profile: Int) {
            if (profile == BluetoothProfile.HID_DEVICE) {
                hidDevice = null
                connectedHost = null
                isAppRegistered = false
                _connectionState.value = ConnectionState.Disconnected
            }
        }
    }

    private val hidCallback = @RequiresApi(Build.VERSION_CODES.P)
    object : BluetoothHidDevice.Callback() {
        override fun onAppStatusChanged(pluggedDevice: BluetoothDevice?, registered: Boolean) {
            isAppRegistered = registered
            if (!registered) {
                _statusHint.value = "Bluetooth HID unregistered. Ensure Bluetooth is enabled or use 5 GHz Wi-Fi mode."
            } else {
                _statusHint.value = "HID ready. Tap your paired Windows laptop below to connect."
                val pending = pendingHostAddress
                if (pending != null) {
                    pendingHostAddress = null
                    connectToHost(pending)
                }
            }
            if (pluggedDevice != null && registered) {
                connectedHost = pluggedDevice
            }
            refreshBondedDevices()
        }

        @SuppressLint("MissingPermission")
        override fun onConnectionStateChanged(device: BluetoothDevice?, state: Int) {
            when (state) {
                BluetoothProfile.STATE_CONNECTED -> {
                    connectedHost = device
                    val devName = try {
                        if (hasRequiredPermissions()) device?.name else null
                    } catch (_: SecurityException) {
                        null
                    } ?: "Bluetooth PC"
                    _connectionState.value = ConnectionState.Connected(targetLabel = devName)
                    _statusHint.value = "Driverless Bluetooth HID connected to $devName"
                }

                BluetoothProfile.STATE_CONNECTING -> {
                    _connectionState.value = ConnectionState.Connecting
                }

                BluetoothProfile.STATE_DISCONNECTED -> {
                    if (connectedHost?.address == device?.address) {
                        connectedHost = null
                        _connectionState.value = ConnectionState.Disconnected
                    }
                }
            }
            refreshBondedDevices()
        }
    }

    fun shutdown() {
        try {
            releaseAllInputs()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val hid = hidDevice
                if (hid != null && hasRequiredPermissions()) {
                    @SuppressLint("MissingPermission")
                    if (isAppRegistered) {
                        hid.unregisterApp()
                    }
                    bluetoothAdapter?.closeProfileProxy(BluetoothProfile.HID_DEVICE, hid)
                }
            }
        } catch (_: Exception) {
        } finally {
            hidDevice = null
            connectedHost = null
            isAppRegistered = false
            callbackExecutor.shutdown()
        }
    }

    private fun modifierBit(key: String): Int = when (key.lowercase()) {
        "ctrl", "control", "lctrl" -> 0x01
        "shift", "lshift" -> 0x02
        "alt", "lalt" -> 0x04
        "win", "super", "lgui" -> 0x08
        "rctrl" -> 0x10
        "rshift" -> 0x20
        "ralt" -> 0x40
        "rwin" -> 0x80
        else -> 0
    }

    private fun shiftedSymbolUsage(key: String): Pair<Byte, Boolean>? = when (key) {
        "~" -> 0x35.toByte() to true
        "!" -> 0x1E.toByte() to true
        "@" -> 0x1F.toByte() to true
        "#" -> 0x20.toByte() to true
        "$" -> 0x21.toByte() to true
        "%" -> 0x22.toByte() to true
        "^" -> 0x23.toByte() to true
        "&" -> 0x24.toByte() to true
        "*" -> 0x25.toByte() to true
        "(" -> 0x26.toByte() to true
        ")" -> 0x27.toByte() to true
        "_" -> 0x2D.toByte() to true
        "+" -> 0x2E.toByte() to true
        "{" -> 0x2F.toByte() to true
        "}" -> 0x30.toByte() to true
        "|" -> 0x31.toByte() to true
        ":" -> 0x33.toByte() to true
        "\"" -> 0x34.toByte() to true
        "<" -> 0x36.toByte() to true
        ">" -> 0x37.toByte() to true
        "?" -> 0x38.toByte() to true
        else -> null
    }

    private fun usageCodeForKey(key: String): Byte? = when (key.lowercase()) {
        "a" -> 0x04
        "b" -> 0x05
        "c" -> 0x06
        "d" -> 0x07
        "e" -> 0x08
        "f" -> 0x09
        "g" -> 0x0A
        "h" -> 0x0B
        "i" -> 0x0C
        "j" -> 0x0D
        "k" -> 0x0E
        "l" -> 0x0F
        "m" -> 0x10
        "n" -> 0x11
        "o" -> 0x12
        "p" -> 0x13
        "q" -> 0x14
        "r" -> 0x15
        "s" -> 0x16
        "t" -> 0x17
        "u" -> 0x18
        "v" -> 0x19
        "w" -> 0x1A
        "x" -> 0x1B
        "y" -> 0x1C
        "z" -> 0x1D
        "1" -> 0x1E
        "2" -> 0x1F
        "3" -> 0x20
        "4" -> 0x21
        "5" -> 0x22
        "6" -> 0x23
        "7" -> 0x24
        "8" -> 0x25
        "9" -> 0x26
        "0" -> 0x27
        "enter", "return" -> 0x28
        "esc", "escape" -> 0x29
        "backspace" -> 0x2A
        "tab" -> 0x2B
        "space", " " -> 0x2C
        "-" -> 0x2D
        "=" -> 0x2E
        "[" -> 0x2F
        "]" -> 0x30
        "\\" -> 0x31
        ";" -> 0x33
        "'" -> 0x34
        "`" -> 0x35
        "," -> 0x36
        "." -> 0x37
        "/" -> 0x38
        "capslock" -> 0x39
        "f1" -> 0x3A
        "f2" -> 0x3B
        "f3" -> 0x3C
        "f4" -> 0x3D
        "f5" -> 0x3E
        "f6" -> 0x3F
        "f7" -> 0x40
        "f8" -> 0x41
        "f9" -> 0x42
        "f10" -> 0x43
        "f11" -> 0x44
        "f12" -> 0x45
        "printscreen" -> 0x46
        "home" -> 0x4A
        "pageup" -> 0x4B
        "delete", "del" -> 0x4C
        "end" -> 0x4D
        "pagedown" -> 0x4E
        "right" -> 0x4F
        "left" -> 0x50
        "down" -> 0x51
        "up" -> 0x52
        else -> null
    }?.toByte()

    private fun consumerUsageForKey(key: String): Int? = when (key.lowercase()) {
        "playpause" -> 0x00CD
        "nexttrack" -> 0x00B5
        "prevtrack" -> 0x00B6
        "volumemute" -> 0x00E2
        "volumeup" -> 0x00E9
        "volumedown" -> 0x00EA
        else -> null
    }

    companion object {
        // Composite Mouse (Report 1) + Keyboard (Report 2) + Consumer Control (Report 3)
        private val COMPOSITE_HID_DESCRIPTOR = byteArrayOf(
            // --- Mouse (Report ID 1: 5 bytes -> buttons, dx, dy, vWheel, hWheel) ---
            0x05, 0x01,       // Usage Page (Generic Desktop)
            0x09, 0x02,       // Usage (Mouse)
            0xA1.toByte(), 0x01, // Collection (Application)
            0x85.toByte(), REPORT_ID_MOUSE.toByte(), // Report ID (1)
            0x09, 0x01,       //   Usage (Pointer)
            0xA1.toByte(), 0x00, // Collection (Physical)
            0x05, 0x09,       //     Usage Page (Buttons)
            0x19, 0x01,       //     Usage Minimum (1)
            0x29, 0x03,       //     Usage Maximum (3)
            0x15, 0x00,       //     Logical Minimum (0)
            0x25, 0x01,       //     Logical Maximum (1)
            0x95.toByte(), 0x03, //   Report Count (3)
            0x75, 0x01,       //     Report Size (1)
            0x81.toByte(), 0x02, //   Input (Data, Variable, Absolute)
            0x95.toByte(), 0x01, //   Report Count (1)
            0x75, 0x05,       //     Report Size (5) padding
            0x81.toByte(), 0x01, //   Input (Constant)
            0x05, 0x01,       //     Usage Page (Generic Desktop)
            0x09, 0x30,       //     Usage (X)
            0x09, 0x31,       //     Usage (Y)
            0x09, 0x38,       //     Usage (Wheel)
            0x15, 0x81.toByte(), //   Logical Minimum (-127)
            0x25, 0x7F,       //     Logical Maximum (127)
            0x75, 0x08,       //     Report Size (8)
            0x95.toByte(), 0x03, //   Report Count (3)
            0x81.toByte(), 0x06, //   Input (Data, Variable, Relative)
            0x05, 0x0C,       //     Usage Page (Consumer)
            0x0A, 0x38, 0x02, //     Usage (AC Pan)
            0x15, 0x81.toByte(), //   Logical Minimum (-127)
            0x25, 0x7F,       //     Logical Maximum (127)
            0x75, 0x08,       //     Report Size (8)
            0x95.toByte(), 0x01, //   Report Count (1)
            0x81.toByte(), 0x06, //   Input (Data, Variable, Relative)
            0xC0.toByte(),    //   End Collection (Physical)
            0xC0.toByte(),    // End Collection (Application)

            // --- Keyboard (Report ID 2: 8 bytes -> modifiers, reserved, 6 keycodes) ---
            0x05, 0x01,       // Usage Page (Generic Desktop)
            0x09, 0x06,       // Usage (Keyboard)
            0xA1.toByte(), 0x01, // Collection (Application)
            0x85.toByte(), REPORT_ID_KEYBOARD.toByte(), // Report ID (2)
            0x05, 0x07,       //   Usage Page (Keyboard/Keypad)
            0x19, 0xE0.toByte(), // Usage Minimum (224 - Left Control)
            0x29, 0xE7.toByte(), // Usage Maximum (231 - Right GUI)
            0x15, 0x00,       //   Logical Minimum (0)
            0x25, 0x01,       //   Logical Maximum (1)
            0x75, 0x01,       //   Report Size (1)
            0x95.toByte(), 0x08, // Report Count (8)
            0x81.toByte(), 0x02, // Input (Data, Variable, Absolute)
            0x95.toByte(), 0x01, // Report Count (1)
            0x75, 0x08,       //   Report Size (8) reserved byte
            0x81.toByte(), 0x01, // Input (Constant)
            0x95.toByte(), 0x06, // Report Count (6)
            0x75, 0x08,       //   Report Size (8)
            0x15, 0x00,       //   Logical Minimum (0)
            0x25, 0x65,       //   Logical Maximum (101)
            0x05, 0x07,       //   Usage Page (Keyboard/Keypad)
            0x19, 0x00,       //   Usage Minimum (0)
            0x29, 0x65,       //   Usage Maximum (101)
            0x81.toByte(), 0x00, // Input (Data, Array)
            0xC0.toByte(),    // End Collection (Application)

            // --- Consumer Media Control (Report ID 3: 2 bytes -> 16-bit usage) ---
            0x05, 0x0C,       // Usage Page (Consumer Devices)
            0x09, 0x01,       // Usage (Consumer Control)
            0xA1.toByte(), 0x01, // Collection (Application)
            0x85.toByte(), REPORT_ID_CONSUMER.toByte(), // Report ID (3)
            0x15, 0x00,       //   Logical Minimum (0)
            0x26, 0xFF.toByte(), 0x03, // Logical Maximum (1023)
            0x19, 0x00,       //   Usage Minimum (0)
            0x2A, 0xFF.toByte(), 0x03, // Usage Maximum (1023)
            0x75, 0x10,       //   Report Size (16)
            0x95.toByte(), 0x01, // Report Count (1)
            0x81.toByte(), 0x00, // Input (Data, Array)
            0xC0.toByte()     // End Collection (Application)
        )
    }
}
