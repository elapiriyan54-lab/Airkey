package com.example.data

import android.content.Context
import android.content.SharedPreferences
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.preferencesDataStoreFile
import com.example.model.AirKeySettings
import com.example.model.ConnectionMode
import com.example.model.KeyboardLanguage
import com.example.model.MechanicalSoundProfile
import com.example.model.ShortcutProfile
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.ConcurrentHashMap

private val dataStoreCache = ConcurrentHashMap<String, DataStore<Preferences>>()

private fun resolveDataStore(context: Context): DataStore<Preferences> {
    val appCtx = context.applicationContext
    val dirKey = runCatching { appCtx.filesDir.canonicalPath }.getOrElse { appCtx.filesDir.absolutePath }
    return dataStoreCache.getOrPut(dirKey) {
        PreferenceDataStoreFactory.create(
            produceFile = { appCtx.preferencesDataStoreFile("airkey_settings") }
        )
    }
}

class SettingsStore(private val context: Context) {

    private val dataStore: DataStore<Preferences>
        get() = resolveDataStore(context)

    private val syncPrefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("airkey_sync_prefs", Context.MODE_PRIVATE)

    private object Keys {
        val CONNECTION_MODE = stringPreferencesKey("connection_mode")
        val PREFERRED_HOSTNAME = stringPreferencesKey("preferred_hostname")
        val IP_ADDRESS = stringPreferencesKey("ip_address")
        val PORT = intPreferencesKey("port")
        val SENSITIVITY = floatPreferencesKey("sensitivity")
        val SNIPER_MODE_ENABLED = booleanPreferencesKey("sniper_mode_enabled")
        val SCROLL_SPEED = floatPreferencesKey("scroll_speed")
        val GLOW_INTENSITY = floatPreferencesKey("glow_intensity")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val SOUND_PROFILE = stringPreferencesKey("sound_profile")
        val SOUND_VOLUME = floatPreferencesKey("sound_volume")
        val KEY_UP_SOUND = booleanPreferencesKey("key_up_sound")
        val THEME_ID = stringPreferencesKey("theme_id")
        val KEYBOARD_LANGUAGE = stringPreferencesKey("keyboard_language")
        val SHORTCUT_ORDER = stringPreferencesKey("shortcut_order")
        val ACTIVE_SHORTCUT_PROFILE = stringPreferencesKey("active_shortcut_profile")
        val PROFILE_SHORTCUT_ORDERS = stringPreferencesKey("profile_shortcut_orders")
        val CUSTOM_BG_PATH = stringPreferencesKey("custom_bg_path")
        val FOUNDER_PHOTO_PATH = stringPreferencesKey("founder_photo_path")
    }

    /**
     * Reads all saved preferences synchronously before the first Compose frame renders,
     * eliminating startup theme flashes or DataStore async race resets on app restart.
     */
    fun readInitialSettingsSync(): AirKeySettings {
        val orderRaw = syncPrefs.getString("shortcut_order", "").orEmpty()
        val parsedOrder = if (orderRaw.isBlank()) {
            emptyList()
        } else {
            orderRaw.split(",").filter { it.isNotBlank() }
        }
        val modeName = syncPrefs.getString("connection_mode", ConnectionMode.WIFI_5GHZ.name)
            ?: ConnectionMode.WIFI_5GHZ.name
        val mode = ConnectionMode.entries.firstOrNull { it.name == modeName } ?: ConnectionMode.WIFI_5GHZ

        val soundId = syncPrefs.getString("sound_profile", MechanicalSoundProfile.TACTILE_BROWN.id)
            ?: MechanicalSoundProfile.TACTILE_BROWN.id
        val soundProfile = MechanicalSoundProfile.entries.firstOrNull { it.id == soundId }
            ?: MechanicalSoundProfile.TACTILE_BROWN

        val langName = syncPrefs.getString("keyboard_language", KeyboardLanguage.ENGLISH.name)
            ?: KeyboardLanguage.ENGLISH.name
        val keyboardLanguage = KeyboardLanguage.entries.firstOrNull { it.name == langName }
            ?: KeyboardLanguage.ENGLISH

        val activeProfileId = ShortcutProfile.byId(
            syncPrefs.getString("active_shortcut_profile", ShortcutProfile.GENERAL_WINDOWS.id)
                ?: ShortcutProfile.GENERAL_WINDOWS.id
        ).id
        val profileOrders = decodeProfileOrders(
            syncPrefs.getString("profile_shortcut_orders", null)
        )

        return AirKeySettings(
            connectionMode = mode,
            preferredHostname = syncPrefs.getString("preferred_hostname", "") ?: "",
            ipAddress = syncPrefs.getString("ip_address", "192.168.43.1") ?: "192.168.43.1",
            port = syncPrefs.getInt("port", 8765).coerceIn(1, 65535),
            sensitivity = syncPrefs.getFloat("sensitivity", 1.6f).coerceIn(0.5f, 4.0f),
            sniperModeEnabled = syncPrefs.getBoolean("sniper_mode_enabled", false),
            scrollSpeed = syncPrefs.getFloat("scroll_speed", 1.2f).coerceIn(0.5f, 4.0f),
            glowIntensity = syncPrefs.getFloat("glow_intensity", 1.0f).coerceIn(0.2f, 1.5f),
            hapticsEnabled = syncPrefs.getBoolean("haptics_enabled", true),
            soundProfile = soundProfile,
            soundVolume = syncPrefs.getFloat("sound_volume", 0.75f).coerceIn(0f, 1f),
            keyUpSoundEnabled = syncPrefs.getBoolean("key_up_sound", true),
            themeId = syncPrefs.getString("theme_id", "midnight_gold") ?: "midnight_gold",
            keyboardLanguage = keyboardLanguage,
            shortcutOrder = parsedOrder,
            activeShortcutProfileId = activeProfileId,
            profileShortcutOrders = profileOrders,
            customBackgroundPath = syncPrefs.getString("custom_bg_path", "") ?: "",
            founderPhotoPath = syncPrefs.getString("founder_photo_path", "") ?: ""
        )
    }

    val settingsFlow: Flow<AirKeySettings> = dataStore.data.map { prefs ->
        val fallback = readInitialSettingsSync()

        val orderRaw = prefs[Keys.SHORTCUT_ORDER]
        val parsedOrder = when {
            orderRaw == null -> fallback.shortcutOrder
            orderRaw.isBlank() -> emptyList()
            else -> orderRaw.split(",").filter { it.isNotBlank() }
        }
        val modeName = prefs[Keys.CONNECTION_MODE] ?: fallback.connectionMode.name
        val mode = ConnectionMode.entries.firstOrNull { it.name == modeName } ?: fallback.connectionMode

        val soundId = prefs[Keys.SOUND_PROFILE] ?: fallback.soundProfile.id
        val soundProfile = MechanicalSoundProfile.entries.firstOrNull { it.id == soundId }
            ?: fallback.soundProfile

        val langName = prefs[Keys.KEYBOARD_LANGUAGE] ?: fallback.keyboardLanguage.name
        val keyboardLanguage = KeyboardLanguage.entries.firstOrNull { it.name == langName }
            ?: fallback.keyboardLanguage

        // Sync-prefs takes priority if committed atomically before DataStore catches up
        val resolvedThemeId = syncPrefs.getString("theme_id", null)
            ?: prefs[Keys.THEME_ID]
            ?: fallback.themeId

        val resolvedProfileId = ShortcutProfile.byId(
            syncPrefs.getString("active_shortcut_profile", null)
                ?: prefs[Keys.ACTIVE_SHORTCUT_PROFILE]
                ?: fallback.activeShortcutProfileId
        ).id

        val resolvedProfileOrdersRaw = syncPrefs.getString("profile_shortcut_orders", null)
            ?: prefs[Keys.PROFILE_SHORTCUT_ORDERS]
        val resolvedProfileOrders = decodeProfileOrders(resolvedProfileOrdersRaw)
            .ifEmpty { fallback.profileShortcutOrders }

        AirKeySettings(
            connectionMode = mode,
            preferredHostname = prefs[Keys.PREFERRED_HOSTNAME] ?: fallback.preferredHostname,
            ipAddress = prefs[Keys.IP_ADDRESS] ?: fallback.ipAddress,
            port = (prefs[Keys.PORT] ?: fallback.port).coerceIn(1, 65535),
            sensitivity = (prefs[Keys.SENSITIVITY] ?: fallback.sensitivity).coerceIn(0.5f, 4.0f),
            sniperModeEnabled = prefs[Keys.SNIPER_MODE_ENABLED] ?: fallback.sniperModeEnabled,
            scrollSpeed = (prefs[Keys.SCROLL_SPEED] ?: fallback.scrollSpeed).coerceIn(0.5f, 4.0f),
            glowIntensity = (prefs[Keys.GLOW_INTENSITY] ?: fallback.glowIntensity).coerceIn(0.2f, 1.5f),
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: fallback.hapticsEnabled,
            soundProfile = soundProfile,
            soundVolume = (prefs[Keys.SOUND_VOLUME] ?: fallback.soundVolume).coerceIn(0f, 1f),
            keyUpSoundEnabled = prefs[Keys.KEY_UP_SOUND] ?: fallback.keyUpSoundEnabled,
            themeId = resolvedThemeId,
            keyboardLanguage = keyboardLanguage,
            shortcutOrder = parsedOrder,
            activeShortcutProfileId = resolvedProfileId,
            profileShortcutOrders = resolvedProfileOrders,
            customBackgroundPath = prefs[Keys.CUSTOM_BG_PATH] ?: fallback.customBackgroundPath,
            founderPhotoPath = syncPrefs.getString("founder_photo_path", null)
                ?: prefs[Keys.FOUNDER_PHOTO_PATH]
                ?: fallback.founderPhotoPath
        )
    }

    fun commitThemeSync(themeId: String) {
        syncPrefs.edit().putString("theme_id", themeId).commit()
    }

    suspend fun updateConnectionMode(mode: ConnectionMode) {
        syncPrefs.edit().putString("connection_mode", mode.name).commit()
        withContext(NonCancellable) {
            dataStore.edit { prefs ->
                prefs[Keys.CONNECTION_MODE] = mode.name
            }
        }
    }

    suspend fun updateConnection(ip: String, port: Int, hostname: String? = null) {
        val cleanIp = ip.trim()
        val safePort = port.coerceIn(1, 65535)
        syncPrefs.edit().apply {
            putString("ip_address", cleanIp)
            putInt("port", safePort)
            if (hostname != null) putString("preferred_hostname", hostname.trim())
        }.commit()

        withContext(NonCancellable) {
            dataStore.edit { prefs ->
                prefs[Keys.IP_ADDRESS] = cleanIp
                prefs[Keys.PORT] = safePort
                if (hostname != null) {
                    prefs[Keys.PREFERRED_HOSTNAME] = hostname.trim()
                }
            }
        }
    }

    suspend fun updateSensitivity(value: Float) {
        val clamped = value.coerceIn(0.5f, 4.0f)
        syncPrefs.edit().putFloat("sensitivity", clamped).apply()
        withContext(NonCancellable) {
            dataStore.edit { prefs -> prefs[Keys.SENSITIVITY] = clamped }
        }
    }

    suspend fun updateSniperMode(enabled: Boolean) {
        syncPrefs.edit().putBoolean("sniper_mode_enabled", enabled).commit()
        withContext(NonCancellable) {
            dataStore.edit { prefs -> prefs[Keys.SNIPER_MODE_ENABLED] = enabled }
        }
    }

    suspend fun updateScrollSpeed(value: Float) {
        val clamped = value.coerceIn(0.5f, 4.0f)
        syncPrefs.edit().putFloat("scroll_speed", clamped).apply()
        withContext(NonCancellable) {
            dataStore.edit { prefs -> prefs[Keys.SCROLL_SPEED] = clamped }
        }
    }

    suspend fun updateGlowIntensity(value: Float) {
        val clamped = value.coerceIn(0.2f, 1.5f)
        syncPrefs.edit().putFloat("glow_intensity", clamped).apply()
        withContext(NonCancellable) {
            dataStore.edit { prefs -> prefs[Keys.GLOW_INTENSITY] = clamped }
        }
    }

    suspend fun updateHaptics(enabled: Boolean) {
        syncPrefs.edit().putBoolean("haptics_enabled", enabled).commit()
        withContext(NonCancellable) {
            dataStore.edit { prefs -> prefs[Keys.HAPTICS_ENABLED] = enabled }
        }
    }

    suspend fun updateSoundProfile(profile: MechanicalSoundProfile) {
        syncPrefs.edit().putString("sound_profile", profile.id).commit()
        withContext(NonCancellable) {
            dataStore.edit { prefs -> prefs[Keys.SOUND_PROFILE] = profile.id }
        }
    }

    suspend fun updateSoundVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        syncPrefs.edit().putFloat("sound_volume", clamped).apply()
        withContext(NonCancellable) {
            dataStore.edit { prefs -> prefs[Keys.SOUND_VOLUME] = clamped }
        }
    }

    suspend fun updateKeyUpSound(enabled: Boolean) {
        syncPrefs.edit().putBoolean("key_up_sound", enabled).commit()
        withContext(NonCancellable) {
            dataStore.edit { prefs -> prefs[Keys.KEY_UP_SOUND] = enabled }
        }
    }

    suspend fun updateTheme(themeId: String) {
        commitThemeSync(themeId)
        withContext(NonCancellable) {
            dataStore.edit { prefs -> prefs[Keys.THEME_ID] = themeId }
        }
    }

    suspend fun updateKeyboardLanguage(language: KeyboardLanguage) {
        syncPrefs.edit().putString("keyboard_language", language.name).commit()
        withContext(NonCancellable) {
            dataStore.edit { prefs -> prefs[Keys.KEYBOARD_LANGUAGE] = language.name }
        }
    }

    suspend fun updateShortcutOrder(orderIds: List<String>) {
        val joined = orderIds.joinToString(",")
        syncPrefs.edit().putString("shortcut_order", joined).commit()
        withContext(NonCancellable) {
            dataStore.edit { prefs -> prefs[Keys.SHORTCUT_ORDER] = joined }
        }
    }

    suspend fun updateActiveShortcutProfile(profile: ShortcutProfile) {
        syncPrefs.edit().putString("active_shortcut_profile", profile.id).commit()
        withContext(NonCancellable) {
            dataStore.edit { prefs -> prefs[Keys.ACTIVE_SHORTCUT_PROFILE] = profile.id }
        }
    }

    suspend fun updateProfileShortcutOrders(ordersByProfile: Map<String, List<String>>) {
        val encoded = encodeProfileOrders(ordersByProfile)
        syncPrefs.edit().putString("profile_shortcut_orders", encoded).commit()
        withContext(NonCancellable) {
            dataStore.edit { prefs -> prefs[Keys.PROFILE_SHORTCUT_ORDERS] = encoded }
        }
    }

    suspend fun updateCustomBackgroundPath(path: String) {
        syncPrefs.edit().putString("custom_bg_path", path).commit()
        withContext(NonCancellable) {
            dataStore.edit { prefs -> prefs[Keys.CUSTOM_BG_PATH] = path }
        }
    }

    suspend fun updateFounderPhotoPath(path: String) {
        syncPrefs.edit().putString("founder_photo_path", path).commit()
        withContext(NonCancellable) {
            dataStore.edit { prefs -> prefs[Keys.FOUNDER_PHOTO_PATH] = path }
        }
    }

    private fun encodeProfileOrders(orders: Map<String, List<String>>): String {
        val root = JSONObject()
        orders.forEach { (profileId, list) ->
            val arr = JSONArray()
            list.forEach { arr.put(it) }
            root.put(profileId, arr)
        }
        return root.toString()
    }

    private fun decodeProfileOrders(raw: String?): Map<String, List<String>> {
        if (raw.isNullOrBlank()) return emptyMap()
        return try {
            val root = JSONObject(raw)
            val result = LinkedHashMap<String, List<String>>()
            val keys = root.keys()
            while (keys.hasNext()) {
                val profileId = keys.next()
                val arr = root.optJSONArray(profileId) ?: continue
                val ids = mutableListOf<String>()
                for (i in 0 until arr.length()) {
                    val id = arr.optString(i)
                    if (id.isNotBlank()) ids.add(id)
                }
                if (ids.isNotEmpty()) {
                    result[profileId] = ids
                }
            }
            result
        } catch (_: Exception) {
            emptyMap()
        }
    }
}
