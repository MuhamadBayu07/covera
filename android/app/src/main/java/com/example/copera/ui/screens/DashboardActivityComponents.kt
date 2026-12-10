
package com.example.copera.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.copera.data.model.StockMovementSummary

@Composable
internal fun DashboardActivitySummarySection(
    summary: StockMovementSummary?,
    isLoading: Boolean,
    errorMessage: String?,
    onRetry: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    val activities = listOf(
        Triple("Masuk", summary?.stockIn ?: 0, colors.secondary),
        Triple("QC Pass", summary?.qcPass ?: 0, colors.tertiary),
        Triple("QC Gagal", summary?.qcFail ?: 0, colors.error),
        Triple("QC Ulang", summary?.qcReinspection ?: 0, colors.primary),
        Triple("Keluar", summary?.stockOut ?: 0, colors.primary),
        Triple("Adjust", summary?.stockAdjustment ?: 0, colors.secondary)
    )

    val totalActivities = activities.sumOf { it.second }
    val maxValue = activities.maxOfOrNull { it.second }
        ?.coerceAtLeast(1) ?: 1

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(19.dp),
        colors = CardDefaults.cardColors(
            containerColor = colors.surface
        ),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            colors.outlineVariant
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.dp
        )
    ) {
        when {
            isLoading -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 30.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(27.dp),
                        color = colors.primary,
                        strokeWidth = 2.5.dp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Memuat ringkasan aktivitas...",
                        color = colors.onSurfaceVariant,
                        fontSize = 11.sp
                    )
                }
            }

            errorMessage != null -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(
                                colors.errorContainer,
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "!",
                            color = colors.error,
                            fontSize = 25.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Ringkasan aktivitas gagal dimuat",
                        color = colors.onSurface,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(5.dp))

                    Text(
                        text = errorMessage,
                        color = colors.onSurfaceVariant,
                        fontSize = 11.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    TextButton(onClick = onRetry) {
                        Text(
                            text = "Coba Lagi",
                            color = colors.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "Total Aktivitas",
                                color = colors.onSurfaceVariant,
                                fontSize = 11.sp
                            )

                            Spacer(modifier = Modifier.height(3.dp))

                            Text(
                                text = totalActivities.toString(),
                                color = colors.onSurface,
                                fontSize = 27.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Box(
                            modifier = Modifier
                                .background(
                                    colors.primaryContainer,
                                    RoundedCornerShape(50.dp)
                                )
                                .padding(
                                    horizontal = 11.dp,
                                    vertical = 6.dp
                                )
                        ) {
                            Text(
                                text = "ALL TIME",
                                color = colors.onPrimaryContainer,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.7.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(17.dp))

                    HorizontalDivider(
                        color = colors.outlineVariant,
                        thickness = 1.dp
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    DashboardVerticalActivityChart(
                        activities = activities,
                        maxValue = maxValue
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Grafik menunjukkan jumlah catatan aktivitas pada setiap kategori.",
                        color = colors.onSurfaceVariant,
                        fontSize = 9.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
internal fun DashboardVerticalActivityChart(
    activities: List<Triple<String, Int, Color>>,
    maxValue: Int
) {
    val colors = MaterialTheme.colorScheme
    val chartMax = maxValue.coerceAtLeast(1)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(190.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        activities.forEachIndexed { index, activity ->
            val title = activity.first
            val value = activity.second
            val color = activity.third

            val progress = (value.toFloat() / chartMax.toFloat())
                .coerceIn(0f, 1f)

            val animatedProgress by animateFloatAsState(
                targetValue = progress,
                animationSpec = tween(
                    durationMillis = 900,
                    delayMillis = index * 90
                ),
                label = "${title}_vertical_progress"
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Box(
                        modifier = Modifier
                            .width(25.dp)
                            .fillMaxHeight()
                            .align(Alignment.BottomCenter)
                            .clip(RoundedCornerShape(8.dp))
                            .background(colors.surfaceVariant)
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Text(
                            text = value.toString(),
                            color = color,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(5.dp))

                        Box(
                            modifier = Modifier
                                .width(25.dp)
                                .fillMaxHeight(animatedProgress)
                                .heightIn(min = if (value > 0) 9.dp else 0.dp)
                                .clip(
                                    RoundedCornerShape(
                                        topStart = 8.dp,
                                        topEnd = 8.dp,
                                        bottomStart = 3.dp,
                                        bottomEnd = 3.dp
                                    )
                                )
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            color.copy(alpha = 0.72f),
                                            color
                                        )
                                    )
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(5.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(colors.outlineVariant)
                )

                Spacer(modifier = Modifier.height(7.dp))

                Text(
                    text = title,
                    color = colors.onSurfaceVariant,
                    fontSize = 8.sp,
                    lineHeight = 10.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(24.dp)
                )
            }
        }
    }
}
