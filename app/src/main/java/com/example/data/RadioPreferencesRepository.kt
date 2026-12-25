package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.radioDataStore: DataStore<Preferences> by preferencesDataStore(name = "benji_radio_prefs")

class RadioPreferencesRepository(private val context: Context) {

    private object Keys {
        val STREAM_URL = stringPreferencesKey("stream_url")
        val METADATA_URL = stringPreferencesKey("metadata_url")
        val POLL_INTERVAL = intPreferencesKey("poll_interval_seconds")
        val WHATSAPP_NUMBER = stringPreferencesKey("whatsapp_number")
        val VOLUME = floatPreferencesKey("volume")
        val IS_MUTED = booleanPreferencesKey("is_muted")
    }

    val settingsFlow: Flow<RadioSettings> = context.radioDataStore.data.map { prefs ->
        val savedStreamUrl = prefs[Keys.STREAM_URL]?.trim().orEmpty()
        RadioSettings(
            streamUrl = savedStreamUrl.ifEmpty { RadioConfig.DEFAULT_STREAM_URL },
            metadataUrl = prefs[Keys.METADATA_URL] ?: RadioConfig.DEFAULT_METADATA_URL,
            pollIntervalSeconds = (prefs[Keys.POLL_INTERVAL] ?: RadioConfig.DEFAULT_POLL_INTERVAL_SECONDS)
                .coerceIn(5, 60),
            whatsappNumber = prefs[Keys.WHATSAPP_NUMBER] ?: RadioConfig.DEFAULT_WHATSAPP_NUMBER,
            volume = (prefs[Keys.VOLUME] ?: 0.85f).coerceIn(0f, 1f),
            isMuted = prefs[Keys.IS_MUTED] ?: false,
        )
    }

    suspend fun saveSignalSettings(
        streamUrl: String,
        metadataUrl: String,
        pollIntervalSeconds: Int,
        whatsappNumber: String,
    ) {
        context.radioDataStore.edit { prefs ->
            prefs[Keys.STREAM_URL] = streamUrl.trim().ifEmpty { RadioConfig.DEFAULT_STREAM_URL }
            prefs[Keys.METADATA_URL] = metadataUrl.trim()
            prefs[Keys.POLL_INTERVAL] = pollIntervalSeconds.coerceIn(5, 60)
            prefs[Keys.WHATSAPP_NUMBER] = whatsappNumber.trim().filter { it.isDigit() }
        }
    }

    suspend fun saveVolumeState(volume: Float, isMuted: Boolean) {
        context.radioDataStore.edit { prefs ->
            prefs[Keys.VOLUME] = volume.coerceIn(0f, 1f)
            prefs[Keys.IS_MUTED] = isMuted
        }
    }
}
