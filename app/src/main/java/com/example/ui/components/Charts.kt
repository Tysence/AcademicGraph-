package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AppUiStyle
import com.example.ui.theme.LocalSemanticColors
import com.example.ui.theme.LocalStyleSpec
import com.example.ui.theme.MonoTypography
import kotlin.math.max

@Composable
fun CircularProgressRing(
    progress: Float, // 0f to 100f
    modifier: Modifier = Modifier,
    size: Dp = 80.dp,
    strokeWidth: Dp? = null,
    progressColor: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    centerText: String? = null,
    subText: String? = null
) {
    val spec = LocalStyleSpec.current
    val resolvedStroke = strokeWidth ?: spec.ringStrokeWidth
    val cap = if (spec.sharpProgressEnds) StrokeCap.Butt else StrokeCap.Round
    val inkColor = MaterialTheme.colorScheme.onSurface

    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 100f),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "ring_progress"
    )
    val sweepAngle = (animatedProgress / 100f) * 360f

    val ringModifier = if (spec.useNeumorphism) {
        modifier
            .size(size)
            .neumorphicShadows(
                lightShadow = spec.neumorphicLightShadow,
                darkShadow = spec.neumorphicDarkShadow,
                cornerRadius = size / 2,
                blurRadius = 8.dp,
                offset = 3.dp
            )
    } else {
        modifier.size(size)
    }

    Box(
        modifier = ringModifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val strokePx = resolvedStroke.toPx()
            val diameter = this.size.minDimension - strokePx
            val topLeft = Offset(strokePx / 2f, strokePx / 2f)
            val arcSize = Size(diameter, diameter)

            if (spec.useNeumorphism) {
                // Soft extruded background disc
                drawCircle(
                    color = trackColor.copy(alpha = 0.25f),
                    radius = this.size.minDimension / 2f
                )
            }

            // Track ring
            drawArc(
                color = if (spec.useLiquidGlass) trackColor.copy(alpha = 0.45f) else trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = cap)
            )

            // Neobrutalist crisp ink rim frame
            if (spec.style == AppUiStyle.NEOBRUTALISM) {
                drawCircle(
                    color = inkColor,
                    radius = (this.size.minDimension / 2f) - 1.dp.toPx(),
                    style = Stroke(width = 1.5.dp.toPx())
                )
            }

            // Active progress arc
            if (sweepAngle > 0.5f) {
                drawArc(
                    color = progressColor,
                    startAngle = -90f,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = cap)
                )

                // Liquid Glass specular inner sheen on progress arc
                if (spec.useLiquidGlass) {
                    drawArc(
                        color = Color.White.copy(alpha = 0.35f),
                        startAngle = -90f,
                        sweepAngle = sweepAngle,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx * 0.28f, cap = StrokeCap.Round)
                    )
                }
            }
        }

        if (centerText != null) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = centerText,
                    style = MonoTypography.medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (subText != null) {
                    Text(
                        text = subText,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

data class ChartPoint(
    val label: String,
    val value: Float
)

@Composable
fun LineTrendChart(
    points: List<ChartPoint>,
    modifier: Modifier = Modifier,
    lineColor: Color = MaterialTheme.colorScheme.primary,
    fillColor: Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
    targetValue: Float? = null,
    height: Dp = 176.dp
) {
    val semantic = LocalSemanticColors.current
    val spec = LocalStyleSpec.current
    val inkColor = MaterialTheme.colorScheme.onSurface
    val gridColor = if (spec.highContrastBorders) {
        inkColor.copy(alpha = 0.28f)
    } else if (spec.useLiquidGlass) {
        Color.White.copy(alpha = if (spec.isDark) 0.14f else 0.55f)
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }
    val surfaceColor = if (spec.useNeumorphism) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.surface

    if (points.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(height)
                .clip(RoundedCornerShape(spec.innerCornerRadius))
                .background(
                    if (spec.useLiquidGlass) {
                        MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.45f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Record tests to visualize score trends",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    Column(modifier = modifier.fillMaxWidth()) {
        val maxVal = max(100f, (points.maxOfOrNull { it.value } ?: 100f))
        val minVal = 0f

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
        ) {
            val width = size.width
            val chartHeight = size.height
            val paddingStart = 14.dp.toPx()
            val paddingEnd = 14.dp.toPx()
            val paddingTop = 14.dp.toPx()
            val paddingBottom = 18.dp.toPx()

            val usableWidth = width - paddingStart - paddingEnd
            val usableHeight = chartHeight - paddingTop - paddingBottom

            // Horizontal reference gridlines
            val gridSteps = listOf(0f, 25f, 50f, 75f, 100f)
            gridSteps.forEach { step ->
                val y = paddingTop + usableHeight - ((step - minVal) / (maxVal - minVal)) * usableHeight
                drawLine(
                    color = gridColor.copy(alpha = if (spec.useNeumorphism) 0.45f else 0.78f),
                    start = Offset(paddingStart, y),
                    end = Offset(width - paddingEnd, y),
                    strokeWidth = if (spec.style == AppUiStyle.NEOBRUTALISM) 1.25.dp.toPx() else 1.dp.toPx()
                )
            }

            // Vertical structural gridlines in Neobrutalism
            if (spec.style == AppUiStyle.NEOBRUTALISM) {
                val vSteps = 4
                for (i in 0..vSteps) {
                    val x = paddingStart + (usableWidth * i / vSteps)
                    drawLine(
                        color = gridColor.copy(alpha = 0.45f),
                        start = Offset(x, paddingTop),
                        end = Offset(x, paddingTop + usableHeight),
                        strokeWidth = 1.dp.toPx()
                    )
                }
            }

            // Dashed target benchmark line
            if (targetValue != null) {
                val targetY = paddingTop + usableHeight - ((targetValue - minVal) / (maxVal - minVal)) * usableHeight
                drawLine(
                    color = semantic.success.copy(alpha = 0.85f),
                    start = Offset(paddingStart, targetY),
                    end = Offset(width - paddingEnd, targetY),
                    strokeWidth = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f),
                    cap = if (spec.sharpChartLines) StrokeCap.Butt else StrokeCap.Round
                )
            }

            val stepX = if (points.size > 1) usableWidth / (points.size - 1) else usableWidth / 2f

            val offsets = points.mapIndexed { index, p ->
                val x = if (points.size == 1) paddingStart + usableWidth / 2f else paddingStart + index * stepX
                val clampedVal = p.value.coerceIn(minVal, maxVal)
                val y = paddingTop + usableHeight - ((clampedVal - minVal) / (maxVal - minVal)) * usableHeight
                Offset(x, y)
            }

            if (offsets.size >= 2) {
                val fillPath = Path().apply {
                    moveTo(offsets.first().x, paddingTop + usableHeight)
                    lineTo(offsets.first().x, offsets.first().y)
                    for (i in 1 until offsets.size) {
                        val prev = offsets[i - 1]
                        val curr = offsets[i]
                        if (spec.sharpChartLines) {
                            lineTo(curr.x, curr.y)
                        } else {
                            val cx = (prev.x + curr.x) / 2f
                            cubicTo(cx, prev.y, cx, curr.y, curr.x, curr.y)
                        }
                    }
                    lineTo(offsets.last().x, paddingTop + usableHeight)
                    close()
                }

                if (spec.style == AppUiStyle.NEOBRUTALISM) {
                    drawPath(
                        path = fillPath,
                        color = lineColor.copy(alpha = 0.16f)
                    )
                } else {
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                if (spec.useLiquidGlass) lineColor.copy(alpha = 0.24f) else fillColor,
                                Color.Transparent
                            ),
                            startY = paddingTop,
                            endY = paddingTop + usableHeight
                        )
                    )
                }

                val strokePath = Path().apply {
                    moveTo(offsets.first().x, offsets.first().y)
                    for (i in 1 until offsets.size) {
                        val prev = offsets[i - 1]
                        val curr = offsets[i]
                        if (spec.sharpChartLines) {
                            lineTo(curr.x, curr.y)
                        } else {
                            val cx = (prev.x + curr.x) / 2f
                            cubicTo(cx, prev.y, cx, curr.y, curr.x, curr.y)
                        }
                    }
                }

                drawPath(
                    path = strokePath,
                    color = lineColor,
                    style = Stroke(
                        width = if (spec.style == AppUiStyle.NEOBRUTALISM) 3.dp.toPx() else 2.5.dp.toPx(),
                        cap = if (spec.sharpChartLines) StrokeCap.Square else StrokeCap.Round,
                        join = if (spec.sharpChartLines) StrokeJoin.Miter else StrokeJoin.Round
                    )
                )
            }

            // Data point markers
            offsets.forEachIndexed { idx, pt ->
                val isLatest = idx == offsets.lastIndex
                if (spec.squareChartMarkers) {
                    val half = if (isLatest) 5.5.dp.toPx() else 4.dp.toPx()
                    drawRect(
                        color = lineColor,
                        topLeft = Offset(pt.x - half, pt.y - half),
                        size = Size(half * 2f, half * 2f)
                    )
                    drawRect(
                        color = inkColor,
                        topLeft = Offset(pt.x - half, pt.y - half),
                        size = Size(half * 2f, half * 2f),
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                } else {
                    drawCircle(
                        color = if (spec.useLiquidGlass) Color.White else surfaceColor,
                        radius = if (isLatest) 6.dp.toPx() else 4.5.dp.toPx(),
                        center = pt
                    )
                    drawCircle(
                        color = lineColor,
                        radius = if (isLatest) 4.dp.toPx() else 2.8.dp.toPx(),
                        center = pt
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        val displayedLabels = if (points.size <= 5) {
            points
        } else {
            val step = (points.size - 1).toFloat() / 4f
            (0..4).map { i -> points[(i * step).toInt().coerceIn(points.indices)] }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            displayedLabels.forEach { pt ->
                Text(
                    text = pt.label,
                    style = MonoTypography.tiny,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun HorizontalProgressBar(
    progress: Float, // 0f to 100f
    modifier: Modifier = Modifier,
    barColor: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    height: Dp? = null
) {
    val spec = LocalStyleSpec.current
    val resolvedHeight = height?.let {
        when (spec.style) {
            AppUiStyle.NEOBRUTALISM -> (it + 3.dp).coerceAtLeast(10.dp)
            AppUiStyle.NEUMORPHISM -> (it + 2.dp).coerceAtLeast(8.dp)
            AppUiStyle.LIQUID_M3 -> (it + 2.dp).coerceAtLeast(8.dp)
            AppUiStyle.FLAT_M3 -> it
        }
    } ?: spec.progressBarHeight

    val animatedFraction by animateFloatAsState(
        targetValue = (progress.coerceIn(0f, 100f) / 100f),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "bar_progress"
    )
    val shape = if (spec.sharpProgressEnds) RoundedCornerShape(0.dp) else RoundedCornerShape(resolvedHeight / 2)
    val inkColor = MaterialTheme.colorScheme.onSurface

    val trackBg = when (spec.style) {
        AppUiStyle.NEUMORPHISM -> spec.neumorphicDarkShadow.copy(alpha = if (spec.isDark) 0.45f else 0.25f)
        AppUiStyle.LIQUID_M3 -> trackColor.copy(alpha = 0.45f)
        else -> trackColor
    }

    val trackBorderMod = when {
        spec.framedProgressBar -> Modifier.border(1.5.dp, inkColor, shape)
        spec.insetProgressBar -> Modifier.border(
            1.dp,
            Brush.verticalGradient(
                listOf(
                    spec.neumorphicDarkShadow.copy(alpha = 0.55f),
                    spec.neumorphicLightShadow.copy(alpha = 0.85f)
                )
            ),
            shape
        )
        spec.glossyProgressBar -> Modifier.border(
            1.dp,
            Brush.linearGradient(
                listOf(
                    Color.White.copy(alpha = spec.glassSpecularAlpha * 0.7f),
                    Color.Transparent
                )
            ),
            shape
        )
        else -> Modifier
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(resolvedHeight)
            .clip(shape)
            .background(trackBg)
            .then(trackBorderMod)
    ) {
        if (animatedFraction > 0.005f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedFraction)
                    .height(resolvedHeight)
                    .clip(shape)
                    .background(barColor)
                    .then(
                        if (spec.glossyProgressBar) {
                            Modifier.drawBehind {
                                // Liquid glass top specular sheen inside the filled bar
                                drawRoundRect(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            Color.White.copy(alpha = 0.42f),
                                            Color.Transparent
                                        ),
                                        startY = 0f,
                                        endY = size.height * 0.55f
                                    ),
                                    cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
                                )
                            }
                        } else {
                            Modifier
                        }
                    )
            )
        }
    }
}
