package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppItem
import com.example.model.IconStyle
import com.example.model.PaperPattern
import com.example.ui.theme.LocalPaperPalette

@Composable
fun PaperSheetBackground(
    pattern: PaperPattern,
    showGrain: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalPaperPalette.current
    val animatedBase by animateColorAsState(
        targetValue = palette.paperBase,
        animationSpec = tween(durationMillis = 280),
        label = "paper_base_color"
    )
    val ruleColor = palette.ruleLine
    val marginColor = palette.marginLine
    val edgeShadowColor = if (palette.isDark) {
        Color.Black.copy(alpha = 0.35f)
    } else {
        palette.inkPrimary.copy(alpha = 0.055f)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(animatedBase)
    ) {
        // Subtle procedural stationery pattern
        Canvas(modifier = Modifier.fillMaxSize()) {
            when (pattern) {
                PaperPattern.RULED -> {
                    val spacingPx = 30.dp.toPx()
                    val strokePx = 0.9.dp.toPx()
                    var y = spacingPx * 2f
                    while (y < size.height) {
                        drawLine(
                            color = ruleColor,
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = strokePx
                        )
                        y += spacingPx
                    }
                    val marginX = 28.dp.toPx()
                    drawLine(
                        color = marginColor,
                        start = Offset(marginX, 0f),
                        end = Offset(marginX, size.height),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                PaperPattern.DOTTED -> {
                    val spacingPx = 22.dp.toPx()
                    val radiusPx = 1.15.dp.toPx()
                    var y = spacingPx
                    while (y < size.height) {
                        var x = spacingPx
                        while (x < size.width) {
                            drawCircle(
                                color = ruleColor,
                                radius = radiusPx,
                                center = Offset(x, y)
                            )
                            x += spacingPx
                        }
                        y += spacingPx
                    }
                }

                PaperPattern.GRID -> {
                    val spacingPx = 24.dp.toPx()
                    val strokePx = 0.75.dp.toPx()
                    var y = spacingPx
                    while (y < size.height) {
                        drawLine(
                            color = ruleColor,
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = strokePx
                        )
                        y += spacingPx
                    }
                    var x = spacingPx
                    while (x < size.width) {
                        drawLine(
                            color = ruleColor,
                            start = Offset(x, 0f),
                            end = Offset(x, size.height),
                            strokeWidth = strokePx
                        )
                        x += spacingPx
                    }
                }

                PaperPattern.PLAIN -> Unit
            }

            // Gentle notebook binding shadow along the left edge
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(edgeShadowColor, Color.Transparent),
                    startX = 0f,
                    endX = 18.dp.toPx()
                ),
                size = size
            )
        }

        // Tactile handmade cotton fiber overlay
        if (showGrain) {
            Image(
                painter = painterResource(id = R.drawable.img_paper_grain_1796358135702),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(if (palette.isDark) 0.06f else 0.24f)
            )
        }

        content()
    }
}

@Composable
fun PaperPerforationDivider(
    modifier: Modifier = Modifier
) {
    val palette = LocalPaperPalette.current
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(2.dp)
    ) {
        val dashLength = 6.dp.toPx()
        val gapLength = 5.dp.toPx()
        drawLine(
            color = palette.hairlineBorder,
            start = Offset(0f, size.height / 2f),
            end = Offset(size.width, size.height / 2f),
            strokeWidth = 1.1.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(dashLength, gapLength), 0f)
        )
    }
}

@Composable
fun PaperAppIcon(
    app: AppItem,
    iconStyle: IconStyle,
    size: Dp = 36.dp,
    modifier: Modifier = Modifier
) {
    val palette = LocalPaperPalette.current
    val grayscaleFilter = remember {
        ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
    }

    when (iconStyle) {
        IconStyle.TEXT_ONLY -> Unit
        IconStyle.INK, IconStyle.ORIGINAL -> {
            val shape = RoundedCornerShape(10.dp)
            Box(
                modifier = modifier
                    .size(size)
                    .clip(shape)
                    .background(palette.paperElevated.copy(alpha = 0.85f))
                    .border(width = 1.dp, color = palette.hairlineBorder, shape = shape)
                    .padding(4.dp),
                contentAlignment = Alignment.Center
            ) {
                if (app.iconBitmap != null) {
                    Image(
                        bitmap = app.iconBitmap,
                        contentDescription = stringResource(R.string.cd_app_icon, app.label),
                        colorFilter = if (iconStyle == IconStyle.INK) grayscaleFilter else null,
                        modifier = Modifier
                            .fillMaxSize()
                            .alpha(if (iconStyle == IconStyle.INK) 0.86f else 1f)
                    )
                }
            }
        }
    }
}
