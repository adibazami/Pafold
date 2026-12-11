package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.model.PaperTone

@Immutable
data class PaperPalette(
    val paperBase: Color,
    val paperElevated: Color,
    val paperCard: Color,
    val inkPrimary: Color,
    val inkSecondary: Color,
    val inkMuted: Color,
    val accentStamp: Color,
    val accentStampSoft: Color,
    val ruleLine: Color,
    val marginLine: Color,
    val hairlineBorder: Color,
    val isDark: Boolean
)

val CreamPaperPalette = PaperPalette(
    paperBase = Color(0xFFF6F1E7),
    paperElevated = Color(0xFFFCF8F0),
    paperCard = Color(0xFFEEE6D7),
    inkPrimary = Color(0xFF1F1D1A),
    inkSecondary = Color(0xFF534E46),
    inkMuted = Color(0xFF8C8477),
    accentStamp = Color(0xFFB84A39),
    accentStampSoft = Color(0x22B84A39),
    ruleLine = Color(0x388BA3B8),
    marginLine = Color(0x45C66454),
    hairlineBorder = Color(0xFFDCD2C0),
    isDark = false
)

val CottonPaperPalette = PaperPalette(
    paperBase = Color(0xFFFAF9F6),
    paperElevated = Color(0xFFFFFFFF),
    paperCard = Color(0xFFF1EFEA),
    inkPrimary = Color(0xFF181A1F),
    inkSecondary = Color(0xFF4F5560),
    inkMuted = Color(0xFF8A909B),
    accentStamp = Color(0xFF2B5B84),
    accentStampSoft = Color(0x1F2B5B84),
    ruleLine = Color(0x337694B2),
    marginLine = Color(0x40C96A6B),
    hairlineBorder = Color(0xFFE0DDD5),
    isDark = false
)

val KraftPaperPalette = PaperPalette(
    paperBase = Color(0xFFE7D7BC),
    paperElevated = Color(0xFFEEE1CA),
    paperCard = Color(0xFFDBC6A4),
    inkPrimary = Color(0xFF261E16),
    inkSecondary = Color(0xFF594A39),
    inkMuted = Color(0xFF87735B),
    accentStamp = Color(0xFF8C3B2B),
    accentStampSoft = Color(0x248C3B2B),
    ruleLine = Color(0x386F5B42),
    marginLine = Color(0x4A994635),
    hairlineBorder = Color(0xFFCBB48F),
    isDark = false
)

val CharcoalPaperPalette = PaperPalette(
    paperBase = Color(0xFF1B1A18),
    paperElevated = Color(0xFF24221F),
    paperCard = Color(0xFF2C2925),
    inkPrimary = Color(0xFFF0EAE0),
    inkSecondary = Color(0xFFB8AFA1),
    inkMuted = Color(0xFF7D7568),
    accentStamp = Color(0xFFD98A6C),
    accentStampSoft = Color(0x2BD98A6C),
    ruleLine = Color(0x29877F73),
    marginLine = Color(0x42D98A6C),
    hairlineBorder = Color(0xFF39352F),
    isDark = true
)

fun paletteForTone(tone: PaperTone): PaperPalette = when (tone) {
    PaperTone.CREAM -> CreamPaperPalette
    PaperTone.COTTON -> CottonPaperPalette
    PaperTone.KRAFT -> KraftPaperPalette
    PaperTone.CHARCOAL -> CharcoalPaperPalette
}
