package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AppUiStyle
import com.example.ui.theme.BodyFontFamily
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.LocalStyleSpec

/**
 * Interactive 2x2 grid of live visual previews for the 4 distinct AcademicGraph UI styles:
 * Neumorphism, Neobrutalism, Flat Material 3, and Liquid Material 3.
 */
@Composable
fun StylePersonaGrid(
    selectedStyle: AppUiStyle,
    onSelectStyle: (AppUiStyle) -> Unit,
    modifier: Modifier = Modifier
) {
    val rows = AppUiStyle.entries.chunked(2)
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        rows.forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowItems.forEach { style ->
                    StylePersonaCard(
                        style = style,
                        selected = selectedStyle == style,
                        onClick = { onSelectStyle(style) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ui_style_${style.id}")
                    )
                }
                if (rowItems.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun StylePersonaCard(
    style: AppUiStyle,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeSpec = LocalStyleSpec.current
    val accent = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val canvasBg = MaterialTheme.colorScheme.background
    val cardBg = MaterialTheme.colorScheme.surface
    val ink = MaterialTheme.colorScheme.onSurface
    val mutedInk = MaterialTheme.colorScheme.onSurfaceVariant

    val outerShape = RoundedCornerShape(activeSpec.innerCornerRadius)
    val outerBorder = when {
        selected -> BorderStroke(1.5.dp, accent)
        activeSpec.highContrastBorders -> BorderStroke(1.5.dp, ink)
        activeSpec.useLiquidGlass -> BorderStroke(
            1.dp,
            Brush.linearGradient(listOf(Color.White.copy(alpha = activeSpec.glassSpecularAlpha * 0.7f), Color.Transparent))
        )
        else -> BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    }

    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = outerShape,
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (activeSpec.useLiquidGlass) 0.55f else 0.42f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = if (activeSpec.useLiquidGlass) 0.52f else 1f)
        },
        border = outerBorder
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            StyleWireframeThumbnail(
                style = style,
                isDark = activeSpec.isDark,
                canvasBg = canvasBg,
                cardBg = cardBg,
                ink = ink,
                mutedInk = mutedInk,
                accent = accent,
                secondary = secondary,
                selected = selected
            )

            Spacer(modifier = Modifier.height(9.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = style.label,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontFamily = if (style == AppUiStyle.NEOBRUTALISM) DisplayFontFamily else BodyFontFamily
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (selected) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(if (activeSpec.style == AppUiStyle.NEOBRUTALISM) RoundedCornerShape(2.dp) else CircleShape)
                            .background(accent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = "Selected",
                            tint = if (accent.luminance() > 0.45f) Color.Black else Color.White,
                            modifier = Modifier.size(11.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = style.audience,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = style.tagline,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, lineHeight = 13.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun StyleWireframeThumbnail(
    style: AppUiStyle,
    isDark: Boolean,
    canvasBg: Color,
    cardBg: Color,
    ink: Color,
    mutedInk: Color,
    accent: Color,
    secondary: Color,
    selected: Boolean
) {
    val thumbShape = when (style) {
        AppUiStyle.NEUMORPHISM -> RoundedCornerShape(12.dp)
        AppUiStyle.NEOBRUTALISM -> RoundedCornerShape(3.dp)
        AppUiStyle.FLAT_M3 -> RoundedCornerShape(10.dp)
        AppUiStyle.LIQUID_M3 -> RoundedCornerShape(14.dp)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .clip(thumbShape)
            .background(canvasBg)
            .border(
                width = if (style == AppUiStyle.NEOBRUTALISM) 1.5.dp else 1.dp,
                color = if (selected) accent.copy(alpha = 0.75f) else ink.copy(alpha = 0.14f),
                shape = thumbShape
            )
    ) {
        when (style) {
            AppUiStyle.NEUMORPHISM -> {
                val lightSh = if (isDark) Color.White.copy(alpha = 0.10f) else Color.White.copy(alpha = 0.92f)
                val darkSh = if (isDark) Color.Black.copy(alpha = 0.72f) else Color(0xFF98A4B3).copy(alpha = 0.45f)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .neumorphicShadows(
                                lightShadow = lightSh,
                                darkShadow = darkSh,
                                cornerRadius = 11.dp,
                                blurRadius = 6.dp,
                                offset = 3.dp
                            )
                            .clip(RoundedCornerShape(11.dp))
                            .background(canvasBg)
                            .padding(horizontal = 8.dp, vertical = 7.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Soft UI",
                                    fontFamily = BodyFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 8.5.sp,
                                    color = ink
                                )
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(accent)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(CircleShape)
                                    .background(darkSh.copy(alpha = 0.35f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.72f)
                                        .height(6.dp)
                                        .clip(CircleShape)
                                        .background(accent)
                                )
                            }
                        }
                    }
                }
            }

            AppUiStyle.NEOBRUTALISM -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "NEO / RAW",
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        letterSpacing = 0.8.sp,
                        color = ink,
                        maxLines = 1
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(34.dp)
                            .padding(end = 3.dp, bottom = 3.dp)
                            .drawBehind {
                                val off = 3.dp.toPx()
                                drawRoundRect(
                                    color = ink,
                                    topLeft = Offset(off, off),
                                    size = size,
                                    cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                                )
                            }
                            .background(cardBg, RoundedCornerShape(2.dp))
                            .border(1.5.dp, ink, RoundedCornerShape(2.dp))
                            .padding(horizontal = 6.dp, vertical = 5.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.58f)
                                    .height(4.dp)
                                    .background(ink)
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.82f)
                                    .height(6.dp)
                                    .background(accent)
                                    .border(1.dp, ink)
                            )
                        }
                    }
                }
            }

            AppUiStyle.FLAT_M3 -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Material 3",
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 8.5.sp,
                            color = mutedInk
                        )
                        Box(
                            modifier = Modifier
                                .size(width = 16.dp, height = 6.dp)
                                .clip(CircleShape)
                                .background(accent.copy(alpha = 0.25f))
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(34.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(cardBg)
                            .border(1.dp, ink.copy(alpha = 0.14f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 7.dp, vertical = 6.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.65f)
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(ink.copy(alpha = 0.72f))
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.76f)
                                    .height(4.dp)
                                    .clip(CircleShape)
                                    .background(accent)
                            )
                        }
                    }
                }
            }

            AppUiStyle.LIQUID_M3 -> {
                // Soft ambient radial glow + translucent frosted specular glass card
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(accent.copy(alpha = 0.42f), Color.Transparent),
                            center = Offset(size.width * 0.2f, size.height * 0.25f),
                            radius = size.width * 0.65f
                        ),
                        center = Offset(size.width * 0.2f, size.height * 0.25f),
                        radius = size.width * 0.65f
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(secondary.copy(alpha = 0.35f), Color.Transparent),
                            center = Offset(size.width * 0.85f, size.height * 0.82f),
                            radius = size.width * 0.55f
                        ),
                        center = Offset(size.width * 0.85f, size.height * 0.82f),
                        radius = size.width * 0.55f
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .liquidGlassDecoration(
                                topColor = cardBg.copy(alpha = if (isDark) 0.55f else 0.78f),
                                bottomColor = cardBg.copy(alpha = if (isDark) 0.32f else 0.50f),
                                specularColor = Color.White.copy(alpha = if (isDark) 0.42f else 0.9f),
                                accentTint = accent,
                                cornerRadius = 12.dp,
                                borderWidth = 1.25.dp
                            )
                            .padding(horizontal = 8.dp, vertical = 7.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Liquid Glass",
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 8.5.sp,
                                color = ink
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.8f)
                                    .height(5.dp)
                                    .clip(CircleShape)
                                    .background(accent.copy(alpha = 0.88f))
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Compact 1-tap quick-switcher sheet accessible from the TopAppBar so users can switch
 * effortlessly between all 4 visual styles from any screen.
 */
@Composable
fun QuickStyleSwitcherSheetContent(
    selectedStyle: AppUiStyle,
    onSelectStyle: (AppUiStyle) -> Unit,
    onOpenFullAppearance: () -> Unit,
    onClose: () -> Unit
) {
    val spec = LocalStyleSpec.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                OverlineLabel(text = "4 Interface Styles", color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (spec.uppercaseHeaders) "CHOOSE YOUR VISUAL STYLE" else "Choose Your Visual Style",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            IconButton(onClick = onClose) {
                Icon(Icons.Default.Close, contentDescription = "Close")
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Neumorphism, Neobrutalism, Flat Material 3, and Liquid Material 3—all features preserved.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(14.dp))

        StylePersonaGrid(
            selectedStyle = selectedStyle,
            onSelectStyle = onSelectStyle
        )

        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Want custom colors or dark themes?",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Surface(
                onClick = {
                    onClose()
                    onOpenFullAppearance()
                },
                shape = RoundedCornerShape(spec.buttonCornerRadius),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = if (spec.uppercaseHeaders) "COLOR STUDIO" else "Color Studio",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }
    }
}
