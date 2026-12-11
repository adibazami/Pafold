package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.BookmarkRemove
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppItem
import com.example.model.IconStyle
import com.example.ui.theme.LocalPaperPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppActionSheet(
    app: AppItem,
    isPinned: Boolean,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    iconStyle: IconStyle,
    onOpen: () -> Unit,
    onTogglePin: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onAppInfo: () -> Unit,
    onUninstall: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalPaperPalette.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = palette.paperElevated,
        contentColor = palette.inkPrimary,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                PaperAppIcon(
                    app = app,
                    iconStyle = if (iconStyle == IconStyle.TEXT_ONLY) IconStyle.INK else iconStyle,
                    size = 42.dp
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = app.label,
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.inkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = app.packageName,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.inkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            PaperPerforationDivider()
            Spacer(modifier = Modifier.height(8.dp))

            AppActionItem(
                icon = Icons.AutoMirrored.Outlined.OpenInNew,
                label = stringResource(R.string.action_open_app),
                tint = palette.inkPrimary,
                onClick = onOpen,
                testTag = "action_open_app"
            )

            AppActionItem(
                icon = if (isPinned) Icons.Outlined.BookmarkRemove else Icons.Outlined.BookmarkBorder,
                label = stringResource(
                    if (isPinned) R.string.action_unpin_app else R.string.action_pin_app
                ),
                tint = palette.accentStamp,
                onClick = onTogglePin,
                testTag = "action_toggle_pin"
            )

            if (isPinned && (canMoveUp || canMoveDown)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (canMoveUp) {
                        AppActionItem(
                            icon = Icons.Outlined.ArrowUpward,
                            label = stringResource(R.string.action_move_up),
                            tint = palette.inkSecondary,
                            onClick = onMoveUp,
                            testTag = "action_move_up",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (canMoveDown) {
                        AppActionItem(
                            icon = Icons.Outlined.ArrowDownward,
                            label = stringResource(R.string.action_move_down),
                            tint = palette.inkSecondary,
                            onClick = onMoveDown,
                            testTag = "action_move_down",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            AppActionItem(
                icon = Icons.Outlined.Info,
                label = stringResource(R.string.action_app_info),
                tint = palette.inkPrimary,
                onClick = onAppInfo,
                testTag = "action_app_info"
            )

            AppActionItem(
                icon = Icons.Outlined.DeleteOutline,
                label = stringResource(R.string.action_uninstall_app),
                tint = palette.accentStamp,
                onClick = onUninstall,
                testTag = "action_uninstall_app"
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun AppActionItem(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = tint
        )
    }
}
