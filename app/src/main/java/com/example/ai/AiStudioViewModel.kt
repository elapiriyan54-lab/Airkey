package com.example.ai

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.ImagePart
import com.google.firebase.ai.type.InlineDataPart
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.SpeechConfig
import com.google.firebase.ai.type.Voice
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.io.File
import java.io.FileOutputStream

private const val TAG = "AiStudioViewModel"

sealed interface TtsUiState {
    data object Idle : TtsUiState
    data object Generating : TtsUiState
    data class Playing(val voice: String, val text: String) : TtsUiState
    data class Ready(val voice: String, val text: String, val bytesCount: Int) : TtsUiState
    data class Error(val message: String) : TtsUiState
}

sealed interface ImageStudioUiState {
    data object Idle : ImageStudioUiState
    data object Loading : ImageStudioUiState
    data class Success(val bitmap: Bitmap, val prompt: String) : ImageStudioUiState
    data class Error(val message: String) : ImageStudioUiState
}

class AiStudioViewModel(application: Application) : AndroidViewModel(application) {

    val availableVoices = listOf("Kore", "Puck", "Zephyr", "Fenrir", "Aoede", "Charon")

    private val _ttsState = MutableStateFlow<TtsUiState>(TtsUiState.Idle)
    val ttsState: StateFlow<TtsUiState> = _ttsState.asStateFlow()

    private val _imageState = MutableStateFlow<ImageStudioUiState>(ImageStudioUiState.Idle)
    val imageState: StateFlow<ImageStudioUiState> = _imageState.asStateFlow()

    private val _sourceImageForEdit = MutableStateFlow<Bitmap?>(null)
    val sourceImageForEdit: StateFlow<Bitmap?> = _sourceImageForEdit.asStateFlow()

    private var lastPcmBytes: ByteArray? = null
    private var activeAudioTrack: AudioTrack? = null

    private val imageModel by lazy {
        val config = generationConfig {
            responseModalities = listOf(ResponseModality.IMAGE)
        }
        Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            modelName = "gemini-nano-banana-2.1",
            generationConfig = config
        )
    }

    @OptIn(PublicPreviewAPI::class)
    fun speakText(text: String, voiceName: String, styleCue: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) {
            _ttsState.value = TtsUiState.Error("Enter text to convert to speech.")
            return
        }

        stopAudioPlayback()

        viewModelScope.launch {
            _ttsState.value = TtsUiState.Generating
            try {
                val prompt = if (styleCue.isNotBlank()) {
                    "${styleCue.trim()}: $trimmed"
                } else {
                    trimmed
                }

                val ttsConfig = generationConfig {
                    responseModalities = listOf(ResponseModality.AUDIO)
                    speechConfig = SpeechConfig(
                        voice = Voice(voiceName),
                        languageCode = "en-US"
                    )
                }

                val ttsModel = Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
                    modelName = "gemini-3.1-flash-tts-preview",
                    generationConfig = ttsConfig
                )

                val pcmData = withTimeout(60_000L) {
                    val response = ttsModel.generateContent(prompt)
                    val part = response.candidates.firstOrNull()?.content?.parts
                        ?.filterIsInstance<InlineDataPart>()
                        ?.firstOrNull()
                    part?.inlineData
                }

                if (pcmData == null || pcmData.isEmpty()) {
                    _ttsState.value = TtsUiState.Error("No audio data returned by Gemini TTS.")
                    return@launch
                }

                lastPcmBytes = pcmData
                _ttsState.value = TtsUiState.Playing(voiceName, trimmed)
                playRawPcm24kMono(pcmData)
                _ttsState.value = TtsUiState.Ready(voiceName, trimmed, pcmData.size)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "TTS generation timed out", e)
                _ttsState.value = TtsUiState.Error("Speech generation timed out after 60s.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gemini TTS failed", e)
                _ttsState.value = TtsUiState.Error(e.localizedMessage ?: "Gemini TTS failed.")
            }
        }
    }

    fun replayLastAudio(voiceName: String, text: String) {
        val bytes = lastPcmBytes ?: return
        stopAudioPlayback()
        viewModelScope.launch {
            try {
                _ttsState.value = TtsUiState.Playing(voiceName, text)
                playRawPcm24kMono(bytes)
                _ttsState.value = TtsUiState.Ready(voiceName, text, bytes.size)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Audio replay failed", e)
                _ttsState.value = TtsUiState.Error(e.localizedMessage ?: "Audio playback failed.")
            }
        }
    }

    fun stopAudioPlayback() {
        try {
            activeAudioTrack?.let { track ->
                if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                    track.stop()
                }
                track.release()
            }
        } catch (_: Exception) {
        } finally {
            activeAudioTrack = null
        }
    }

    private suspend fun playRawPcm24kMono(pcmBytes: ByteArray) = withContext(Dispatchers.IO) {
        val sampleRate = 24000
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(4096)

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setTransferMode(AudioTrack.MODE_STATIC)
            .setBufferSizeInBytes(pcmBytes.size.coerceAtLeast(minBuf))
            .build()

        activeAudioTrack = track
        try {
            track.write(pcmBytes, 0, pcmBytes.size)
            track.play()
            val durationMs = ((pcmBytes.size / 2.0) / sampleRate * 1000.0).toLong().coerceAtLeast(150L)
            kotlinx.coroutines.delay(durationMs + 120L)
        } finally {
            try {
                if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                    track.stop()
                }
                track.release()
            } catch (_: Exception) {
            }
            if (activeAudioTrack === track) {
                activeAudioTrack = null
            }
        }
    }

    fun loadSourceBitmapFromUri(uri: Uri) {
        viewModelScope.launch {
            val loaded = withContext(Dispatchers.IO) {
                try {
                    getApplication<Application>().contentResolver.openInputStream(uri)?.use { stream ->
                        val original = BitmapFactory.decodeStream(stream) ?: return@use null
                        scaleBitmapForAi(original, maxDimension = 1280)
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to decode picked image", e)
                    null
                }
            }
            if (loaded != null) {
                _sourceImageForEdit.value = loaded
            } else {
                _imageState.value = ImageStudioUiState.Error("Could not read selected image.")
            }
        }
    }

    fun clearSourceImageForEdit() {
        _sourceImageForEdit.value = null
    }

    fun generateOrEditImage(promptText: String) {
        val cleanPrompt = promptText.trim()
        if (cleanPrompt.isEmpty()) {
            _imageState.value = ImageStudioUiState.Error("Enter a prompt to generate or edit an image.")
            return
        }

        val inputBitmap = _sourceImageForEdit.value
        viewModelScope.launch {
            _imageState.value = ImageStudioUiState.Loading
            try {
                val outputBitmap = withTimeout(60_000L) {
                    val response = if (inputBitmap != null) {
                        imageModel.generateContent(
                            content {
                                image(inputBitmap)
                                text(cleanPrompt)
                            }
                        )
                    } else {
                        imageModel.generateContent(cleanPrompt)
                    }
                    response.candidates.firstOrNull()
                        ?.content?.parts?.filterIsInstance<ImagePart>()
                        ?.firstOrNull()?.image
                }

                if (outputBitmap != null) {
                    _imageState.value = ImageStudioUiState.Success(outputBitmap, cleanPrompt)
                } else {
                    _imageState.value = ImageStudioUiState.Error("Model did not return an image.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Image generation timed out", e)
                _imageState.value = ImageStudioUiState.Error("Image generation timed out after 60 seconds.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Image generation failed", e)
                _imageState.value = ImageStudioUiState.Error(
                    e.localizedMessage ?: "Image generation failed."
                )
            }
        }
    }

    suspend fun saveBitmapAsAppBackground(bitmap: Bitmap): String? = withContext(Dispatchers.IO) {
        try {
            val file = File(getApplication<Application>().filesDir, "airkey_custom_bg.png")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
            }
            file.absolutePath
        } catch (e: Exception) {
            Log.e(TAG, "Failed to save custom background", e)
            null
        }
    }

    private fun scaleBitmapForAi(source: Bitmap, maxDimension: Int): Bitmap {
        val w = source.width
        val h = source.height
        if (w <= maxDimension && h <= maxDimension) return source
        val scale = maxDimension.toFloat() / maxOf(w, h).toFloat()
        return Bitmap.createScaledBitmap(
            source,
            (w * scale).toInt().coerceAtLeast(1),
            (h * scale).toInt().coerceAtLeast(1),
            true
        )
    }

    override fun onCleared() {
        stopAudioPlayback()
        super.onCleared()
    }
}
