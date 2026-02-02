package com.example.tiendaderopa.utils

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "session")

class SessionManager(private val context: Context) {
    
    companion object {
        private val RUT_KEY = stringPreferencesKey("user_rut")
    }
    
    val userRut: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[RUT_KEY]
    }
    
    suspend fun saveUserRut(rut: String) {
        context.dataStore.edit { preferences ->
            preferences[RUT_KEY] = rut
        }
    }
    
    suspend fun clearUserRut() {
        context.dataStore.edit { preferences ->
            preferences.remove(RUT_KEY)
        }
    }
    
    suspend fun clearSession() {
        context.dataStore.edit { preferences ->
            preferences.clear()
        }
    }
}
