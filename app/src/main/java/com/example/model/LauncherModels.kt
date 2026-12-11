package com.example.model

import androidx.compose.ui.graphics.ImageBitmap

enum class PaperTone {
    CREAM,
    COTTON,
    KRAFT,
    CHARCOAL
}

enum class PaperPattern {
    RULED,
    DOTTED,
    GRID,
    PLAIN
}

enum class IconStyle {
    INK,
    ORIGINAL,
    TEXT_ONLY
}

data class AppItem(
    val packageName: String,
    val activityName: String,
    val label: String,
    val iconBitmap: ImageBitmap?
) {
    val indexLetter: String
        get() {
            val first = label.trim().firstOrNull()?.uppercaseChar() ?: '#'
            return if (first in 'A'..'Z') first.toString() else "#"
        }
}

data class LauncherPreferences(
    val paperTone: PaperTone = PaperTone.CREAM,
    val paperPattern: PaperPattern = PaperPattern.RULED,
    val iconStyle: IconStyle = IconStyle.INK,
    val use24HourClock: Boolean = true,
    val showGreeting: Boolean = true,
    val showPaperGrain: Boolean = true,
    val pinnedPackages: List<String> = emptyList(),
    val hasInitializedPins: Boolean = false
)

data class BatteryStatus(
    val level: Int = 100,
    val isCharging: Boolean = false
)

data class LauncherUiState(
    val isLoading: Boolean = true,
    val allApps: List<AppItem> = emptyList(),
    val pinnedApps: List<AppItem> = emptyList(),
    val searchQuery: String = "",
    val filteredApps: List<AppItem> = emptyList(),
    val preferences: LauncherPreferences = LauncherPreferences(),
    val batteryStatus: BatteryStatus = BatteryStatus(),
    val isDefaultLauncher: Boolean = false,
    val isDrawerOpen: Boolean = false,
    val isSettingsOpen: Boolean = false,
    val selectedAppForActions: AppItem? = null,
    val errorAppLabel: String? = null
)
