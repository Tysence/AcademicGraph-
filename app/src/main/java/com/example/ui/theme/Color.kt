package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance

// Semantic Colors (Light & Dark balanced)
data class SemanticColors(
    val success: Color,
    val successContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val danger: Color,
    val dangerContainer: Color,
    val info: Color,
    val infoContainer: Color
)

val LightSemanticColors = SemanticColors(
    success = Color(0xFF15803D),
    successContainer = Color(0xFFE6F4EC),
    warning = Color(0xFFB45309),
    warningContainer = Color(0xFFFEF3C7),
    danger = Color(0xFFBE123C),
    dangerContainer = Color(0xFFFFE4E8),
    info = Color(0xFF1D4ED8),
    infoContainer = Color(0xFFE6EFFD)
)

val DarkSemanticColors = SemanticColors(
    success = Color(0xFF4ADE80),
    successContainer = Color(0xFF113320),
    warning = Color(0xFFFBBF24),
    warningContainer = Color(0xFF3A280A),
    danger = Color(0xFFFB7185),
    dangerContainer = Color(0xFF3D121E),
    info = Color(0xFF60A5FA),
    infoContainer = Color(0xFF132645)
)

private data class BaseSurfacePalette(
    val background: Color,
    val onBackground: Color,
    val surface: Color,
    val onSurface: Color,
    val surfaceVariant: Color,
    val onSurfaceVariant: Color,
    val surfaceContainerLow: Color,
    val surfaceContainer: Color,
    val surfaceContainerHigh: Color,
    val outline: Color,
    val outlineVariant: Color,
    val error: Color,
    val onError: Color,
    val errorContainer: Color,
    val onErrorContainer: Color
)

private val PaperLightBase = BaseSurfacePalette(
    background = Color(0xFFF6F6F3),
    onBackground = Color(0xFF141413),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF141413),
    surfaceVariant = Color(0xFFECEBE6),
    onSurfaceVariant = Color(0xFF5D5C57),
    surfaceContainerLow = Color(0xFFFAF9F6),
    surfaceContainer = Color(0xFFF1F0EC),
    surfaceContainerHigh = Color(0xFFE8E6E0),
    outline = Color(0xFFC9C7BF),
    outlineVariant = Color(0xFFE3E1DA),
    error = Color(0xFFBE123C),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFE4E8),
    onErrorContainer = Color(0xFF690720)
)

private val WarmSepiaBase = BaseSurfacePalette(
    background = Color(0xFFF2ECE1),
    onBackground = Color(0xFF241E18),
    surface = Color(0xFFFCF9F2),
    onSurface = Color(0xFF241E18),
    surfaceVariant = Color(0xFFE7DFD0),
    onSurfaceVariant = Color(0xFF63584B),
    surfaceContainerLow = Color(0xFFF7F3EA),
    surfaceContainer = Color(0xFFEDE6D9),
    surfaceContainerHigh = Color(0xFFE2D9C8),
    outline = Color(0xFFC5B9A5),
    outlineVariant = Color(0xFFDFD5C5),
    error = Color(0xFFB42318),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFCE6E4),
    onErrorContainer = Color(0xFF5E120C)
)

private val ObsidianDarkBase = BaseSurfacePalette(
    background = Color(0xFF111214),
    onBackground = Color(0xFFF2F2EF),
    surface = Color(0xFF181A1E),
    onSurface = Color(0xFFF2F2EF),
    surfaceVariant = Color(0xFF24272D),
    onSurfaceVariant = Color(0xFF9EA2AB),
    surfaceContainerLow = Color(0xFF15171A),
    surfaceContainer = Color(0xFF1E2126),
    surfaceContainerHigh = Color(0xFF282C33),
    outline = Color(0xFF424752),
    outlineVariant = Color(0xFF2B2F37),
    error = Color(0xFFFB7185),
    onError = Color(0xFF3B0914),
    errorContainer = Color(0xFF4C1120),
    onErrorContainer = Color(0xFFFFD9DF)
)

private val MidnightSlateBase = BaseSurfacePalette(
    background = Color(0xFF0C121B),
    onBackground = Color(0xFFEFF4FA),
    surface = Color(0xFF141D2B),
    onSurface = Color(0xFFEFF4FA),
    surfaceVariant = Color(0xFF1E2A3D),
    onSurfaceVariant = Color(0xFF94A3B8),
    surfaceContainerLow = Color(0xFF101824),
    surfaceContainer = Color(0xFF192435),
    surfaceContainerHigh = Color(0xFF233147),
    outline = Color(0xFF3E4E68),
    outlineVariant = Color(0xFF243247),
    error = Color(0xFFFB7185),
    onError = Color(0xFF3B0914),
    errorContainer = Color(0xFF4C1120),
    onErrorContainer = Color(0xFFFFD9DF)
)

private val AmoledPitchBase = BaseSurfacePalette(
    background = Color(0xFF000000),
    onBackground = Color(0xFFFAFAFA),
    surface = Color(0xFF0F1012),
    onSurface = Color(0xFFFAFAFA),
    surfaceVariant = Color(0xFF1C1E22),
    onSurfaceVariant = Color(0xFF9A9EA6),
    surfaceContainerLow = Color(0xFF0A0B0C),
    surfaceContainer = Color(0xFF141619),
    surfaceContainerHigh = Color(0xFF1F2227),
    outline = Color(0xFF3B3F47),
    outlineVariant = Color(0xFF22252A),
    error = Color(0xFFFB7185),
    onError = Color(0xFF3B0914),
    errorContainer = Color(0xFF4C1120),
    onErrorContainer = Color(0xFFFFD9DF)
)

fun parseHexColorOrNull(hex: String): Color? {
    return try {
        val clean = hex.trim().removePrefix("#")
        if (clean.length == 6 && clean.all { it.isDigit() || it.lowercaseChar() in 'a'..'f' }) {
            Color(android.graphics.Color.parseColor("#$clean"))
        } else {
            null
        }
    } catch (_: Exception) {
        null
    }
}

fun Color.toHexString(): String {
    val r = (red * 255).toInt().coerceIn(0, 255)
    val g = (green * 255).toInt().coerceIn(0, 255)
    val b = (blue * 255).toInt().coerceIn(0, 255)
    return String.format("#%02X%02X%02X", r, g, b)
}

fun resolveEffectiveDark(mode: AppThemeMode, systemIsDark: Boolean): Boolean {
    return mode.isDark ?: systemIsDark
}

fun buildColorScheme(config: ThemeConfig, systemIsDark: Boolean): ColorScheme {
    val isDark = resolveEffectiveDark(config.themeMode, systemIsDark)
    val base = when (config.themeMode) {
        AppThemeMode.SYSTEM -> if (systemIsDark) ObsidianDarkBase else PaperLightBase
        AppThemeMode.PAPER_LIGHT -> PaperLightBase
        AppThemeMode.WARM_SEPIA -> WarmSepiaBase
        AppThemeMode.OBSIDIAN_DARK -> ObsidianDarkBase
        AppThemeMode.MIDNIGHT_SLATE -> MidnightSlateBase
        AppThemeMode.AMOLED_PITCH -> AmoledPitchBase
    }

    val rawAccent = if (config.accentPreset == AccentPreset.CUSTOM) {
        parseHexColorOrNull(config.customAccentHex) ?: AccentPreset.FOREST_EMERALD.lightPrimary
    } else {
        if (isDark) config.accentPreset.darkPrimary else config.accentPreset.lightPrimary
    }

    // Ensure custom accent remains vibrant and legible in both dark and light modes
    val primary = if (config.accentPreset == AccentPreset.CUSTOM) {
        if (isDark) {
            if (rawAccent.luminance() < 0.25f) lerp(rawAccent, Color.White, 0.42f) else rawAccent
        } else {
            if (rawAccent.luminance() > 0.65f) lerp(rawAccent, Color.Black, 0.35f) else rawAccent
        }
    } else {
        rawAccent
    }

    val onPrimary = if (primary.luminance() > 0.45f) Color(0xFF111214) else Color(0xFFFFFFFF)

    val primaryContainer = if (isDark) {
        lerp(base.surface, primary, 0.24f)
    } else {
        lerp(base.surface, primary, 0.13f)
    }

    val onPrimaryContainer = if (isDark) {
        lerp(primary, Color.White, 0.68f)
    } else {
        lerp(primary, Color.Black, 0.38f)
    }

    val secondary = if (config.accentPreset == AccentPreset.CUSTOM) {
        lerp(primary, if (isDark) Color(0xFF94A3B8) else Color(0xFF475569), 0.35f)
    } else {
        if (isDark) config.accentPreset.darkSecondary else config.accentPreset.lightSecondary
    }
    val onSecondary = if (secondary.luminance() > 0.45f) Color(0xFF111214) else Color(0xFFFFFFFF)
    val secondaryContainer = if (isDark) lerp(base.surface, secondary, 0.22f) else lerp(base.surface, secondary, 0.13f)
    val onSecondaryContainer = if (isDark) lerp(secondary, Color.White, 0.68f) else lerp(secondary, Color.Black, 0.38f)

    val tertiary = if (isDark) Color(0xFFFBBF24) else Color(0xFFB4690E)
    val onTertiary = if (isDark) Color(0xFF2E1A00) else Color(0xFFFFFFFF)
    val tertiaryContainer = if (isDark) Color(0xFF3A280A) else Color(0xFFFEF3C7)
    val onTertiaryContainer = if (isDark) Color(0xFFFDE68A) else Color(0xFF78350F)

    return if (isDark) {
        darkColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = primaryContainer,
            onPrimaryContainer = onPrimaryContainer,
            secondary = secondary,
            onSecondary = onSecondary,
            secondaryContainer = secondaryContainer,
            onSecondaryContainer = onSecondaryContainer,
            tertiary = tertiary,
            onTertiary = onTertiary,
            tertiaryContainer = tertiaryContainer,
            onTertiaryContainer = onTertiaryContainer,
            background = base.background,
            onBackground = base.onBackground,
            surface = base.surface,
            onSurface = base.onSurface,
            surfaceVariant = base.surfaceVariant,
            onSurfaceVariant = base.onSurfaceVariant,
            surfaceContainerLow = base.surfaceContainerLow,
            surfaceContainer = base.surfaceContainer,
            surfaceContainerHigh = base.surfaceContainerHigh,
            outline = base.outline,
            outlineVariant = base.outlineVariant,
            error = base.error,
            onError = base.onError,
            errorContainer = base.errorContainer,
            onErrorContainer = base.onErrorContainer
        )
    } else {
        lightColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = primaryContainer,
            onPrimaryContainer = onPrimaryContainer,
            secondary = secondary,
            onSecondary = onSecondary,
            secondaryContainer = secondaryContainer,
            onSecondaryContainer = onSecondaryContainer,
            tertiary = tertiary,
            onTertiary = onTertiary,
            tertiaryContainer = tertiaryContainer,
            onTertiaryContainer = onTertiaryContainer,
            background = base.background,
            onBackground = base.onBackground,
            surface = base.surface,
            onSurface = base.onSurface,
            surfaceVariant = base.surfaceVariant,
            onSurfaceVariant = base.onSurfaceVariant,
            surfaceContainerLow = base.surfaceContainerLow,
            surfaceContainer = base.surfaceContainer,
            surfaceContainerHigh = base.surfaceContainerHigh,
            outline = base.outline,
            outlineVariant = base.outlineVariant,
            error = base.error,
            onError = base.onError,
            errorContainer = base.errorContainer,
            onErrorContainer = base.onErrorContainer
        )
    }
}
