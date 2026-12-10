
package com.example.copera.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.copera.R
import kotlinx.coroutines.delay

@Composable
fun SplashScreen() {
    val colors = MaterialTheme.colorScheme

    var logoVisible by remember {
        mutableStateOf(false)
    }

    var displayedLetters by remember {
        mutableStateOf("")
    }

    var taglineVisible by remember {
        mutableStateOf(false)
    }

    val logoAlpha by animateFloatAsState(
        targetValue = if (logoVisible) 1f else 0f,
        animationSpec = tween(durationMillis = 1000),
        label = "logoAlpha"
    )

    val logoScale by animateFloatAsState(
        targetValue = if (logoVisible) 1f else 0.78f,
        animationSpec = tween(durationMillis = 1100),
        label = "logoScale"
    )

    val taglineAlpha by animateFloatAsState(
        targetValue = if (taglineVisible) 1f else 0f,
        animationSpec = tween(durationMillis = 700),
        label = "taglineAlpha"
    )

    LaunchedEffect(Unit) {
        delay(250)
        logoVisible = true

        // Tunggu logo tampil terlebih dahulu.
        delay(1100)

        // Tampilkan tulisan COPERA satu per satu.
        val word = "COPERA"

        for (index in word.indices) {
            displayedLetters = word.substring(0, index + 1)
            delay(145)
        }

        delay(250)
        taglineVisible = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        colors.background,
                        colors.surfaceVariant,
                        colors.background
                    )
                )
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.copera_logo),
            contentDescription = "Logo COPERA",
            modifier = Modifier
                .size(210.dp)
                .graphicsLayer {
                    alpha = logoAlpha
                    scaleX = logoScale
                    scaleY = logoScale
                },
            contentScale = ContentScale.Fit
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = displayedLetters,
            fontSize = 29.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 5.sp,
            color = colors.primary
        )

        Spacer(modifier = Modifier.height(9.dp))

        Text(
            text = "INVENTORY & QUALITY CONTROL",
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 1.5.sp,
            color = colors.onSurfaceVariant,
            modifier = Modifier.graphicsLayer {
                alpha = taglineAlpha
            }
        )
    }
}
