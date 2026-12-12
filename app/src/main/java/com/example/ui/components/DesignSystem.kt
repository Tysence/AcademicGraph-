package com.example.ui.components

import android.graphics.BlurMaskFilter
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AppUiStyle
import com.example.ui.theme.LocalStyleSpec
import com.example.ui.theme.MonoTypography

/**
 * Draws authentic dual-direction soft Neumorphic shadows (top-left highlight + bottom-right shade).
 */
fun Modifier.neumorphicShadows(
    lightShadow: Color,
    darkShadow: Color,
    cornerRadius: Dp,
    blurRadius: Dp = 10.dp,
    offset: Dp = 4.5.dp
): Modifier = this.drawBehind {
    val cornerPx = cornerRadius.toPx()
    val blurPx = blurRadius.toPx().coerceAtLeast(1f)
    val offsetPx = offset.toPx()

    drawIntoCanvas { canvas ->
        val lightPaint = Paint().apply {
            asFrameworkPaint().apply {
                isAntiAlias = true
                color = lightShadow.toArgb()
                maskFilter = BlurMaskFilter(blurPx, BlurMaskFilter.Blur.NORMAL)
            }
        }
        canvas.drawRoundRect(
            left = -offsetPx,
            top = -offsetPx,
            right = size.width - offsetPx,
            bottom = size.height - offsetPx,
            radiusX = cornerPx,
            radiusY = cornerPx,
            paint = lightPaint
        )

        val darkPaint = Paint().apply {
            asFrameworkPaint().apply {
                isAntiAlias = true
                color = darkShadow.toArgb()
                maskFilter = BlurMaskFilter(blurPx, BlurMaskFilter.Blur.NORMAL)
            }
        }
        canvas.drawRoundRect(
            left = offsetPx,
            top = offsetPx,
            right = size.width + offsetPx,
            bottom = size.height + offsetPx,
            radiusX = cornerPx,
            radiusY = cornerPx,
            paint = darkPaint
        )
    }
}

/**
 * Draws a translucent Liquid Glass surface with vertical frosted gradient fill,
 * inner top refraction sheen, and diagonal specular rim highlight.
 */
fun Modifier.liquidGlassDecoration(
    topColor: Color,
    bottomColor: Color,
    specularColor: Color,
    accentTint: Color,
    cornerRadius: Dp,
    borderWidth: Dp = 1.5.dp
): Modifier = this.drawBehind {
    val cr = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx())
    val strokePx = borderWidth.toPx()

    // 1. Translucent frosted glass body
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(topColor, bottomColor)
        ),
        cornerRadius = cr
    )

    // 2. Subtle top specular refraction sheen band
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                specularColor.copy(alpha = specularColor.alpha * 0.28f),
                Color.Transparent
            ),
            startY = 0f,
            endY = size.height * 0.36f
        ),
        cornerRadius = cr
    )

    // 3. Diagonal luminous specular rim highlight
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(
                specularColor,
                accentTint.copy(alpha = 0.26f),
                Color.Transparent,
                specularColor.copy(alpha = specularColor.alpha * 0.42f)
            ),
            start = Offset.Zero,
            end = Offset(size.width, size.height)
        ),
        cornerRadius = cr,
        style = Stroke(width = strokePx)
    )
}

/**
 * Universal card surface that renders authentically in all 4 AcademicGraph styles:
 * - Neumorphism: background-matched extruded matte card with opposing soft light/dark shadows
 * - Neobrutalism: heavy 2dp solid ink outline with crisp zero-blur 4dp offset block shadow
 * - Flat Material 3: clean flat tonal M3 surface with crisp 1dp hairline outline
 * - Liquid Material 3: translucent layered glass fill with diagonal specular rim refraction
 */
@Composable
fun EditorialCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color? = null,
    cornerRadius: Dp? = null,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val spec = LocalStyleSpec.current
    val resolvedCorner = cornerRadius?.let {
        when (spec.style) {
            AppUiStyle.NEOBRUTALISM -> it.coerceAtMost(4.dp)
            AppUiStyle.NEUMORPHISM -> it.coerceAtLeast(18.dp)
            AppUiStyle.LIQUID_M3 -> it.coerceAtLeast(22.dp)
            AppUiStyle.FLAT_M3 -> it
        }
    } ?: spec.cardCornerRadius

    val resolvedPadding = contentPadding ?: PaddingValues(
        horizontal = spec.cardPaddingHorizontal,
        vertical = spec.cardPaddingVertical
    )

    val shape = RoundedCornerShape(resolvedCorner)

    when (spec.style) {
        AppUiStyle.NEUMORPHISM -> {
            // Background parity is essential for authentic Neumorphism
            val neuSurfaceColor = MaterialTheme.colorScheme.background
            val bevelBrush = Brush.linearGradient(
                colors = listOf(
                    spec.neumorphicLightShadow.copy(alpha = if (spec.isDark) 0.16f else 0.75f),
                    Color.Transparent,
                    spec.neumorphicDarkShadow.copy(alpha = if (spec.isDark) 0.35f else 0.18f)
                )
            )
            val neuModifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 3.dp, vertical = 2.dp)
                .neumorphicShadows(
                    lightShadow = spec.neumorphicLightShadow,
                    darkShadow = spec.neumorphicDarkShadow,
                    cornerRadius = resolvedCorner,
                    blurRadius = spec.neumorphicBlurDp,
                    offset = spec.neumorphicOffsetDp
                )

            if (onClick != null) {
                Surface(
                    onClick = onClick,
                    modifier = neuModifier,
                    shape = shape,
                    color = neuSurfaceColor,
                    border = BorderStroke(spec.cardBorderWidth, bevelBrush),
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp
                ) {
                    Column(modifier = Modifier.padding(resolvedPadding), content = content)
                }
            } else {
                Surface(
                    modifier = neuModifier,
                    shape = shape,
                    color = neuSurfaceColor,
                    border = BorderStroke(spec.cardBorderWidth, bevelBrush),
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp
                ) {
                    Column(modifier = Modifier.padding(resolvedPadding), content = content)
                }
            }
        }

        AppUiStyle.NEOBRUTALISM -> {
            val inkColor = borderColor ?: MaterialTheme.colorScheme.onSurface
            val offsetDp = spec.hardOffsetShadowDp
            val brutalModifier = modifier
                .fillMaxWidth()
                .padding(end = offsetDp, bottom = offsetDp)
                .drawBehind {
                    val off = offsetDp.toPx()
                    val cr = CornerRadius(resolvedCorner.toPx(), resolvedCorner.toPx())
                    drawRoundRect(
                        color = inkColor,
                        topLeft = Offset(off, off),
                        size = size,
                        cornerRadius = cr
                    )
                }

            if (onClick != null) {
                Surface(
                    onClick = onClick,
                    modifier = brutalModifier,
                    shape = shape,
                    color = containerColor,
                    border = BorderStroke(spec.cardBorderWidth, inkColor),
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp
                ) {
                    Column(modifier = Modifier.padding(resolvedPadding), content = content)
                }
            } else {
                Surface(
                    modifier = brutalModifier,
                    shape = shape,
                    color = containerColor,
                    border = BorderStroke(spec.cardBorderWidth, inkColor),
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp
                ) {
                    Column(modifier = Modifier.padding(resolvedPadding), content = content)
                }
            }
        }

        AppUiStyle.LIQUID_M3 -> {
            val glassTop = containerColor.copy(alpha = spec.glassTopAlpha)
            val glassBottom = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = spec.glassBottomAlpha)
            val specularColor = borderColor?.copy(alpha = 0.65f)
                ?: Color.White.copy(alpha = spec.glassSpecularAlpha)
            val accentTint = MaterialTheme.colorScheme.primary

            val glassModifier = modifier
                .fillMaxWidth()
                .clip(shape)
                .liquidGlassDecoration(
                    topColor = glassTop,
                    bottomColor = glassBottom,
                    specularColor = specularColor,
                    accentTint = accentTint,
                    cornerRadius = resolvedCorner,
                    borderWidth = spec.cardBorderWidth
                )

            if (onClick != null) {
                Box(
                    modifier = glassModifier.clickable(onClick = onClick)
                ) {
                    Column(modifier = Modifier.padding(resolvedPadding), content = content)
                }
            } else {
                Box(modifier = glassModifier) {
                    Column(modifier = Modifier.padding(resolvedPadding), content = content)
                }
            }
        }

        AppUiStyle.FLAT_M3 -> {
            val resolvedBorderColor = borderColor ?: MaterialTheme.colorScheme.outlineVariant.copy(alpha = spec.cardBorderAlpha)
            if (onClick != null) {
                Surface(
                    onClick = onClick,
                    modifier = modifier.fillMaxWidth(),
                    shape = shape,
                    color = containerColor,
                    border = BorderStroke(spec.cardBorderWidth, resolvedBorderColor),
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp
                ) {
                    Column(modifier = Modifier.padding(resolvedPadding), content = content)
                }
            } else {
                Surface(
                    modifier = modifier.fillMaxWidth(),
                    shape = shape,
                    color = containerColor,
                    border = BorderStroke(spec.cardBorderWidth, resolvedBorderColor),
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp
                ) {
                    Column(modifier = Modifier.padding(resolvedPadding), content = content)
                }
            }
        }
    }
}

/**
 * Structural section overline adapting cleanly to all 4 styles.
 */
@Composable
fun OverlineLabel(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    val spec = LocalStyleSpec.current
    val formatted = when (spec.style) {
        AppUiStyle.NEOBRUTALISM -> text.uppercase()
        AppUiStyle.NEUMORPHISM -> text.uppercase()
        else -> text.uppercase()
    }
    val letterSpacing = when (spec.style) {
        AppUiStyle.NEOBRUTALISM -> 1.5.sp
        AppUiStyle.LIQUID_M3 -> 1.0.sp
        AppUiStyle.NEUMORPHISM -> 1.1.sp
        AppUiStyle.FLAT_M3 -> 1.2.sp
    }
    Text(
        text = formatted,
        style = MaterialTheme.typography.labelSmall.copy(
            letterSpacing = letterSpacing,
            fontWeight = if (spec.style == AppUiStyle.NEOBRUTALISM) FontWeight.Bold else FontWeight.SemiBold
        ),
        color = color,
        modifier = modifier
    )
}

/**
 * Section header with optional trailing action link (48dp touch width, style-aware formatting).
 */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    overline: String? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    val spec = LocalStyleSpec.current
    val displayTitle = if (spec.uppercaseHeaders) title.uppercase() else title
    val displayAction = if (actionLabel != null && spec.uppercaseHeaders) actionLabel.uppercase() else actionLabel

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            if (overline != null) {
                OverlineLabel(text = overline)
                Spacer(modifier = Modifier.height(2.dp))
            }
            Text(
                text = displayTitle,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = if (spec.style == AppUiStyle.NEOBRUTALISM) FontWeight.Bold else FontWeight.SemiBold
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (displayAction != null && onActionClick != null) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(spec.pillCornerRadius))
                    .clickable(onClick = onActionClick)
                    .defaultMinSize(minWidth = 48.dp, minHeight = 36.dp)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Text(
                    text = displayAction,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

/**
 * Semantic pill badge adapting geometry, borders, and optical treatment across all 4 styles.
 */
@Composable
fun MetricPill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    monospace: Boolean = true,
    borderColor: Color? = null
) {
    val spec = LocalStyleSpec.current
    val shape = RoundedCornerShape(spec.pillCornerRadius)

    val resolvedBg = when (spec.style) {
        AppUiStyle.LIQUID_M3 -> containerColor.copy(alpha = 0.72f)
        else -> containerColor
    }
    val resolvedBorder = when {
        borderColor != null -> BorderStroke(1.dp, borderColor)
        spec.style == AppUiStyle.NEOBRUTALISM -> BorderStroke(1.5.dp, MaterialTheme.colorScheme.onSurface)
        spec.style == AppUiStyle.LIQUID_M3 -> BorderStroke(
            1.dp,
            Brush.linearGradient(
                listOf(
                    Color.White.copy(alpha = spec.glassSpecularAlpha * 0.7f),
                    contentColor.copy(alpha = 0.25f)
                )
            )
        )
        spec.style == AppUiStyle.NEUMORPHISM -> BorderStroke(
            0.75.dp,
            spec.neumorphicLightShadow.copy(alpha = 0.45f)
        )
        else -> null
    }

    val pillMod = if (spec.style == AppUiStyle.NEOBRUTALISM) {
        val ink = MaterialTheme.colorScheme.onSurface
        modifier
            .padding(end = 2.dp, bottom = 2.dp)
            .drawBehind {
                val off = 2.dp.toPx()
                val cr = CornerRadius(spec.pillCornerRadius.toPx(), spec.pillCornerRadius.toPx())
                drawRoundRect(color = ink, topLeft = Offset(off, off), size = size, cornerRadius = cr)
            }
    } else {
        modifier
    }

    Surface(
        modifier = pillMod,
        color = resolvedBg,
        shape = shape,
        border = resolvedBorder
    ) {
        Text(
            text = if (spec.uppercaseHeaders && !monospace) text.uppercase() else text,
            style = if (monospace) {
                MonoTypography.small.copy(fontWeight = FontWeight.SemiBold)
            } else {
                MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold)
            },
            color = contentColor,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            maxLines = 1
        )
    }
}

/**
 * Icon badge enclosure adapting across Neumorphism, Neobrutalism, Flat M3, and Liquid M3.
 */
@Composable
fun IconEnclosure(
    icon: ImageVector,
    tint: Color,
    containerColor: Color = tint.copy(alpha = 0.12f),
    size: Dp = 40.dp,
    iconSize: Dp = 20.dp,
    cornerRadius: Dp? = null,
    modifier: Modifier = Modifier
) {
    val spec = LocalStyleSpec.current
    val resolvedCorner = when (spec.style) {
        AppUiStyle.NEUMORPHISM -> size / 2
        AppUiStyle.NEOBRUTALISM -> 3.dp
        AppUiStyle.LIQUID_M3 -> size / 2
        AppUiStyle.FLAT_M3 -> cornerRadius ?: 10.dp
    }
    val resolvedShape = RoundedCornerShape(resolvedCorner)

    val enclosureMod = when (spec.style) {
        AppUiStyle.NEUMORPHISM -> modifier
            .size(size)
            .neumorphicShadows(
                lightShadow = spec.neumorphicLightShadow,
                darkShadow = spec.neumorphicDarkShadow,
                cornerRadius = resolvedCorner,
                blurRadius = 6.dp,
                offset = 2.5.dp
            )
        AppUiStyle.NEOBRUTALISM -> {
            val ink = MaterialTheme.colorScheme.onSurface
            modifier
                .size(size)
                .padding(end = 2.dp, bottom = 2.dp)
                .drawBehind {
                    val off = 2.dp.toPx()
                    val cr = CornerRadius(resolvedCorner.toPx(), resolvedCorner.toPx())
                    drawRoundRect(color = ink, topLeft = Offset(off, off), size = this.size, cornerRadius = cr)
                }
        }
        else -> modifier.size(size)
    }

    val bgColor = when (spec.style) {
        AppUiStyle.NEUMORPHISM -> MaterialTheme.colorScheme.background
        AppUiStyle.LIQUID_M3 -> containerColor.copy(alpha = 0.22f)
        else -> containerColor
    }

    val border = when (spec.style) {
        AppUiStyle.NEUMORPHISM -> BorderStroke(0.75.dp, spec.neumorphicLightShadow.copy(alpha = 0.6f))
        AppUiStyle.NEOBRUTALISM -> BorderStroke(1.5.dp, MaterialTheme.colorScheme.onSurface)
        AppUiStyle.LIQUID_M3 -> BorderStroke(
            1.dp,
            Brush.linearGradient(
                listOf(Color.White.copy(alpha = spec.glassSpecularAlpha * 0.8f), tint.copy(alpha = 0.25f))
            )
        )
        AppUiStyle.FLAT_M3 -> BorderStroke(1.dp, tint.copy(alpha = 0.18f))
    }

    Surface(
        modifier = enclosureMod,
        color = bgColor,
        shape = resolvedShape,
        border = border
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

/**
 * Interactive filter/tab chip transforming cleanly across all 4 styles.
 */
@Composable
fun EditorialPillChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selectedColor: Color = MaterialTheme.colorScheme.primary,
    selectedTextColor: Color = MaterialTheme.colorScheme.onPrimary
) {
    val spec = LocalStyleSpec.current
    val unselectedBg = when (spec.style) {
        AppUiStyle.NEUMORPHISM -> MaterialTheme.colorScheme.background
        AppUiStyle.LIQUID_M3 -> MaterialTheme.colorScheme.surface.copy(alpha = spec.glassBottomAlpha)
        else -> MaterialTheme.colorScheme.surface
    }
    val targetBg = when {
        selected && spec.style == AppUiStyle.LIQUID_M3 -> selectedColor.copy(alpha = 0.88f)
        selected -> selectedColor
        else -> unselectedBg
    }

    val bgColor by animateColorAsState(
        targetValue = targetBg,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "chip_bg"
    )
    val fgColor by animateColorAsState(
        targetValue = if (selected) selectedTextColor else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "chip_fg"
    )

    val shape = RoundedCornerShape(spec.chipCornerRadius)
    val inkColor = MaterialTheme.colorScheme.onSurface

    val chipMod = when (spec.style) {
        AppUiStyle.NEUMORPHISM -> modifier
            .padding(vertical = 3.dp, horizontal = 2.dp)
            .neumorphicShadows(
                lightShadow = spec.neumorphicLightShadow,
                darkShadow = spec.neumorphicDarkShadow,
                cornerRadius = spec.chipCornerRadius,
                blurRadius = 6.dp,
                offset = 2.5.dp
            )
            .defaultMinSize(minHeight = 36.dp)

        AppUiStyle.NEOBRUTALISM -> modifier
            .padding(end = 2.5.dp, bottom = 2.5.dp)
            .drawBehind {
                val off = 2.5.dp.toPx()
                val cr = CornerRadius(spec.chipCornerRadius.toPx(), spec.chipCornerRadius.toPx())
                drawRoundRect(color = inkColor, topLeft = Offset(off, off), size = size, cornerRadius = cr)
            }
            .defaultMinSize(minHeight = 36.dp)

        else -> modifier.defaultMinSize(minHeight = 36.dp)
    }

    val borderStroke = when (spec.style) {
        AppUiStyle.NEOBRUTALISM -> BorderStroke(1.5.dp, inkColor)
        AppUiStyle.LIQUID_M3 -> BorderStroke(
            1.2.dp,
            Brush.linearGradient(
                listOf(
                    Color.White.copy(alpha = spec.glassSpecularAlpha * 0.85f),
                    if (selected) selectedColor.copy(alpha = 0.6f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                )
            )
        )
        AppUiStyle.NEUMORPHISM -> BorderStroke(
            0.75.dp,
            if (selected) selectedColor else spec.neumorphicLightShadow.copy(alpha = 0.6f)
        )
        AppUiStyle.FLAT_M3 -> BorderStroke(
            1.dp,
            if (selected) selectedColor else MaterialTheme.colorScheme.outlineVariant
        )
    }

    Surface(
        onClick = onClick,
        modifier = chipMod,
        shape = shape,
        color = bgColor,
        border = borderStroke
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (spec.uppercaseHeaders) label.uppercase() else label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected || spec.style == AppUiStyle.NEOBRUTALISM) FontWeight.Bold else FontWeight.Medium
                ),
                color = fgColor,
                maxLines = 1
            )
        }
    }
}

/**
 * Centered empty state adapting icon enclosure, typography, and CTA to all 4 styles.
 */
@Composable
fun EditorialEmptyState(
    icon: ImageVector,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    actionIcon: ImageVector? = null,
    actionTestTag: String? = null,
    onAction: (() -> Unit)? = null
) {
    val spec = LocalStyleSpec.current
    val enclosureCorner = when (spec.style) {
        AppUiStyle.NEOBRUTALISM -> 4.dp
        else -> 32.dp
    }
    val enclosureShape = RoundedCornerShape(enclosureCorner)
    val inkColor = MaterialTheme.colorScheme.onSurface

    val iconMod = when (spec.style) {
        AppUiStyle.NEUMORPHISM -> Modifier
            .size(68.dp)
            .neumorphicShadows(
                lightShadow = spec.neumorphicLightShadow,
                darkShadow = spec.neumorphicDarkShadow,
                cornerRadius = 34.dp,
                blurRadius = 10.dp,
                offset = 4.dp
            )
        AppUiStyle.NEOBRUTALISM -> Modifier
            .size(64.dp)
            .padding(end = 3.dp, bottom = 3.dp)
            .drawBehind {
                val off = 3.dp.toPx()
                val cr = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                drawRoundRect(color = inkColor, topLeft = Offset(off, off), size = size, cornerRadius = cr)
            }
        else -> Modifier.size(64.dp)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 28.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            modifier = iconMod,
            shape = enclosureShape,
            color = when (spec.style) {
                AppUiStyle.NEUMORPHISM -> MaterialTheme.colorScheme.background
                AppUiStyle.LIQUID_M3 -> MaterialTheme.colorScheme.surface.copy(alpha = spec.glassTopAlpha)
                else -> MaterialTheme.colorScheme.surfaceContainer
            },
            border = when (spec.style) {
                AppUiStyle.NEOBRUTALISM -> BorderStroke(2.dp, inkColor)
                AppUiStyle.LIQUID_M3 -> BorderStroke(
                    1.5.dp,
                    Brush.linearGradient(
                        listOf(Color.White.copy(alpha = spec.glassSpecularAlpha), MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                    )
                )
                AppUiStyle.NEUMORPHISM -> BorderStroke(0.75.dp, spec.neumorphicLightShadow.copy(alpha = 0.65f))
                AppUiStyle.FLAT_M3 -> BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            }
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = if (spec.uppercaseHeaders) title.uppercase() else title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        if (actionLabel != null && onAction != null) {
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = onAction,
                shape = RoundedCornerShape(spec.buttonCornerRadius),
                border = if (spec.style == AppUiStyle.NEOBRUTALISM) BorderStroke(2.dp, inkColor) else null,
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .then(if (actionTestTag != null) Modifier.testTag(actionTestTag) else Modifier)
            ) {
                if (actionIcon != null) {
                    Icon(actionIcon, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = if (spec.uppercaseHeaders) actionLabel.uppercase() else actionLabel,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

/**
 * Tactile vertical accent spine used on subject and exam cards.
 */
@Composable
fun AccentSpine(
    color: Color,
    height: Dp = 32.dp,
    width: Dp? = null,
    modifier: Modifier = Modifier
) {
    val spec = LocalStyleSpec.current
    val resolvedWidth = width ?: spec.accentSpineWidth
    val corner = if (spec.sharpAccentSpine) 0.dp else resolvedWidth / 2
    Box(
        modifier = modifier
            .width(resolvedWidth)
            .height(height)
            .clip(RoundedCornerShape(corner))
            .background(color)
    )
}
