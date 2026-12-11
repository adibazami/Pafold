package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.IconStyle
import com.example.model.LauncherPreferences
import com.example.model.PaperPattern
import com.example.model.PaperTone
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.kertasDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "kertas_launcher_prefs"
)

class LauncherPreferencesRepository(private val context: Context) {

    private object Keys {
        val PAPER_TONE = stringPreferencesKey("paper_tone")
        val PAPER_PATTERN = stringPreferencesKey("paper_pattern")
        val ICON_STYLE = stringPreferencesKey("icon_style")
        val USE_24_HOUR = booleanPreferencesKey("use_24_hour")
        val SHOW_GREETING = booleanPreferencesKey("show_greeting")
        val SHOW_PAPER_GRAIN = booleanPreferencesKey("show_paper_grain")
        val PINNED_PACKAGES = stringPreferencesKey("pinned_packages_ordered")
        val HAS_INITIALIZED_PINS = booleanPreferencesKey("has_initialized_pins")
    }

    val preferencesFlow: Flow<LauncherPreferences> = context.kertasDataStore.data.map { prefs ->
        val tone = prefs[Keys.PAPER_TONE]?.let { runCatching { PaperTone.valueOf(it) }.getOrNull() }
            ?: PaperTone.CREAM
        val pattern = prefs[Keys.PAPER_PATTERN]?.let { runCatching { PaperPattern.valueOf(it) }.getOrNull() }
            ?: PaperPattern.RULED
        val iconStyle = prefs[Keys.ICON_STYLE]?.let { runCatching { IconStyle.valueOf(it) }.getOrNull() }
            ?: IconStyle.INK
        val pinnedRaw = prefs[Keys.PINNED_PACKAGES].orEmpty()
        val pinnedList = if (pinnedRaw.isBlank()) {
            emptyList()
        } else {
            pinnedRaw.split("|").filter { it.isNotBlank() }.distinct()
        }

        LauncherPreferences(
            paperTone = tone,
            paperPattern = pattern,
            iconStyle = iconStyle,
            use24HourClock = prefs[Keys.USE_24_HOUR] ?: true,
            showGreeting = prefs[Keys.SHOW_GREETING] ?: true,
            showPaperGrain = prefs[Keys.SHOW_PAPER_GRAIN] ?: true,
            pinnedPackages = pinnedList,
            hasInitializedPins = prefs[Keys.HAS_INITIALIZED_PINS] ?: false
        )
    }

    suspend fun setPaperTone(tone: PaperTone) {
        context.kertasDataStore.edit { it[Keys.PAPER_TONE] = tone.name }
    }

    suspend fun setPaperPattern(pattern: PaperPattern) {
        context.kertasDataStore.edit { it[Keys.PAPER_PATTERN] = pattern.name }
    }

    suspend fun setIconStyle(style: IconStyle) {
        context.kertasDataStore.edit { it[Keys.ICON_STYLE] = style.name }
    }

    suspend fun setUse24HourClock(enabled: Boolean) {
        context.kertasDataStore.edit { it[Keys.USE_24_HOUR] = enabled }
    }

    suspend fun setShowGreeting(enabled: Boolean) {
        context.kertasDataStore.edit { it[Keys.SHOW_GREETING] = enabled }
    }

    suspend fun setShowPaperGrain(enabled: Boolean) {
        context.kertasDataStore.edit { it[Keys.SHOW_PAPER_GRAIN] = enabled }
    }

    suspend fun setInitialPins(packages: List<String>) {
        context.kertasDataStore.edit { prefs ->
            if (prefs[Keys.HAS_INITIALIZED_PINS] != true) {
                prefs[Keys.PINNED_PACKAGES] = packages.distinct().joinToString("|")
                prefs[Keys.HAS_INITIALIZED_PINS] = true
            }
        }
    }

    suspend fun updatePinnedPackages(packages: List<String>) {
        context.kertasDataStore.edit { prefs ->
            prefs[Keys.PINNED_PACKAGES] = packages.distinct().joinToString("|")
            prefs[Keys.HAS_INITIALIZED_PINS] = true
        }
    }
}
