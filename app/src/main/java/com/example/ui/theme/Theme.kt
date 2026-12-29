package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val JardinLightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = MintSoft,
    onPrimaryContainer = ForestDeep,
    secondary = Terracotta,
    onSecondary = Color.White,
    secondaryContainer = TerracottaSoft,
    onSecondaryContainer = Color(0xFF5D2612),
    tertiary = ForestMid,
    onTertiary = Color.White,
    tertiaryContainer = MintWash,
    onTertiaryContainer = ForestDeep,
    background = CanvasLight,
    onBackground = InkPrimary,
    surface = SurfaceWhite,
    onSurface = InkPrimary,
    surfaceVariant = SurfaceMuted,
    onSurfaceVariant = InkSecondary,
    outline = OutlineSubtle,
    outlineVariant = OutlineStrong,
    error = DangerRed,
    onError = Color.White,
    errorContainer = DangerSoft,
    onErrorContainer = Color(0xFF690E0E),
)

private val JardinDarkColorScheme = darkColorScheme(
    primary = MintGlow,
    onPrimary = ForestDeep,
    primaryContainer = ForestMid,
    onPrimaryContainer = MintSoft,
    secondary = Color(0xFFE99F80),
    onSecondary = Color(0xFF471B0A),
    secondaryContainer = Color(0xFF5B2814),
    onSecondaryContainer = TerracottaSoft,
    tertiary = EmeraldBright,
    onTertiary = Color.White,
    background = CanvasDark,
    onBackground = InkDarkPrimary,
    surface = SurfaceDark,
    onSurface = InkDarkPrimary,
    surfaceVariant = SurfaceDarkElevated,
    onSurfaceVariant = InkDarkSecondary,
    outline = OutlineDark,
    outlineVariant = Color(0xFF335F49),
    error = Color(0xFFFF8F8F),
    onError = Color(0xFF4A0A0A),
    errorContainer = Color(0xFF631818),
    onErrorContainer = DangerSoft,
)

val JardinShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun JardinProTheme(
    isArabic: Boolean = false,
    darkTheme: Boolean = false, // Light green & white identity by default as requested
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) JardinDarkColorScheme else JardinLightColorScheme
    val layoutDirection = if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr
    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildJardinTypography(isArabic),
            shapes = JardinShapes,
            content = content,
        )
    }
}
