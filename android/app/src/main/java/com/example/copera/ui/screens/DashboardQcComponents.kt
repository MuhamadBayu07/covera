
package com.example.copera.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp

@Composable
internal fun DashboardQcMainTile(
    title: String,
    value: String,
    description: String,
    ratio: Float,
    isLoading: Boolean,
    hasData: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    val animatedRatio by animateFloatAsState(
        targetValue = ratio.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 900),
        label = "awaiting_qc_batch_ratio"
    )

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = colors.primaryContainer
        ),
        border = BorderStroke(1.dp, colors.outlineVariant),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(13.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                color = colors.onPrimaryContainer,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(5.dp))

            Box(
                modifier = Modifier.size(91.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(37.dp),
                        color = colors.primary,
                        strokeWidth = 3.dp
                    )
                } else {
                    QcVisualChart(
                        type = QcVisualType.PENDING,
                        ratio = animatedRatio,
                        color = colors.primary,
                        trackColor = colors.surface.copy(alpha = 0.75f),
                        modifier = Modifier.fillMaxSize()
                    )

                    // TEKS PERSENTASE DAN LABEL TEPAT DI TENGAH LINGKARAN
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .wrapContentSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = if (hasData) {
                                "${(animatedRatio * 100f).toInt()}%"
                            } else {
                                "—"
                            },
                            color = colors.primary,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            lineHeight = 24.sp
                        )

                        Text(
                            text = "Menunggu",
                            color = colors.onPrimaryContainer,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            lineHeight = 10.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = value,
                color = colors.primary,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(3.dp))

            Text(
                text = description,
                color = colors.onPrimaryContainer.copy(alpha = 0.8f),
                fontSize = 9.sp,
                lineHeight = 12.sp,
                textAlign = TextAlign.Center,
                maxLines = 2
            )
        }
    }
}

@Composable
internal fun DashboardQcMiniTile(
    title: String,
    value: String,
    description: String,
    ratio: Float,
    visualType: QcVisualType,
    accent: Color,
    visualColor: Color,
    trackColor: Color,
    backgroundColor: Color,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    val animatedRatio by animateFloatAsState(
        targetValue = ratio.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 850),
        label = "${title}_ratio"
    )

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(
            containerColor = colors.surface
        ),
        border = BorderStroke(1.dp, colors.outlineVariant),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 9.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = title,
                    color = colors.onSurface,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = value,
                    color = accent,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )

                Text(
                    text = description,
                    color = colors.onSurfaceVariant,
                    fontSize = 8.sp,
                    maxLines = 1
                )

                Spacer(modifier = Modifier.height(3.dp))

                Text(
                    text = "${(animatedRatio * 100f).toInt()}%",
                    color = accent,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.width(5.dp))

            Box(
                modifier = Modifier
                    .size(49.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(backgroundColor),
                contentAlignment = Alignment.Center
            ) {
                QcVisualChart(
                    type = visualType,
                    ratio = animatedRatio,
                    color = visualColor,
                    trackColor = trackColor,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(7.dp)
                )
            }
        }
    }
}

@Composable
internal fun QcVisualChart(
    type: QcVisualType,
    ratio: Float,
    color: Color,
    trackColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val progress = ratio.coerceIn(0f, 1f)
        val centerX = size.width / 2f
        val centerY = size.height / 2f

        when (type) {
            QcVisualType.PENDING -> {
                val radius = minOf(size.width, size.height) * 0.39f
                val stroke = 8.dp.toPx()

                val arcSize = androidx.compose.ui.geometry.Size(
                    radius * 2f,
                    radius * 2f
                )

                val topLeft = androidx.compose.ui.geometry.Offset(
                    centerX - radius,
                    centerY - radius
                )

                drawArc(
                    color = trackColor,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke)
                )

                if (progress > 0f) {
                    drawArc(
                        color = color,
                        startAngle = -90f,
                        sweepAngle = 360f * progress,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(
                            width = stroke,
                            cap = StrokeCap.Round
                        )
                    )
                }
            }

            QcVisualType.AVAILABLE -> {
                val radius = minOf(size.width, size.height) * 0.38f
                val stroke = 5.dp.toPx()

                val arcSize = androidx.compose.ui.geometry.Size(
                    radius * 2f,
                    radius * 2f
                )

                val topLeft = androidx.compose.ui.geometry.Offset(
                    centerX - radius,
                    centerY - radius
                )

                drawArc(
                    color = trackColor,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke)
                )

                if (progress > 0f) {
                    drawArc(
                        color = color,
                        startAngle = -90f,
                        sweepAngle = 360f * progress,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(
                            width = stroke,
                            cap = StrokeCap.Round
                        )
                    )
                }

                drawCircle(
                    color = color.copy(alpha = 0.13f),
                    radius = radius * 0.42f,
                    center = androidx.compose.ui.geometry.Offset(
                        centerX,
                        centerY
                    )
                )
            }

            QcVisualType.FAILED -> {
                val barWidth = size.width * 0.27f
                val barHeight = size.height * 0.78f
                val left = centerX - barWidth / 2f
                val top = centerY - barHeight / 2f

                drawRoundRect(
                    color = trackColor,
                    topLeft = androidx.compose.ui.geometry.Offset(
                        left,
                        top
                    ),
                    size = androidx.compose.ui.geometry.Size(
                        barWidth,
                        barHeight
                    ),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(
                        barWidth,
                        barWidth
                    )
                )

                val filledHeight = barHeight * progress

                if (filledHeight > 0f) {
                    drawRoundRect(
                        color = color,
                        topLeft = androidx.compose.ui.geometry.Offset(
                            left,
                            centerY + barHeight / 2f - filledHeight
                        ),
                        size = androidx.compose.ui.geometry.Size(
                            barWidth,
                            filledHeight
                        ),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(
                            barWidth,
                            barWidth
                        )
                    )
                }

                drawLine(
                    color = color.copy(alpha = 0.25f),
                    start = androidx.compose.ui.geometry.Offset(
                        size.width * 0.12f,
                        centerY + barHeight / 2f
                    ),
                    end = androidx.compose.ui.geometry.Offset(
                        size.width * 0.88f,
                        centerY + barHeight / 2f
                    ),
                    strokeWidth = 1.dp.toPx()
                )
            }

            QcVisualType.REINSPECTION -> {
                val radius = minOf(size.width, size.height) * 0.38f
                val stroke = 5.dp.toPx()

                val arcSize = androidx.compose.ui.geometry.Size(
                    radius * 2f,
                    radius * 2f
                )

                val topLeft = androidx.compose.ui.geometry.Offset(
                    centerX - radius,
                    centerY - radius
                )

                drawArc(
                    color = trackColor,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke)
                )

                if (progress > 0f) {
                    drawArc(
                        color = color,
                        startAngle = -90f,
                        sweepAngle = 360f * progress,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(
                            width = stroke,
                            cap = StrokeCap.Round
                        )
                    )
                }

                drawCircle(
                    color = color.copy(alpha = 0.14f),
                    radius = radius * 0.35f,
                    center = androidx.compose.ui.geometry.Offset(
                        centerX,
                        centerY
                    )
                )
            }
        }
    }
}