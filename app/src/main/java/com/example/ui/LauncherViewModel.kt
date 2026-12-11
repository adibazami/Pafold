package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.InstalledAppsRepository
import com.example.data.LauncherPreferencesRepository
import com.example.model.AppItem
import com.example.model.BatteryStatus
import com.example.model.IconStyle
import com.example.model.LauncherPreferences
import com.example.model.LauncherUiState
import com.example.model.PaperPattern
import com.example.model.PaperTone
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val appsRepository = InstalledAppsRepository(application)
    private val prefsRepository = LauncherPreferencesRepository(application)

    private val allAppsFlow = MutableStateFlow<List<AppItem>>(emptyList())
    private val isLoadingFlow = MutableStateFlow(true)
    private val searchQueryFlow = MutableStateFlow("")
    private val batteryFlow = MutableStateFlow(appsRepository.readBatteryStatus())
    private val isDefaultLauncherFlow = MutableStateFlow(appsRepository.isDefaultHomeLauncher())
    private val isDrawerOpenFlow = MutableStateFlow(false)
    private val isSettingsOpenFlow = MutableStateFlow(false)
    private val selectedAppFlow = MutableStateFlow<AppItem?>(null)
    private val errorAppLabelFlow = MutableStateFlow<String?>(null)

    private val overlayFlow = combine(
        isDrawerOpenFlow,
        isSettingsOpenFlow,
        selectedAppFlow,
        errorAppLabelFlow
    ) { drawerOpen, settingsOpen, selectedApp, errorLabel ->
        OverlayState(drawerOpen, settingsOpen, selectedApp, errorLabel)
    }

    private val systemFlow = combine(
        batteryFlow,
        isDefaultLauncherFlow,
        isLoadingFlow,
        searchQueryFlow
    ) { battery, isDefault, isLoading, query ->
        SystemState(battery, isDefault, isLoading, query)
    }

    val uiState: StateFlow<LauncherUiState> = combine(
        allAppsFlow,
        prefsRepository.preferencesFlow,
        systemFlow,
        overlayFlow
    ) { allApps, prefs, system, overlay ->
        val appByPkg = allApps.associateBy { it.packageName }
        val pinnedApps = prefs.pinnedPackages.mapNotNull { appByPkg[it] }
        val query = system.searchQuery.trim()
        val filtered = if (query.isEmpty()) {
            allApps
        } else {
            allApps.filter { app ->
                app.label.contains(query, ignoreCase = true) ||
                    app.packageName.contains(query, ignoreCase = true)
            }
        }

        LauncherUiState(
            isLoading = system.isLoading,
            allApps = allApps,
            pinnedApps = pinnedApps,
            searchQuery = system.searchQuery,
            filteredApps = filtered,
            preferences = prefs,
            batteryStatus = system.battery,
            isDefaultLauncher = system.isDefaultLauncher,
            isDrawerOpen = overlay.isDrawerOpen,
            isSettingsOpen = overlay.isSettingsOpen,
            selectedAppForActions = overlay.selectedApp,
            errorAppLabel = overlay.errorAppLabel
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LauncherUiState()
    )

    init {
        refreshInstalledApps()
    }

    fun refreshInstalledApps() {
        viewModelScope.launch {
            isLoadingFlow.value = allAppsFlow.value.isEmpty()
            val apps = appsRepository.loadInstalledApps()
            allAppsFlow.value = apps
            isLoadingFlow.value = false

            val currentPrefs = uiState.value.preferences
            if (!currentPrefs.hasInitializedPins && apps.isNotEmpty()) {
                val suggested = appsRepository.pickInitialSuggestedPins(apps)
                prefsRepository.setInitialPins(suggested)
            }
        }
    }

    fun refreshSystemStatus() {
        batteryFlow.value = appsRepository.readBatteryStatus()
        isDefaultLauncherFlow.value = appsRepository.isDefaultHomeLauncher()
    }

    fun updateBatteryStatus(status: BatteryStatus) {
        batteryFlow.value = status
    }

    fun onSearchQueryChanged(query: String) {
        searchQueryFlow.value = query
    }

    fun openDrawer() {
        isDrawerOpenFlow.value = true
    }

    fun closeDrawer() {
        isDrawerOpenFlow.value = false
        searchQueryFlow.value = ""
    }

    fun openSettings() {
        isSettingsOpenFlow.value = true
    }

    fun closeSettings() {
        isSettingsOpenFlow.value = false
    }

    fun openAppActions(app: AppItem) {
        selectedAppFlow.value = app
    }

    fun dismissAppActions() {
        selectedAppFlow.value = null
    }

    fun clearError() {
        errorAppLabelFlow.value = null
    }

    fun launchApp(app: AppItem) {
        val launched = appsRepository.launchApp(app)
        if (launched) {
            selectedAppFlow.value = null
            if (isDrawerOpenFlow.value) {
                isDrawerOpenFlow.value = false
                searchQueryFlow.value = ""
            }
        } else {
            errorAppLabelFlow.value = app.label
        }
    }

    fun openDialer() {
        appsRepository.openDialer()
    }

    fun openCamera() {
        appsRepository.openCamera()
    }

    fun openHomeSettings() {
        appsRepository.openHomeSettings()
    }

    fun openAppInfo(app: AppItem) {
        selectedAppFlow.value = null
        appsRepository.openAppInfo(app.packageName)
    }

    fun uninstallApp(app: AppItem) {
        selectedAppFlow.value = null
        appsRepository.requestUninstall(app.packageName)
    }

    fun togglePin(packageName: String) {
        viewModelScope.launch {
            val current = uiState.value.preferences.pinnedPackages.toMutableList()
            if (packageName in current) {
                current.remove(packageName)
            } else {
                current.add(packageName)
            }
            prefsRepository.updatePinnedPackages(current)
            selectedAppFlow.value = null
        }
    }

    fun movePinnedApp(packageName: String, moveUp: Boolean) {
        viewModelScope.launch {
            val installedSet = allAppsFlow.value.map { it.packageName }.toSet()
            val visiblePins = uiState.value.preferences.pinnedPackages
                .filter { it in installedSet }
                .toMutableList()
            val index = visiblePins.indexOf(packageName)
            if (index == -1) return@launch
            val targetIndex = if (moveUp) index - 1 else index + 1
            if (targetIndex in visiblePins.indices) {
                val item = visiblePins.removeAt(index)
                visiblePins.add(targetIndex, item)
                prefsRepository.updatePinnedPackages(visiblePins)
            }
            selectedAppFlow.value = null
        }
    }

    fun setPaperTone(tone: PaperTone) {
        viewModelScope.launch { prefsRepository.setPaperTone(tone) }
    }

    fun setPaperPattern(pattern: PaperPattern) {
        viewModelScope.launch { prefsRepository.setPaperPattern(pattern) }
    }

    fun setIconStyle(style: IconStyle) {
        viewModelScope.launch { prefsRepository.setIconStyle(style) }
    }

    fun setUse24HourClock(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setUse24HourClock(enabled) }
    }

    fun setShowGreeting(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setShowGreeting(enabled) }
    }

    fun setShowPaperGrain(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setShowPaperGrain(enabled) }
    }

    private data class OverlayState(
        val isDrawerOpen: Boolean,
        val isSettingsOpen: Boolean,
        val selectedApp: AppItem?,
        val errorAppLabel: String?
    )

    private data class SystemState(
        val battery: BatteryStatus,
        val isDefaultLauncher: Boolean,
        val isLoading: Boolean,
        val searchQuery: String
    )
}
