package com.example.model

import androidx.annotation.DrawableRes
import com.example.R

object DeveloperIdentity {
    const val COMPANY_NAME = "Qubit"
    const val COMPANY_SUBTITLE = "Software & IT Solutions • Kilinochchi, Sri Lanka"
    const val ROLE_LABEL = "Founder & Developer"
    const val DEVELOPER_CREDIT = "Developer by Elapiriyan"
    const val FULL_NAME = "Mariyaseelan Ezhappiriyan"
    const val WEBSITE_URL = "https://qubit.gt.tc"
    const val PHONE_NUMBER = "+94 70 454 6496"
    const val EMAIL_ID = "qubit.lanka.it@gmail.com"
    const val COPYRIGHT = "© 2026 Qubit. All rights reserved."
    const val TAGLINE = "Wireless Touchpad, Windows Shortcut Deck & Bilingual Mechanical Keyboard"
}

enum class ManualCategory(val title: String, val badgeLabel: String) {
    TOUCHPAD("Touchpad & Gestures", "Trackpad"),
    SHORTCUTS("Windows Shortcuts & Profiles", "26 Macros"),
    KEYBOARD("English & Tamil Keyboard", "EN / தமிழ்"),
    CONNECTION("5 GHz Wi-Fi vs. Bluetooth HID", "Dual Engine"),
    PC_SETUP("Windows PC Server Setup", "pc_receiver.py")
}

data class UserManualStep(
    val number: Int,
    val headline: String,
    val detail: String
)

data class UserManualSection(
    val category: ManualCategory,
    val title: String,
    val subtitle: String,
    @DrawableRes val illustrationRes: Int,
    val highlights: List<String>,
    val steps: List<UserManualStep>
)

object UserManualRepository {
    val sections: List<UserManualSection> = listOf(
        UserManualSection(
            category = ManualCategory.TOUCHPAD,
            title = "Touchpad & Precision Gestures",
            subtitle = "120Hz UDP Fast-Lane pointer control with Sniper 0.25x fine aim",
            illustrationRes = R.drawable.img_manual_touchpad_1796319314546,
            highlights = listOf(
                "1-Finger Move / Tap",
                "2-Finger Scroll",
                "2-Finger Tap → Keyboard",
                "Sniper 0.25x"
            ),
            steps = listOf(
                UserManualStep(
                    1,
                    "Move & Single-Tap Click",
                    "Slide one finger smoothly across the glass touchpad to move your Windows cursor. Quick single-finger tap performs a crisp left-click; use the Left / Right Click glass buttons below for drag-and-drop."
                ),
                UserManualStep(
                    2,
                    "Two-Finger Scroll & Keyboard Switch",
                    "Swipe with two fingers vertically or horizontally to scroll documents and browsers. Tap anywhere on the touchpad with TWO fingers at once to jump straight into the Full QWERTY / தமிழ் Keyboard."
                ),
                UserManualStep(
                    3,
                    "Double-Tap Back & Sniper 0.25x Mode",
                    "Double-tap the top bar or tap the Trackpad icon in Keyboard mode to return to Touchpad + Shortcuts. Toggle the Sniper (0.25x) crosshair pill on the touchpad for pixel-accurate CAD, photo, or UI targeting."
                )
            )
        ),
        UserManualSection(
            category = ManualCategory.SHORTCUTS,
            title = "Windows Shortcuts & Profiles",
            subtitle = "26 top Windows macros in global popularity rank + hold-to-inspect tooltip",
            illustrationRes = R.drawable.img_manual_touchpad_1796319314546,
            highlights = listOf(
                "#1 Ctrl+C … #26 PrtSc",
                "Hold for Tooltip",
                "4 Smart Profiles",
                "Media & PPT Remote"
            ),
            steps = listOf(
                UserManualStep(
                    1,
                    "Tap to Execute, Press-and-Hold for Tooltip",
                    "Tap any shortcut pill to fire it immediately on Windows. Press and hold a shortcut pill to preview its exact key combination and purpose — lifting your finger dismisses the tooltip cleanly without running the shortcut."
                ),
                UserManualStep(
                    2,
                    "Switch Profiles & Reorder Priority",
                    "Switch between General, Browser, Editing, and System profiles directly above the deck. Open Settings → Shortcuts & PC to pin your favorite macros to the top (#1–#26)."
                ),
                UserManualStep(
                    3,
                    "Media, PowerPoint & Clipboard Sync",
                    "Switch the deck toggle from Shortcuts to Media & PPT for Play/Pause, Volume, and slide navigation, or tap Clipboard Sync to send long URLs and multi-line Tamil/English paragraphs in one shot."
                )
            )
        ),
        UserManualSection(
            category = ManualCategory.KEYBOARD,
            title = "English & Tamil Keyboard (EN / தமிழ்)",
            subtitle = "Full QWERTY + complete Tamil99/Unicode script with mechanical switch acoustics",
            illustrationRes = R.drawable.img_manual_keyboard_1796319316186,
            highlights = listOf(
                "EN ↔ தமிழ் Switch",
                "க + ா → கா",
                "புள்ளி (்) Pulli",
                "4 Switch Sounds"
            ),
            steps = listOf(
                UserManualStep(
                    1,
                    "Instant Language Toggle (EN / தமிழ்)",
                    "Tap the EN / தமிழ் globe key (or the top-bar language badge) to switch seamlessly between the full English QWERTY layout and the Tamil Unicode layout."
                ),
                UserManualStep(
                    2,
                    "Composing Tamil Vowel Signs & Pulli",
                    "Tap any Tamil consonant first (e.g., க) and then a vowel sign (e.g., ா or புள்ளி ்) to compose க + ா → கா directly on your Windows PC over 5 GHz Wi-Fi Unicode injection."
                ),
                UserManualStep(
                    3,
                    "Mechanical Sound Engine",
                    "Customize Clicky (Blue), Tactile (Brown), Thocky (Linear), or Silent switch audio plus key-up acoustic release and volume inside Settings → Touch & Sound."
                )
            )
        ),
        UserManualSection(
            category = ManualCategory.CONNECTION,
            title = "5 GHz Wi-Fi vs. Bluetooth HID",
            subtitle = "Choose ultra-low-latency 120Hz UDP+WebSocket or driverless Bluetooth HID",
            illustrationRes = R.drawable.img_manual_pc_setup_1796319316055,
            highlights = listOf(
                "UDP Discovery :8766",
                "120Hz Fast-Lane :8767",
                "WebSocket :8765",
                "Driverless BT HID"
            ),
            steps = listOf(
                UserManualStep(
                    1,
                    "5 GHz Wi-Fi Mode (Recommended for Tamil & Gaming Precision)",
                    "Connect phone and laptop to the same 5 GHz Wi-Fi or phone hotspot. UDP Auto-Discovery (:8766) finds your Windows hostname and IP automatically, routing pointer motion over 5-byte UDP Fast-Lane (:8767) and discrete keys/Tamil Unicode over WebSocket (:8765)."
                ),
                UserManualStep(
                    2,
                    "Driverless Bluetooth HID Mode (No PC Software Needed)",
                    "Switch to BT HID in the top bar or Settings → Connection, pair your phone in Windows Bluetooth settings, grant Bluetooth permissions, and tap your laptop. Works driver-free for mouse, English keyboard, and media controls."
                ),
                UserManualStep(
                    3,
                    "Auto-Reconnect Watchdog & Live Latency",
                    "Monitor real-time ping (ms), jitter, and packet health in Settings → Connection. If Wi-Fi briefly drops, AirKey automatically retries discovery and restores your session."
                )
            )
        ),
        UserManualSection(
            category = ManualCategory.PC_SETUP,
            title = "Download & Run Windows PC Server",
            subtitle = "Zero-internet export of pc_receiver.py & run_pc_server.bat in under 60 seconds",
            illustrationRes = R.drawable.img_manual_pc_setup_1796319316055,
            highlights = listOf(
                "1. Download / Wi-Fi HTTP",
                "2. Same Folder on PC",
                "3. run_pc_server.bat",
                "4. Allow Firewall"
            ),
            steps = listOf(
                UserManualStep(
                    1,
                    "Export Receiver Files from Settings",
                    "Open Settings → Shortcuts & PC. Tap 'Download Both to Downloads/AirKey', 'Share Both Files to PC', or 'Host Over 5 GHz Wi-Fi (HTTP :8770)' and open the displayed URL in your Windows browser."
                ),
                UserManualStep(
                    2,
                    "Launch run_pc_server.bat on Windows",
                    "Place pc_receiver.py and run_pc_server.bat in the same folder on your Windows 10/11 laptop (Python 3.10+ installed) and double-click run_pc_server.bat, or run: python pc_receiver.py"
                ),
                UserManualStep(
                    3,
                    "Allow Windows Firewall & Connect",
                    "When Windows Defender Firewall prompts on first run, check 'Private networks' and click 'Allow access' so UDP :8766/:8767 and WebSocket :8765 traffic passes freely. Then tap Auto-Discover in AirKey!"
                )
            )
        )
    )
}
