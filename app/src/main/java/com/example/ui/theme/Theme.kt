package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.model.PaperTone

val LocalPaperPalette = staticCompositionLocalOf { CreamPaperPalette }

val KertasShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun KertasTheme(
    paperTone: PaperTone = PaperTone.CREAM,
    content: @Composable () -> Unit
) {
    val palette = paletteForTone(paperTone)
    val colorScheme = if (palette.isDark) {
        darkColorScheme(
            primary = palette.accentStamp,
            onPrimary = palette.paperBase,
            primaryContainer = palette.accentStampSoft,
            onPrimaryContainer = palette.inkPrimary,
            secondary = palette.inkSecondary,
            onSecondary = palette.paperBase,
            secondaryContainer = palette.paperCard,
            onSecondaryContainer = palette.inkPrimary,
            background = palette.paperBase,
            onBackground = palette.inkPrimary,
            surface = palette.paperElevated,
            onSurface = palette.inkPrimary,
            surfaceVariant = palette.paperCard,
            onSurfaceVariant = palette.inkSecondary,
            outline = palette.hairlineBorder,
            outlineVariant = palette.ruleLine
        )
    } else {
        lightColorScheme(
            primary = palette.accentStamp,
            onPrimary = Color.White,
            primaryContainer = palette.accentStampSoft,
            onPrimaryContainer = palette.inkPrimary,
            secondary = palette.inkSecondary,
            onSecondary = palette.paperElevated,
            secondaryContainer = palette.paperCard,
            onSecondaryContainer = palette.inkPrimary,
            background = palette.paperBase,
            onBackground = palette.inkPrimary,
            surface = palette.paperElevated,
            onSurface = palette.inkPrimary,
            surfaceVariant = palette.paperCard,
            onSurfaceVariant = palette.inkSecondary,
            outline = palette.hairlineBorder,
            outlineVariant = palette.ruleLine
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !palette.isDark
                controller.isAppearanceLightNavigationBars = !palette.isDark
            }
        }
    }

    CompositionLocalProvider(LocalPaperPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = KertasTypography,
            shapes = KertasShapes,
            content = content
        )
    }
}
