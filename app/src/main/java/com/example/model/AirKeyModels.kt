package com.example.model

const val PRECISION_SNIPER_FACTOR = 0.25f

enum class InputMode {
    TRACKPAD,
    KEYBOARD
}

enum class DeckSubMode(val label: String) {
    SHORTCUTS("Shortcuts"),
    MEDIA_PRESENTATION("Media & PPT")
}

enum class ShortcutProfile(
    val id: String,
    val displayName: String,
    val subtitle: String
) {
    GENERAL_WINDOWS("general", "General", "Global popularity rank (Ctrl+C, Ctrl+V, Alt+Tab…)"),
    BROWSER_RESEARCH("browser", "Browser", "Tabs, Find, Refresh & Clipboard Sync first"),
    MEDIA_EDITING("editing", "Editing", "Undo, Redo, Cut, Save, Snip & Rename first"),
    SYSTEM_POWER("system", "System", "Task Manager, Explorer, Lock, Run & Settings");

    companion object {
        fun byId(id: String): ShortcutProfile =
            entries.firstOrNull { it.id == id } ?: GENERAL_WINDOWS
    }
}

enum class KeyboardLanguage(val shortLabel: String, val displayName: String) {
    ENGLISH("EN", "English"),
    TAMIL("தமிழ்", "தமிழ் (Tamil)")
}

enum class ConnectionMode(val label: String, val shortLabel: String) {
    WIFI_5GHZ("5 GHz Wi-Fi (UDP+WS 120Hz)", "UDP+WS 120Hz"),
    BLUETOOTH_HID("Bluetooth HID (Driverless)", "BT HID")
}

enum class MechanicalSoundProfile(val id: String, val displayName: String, val subtitle: String) {
    CLICKY_BLUE("clicky_blue", "Clicky (Blue)", "Crisp tactile snap + jacket click"),
    TACTILE_BROWN("tactile_brown", "Tactile (Brown)", "Clean bump with balanced return"),
    THOCKY_LINEAR("thocky_linear", "Thocky (Linear)", "Deep damped PBT acoustic thock"),
    SILENT_OFF("silent_off", "Silent / Off", "Mechanical sound effects muted")
}

sealed interface ConnectionState {
    data object Disconnected : ConnectionState
    data object Connecting : ConnectionState
    data class Discovering(val targetHint: String = "Finding host…") : ConnectionState
    data class Reconnecting(val attempt: Int, val targetLabel: String = "") : ConnectionState
    data class Connected(val targetLabel: String = "") : ConnectionState
    data class Error(val message: String) : ConnectionState
}

data class ConnectionDiagnostics(
    val latencyMs: Long? = null,
    val avgLatencyMs: Long? = null,
    val jitterMs: Long? = null,
    val totalPacketsSent: Long = 0L,
    val coalescedMoveEvents: Long = 0L,
    val coalescedScrollEvents: Long = 0L,
    val activeEndpoint: String = "",
    val transportTag: String = "UDP+WS 120Hz",
    val tickRateHz: Int = 120,
    val reconnectAttempts: Int = 0,
    val pingStatusText: String = "Idle",
    val healthLabel: String = "Disconnected",
    val warningHint: String? = null
)

data class DiscoveredLaptop(
    val hostname: String,
    val ip: String,
    val port: Int = 8765,
    val udpPort: Int = 8767,
    val discoveryLatencyMs: Long? = null,
    val lastSeenMs: Long = System.currentTimeMillis()
)

data class BondedBtDevice(
    val name: String,
    val address: String,
    val isConnected: Boolean = false
)

sealed interface InputCommand {
    data class Move(val dx: Float, val dy: Float) : InputCommand
    data object LeftDown : InputCommand
    data object LeftUp : InputCommand
    data object LeftClick : InputCommand
    data object MiddleClick : InputCommand
    data object RightClick : InputCommand
    data class Scroll(val dx: Float, val dy: Float) : InputCommand
    data class Shortcut(val keys: List<String>) : InputCommand
    data class KeyPress(val key: String, val modifiers: List<String> = emptyList()) : InputCommand
    data class TypeText(val text: String) : InputCommand
    data class MediaControl(val action: String) : InputCommand
    data class PresentationControl(val action: String) : InputCommand
}

enum class ContextMenuQuickAction(
    val id: String,
    val label: String,
    val command: InputCommand
) {
    OPEN("open", "Open", InputCommand.KeyPress("enter")),
    RENAME("rename", "Rename", InputCommand.KeyPress("f2")),
    COPY("copy", "Copy", InputCommand.Shortcut(listOf("ctrl", "c"))),
    CUT("cut", "Cut", InputCommand.Shortcut(listOf("ctrl", "x"))),
    DELETE("delete", "Delete", InputCommand.KeyPress("delete")),
    PROPERTIES("properties", "Props", InputCommand.Shortcut(listOf("alt", "enter")));

    companion object {
        fun byId(id: String): ContextMenuQuickAction? = entries.firstOrNull { it.id == id }
    }
}

enum class ShortcutIconType {
    COPY,
    PASTE,
    CUT,
    UNDO,
    REDO,
    SELECT_ALL,
    SAVE,
    SWITCH_WINDOW,
    FIND,
    CLOSE_TAB,
    NEW_TAB,
    REOPEN_TAB,
    DESKTOP,
    EXPLORER,
    LOCK,
    SCREENSHOT,
    CLOSE_APP,
    TASK_MANAGER,
    SECURITY,
    RUN,
    SETTINGS,
    TASK_VIEW,
    CLIPBOARD_HISTORY,
    RENAME,
    REFRESH,
    PRINT_SCREEN
}

data class WindowsShortcut(
    val id: String,
    val label: String,
    val title: String,
    val description: String,
    val keys: List<String>,
    val iconType: ShortcutIconType,
    val defaultRank: Int
)

data class AirKeySettings(
    val connectionMode: ConnectionMode = ConnectionMode.WIFI_5GHZ,
    val preferredHostname: String = "",
    val ipAddress: String = "192.168.43.1",
    val port: Int = 8765,
    val sensitivity: Float = 1.6f,
    val sniperModeEnabled: Boolean = false,
    val scrollSpeed: Float = 1.2f,
    val glowIntensity: Float = 1.0f,
    val hapticsEnabled: Boolean = true,
    val soundProfile: MechanicalSoundProfile = MechanicalSoundProfile.TACTILE_BROWN,
    val soundVolume: Float = 0.75f,
    val keyUpSoundEnabled: Boolean = true,
    val themeId: String = "midnight_gold",
    val keyboardLanguage: KeyboardLanguage = KeyboardLanguage.ENGLISH,
    val shortcutOrder: List<String> = emptyList(),
    val activeShortcutProfileId: String = ShortcutProfile.GENERAL_WINDOWS.id,
    val profileShortcutOrders: Map<String, List<String>> = emptyMap(),
    val customBackgroundPath: String = "",
    val founderPhotoPath: String = ""
) {
    val effectiveSensitivity: Float
        get() = if (sniperModeEnabled) sensitivity * PRECISION_SNIPER_FACTOR else sensitivity
}
