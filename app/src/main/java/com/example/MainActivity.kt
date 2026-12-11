package com.example

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.BatteryStatus
import com.example.ui.LauncherViewModel
import com.example.ui.components.AppActionSheet
import com.example.ui.components.AppDrawerSheet
import com.example.ui.components.HomeSheet
import com.example.ui.components.PaperSettingsSheet
import com.example.ui.components.PaperSheetBackground
import com.example.ui.theme.KertasTheme
import com.example.ui.theme.LocalPaperPalette

class MainActivity : ComponentActivity() {

    private val viewModel: LauncherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KertasLauncherRoot(viewModel = viewModel)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        // Pressing Home returns cleanly to the Home paper sheet
        if (intent.hasCategory(Intent.CATEGORY_HOME)) {
            viewModel.closeDrawer()
            viewModel.closeSettings()
            viewModel.dismissAppActions()
        }
    }
}

@Composable
private fun KertasLauncherRoot(viewModel: LauncherViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    // Refresh default launcher status when returning from System Home Settings
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refreshSystemStatus()
    }

    // Listen for live battery updates and package install/uninstall events
    DisposableEffect(context) {
        val batteryReceiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                if (intent == null) return
                val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
                val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
                val pct = if (level >= 0 && scale > 0) (level * 100) / scale else 100
                val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                    status == BatteryManager.BATTERY_STATUS_FULL
                viewModel.updateBatteryStatus(
                    BatteryStatus(level = pct.coerceIn(0, 100), isCharging = charging)
                )
            }
        }

        val packageReceiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                viewModel.refreshInstalledApps()
            }
        }

        ContextCompat.registerReceiver(
            context,
            batteryReceiver,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )

        val packageFilter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addDataScheme("package")
        }
        ContextCompat.registerReceiver(
            context,
            packageReceiver,
            packageFilter,
            ContextCompat.RECEIVER_EXPORTED
        )

        onDispose {
            runCatching { context.unregisterReceiver(batteryReceiver) }
            runCatching { context.unregisterReceiver(packageReceiver) }
        }
    }

    val errorTemplate = uiState.errorAppLabel?.let {
        stringResource(R.string.action_launch_error, it)
    }
    LaunchedEffect(errorTemplate) {
        if (errorTemplate != null) {
            snackbarHostState.showSnackbar(errorTemplate)
            viewModel.clearError()
        }
    }

    KertasTheme(paperTone = uiState.preferences.paperTone) {
        val palette = LocalPaperPalette.current

        PaperSheetBackground(
            pattern = uiState.preferences.paperPattern,
            showGrain = uiState.preferences.showPaperGrain
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isDualPane = maxWidth >= 600.dp

                if (isDualPane) {
                    // Adaptive two-page open notebook layout on tablets and foldables
                    Row(modifier = Modifier.fillMaxSize()) {
                        HomeSheet(
                            uiState = uiState,
                            isDualPane = true,
                            onLaunchApp = viewModel::launchApp,
                            onLongPressApp = viewModel::openAppActions,
                            onOpenDrawer = viewModel::openDrawer,
                            onOpenSettings = viewModel::openSettings,
                            onOpenDialer = viewModel::openDialer,
                            onOpenCamera = viewModel::openCamera,
                            onOpenHomeSettings = viewModel::openHomeSettings,
                            modifier = Modifier.weight(1f)
                        )
                        // Notebook center spine crease
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .width(1.dp)
                                .background(palette.hairlineBorder)
                        )
                        AppDrawerSheet(
                            uiState = uiState,
                            isDualPane = true,
                            onSearchQueryChange = viewModel::onSearchQueryChanged,
                            onLaunchApp = viewModel::launchApp,
                            onOpenAppActions = viewModel::openAppActions,
                            onClose = viewModel::closeDrawer,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    // Phone layout: Home paper sheet + spring-animated App Drawer sheet
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        HomeSheet(
                            uiState = uiState,
                            isDualPane = false,
                            onLaunchApp = viewModel::launchApp,
                            onLongPressApp = viewModel::openAppActions,
                            onOpenDrawer = viewModel::openDrawer,
                            onOpenSettings = viewModel::openSettings,
                            onOpenDialer = viewModel::openDialer,
                            onOpenCamera = viewModel::openCamera,
                            onOpenHomeSettings = viewModel::openHomeSettings,
                            modifier = Modifier.widthIn(max = 560.dp)
                        )
                    }

                    AnimatedVisibility(
                        visible = uiState.isDrawerOpen,
                        enter = slideInVertically(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioNoBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            ),
                            initialOffsetY = { it / 3 }
                        ) + fadeIn(),
                        exit = slideOutVertically(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioNoBouncy,
                                stiffness = Spring.StiffnessMedium
                            ),
                            targetOffsetY = { it / 3 }
                        ) + fadeOut()
                    ) {
                        PaperSheetBackground(
                            pattern = uiState.preferences.paperPattern,
                            showGrain = uiState.preferences.showPaperGrain
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.TopCenter
                            ) {
                                AppDrawerSheet(
                                    uiState = uiState,
                                    isDualPane = false,
                                    onSearchQueryChange = viewModel::onSearchQueryChanged,
                                    onLaunchApp = viewModel::launchApp,
                                    onOpenAppActions = viewModel::openAppActions,
                                    onClose = viewModel::closeDrawer,
                                    modifier = Modifier.widthIn(max = 560.dp)
                                )
                            }
                        }
                    }
                }

                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(16.dp)
                )
            }

            if (uiState.isSettingsOpen) {
                PaperSettingsSheet(
                    preferences = uiState.preferences,
                    isDefaultLauncher = uiState.isDefaultLauncher,
                    onSelectTone = viewModel::setPaperTone,
                    onSelectPattern = viewModel::setPaperPattern,
                    onSelectIconStyle = viewModel::setIconStyle,
                    onToggle24Hour = viewModel::setUse24HourClock,
                    onToggleGreeting = viewModel::setShowGreeting,
                    onTogglePaperGrain = viewModel::setShowPaperGrain,
                    onOpenHomeSettings = viewModel::openHomeSettings,
                    onRefreshApps = viewModel::refreshInstalledApps,
                    onDismiss = viewModel::closeSettings
                )
            }

            val selectedApp = uiState.selectedAppForActions
            if (selectedApp != null) {
                val pinnedIndex = uiState.pinnedApps.indexOfFirst {
                    it.packageName == selectedApp.packageName
                }
                val isPinned = pinnedIndex >= 0
                AppActionSheet(
                    app = selectedApp,
                    isPinned = isPinned,
                    canMoveUp = isPinned && pinnedIndex > 0,
                    canMoveDown = isPinned && pinnedIndex < uiState.pinnedApps.lastIndex,
                    iconStyle = uiState.preferences.iconStyle,
                    onOpen = { viewModel.launchApp(selectedApp) },
                    onTogglePin = { viewModel.togglePin(selectedApp.packageName) },
                    onMoveUp = { viewModel.movePinnedApp(selectedApp.packageName, moveUp = true) },
                    onMoveDown = { viewModel.movePinnedApp(selectedApp.packageName, moveUp = false) },
                    onAppInfo = { viewModel.openAppInfo(selectedApp) },
                    onUninstall = { viewModel.uninstallApp(selectedApp) },
                    onDismiss = viewModel::dismissAppActions
                )
            }
        }
    }
}
