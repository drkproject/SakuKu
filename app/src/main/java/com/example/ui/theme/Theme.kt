package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.data.model.AccentPalette
import com.example.data.model.ThemeMode

@Immutable
data class SakuKuExtendedColors(
    val primaryDark: Color,
    val primaryLight: Color,
    val todayBg: Color,
    val todayText: Color,
    val todayBorder: Color,
    val border: Color,
    val muted: Color,
    val card: Color,
    val bg: Color,
    val isDark: Boolean
)

val LocalSakuKuColors = staticCompositionLocalOf {
    SakuKuExtendedColors(
        primaryDark = Color(0xFF0A4D3F),
        primaryLight = Color(0xFFE6F2EF),
        todayBg = Color(0xFFEDF7F4),
        todayText = Color(0xFF0F6856),
        todayBorder = Color(0xFF9FD0C4),
        border = LightBorder,
        muted = LightMuted,
        card = LightSurface,
        bg = LightBackground,
        isDark = false
    )
}

@Composable
fun SakuKuTheme(
    themeMode: ThemeMode = ThemeMode.LIGHT,
    accentId: String = "teal",
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val isDark = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.AUTO -> systemDark
    }

    val palette = AccentPalette.findById(accentId)

    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = palette.primary,
            onPrimary = Color.White,
            primaryContainer = Color(0x1FFFFFFF),
            onPrimaryContainer = palette.todayTextDark,
            secondary = palette.todayTextDark,
            onSecondary = DarkBackground,
            background = DarkBackground,
            onBackground = DarkText,
            surface = DarkSurface,
            onSurface = DarkText,
            surfaceVariant = DarkSurfaceVariant,
            onSurfaceVariant = DarkMuted,
            outline = DarkBorder,
            outlineVariant = DarkBorder,
            error = Color(0xFFFCA5A5),
            onError = Color(0xFF7F1D1D)
        )
    } else {
        lightColorScheme(
            primary = palette.primary,
            onPrimary = Color.White,
            primaryContainer = palette.light,
            onPrimaryContainer = palette.primary,
            secondary = palette.dark,
            onSecondary = Color.White,
            background = LightBackground,
            onBackground = LightText,
            surface = LightSurface,
            onSurface = LightText,
            surfaceVariant = LightSurfaceVariant,
            onSurfaceVariant = LightMuted,
            outline = LightBorder,
            outlineVariant = LightBorder,
            error = StatusDangerRed,
            onError = Color.White
        )
    }

    val extended = if (isDark) {
        SakuKuExtendedColors(
            primaryDark = palette.dark,
            primaryLight = Color(0x1FFFFFFF),
            todayBg = palette.todayBgDark,
            todayText = palette.todayTextDark,
            todayBorder = palette.todayBorderDark,
            border = DarkBorder,
            muted = DarkMuted,
            card = DarkSurface,
            bg = DarkBackground,
            isDark = true
        )
    } else {
        SakuKuExtendedColors(
            primaryDark = palette.dark,
            primaryLight = palette.light,
            todayBg = palette.todayBgLight,
            todayText = palette.todayTextLight,
            todayBorder = palette.todayBorderLight,
            border = LightBorder,
            muted = LightMuted,
            card = LightSurface,
            bg = LightBackground,
            isDark = false
        )
    }

    CompositionLocalProvider(LocalSakuKuColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
