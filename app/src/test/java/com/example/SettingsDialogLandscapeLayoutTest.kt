package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.hasTestTag
import com.example.data.ShortcutRepository
import com.example.model.AirKeySettings
import com.example.model.ConnectionDiagnostics
import com.example.model.ConnectionState
import com.example.model.DeckSubMode
import com.example.model.ShortcutProfile
import com.example.ui.screens.KeyboardScreen
import com.example.ui.screens.SettingsDialog
import com.example.ui.screens.TouchpadScreen
import com.example.ui.theme.AirKeyTheme
import com.example.ui.theme.AirKeyThemes
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w800dp-h360dp-land")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class SettingsDialogLandscapeLayoutTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun settingsDialogFitsSymmetricallyInLandscapeWithoutClippingTabsOrConnectionFields() {
        val defaultTheme = AirKeyThemes.byId("midnight_gold")
        composeRule.setContent {
            AirKeyTheme(themeStyle = defaultTheme) {
                SettingsDialog(
                    theme = defaultTheme,
                    settings = AirKeySettings(),
                    connectionState = ConnectionState.Disconnected,
                    diagnostics = ConnectionDiagnostics(),
                    discoveredLaptops = emptyList(),
                    isScanningWifi = false,
                    bondedBtDevices = emptyList(),
                    btStatusHint = "Bluetooth HID Ready",
                    hasBluetoothPermissions = true,
                    activeShortcutProfile = ShortcutProfile.entries.first(),
                    shortcuts = ShortcutRepository.defaultShortcuts,
                    hasCustomBackground = false,
                    founderPhotoBitmap = null,
                    hasCustomFounderPhoto = false,
                    httpServerUrl = null,
                    pcServerStatusMessage = null,
                    onDismiss = {},
                    onSwitchConnectionMode = {},
                    onRunWifiDiscovery = {},
                    onRunLatencyProbe = {},
                    onSelectDiscoveredLaptop = {},
                    onConnectManualWifi = { _, _, _ -> },
                    onDisconnect = {},
                    onRequestBluetoothPermissions = {},
                    onOpenSystemBluetoothSettings = {},
                    onRefreshBluetoothDevices = {},
                    onConnectBluetoothHost = {},
                    onSensitivityChange = {},
                    onSniperModeChange = {},
                    onScrollSpeedChange = {},
                    onGlowIntensityChange = {},
                    onHapticsChange = {},
                    onSoundProfileChange = {},
                    onSoundVolumeChange = {},
                    onKeyUpSoundChange = {},
                    onPreviewSound = {},
                    onSelectTheme = {},
                    onClearCustomBackground = {},
                    onSelectShortcutProfile = {},
                    onMoveShortcutUp = {},
                    onMoveShortcutDown = {},
                    onPinShortcutTop = {},
                    onResetShortcutsOrder = {},
                    onDownloadAllPcFiles = {},
                    onDownloadPyOnly = {},
                    onDownloadBatOnly = {},
                    onSharePcFiles = {},
                    onToggleWifiHttpServer = {},
                    onPickFounderPhotoUri = {},
                    onResetFounderPhoto = {}
                )
            }
        }

        // Dialog panel, close button, and Connection fields fit strictly within the dialog panel bounds
        val panelNode = composeRule.onNodeWithTag("settings_dialog_panel").assertIsDisplayed()
        val panelBounds = panelNode.getUnclippedBoundsInRoot()
        assertTrue("Panel left should be >= 0dp, was ${panelBounds.left}", panelBounds.left.value >= 0f)
        assertTrue("Panel top should be >= 0dp, was ${panelBounds.top}", panelBounds.top.value >= 0f)
        assertTrue("Panel width should fit landscape viewport, right=${panelBounds.right}", panelBounds.right.value <= 800f)
        assertTrue("Panel height should fit landscape viewport, bottom=${panelBounds.bottom}", panelBounds.bottom.value <= 360f)

        val closeBounds = composeRule.onNodeWithTag("close_settings_button")
            .assertIsDisplayed()
            .getUnclippedBoundsInRoot()
        assertTrue(
            "Close button right (${closeBounds.right}) must fit inside panel right (${panelBounds.right})",
            closeBounds.right <= panelBounds.right
        )

        composeRule.onNodeWithText("Saved Laptop & Manual Fallback").assertIsDisplayed()
        val portBounds = composeRule.onNodeWithTag("port_input")
            .assertIsDisplayed()
            .getUnclippedBoundsInRoot()
        assertTrue(
            "Port input right (${portBounds.right}) must fit inside panel right (${panelBounds.right})",
            portBounds.right <= panelBounds.right
        )

        // Full-width recessed tab rail renders cleanly without clipping tabs in 800dp landscape
        composeRule.onNodeWithTag("settings_header_qubit_pill").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_tabs_row")
            .performScrollToNode(hasTestTag("settings_tab_themes"))
        composeRule.onNodeWithTag("settings_tab_themes").assertIsDisplayed().performClick()
        composeRule.onNodeWithText("Brushed Graphite & Gold").assertIsDisplayed()

        // Horizontal LazyRow scrolls cleanly to Shortcuts & PC, User Manual, and About Qubit
        composeRule.onNodeWithTag("settings_tabs_row")
            .performScrollToNode(hasTestTag("settings_tab_shortcuts_pc"))
        composeRule.onNodeWithTag("settings_tab_shortcuts_pc").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("download_pc_server_all_button").assertIsDisplayed()

        composeRule.onNodeWithTag("settings_tabs_row")
            .performScrollToNode(hasTestTag("settings_tab_user_manual"))
        composeRule.onNodeWithTag("settings_tab_user_manual").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("user_manual_tab_content").assertIsDisplayed()

        composeRule.onNodeWithTag("settings_tabs_row")
            .performScrollToNode(hasTestTag("settings_tab_founder_qubit"))
        composeRule.onNodeWithTag("settings_tab_founder_qubit").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("qubit_brand_attribution")
            .assertIsDisplayed()
            .assertTextEquals("Qubit • Developer by Elapiriyan")
        composeRule.onNodeWithText("Founder & Developer: Mariyaseelan Ezhappiriyan").assertIsDisplayed()
        composeRule.onNodeWithText("https://qubit.gt.tc").assertIsDisplayed()
        composeRule.onNodeWithText("+94 70 454 6496").assertIsDisplayed()
        composeRule.onNodeWithText("qubit.lanka.it@gmail.com").assertIsDisplayed()
    }

    @Test
    fun touchpadShowsLabeledEjectAndContextMenuNavigatorWithoutOverlappingMouseButtons() {
        val defaultTheme = AirKeyThemes.byId("midnight_gold")
        composeRule.setContent {
            AirKeyTheme(themeStyle = defaultTheme) {
                TouchpadScreen(
                    theme = defaultTheme,
                    settings = AirKeySettings(),
                    connectionState = ConnectionState.Connected("DESKTOP-QUBIT"),
                    diagnostics = ConnectionDiagnostics(latencyMs = 12L, healthLabel = "Healthy"),
                    shortcuts = ShortcutRepository.defaultShortcuts,
                    activeTooltipShortcut = null,
                    deckSubMode = DeckSubMode.SHORTCUTS,
                    activeShortcutProfile = ShortcutProfile.GENERAL_WINDOWS,
                    onSelectDeckSubMode = {},
                    onSelectShortcutProfile = {},
                    onToggleSniperMode = {},
                    onMediaAction = {},
                    onPresentationAction = {},
                    onOpenClipboardSync = {},
                    onMove = { _, _ -> },
                    onTapClick = {},
                    onScroll = { _, _ -> },
                    onTwoFingerTapKeyboard = {},
                    onLeftButtonDown = {},
                    onLeftButtonUp = {},
                    onRightButtonClick = {},
                    contextMenuNavigatorVisible = true,
                    onExecuteShortcut = {},
                    onShowShortcutTooltip = {},
                    onDismissShortcutTooltip = {},
                    onOpenSettings = {},
                    onOpenAiStudio = {},
                    onOpenEject = {},
                    onQuickConnectToggle = {},
                    onSwitchConnectionMode = {}
                )
            }
        }

        val ejectBounds = composeRule.onNodeWithTag("open_eject_dialog_button")
            .assertIsDisplayed()
            .getUnclippedBoundsInRoot()
        composeRule.onNodeWithText("Eject").assertIsDisplayed()
        assertTrue("Eject button must fit inside 800dp landscape viewport, right=${ejectBounds.right}", ejectBounds.right.value <= 800f)

        val touchpadBounds = composeRule.onNodeWithTag("precision_touchpad_surface")
            .assertIsDisplayed()
            .getUnclippedBoundsInRoot()
        assertTrue(
            "Touchpad should expand across most of the landscape split width, width=${touchpadBounds.right - touchpadBounds.left}",
            (touchpadBounds.right - touchpadBounds.left).value >= 500f
        )
        assertTrue(
            "Touchpad should expand to fill remaining vertical height, height=${touchpadBounds.bottom - touchpadBounds.top}",
            (touchpadBounds.bottom - touchpadBounds.top).value >= 230f
        )

        val navBounds = composeRule.onNodeWithTag("context_menu_navigator_bar")
            .assertIsDisplayed()
            .getUnclippedBoundsInRoot()
        val leftClickBounds = composeRule.onNodeWithTag("left_click_button")
            .assertIsDisplayed()
            .getUnclippedBoundsInRoot()
        val middleClickBounds = composeRule.onNodeWithTag("middle_click_button")
            .assertIsDisplayed()
            .getUnclippedBoundsInRoot()
        val rightClickBounds = composeRule.onNodeWithTag("right_click_button")
            .assertIsDisplayed()
            .getUnclippedBoundsInRoot()

        assertTrue(
            "Left, Middle/Scroll, and Right buttons must align cleanly left-to-right",
            leftClickBounds.right <= middleClickBounds.left &&
                middleClickBounds.right <= rightClickBounds.left
        )
        assertTrue(
            "Context menu navigator (bottom=${navBounds.bottom}) must stay above Left/Right click buttons (top=${leftClickBounds.top})",
            navBounds.bottom <= leftClickBounds.top
        )
        composeRule.onNodeWithTag("ctx_nav_up").assertIsDisplayed()
        composeRule.onNodeWithTag("ctx_nav_down").assertIsDisplayed()
        composeRule.onNodeWithTag("ctx_nav_right").assertIsDisplayed()
        composeRule.onNodeWithTag("ctx_nav_ok").assertIsDisplayed()
        composeRule.onNodeWithTag("ctx_nav_esc").assertIsDisplayed()
        composeRule.onNodeWithTag("ctx_quick_open").assertIsDisplayed()
        composeRule.onNodeWithTag("ctx_quick_rename").assertIsDisplayed()
    }

    @Test
    fun keyboardModeDisplaysUnclippedEjectButtonInLandscape() {
        val defaultTheme = AirKeyThemes.byId("midnight_gold")
        composeRule.setContent {
            AirKeyTheme(themeStyle = defaultTheme) {
                KeyboardScreen(
                    theme = defaultTheme,
                    settings = AirKeySettings(),
                    connectionState = ConnectionState.Connected("DESKTOP-QUBIT"),
                    diagnostics = ConnectionDiagnostics(latencyMs = 9L, healthLabel = "Healthy"),
                    latchedModifiers = emptySet(),
                    capsLockOn = false,
                    fnModeOn = false,
                    tamilComposePreview = "",
                    onKeyDownSound = {},
                    onKeyUpSound = {},
                    onKeyTap = {},
                    onTamilKeyTap = { _, _ -> },
                    onToggleLanguage = {},
                    onSwitchToWifiForTamil = {},
                    onSwitchToTrackpad = {},
                    onOpenSettings = {},
                    onOpenAiStudio = {},
                    onOpenEject = {}
                )
            }
        }

        val kbEjectBounds = composeRule.onNodeWithTag("keyboard_eject_button")
            .assertIsDisplayed()
            .getUnclippedBoundsInRoot()
        assertTrue("Keyboard Eject button must fit inside 800dp landscape viewport, right=${kbEjectBounds.right}", kbEjectBounds.right.value <= 800f)

        val spaceBounds = composeRule.onNodeWithTag("key_space")
            .assertIsDisplayed()
            .getUnclippedBoundsInRoot()
        assertTrue(
            "Keyboard tray and space key should expand across the landscape viewport, bottom=${spaceBounds.bottom}",
            spaceBounds.bottom.value in 320f..360f
        )
    }

    @Test
    fun rapidSettingsTabSwitchingAndControlsStressTestInLandscape() {
        var currentThemeId = "midnight_gold"
        var currentSniper = false
        var currentSound = com.example.model.MechanicalSoundProfile.TACTILE_BROWN

        composeRule.setContent {
            val activeTheme = AirKeyThemes.byId(currentThemeId)
            AirKeyTheme(themeStyle = activeTheme) {
                SettingsDialog(
                    theme = activeTheme,
                    settings = AirKeySettings(
                        themeId = currentThemeId,
                        sniperModeEnabled = currentSniper,
                        soundProfile = currentSound
                    ),
                    connectionState = ConnectionState.Disconnected,
                    diagnostics = ConnectionDiagnostics(),
                    discoveredLaptops = emptyList(),
                    isScanningWifi = false,
                    bondedBtDevices = emptyList(),
                    btStatusHint = "Bluetooth HID Ready",
                    hasBluetoothPermissions = true,
                    activeShortcutProfile = ShortcutProfile.entries.first(),
                    shortcuts = ShortcutRepository.defaultShortcuts,
                    hasCustomBackground = false,
                    founderPhotoBitmap = null,
                    hasCustomFounderPhoto = false,
                    httpServerUrl = null,
                    pcServerStatusMessage = null,
                    onDismiss = {},
                    onSwitchConnectionMode = {},
                    onRunWifiDiscovery = {},
                    onRunLatencyProbe = {},
                    onSelectDiscoveredLaptop = {},
                    onConnectManualWifi = { _, _, _ -> },
                    onDisconnect = {},
                    onRequestBluetoothPermissions = {},
                    onOpenSystemBluetoothSettings = {},
                    onRefreshBluetoothDevices = {},
                    onConnectBluetoothHost = {},
                    onSensitivityChange = {},
                    onSniperModeChange = { currentSniper = it },
                    onScrollSpeedChange = {},
                    onGlowIntensityChange = {},
                    onHapticsChange = {},
                    onSoundProfileChange = { currentSound = it },
                    onSoundVolumeChange = {},
                    onKeyUpSoundChange = {},
                    onPreviewSound = {},
                    onSelectTheme = { currentThemeId = it },
                    onClearCustomBackground = {},
                    onSelectShortcutProfile = {},
                    onMoveShortcutUp = {},
                    onMoveShortcutDown = {},
                    onPinShortcutTop = {},
                    onResetShortcutsOrder = {},
                    onDownloadAllPcFiles = {},
                    onDownloadPyOnly = {},
                    onDownloadBatOnly = {},
                    onSharePcFiles = {},
                    onToggleWifiHttpServer = {},
                    onPickFounderPhotoUri = {},
                    onResetFounderPhoto = {}
                )
            }
        }

        val tabTags = listOf(
            "settings_tab_connection",
            "settings_tab_touch_sound",
            "settings_tab_themes",
            "settings_tab_shortcuts_pc",
            "settings_tab_user_manual",
            "settings_tab_founder_qubit"
        )

        repeat(2) {
            tabTags.forEach { tabTag ->
                composeRule.onNodeWithTag("settings_tabs_row")
                    .performScrollToNode(hasTestTag(tabTag))
                composeRule.onNodeWithTag(tabTag).assertIsDisplayed().performClick()
                composeRule.waitForIdle()
            }
        }

        // Verify Touch & Sound skeuomorphic switches and sound profiles respond cleanly
        composeRule.onNodeWithTag("settings_tabs_row")
            .performScrollToNode(hasTestTag("settings_tab_touch_sound"))
        composeRule.onNodeWithTag("settings_tab_touch_sound").performClick()
        composeRule.onNodeWithTag("sniper_mode_settings_switch").performClick()
        composeRule.onNodeWithTag("sound_profile_clicky_blue").performClick()
        composeRule.waitForIdle()
        assertTrue("Sniper switch callback should fire", currentSniper)
        assertTrue(
            "Sound profile callback should switch to clicky_blue",
            currentSound == com.example.model.MechanicalSoundProfile.CLICKY_BLUE
        )

        // Verify Themes grid thumbnails load and theme selection works cleanly
        composeRule.onNodeWithTag("settings_tabs_row")
            .performScrollToNode(hasTestTag("settings_tab_themes"))
        composeRule.onNodeWithTag("settings_tab_themes").performClick()
        composeRule.onNodeWithTag("themes_grid").assertIsDisplayed()
        composeRule.onNodeWithTag("themes_grid")
            .performScrollToNode(hasTestTag("theme_card_ocean_blue"))
        composeRule.onNodeWithTag("theme_card_ocean_blue").performClick()
        composeRule.waitForIdle()
        assertTrue("Theme selection should switch to ocean_blue", currentThemeId == "ocean_blue")

        // Verify dialog panel remains unclipped after rapid cycling
        val panelBounds = composeRule.onNodeWithTag("settings_dialog_panel").getUnclippedBoundsInRoot()
        assertTrue("Panel right=${panelBounds.right} must remain <= 800dp", panelBounds.right.value <= 800f)
        assertTrue("Panel bottom=${panelBounds.bottom} must remain <= 360dp", panelBounds.bottom.value <= 360f)
    }
}
