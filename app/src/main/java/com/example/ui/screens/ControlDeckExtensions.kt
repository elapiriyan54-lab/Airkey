package com.example.ui.screens

import android.content.ClipboardManager
import android.content.Context
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.view.ViewGroup
import android.view.WindowManager
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeDown
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Brightness2
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Eject
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PresentToAll
import androidx.compose.material.icons.filled.Slideshow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.example.model.ShortcutProfile
import com.example.ui.components.LiquidGlassPanel
import com.example.ui.components.SkeuomorphicLedDot
import com.example.ui.theme.AirKeyThemeStyle

@Composable
internal fun ShortcutProfileChipStrip(
    activeProfile: ShortcutProfile,
    theme: AirKeyThemeStyle,
    onSelectProfile: (ShortcutProfile) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ShortcutProfile.entries.forEach { profile ->
            val selected = profile == activeProfile
            val interactionSource = remember { MutableInteractionSource() }
            val pressed by interactionSource.collectIsPressedAsState()
            Box(
                modifier = Modifier
                    .height(28.dp)
                    .offset(y = if (pressed) 1.dp else 0.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        androidx.compose.ui.graphics.Brush.verticalGradient(
                            when {
                                pressed -> listOf(theme.accentPrimary.copy(alpha = 0.14f), theme.accentPrimary.copy(alpha = 0.34f))
                                selected -> listOf(theme.accentPrimary.copy(alpha = 0.34f), theme.accentPrimary.copy(alpha = 0.14f))
                                else -> listOf(theme.textPrimary.copy(alpha = 0.11f), theme.textPrimary.copy(alpha = 0.04f))
                            }
                        )
                    )
                    .border(
                        width = if (selected || pressed) 1.2.dp else 0.9.dp,
                        brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                            when {
                                pressed -> listOf(Color.Black.copy(alpha = 0.72f), theme.accentPrimary)
                                selected -> listOf(theme.accentPrimary, Color.Black.copy(alpha = 0.65f))
                                else -> listOf(theme.glassSpecularTop.copy(alpha = 0.55f), Color.Black.copy(alpha = 0.65f))
                            }
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null
                    ) { onSelectProfile(profile) }
                    .padding(horizontal = 9.dp)
                    .testTag("shortcut_profile_chip_${profile.id}"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = profile.displayName,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = if (selected) theme.accentPrimary else theme.textSecondary,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
internal fun MediaPresentationDeckPanel(
    theme: AirKeyThemeStyle,
    glowIntensity: Float,
    onMediaAction: (String) -> Unit,
    onPresentationAction: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val fillVertical = maxHeight >= 250.dp
        val scrollState = rememberScrollState()
        val columnModifier = if (fillVertical) {
            Modifier.fillMaxSize()
        } else {
            Modifier
                .fillMaxWidth()
                .verticalScroll(scrollState)
        }

        Column(
            modifier = columnModifier,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            val rowModifier = if (fillVertical) {
                Modifier
                    .fillMaxWidth()
                    .weight(1f)
            } else {
                Modifier
                    .fillMaxWidth()
                    .height(44.dp)
            }
            // Section 1: Media Playback & Volume
            Text(
                text = "MEDIA CONTROLS",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = theme.accentPrimary,
                maxLines = 1
            )

            Row(
                modifier = rowModifier,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                DeckActionPill(
                    label = "Prev",
                    icon = Icons.Default.FastRewind,
                    theme = theme,
                    glowIntensity = glowIntensity,
                    onClick = { onMediaAction("prevtrack") },
                    testTag = "media_prev_button",
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                DeckActionPill(
                    label = "Play",
                    icon = Icons.Default.PlayArrow,
                    theme = theme,
                    glowIntensity = glowIntensity,
                    emphasize = true,
                    onClick = { onMediaAction("playpause") },
                    testTag = "media_playpause_button",
                    modifier = Modifier
                        .weight(1.3f)
                        .fillMaxHeight()
                )
                DeckActionPill(
                    label = "Next",
                    icon = Icons.Default.FastForward,
                    theme = theme,
                    glowIntensity = glowIntensity,
                    onClick = { onMediaAction("nexttrack") },
                    testTag = "media_next_button",
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }

            Row(
                modifier = rowModifier,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                DeckActionPill(
                    label = "Mute",
                    icon = Icons.AutoMirrored.Filled.VolumeOff,
                    theme = theme,
                    glowIntensity = glowIntensity,
                    onClick = { onMediaAction("volumemute") },
                    testTag = "media_mute_button",
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                DeckActionPill(
                    label = "Vol -",
                    icon = Icons.AutoMirrored.Filled.VolumeDown,
                    theme = theme,
                    glowIntensity = glowIntensity,
                    onClick = { onMediaAction("volumedown") },
                    testTag = "media_voldown_button",
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                DeckActionPill(
                    label = "Vol +",
                    icon = Icons.AutoMirrored.Filled.VolumeUp,
                    theme = theme,
                    glowIntensity = glowIntensity,
                    onClick = { onMediaAction("volumeup") },
                    testTag = "media_volup_button",
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }

            // Section 2: Presentation / Slide Remote
            Text(
                text = "PRESENTATION REMOTE",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = theme.accentSecondary,
                maxLines = 1
            )

            Row(
                modifier = rowModifier,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                DeckActionPill(
                    label = "Start (F5)",
                    icon = Icons.Default.Slideshow,
                    theme = theme,
                    glowIntensity = glowIntensity,
                    emphasize = true,
                    onClick = { onPresentationAction("start") },
                    testTag = "ppt_start_button",
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                DeckActionPill(
                    label = "Cur (⇧F5)",
                    icon = Icons.Default.PresentToAll,
                    theme = theme,
                    glowIntensity = glowIntensity,
                    onClick = { onPresentationAction("from_current") },
                    testTag = "ppt_from_current_button",
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }

            Row(
                modifier = rowModifier,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                DeckActionPill(
                    label = "Prev Slide",
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    theme = theme,
                    glowIntensity = glowIntensity,
                    onClick = { onPresentationAction("prev_slide") },
                    testTag = "ppt_prev_slide_button",
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                DeckActionPill(
                    label = "Next Slide",
                    icon = Icons.AutoMirrored.Filled.ArrowForward,
                    theme = theme,
                    glowIntensity = glowIntensity,
                    emphasize = true,
                    onClick = { onPresentationAction("next_slide") },
                    testTag = "ppt_next_slide_button",
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }

            Row(
                modifier = rowModifier,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                DeckActionPill(
                    label = "Black (B)",
                    icon = Icons.Default.Brightness2,
                    theme = theme,
                    glowIntensity = glowIntensity,
                    onClick = { onPresentationAction("black_screen") },
                    testTag = "ppt_black_screen_button",
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                DeckActionPill(
                    label = "Exit (Esc)",
                    icon = Icons.Default.FullscreenExit,
                    theme = theme,
                    glowIntensity = glowIntensity,
                    onClick = { onPresentationAction("exit") },
                    testTag = "ppt_exit_button",
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }
        }
    }
}

@Composable
private fun DeckActionPill(
    label: String,
    icon: ImageVector,
    theme: AirKeyThemeStyle,
    glowIntensity: Float,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
    emphasize: Boolean = false
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    LiquidGlassPanel(
        theme = theme,
        glowIntensity = glowIntensity * if (emphasize || pressed) 0.95f else 0.55f,
        cornerRadius = 12.dp,
        isHighlighted = emphasize || pressed,
        isPressed = pressed,
        surfaceColor = if (emphasize) theme.accentPrimary.copy(alpha = 0.24f) else theme.glassSurface,
        borderWidth = 1.2.dp,
        contentAlignment = Alignment.Center,
        modifier = modifier
            .heightIn(min = 38.dp)
            .offset(y = if (pressed) 1.5.dp else 0.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (emphasize) {
                SkeuomorphicLedDot(
                    color = theme.accentPrimary,
                    isLit = true,
                    size = 7.dp
                )
            }
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (emphasize || pressed) theme.accentPrimary else theme.accentSecondary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (emphasize) FontWeight.Bold else FontWeight.SemiBold
                ),
                color = theme.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ClipboardSyncDialog(
    theme: AirKeyThemeStyle,
    glowIntensity: Float,
    onSendClipboardToPc: (String) -> Pair<Boolean, String>,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val windowInfo = LocalWindowInfo.current
    var textInput by remember { mutableStateOf("") }
    var statusNotice by remember { mutableStateOf<String?>(null) }
    var statusSuccess by remember { mutableStateOf<Boolean?>(null) }
    var autoLoadedOnce by remember { mutableStateOf(false) }

    fun readPhoneClipboard(): String {
        return try {
            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            val clip = cm?.primaryClip
            if (clip != null && clip.itemCount > 0) {
                buildString {
                    for (i in 0 until clip.itemCount) {
                        val part = clip.getItemAt(i).coerceToText(context)?.toString().orEmpty()
                        if (part.isNotEmpty()) {
                            if (isNotEmpty()) append('\n')
                            append(part)
                        }
                    }
                }
            } else {
                ""
            }
        } catch (_: Exception) {
            ""
        }
    }

    // Android 10+ requires dialog window focus before primaryClip is readable
    LaunchedEffect(windowInfo.isWindowFocused) {
        if (windowInfo.isWindowFocused && !autoLoadedOnce && textInput.isEmpty()) {
            autoLoadedOnce = true
            val copied = readPhoneClipboard()
            if (copied.isNotBlank()) {
                textInput = copied
                statusNotice = "Loaded ${copied.length} chars from phone clipboard."
                statusSuccess = true
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        val dialogWindow = (LocalView.current.parent as? DialogWindowProvider)?.window
        SideEffect {
            dialogWindow?.apply {
                setBackgroundDrawable(ColorDrawable(android.graphics.Color.TRANSPARENT))
                setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                setDimAmount(0f)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    attributes = attributes.apply {
                        layoutInDisplayCutoutMode =
                            WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.58f))
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            LiquidGlassPanel(
                theme = theme,
                glowIntensity = glowIntensity,
                cornerRadius = 22.dp,
                showCornerScrews = true,
                surfaceColor = if (theme.isLight) Color(0xF5FFFFFF) else Color(0xF20D1017),
                modifier = Modifier
                    .widthIn(min = 340.dp, max = 640.dp)
                    .fillMaxWidth(0.88f)
                    .testTag("clipboard_sync_dialog")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentPaste,
                                contentDescription = null,
                                tint = theme.accentPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text(
                                    text = "Clipboard Sync & Quick Paste",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = theme.textPrimary
                                )
                                Text(
                                    text = "Copies to Windows clipboard & pastes English, Tamil Unicode, multi-line & URLs",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = theme.textSecondary
                                )
                            }
                        }

                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("close_clipboard_dialog_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close Clipboard Sync",
                                tint = theme.textPrimary
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val copied = readPhoneClipboard().ifBlank { textInput }
                                if (copied.isNotBlank()) {
                                    textInput = copied
                                    val (ok, msg) = onSendClipboardToPc(copied)
                                    statusSuccess = ok
                                    statusNotice = msg
                                } else {
                                    statusSuccess = false
                                    statusNotice = "Phone clipboard is empty or non-text."
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = theme.accentPrimary,
                                contentColor = if (theme.isLight) Color.White else Color.Black
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("paste_and_send_clipboard_button")
                        ) {
                            Icon(Icons.Default.ContentPaste, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Paste Phone Clipboard & Send", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }

                        OutlinedButton(
                            onClick = {
                                val copied = readPhoneClipboard()
                                if (copied.isNotBlank()) {
                                    textInput = copied
                                    statusSuccess = true
                                    statusNotice = "Loaded ${copied.length} chars from phone clipboard."
                                } else {
                                    statusSuccess = false
                                    statusNotice = "Phone clipboard is empty."
                                }
                            },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("fill_from_clipboard_button")
                        ) {
                            Text("Load Copy", color = theme.textPrimary)
                        }
                    }

                    OutlinedTextField(
                        value = textInput,
                        onValueChange = { textInput = it },
                        label = { Text("Text, Link/URL, Note, or தமிழ் Phrase") },
                        minLines = 2,
                        maxLines = 4,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = theme.accentPrimary,
                            unfocusedBorderColor = theme.textSecondary.copy(alpha = 0.4f),
                            focusedTextColor = theme.textPrimary,
                            unfocusedTextColor = theme.textPrimary,
                            focusedLabelColor = theme.accentPrimary,
                            unfocusedLabelColor = theme.textSecondary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("clipboard_text_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val noticeColor = when (statusSuccess) {
                            true -> Color(0xFF38E58B)
                            false -> Color(0xFFFF6B81)
                            null -> theme.accentSecondary
                        }
                        Text(
                            text = statusNotice ?: "Supports newlines, URLs, symbols & Tamil Unicode",
                            style = MaterialTheme.typography.labelSmall,
                            color = noticeColor,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    textInput = ""
                                    statusNotice = null
                                    statusSuccess = null
                                },
                                enabled = textInput.isNotEmpty(),
                                modifier = Modifier
                                    .height(44.dp)
                                    .testTag("clear_clipboard_input_button")
                            ) {
                                Text("Clear", color = theme.textPrimary)
                            }
                            Button(
                                onClick = {
                                    if (textInput.isNotBlank()) {
                                        val (ok, msg) = onSendClipboardToPc(textInput)
                                        statusSuccess = ok
                                        statusNotice = msg
                                    }
                                },
                                enabled = textInput.isNotBlank(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = theme.accentSecondary,
                                    contentColor = if (theme.isLight) Color.White else Color.Black
                                ),
                                modifier = Modifier
                                    .height(44.dp)
                                    .testTag("send_clipboard_text_button")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Send to PC")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EjectConfirmDialog(
    theme: AirKeyThemeStyle,
    glowIntensity: Float,
    isWifiConnected: Boolean,
    isEjecting: Boolean,
    onConfirmEject: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = { if (!isEjecting) onDismiss() },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
            dismissOnBackPress = !isEjecting,
            dismissOnClickOutside = !isEjecting
        )
    ) {
        val dialogWindow = (LocalView.current.parent as? DialogWindowProvider)?.window
        SideEffect {
            dialogWindow?.apply {
                setBackgroundDrawable(ColorDrawable(android.graphics.Color.TRANSPARENT))
                setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                setDimAmount(0f)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    attributes = attributes.apply {
                        layoutInDisplayCutoutMode =
                            WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.62f))
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            LiquidGlassPanel(
                theme = theme,
                glowIntensity = glowIntensity,
                cornerRadius = 22.dp,
                showCornerScrews = true,
                surfaceColor = if (theme.isLight) Color(0xF6FFFFFF) else Color(0xF40D1017),
                modifier = Modifier
                    .widthIn(min = 340.dp, max = 480.dp)
                    .testTag("eject_confirm_dialog")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0x28FF5C77))
                                .border(1.dp, Color(0x66FF5C77), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Eject,
                                contentDescription = "Eject AirKey Session",
                                tint = Color(0xFFFF6B81),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Eject & Close AirKey",
                                style = MaterialTheme.typography.titleMedium,
                                color = theme.textPrimary
                            )
                            Text(
                                text = "Clean session shutdown",
                                style = MaterialTheme.typography.labelSmall,
                                color = theme.textSecondary
                            )
                        }
                    }

                    Text(
                        text = if (isWifiConnected) {
                            "This will release all held mouse buttons and keys, close the Windows PC receiver and its CMD window, and exit AirKey cleanly."
                        } else {
                            "This will release all pending inputs, close active connections, and exit AirKey cleanly."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = theme.textSecondary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            enabled = !isEjecting,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("cancel_eject_button")
                        ) {
                            Text("Cancel", color = theme.textPrimary)
                        }
                        Button(
                            onClick = onConfirmEject,
                            enabled = !isEjecting,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFE04862),
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("confirm_eject_button")
                        ) {
                            Icon(Icons.Default.Eject, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isEjecting) "Ejecting..." else "Eject Now")
                        }
                    }
                }
            }
        }
    }
}
