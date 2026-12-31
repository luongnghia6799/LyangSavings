package com.lyang.savings.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

@Singleton
class PreferenceManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val themeKey = stringPreferencesKey("theme_mode")
    private val fontKey = stringPreferencesKey("font_family")
    private val onboardingKey = booleanPreferencesKey("onboarding_completed")
    private val useBiometricsKey = booleanPreferencesKey("use_biometrics")

    val themeMode: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[themeKey] ?: "SYSTEM"
    }

    val fontFamily: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[fontKey] ?: "SPACE_GROTESK"
    }

    val onboardingCompleted: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[onboardingKey] ?: false
    }

    val useBiometrics: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[useBiometricsKey] ?: false
    }

    suspend fun setThemeMode(mode: String) {
        context.dataStore.edit { preferences ->
            preferences[themeKey] = mode
        }
    }

    suspend fun setFontFamily(font: String) {
        context.dataStore.edit { preferences ->
            preferences[fontKey] = font
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[onboardingKey] = completed
        }
    }

    suspend fun setUseBiometrics(use: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[useBiometricsKey] = use
        }
    }
}
