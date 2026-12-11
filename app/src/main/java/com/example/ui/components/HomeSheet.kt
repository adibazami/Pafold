package com.example.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppItem
import com.example.model.IconStyle
import com.example.model.LauncherUiState
import com.example.ui.theme.ArchivalMonoFamily
import com.example.ui.theme.LocalPaperPalette
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun HomeSheet(
    uiState: LauncherUiState,
    isDualPane: Boolean,
    onLaunchApp: (AppItem) -> Unit,
    onLongPressApp: (AppItem) -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenDialer: () -> Unit,
    onOpenCamera: () -> Unit,
    onOpenHomeSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPaperPalette.current
    var currentTimeMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            currentTimeMillis = System.currentTimeMillis()
            val millisToNextMinute = 60_000L - (currentTimeMillis % 60_000L)
            delay(millisToNextMinute.coerceAtLeast(1_000L))
        }
    }

    val indonesianLocale = remember { Locale("id", "ID") }
    val timeText = remember(currentTimeMillis, uiState.preferences.use24HourClock) {
        val pattern = if (uiState.preferences.use24HourClock) "HH:mm" else "hh:mm"
        SimpleDateFormat(pattern, Locale.getDefault()).format(Date(currentTimeMillis))
    }
    val amPmText = remember(currentTimeMillis, uiState.preferences.use24HourClock) {
        if (uiState.preferences.use24HourClock) ""
        else SimpleDateFormat("a", Locale.US).format(Date(currentTimeMillis)).uppercase(Locale.US)
    }
    val dateStampText = remember(currentTimeMillis) {
        SimpleDateFormat("EEEE, d MMMM", indonesianLocale)
            .format(Date(currentTimeMillis))
            .uppercase(indonesianLocale)
    }
    val greetingRes = remember(currentTimeMillis) {
        val hour = Calendar.getInstance().apply { timeInMillis = currentTimeMillis }
            .get(Calendar.HOUR_OF_DAY)
        when (hour) {
            in 4..10 -> R.string.home_greeting_morning
            in 11..14 -> R.string.home_greeting_afternoon
            in 15..18 -> R.string.home_greeting_evening
            else -> R.string.home_greeting_night
        }
    }

    val swipeModifier = if (isDualPane) {
        Modifier
    } else {
        Modifier.pointerInput(Unit) {
            var totalDragY = 0f
            detectVerticalDragGestures(
                onDragStart = { totalDragY = 0f },
                onVerticalDrag = { _, dragAmount ->
                    totalDragY += dragAmount
                },
                onDragEnd = {
                    if (totalDragY < -90f) {
                        onOpenDrawer()
                    }
                }
            )
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .then(swipeModifier)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Top stationery metadata strip: Date stamp, battery stamp, settings icon
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(palette.accentStamp)
                )
                Text(
                    text = dateStampText,
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.inkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val batteryLabel = if (uiState.batteryStatus.isCharging) {
                    stringResource(R.string.home_charging_format, uiState.batteryStatus.level)
                } else {
                    stringResource(R.string.home_battery_format, uiState.batteryStatus.level)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(palette.paperCard.copy(alpha = 0.72f))
                        .border(1.dp, palette.hairlineBorder, RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = batteryLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.inkSecondary
                    )
                }

                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("open_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Tune,
                        contentDescription = stringResource(R.string.home_settings_cd),
                        tint = palette.inkPrimary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Editorial Serif Clock Block
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = timeText,
                style = MaterialTheme.typography.displayLarge,
                color = palette.inkPrimary
            )
            if (amPmText.isNotEmpty()) {
                Text(
                    text = amPmText,
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.accentStamp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }
        }

        if (uiState.preferences.showGreeting) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(18.dp)
                        .height(1.5.dp)
                        .background(palette.accentStamp)
                )
                Text(
                    text = stringResource(greetingRes),
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.inkSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Optional subtle stationery tag to set as Default Home Launcher
        if (!uiState.isDefaultLauncher) {
            Surface(
                onClick = onOpenHomeSettings,
                shape = RoundedCornerShape(10.dp),
                color = palette.accentStampSoft,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("set_default_launcher_banner")
            ) {
                Row(
                    modifier = Modifier
                        .border(1.dp, palette.accentStamp.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.home_set_default_banner),
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.accentStamp
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                        contentDescription = null,
                        tint = palette.accentStamp,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        PaperPerforationDivider()
        Spacer(modifier = Modifier.height(16.dp))

        // Pinned Apps section header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.home_pinned_section_title),
                style = MaterialTheme.typography.labelSmall,
                color = palette.inkMuted
            )
            if (!isDualPane) {
                Text(
                    text = stringResource(R.string.home_pin_more_action),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.accentStamp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(onClick = onOpenDrawer)
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Pinned apps list
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = palette.accentStamp,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                uiState.pinnedApps.isEmpty() -> {
                    EmptyPinnedSheet(
                        onOpenDrawer = onOpenDrawer,
                        showDrawerCta = !isDualPane
                    )
                }

                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        itemsIndexed(
                            items = uiState.pinnedApps,
                            key = { _, app -> app.packageName }
                        ) { index, app ->
                            PinnedAppRow(
                                index = index + 1,
                                app = app,
                                iconStyle = uiState.preferences.iconStyle,
                                onClick = { onLaunchApp(app) },
                                onLongClick = { onLongPressApp(app) }
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Bottom Stationery Bookmark Dock
        HomeBottomDock(
            isDualPane = isDualPane,
            onOpenDialer = onOpenDialer,
            onOpenDrawer = onOpenDrawer,
            onOpenCamera = onOpenCamera
        )

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PinnedAppRow(
    index: Int,
    app: AppItem,
    iconStyle: IconStyle,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val palette = LocalPaperPalette.current
    val rowShape = RoundedCornerShape(12.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(rowShape)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(horizontal = 8.dp, vertical = 10.dp)
            .testTag("pinned_app_${app.packageName}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = index.toString().padStart(2, '0'),
            fontFamily = ArchivalMonoFamily,
            fontSize = 11.sp,
            color = palette.inkMuted,
            modifier = Modifier.width(26.dp)
        )

        if (iconStyle != IconStyle.TEXT_ONLY) {
            PaperAppIcon(
                app = app,
                iconStyle = iconStyle,
                size = 36.dp
            )
            Spacer(modifier = Modifier.width(14.dp))
        }

        Text(
            text = app.label,
            style = if (iconStyle == IconStyle.TEXT_ONLY) {
                MaterialTheme.typography.headlineMedium
            } else {
                MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium)
            },
            color = palette.inkPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun EmptyPinnedSheet(
    onOpenDrawer: () -> Unit,
    showDrawerCta: Boolean
) {
    val palette = LocalPaperPalette.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.MenuBook,
            contentDescription = null,
            tint = palette.inkMuted,
            modifier = Modifier.size(36.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.home_empty_pinned_title),
            style = MaterialTheme.typography.titleMedium,
            color = palette.inkPrimary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.home_empty_pinned_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = palette.inkSecondary
        )
        if (showDrawerCta) {
            Spacer(modifier = Modifier.height(16.dp))
            Surface(
                onClick = onOpenDrawer,
                shape = RoundedCornerShape(10.dp),
                color = palette.paperElevated,
                modifier = Modifier.border(1.dp, palette.hairlineBorder, RoundedCornerShape(10.dp))
            ) {
                Text(
                    text = stringResource(R.string.home_all_apps_button),
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.accentStamp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }
        }
    }
}

@Composable
private fun HomeBottomDock(
    isDualPane: Boolean,
    onOpenDialer: () -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenCamera: () -> Unit
) {
    val palette = LocalPaperPalette.current

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (!isDualPane) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.KeyboardArrowUp,
                    contentDescription = null,
                    tint = palette.inkMuted,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = stringResource(R.string.home_swipe_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.inkMuted
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            PaperDockIconButton(
                icon = Icons.Outlined.Call,
                contentDescription = stringResource(R.string.home_dialer_cd),
                onClick = onOpenDialer,
                testTag = "quick_dialer_button"
            )

            if (!isDualPane) {
                Surface(
                    onClick = onOpenDrawer,
                    shape = RoundedCornerShape(14.dp),
                    color = palette.paperElevated.copy(alpha = 0.94f),
                    shadowElevation = 1.dp,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp)
                        .height(48.dp)
                        .testTag("open_drawer_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .border(1.dp, palette.hairlineBorder, RoundedCornerShape(14.dp))
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Apps,
                            contentDescription = null,
                            tint = palette.accentStamp,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.home_all_apps_button),
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.inkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }

            PaperDockIconButton(
                icon = Icons.Outlined.CameraAlt,
                contentDescription = stringResource(R.string.home_camera_cd),
                onClick = onOpenCamera,
                testTag = "quick_camera_button"
            )
        }
    }
}

@Composable
private fun PaperDockIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    testTag: String
) {
    val palette = LocalPaperPalette.current
    val shape = RoundedCornerShape(14.dp)
    Surface(
        onClick = onClick,
        shape = shape,
        color = palette.paperElevated.copy(alpha = 0.9f),
        modifier = Modifier
            .size(48.dp)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .border(1.dp, palette.hairlineBorder, shape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = palette.inkPrimary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
