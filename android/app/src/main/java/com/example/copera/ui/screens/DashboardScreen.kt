
package com.example.copera.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.MoveToInbox
import androidx.compose.material.icons.filled.Outbox
import androidx.compose.material.icons.filled.Warehouse
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.copera.data.model.DashboardData
import com.example.copera.data.model.StockMovementSummary
import com.example.copera.data.model.UserData
import com.example.copera.data.repository.DashboardRepository
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
    user: UserData,
    onProductClick: () -> Unit = {},
    onWarehouseClick: () -> Unit = {},
    onStockInClick: () -> Unit = {},
    onStockOutClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {}
) {
    val colors = MaterialTheme.colorScheme
    val roleName = user.role?.name ?: "Pengguna"

    // TANGGAL DAN JAM LOKAL PERANGKAT
    val indonesiaLocale = remember {
        Locale("id", "ID")
    }

    var currentDateTime by remember {
        mutableStateOf(Date())
    }

    LaunchedEffect(Unit) {
        while (true) {
            currentDateTime = Date()
            delay(1_000L)
        }
    }

    val dateText = remember(currentDateTime) {
        SimpleDateFormat("EEEE, d MMMM yyyy", indonesiaLocale)
            .format(currentDateTime)
            .replaceFirstChar {
                it.titlecase(indonesiaLocale)
            }
    }

    val timeText = remember(currentDateTime) {
        SimpleDateFormat("HH.mm", indonesiaLocale)
            .format(currentDateTime)
    }

    val repository = remember {
        DashboardRepository()
    }

    val lifecycleOwner = LocalLifecycleOwner.current

    var dashboardData by remember {
        mutableStateOf<DashboardData?>(null)
    }

    var isLoading by remember {
        mutableStateOf(true)
    }

    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }

    var movementSummary by remember {
        mutableStateOf<StockMovementSummary?>(null)
    }

    var summaryLoading by remember {
        mutableStateOf(true)
    }

    var summaryError by remember {
        mutableStateOf<String?>(null)
    }

    var refreshKey by remember {
        mutableIntStateOf(0)
    }

    var hasLoadedOnce by remember {
        mutableStateOf(false)
    }

    // MEMUAT DATA DASHBOARD
    LaunchedEffect(refreshKey) {
        isLoading = true
        errorMessage = null

        val result = repository.getDashboard()

        result
            .onSuccess { data ->
                dashboardData = data
            }
            .onFailure { error ->
                errorMessage = error.message
                    ?: "Gagal mengambil data dashboard."
            }

        isLoading = false
        hasLoadedOnce = true
    }

    // MEMUAT RINGKASAN AKTIVITAS ALL TIME
    LaunchedEffect(refreshKey) {
        summaryLoading = true
        summaryError = null

        val result = repository.getStockMovementSummary()

        result
            .onSuccess { data ->
                movementSummary = data
            }
            .onFailure { error ->
                summaryError = error.message
                    ?: "Gagal mengambil ringkasan aktivitas."
            }

        summaryLoading = false
    }

    // MEMPERBARUI DATA KETIKA KEMBALI KE APLIKASI
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && hasLoadedOnce) {
                refreshKey++
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // DATA STATISTIK INVENTARIS
    val productValue = when {
        isLoading && dashboardData == null -> "..."
        dashboardData != null -> dashboardData!!.totalProducts.toString()
        else -> "—"
    }

    val warehouseValue = when {
        isLoading && dashboardData == null -> "..."
        dashboardData != null -> dashboardData!!.totalWarehouses.toString()
        else -> "—"
    }

    val stockInValue = when {
        isLoading && dashboardData == null -> "..."
        dashboardData != null ->
            dashboardData!!.todayTransactions.stockIn.toString()
        else -> "—"
    }

    val stockOutValue = when {
        isLoading && dashboardData == null -> "..."
        dashboardData != null ->
            dashboardData!!.todayTransactions.stockOut.toString()
        else -> "—"
    }

    // DATA STOK QC
    val summary = dashboardData?.stockSummary

    val awaitingQty = summary?.awaitingQc
        ?.toString()?.toFloatOrNull() ?: 0f

    val availableQty = summary?.available
        ?.toString()?.toFloatOrNull() ?: 0f

    val failedQty = summary?.failed
        ?.toString()?.toFloatOrNull() ?: 0f

    val reinspectionQty = summary?.reinspection
        ?.toString()?.toFloatOrNull() ?: 0f

    // JUMLAH BATCH QC
    val batchSummary = summary?.batchSummary

    val awaitingQcBatchCount = batchSummary?.awaitingQc ?: 0
    val totalQcBatchCount = batchSummary?.total ?: 0

    val awaitingQcBatchRatio = if (totalQcBatchCount > 0) {
        (awaitingQcBatchCount.toFloat() / totalQcBatchCount.toFloat())
            .coerceIn(0f, 1f)
    } else {
        0f
    }

    val awaitingQcBatchValue = when {
        isLoading && dashboardData == null -> "..."
        dashboardData == null -> "—"
        else -> "$awaitingQcBatchCount Batch"
    }

    val awaitingQcBatchDescription = when {
        isLoading && dashboardData == null -> "Memuat data batch..."
        dashboardData == null -> "Data batch tidak tersedia"
        totalQcBatchCount == 0 -> "Belum ada batch QC"
        else -> "Dari $totalQcBatchCount total batch QC"
    }

    // RASIO KARTU STATUS QC LAINNYA
    val totalStock = (
            awaitingQty +
                    availableQty +
                    failedQty +
                    reinspectionQty
            ).coerceAtLeast(0f)

    fun stockRatio(value: Float): Float {
        return if (totalStock > 0f) {
            (value / totalStock).coerceIn(0f, 1f)
        } else {
            0f
        }
    }

    val availableRatio = stockRatio(availableQty)
    val failedRatio = stockRatio(failedQty)
    val reinspectionRatio = stockRatio(reinspectionQty)

    // TAMPILAN UTAMA
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = colors.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            DashboardHeader(
                userName = user.name,
                roleName = roleName,
                dateText = dateText,
                timeText = timeText,
                onSettingsClick = onSettingsClick
            )

            Spacer(modifier = Modifier.height(22.dp))

            // RINGKASAN INVENTARIS
            Column {
                Text(
                    text = "Ringkasan Inventaris",
                    color = colors.onBackground,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Pantauan inventaris perusahaan",
                    color = colors.onSurfaceVariant,
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // STATISTIK INVENTARIS
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DashboardMetricTile(
                    title = "Produk",
                    value = productValue,
                    icon = Icons.Filled.Inventory2,
                    accent = colors.primary,
                    backgroundColor = colors.primaryContainer,
                    modifier = Modifier.weight(1f),
                    onClick = onProductClick
                )

                DashboardMetricTile(
                    title = "Gudang",
                    value = warehouseValue,
                    icon = Icons.Filled.Warehouse,
                    accent = colors.tertiary,
                    backgroundColor = colors.tertiaryContainer,
                    modifier = Modifier.weight(1f),
                    onClick = onWarehouseClick
                )

                DashboardMetricTile(
                    title = "Masuk",
                    value = stockInValue,
                    icon = Icons.Filled.MoveToInbox,
                    accent = colors.secondary,
                    backgroundColor = colors.secondaryContainer,
                    modifier = Modifier.weight(1f),
                    onClick = onStockInClick
                )

                DashboardMetricTile(
                    title = "Keluar",
                    value = stockOutValue,
                    icon = Icons.Filled.Outbox,
                    accent = colors.error,
                    backgroundColor = colors.errorContainer,
                    modifier = Modifier.weight(1f),
                    onClick = onStockOutClick
                )
            }

            // RINGKASAN STOK & QC
            Spacer(modifier = Modifier.height(25.dp))

            Column {
                Text(
                    text = "Ringkasan Stok & QC",
                    color = colors.onBackground,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Pantauan kondisi dan kualitas persediaan",
                    color = colors.onSurfaceVariant,
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // KARTU UTAMA DAN TIGA KARTU MINI
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(218.dp),
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                DashboardQcMainTile(
                    title = "Menunggu QC",
                    value = awaitingQcBatchValue,
                    description = awaitingQcBatchDescription,
                    ratio = awaitingQcBatchRatio,
                    isLoading = isLoading && dashboardData == null,
                    hasData = dashboardData != null,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    DashboardQcMiniTile(
                        title = "Tersedia",
                        value = if (isLoading && dashboardData == null) {
                            "..."
                        } else if (dashboardData != null) {
                            formatDashboardQuantity(availableQty)
                        } else {
                            "—"
                        },
                        description = "Stok siap digunakan",
                        ratio = availableRatio,
                        visualType = QcVisualType.AVAILABLE,
                        accent = colors.tertiary,
                        visualColor = colors.tertiary,
                        trackColor = colors.tertiaryContainer,
                        backgroundColor = colors.surfaceVariant,
                        modifier = Modifier.weight(1f)
                    )

                    DashboardQcMiniTile(
                        title = "Inspeksi Ulang",
                        value = if (isLoading && dashboardData == null) {
                            "..."
                        } else if (dashboardData != null) {
                            formatDashboardQuantity(reinspectionQty)
                        } else {
                            "—"
                        },
                        description = "Perlu diperiksa lagi",
                        ratio = reinspectionRatio,
                        visualType = QcVisualType.REINSPECTION,
                        accent = colors.secondary,
                        visualColor = colors.secondary,
                        trackColor = colors.secondaryContainer,
                        backgroundColor = colors.surfaceVariant,
                        modifier = Modifier.weight(1f)
                    )

                    DashboardQcMiniTile(
                        title = "Gagal QC",
                        value = if (isLoading && dashboardData == null) {
                            "..."
                        } else if (dashboardData != null) {
                            formatDashboardQuantity(failedQty)
                        } else {
                            "—"
                        },
                        description = "Tidak lolos pemeriksaan",
                        ratio = failedRatio,
                        visualType = QcVisualType.FAILED,
                        accent = colors.error,
                        visualColor = colors.error,
                        trackColor = colors.errorContainer,
                        backgroundColor = colors.surfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // PESAN ERROR DASHBOARD
            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(14.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = colors.errorContainer
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 0.dp
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        Text(
                            text = "Data dashboard gagal dimuat",
                            color = colors.onErrorContainer,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )

                        Spacer(modifier = Modifier.height(5.dp))

                        Text(
                            text = errorMessage ?: "",
                            color = colors.onErrorContainer,
                            fontSize = 11.sp
                        )

                        TextButton(
                            onClick = {
                                refreshKey++
                            },
                            contentPadding = PaddingValues(
                                horizontal = 0.dp,
                                vertical = 4.dp
                            )
                        ) {
                            Text(
                                text = "Coba Lagi",
                                color = colors.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // AKTIVITAS INVENTARIS ALL TIME
            Spacer(modifier = Modifier.height(25.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(
                            colors.primaryContainer,
                            RoundedCornerShape(11.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.BarChart,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column {
                    Text(
                        text = "Aktivitas Inventaris",
                        color = colors.onBackground,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Jumlah seluruh aktivitas stok (All Time)",
                        color = colors.onSurfaceVariant,
                        fontSize = 11.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(13.dp))

            DashboardActivitySummarySection(
                summary = movementSummary,
                isLoading = summaryLoading,
                errorMessage = summaryError,
                onRetry = {
                    refreshKey++
                }
            )

            Spacer(modifier = Modifier.height(22.dp))
        }
    }
}
