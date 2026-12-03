package com.example.data

import com.example.model.ShortcutIconType
import com.example.model.ShortcutProfile
import com.example.model.WindowsShortcut

object ShortcutRepository {

    val defaultShortcuts: List<WindowsShortcut> = listOf(
        WindowsShortcut(
            id = "ctrl_c",
            label = "Ctrl + C",
            title = "Copy",
            description = "Copies the currently selected text, file, folder, or image to the Windows clipboard.",
            keys = listOf("ctrl", "c"),
            iconType = ShortcutIconType.COPY,
            defaultRank = 1
        ),
        WindowsShortcut(
            id = "ctrl_v",
            label = "Ctrl + V",
            title = "Paste",
            description = "Pastes the most recently copied or cut item from the clipboard at the active cursor.",
            keys = listOf("ctrl", "v"),
            iconType = ShortcutIconType.PASTE,
            defaultRank = 2
        ),
        WindowsShortcut(
            id = "ctrl_x",
            label = "Ctrl + X",
            title = "Cut",
            description = "Removes the selected text or file and places it onto the clipboard to move elsewhere.",
            keys = listOf("ctrl", "x"),
            iconType = ShortcutIconType.CUT,
            defaultRank = 3
        ),
        WindowsShortcut(
            id = "ctrl_z",
            label = "Ctrl + Z",
            title = "Undo",
            description = "Reverses the last editing, typing, or file management action in the active app.",
            keys = listOf("ctrl", "z"),
            iconType = ShortcutIconType.UNDO,
            defaultRank = 4
        ),
        WindowsShortcut(
            id = "ctrl_a",
            label = "Ctrl + A",
            title = "Select All",
            description = "Highlights every item, file, or character inside the active document or folder.",
            keys = listOf("ctrl", "a"),
            iconType = ShortcutIconType.SELECT_ALL,
            defaultRank = 5
        ),
        WindowsShortcut(
            id = "ctrl_s",
            label = "Ctrl + S",
            title = "Save",
            description = "Saves changes in the current document, editor, IDE, or active workspace.",
            keys = listOf("ctrl", "s"),
            iconType = ShortcutIconType.SAVE,
            defaultRank = 6
        ),
        WindowsShortcut(
            id = "alt_tab",
            label = "Alt + Tab",
            title = "Switch Windows",
            description = "Cycles quickly between open desktop applications and active program windows.",
            keys = listOf("alt", "tab"),
            iconType = ShortcutIconType.SWITCH_WINDOW,
            defaultRank = 7
        ),
        WindowsShortcut(
            id = "ctrl_f",
            label = "Ctrl + F",
            title = "Find",
            description = "Opens the Find search bar inside browsers, editors, PDF viewers, and documents.",
            keys = listOf("ctrl", "f"),
            iconType = ShortcutIconType.FIND,
            defaultRank = 8
        ),
        WindowsShortcut(
            id = "ctrl_y",
            label = "Ctrl + Y",
            title = "Redo",
            description = "Re-applies an action that was previously undone with Ctrl + Z.",
            keys = listOf("ctrl", "y"),
            iconType = ShortcutIconType.REDO,
            defaultRank = 9
        ),
        WindowsShortcut(
            id = "ctrl_w",
            label = "Ctrl + W",
            title = "Close Tab / Window",
            description = "Closes the active browser tab, document tab, or File Explorer window.",
            keys = listOf("ctrl", "w"),
            iconType = ShortcutIconType.CLOSE_TAB,
            defaultRank = 10
        ),
        WindowsShortcut(
            id = "ctrl_t",
            label = "Ctrl + T",
            title = "New Tab",
            description = "Opens a fresh tab in Chrome, Edge, Firefox, or tabbed Windows Explorer.",
            keys = listOf("ctrl", "t"),
            iconType = ShortcutIconType.NEW_TAB,
            defaultRank = 11
        ),
        WindowsShortcut(
            id = "ctrl_shift_t",
            label = "Ctrl + Shift + T",
            title = "Reopen Closed Tab",
            description = "Restores the most recently closed browser tab in reverse order.",
            keys = listOf("ctrl", "shift", "t"),
            iconType = ShortcutIconType.REOPEN_TAB,
            defaultRank = 12
        ),
        WindowsShortcut(
            id = "win_d",
            label = "Win + D",
            title = "Show / Hide Desktop",
            description = "Minimizes all open windows to reveal the desktop, or restores them on a second press.",
            keys = listOf("win", "d"),
            iconType = ShortcutIconType.DESKTOP,
            defaultRank = 13
        ),
        WindowsShortcut(
            id = "win_e",
            label = "Win + E",
            title = "Open File Explorer",
            description = "Launches a new Windows File Explorer window to browse drives and folders.",
            keys = listOf("win", "e"),
            iconType = ShortcutIconType.EXPLORER,
            defaultRank = 14
        ),
        WindowsShortcut(
            id = "win_l",
            label = "Win + L",
            title = "Lock PC",
            description = "Immediately locks your Windows session and returns to the sign-in screen.",
            keys = listOf("win", "l"),
            iconType = ShortcutIconType.LOCK,
            defaultRank = 15
        ),
        WindowsShortcut(
            id = "win_shift_s",
            label = "Win + Shift + S",
            title = "Screenshot Snip",
            description = "Opens the Windows Snipping Tool overlay to capture a region, window, or screen.",
            keys = listOf("win", "shift", "s"),
            iconType = ShortcutIconType.SCREENSHOT,
            defaultRank = 16
        ),
        WindowsShortcut(
            id = "alt_f4",
            label = "Alt + F4",
            title = "Close Active App",
            description = "Force-closes the active window or opens the shutdown menu when on the desktop.",
            keys = listOf("alt", "f4"),
            iconType = ShortcutIconType.CLOSE_APP,
            defaultRank = 17
        ),
        WindowsShortcut(
            id = "ctrl_shift_esc",
            label = "Ctrl + Shift + Esc",
            title = "Task Manager",
            description = "Directly opens Windows Task Manager to monitor CPU, RAM, and running processes.",
            keys = listOf("ctrl", "shift", "esc"),
            iconType = ShortcutIconType.TASK_MANAGER,
            defaultRank = 18
        ),
        WindowsShortcut(
            id = "ctrl_alt_del",
            label = "Ctrl + Alt + Del",
            title = "Windows Security",
            description = "Opens the Windows Security screen (Lock, Switch User, Sign Out, Task Manager).",
            keys = listOf("ctrl", "alt", "delete"),
            iconType = ShortcutIconType.SECURITY,
            defaultRank = 19
        ),
        WindowsShortcut(
            id = "win_r",
            label = "Win + R",
            title = "Run Dialog",
            description = "Opens the Windows Run prompt to launch commands, tools, or folders directly.",
            keys = listOf("win", "r"),
            iconType = ShortcutIconType.RUN,
            defaultRank = 20
        ),
        WindowsShortcut(
            id = "win_i",
            label = "Win + I",
            title = "Windows Settings",
            description = "Opens the Windows System Settings app for display, Wi-Fi, and device controls.",
            keys = listOf("win", "i"),
            iconType = ShortcutIconType.SETTINGS,
            defaultRank = 21
        ),
        WindowsShortcut(
            id = "win_tab",
            label = "Win + Tab",
            title = "Task View",
            description = "Opens Windows Task View to manage virtual desktops and view all active windows.",
            keys = listOf("win", "tab"),
            iconType = ShortcutIconType.TASK_VIEW,
            defaultRank = 22
        ),
        WindowsShortcut(
            id = "win_v",
            label = "Win + V",
            title = "Clipboard History",
            description = "Opens the multi-item Windows Clipboard History popup to pick older copied items.",
            keys = listOf("win", "v"),
            iconType = ShortcutIconType.CLIPBOARD_HISTORY,
            defaultRank = 23
        ),
        WindowsShortcut(
            id = "f2",
            label = "F2",
            title = "Rename Item",
            description = "Enters inline rename mode for the currently selected file, folder, or spreadsheet cell.",
            keys = listOf("f2"),
            iconType = ShortcutIconType.RENAME,
            defaultRank = 24
        ),
        WindowsShortcut(
            id = "f5",
            label = "F5",
            title = "Refresh / Reload",
            description = "Reloads the current webpage, File Explorer folder, or starts a PowerPoint slideshow.",
            keys = listOf("f5"),
            iconType = ShortcutIconType.REFRESH,
            defaultRank = 25
        ),
        WindowsShortcut(
            id = "print_screen",
            label = "PrintScreen",
            title = "Full Screen Capture",
            description = "Captures the entire desktop display directly to the clipboard or Screenshots folder.",
            keys = listOf("printscreen"),
            iconType = ShortcutIconType.PRINT_SCREEN,
            defaultRank = 26
        )
    )

    fun curatedOrderForProfile(profile: ShortcutProfile): List<String> = when (profile) {
        ShortcutProfile.GENERAL_WINDOWS -> emptyList()
        ShortcutProfile.BROWSER_RESEARCH -> listOf(
            "ctrl_t", "ctrl_w", "ctrl_shift_t", "ctrl_f", "f5",
            "ctrl_c", "ctrl_v", "win_v", "ctrl_a", "alt_tab",
            "win_shift_s", "ctrl_s", "ctrl_z", "ctrl_x"
        )
        ShortcutProfile.MEDIA_EDITING -> listOf(
            "ctrl_z", "ctrl_y", "ctrl_c", "ctrl_x", "ctrl_v",
            "ctrl_s", "ctrl_a", "f2", "win_shift_s", "print_screen",
            "alt_tab", "win_v", "win_e", "ctrl_f"
        )
        ShortcutProfile.SYSTEM_POWER -> listOf(
            "ctrl_shift_esc", "win_e", "win_l", "win_r", "win_i",
            "win_d", "win_tab", "alt_tab", "alt_f4", "ctrl_alt_del",
            "f2", "f5", "print_screen"
        )
    }

    fun resolveOrderedShortcuts(customOrder: List<String>): List<WindowsShortcut> {
        if (customOrder.isEmpty()) return defaultShortcuts
        val byId = defaultShortcuts.associateBy { it.id }
        val ordered = customOrder.mapNotNull { byId[it] }.toMutableList()
        val seen = ordered.map { it.id }.toHashSet()
        defaultShortcuts.forEach { shortcut ->
            if (shortcut.id !in seen) {
                ordered.add(shortcut)
            }
        }
        return ordered
    }

    fun resolveShortcutsForProfile(
        profile: ShortcutProfile,
        customOrdersByProfile: Map<String, List<String>>,
        legacyGeneralOrder: List<String> = emptyList()
    ): List<WindowsShortcut> {
        val savedCustom = customOrdersByProfile[profile.id]
            ?: if (profile == ShortcutProfile.GENERAL_WINDOWS) legacyGeneralOrder else emptyList()
        val seedOrder = if (savedCustom.isNotEmpty()) {
            savedCustom
        } else {
            curatedOrderForProfile(profile)
        }
        return resolveOrderedShortcuts(seedOrder)
    }
}
