package com.example.ui.theme

import android.content.Context
import androidx.compose.ui.graphics.Color

enum class AppUiStyle(
    val id: String,
    val label: String,
    val audience: String,
    val tagline: String
) {
    NEUMORPHISM(
        id = "neumorphism",
        label = "Neumorphism",
        audience = "Soft Tactile UI",
        tagline = "Extruded matte surfaces with dual light & shade"
    ),
    NEOBRUTALISM(
        id = "neobrutalism",
        label = "Neobrutalism",
        audience = "Bold Raw Print",
        tagline = "Heavy ink outlines, zero-blur offset shadows & raw type"
    ),
    FLAT_M3(
        id = "flat_m3",
        label = "Flat Material 3",
        audience = "Clean Tonal M3",
        tagline = "Crisp Material 3 tonal layers, hairline dividers & clarity"
    ),
    LIQUID_M3(
        id = "liquid_m3",
        label = "Liquid Material 3",
        audience = "Fluid Glass M3",
        tagline = "Translucent glass layers, specular rim light & soft glow"
    );

    companion object {
        fun fromId(id: String?): AppUiStyle =
            entries.firstOrNull { it.id == id } ?: FLAT_M3
    }
}

enum class AppThemeMode(
    val id: String,
    val label: String,
    val subtitle: String,
    val isDark: Boolean?,
    val previewCanvas: Color,
    val previewSurface: Color,
    val previewInk: Color
) {
    SYSTEM(
        id = "system",
        label = "System",
        subtitle = "Follow device",
        isDark = null,
        previewCanvas = Color(0xFFEBEAE6),
        previewSurface = Color(0xFFFFFFFF),
        previewInk = Color(0xFF1A1A18)
    ),
    PAPER_LIGHT(
        id = "paper_light",
        label = "Paper Light",
        subtitle = "Crisp alabaster",
        isDark = false,
        previewCanvas = Color(0xFFF6F6F3),
        previewSurface = Color(0xFFFFFFFF),
        previewInk = Color(0xFF141413)
    ),
    WARM_SEPIA(
        id = "warm_sepia",
        label = "Warm Sepia",
        subtitle = "Archival parchment",
        isDark = false,
        previewCanvas = Color(0xFFF2ECE1),
        previewSurface = Color(0xFFFCF9F2),
        previewInk = Color(0xFF262019)
    ),
    OBSIDIAN_DARK(
        id = "obsidian_dark",
        label = "Obsidian",
        subtitle = "Refined graphite",
        isDark = true,
        previewCanvas = Color(0xFF111214),
        previewSurface = Color(0xFF191B1F),
        previewInk = Color(0xFFF3F3F1)
    ),
    MIDNIGHT_SLATE(
        id = "midnight_slate",
        label = "Midnight",
        subtitle = "Deep cool slate",
        isDark = true,
        previewCanvas = Color(0xFF0C121B),
        previewSurface = Color(0xFF141D2B),
        previewInk = Color(0xFFEFF4FA)
    ),
    AMOLED_PITCH(
        id = "amoled_pitch",
        label = "AMOLED",
        subtitle = "True OLED black",
        isDark = true,
        previewCanvas = Color(0xFF000000),
        previewSurface = Color(0xFF101113),
        previewInk = Color(0xFFFAFAFA)
    );

    companion object {
        fun fromId(id: String?): AppThemeMode =
            entries.firstOrNull { it.id == id } ?: SYSTEM
    }
}

enum class AccentPreset(
    val id: String,
    val label: String,
    val lightPrimary: Color,
    val darkPrimary: Color,
    val lightSecondary: Color,
    val darkSecondary: Color
) {
    FOREST_EMERALD(
        id = "forest_emerald",
        label = "Forest",
        lightPrimary = Color(0xFF1B7A56),
        darkPrimary = Color(0xFF4ADE80),
        lightSecondary = Color(0xFF0F766E),
        darkSecondary = Color(0xFF2DD4BF)
    ),
    TERRACOTTA(
        id = "terracotta",
        label = "Terracotta",
        lightPrimary = Color(0xFFC2522D),
        darkPrimary = Color(0xFFFB923C),
        lightSecondary = Color(0xFFB4690E),
        darkSecondary = Color(0xFFFBBF24)
    ),
    COBALT_INK(
        id = "cobalt_ink",
        label = "Cobalt Ink",
        lightPrimary = Color(0xFF2557A7),
        darkPrimary = Color(0xFF60A5FA),
        lightSecondary = Color(0xFF0E7490),
        darkSecondary = Color(0xFF38BDF8)
    ),
    OCHRE_AMBER(
        id = "ochre_amber",
        label = "Ochre",
        lightPrimary = Color(0xFFB4690E),
        darkPrimary = Color(0xFFFBBF24),
        lightSecondary = Color(0xFF9A3412),
        darkSecondary = Color(0xFFFB923C)
    ),
    OXFORD_PLUM(
        id = "oxford_plum",
        label = "Oxford Plum",
        lightPrimary = Color(0xFF8F2D56),
        darkPrimary = Color(0xFFF472B6),
        lightSecondary = Color(0xFF6D28D9),
        darkSecondary = Color(0xFFC084FC)
    ),
    STUDIO_TEAL(
        id = "studio_teal",
        label = "Studio Teal",
        lightPrimary = Color(0xFF0F766E),
        darkPrimary = Color(0xFF2DD4BF),
        lightSecondary = Color(0xFF1D4ED8),
        darkSecondary = Color(0xFF60A5FA)
    ),
    MONOCHROME(
        id = "monochrome",
        label = "Monochrome",
        lightPrimary = Color(0xFF18181B),
        darkPrimary = Color(0xFFE4E4E7),
        lightSecondary = Color(0xFF52525B),
        darkSecondary = Color(0xFFA1A1AA)
    ),
    CUSTOM(
        id = "custom",
        label = "Custom",
        lightPrimary = Color(0xFF1B7A56),
        darkPrimary = Color(0xFF4ADE80),
        lightSecondary = Color(0xFF0F766E),
        darkSecondary = Color(0xFF2DD4BF)
    );

    companion object {
        fun fromId(id: String?): AccentPreset =
            entries.firstOrNull { it.id == id } ?: FOREST_EMERALD
    }
}

data class ThemeConfig(
    val uiStyle: AppUiStyle = AppUiStyle.FLAT_M3,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val accentPreset: AccentPreset = AccentPreset.FOREST_EMERALD,
    val customAccentHex: String = "#1B7A56"
)

class ThemePreferencesManager(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): ThemeConfig {
        val style = AppUiStyle.fromId(prefs.getString(KEY_UI_STYLE, AppUiStyle.FLAT_M3.id))
        val mode = AppThemeMode.fromId(prefs.getString(KEY_THEME_MODE, AppThemeMode.SYSTEM.id))
        val accent = AccentPreset.fromId(prefs.getString(KEY_ACCENT_PRESET, AccentPreset.FOREST_EMERALD.id))
        val customHex = prefs.getString(KEY_CUSTOM_ACCENT_HEX, "#1B7A56") ?: "#1B7A56"
        return ThemeConfig(
            uiStyle = style,
            themeMode = mode,
            accentPreset = accent,
            customAccentHex = customHex
        )
    }

    fun saveUiStyle(style: AppUiStyle) {
        prefs.edit().putString(KEY_UI_STYLE, style.id).apply()
    }

    fun saveThemeMode(mode: AppThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, mode.id).apply()
    }

    fun saveAccentPreset(preset: AccentPreset) {
        prefs.edit().putString(KEY_ACCENT_PRESET, preset.id).apply()
    }

    fun saveCustomAccentHex(hex: String) {
        prefs.edit()
            .putString(KEY_CUSTOM_ACCENT_HEX, hex)
            .putString(KEY_ACCENT_PRESET, AccentPreset.CUSTOM.id)
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "academic_graph_theme_prefs"
        private const val KEY_UI_STYLE = "ui_style"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_ACCENT_PRESET = "accent_preset"
        private const val KEY_CUSTOM_ACCENT_HEX = "custom_accent_hex"
    }
}
