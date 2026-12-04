package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.model.AppThemeMode

// Forge Fitness Signature Palette (Obsidian Athletic + Electric Lime + Warm Terracotta)
val ElectricLime = Color(0xFFD4F95A)
val SoftLime = Color(0xFFECF9B8)
val ObsidianBg = Color(0xFF0C0E0D)
val ObsidianCard = Color(0xFF161917)
val ObsidianElevated = Color(0xFF1F2421)
val ObsidianBorder = Color(0xFF2B312D)

val OffWhiteBg = Color(0xFFF7F7F5)
val PureWhiteCard = Color(0xFFFFFFFF)
val WarmSurfaceVariant = Color(0xFFEDEDE9)
val CharcoalInk = Color(0xFF161616)
val MutedInkLight = Color(0xFF5D625E)
val MutedInkDark = Color(0xFF9AA39D)

val CoralAccent = Color(0xFFE06B47)
val ProteinBlue = Color(0xFF3B82F6)
val CarbsAmber = Color(0xFFF59E0B)
val FatEmerald = Color(0xFF34D399)
val DangerRed = Color(0xFFEF4444)

data class ForgeSemanticColors(
    val lime: Color,
    val onLime: Color,
    val coral: Color,
    val protein: Color,
    val carbs: Color,
    val fat: Color,
    val fiber: Color,
    val cardBorder: Color,
    val elevatedSurface: Color
)

val LocalForgeColors = staticCompositionLocalOf {
    ForgeSemanticColors(
        lime = ElectricLime,
        onLime = CharcoalInk,
        coral = CoralAccent,
        protein = ProteinBlue,
        carbs = CarbsAmber,
        fat = FatEmerald,
        fiber = Color(0xFF22C55E),
        cardBorder = ObsidianBorder,
        elevatedSurface = ObsidianElevated
    )
}

private val ForgeDarkColorScheme = darkColorScheme(
    primary = ElectricLime,
    onPrimary = CharcoalInk,
    primaryContainer = Color(0xFF2B3512),
    onPrimaryContainer = ElectricLime,
    secondary = CoralAccent,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF3A1E15),
    onSecondaryContainer = Color(0xFFFFB59D),
    tertiary = ProteinBlue,
    onTertiary = Color.White,
    background = ObsidianBg,
    onBackground = Color(0xFFF4F6F4),
    surface = ObsidianCard,
    onSurface = Color(0xFFF4F6F4),
    surfaceVariant = ObsidianElevated,
    onSurfaceVariant = MutedInkDark,
    outline = ObsidianBorder,
    error = DangerRed,
    onError = Color.White
)

private val ForgeLightColorScheme = lightColorScheme(
    primary = CharcoalInk,
    onPrimary = ElectricLime,
    primaryContainer = SoftLime,
    onPrimaryContainer = CharcoalInk,
    secondary = CoralAccent,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFCE8E0),
    onSecondaryContainer = Color(0xFF7C2D12),
    tertiary = ProteinBlue,
    onTertiary = Color.White,
    background = OffWhiteBg,
    onBackground = CharcoalInk,
    surface = PureWhiteCard,
    onSurface = CharcoalInk,
    surfaceVariant = WarmSurfaceVariant,
    onSurfaceVariant = MutedInkLight,
    outline = Color(0xFFDCDFD9),
    error = DangerRed,
    onError = Color.White
)

val ForgeShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun ForgeFitnessTheme(
    themeMode: AppThemeMode = AppThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val colorScheme = if (isDark) ForgeDarkColorScheme else ForgeLightColorScheme
    val semanticColors = if (isDark) {
        ForgeSemanticColors(
            lime = ElectricLime,
            onLime = CharcoalInk,
            coral = CoralAccent,
            protein = ProteinBlue,
            carbs = CarbsAmber,
            fat = FatEmerald,
            fiber = Color(0xFF22C55E),
            cardBorder = ObsidianBorder,
            elevatedSurface = ObsidianElevated
        )
    } else {
        ForgeSemanticColors(
            lime = ElectricLime,
            onLime = CharcoalInk,
            coral = CoralAccent,
            protein = ProteinBlue,
            carbs = Color(0xFFD97706),
            fat = Color(0xFF059669),
            fiber = Color(0xFF16A34A),
            cardBorder = Color(0xFFE3E5DF),
            elevatedSurface = Color(0xFFF0F1EC)
        )
    }

    CompositionLocalProvider(LocalForgeColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ForgeTypography,
            shapes = ForgeShapes,
            content = content
        )
    }
}
