package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.AppLanguage
import com.example.domain.AppThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sweetyDataStore: DataStore<Preferences> by preferencesDataStore(name = "sweety_prefs")

data class LocalPreferences(
    val themeMode: AppThemeMode = AppThemeMode.NATURAL_GREEN,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val followSeasonalTheme: Boolean = false,
    val onboardingCompleted: Boolean = false,
    val selectedPincode: String = "623501",
    val selectedAreaLabel: String = "Ramanathapuram",
    val recentSearches: List<String> = emptyList()
)

class PreferencesStore(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LANGUAGE = stringPreferencesKey("language")
        val FOLLOW_SEASONAL = booleanPreferencesKey("follow_seasonal_theme")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val SELECTED_PINCODE = stringPreferencesKey("selected_pincode")
        val SELECTED_AREA = stringPreferencesKey("selected_area")
        val RECENT_SEARCHES = stringPreferencesKey("recent_searches")
    }

    val preferencesFlow: Flow<LocalPreferences> = context.sweetyDataStore.data.map { prefs ->
        val searchesRaw = prefs[Keys.RECENT_SEARCHES].orEmpty()
        val searches = if (searchesRaw.isBlank()) {
            emptyList()
        } else {
            searchesRaw.split("|").map { it.trim() }.filter { it.isNotEmpty() }.take(8)
        }
        LocalPreferences(
            themeMode = AppThemeMode.fromWire(prefs[Keys.THEME_MODE]),
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE]),
            followSeasonalTheme = prefs[Keys.FOLLOW_SEASONAL] ?: false,
            onboardingCompleted = prefs[Keys.ONBOARDING_DONE] ?: false,
            selectedPincode = prefs[Keys.SELECTED_PINCODE] ?: "623501",
            selectedAreaLabel = prefs[Keys.SELECTED_AREA] ?: "Ramanathapuram",
            recentSearches = searches
        )
    }

    suspend fun setThemeMode(themeMode: AppThemeMode) {
        context.sweetyDataStore.edit { it[Keys.THEME_MODE] = themeMode.wireName }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.sweetyDataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setFollowSeasonalTheme(enabled: Boolean) {
        context.sweetyDataStore.edit { it[Keys.FOLLOW_SEASONAL] = enabled }
    }

    suspend fun markOnboardingCompleted() {
        context.sweetyDataStore.edit { it[Keys.ONBOARDING_DONE] = true }
    }

    suspend fun setDeliveryArea(pincode: String, areaLabel: String) {
        context.sweetyDataStore.edit {
            it[Keys.SELECTED_PINCODE] = pincode
            it[Keys.SELECTED_AREA] = areaLabel
        }
    }

    suspend fun addRecentSearch(query: String) {
        val clean = query.trim().replace("|", "")
        if (clean.length < 2) return
        context.sweetyDataStore.edit { prefs ->
            val current = prefs[Keys.RECENT_SEARCHES].orEmpty()
                .split("|")
                .map { it.trim() }
                .filter { it.isNotEmpty() && !it.equals(clean, ignoreCase = true) }
            val updated = (listOf(clean) + current).take(8)
            prefs[Keys.RECENT_SEARCHES] = updated.joinToString("|")
        }
    }

    suspend fun clearRecentSearches() {
        context.sweetyDataStore.edit { it.remove(Keys.RECENT_SEARCHES) }
    }
}
