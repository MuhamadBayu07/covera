package com.example.copera.ui.screens.qc

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.copera.data.model.QCInspectionRequest
import com.example.copera.data.model.QCPendingData
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

// ============================================================
// QC DETAIL - PASTEL GALAXY LIGHT & DARK THEME
// Komponen tema dan UI digunakan bersama oleh halaman detail QC
// dan halaman detail riwayat QC.
// ============================================================

@Composable
internal fun isDetailDarkTheme(): Boolean {
    return MaterialTheme.colorScheme.background.luminance() < 0.5f
}

internal val DetailBackground: Color
    @Composable get() = if (isDetailDarkTheme()) Color(0xFF191620) else Color(0xFFFBF7FA)

internal val DetailSurface: Color
    @Composable get() = if (isDetailDarkTheme()) Color(0xFF26212F) else Color(0xFFFFFEFF)

internal val DetailPink: Color
    @Composable get() = if (isDetailDarkTheme()) Color(0xFFDDB6D2) else Color(0xFFD49AB5)

internal val DetailPinkSoft: Color
    @Composable get() = if (isDetailDarkTheme()) Color(0xFF453447) else Color(0xFFF5E3EC)

internal val DetailRoseDark: Color
    @Composable get() = if (isDetailDarkTheme()) Color(0xFFE3C1DB) else Color(0xFF95627F)

internal val DetailText: Color
    @Composable get() = if (isDetailDarkTheme()) Color(0xFFF4ECF8) else Color(0xFF51434F)

internal val DetailMuted: Color
    @Composable get() = if (isDetailDarkTheme()) Color(0xFFB8AABD) else Color(0xFF9A8996)

internal val DetailBorder: Color
    @Composable get() = if (isDetailDarkTheme()) Color(0xFF44394F) else Color(0xFFF0E5ED)

internal val DetailGreen: Color
    @Composable get() = if (isDetailDarkTheme()) Color(0xFF9BD7B9) else Color(0xFF70B99D)

internal val DetailRed: Color
    @Composable get() = if (isDetailDarkTheme()) Color(0xFFEBA7B3) else Color(0xFFD98291)

internal val DetailOrange: Color
    @Composable get() = if (isDetailDarkTheme()) Color(0xFFEAC18A) else Color(0xFFE8B36F)

internal val DetailSoftGreen: Color
    @Composable get() = if (isDetailDarkTheme()) Color(0xFF293D36) else Color(0xFFE8F5EF)

internal val DetailSoftRed: Color
    @Composable get() = if (isDetailDarkTheme()) Color(0xFF49313B) else Color(0xFFF6E2E7)

internal val DetailSoftYellow: Color
    @Composable get() = if (isDetailDarkTheme()) Color(0xFF493D2D) else Color(0xFFFFF0D9)

internal val DetailSoftLavender: Color
    @Composable get() = if (isDetailDarkTheme()) Color(0xFF393147) else Color(0xFFF0E8F5)

internal val DetailCardBrush: Brush
    @Composable get() = if (isDetailDarkTheme()) {
        Brush.linearGradient(listOf(Color(0xFF393044), Color(0xFF332B40), Color(0xFF3C303E)))
    } else {
        Brush.linearGradient(listOf(Color(0xFFFFF0F5), Color(0xFFF0E5F7), Color(0xFFFFEDE3)))
    }

internal val DetailSoftBrush: Brush
    @Composable get() = if (isDetailDarkTheme()) {
        Brush.linearGradient(listOf(Color(0xFF302A3A), Color(0xFF332C40), Color(0xFF382E3C)))
    } else {
        Brush.linearGradient(listOf(Color(0xFFFFF8FA), Color(0xFFF5EDF8), Color(0xFFFFF5EF)))
    }

internal val DetailIconBrush: Brush
    @Composable get() = if (isDetailDarkTheme()) {
        Brush.linearGradient(listOf(Color(0xFF514057), Color(0xFF453B5B), Color(0xFF59404D)))
    } else {
        Brush.linearGradient(listOf(Color(0xFFF5D9E5), Color(0xFFE1D3EF), Color(0xFFFFE3D5)))
    }

internal val DetailButtonBrush: Brush
    @Composable get() = if (isDetailDarkTheme()) {
        Brush.linearGradient(listOf(Color(0xFF896783), Color(0xFF755E8B), Color(0xFF62527F)))
    } else {
        Brush.linearGradient(listOf(Color(0xFFE5B6CC), Color(0xFFC69DBF), Color(0xFFA98CB9)))
    }

// ============================================================
// SHARED DETAIL CARD
// ============================================================

@Composable
internal fun QCDetailCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = DetailSurface),
        elevation = CardDefaults.cardElevation(2.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, DetailBorder)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(15.dp),
            content = content
        )
    }
}

// ============================================================
// CUSTOM CANVAS ICONS
// ============================================================

@Composable
internal fun QCDetailGlyph(
    type: String,
    modifier: Modifier = Modifier
) {
    val outline = if (isDetailDarkTheme()) Color(0xFFD1B4D1) else Color(0xFF98718F)

    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val line = size.minDimension * 0.055f

        fun drawBox() {
            val top = Path().apply {
                moveTo(w * 0.17f, h * 0.32f)
                lineTo(w * 0.50f, h * 0.13f)
                lineTo(w * 0.83f, h * 0.32f)
                lineTo(w * 0.50f, h * 0.51f)
                close()
            }
            drawPath(top, Brush.linearGradient(listOf(Color(0xFFFFE9E0), Color(0xFFE5CBE9))))
            drawPath(top, outline, style = Stroke(line))

            val left = Path().apply {
                moveTo(w * 0.17f, h * 0.32f)
                lineTo(w * 0.50f, h * 0.51f)
                lineTo(w * 0.50f, h * 0.88f)
                lineTo(w * 0.17f, h * 0.69f)
                close()
            }
            drawPath(left, Color(0xFFE9C2D5))
            drawPath(left, outline, style = Stroke(line))

            val right = Path().apply {
                moveTo(w * 0.50f, h * 0.51f)
                lineTo(w * 0.83f, h * 0.32f)
                lineTo(w * 0.83f, h * 0.69f)
                lineTo(w * 0.50f, h * 0.88f)
                close()
            }
            drawPath(right, Color(0xFFD6C3E6))
            drawPath(right, outline, style = Stroke(line))
            drawLine(Color.White.copy(alpha = 0.9f), Offset(w * 0.50f, h * 0.52f), Offset(w * 0.50f, h * 0.85f), line)
        }

        fun drawCheck() {
            drawCircle(Brush.linearGradient(listOf(Color(0xFFDDF1E7), Color(0xFFB8DEC9))), w * 0.36f, Offset(w * 0.50f, h * 0.50f))
            drawCircle(Color(0xFF79AD96), w * 0.36f, Offset(w * 0.50f, h * 0.50f), style = Stroke(line))
            val path = Path().apply {
                moveTo(w * 0.29f, h * 0.51f)
                lineTo(w * 0.44f, h * 0.65f)
                lineTo(w * 0.73f, h * 0.34f)
            }
            drawPath(path, Color(0xFF648F7B), style = Stroke(width = line * 2.1f, cap = androidx.compose.ui.graphics.StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round))
        }

        fun drawCross() {
            drawCircle(Brush.linearGradient(listOf(Color(0xFFF6DCE2), Color(0xFFEBC0CD))), w * 0.36f, Offset(w * 0.50f, h * 0.50f))
            drawCircle(Color(0xFFC77D8D), w * 0.36f, Offset(w * 0.50f, h * 0.50f), style = Stroke(line))
            drawLine(Color(0xFFB96D7E), Offset(w * 0.36f, h * 0.36f), Offset(w * 0.64f, h * 0.64f), line * 2f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
            drawLine(Color(0xFFB96D7E), Offset(w * 0.64f, h * 0.36f), Offset(w * 0.36f, h * 0.64f), line * 2f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
        }

        fun drawRepeat() {
            drawArc(Color(0xFFB58A9F), 35f, 285f, false, Offset(w * 0.20f, h * 0.20f), Size(w * 0.60f, h * 0.60f), style = Stroke(width = line * 1.8f, cap = androidx.compose.ui.graphics.StrokeCap.Round))
            val arrow = Path().apply {
                moveTo(w * 0.73f, h * 0.13f)
                lineTo(w * 0.86f, h * 0.22f)
                lineTo(w * 0.70f, h * 0.29f)
            }
            drawPath(arrow, Color(0xFFB58A9F), style = Stroke(width = line * 1.8f, cap = androidx.compose.ui.graphics.StrokeCap.Round))
            drawCircle(Color(0xFFEAD5E3), w * 0.10f, Offset(w * 0.50f, h * 0.50f))
        }

        fun drawCalendar() {
            drawRoundRect(Brush.linearGradient(listOf(Color(0xFFFFE9E0), Color(0xFFE7D6ED))), Offset(w * 0.18f, h * 0.23f), Size(w * 0.64f, h * 0.59f), CornerRadius(w * 0.08f))
            drawRoundRect(outline, Offset(w * 0.18f, h * 0.23f), Size(w * 0.64f, h * 0.59f), CornerRadius(w * 0.08f), style = Stroke(line))
            drawRoundRect(Color(0xFFD9B5CC), Offset(w * 0.18f, h * 0.23f), Size(w * 0.64f, h * 0.17f), CornerRadius(w * 0.06f))
            drawLine(Color(0xFF98718F), Offset(w * 0.34f, h * 0.15f), Offset(w * 0.34f, h * 0.32f), line * 1.5f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
            drawLine(Color(0xFF98718F), Offset(w * 0.66f, h * 0.15f), Offset(w * 0.66f, h * 0.32f), line * 1.5f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
            listOf(Offset(0.34f, 0.53f), Offset(0.50f, 0.53f), Offset(0.66f, 0.53f), Offset(0.34f, 0.68f), Offset(0.50f, 0.68f), Offset(0.66f, 0.68f)).forEach {
                drawCircle(Color(0xFFB58A9F), w * 0.035f, Offset(w * it.x, h * it.y))
            }
        }

        fun drawNote() {
            drawRoundRect(Brush.linearGradient(listOf(Color(0xFFFFE9E0), Color(0xFFE5D7EF))), Offset(w * 0.24f, h * 0.12f), Size(w * 0.54f, h * 0.76f), CornerRadius(w * 0.07f))
            drawRoundRect(outline, Offset(w * 0.24f, h * 0.12f), Size(w * 0.54f, h * 0.76f), CornerRadius(w * 0.07f), style = Stroke(line))
            for (i in 0..2) {
                val y = h * (0.39f + i * 0.15f)
                drawLine(Color(0xFFB58A9F), Offset(w * 0.34f, y), Offset(w * if (i == 2) 0.60f else 0.68f, y), line * 1.1f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
            }
            drawLine(Color.White.copy(alpha = 0.9f), Offset(w * 0.35f, h * 0.27f), Offset(w * 0.64f, h * 0.27f), line)
        }

        fun drawWarehouse() {
            drawRoundRect(Brush.linearGradient(listOf(Color(0xFFE9DDF0), Color(0xFFD2BBD9))), Offset(w * 0.13f, h * 0.31f), Size(w * 0.74f, h * 0.52f), CornerRadius(w * 0.05f))
            drawRoundRect(outline, Offset(w * 0.13f, h * 0.31f), Size(w * 0.74f, h * 0.52f), CornerRadius(w * 0.05f), style = Stroke(line))
            val roof = Path().apply {
                moveTo(w * 0.08f, h * 0.34f)
                lineTo(w * 0.50f, h * 0.10f)
                lineTo(w * 0.92f, h * 0.34f)
            }
            drawPath(roof, Color(0xFF98718F), style = Stroke(width = line * 1.5f, cap = androidx.compose.ui.graphics.StrokeCap.Round))
            drawRoundRect(Color(0xFFFFF5F2), Offset(w * 0.40f, h * 0.54f), Size(w * 0.20f, h * 0.29f), CornerRadius(w * 0.03f))
            drawRoundRect(outline, Offset(w * 0.40f, h * 0.54f), Size(w * 0.20f, h * 0.29f), CornerRadius(w * 0.03f), style = Stroke(line))
        }

        fun drawBack() {
            drawLine(outline, Offset(w * 0.72f, h * 0.50f), Offset(w * 0.27f, h * 0.50f), line * 1.8f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
            drawLine(outline, Offset(w * 0.27f, h * 0.50f), Offset(w * 0.48f, h * 0.29f), line * 1.8f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
            drawLine(outline, Offset(w * 0.27f, h * 0.50f), Offset(w * 0.48f, h * 0.71f), line * 1.8f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
        }

        fun drawSave() {
            drawRoundRect(Brush.linearGradient(listOf(Color(0xFFFFE9E0), Color(0xFFE5D7EF))), Offset(w * 0.17f, h * 0.17f), Size(w * 0.66f, h * 0.66f), CornerRadius(w * 0.08f))
            drawRoundRect(outline, Offset(w * 0.17f, h * 0.17f), Size(w * 0.66f, h * 0.66f), CornerRadius(w * 0.08f), style = Stroke(line))
            drawRoundRect(Color(0xFFFFF9F4), Offset(w * 0.31f, h * 0.17f), Size(w * 0.38f, h * 0.23f), CornerRadius(w * 0.03f))
            drawRoundRect(Color(0xFFE8C8D9), Offset(w * 0.31f, h * 0.54f), Size(w * 0.38f, h * 0.29f), CornerRadius(w * 0.04f))
        }

        when (type) {
            "product", "box" -> drawBox()
            "pass" -> drawCheck()
            "fail" -> drawCross()
            "reinspection", "repeat" -> drawRepeat()
            "date" -> drawCalendar()
            "note" -> drawNote()
            "warehouse" -> drawWarehouse()
            "back" -> drawBack()
            "save" -> drawSave()
            "history", "summary", "total", "detail" -> drawNote()
            else -> drawBox()
        }
    }
}

@Composable
internal fun QCDetailIconTile(
    type: String,
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.Dp = 42.dp
) {
    Box(
        modifier = modifier.size(size).background(DetailIconBrush, RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center
    ) {
        QCDetailGlyph(type = type, modifier = Modifier.size(size * 0.76f))
    }
}

// ============================================================
// SHARED HEADER
// ============================================================

@Composable
internal fun QCDetailHeader(
    title: String,
    subtitle: String,
    onBack: () -> Unit,
    trailing: (@Composable () -> Unit)? = null
) {
    Surface(color = DetailSurface.copy(alpha = 0.97f), shadowElevation = 2.dp) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(onClick = onBack, shape = RoundedCornerShape(14.dp), color = DetailPinkSoft) {
                Box(Modifier.size(43.dp), contentAlignment = Alignment.Center) {
                    QCDetailGlyph("back", Modifier.size(22.dp))
                }
            }
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = DetailText)
                Spacer(Modifier.height(3.dp))
                Text(subtitle, fontSize = 10.sp, color = DetailMuted)
            }
            trailing?.invoke()
        }
    }
    HorizontalDivider(color = DetailBorder)
}

@Composable
internal fun QCDetailIntro(
    title: String,
    description: String,
    iconType: String = "product"
) {
    Row(
        modifier = Modifier.fillMaxWidth().background(DetailCardBrush, RoundedCornerShape(20.dp)).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = DetailText)
            Spacer(Modifier.height(6.dp))
            Text(description, fontSize = 11.sp, lineHeight = 16.sp, color = DetailMuted)
        }
        Spacer(Modifier.width(10.dp))
        QCDetailIconTile(type = iconType, size = 59.dp)
    }
}

@Composable
internal fun QCDetailSectionHeading(title: String, subtitle: String) {
    Column {
        Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = DetailText)
        Spacer(Modifier.height(4.dp))
        Text(subtitle, fontSize = 10.sp, lineHeight = 15.sp, color = DetailMuted)
    }
}

@Composable
internal fun QCDetailField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Decimal,
    leadingIcon: (@Composable () -> Unit)? = null,
    minLines: Int = 1,
    maxLines: Int = 1
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text(placeholder, fontSize = 11.sp, color = DetailMuted) },
        leadingIcon = leadingIcon,
        singleLine = minLines == 1 && maxLines == 1,
        minLines = minLines,
        maxLines = maxLines,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = DetailPink,
            unfocusedBorderColor = DetailBorder,
            focusedLabelColor = DetailRoseDark,
            cursorColor = DetailRoseDark,
            focusedTextColor = DetailText,
            unfocusedTextColor = DetailText,
            focusedContainerColor = DetailSurface,
            unfocusedContainerColor = DetailSurface
        ),
        textStyle = androidx.compose.ui.text.TextStyle(fontSize = 12.sp, color = DetailText)
    )
}

@Composable
internal fun QCDetailResultField(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    type: String,
    color: Color,
    onValueChange: (String) -> Unit
) {
    Column(
        modifier = modifier.background(DetailSoftBrush, RoundedCornerShape(16.dp))
            .border(1.dp, DetailBorder, RoundedCornerShape(16.dp)).padding(9.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        QCDetailIconTile(type = type, size = 39.dp)
        Spacer(Modifier.height(7.dp))
        Text(title, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = color)
        Spacer(Modifier.height(5.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = { Text("0", fontSize = 11.sp, color = DetailMuted) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            shape = RoundedCornerShape(11.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = color,
                unfocusedBorderColor = DetailBorder,
                focusedContainerColor = DetailSurface,
                unfocusedContainerColor = DetailSurface,
                focusedTextColor = DetailText,
                unfocusedTextColor = DetailText,
                cursorColor = color
            ),
            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 12.sp, color = DetailText, fontWeight = FontWeight.SemiBold)
        )
    }
}

@Composable
internal fun QCDetailInfoCard(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    icon: String
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(19.dp),
        colors = CardDefaults.cardColors(containerColor = DetailSurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, DetailBorder),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(Modifier.fillMaxWidth().background(DetailSoftBrush).padding(12.dp)) {
            QCDetailIconTile(icon, size = 39.dp)
            Spacer(Modifier.height(9.dp))
            Text(label, fontSize = 10.sp, color = DetailMuted)
            Spacer(Modifier.height(4.dp))
            Text(value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DetailText, maxLines = 2)
        }
    }
}

@Composable
internal fun QCDetailSummaryCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    type: String,
    color: Color
) {
    Column(
        modifier = modifier.background(DetailSoftBrush, RoundedCornerShape(16.dp))
            .border(1.dp, DetailBorder, RoundedCornerShape(16.dp))
            .padding(vertical = 12.dp, horizontal = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        QCDetailIconTile(type, size = 39.dp)
        Spacer(Modifier.height(8.dp))
        Text(title, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = color)
        Spacer(Modifier.height(5.dp))
        Text(value, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = DetailText)
    }
}

@Composable
internal fun QCDetailInfoRow(label: String, value: String, icon: String) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        QCDetailIconTile(icon, size = 36.dp)
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            Text(label, fontSize = 10.sp, color = DetailMuted)
            Spacer(Modifier.height(3.dp))
            Text(value, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = DetailText)
        }
    }
}

// ============================================================
// DETAIL PEMERIKSAAN ANTREAN QC
// ============================================================

@Composable
fun QCDetailPage(
    batch: QCPendingData,
    isSaving: Boolean,
    errorMessage: String?,
    onBack: () -> Unit,
    onSave: (QCInspectionRequest) -> Unit
) {
    var inspectedQuantity by remember(batch.id) { mutableStateOf(formatQuantity(batch.quantity)) }
    var passedQuantity by remember(batch.id) { mutableStateOf("") }
    var failedQuantity by remember(batch.id) { mutableStateOf("") }
    var reinspectionQuantity by remember(batch.id) { mutableStateOf("") }
    var inspectionDate by remember(batch.id) {
        mutableStateOf(SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()))
    }
    var notes by remember(batch.id) { mutableStateOf("") }
    var validationError by remember(batch.id) { mutableStateOf<String?>(null) }

    val isReinspection = batch.stockStatus == "reinspection"
    val unitName = batch.product?.unit?.name ?: batch.product?.unit?.symbol ?: "unit"

    val inspected = parseQCNumber(inspectedQuantity)
    val passed = parseQCNumber(passedQuantity)
    val failed = parseQCNumber(failedQuantity)
    val reinspection = parseQCNumber(reinspectionQuantity)
    val totalResults = (passed ?: 0.0) + (failed ?: 0.0) + (reinspection ?: 0.0)
    val isTotalValid = inspected != null && inspected > 0 && abs(inspected - totalResults) <= 0.0005

    Column(Modifier.fillMaxSize().background(DetailBackground)) {
        QCDetailHeader(
            title = "Pemeriksaan QC",
            subtitle = "Detail pemeriksaan barang",
            onBack = onBack,
            trailing = {
                QCStatusBadge(
                    text = if (isReinspection) "QC ULANG" else "QC AWAL",
                    type = if (isReinspection) "reinspection" else "initial",
                    color = if (isReinspection) DetailOrange else DetailPink,
                    backgroundColor = if (isReinspection) DetailSoftYellow else DetailPinkSoft
                )
            }
        )

        Column(
            modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            QCDetailIntro(
                title = "Form Pemeriksaan Kualitas",
                description = "Lengkapi data pemeriksaan dan masukkan hasil pengecekan barang sebelum disimpan.",
                iconType = "summary"
            )

            QCDetailCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    QCPhoto(
                        name = batch.product?.name,
                        modifier = Modifier.width(78.dp),
                        height = 78.dp,
                        imageUrl = batch.product?.imageUrl ?: batch.product?.image
                    )
                    Spacer(Modifier.width(13.dp))
                    Column(Modifier.weight(1f)) {
                        Text(batch.product?.name ?: "Produk tidak diketahui", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = DetailText)
                        Spacer(Modifier.height(6.dp))
                        Text("SKU: ${batch.product?.sku ?: "-"}", fontSize = 10.sp, color = DetailMuted)
                        Spacer(Modifier.height(4.dp))
                        Text("Batch: ${batch.batch?.batchNumber ?: "-"}", fontSize = 10.sp, color = DetailMuted)
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QCDetailInfoCard(
                    modifier = Modifier.weight(1f),
                    label = "Gudang",
                    value = batch.warehouse?.name ?: "-",
                    icon = "warehouse"
                )
                QCDetailInfoCard(
                    modifier = Modifier.weight(1f),
                    label = "Jumlah antrean",
                    value = "${formatQuantity(batch.quantity)} $unitName",
                    icon = "product"
                )
            }

            QCDetailCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    QCDetailSectionHeading(
                        "Data Pemeriksaan",
                        "Masukkan jumlah barang yang diperiksa dan tanggal pelaksanaan."
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Column(Modifier.weight(1f)) {
                            FormLabelQC("Jumlah diperiksa")
                            QCDetailField(
                                value = inspectedQuantity,
                                onValueChange = { inspectedQuantity = it; validationError = null },
                                placeholder = "Jumlah"
                            )
                        }
                        Column(Modifier.weight(1f)) {
                            FormLabelQC("Tanggal pemeriksaan")
                            QCDetailField(
                                value = inspectionDate,
                                onValueChange = { inspectionDate = it; validationError = null },
                                placeholder = "YYYY-MM-DD",
                                keyboardType = KeyboardType.Text,
                                leadingIcon = { QCDetailGlyph("date", Modifier.size(19.dp)) }
                            )
                        }
                    }
                }
            }

            QCDetailCard {
                Column(verticalArrangement = Arrangement.spacedBy(13.dp)) {
                    QCDetailSectionHeading(
                        "Hasil Pemeriksaan",
                        "Masukkan jumlah barang berdasarkan hasil pemeriksaan QC."
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        QCDetailResultField(
                            modifier = Modifier.weight(1f),
                            title = "Lolos",
                            value = passedQuantity,
                            color = DetailGreen,
                            type = "pass"
                        ) { passedQuantity = it; validationError = null }

                        QCDetailResultField(
                            modifier = Modifier.weight(1f),
                            title = "Gagal",
                            value = failedQuantity,
                            color = DetailRed,
                            type = "fail"
                        ) { failedQuantity = it; validationError = null }

                        QCDetailResultField(
                            modifier = Modifier.weight(1f),
                            title = "QC Ulang",
                            value = reinspectionQuantity,
                            color = DetailOrange,
                            type = "reinspection"
                        ) { reinspectionQuantity = it; validationError = null }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .background(
                                if (isTotalValid) Brush.linearGradient(listOf(DetailSoftGreen, DetailSoftGreen.copy(alpha = 0.75f))) else DetailSoftBrush,
                                RoundedCornerShape(16.dp)
                            )
                            .border(1.dp, if (isTotalValid) DetailGreen.copy(alpha = 0.35f) else DetailBorder, RoundedCornerShape(16.dp))
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("Total hasil pemeriksaan", fontSize = 10.sp, color = DetailMuted)
                            Spacer(Modifier.height(5.dp))
                            Text(
                                "${formatQuantity(totalResults)} / ${inspectedQuantity.ifBlank { "0" }}",
                                fontSize = 19.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isTotalValid) DetailGreen else DetailText
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(unitName, fontSize = 10.sp, color = DetailMuted)
                        }
                        QCDetailIconTile(type = if (isTotalValid) "pass" else "total", size = 49.dp)
                    }
                }
            }

            QCDetailCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    QCDetailIconTile("note", size = 43.dp)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("Catatan Pemeriksaan", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DetailText)
                        Text("Keterangan tambahan (opsional)", fontSize = 10.sp, color = DetailMuted)
                    }
                }
                Spacer(Modifier.height(12.dp))
                QCDetailField(
                    value = notes,
                    onValueChange = { notes = it },
                    placeholder = "Tambahkan catatan pemeriksaan...",
                    keyboardType = KeyboardType.Text,
                    minLines = 2,
                    maxLines = 4
                )
            }

            validationError?.let { QCErrorMessage(it) {} }
            errorMessage?.let { QCErrorMessage(it) {} }
            Spacer(Modifier.height(5.dp))
        }

        Surface(color = DetailSurface.copy(alpha = 0.98f), shadowElevation = 8.dp) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 13.dp)) {
                Button(
                    onClick = {
                        val inspectedValue = parseQCNumber(inspectedQuantity)
                        val passedValue = parseQCNumber(passedQuantity)
                        val failedValue = parseQCNumber(failedQuantity)
                        val reinspectionValue = parseQCNumber(reinspectionQuantity)

                        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                            isLenient = false
                        }
                        val validDate = try {
                            val parsed = dateFormat.parse(inspectionDate)
                            parsed != null && dateFormat.format(parsed) == inspectionDate
                        } catch (_: Exception) {
                            false
                        }

                        val sum = (passedValue ?: 0.0) + (failedValue ?: 0.0) + (reinspectionValue ?: 0.0)

                        validationError = when {
                            inspectedValue == null || inspectedValue <= 0.0 -> "Jumlah diperiksa harus lebih dari 0."
                            inspectedValue > batch.quantity + 0.0005 -> "Jumlah diperiksa melebihi antrean."
                            passedValue != null && passedValue < 0.0 -> "Jumlah lolos QC tidak valid."
                            failedValue != null && failedValue < 0.0 -> "Jumlah gagal QC tidak valid."
                            reinspectionValue != null && reinspectionValue < 0.0 -> "Jumlah QC ulang tidak valid."
                            abs(inspectedValue - sum) > 0.0005 -> "Total hasil harus sama dengan jumlah diperiksa."
                            !validDate -> "Tanggal tidak valid. Gunakan YYYY-MM-DD."
                            else -> null
                        }

                        if (validationError == null) {
                            onSave(
                                QCInspectionRequest(
                                    batchId = batch.batchId,
                                    inspectionStage = if (isReinspection) "reinspection" else "initial",
                                    inspectionDate = inspectionDate,
                                    inspectedQuantity = inspectedValue!!,
                                    passedQuantity = passedValue ?: 0.0,
                                    failedQuantity = failedValue ?: 0.0,
                                    reinspectionQuantity = reinspectionValue ?: 0.0,
                                    notes = notes.trim().takeIf { it.isNotBlank() }
                                )
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(53.dp).shadow(4.dp, RoundedCornerShape(16.dp)),
                    enabled = !isSaving,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DetailRoseDark,
                        disabledContainerColor = DetailRoseDark.copy(alpha = 0.5f)
                    ),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Box(Modifier.fillMaxSize().background(DetailButtonBrush), contentAlignment = Alignment.Center) {
                        if (isSaving) {
                            CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                QCDetailGlyph("save", Modifier.size(21.dp))
                                Spacer(Modifier.width(9.dp))
                                Text("Simpan Pemeriksaan", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}