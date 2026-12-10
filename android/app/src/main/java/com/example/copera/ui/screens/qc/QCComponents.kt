
package com.example.copera.ui.screens.qc

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.FactCheck
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import java.math.BigDecimal
import java.util.Locale

// ============================================================
// GALAXY PASTEL THEME
// ============================================================

val Navy = Color(0xFF303653)
val Background = Color(0xFFFAF8FC)
val Muted = Color(0xFF9295A8)
val BorderColor = Color(0xFFECE8F2)

val Lavender = Color(0xFFB9A9E8)
val Green = Color(0xFF70B99D)
val Red = Color(0xFFE58FA7)
val Orange = Color(0xFFE8B36F)

val SoftLavender = Color(0xFFF0EDFC)
val SoftGreen = Color(0xFFEDF8F2)
val SoftRed = Color(0xFFFFF0F3)
val SoftYellow = Color(0xFFFFF8E8)

val LavenderGradient = Brush.linearGradient(
    colors = listOf(
        Color(0xFFE4DDF8),
        Color(0xFFC8BCEC)
    )
)

// ============================================================
// THEME HELPER
// ============================================================

@Composable
private fun isQCDarkTheme(): Boolean {
    return MaterialTheme.colorScheme.background.luminance() < 0.5f
}

private val QCDarkBackground = Color(0xFF191620)
private val QCDarkSurface = Color(0xFF26212F)
private val QCDarkBorder = Color(0xFF44394F)
private val QCDarkText = Color(0xFFF4ECF8)
private val QCDarkMuted = Color(0xFFB8AABD)
private val QCDarkLavender = Color(0xFFD0B8F0)

// ============================================================
// HELPER URL FOTO PRODUK
// ============================================================

private fun isQCEmulator(): Boolean {
    return Build.FINGERPRINT.startsWith("generic") ||
            Build.FINGERPRINT.startsWith("unknown") ||
            Build.MODEL.contains("Emulator", ignoreCase = true) ||
            Build.MODEL.contains("Android SDK built for", ignoreCase = true) ||
            Build.HARDWARE.contains("goldfish", ignoreCase = true) ||
            Build.HARDWARE.contains("ranchu", ignoreCase = true)
}

private fun resolveQCImageUrl(rawUrl: String?): String? {
    val url = rawUrl?.trim()?.takeIf { it.isNotBlank() }
        ?: return null

    val host = if (isQCEmulator()) {
        "10.0.2.2"
    } else {
        "127.0.0.1"
    }

    return when {
        url.startsWith("http://127.0.0.1:8000") ->
            url.replace(
                "http://127.0.0.1:8000",
                "http://$host:8000"
            )

        url.startsWith("http://localhost:8000") ->
            url.replace(
                "http://localhost:8000",
                "http://$host:8000"
            )

        url.startsWith("http://10.0.2.2:8000") ->
            url.replace(
                "http://10.0.2.2:8000",
                "http://$host:8000"
            )

        url.startsWith("/storage/") ->
            "http://$host:8000$url"

        url.startsWith("storage/") ->
            "http://$host:8000/$url"

        url.startsWith("http://") || url.startsWith("https://") ->
            url

        else ->
            "http://$host:8000/${url.trimStart('/')}"
    }
}

// ============================================================
// MATERIAL ICON HELPER
// ============================================================

@Composable
fun QCIcon(
    type: String,
    modifier: Modifier = Modifier,
    tint: Color = Navy
) {
    val image: ImageVector = when (type) {
        "product" -> Icons.Default.Inventory2
        "warehouse" -> Icons.Default.Warehouse
        "queue" -> Icons.Default.PendingActions
        "qc" -> Icons.AutoMirrored.Filled.FactCheck
        "initial" -> Icons.Default.AssignmentTurnedIn
        "reinspection" -> Icons.Default.Autorenew
        "pass" -> Icons.Default.CheckCircle
        "fail" -> Icons.Default.Cancel
        "search" -> Icons.Default.Search
        "date" -> Icons.Default.CalendarToday
        "refresh" -> Icons.Default.Refresh
        "history" -> Icons.Default.History
        "unit" -> Icons.Default.Category
        "batch" -> Icons.Default.Inventory
        "note" -> Icons.Default.Description
        "detail" -> Icons.Default.Visibility
        "summary" -> Icons.Default.Assessment
        "save" -> Icons.Default.Save
        "warning" -> Icons.Default.Warning
        "total" -> Icons.Default.Calculate
        "back" -> Icons.AutoMirrored.Filled.ArrowBack
        "next" -> Icons.AutoMirrored.Filled.ArrowForward
        else -> Icons.Default.Inventory2
    }

    Icon(
        imageVector = image,
        contentDescription = null,
        modifier = modifier,
        tint = tint
    )
}

// ============================================================
// KOMPONEN IKON
// ============================================================

@Composable
fun QCIconTile(
    type: String,
    modifier: Modifier = Modifier,
    gradient: Brush = LavenderGradient,
    size: Dp = 44.dp,
    iconSize: Dp = 21.dp,
    tint: Color = Navy
) {
    val isDark = isQCDarkTheme()

    val tileGradient = if (isDark && gradient == LavenderGradient) {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFF57446A),
                Color(0xFF3C304B)
            )
        )
    } else {
        gradient
    }

    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = 3.dp,
                shape = RoundedCornerShape(14.dp)
            )
            .clip(RoundedCornerShape(14.dp))
            .background(tileGradient),
        contentAlignment = Alignment.Center
    ) {
        QCIcon(
            type = type,
            modifier = Modifier.size(iconSize),
            tint = if (isDark && tint == Navy) {
                Color(0xFFE9D8F5)
            } else {
                tint
            }
        )
    }
}

// ============================================================
// JUDUL SECTION
// ============================================================

@Composable
fun QCSectionTitle(
    title: String,
    subtitle: String? = null
) {
    val isDark = isQCDarkTheme()

    Column {
        Text(
            text = title,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = if (isDark) QCDarkText else Navy
        )

        if (subtitle != null) {
            Spacer(Modifier.height(3.dp))

            Text(
                text = subtitle,
                fontSize = 10.sp,
                color = if (isDark) QCDarkMuted else Muted
            )
        }
    }
}

// ============================================================
// FOTO PRODUK
// ============================================================

@Composable
fun QCPhoto(
    name: String?,
    modifier: Modifier = Modifier,
    height: Dp = 90.dp,
    imageUrl: String? = null
) {
    val isDark = isQCDarkTheme()

    val photoUrl = remember(imageUrl) {
        resolveQCImageUrl(imageUrl)
    }

    var imageFailed by remember(photoUrl) {
        mutableStateOf(false)
    }

    val photoBackground = if (isDark) {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFF332B3E),
                Color(0xFF282230)
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFFFFFAFC),
                Color(0xFFF5F1FC)
            )
        )
    }

    Box(
        modifier = modifier
            .height(height)
            .clip(RoundedCornerShape(13.dp))
            .background(photoBackground)
            .border(
                width = 1.dp,
                color = if (isDark) QCDarkBorder else BorderColor,
                shape = RoundedCornerShape(13.dp)
            )
            .semantics {
                contentDescription = name?.let {
                    "Foto produk $it"
                } ?: "Foto produk"
            },
        contentAlignment = Alignment.Center
    ) {
        if (photoUrl != null && !imageFailed) {
            AsyncImage(
                model = photoUrl,
                contentDescription = name?.let {
                    "Foto produk $it"
                } ?: "Foto produk",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                onError = {
                    imageFailed = true
                }
            )
        } else {
            QCIconTile(
                type = "product",
                size = 48.dp,
                iconSize = 27.dp
            )
        }
    }
}

// ============================================================
// BADGE STATUS
// ============================================================

@Composable
fun QCStatusBadge(
    text: String,
    type: String,
    color: Color,
    backgroundColor: Color
) {
    Row(
        modifier = Modifier
            .background(
                backgroundColor,
                RoundedCornerShape(9.dp)
            )
            .padding(
                horizontal = 9.dp,
                vertical = 6.dp
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        QCIcon(
            type = type,
            modifier = Modifier.size(13.dp),
            tint = color
        )

        Text(
            text = text,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

// ============================================================
// PESAN ERROR
// ============================================================

@Composable
fun QCErrorMessage(
    message: String,
    onRetry: () -> Unit
) {
    val isDark = isQCDarkTheme()

    val errorBackground = if (isDark) {
        Color(0xFF3B2634)
    } else {
        SoftRed
    }

    val errorColor = if (isDark) {
        Color(0xFFFFA9BC)
    } else {
        Red
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                errorBackground,
                RoundedCornerShape(13.dp)
            )
            .border(
                width = 1.dp,
                color = errorColor.copy(alpha = 0.25f),
                shape = RoundedCornerShape(13.dp)
            )
            .padding(13.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            QCIcon(
                type = "warning",
                modifier = Modifier.size(17.dp),
                tint = errorColor
            )

            Spacer(Modifier.width(7.dp))

            Text(
                text = message,
                color = errorColor,
                fontSize = 11.sp
            )
        }

        TextButton(
            onClick = onRetry,
            contentPadding = PaddingValues(0.dp)
        ) {
            Text(
                text = "Coba Lagi",
                color = if (isDark) QCDarkLavender else Lavender,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// ============================================================
// LOADING STATE
// ============================================================

@Composable
fun QCLoadingState() {
    val isDark = isQCDarkTheme()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(145.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator(
                color = if (isDark) QCDarkLavender else Lavender,
                strokeWidth = 3.dp
            )

            Spacer(Modifier.height(10.dp))

            Text(
                text = "Memuat data...",
                fontSize = 11.sp,
                color = if (isDark) QCDarkMuted else Muted
            )
        }
    }
}

// ============================================================
// TOMBOL TAB QC
// ============================================================

@Composable
fun QCSectionButton(
    text: String,
    icon: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val isDark = isQCDarkTheme()

    val selectedBackground = if (isDark) {
        Color(0xFF493852)
    } else {
        SoftLavender
    }

    val selectedColor = if (isDark) {
        QCDarkLavender
    } else {
        Lavender
    }

    val normalColor = if (isDark) {
        QCDarkMuted
    } else {
        Muted
    }

    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) {
            selectedBackground
        } else {
            Color.Transparent
        }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            QCIcon(
                type = icon,
                modifier = Modifier.size(16.dp),
                tint = if (selected) selectedColor else normalColor
            )

            Spacer(Modifier.width(6.dp))

            Text(
                text = text,
                fontSize = 12.sp,
                fontWeight = if (selected) {
                    FontWeight.Bold
                } else {
                    FontWeight.Medium
                },
                color = if (selected) selectedColor else normalColor
            )
        }
    }
}

// ============================================================
// EMPTY STATE
// ============================================================

@Composable
fun EmptyQCState(
    title: String,
    description: String
) {
    val isDark = isQCDarkTheme()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 165.dp)
            .shadow(
                elevation = 2.dp,
                shape = RoundedCornerShape(17.dp)
            )
            .clip(RoundedCornerShape(17.dp))
            .background(
                if (isDark) QCDarkSurface else Color.White
            )
            .border(
                width = 1.dp,
                color = if (isDark) QCDarkBorder else BorderColor,
                shape = RoundedCornerShape(17.dp)
            )
            .padding(18.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            QCIconTile(
                type = "history",
                size = 48.dp
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDark) QCDarkText else Navy
            )

            Spacer(Modifier.height(5.dp))

            Text(
                text = description,
                fontSize = 10.sp,
                color = if (isDark) QCDarkMuted else Muted
            )
        }
    }
}

// ============================================================
// LABEL FORM
// ============================================================

@Composable
fun FormLabelQC(text: String) {
    val isDark = isQCDarkTheme()

    Text(
        text = text,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = if (isDark) QCDarkText else Navy,
        modifier = Modifier.padding(bottom = 6.dp)
    )
}

// ============================================================
// FORMAT ANGKA
// ============================================================

fun parseQCNumber(value: String): Double? {
    return value.trim()
        .replace(",", ".")
        .toDoubleOrNull()
}

fun formatQuantity(value: Double): String {
    if (!value.isFinite()) return "0"

    return BigDecimal.valueOf(value)
        .stripTrailingZeros()
        .toPlainString()
}
