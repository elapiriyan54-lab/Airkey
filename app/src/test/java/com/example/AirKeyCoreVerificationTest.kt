package com.example

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.SettingsStore
import com.example.data.ShortcutRepository
import com.example.model.AirKeySettings
import com.example.model.ConnectionDiagnostics
import com.example.model.ConnectionMode
import com.example.model.ConnectionState
import com.example.model.ContextMenuQuickAction
import com.example.model.DeckSubMode
import com.example.model.DeveloperIdentity
import com.example.model.DiscoveredLaptop
import com.example.model.InputCommand
import com.example.model.InputMode
import com.example.model.KeyboardLanguage
import com.example.model.ManualCategory
import com.example.model.MechanicalSoundProfile
import com.example.model.PRECISION_SNIPER_FACTOR
import com.example.model.ShortcutProfile
import com.example.model.UserManualRepository
import com.example.network.BluetoothHidManager
import com.example.network.InputDispatchEngine
import com.example.network.UdpFastLaneClient
import com.example.network.WebSocketManager
import com.example.viewmodel.AirKeyViewModel
import com.example.ui.screens.KeyboardLayouts
import java.net.DatagramPacket
import java.net.DatagramSocket
import com.example.ui.theme.AirKeyThemes
import com.example.ui.theme.BackdropPattern
import com.example.ui.theme.ThemeBackgroundEngine
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class AirKeyCoreVerificationTest {

    @Test
    fun shortcutsStartInGlobalPopularityOrder() {
        val list = ShortcutRepository.defaultShortcuts
        assertEquals(26, list.size)
        assertEquals("ctrl_c", list[0].id)
        assertEquals("ctrl_v", list[1].id)
        assertEquals("ctrl_x", list[2].id)
        assertEquals("ctrl_z", list[3].id)
        assertEquals("ctrl_a", list[4].id)
        assertEquals("ctrl_s", list[5].id)
        assertEquals("alt_tab", list[6].id)

        val ranks = list.map { it.defaultRank }
        assertEquals((1..26).toList(), ranks)
    }

    @Test
    fun customShortcutOrderPreservesPinnedFirstAndAppendsRemaining() {
        val resolved = ShortcutRepository.resolveOrderedShortcuts(listOf("win_l", "alt_f4"))
        assertEquals(26, resolved.size)
        assertEquals("win_l", resolved[0].id)
        assertEquals("alt_f4", resolved[1].id)
        assertEquals("ctrl_c", resolved[2].id)
    }

    @Test
    fun allElevenAttachedThemesHaveDistinctPatternsAndDefaultIsMidnightGold() {
        val themes = AirKeyThemes.allThemes
        assertEquals(11, themes.size)
        assertEquals("midnight_gold", themes.first().id)
        assertEquals(11, themes.map { it.pattern }.toSet().size)
        assertTrue(themes.any { it.pattern == BackdropPattern.OCEAN_WATER })
        assertTrue(themes.any { it.pattern == BackdropPattern.FOREST_LEAVES })
        assertTrue(themes.any { it.pattern == BackdropPattern.LAVA_EMBERS })
        assertEquals("midnight_gold", AirKeyThemes.byId("nonexistent").id)
    }

    @Test
    fun defaultSettingsSupportDualTransportAndMechanicalSoundEngine() {
        val settings = AirKeySettings()
        assertEquals(ConnectionMode.WIFI_5GHZ, settings.connectionMode)
        assertEquals(8765, settings.port)
        assertEquals("midnight_gold", settings.themeId)
        assertEquals(KeyboardLanguage.ENGLISH, settings.keyboardLanguage)
        assertEquals(MechanicalSoundProfile.TACTILE_BROWN, settings.soundProfile)
        assertEquals(4, MechanicalSoundProfile.entries.size)
    }

    @Test
    fun themeAndLanguagePersistSynchronouslyAcrossFreshSettingsStoreInstance() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val writerStore = SettingsStore(context)
        writerStore.commitThemeSync("ocean_blue")
        writerStore.updateTheme("forest_nature")
        writerStore.updateKeyboardLanguage(KeyboardLanguage.TAMIL)

        val restartedStore = SettingsStore(context)
        val restored = restartedStore.readInitialSettingsSync()
        assertEquals("forest_nature", restored.themeId)
        assertEquals(KeyboardLanguage.TAMIL, restored.keyboardLanguage)
    }

    @Test
    fun sniperModeAppliesQuarterFactorAndPersistsSynchronously() = runBlocking {
        assertEquals(0.25f, PRECISION_SNIPER_FACTOR, 0.0001f)
        assertEquals(2.0f, AirKeySettings(sensitivity = 2.0f, sniperModeEnabled = false).effectiveSensitivity, 0.0001f)
        assertEquals(0.5f, AirKeySettings(sensitivity = 2.0f, sniperModeEnabled = true).effectiveSensitivity, 0.0001f)

        val context = ApplicationProvider.getApplicationContext<Context>()
        val writerStore = SettingsStore(context)
        writerStore.updateSniperMode(true)
        writerStore.updateSensitivity(2.4f)

        val restored = SettingsStore(context).readInitialSettingsSync()
        assertTrue(restored.sniperModeEnabled)
        assertEquals(0.6f, restored.effectiveSensitivity, 0.001f)
    }

    @Test
    fun shortcutProfilesPreserveAll26ShortcutsAndIndependentCustomOrders() = runBlocking {
        assertEquals(2, DeckSubMode.entries.size)
        assertEquals(4, ShortcutProfile.entries.size)

        ShortcutProfile.entries.forEach { profile ->
            val resolved = ShortcutRepository.resolveShortcutsForProfile(profile, emptyMap())
            assertEquals("Profile ${profile.id} must still contain all 26 shortcuts", 26, resolved.size)
            assertEquals("Profile ${profile.id} must have 26 unique IDs", 26, resolved.map { it.id }.toSet().size)
        }

        assertEquals("ctrl_t", ShortcutRepository.resolveShortcutsForProfile(ShortcutProfile.BROWSER_RESEARCH, emptyMap()).first().id)
        assertEquals("ctrl_z", ShortcutRepository.resolveShortcutsForProfile(ShortcutProfile.MEDIA_EDITING, emptyMap()).first().id)
        assertEquals("ctrl_shift_esc", ShortcutRepository.resolveShortcutsForProfile(ShortcutProfile.SYSTEM_POWER, emptyMap()).first().id)

        val context = ApplicationProvider.getApplicationContext<Context>()
        val store = SettingsStore(context)
        store.updateActiveShortcutProfile(ShortcutProfile.BROWSER_RESEARCH)
        store.updateProfileShortcutOrders(
            mapOf(
                ShortcutProfile.BROWSER_RESEARCH.id to listOf("ctrl_f", "ctrl_t"),
                ShortcutProfile.SYSTEM_POWER.id to listOf("win_l", "win_e")
            )
        )

        val restored = SettingsStore(context).readInitialSettingsSync()
        assertEquals(ShortcutProfile.BROWSER_RESEARCH.id, restored.activeShortcutProfileId)
        val restoredBrowser = ShortcutRepository.resolveShortcutsForProfile(
            ShortcutProfile.byId(restored.activeShortcutProfileId),
            restored.profileShortcutOrders
        )
        assertEquals("ctrl_f", restoredBrowser[0].id)
        assertEquals("ctrl_t", restoredBrowser[1].id)
        assertEquals(26, restoredBrowser.size)
    }

    @Test
    fun allElevenThemeSceneBitmapsRenderWithRichVisualVarianceAndTranslucentGlass() {
        AirKeyThemes.allThemes.forEach { theme ->
            assertTrue(
                "${theme.id} glassSurface alpha must remain translucent (0.20..0.45), was ${theme.glassSurface.alpha}",
                theme.glassSurface.alpha in 0.20f..0.45f
            )
            assertTrue(
                "${theme.id} keycap base alpha must remain translucent (0.20..0.45), was ${theme.keycapGradient.last().alpha}",
                theme.keycapGradient.last().alpha in 0.20f..0.45f
            )

            val bitmap = ThemeBackgroundEngine.getOrRenderImmediate(theme)
            assertEquals(1280, bitmap.width)
            assertEquals(720, bitmap.height)

            val sampledColors = HashSet<Int>()
            for (y in 40 until 700 step 60) {
                for (x in 40 until 1240 step 80) {
                    sampledColors.add(bitmap.getPixel(x, y))
                }
            }
            assertTrue(
                "Theme ${theme.id} rendered flat/low-variance image (${sampledColors.size} distinct colors)",
                sampledColors.size >= 25
            )

            val thumbBitmap = ThemeBackgroundEngine.getOrRenderThumbnailImmediate(theme)
            assertEquals(240, thumbBitmap.width)
            assertEquals(135, thumbBitmap.height)
            assertTrue(
                "Thumbnail cache should retain ${theme.id}",
                ThemeBackgroundEngine.getCachedThumbnailOrNull(theme.id) != null
            )
        }
    }

    @Test
    fun tamilAndEnglishKeyboardLayoutsIncludeLanguageSwitchAndCompleteTamilUnicodeScript() {
        val enRows = KeyboardLayouts.buildEnglishRows(fnModeOn = false, capsLockOn = false, shiftActive = false)
        assertEquals(6, enRows.size)
        assertTrue(enRows.flatten().any { it.isLanguageKey && it.code == "lang_switch" })

        val taRows = KeyboardLayouts.tamilRows
        assertEquals(6, taRows.size)
        val flatTa = taRows.flatten()
        assertTrue(flatTa.any { it.isLanguageKey && it.code == "lang_switch" })

        val codes = flatTa.map { it.code }.toSet()
        listOf(
            "\u0B85", "\u0B86", "\u0B87", "\u0B88", "\u0B89", "\u0B8A",
            "\u0B8E", "\u0B8F", "\u0B90", "\u0B92", "\u0B93", "\u0B94", "\u0B83"
        ).forEach { vowel ->
            assertTrue("Missing Tamil vowel $vowel", vowel in codes)
        }
        listOf(
            "\u0BCD", "\u0BBE", "\u0BBF", "\u0BC0", "\u0BC1", "\u0BC2",
            "\u0BC6", "\u0BC7", "\u0BC8", "\u0BCA", "\u0BCB", "\u0BCC"
        ).forEach { sign ->
            assertTrue("Missing Tamil vowel sign $sign", sign in codes)
            assertTrue(flatTa.any { it.code == sign && it.isTamilVowelSign })
        }
        listOf(
            "\u0B95", "\u0B99", "\u0B9A", "\u0B9E", "\u0B9F", "\u0BA3",
            "\u0BA4", "\u0BA8", "\u0BAA", "\u0BAE", "\u0BAF", "\u0BB0",
            "\u0BB2", "\u0BB5", "\u0BB4", "\u0BB3", "\u0BB1", "\u0BA9",
            "\u0B9C", "\u0BB7", "\u0BB8", "\u0BB9",
            "\u0B95\u0BCD\u0BB7", "\u0BB8\u0BCD\u0BB0\u0BC0"
        ).forEach { consonant ->
            assertTrue("Missing Tamil consonant/cluster $consonant", consonant in codes)
        }
    }

    @Test
    fun fiveByteUdpFastLaneEncodesSignedSixteenBitDeltasOver1000Samples() {
        val laptop = DiscoveredLaptop(hostname = "WIN-LAB", ip = "192.168.43.10", port = 8765)
        assertEquals(8767, laptop.udpPort)
        assertEquals("UDP+WS 120Hz", ConnectionMode.WIFI_5GHZ.shortLabel)

        val buf = ByteArray(5)
        for (i in 0 until 1000) {
            val dx = ((i * 73) % 40000) - 20000
            val dy = ((i * 97) % 40000) - 20000
            val opcode = if (i % 2 == 0) UdpFastLaneClient.OPCODE_MOVE else UdpFastLaneClient.OPCODE_SCROLL
            UdpFastLaneClient.encodeBinaryPacket(opcode, dx, dy, buf)

            assertEquals(opcode, buf[0])
            val decodedDx = ((buf[1].toInt() shl 8) or (buf[2].toInt() and 0xFF)).toShort().toInt()
            val decodedDy = ((buf[3].toInt() shl 8) or (buf[4].toInt() and 0xFF)).toShort().toInt()
            assertEquals("dx mismatch at iteration $i", dx, decodedDx)
            assertEquals("dy mismatch at iteration $i", dy, decodedDy)
        }
    }

    @Test
    fun thousandIterationInputDispatchAndSubPixel120HzUdpLoopRunsWithZeroErrors() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val ws = WebSocketManager()
        val bt = BluetoothHidManager(context)
        val receiverSocket = DatagramSocket(0).apply { soTimeout = 1000 }
        val udpClient = UdpFastLaneClient()
        udpClient.setTarget("127.0.0.1", receiverSocket.localPort)
        val engine = InputDispatchEngine(ws, bt, udpClient)

        try {
            // Confirm ConnectionState.Discovering, Reconnecting and healthLabel instantiate cleanly
            val discoveringState = ConnectionState.Discovering("Scanning 5 GHz Wi-Fi…")
            assertEquals("Scanning 5 GHz Wi-Fi…", discoveringState.targetHint)
            val reconnectingState = ConnectionState.Reconnecting(attempt = 2, targetLabel = "LAPTOP (192.168.43.10)")
            assertEquals(2, reconnectingState.attempt)
            val diag = ConnectionDiagnostics(latencyMs = 11L, avgLatencyMs = 13L, jitterMs = 2L, healthLabel = "Healthy")
            assertEquals(11L, diag.latencyMs)
            assertEquals("Healthy", diag.healthLabel)
            assertEquals("UDP+WS 120Hz", diag.transportTag)
            assertEquals(120, diag.tickRateHz)

            // Verify fractional sub-pixel carryover (simulating 0.25x Sniper slow movement): 4 x 0.3px -> 1px
            repeat(4) {
                engine.enqueue(InputCommand.Move(dx = 0.3f, dy = -0.3f))
                engine.flushRealTimeTick()
            }
            val rxBuf = ByteArray(16)
            val rxPacket = DatagramPacket(rxBuf, rxBuf.size)
            receiverSocket.receive(rxPacket)
            assertEquals(5, rxPacket.length)
            assertEquals(UdpFastLaneClient.OPCODE_MOVE, rxBuf[0])
            val firstMoveX = ((rxBuf[1].toInt() shl 8) or (rxBuf[2].toInt() and 0xFF)).toShort().toInt()
            val firstMoveY = ((rxBuf[3].toInt() shl 8) or (rxBuf[4].toInt() and 0xFF)).toShort().toInt()
            assertEquals(1, firstMoveX)
            assertEquals(-1, firstMoveY)

            // 1,000-iteration mixed command burst profiling (including Sniper Move, Tamil Unicode, Media & PPT)
            val enqueueStartNs = System.nanoTime()
            for (i in 1..1000) {
                when (i % 7) {
                    0 -> engine.enqueue(InputCommand.Move(dx = 2.5f * PRECISION_SNIPER_FACTOR, dy = -1.5f * PRECISION_SNIPER_FACTOR))
                    1 -> engine.enqueue(InputCommand.Scroll(dx = 0f, dy = 1.25f))
                    2 -> engine.enqueue(InputCommand.TypeText("வணக்கம்\nhttps://airkey.local\tOK"))
                    3 -> engine.enqueue(InputCommand.KeyPress("a", listOf("ctrl")))
                    4 -> engine.enqueue(InputCommand.MediaControl("playpause"))
                    5 -> engine.enqueue(InputCommand.PresentationControl("next_slide"))
                    else -> engine.enqueue(InputCommand.Shortcut(listOf("ctrl", "c")))
                }
            }
            val enqueueMs = (System.nanoTime() - enqueueStartNs) / 1_000_000L
            assertTrue("1,000 UI enqueues took too long (${enqueueMs}ms)", enqueueMs < 1500L)

            // Allow 120Hz RT thread + discrete IO coroutine to drain queue
            var waited = 0
            while (engine.metrics.value.totalDispatched < 200L && waited < 150) {
                delay(20L)
                waited++
            }
            assertTrue("Dispatch worker did not drain queued events", engine.metrics.value.totalDispatched > 0L)
            assertTrue("Coalescing should merge burst moves on 8ms boundary", engine.metrics.value.coalescedMoves > 0L)
        } finally {
            engine.shutdown()
            udpClient.shutdown()
            receiverSocket.close()
            ws.shutdown()
            bt.shutdown()
        }
    }

    @Test
    fun pcServerAssetsFileProviderAndBluetoothHidInitializeCleanly() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val exporter = com.example.data.PcServerExporter(context)
        val pyText = context.assets.open("pc_receiver.py").bufferedReader().use { it.readText() }
        val batText = context.assets.open("run_pc_server.bat").bufferedReader().use { it.readText() }

        assertTrue(pyText.contains("DISCOVER_QUBIT_DECK"))
        assertTrue(pyText.contains("KEYEVENTF_UNICODE"))
        assertTrue(pyText.contains("UDP_FASTLANE_PORT = 8767"))
        assertTrue(batText.contains("pip install --upgrade websockets"))
        assertTrue(batText.contains("pc_receiver.py"))

        val shareIntent = exporter.buildSharePcServerIntent()
        assertTrue("Share intent must resolve via FileProvider", shareIntent != null)

        val bt = BluetoothHidManager(context)
        try {
            assertEquals("Disconnected", bt.connectionState.value.javaClass.simpleName)
            assertTrue(bt.requiredPermissions().size == 3)
        } finally {
            bt.shutdown()
        }
    }

    @Test
    fun userManualCoversAllFiveTopicsWithDrawablesAndFounderQubitIdentityPersists() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()

        // App name stays AirKey while Qubit / Developer by Elapiriyan & contact details match
        assertEquals("AirKey", context.getString(R.string.app_name))
        assertEquals("Qubit", context.getString(R.string.brand_company_name))
        assertEquals("Software & IT Solutions • Kilinochchi, Sri Lanka", context.getString(R.string.brand_company_subtitle))
        assertEquals("Developer by Elapiriyan", context.getString(R.string.brand_developer_credit))
        assertEquals("Founder & Developer", context.getString(R.string.brand_founder_role))
        assertEquals("Mariyaseelan Ezhappiriyan", context.getString(R.string.brand_founder_name))
        assertEquals("https://qubit.gt.tc", context.getString(R.string.brand_website_url))
        assertEquals("+94 70 454 6496", context.getString(R.string.brand_phone_number))
        assertEquals("qubit.lanka.it@gmail.com", context.getString(R.string.brand_email_id))
        assertEquals("© 2026 Qubit. All rights reserved.", context.getString(R.string.brand_copyright))

        assertEquals("Qubit", DeveloperIdentity.COMPANY_NAME)
        assertEquals("Software & IT Solutions • Kilinochchi, Sri Lanka", DeveloperIdentity.COMPANY_SUBTITLE)
        assertEquals("Founder & Developer", DeveloperIdentity.ROLE_LABEL)
        assertEquals("Developer by Elapiriyan", DeveloperIdentity.DEVELOPER_CREDIT)
        assertEquals("Mariyaseelan Ezhappiriyan", DeveloperIdentity.FULL_NAME)
        assertEquals("https://qubit.gt.tc", DeveloperIdentity.WEBSITE_URL)
        assertEquals("+94 70 454 6496", DeveloperIdentity.PHONE_NUMBER)
        assertEquals("qubit.lanka.it@gmail.com", DeveloperIdentity.EMAIL_ID)
        assertEquals("© 2026 Qubit. All rights reserved.", DeveloperIdentity.COPYRIGHT)

        // User Manual sections cover all 5 categories with valid steps and bundled drawable IDs
        val sections = UserManualRepository.sections
        assertEquals(ManualCategory.entries.size, sections.size)
        assertEquals(ManualCategory.entries.toSet(), sections.map { it.category }.toSet())
        sections.forEach { section ->
            assertTrue("${section.category} must have highlights", section.highlights.isNotEmpty())
            assertTrue("${section.category} must have step-by-step items", section.steps.size >= 3)
            assertTrue("${section.category} drawable resource ID must be valid", section.illustrationRes != 0)
        }

        // Founder custom photo path persistence
        val store = SettingsStore(context)
        store.updateFounderPhotoPath("/data/user/0/com.example/files/founder_portrait.jpg")
        val restored = SettingsStore(context).readInitialSettingsSync()
        assertEquals("/data/user/0/com.example/files/founder_portrait.jpg", restored.founderPhotoPath)
        store.updateFounderPhotoPath("")
    }

    @Test
    fun clearPendingStateZeroesFractionalAccumulatorsAndPcAssetsSupportClipboardAndEject() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val ws = WebSocketManager()
        val bt = BluetoothHidManager(context)
        val udpClient = UdpFastLaneClient()
        val engine = InputDispatchEngine(ws, bt, udpClient)

        try {
            // Disconnected WebSocket guards must return false safely without exceptions
            org.junit.Assert.assertFalse(ws.isConnected())
            org.junit.Assert.assertFalse(ws.sendClipboardSync("வணக்கம் AirKey"))
            org.junit.Assert.assertFalse(ws.sendReleaseAll())
            org.junit.Assert.assertFalse(ws.sendEjectAndAwaitAck(50L))

            // Accumulate sub-pixel move & scroll remainders then wipe cleanly
            engine.enqueue(InputCommand.Move(dx = 0.45f, dy = -0.35f))
            engine.enqueue(InputCommand.Scroll(dx = 0.04f, dy = 0.03f))
            engine.flushRealTimeTick()
            engine.enqueue(InputCommand.Move(dx = 0.25f, dy = 0.15f))

            engine.clearPendingState(pauseLoop = true)
            val cleared = engine.subPixelSnapshot()
            assertEquals(8, cleared.size)
            cleared.forEach { value ->
                assertEquals(0f, value, 0.0001f)
            }
            engine.resumeLoop()
        } finally {
            engine.shutdown()
            udpClient.shutdown()
            ws.shutdown()
            bt.shutdown()
        }

        // Verify bundled Windows receiver assets contain clipboard, modifier cleanup, and CMD eject exit logic
        val pyText = context.assets.open("pc_receiver.py").bufferedReader().use { it.readText() }
        val batText = context.assets.open("run_pc_server.bat").bufferedReader().use { it.readText() }
        assertTrue(pyText.contains("def set_windows_clipboard_text"))
        assertTrue(pyText.contains("CF_UNICODETEXT"))
        assertTrue(pyText.contains("\"clipboard_sync\""))
        assertTrue(pyText.contains("def release_all_inputs"))
        assertTrue(pyText.contains("\"eject_ack\""))
        assertTrue(pyText.contains("sys.exit(42)"))
        assertTrue(batText.contains("AIRKEY_EXIT"))
        assertTrue(batText.contains("if \"%AIRKEY_EXIT%\"==\"42\""))
    }

    @Test
    fun smartContextMenuNavigatorMapsAllQuickActionsAndLifecycleAutoDismiss() {
        assertEquals(6, ContextMenuQuickAction.entries.size)
        assertEquals(InputCommand.KeyPress("enter"), ContextMenuQuickAction.OPEN.command)
        assertEquals(InputCommand.KeyPress("f2"), ContextMenuQuickAction.RENAME.command)
        assertEquals(InputCommand.Shortcut(listOf("ctrl", "c")), ContextMenuQuickAction.COPY.command)
        assertEquals(InputCommand.Shortcut(listOf("ctrl", "x")), ContextMenuQuickAction.CUT.command)
        assertEquals(InputCommand.KeyPress("delete"), ContextMenuQuickAction.DELETE.command)
        assertEquals(InputCommand.Shortcut(listOf("alt", "enter")), ContextMenuQuickAction.PROPERTIES.command)

        val app = ApplicationProvider.getApplicationContext<Application>()
        val vmStore = androidx.lifecycle.ViewModelStore()
        val vm = androidx.lifecycle.ViewModelProvider(
            vmStore,
            androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.getInstance(app)
        )[AirKeyViewModel::class.java]
        try {
            org.junit.Assert.assertFalse(vm.contextMenuNavigatorVisible.value)

            // Right-click triggers Smart Context Menu Navigator
            vm.onRightButtonClick()
            assertTrue(vm.contextMenuNavigatorVisible.value)

        // Arrow navigation & submenu expansion keep navigator open
        vm.contextMenuNavigateUp()
        vm.contextMenuNavigateDown()
        vm.contextMenuExpandSubmenu()
        assertTrue(vm.contextMenuNavigatorVisible.value)

        // OK auto-dismisses
        vm.contextMenuConfirmOk()
        org.junit.Assert.assertFalse(vm.contextMenuNavigatorVisible.value)

        // Esc auto-dismisses
        vm.onRightButtonClick()
        assertTrue(vm.contextMenuNavigatorVisible.value)
        vm.contextMenuCancelEsc()
        org.junit.Assert.assertFalse(vm.contextMenuNavigatorVisible.value)

        // Quick action auto-dismisses
        vm.onRightButtonClick()
        assertTrue(vm.contextMenuNavigatorVisible.value)
        vm.contextMenuQuickAction(ContextMenuQuickAction.RENAME)
        org.junit.Assert.assertFalse(vm.contextMenuNavigatorVisible.value)

        // Touchpad tap auto-dismisses
        vm.onRightButtonClick()
        assertTrue(vm.contextMenuNavigatorVisible.value)
        vm.onTrackpadTap()
        org.junit.Assert.assertFalse(vm.contextMenuNavigatorVisible.value)

        // Switching to Keyboard auto-dismisses
        vm.onRightButtonClick()
        assertTrue(vm.contextMenuNavigatorVisible.value)
        vm.switchMode(InputMode.KEYBOARD)
        org.junit.Assert.assertFalse(vm.contextMenuNavigatorVisible.value)
        } finally {
            vm.disconnect()
            vmStore.clear()
        }
    }

    @Test
    fun keyboardLanguageSwitchClearsLatchedModifiersAndPcReceiverCoversAllShortcuts() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vmStore = androidx.lifecycle.ViewModelStore()
        val vm = androidx.lifecycle.ViewModelProvider(
            vmStore,
            androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.getInstance(app)
        )[AirKeyViewModel::class.java]
        try {
            vm.onKeyboardKeyTap("ctrl")
            assertTrue("ctrl" in vm.latchedModifiers.value)

            vm.toggleKeyboardLanguage()
            assertTrue("Latched modifiers must reset when switching language", vm.latchedModifiers.value.isEmpty())

            val pyText = app.assets.open("pc_receiver.py").bufferedReader().use { it.readText() }
            assertTrue(pyText.contains("MOUSEEVENTF_MIDDLEDOWN = 0x0020"))
            assertTrue(pyText.contains("MOUSEEVENTF_MIDDLEUP = 0x0040"))
            assertTrue(pyText.contains("GetAsyncKeyState(0x04)"))
            assertTrue(pyText.contains("\";\": 0xBA"))
            assertTrue(pyText.contains("\"insert\": 0x2D"))
            org.junit.Assert.assertFalse(
                "Unshifted '+' in WIN_VK_MAP would drop Shift and type '=' instead of '+'",
                pyText.contains("\"+\": 0xBB")
            )

            val allShortcutKeys = ShortcutRepository.defaultShortcuts.flatMap { it.keys }.toSet()
            allShortcutKeys.forEach { keyToken ->
                assertTrue(
                    "pc_receiver.py must map shortcut token '$keyToken'",
                    keyToken.length == 1 || pyText.contains("\"$keyToken\"")
                )
            }
            // Allow background DataStore/sync IO launched by toggleKeyboardLanguage to complete before sandbox cleanup
            delay(250L)
        } finally {
            vm.disconnect()
            vmStore.clear()
        }
    }
}

