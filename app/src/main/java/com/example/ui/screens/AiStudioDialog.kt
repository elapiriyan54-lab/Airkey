package com.example.ui.screens

import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.view.ViewGroup
import android.view.WindowManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ai.AiStudioViewModel
import com.example.ai.ImageStudioUiState
import com.example.ai.TtsUiState
import com.example.ui.components.LiquidGlassPanel
import com.example.ui.components.SkeuomorphicLedDot
import com.example.ui.components.SkeuomorphicRecessedWell
import com.example.ui.theme.AirKeyThemeStyle
import kotlinx.coroutines.launch

@Composable
fun AiStudioDialog(
    theme: AirKeyThemeStyle,
    glowIntensity: Float,
    aiViewModel: AiStudioViewModel,
    onApplyWallpaperPath: (String) -> Unit,
    onSendTextToPc: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }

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
                .padding(horizontal = 12.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            LiquidGlassPanel(
                theme = theme,
                glowIntensity = glowIntensity,
                cornerRadius = 24.dp,
                showCornerScrews = true,
                surfaceColor = if (theme.isLight) Color(0xF5FFFFFF) else Color(0xEE0D1017),
                modifier = Modifier
                    .fillMaxWidth(0.96f)
                    .fillMaxHeight(0.94f)
                    .widthIn(max = 1040.dp)
                    .testTag("ai_studio_dialog_panel")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = theme.accentPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = "AirKey Gemini Studio",
                                style = MaterialTheme.typography.titleMedium,
                                color = theme.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AiTabPill(
                                label = "Voice (TTS)",
                                selected = selectedTab == 0,
                                theme = theme,
                                onClick = { selectedTab = 0 },
                                testTag = "ai_tab_tts"
                            )
                            AiTabPill(
                                label = "Wallpaper Studio",
                                selected = selectedTab == 1,
                                theme = theme,
                                onClick = { selectedTab = 1 },
                                testTag = "ai_tab_image"
                            )
                        }

                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("close_ai_studio_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close AI Studio",
                                tint = theme.textPrimary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        when (selectedTab) {
                            0 -> GeminiTtsTab(
                                theme = theme,
                                aiViewModel = aiViewModel,
                                onSendTextToPc = onSendTextToPc
                            )

                            else -> GeminiImageStudioTab(
                                theme = theme,
                                aiViewModel = aiViewModel,
                                onApplyWallpaperPath = onApplyWallpaperPath,
                                onDone = onDismiss
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AiTabPill(
    label: String,
    selected: Boolean,
    theme: AirKeyThemeStyle,
    onClick: () -> Unit,
    testTag: String
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    Box(
        modifier = Modifier
            .height(36.dp)
            .offset(y = if (pressed) 1.5.dp else 0.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(
                Brush.verticalGradient(
                    when {
                        pressed -> listOf(theme.accentPrimary.copy(alpha = 0.14f), theme.accentPrimary.copy(alpha = 0.34f))
                        selected -> listOf(theme.accentPrimary.copy(alpha = 0.34f), theme.accentPrimary.copy(alpha = 0.14f))
                        else -> listOf(theme.textPrimary.copy(alpha = 0.11f), theme.textPrimary.copy(alpha = 0.04f))
                    }
                )
            )
            .border(
                width = if (selected || pressed) 1.3.dp else 1.dp,
                brush = Brush.verticalGradient(
                    when {
                        pressed -> listOf(Color.Black.copy(alpha = 0.72f), theme.accentPrimary)
                        selected -> listOf(theme.accentPrimary, Color.Black.copy(alpha = 0.72f))
                        else -> listOf(theme.glassSpecularTop.copy(alpha = 0.55f), Color.Black.copy(alpha = 0.65f))
                    }
                ),
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 14.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            SkeuomorphicLedDot(
                color = theme.accentPrimary,
                isLit = selected,
                size = 6.dp
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) theme.accentPrimary else theme.textSecondary
            )
        }
    }
}

@Composable
private fun GeminiTtsTab(
    theme: AirKeyThemeStyle,
    aiViewModel: AiStudioViewModel,
    onSendTextToPc: (String) -> Unit
) {
    val ttsState by aiViewModel.ttsState.collectAsStateWithLifecycle()
    var textInput by remember { mutableStateOf("AirKey is connected over 5 gigahertz Wi-Fi and ready.") }
    var styleInput by remember { mutableStateOf("Speak clearly and warmly") }
    var selectedVoice by remember { mutableStateOf(aiViewModel.availableVoices.first()) }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = theme.accentPrimary,
        unfocusedBorderColor = theme.textSecondary.copy(alpha = 0.4f),
        focusedTextColor = theme.textPrimary,
        unfocusedTextColor = theme.textPrimary,
        focusedLabelColor = theme.accentPrimary,
        unfocusedLabelColor = theme.textSecondary
    )

    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(
            modifier = Modifier
                .weight(1.1f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Gemini Text-to-Speech (gemini-3.1-flash-tts-preview)",
                style = MaterialTheme.typography.titleMedium,
                color = theme.accentPrimary
            )

            OutlinedTextField(
                value = textInput,
                onValueChange = { textInput = it },
                label = { Text("Text to speak aloud or beam to PC") },
                minLines = 3,
                maxLines = 4,
                colors = textFieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tts_text_input")
            )

            OutlinedTextField(
                value = styleInput,
                onValueChange = { styleInput = it },
                label = { Text("Delivery tone / prompt cue (optional)") },
                singleLine = true,
                colors = textFieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { aiViewModel.speakText(textInput, selectedVoice, styleInput) },
                    enabled = ttsState !is TtsUiState.Generating,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = theme.accentPrimary,
                        contentColor = if (theme.isLight) Color.White else Color.Black
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .testTag("tts_speak_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Speak with Gemini")
                }

                OutlinedButton(
                    onClick = { onSendTextToPc(textInput) },
                    modifier = Modifier
                        .height(46.dp)
                        .testTag("tts_send_to_pc_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = null,
                        tint = theme.accentPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Type on PC", color = theme.textPrimary)
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(0.9f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Voice Persona",
                style = MaterialTheme.typography.titleMedium,
                color = theme.textPrimary
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                aiViewModel.availableVoices.forEach { voice ->
                    val chosen = voice == selectedVoice
                    Box(
                        modifier = Modifier
                            .height(36.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (chosen) theme.accentPrimary.copy(alpha = 0.24f)
                                else theme.textPrimary.copy(alpha = 0.06f)
                            )
                            .border(
                                width = 1.dp,
                                color = if (chosen) theme.accentPrimary else theme.textSecondary.copy(alpha = 0.25f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { selectedVoice = voice }
                            .padding(horizontal = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = voice,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (chosen) theme.accentPrimary else theme.textPrimary
                        )
                    }
                }
            }

            SkeuomorphicRecessedWell(
                theme = theme,
                cornerRadius = 16.dp,
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Box(modifier = Modifier.padding(16.dp), contentAlignment = Alignment.Center) {
                when (val state = ttsState) {
                    is TtsUiState.Idle -> Text(
                        text = "Pick a voice and tap Speak with Gemini to synthesize natural speech.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = theme.textSecondary
                    )

                    is TtsUiState.Generating -> Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(color = theme.accentPrimary)
                        Text(
                            text = "Synthesizing audio with Gemini TTS...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = theme.textPrimary
                        )
                    }

                    is TtsUiState.Playing -> Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Playing (${state.voice})...",
                            style = MaterialTheme.typography.titleMedium,
                            color = theme.accentPrimary
                        )
                        OutlinedButton(onClick = { aiViewModel.stopAudioPlayback() }) {
                            Icon(Icons.Default.Stop, contentDescription = null, tint = theme.accentPrimary)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Stop", color = theme.textPrimary)
                        }
                    }

                    is TtsUiState.Ready -> Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Ready • ${state.voice} (${state.bytesCount / 1024} KB PCM)",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFF38E58B)
                        )
                        OutlinedButton(
                            onClick = { aiViewModel.replayLastAudio(state.voice, state.text) }
                        ) {
                            Icon(Icons.Default.Replay, contentDescription = null, tint = theme.accentPrimary)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Replay Audio", color = theme.textPrimary)
                        }
                    }

                    is TtsUiState.Error -> Text(
                        text = "Error: ${state.message}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFFF6B81)
                    )
                }
                }
            }
        }
    }
}

@Composable
private fun GeminiImageStudioTab(
    theme: AirKeyThemeStyle,
    aiViewModel: AiStudioViewModel,
    onApplyWallpaperPath: (String) -> Unit,
    onDone: () -> Unit
) {
    val imageState by aiViewModel.imageState.collectAsStateWithLifecycle()
    val sourceBitmap by aiViewModel.sourceImageForEdit.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    var promptInput by remember {
        mutableStateOf("Abstract liquid black obsidian and glowing molten gold glass waves, luxury minimalist wallpaper")
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            aiViewModel.loadSourceBitmapFromUri(uri)
        }
    }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = theme.accentPrimary,
        unfocusedBorderColor = theme.textSecondary.copy(alpha = 0.4f),
        focusedTextColor = theme.textPrimary,
        unfocusedTextColor = theme.textPrimary,
        focusedLabelColor = theme.accentPrimary,
        unfocusedLabelColor = theme.textSecondary
    )

    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Create & Edit Backgrounds (gemini-nano-banana-2.1)",
                style = MaterialTheme.typography.titleMedium,
                color = theme.accentPrimary
            )

            OutlinedTextField(
                value = promptInput,
                onValueChange = { promptInput = it },
                label = {
                    Text(
                        if (sourceBitmap != null) "Edit instruction for selected image"
                        else "Describe a liquid-glass background to generate"
                    )
                },
                minLines = 3,
                maxLines = 4,
                colors = textFieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("image_prompt_input")
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val presets = listOf(
                    "Deep ocean turquoise liquid glass ripples" to "Ocean Glass",
                    "Neon pink and cyan cyberpunk liquid plasma" to "Neon Cyber",
                    "Emerald forest dew drops on botanical glass" to "Forest Dew"
                )
                presets.forEach { (prompt, chip) ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(theme.accentPrimary.copy(alpha = 0.14f))
                            .clickable { promptInput = prompt }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(chip, style = MaterialTheme.typography.labelSmall, color = theme.textPrimary)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier
                        .height(44.dp)
                        .testTag("pick_image_for_edit_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.AddPhotoAlternate,
                        contentDescription = null,
                        tint = theme.accentPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        if (sourceBitmap != null) "Change Photo" else "Pick Photo to Edit",
                        color = theme.textPrimary
                    )
                }

                if (sourceBitmap != null) {
                    OutlinedButton(
                        onClick = { aiViewModel.clearSourceImageForEdit() },
                        modifier = Modifier.height(44.dp)
                    ) {
                        Text("Clear Photo", color = theme.textSecondary)
                    }
                }
            }

            Button(
                onClick = { aiViewModel.generateOrEditImage(promptInput) },
                enabled = imageState !is ImageStudioUiState.Loading,
                colors = ButtonDefaults.buttonColors(
                    containerColor = theme.accentPrimary,
                    contentColor = if (theme.isLight) Color.White else Color.Black
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .testTag("generate_image_button")
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (sourceBitmap != null) "Edit Image with Gemini" else "Generate Wallpaper")
            }
        }

        // Right Column: Output Preview & Apply
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SkeuomorphicRecessedWell(
                theme = theme,
                cornerRadius = 18.dp,
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                when (val state = imageState) {
                    is ImageStudioUiState.Idle -> {
                        val picked = sourceBitmap
                        if (picked != null) {
                            Image(
                                bitmap = picked.asImageBitmap(),
                                contentDescription = "Selected photo to edit",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.Image,
                                    contentDescription = null,
                                    tint = theme.textSecondary,
                                    modifier = Modifier.size(36.dp)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Generated artwork preview appears here",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = theme.textSecondary
                                )
                            }
                        }
                    }

                    is ImageStudioUiState.Loading -> Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(color = theme.accentPrimary)
                        Text(
                            text = "Synthesizing with Nano Banana 2.1 (may take 30-60s)...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = theme.textPrimary
                        )
                    }

                    is ImageStudioUiState.Success -> {
                        Image(
                            bitmap = state.bitmap.asImageBitmap(),
                            contentDescription = "Generated AI Wallpaper",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }

                    is ImageStudioUiState.Error -> Text(
                        text = "Error: ${state.message}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFFF6B81),
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            if (imageState is ImageStudioUiState.Success) {
                val successState = imageState as ImageStudioUiState.Success
                Button(
                    onClick = {
                        scope.launch {
                            val savedPath = aiViewModel.saveBitmapAsAppBackground(successState.bitmap)
                            if (savedPath != null) {
                                onApplyWallpaperPath(savedPath)
                                onDone()
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF38E58B),
                        contentColor = Color.Black
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .testTag("apply_ai_wallpaper_button")
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Apply as AirKey Background")
                }
            }
        }
    }
}
