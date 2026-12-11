package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppItem
import com.example.model.IconStyle
import com.example.model.LauncherUiState
import com.example.ui.theme.ArchivalMonoFamily
import com.example.ui.theme.LocalPaperPalette
import kotlinx.coroutines.launch

private sealed interface DrawerRow {
    data class SectionHeader(val letter: String) : DrawerRow
    data class AppEntry(val app: AppItem, val isPinned: Boolean) : DrawerRow
}

@Composable
fun AppDrawerSheet(
    uiState: LauncherUiState,
    isDualPane: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onLaunchApp: (AppItem) -> Unit,
    onOpenAppActions: (AppItem) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!isDualPane) {
        BackHandler(onBack = onClose)
    }

    val palette = LocalPaperPalette.current
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    val pinnedSet = remember(uiState.preferences.pinnedPackages) {
        uiState.preferences.pinnedPackages.toSet()
    }

    val (drawerRows, letterIndexMap) = remember(uiState.filteredApps, pinnedSet) {
        val rows = mutableListOf<DrawerRow>()
        val letterIndices = linkedMapOf<String, Int>()
        var lastLetter: String? = null
        for (app in uiState.filteredApps) {
            val letter = app.indexLetter
            if (letter != lastLetter) {
                letterIndices[letter] = rows.size
                rows.add(DrawerRow.SectionHeader(letter))
                lastLetter = letter
            }
            rows.add(DrawerRow.AppEntry(app, app.packageName in pinnedSet))
        }
        rows to letterIndices
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(start = 20.dp, end = 8.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        // Drawer Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!isDualPane) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("drawer_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = stringResource(R.string.drawer_back_cd),
                        tint = palette.inkPrimary
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.drawer_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.inkPrimary
                )
                Text(
                    text = stringResource(R.string.drawer_app_count, uiState.filteredApps.size),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.inkMuted
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Fountain-Pen Paper Search Field
        PaperSearchInput(
            query = uiState.searchQuery,
            onQueryChange = onSearchQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 12.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Main App Index + A-Z Right Tab Rail
        if (uiState.filteredApps.isEmpty() && !uiState.isLoading) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(end = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(R.string.drawer_empty_search_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.inkPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.drawer_empty_search_subtitle, uiState.searchQuery),
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.inkSecondary
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(top = 4.dp, bottom = 28.dp),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    items(
                        items = drawerRows,
                        key = { row ->
                            when (row) {
                                is DrawerRow.SectionHeader -> "header_${row.letter}"
                                is DrawerRow.AppEntry -> "app_${row.app.packageName}"
                            }
                        }
                    ) { row ->
                        when (row) {
                            is DrawerRow.SectionHeader -> {
                                DrawerSectionHeader(letter = row.letter)
                            }
                            is DrawerRow.AppEntry -> {
                                DrawerAppItemRow(
                                    app = row.app,
                                    isPinned = row.isPinned,
                                    iconStyle = uiState.preferences.iconStyle,
                                    onClick = { onLaunchApp(row.app) },
                                    onMoreClick = { onOpenAppActions(row.app) }
                                )
                            }
                        }
                    }
                }

                // A-Z Address-Book Paper Index Rail
                if (letterIndexMap.size > 2) {
                    AlphabetIndexRail(
                        letters = letterIndexMap.keys.toList(),
                        onLetterSelected = { letter ->
                            val targetIndex = letterIndexMap[letter] ?: return@AlphabetIndexRail
                            coroutineScope.launch {
                                listState.animateScrollToItem(targetIndex)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun PaperSearchInput(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPaperPalette.current
    val shape = RoundedCornerShape(12.dp)

    Row(
        modifier = modifier
            .height(50.dp)
            .clip(shape)
            .background(palette.paperElevated.copy(alpha = 0.92f))
            .border(1.dp, palette.hairlineBorder, shape)
            .padding(start = 14.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Outlined.Search,
            contentDescription = null,
            tint = palette.inkMuted,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            if (query.isEmpty()) {
                Text(
                    text = stringResource(R.string.home_search_hint),
                    style = MaterialTheme.typography.bodyLarge,
                    color = palette.inkMuted
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = palette.inkPrimary),
                cursorBrush = SolidColor(palette.accentStamp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("drawer_search_input")
            )
        }
        if (query.isNotEmpty()) {
            IconButton(
                onClick = { onQueryChange("") },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("drawer_clear_search_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = stringResource(R.string.drawer_clear_search_cd),
                    tint = palette.inkSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun DrawerSectionHeader(letter: String) {
    val palette = LocalPaperPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 14.dp, bottom = 4.dp, start = 4.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = letter,
            style = MaterialTheme.typography.headlineMedium,
            color = palette.accentStamp
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(palette.hairlineBorder)
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DrawerAppItemRow(
    app: AppItem,
    isPinned: Boolean,
    iconStyle: IconStyle,
    onClick: () -> Unit,
    onMoreClick: () -> Unit
) {
    val palette = LocalPaperPalette.current
    val shape = RoundedCornerShape(10.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onMoreClick
            )
            .padding(start = 6.dp, top = 6.dp, bottom = 6.dp)
            .testTag("drawer_app_${app.packageName}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (iconStyle != IconStyle.TEXT_ONLY) {
            PaperAppIcon(
                app = app,
                iconStyle = iconStyle,
                size = 34.dp
            )
            Spacer(modifier = Modifier.width(12.dp))
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = app.label,
                style = MaterialTheme.typography.bodyLarge,
                color = palette.inkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (isPinned) {
                Text(
                    text = stringResource(R.string.drawer_pinned_tag),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.accentStamp
                )
            }
        }

        IconButton(
            onClick = onMoreClick,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("drawer_app_more_${app.packageName}")
        ) {
            Icon(
                imageVector = Icons.Outlined.MoreVert,
                contentDescription = stringResource(R.string.drawer_more_options_cd, app.label),
                tint = palette.inkMuted,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun AlphabetIndexRail(
    letters: List<String>,
    onLetterSelected: (String) -> Unit
) {
    val palette = LocalPaperPalette.current
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .padding(vertical = 8.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        letters.forEach { letter ->
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .clickable { onLetterSelected(letter) }
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = letter,
                    fontFamily = ArchivalMonoFamily,
                    fontSize = 10.sp,
                    color = palette.inkSecondary
                )
            }
        }
    }
}
