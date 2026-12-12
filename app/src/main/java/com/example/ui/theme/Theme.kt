package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

@Immutable
data class AppStyleSpec(
    val style: AppUiStyle,
    val isDark: Boolean,
    val cardCornerRadius: Dp,
    val innerCornerRadius: Dp,
    val pillCornerRadius: Dp,
    val chipCornerRadius: Dp,
    val buttonCornerRadius: Dp,
    val fabCornerRadius: Dp,
    val dialogCornerRadius: Dp,
    val cardBorderWidth: Dp,
    val cardBorderAlpha: Float,
    val highContrastBorders: Boolean,
    val hardOffsetShadowDp: Dp,
    val useNeumorphism: Boolean,
    val neumorphicLightShadow: Color,
    val neumorphicDarkShadow: Color,
    val neumorphicBlurDp: Dp,
    val neumorphicOffsetDp: Dp,
    val useLiquidGlass: Boolean,
    val glassTopAlpha: Float,
    val glassBottomAlpha: Float,
    val glassSpecularAlpha: Float,
    val cardPaddingHorizontal: Dp,
    val cardPaddingVertical: Dp,
    val listItemSpacing: Dp,
    val screenHorizontalPadding: Dp,
    val progressBarHeight: Dp,
    val sharpProgressEnds: Boolean,
    val framedProgressBar: Boolean,
    val insetProgressBar: Boolean,
    val glossyProgressBar: Boolean,
    val ringStrokeWidth: Dp,
    val sharpChartLines: Boolean,
    val squareChartMarkers: Boolean,
    val uppercaseHeaders: Boolean,
    val topBarDividerThickness: Dp,
    val accentSpineWidth: Dp,
    val sharpAccentSpine: Boolean
)

fun buildStyleSpec(style: AppUiStyle, isDark: Boolean): AppStyleSpec = when (style) {
    AppUiStyle.NEUMORPHISM -> AppStyleSpec(
        style = style,
        isDark = isDark,
        cardCornerRadius = 20.dp,
        innerCornerRadius = 15.dp,
        pillCornerRadius = 16.dp,
        chipCornerRadius = 20.dp,
        buttonCornerRadius = 16.dp,
        fabCornerRadius = 18.dp,
        dialogCornerRadius = 24.dp,
        cardBorderWidth = 0.75.dp,
        cardBorderAlpha = if (isDark) 0.14f else 0.55f,
        highContrastBorders = false,
        hardOffsetShadowDp = 0.dp,
        useNeumorphism = true,
        neumorphicLightShadow = if (isDark) Color.White.copy(alpha = 0.085f) else Color.White.copy(alpha = 0.92f),
        neumorphicDarkShadow = if (isDark) Color.Black.copy(alpha = 0.72f) else Color(0xFF98A4B3).copy(alpha = 0.44f),
        neumorphicBlurDp = 10.dp,
        neumorphicOffsetDp = 4.5.dp,
        useLiquidGlass = false,
        glassTopAlpha = 1f,
        glassBottomAlpha = 1f,
        glassSpecularAlpha = 0f,
        cardPaddingHorizontal = 19.dp,
        cardPaddingVertical = 18.dp,
        listItemSpacing = 18.dp,
        screenHorizontalPadding = 18.dp,
        progressBarHeight = 8.dp,
        sharpProgressEnds = false,
        framedProgressBar = false,
        insetProgressBar = true,
        glossyProgressBar = false,
        ringStrokeWidth = 7.dp,
        sharpChartLines = false,
        squareChartMarkers = false,
        uppercaseHeaders = false,
        topBarDividerThickness = 0.dp,
        accentSpineWidth = 4.dp,
        sharpAccentSpine = false
    )

    AppUiStyle.NEOBRUTALISM -> AppStyleSpec(
        style = style,
        isDark = isDark,
        cardCornerRadius = 4.dp,
        innerCornerRadius = 2.dp,
        pillCornerRadius = 2.dp,
        chipCornerRadius = 2.dp,
        buttonCornerRadius = 2.dp,
        fabCornerRadius = 4.dp,
        dialogCornerRadius = 4.dp,
        cardBorderWidth = 2.dp,
        cardBorderAlpha = 1f,
        highContrastBorders = true,
        hardOffsetShadowDp = 4.dp,
        useNeumorphism = false,
        neumorphicLightShadow = Color.Transparent,
        neumorphicDarkShadow = Color.Transparent,
        neumorphicBlurDp = 0.dp,
        neumorphicOffsetDp = 0.dp,
        useLiquidGlass = false,
        glassTopAlpha = 1f,
        glassBottomAlpha = 1f,
        glassSpecularAlpha = 0f,
        cardPaddingHorizontal = 16.dp,
        cardPaddingVertical = 15.dp,
        listItemSpacing = 14.dp,
        screenHorizontalPadding = 16.dp,
        progressBarHeight = 10.dp,
        sharpProgressEnds = true,
        framedProgressBar = true,
        insetProgressBar = false,
        glossyProgressBar = false,
        ringStrokeWidth = 8.dp,
        sharpChartLines = true,
        squareChartMarkers = true,
        uppercaseHeaders = true,
        topBarDividerThickness = 2.dp,
        accentSpineWidth = 5.dp,
        sharpAccentSpine = true
    )

    AppUiStyle.FLAT_M3 -> AppStyleSpec(
        style = style,
        isDark = isDark,
        cardCornerRadius = 16.dp,
        innerCornerRadius = 12.dp,
        pillCornerRadius = 8.dp,
        chipCornerRadius = 10.dp,
        buttonCornerRadius = 12.dp,
        fabCornerRadius = 16.dp,
        dialogCornerRadius = 24.dp,
        cardBorderWidth = 1.dp,
        cardBorderAlpha = 0.85f,
        highContrastBorders = false,
        hardOffsetShadowDp = 0.dp,
        useNeumorphism = false,
        neumorphicLightShadow = Color.Transparent,
        neumorphicDarkShadow = Color.Transparent,
        neumorphicBlurDp = 0.dp,
        neumorphicOffsetDp = 0.dp,
        useLiquidGlass = false,
        glassTopAlpha = 1f,
        glassBottomAlpha = 1f,
        glassSpecularAlpha = 0f,
        cardPaddingHorizontal = 18.dp,
        cardPaddingVertical = 16.dp,
        listItemSpacing = 12.dp,
        screenHorizontalPadding = 16.dp,
        progressBarHeight = 6.dp,
        sharpProgressEnds = false,
        framedProgressBar = false,
        insetProgressBar = false,
        glossyProgressBar = false,
        ringStrokeWidth = 6.5.dp,
        sharpChartLines = false,
        squareChartMarkers = false,
        uppercaseHeaders = false,
        topBarDividerThickness = 1.dp,
        accentSpineWidth = 3.5.dp,
        sharpAccentSpine = false
    )

    AppUiStyle.LIQUID_M3 -> AppStyleSpec(
        style = style,
        isDark = isDark,
        cardCornerRadius = 24.dp,
        innerCornerRadius = 16.dp,
        pillCornerRadius = 20.dp,
        chipCornerRadius = 22.dp,
        buttonCornerRadius = 18.dp,
        fabCornerRadius = 22.dp,
        dialogCornerRadius = 28.dp,
        cardBorderWidth = 1.5.dp,
        cardBorderAlpha = 1f,
        highContrastBorders = false,
        hardOffsetShadowDp = 0.dp,
        useNeumorphism = false,
        neumorphicLightShadow = Color.Transparent,
        neumorphicDarkShadow = Color.Transparent,
        neumorphicBlurDp = 0.dp,
        neumorphicOffsetDp = 0.dp,
        useLiquidGlass = true,
        glassTopAlpha = if (isDark) 0.56f else 0.78f,
        glassBottomAlpha = if (isDark) 0.36f else 0.56f,
        glassSpecularAlpha = if (isDark) 0.36f else 0.88f,
        cardPaddingHorizontal = 20.dp,
        cardPaddingVertical = 18.dp,
        listItemSpacing = 14.dp,
        screenHorizontalPadding = 16.dp,
        progressBarHeight = 8.dp,
        sharpProgressEnds = false,
        framedProgressBar = false,
        insetProgressBar = false,
        glossyProgressBar = true,
        ringStrokeWidth = 7.dp,
        sharpChartLines = false,
        squareChartMarkers = false,
        uppercaseHeaders = false,
        topBarDividerThickness = 0.dp,
        accentSpineWidth = 4.dp,
        sharpAccentSpine = false
    )
}

fun buildShapes(spec: AppStyleSpec): Shapes = Shapes(
    extraSmall = RoundedCornerShape(spec.pillCornerRadius),
    small = RoundedCornerShape(spec.buttonCornerRadius),
    medium = RoundedCornerShape(spec.cardCornerRadius),
    large = RoundedCornerShape(spec.dialogCornerRadius),
    extraLarge = RoundedCornerShape(spec.dialogCornerRadius)
)

val LocalSemanticColors = staticCompositionLocalOf { LightSemanticColors }
val LocalStyleSpec = staticCompositionLocalOf { buildStyleSpec(AppUiStyle.FLAT_M3, isDark = false) }

val AppShapes = buildShapes(buildStyleSpec(AppUiStyle.FLAT_M3, isDark = false))

@Composable
fun AcademicGraphTheme(
    themeConfig: ThemeConfig = ThemeConfig(),
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val effectiveDark = resolveEffectiveDark(themeConfig.themeMode, systemDark)
    val colorScheme = buildColorScheme(themeConfig, systemDark)
    val semanticColors = if (effectiveDark) DarkSemanticColors else LightSemanticColors
    val styleSpec = buildStyleSpec(themeConfig.uiStyle, effectiveDark)
    val typography = buildTypography(themeConfig.uiStyle)
    val shapes = buildShapes(styleSpec)

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !effectiveDark
                controller.isAppearanceLightNavigationBars = !effectiveDark
            }
        }
    }

    CompositionLocalProvider(
        LocalSemanticColors provides semanticColors,
        LocalStyleSpec provides styleSpec
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = shapes,
            content = content
        )
    }
}
