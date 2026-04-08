package com.example.lab5mobile.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "flight_search_settings")

class PreferencesDataStore(private val context: Context) {
    companion object {
        private val LAST_SEARCH_QUERY_KEY = stringPreferencesKey("last_search_query")
    }

    val lastSearchQuery: Flow<String?> = context.dataStore.data
        .map { preferences ->
            preferences[LAST_SEARCH_QUERY_KEY]
        }
}