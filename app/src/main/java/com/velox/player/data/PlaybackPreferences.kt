package com.velox.player.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "velox_playback_prefs")

class PlaybackPreferences(private val context: Context) {

    private val favoritesKey = stringSetPreferencesKey("favorite_video_uris")

    suspend fun savePosition(uriString: String, positionMs: Long) {
        val key = longPreferencesKey("pos_${uriString.hashCode()}")
        context.dataStore.edit { prefs ->
            prefs[key] = positionMs
        }
    }

    suspend fun getPosition(uriString: String): Long {
        val key = longPreferencesKey("pos_${uriString.hashCode()}")
        return context.dataStore.data.map { it[key] ?: 0L }.first()
    }

    val favoriteUrisFlow: Flow<Set<String>> = context.dataStore.data.map { prefs ->
        prefs[favoritesKey] ?: emptySet()
    }

    suspend fun toggleFavorite(uriString: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[favoritesKey]?.toMutableSet() ?: mutableSetOf()
            if (current.contains(uriString)) current.remove(uriString) else current.add(uriString)
            prefs[favoritesKey] = current
        }
    }
}
