package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.util.Log
import com.example.model.MechanicalSoundProfile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

private const val TAG = "MechanicalSoundEngine"
private const val SAMPLE_RATE = 44100

/**
 * Pipeline 1: Strictly decoupled low-latency mechanical switch sound engine.
 * Synthesizes realistic PCM WAV switch transients into cache files on IO and
 * preloads them into an Android SoundPool so playback calls on touch/key events
 * return immediately in O(1) without touching network or UI threads.
 */
class MechanicalSoundEngine(private val context: Context) {

    private val engineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(16)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    @Volatile
    private var activeProfile: MechanicalSoundProfile = MechanicalSoundProfile.TACTILE_BROWN

    @Volatile
    private var volume: Float = 0.75f

    @Volatile
    private var keyUpEnabled: Boolean = true

    @Volatile
    private var initialized: Boolean = false

    private val downSoundIds = mutableMapOf<MechanicalSoundProfile, Int>()
    private val upSoundIds = mutableMapOf<MechanicalSoundProfile, Int>()
    private var clickDownId: Int = 0
    private var clickUpId: Int = 0
    private var modeSwitchId: Int = 0

    init {
        engineScope.launch {
            preloadSynthesizedSounds()
        }
    }

    fun configure(
        profile: MechanicalSoundProfile,
        volume: Float,
        keyUpEnabled: Boolean
    ) {
        this.activeProfile = profile
        this.volume = volume.coerceIn(0f, 1f)
        this.keyUpEnabled = keyUpEnabled
    }

    fun playKeyDown() {
        val profile = activeProfile
        if (!initialized || profile == MechanicalSoundProfile.SILENT_OFF || volume <= 0.01f) return
        val id = downSoundIds[profile] ?: return
        val pitch = 0.96f + Random.nextFloat() * 0.08f
        soundPool.play(id, volume, volume, 1, 0, pitch)
    }

    fun playKeyUp() {
        val profile = activeProfile
        if (!initialized || !keyUpEnabled || profile == MechanicalSoundProfile.SILENT_OFF || volume <= 0.01f) return
        val id = upSoundIds[profile] ?: return
        val vol = (volume * 0.65f).coerceIn(0f, 1f)
        val pitch = 0.97f + Random.nextFloat() * 0.06f
        soundPool.play(id, vol, vol, 0, 0, pitch)
    }

    fun playMouseClickDown() {
        if (!initialized || activeProfile == MechanicalSoundProfile.SILENT_OFF || volume <= 0.01f) return
        if (clickDownId != 0) {
            soundPool.play(clickDownId, volume, volume, 2, 0, 1.0f)
        }
    }

    fun playMouseClickUp() {
        if (!initialized || !keyUpEnabled || activeProfile == MechanicalSoundProfile.SILENT_OFF || volume <= 0.01f) return
        if (clickUpId != 0) {
            val vol = (volume * 0.6f).coerceIn(0f, 1f)
            soundPool.play(clickUpId, vol, vol, 1, 0, 1.0f)
        }
    }

    fun playModeSwitch() {
        if (!initialized || activeProfile == MechanicalSoundProfile.SILENT_OFF || volume <= 0.01f) return
        if (modeSwitchId != 0) {
            val vol = (volume * 0.8f).coerceIn(0f, 1f)
            soundPool.play(modeSwitchId, vol, vol, 2, 0, 1.0f)
        }
    }

    private fun preloadSynthesizedSounds() {
        try {
            val dir = File(context.cacheDir, "airkey_sfx").apply { mkdirs() }

            // Clicky Blue: crisp double-impulse click jacket + resonant housing snap
            downSoundIds[MechanicalSoundProfile.CLICKY_BLUE] = loadPcmWav(
                File(dir, "blue_down.wav"),
                synthesizeSwitch(
                    durationMs = 34,
                    primaryFreq = 2650.0,
                    bodyFreq = 640.0,
                    decay = 95.0,
                    hasClickJacket = true,
                    noiseAmount = 0.35
                )
            )
            upSoundIds[MechanicalSoundProfile.CLICKY_BLUE] = loadPcmWav(
                File(dir, "blue_up.wav"),
                synthesizeSwitch(
                    durationMs = 24,
                    primaryFreq = 3200.0,
                    bodyFreq = 820.0,
                    decay = 130.0,
                    hasClickJacket = false,
                    noiseAmount = 0.25
                )
            )

            // Tactile Brown: warm tactile bump + crisp PBT bottom-out
            downSoundIds[MechanicalSoundProfile.TACTILE_BROWN] = loadPcmWav(
                File(dir, "brown_down.wav"),
                synthesizeSwitch(
                    durationMs = 36,
                    primaryFreq = 1280.0,
                    bodyFreq = 360.0,
                    decay = 85.0,
                    hasClickJacket = false,
                    noiseAmount = 0.22
                )
            )
            upSoundIds[MechanicalSoundProfile.TACTILE_BROWN] = loadPcmWav(
                File(dir, "brown_up.wav"),
                synthesizeSwitch(
                    durationMs = 24,
                    primaryFreq = 1650.0,
                    bodyFreq = 490.0,
                    decay = 120.0,
                    hasClickJacket = false,
                    noiseAmount = 0.16
                )
            )

            // Thocky Linear: deep resonant lubed PBT bottom-out thock
            downSoundIds[MechanicalSoundProfile.THOCKY_LINEAR] = loadPcmWav(
                File(dir, "thock_down.wav"),
                synthesizeSwitch(
                    durationMs = 45,
                    primaryFreq = 420.0,
                    bodyFreq = 185.0,
                    decay = 68.0,
                    hasClickJacket = false,
                    noiseAmount = 0.14
                )
            )
            upSoundIds[MechanicalSoundProfile.THOCKY_LINEAR] = loadPcmWav(
                File(dir, "thock_up.wav"),
                synthesizeSwitch(
                    durationMs = 30,
                    primaryFreq = 620.0,
                    bodyFreq = 260.0,
                    decay = 95.0,
                    hasClickJacket = false,
                    noiseAmount = 0.10
                )
            )

            // Mouse micro-switch down & up
            clickDownId = loadPcmWav(
                File(dir, "mouse_down.wav"),
                synthesizeSwitch(
                    durationMs = 22,
                    primaryFreq = 2400.0,
                    bodyFreq = 720.0,
                    decay = 140.0,
                    hasClickJacket = false,
                    noiseAmount = 0.28
                )
            )
            clickUpId = loadPcmWav(
                File(dir, "mouse_up.wav"),
                synthesizeSwitch(
                    durationMs = 18,
                    primaryFreq = 2900.0,
                    bodyFreq = 860.0,
                    decay = 175.0,
                    hasClickJacket = false,
                    noiseAmount = 0.20
                )
            )

            // Mode switch chime
            modeSwitchId = loadPcmWav(
                File(dir, "mode_switch.wav"),
                synthesizeModeChime()
            )

            initialized = true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize mechanical sound assets", e)
        }
    }

    private fun loadPcmWav(file: File, pcm16: ShortArray): Int {
        writeWavFile(file, pcm16)
        return soundPool.load(file.absolutePath, 1)
    }

    private fun synthesizeSwitch(
        durationMs: Int,
        primaryFreq: Double,
        bodyFreq: Double,
        decay: Double,
        hasClickJacket: Boolean,
        noiseAmount: Double
    ): ShortArray {
        val totalSamples = (SAMPLE_RATE * durationMs) / 1000
        val out = ShortArray(totalSamples)
        val rng = java.util.Random(primaryFreq.toLong() * 31L)

        for (i in 0 until totalSamples) {
            val t = i.toDouble() / SAMPLE_RATE
            val env = exp(-t * decay)
            val transient = sin(2.0 * PI * primaryFreq * t) * exp(-t * decay * 1.8)
            val body = sin(2.0 * PI * bodyFreq * t) * env
            val noise = (rng.nextDouble() * 2.0 - 1.0) * exp(-t * decay * 2.2) * noiseAmount

            var sample = transient * 0.52 + body * 0.45 + noise
            if (hasClickJacket && t in 0.004..0.012) {
                val t2 = t - 0.004
                sample += sin(2.0 * PI * (primaryFreq * 1.28) * t2) * exp(-t2 * 240.0) * 0.55
            }

            val clamped = (sample * 24000.0).coerceIn(-32767.0, 32767.0)
            out[i] = clamped.toInt().toShort()
        }
        return out
    }

    private fun synthesizeModeChime(): ShortArray {
        val durationMs = 75
        val totalSamples = (SAMPLE_RATE * durationMs) / 1000
        val out = ShortArray(totalSamples)
        for (i in 0 until totalSamples) {
            val t = i.toDouble() / SAMPLE_RATE
            val f = if (t < 0.032) 784.0 else 1046.5
            val env = exp(-t * 42.0)
            val wave = sin(2.0 * PI * f * t) * env * 0.48
            out[i] = (wave * 24000.0).coerceIn(-32767.0, 32767.0).toInt().toShort()
        }
        return out
    }

    private fun writeWavFile(file: File, samples: ShortArray) {
        val dataByteLen = samples.size * 2
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray())
            putInt(36 + dataByteLen)
            put("WAVE".toByteArray())
            put("fmt ".toByteArray())
            putInt(16) // PCM chunk size
            putShort(1.toShort()) // PCM format
            putShort(1.toShort()) // Mono
            putInt(SAMPLE_RATE)
            putInt(SAMPLE_RATE * 2)
            putShort(2.toShort()) // Block align
            putShort(16.toShort()) // Bits per sample
            put("data".toByteArray())
            putInt(dataByteLen)
        }

        val pcmBuffer = ByteArrayOutputStream(44 + dataByteLen)
        pcmBuffer.write(header.array())
        val sampleBytes = ByteBuffer.allocate(dataByteLen).order(ByteOrder.LITTLE_ENDIAN)
        samples.forEach { sampleBytes.putShort(it) }
        pcmBuffer.write(sampleBytes.array())

        FileOutputStream(file).use { it.write(pcmBuffer.toByteArray()) }
    }

    fun release() {
        engineScope.cancel()
        soundPool.release()
    }
}
