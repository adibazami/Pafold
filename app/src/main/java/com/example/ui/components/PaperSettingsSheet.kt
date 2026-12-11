package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.IconStyle
import com.example.model.LauncherPreferences
import com.example.model.PaperPattern
import com.example.model.PaperTone
import com.example.ui.theme.LocalPaperPalette
import com.example.ui.theme.paletteForTone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaperSettingsSheet(
    preferences: LauncherPreferences,
    isDefaultLauncher: Boolean,
    onSelectTone: (PaperTone) -> Unit,
    onSelectPattern: (PaperPattern) -> Unit,
    onSelectIconStyle: (IconStyle) -> Unit,
    onToggle24Hour: (Boolean) -> Unit,
    onToggleGreeting: (Boolean) -> Unit,
    onTogglePaperGrain: (Boolean) -> Unit,
    onOpenHomeSettings: () -> Unit,
    onRefreshApps: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalPaperPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.paperElevated,
        contentColor = palette.inkPrimary,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 4.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.settings_title),
                        style = MaterialTheme.typography.headlineLarge,
                        color = palette.inkPrimary
                    )
                    Text(
                        text = stringResource(R.string.settings_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.inkSecondary
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("settings_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = stringResource(R.string.settings_close_cd),
                        tint = palette.inkPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 1. Paper Tone Swatches
            SectionStampLabel(text = stringResource(R.string.settings_section_paper_tone))
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PaperTone.entries.forEach { tone ->
                    PaperToneSwatch(
                        tone = tone,
                        selected = preferences.paperTone == tone,
                        onClick = { onSelectTone(tone) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // 2. Paper Pattern Previews
            SectionStampLabel(text = stringResource(R.string.settings_section_paper_pattern))
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PaperPattern.entries.forEach { pattern ->
                    PaperPatternCard(
                        pattern = pattern,
                        selected = preferences.paperPattern == pattern,
                        onClick = { onSelectPattern(pattern) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // 3. Icon Style
            SectionStampLabel(text = stringResource(R.string.settings_section_icon_style))
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconStyle.entries.forEach { style ->
                    val selected = preferences.iconStyle == style
                    val label = when (style) {
                        IconStyle.INK -> stringResource(R.string.icon_style_ink)
                        IconStyle.ORIGINAL -> stringResource(R.string.icon_style_original)
                        IconStyle.TEXT_ONLY -> stringResource(R.string.icon_style_text_only)
                    }
                    Surface(
                        onClick = { onSelectIconStyle(style) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) palette.accentStampSoft else palette.paperBase,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("icon_style_${style.name.lowercase()}")
                    ) {
                        Box(
                            modifier = Modifier
                                .border(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) palette.accentStamp else palette.hairlineBorder,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .padding(horizontal = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) palette.accentStamp else palette.inkPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))
            PaperPerforationDivider()
            Spacer(modifier = Modifier.height(18.dp))

            // 4. Clock & Home Toggles
            SectionStampLabel(text = stringResource(R.string.settings_section_clock_display))
            Spacer(modifier = Modifier.height(8.dp))

            PaperToggleRow(
                title = stringResource(R.string.setting_clock_24h),
                subtitle = stringResource(R.string.setting_clock_24h_desc),
                checked = preferences.use24HourClock,
                onCheckedChange = onToggle24Hour,
                testTag = "toggle_24h_clock"
            )
            PaperToggleRow(
                title = stringResource(R.string.setting_show_greeting),
                subtitle = stringResource(R.string.setting_show_greeting_desc),
                checked = preferences.showGreeting,
                onCheckedChange = onToggleGreeting,
                testTag = "toggle_greeting"
            )
            PaperToggleRow(
                title = stringResource(R.string.setting_paper_grain),
                subtitle = stringResource(R.string.setting_paper_grain_desc),
                checked = preferences.showPaperGrain,
                onCheckedChange = onTogglePaperGrain,
                testTag = "toggle_paper_grain"
            )

            Spacer(modifier = Modifier.height(16.dp))
            PaperPerforationDivider()
            Spacer(modifier = Modifier.height(18.dp))

            // 5. System Launcher Actions
            SectionStampLabel(text = stringResource(R.string.settings_section_system))
            Spacer(modifier = Modifier.height(10.dp))

            PaperSystemActionRow(
                icon = Icons.Outlined.Home,
                title = stringResource(R.string.setting_set_default_title),
                subtitle = if (isDefaultLauncher) {
                    stringResource(R.string.setting_set_default_desc_active)
                } else {
                    stringResource(R.string.setting_set_default_desc_inactive)
                },
                badge = if (isDefaultLauncher) stringResource(R.string.home_default_active_badge) else null,
                onClick = onOpenHomeSettings,
                testTag = "settings_set_default_home"
            )

            Spacer(modifier = Modifier.height(8.dp))

            PaperSystemActionRow(
                icon = Icons.Outlined.Refresh,
                title = stringResource(R.string.setting_refresh_apps),
                subtitle = stringResource(R.string.setting_refresh_apps_desc),
                badge = null,
                onClick = {
                    onRefreshApps()
                    onDismiss()
                },
                testTag = "settings_refresh_apps"
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SectionStampLabel(text: String) {
    val palette = LocalPaperPalette.current
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = palette.inkMuted
    )
}

@Composable
private fun PaperToneSwatch(
    tone: PaperTone,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentPalette = LocalPaperPalette.current
    val swatchPalette = paletteForTone(tone)
    val label = when (tone) {
        PaperTone.CREAM -> stringResource(R.string.tone_cream)
        PaperTone.COTTON -> stringResource(R.string.tone_cotton)
        PaperTone.KRAFT -> stringResource(R.string.tone_kraft)
        PaperTone.CHARCOAL -> stringResource(R.string.tone_charcoal)
    }
    val shape = RoundedCornerShape(12.dp)

    Column(
        modifier = modifier
            .clip(shape)
            .clickable(onClick = onClick)
            .testTag("paper_tone_${tone.name.lowercase()}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .clip(shape)
                .background(swatchPalette.paperBase)
                .border(
                    width = if (selected) 2.dp else 1.dp,
                    color = if (selected) currentPalette.accentStamp else currentPalette.hairlineBorder,
                    shape = shape
                )
                .padding(8.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(
                    modifier = Modifier
                        .width(24.dp)
                        .height(3.dp)
                        .clip(CircleShape)
                        .background(swatchPalette.inkPrimary)
                )
                Box(
                    modifier = Modifier
                        .width(16.dp)
                        .height(2.dp)
                        .clip(CircleShape)
                        .background(swatchPalette.inkMuted)
                )
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(swatchPalette.accentStamp),
                contentAlignment = Alignment.Center
            ) {
                if (selected) {
                    Icon(
                        imageVector = Icons.Outlined.Check,
                        contentDescription = null,
                        tint = swatchPalette.paperElevated,
                        modifier = Modifier.size(11.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = if (selected) currentPalette.accentStamp else currentPalette.inkSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun PaperPatternCard(
    pattern: PaperPattern,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPaperPalette.current
    val label = when (pattern) {
        PaperPattern.RULED -> stringResource(R.string.pattern_ruled)
        PaperPattern.DOTTED -> stringResource(R.string.pattern_dotted)
        PaperPattern.GRID -> stringResource(R.string.pattern_grid)
        PaperPattern.PLAIN -> stringResource(R.string.pattern_plain)
    }
    val shape = RoundedCornerShape(12.dp)

    Column(
        modifier = modifier
            .clip(shape)
            .clickable(onClick = onClick)
            .testTag("paper_pattern_${pattern.name.lowercase()}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .clip(shape)
                .background(palette.paperBase)
                .border(
                    width = if (selected) 2.dp else 1.dp,
                    color = if (selected) palette.accentStamp else palette.hairlineBorder,
                    shape = shape
                )
        ) {
            when (pattern) {
                PaperPattern.RULED -> {
                    val step = size.height / 4f
                    for (i in 1..3) {
                        drawLine(
                            color = palette.ruleLine,
                            start = Offset(0f, step * i),
                            end = Offset(size.width, step * i),
                            strokeWidth = 1.dp.toPx()
                        )
                    }
                    drawLine(
                        color = palette.marginLine,
                        start = Offset(size.width * 0.22f, 0f),
                        end = Offset(size.width * 0.22f, size.height),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                PaperPattern.DOTTED -> {
                    val cols = 4
                    val rows = 3
                    for (r in 1..rows) {
                        for (c in 1..cols) {
                            drawCircle(
                                color = palette.inkMuted.copy(alpha = 0.6f),
                                radius = 1.4.dp.toPx(),
                                center = Offset(
                                    x = size.width * c / (cols + 1),
                                    y = size.height * r / (rows + 1)
                                )
                            )
                        }
                    }
                }

                PaperPattern.GRID -> {
                    val stepX = size.width / 4f
                    val stepY = size.height / 3f
                    for (i in 1..3) {
                        drawLine(
                            color = palette.ruleLine,
                            start = Offset(stepX * i, 0f),
                            end = Offset(stepX * i, size.height),
                            strokeWidth = 0.9.dp.toPx()
                        )
                    }
                    for (j in 1..2) {
                        drawLine(
                            color = palette.ruleLine,
                            start = Offset(0f, stepY * j),
                            end = Offset(size.width, stepY * j),
                            strokeWidth = 0.9.dp.toPx()
                        )
                    }
                }

                PaperPattern.PLAIN -> Unit
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = if (selected) palette.accentStamp else palette.inkSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun PaperToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    val palette = LocalPaperPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = palette.inkPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = palette.inkSecondary
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = palette.paperElevated,
                checkedTrackColor = palette.accentStamp,
                uncheckedThumbColor = palette.inkMuted,
                uncheckedTrackColor = palette.paperCard,
                uncheckedBorderColor = palette.hairlineBorder
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun PaperSystemActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    badge: String?,
    onClick: () -> Unit,
    testTag: String
) {
    val palette = LocalPaperPalette.current
    val shape = RoundedCornerShape(12.dp)
    Surface(
        onClick = onClick,
        shape = shape,
        color = palette.paperBase,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .border(1.dp, palette.hairlineBorder, shape)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = palette.accentStamp,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = palette.inkPrimary
                    )
                    if (badge != null) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.accentStamp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(palette.accentStampSoft)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.inkSecondary
                )
            }
        }
    }
}
