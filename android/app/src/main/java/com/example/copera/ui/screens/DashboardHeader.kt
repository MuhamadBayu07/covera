
package com.example.copera.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloat
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@Composable
internal fun DashboardHeader(
    userName: String,
    roleName: String,
    dateText: String,
    timeText: String,
    onSettingsClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    val infiniteTransition = rememberInfiniteTransition(
        label = "galaxy_header_animation"
    )

    val circleOne = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 6500,
                easing = androidx.compose.animation.core.LinearEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "galaxy_circle_one"
    )

    val circleTwo = infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 7800,
                easing = androidx.compose.animation.core.LinearEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "galaxy_circle_two"
    )

    val circleThree = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 4800,
                easing = androidx.compose.animation.core.LinearEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "galaxy_circle_three"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        colors.primaryContainer,
                        colors.tertiaryContainer,
                        colors.secondaryContainer
                    )
                )
            )
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 42.dp, y = (-55).dp)
                .size(165.dp)
                .graphicsLayer {
                    translationY = circleOne.value * 13.dp.toPx()
                    translationX = circleTwo.value * 9.dp.toPx()
                    scaleX = 0.94f + circleOne.value * 0.12f
                    scaleY = 0.94f + circleOne.value * 0.12f
                    alpha = 0.25f + circleOne.value * 0.15f
                }
                .background(
                    colors.onPrimaryContainer.copy(alpha = 0.12f),
                    CircleShape
                )
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 35.dp, y = 55.dp)
                .size(120.dp)
                .graphicsLayer {
                    translationY = circleTwo.value * (-15).dp.toPx()
                    translationX = circleThree.value * (-8).dp.toPx()
                    scaleX = 0.92f + circleTwo.value * 0.14f
                    scaleY = 0.92f + circleTwo.value * 0.14f
                    alpha = 0.30f + circleTwo.value * 0.18f
                }
                .background(
                    colors.tertiary.copy(alpha = 0.16f),
                    CircleShape
                )
        )

        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .offset(x = (-35).dp, y = (-8).dp)
                .size(35.dp)
                .graphicsLayer {
                    translationY = circleThree.value * 18.dp.toPx()
                    translationX = circleOne.value * (-11).dp.toPx()
                    scaleX = 0.8f + circleThree.value * 0.35f
                    scaleY = 0.8f + circleThree.value * 0.35f
                    alpha = 0.25f + circleThree.value * 0.4f
                }
                .background(
                    colors.onPrimaryContainer.copy(alpha = 0.14f),
                    CircleShape
                )
        )

        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (-82).dp, y = 42.dp)
                .size(7.dp)
                .graphicsLayer {
                    alpha = 0.35f + circleTwo.value * 0.65f
                    scaleX = 0.7f + circleTwo.value * 0.6f
                    scaleY = 0.7f + circleTwo.value * 0.6f
                }
                .background(colors.onPrimaryContainer, CircleShape)
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = (-105).dp, y = (-28).dp)
                .size(5.dp)
                .graphicsLayer {
                    alpha = 0.25f + circleOne.value * 0.7f
                    scaleX = 0.7f + circleOne.value * 0.7f
                    scaleY = 0.7f + circleOne.value * 0.7f
                }
                .background(colors.onPrimaryContainer, CircleShape)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            // LOGO, NAMA APLIKASI, DAN TOMBOL SETTINGS
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(43.dp)
                        .background(
                            colors.surface.copy(alpha = 0.75f),
                            RoundedCornerShape(13.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "C",
                        color = colors.primary,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.width(11.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "COPERA",
                        color = colors.onPrimaryContainer,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )

                    Text(
                        text = "INVENTORY MANAGEMENT",
                        color = colors.onPrimaryContainer.copy(alpha = 0.75f),
                        fontSize = 9.sp,
                        letterSpacing = 1.sp
                    )
                }

                IconButton(
                    onClick = onSettingsClick,
                    modifier = Modifier
                        .size(43.dp)
                        .background(
                            colors.surface.copy(alpha = 0.78f),
                            RoundedCornerShape(13.dp)
                        )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Pengaturan",
                        tint = colors.primary,
                        modifier = Modifier.size(23.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            Text(
                text = "Selamat datang,",
                color = colors.onPrimaryContainer.copy(alpha = 0.78f),
                fontSize = 13.sp
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = userName,
                color = colors.onPrimaryContainer,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(13.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .background(
                            colors.surface.copy(alpha = 0.72f),
                            RoundedCornerShape(50.dp)
                        )
                        .padding(
                            horizontal = 12.dp,
                            vertical = 6.dp
                        )
                ) {
                    Text(
                        text = roleName,
                        color = colors.primary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.width(9.dp))

                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .background(
                            colors.secondary,
                            CircleShape
                        )
                )

                Spacer(modifier = Modifier.width(5.dp))

                Text(
                    text = "Akun aktif",
                    color = colors.onPrimaryContainer.copy(alpha = 0.78f),
                    fontSize = 11.sp
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = dateText,
                    color = colors.onPrimaryContainer.copy(alpha = 0.82f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1
                )

                Text(
                    text = timeText,
                    color = colors.onPrimaryContainer,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp,
                    maxLines = 1
                )
            }
        }
    }
}