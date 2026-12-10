
package com.example.copera.ui.screens.qc

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.copera.data.model.QCInspectionData
import com.example.copera.data.model.QCPendingData
import com.example.copera.data.model.QCPendingListResponse
import com.example.copera.data.model.QCUnitGroup

@Composable
fun QCListPage(
    pendingBatches: List<QCPendingData>,
    inspections: List<QCInspectionData>,
    pendingResponse: QCPendingListResponse?,
    unitGroups: List<QCUnitGroup>,
    selectedSection: Int,
    selectedUnitId: Int?,
    selectedHistoryUnitId: Int?,
    selectedPendingStatus: String?,
    pendingLoading: Boolean,
    historyLoading: Boolean,
    pendingError: String?,
    historyError: String?,
    successMessage: String?,
    searchInput: String,
    appliedSearch: String,
    onSearchInputChange: (String) -> Unit,
    onSearch: () -> Unit,
    onSectionChange: (Int) -> Unit,
    onSelectUnit: (Int) -> Unit,
    onSelectHistoryUnit: (Int?) -> Unit,
    onSelectPendingStatus: (String?) -> Unit,
    onBackToUnits: () -> Unit,
    onRefresh: () -> Unit,
    onPendingPageChange: (Int) -> Unit,
    onSelectBatch: (QCPendingData) -> Unit,
    onSelectHistoryInspection: (QCInspectionData) -> Unit
) {
    val focusManager = LocalFocusManager.current
    val darkTheme = isQCOutDarkTheme()

    val isPendingTab = selectedSection == 0
    val isLoading = if (isPendingTab) pendingLoading else historyLoading
    val errorMessage = if (isPendingTab) pendingError else historyError
    val pendingPagination = pendingResponse?.data
    val summary = pendingResponse?.summary

    val totalPending = summary?.totalBatches
        ?: pendingPagination?.total
        ?: 0
    val initialCount = summary?.initialBatches ?: 0
    val reinspectionCount = summary?.reinspectionBatches ?: 0

    val selectedUnit = unitGroups.firstOrNull {
        it.unitId == selectedUnitId
    }

    val historyUnits = inspections
        .mapNotNull { it.batch?.product?.unit }
        .distinctBy { it.id }
        .sortedBy { it.name ?: it.symbol ?: "" }

    val filteredHistory = inspections.filter { inspection ->
        val product = inspection.batch?.product

        val matchesUnit = selectedHistoryUnitId == null ||
                product?.unit?.id == selectedHistoryUnitId

        val matchesSearch = appliedSearch.isBlank() ||
                product?.name?.contains(appliedSearch, true) == true ||
                product?.sku?.contains(appliedSearch, true) == true

        matchesUnit && matchesSearch
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(QCOutBackground)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(pass = PointerEventPass.Initial)
                    focusManager.clearFocus()
                }
            }
    ) {
        OutlinedTextField(
            value = searchInput,
            onValueChange = onSearchInputChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(top = 12.dp, bottom = 12.dp),
            placeholder = {
                Text(
                    "Cari nama produk, SKU, atau tanggal...",
                    fontSize = 11.sp,
                    color = QCOutMuted
                )
            },
            leadingIcon = {
                QCMagnifierGlyph(Modifier.size(19.dp))
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = QCOutPink,
                unfocusedBorderColor = QCOutBorder,
                focusedContainerColor = QCOutCream,
                unfocusedContainerColor = QCOutCream,
                cursorColor = QCOutRoseDark
            ),
            textStyle = androidx.compose.ui.text.TextStyle(
                fontSize = 12.sp,
                color = QCOutText
            ),
            trailingIcon = {
                TextButton(
                    onClick = {
                        focusManager.clearFocus()
                        onSearch()
                    },
                    enabled = !pendingLoading
                ) {
                    Text(
                        "Cari",
                        color = QCOutRoseDark,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(
                start = 18.dp,
                top = 0.dp,
                end = 18.dp,
                bottom = 28.dp
            )
        ) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 174.dp),
                    shape = RoundedCornerShape(25.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.Transparent
                    ),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .background(QCOutCardBrush)
                    ) {
                        QCSparkles(Modifier.matchParentSize())

                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(19.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        Modifier
                                            .size(7.dp)
                                            .background(
                                                QCOutRoseDark,
                                                RoundedCornerShape(50)
                                            )
                                    )

                                    Spacer(Modifier.width(7.dp))

                                    Text(
                                        "QUALITY CONTROL",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.2.sp,
                                        color = QCOutRoseDark
                                    )
                                }

                                Spacer(Modifier.height(11.dp))

                                Text(
                                    if (isLoading) "..." else if (isPendingTab) {
                                        "$totalPending"
                                    } else {
                                        "${filteredHistory.size}"
                                    },
                                    fontSize = 38.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = QCOutText
                                )

                                Text(
                                    if (isPendingTab) {
                                        "Total antrean pemeriksaan QC"
                                    } else {
                                        "Riwayat pemeriksaan QC"
                                    },
                                    fontSize = 10.sp,
                                    color = QCOutText.copy(alpha = 0.72f)
                                )

                                Spacer(Modifier.height(13.dp))

                                Row(
                                    Modifier
                                        .background(
                                            if (darkTheme) {
                                                Color(0xFF51435B)
                                            } else {
                                                Color.White.copy(alpha = 0.76f)
                                            },
                                            RoundedCornerShape(50)
                                        )
                                        .padding(
                                            horizontal = 11.dp,
                                            vertical = 7.dp
                                        ),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "QC INSPECTION",
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.8.sp,
                                        color = QCOutRoseDark
                                    )

                                    Spacer(Modifier.width(6.dp))
                                    Text("•", color = QCOutPeachDark, fontSize = 11.sp)
                                    Spacer(Modifier.width(5.dp))

                                    Text(
                                        "Inventory",
                                        fontSize = 9.sp,
                                        color = QCOutMuted
                                    )
                                }
                            }

                            QCInspectionIllustration(Modifier.size(116.dp))
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(2.dp, RoundedCornerShape(16.dp))
                        .clip(RoundedCornerShape(16.dp))
                        .background(QCOutSurface)
                        .border(1.dp, QCOutBorder, RoundedCornerShape(16.dp))
                        .padding(5.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    QCSectionButton(
                        text = "Antrean QC",
                        icon = "queue",
                        selected = selectedSection == 0,
                        modifier = Modifier.weight(1f)
                    ) {
                        focusManager.clearFocus()
                        onSectionChange(0)
                    }

                    QCSectionButton(
                        text = "Riwayat QC",
                        icon = "history",
                        selected = selectedSection == 1,
                        modifier = Modifier.weight(1f)
                    ) {
                        focusManager.clearFocus()
                        onSectionChange(1)
                    }
                }
            }

            if (isPendingTab) {
                item {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        QCStatCard(
                            modifier = Modifier.weight(1.15f),
                            title = "Total Antrean",
                            value = if (pendingLoading) "..." else "$totalPending",
                            subtitle = "Semua antrean",
                            icon = "product",
                            accent = QCOutRoseDark,
                            gradient = QCOutIconBrush,
                            selected = selectedPendingStatus == null
                        ) {
                            focusManager.clearFocus()
                            onSelectPendingStatus(null)
                        }

                        QCStatCard(
                            modifier = Modifier.weight(1f),
                            title = "QC Awal",
                            value = if (pendingLoading) "..." else "$initialCount",
                            subtitle = "Pemeriksaan awal",
                            icon = "pass",
                            accent = QCOutGreen,
                            gradient = Brush.linearGradient(
                                listOf(Color(0xFFDDF0E7), Color(0xFFC9E4D8))
                            ),
                            selected = selectedPendingStatus == "awaiting_qc"
                        ) {
                            focusManager.clearFocus()
                            onSelectPendingStatus("awaiting_qc")
                        }

                        QCStatCard(
                            modifier = Modifier.weight(1f),
                            title = "QC Ulang",
                            value = if (pendingLoading) "..." else "$reinspectionCount",
                            subtitle = "Pemeriksaan ulang",
                            icon = "reinspection",
                            accent = QCOutPeachDark,
                            gradient = Brush.linearGradient(
                                listOf(Color(0xFFFFE9DD), Color(0xFFF4DCE6))
                            ),
                            selected = selectedPendingStatus == "reinspection"
                        ) {
                            focusManager.clearFocus()
                            onSelectPendingStatus("reinspection")
                        }
                    }
                }

                if (selectedUnitId == null) {
                    item {
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            QCSectionTitle(
                                "Kelompok Satuan",
                                "Pilih satuan untuk melihat antrean barang."
                            )

                            QCRefreshButton(
                                enabled = !pendingLoading,
                                onClick = {
                                    focusManager.clearFocus()
                                    onRefresh()
                                }
                            )
                        }
                    }

                    if (errorMessage != null) {
                        item {
                            QCErrorMessage(errorMessage) {
                                focusManager.clearFocus()
                                onRefresh()
                            }
                        }
                    } else if (pendingLoading && unitGroups.isEmpty()) {
                        item { QCLoadingState() }
                    } else if (unitGroups.isEmpty()) {
                        item {
                            EmptyQCState(
                                "Tidak Ada Antrean QC",
                                "Barang yang menunggu pemeriksaan akan muncul di sini."
                            )
                        }
                    } else {
                        items(
                            unitGroups.chunked(2),
                            key = { row ->
                                row.joinToString("-") { it.unitId.toString() }
                            }
                        ) { rowGroups ->
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowGroups.forEach { group ->
                                    QCUnitGroupCard(
                                        group = group,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        focusManager.clearFocus()
                                        onSelectUnit(group.unitId)
                                    }
                                }

                                if (rowGroups.size == 1) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                } else {
                    item {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TextButton(
                                onClick = {
                                    focusManager.clearFocus()
                                    onBackToUnits()
                                },
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text("‹", fontSize = 25.sp, color = QCOutRoseDark)
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    "Kembali ke kelompok satuan",
                                    color = QCOutRoseDark,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(19.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = QCOutSurface
                                ),
                                elevation = CardDefaults.cardElevation(2.dp)
                            ) {
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(15.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    QC3DIconTile("unit", Modifier.size(49.dp))
                                    Spacer(Modifier.width(12.dp))

                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            selectedUnit?.unitName ?: "Antrean Satuan",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = QCOutText
                                        )

                                        Spacer(Modifier.height(4.dp))

                                        Text(
                                            "${selectedUnit?.unitSymbol ?: ""} · Daftar barang perlu pemeriksaan",
                                            fontSize = 10.sp,
                                            color = QCOutMuted
                                        )
                                    }

                                    QCStatusBadge(
                                        text = "${pendingPagination?.total ?: pendingBatches.size} batch",
                                        type = "batch",
                                        color = QCOutRoseDark,
                                        backgroundColor = QCOutPinkSoft
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            QCSectionTitle("Daftar Antrean")

                            QCRefreshButton(
                                enabled = !pendingLoading,
                                onClick = {
                                    focusManager.clearFocus()
                                    onRefresh()
                                },
                                label = "Muat ulang"
                            )
                        }
                    }

                    if (errorMessage != null) {
                        item {
                            QCErrorMessage(errorMessage) {
                                focusManager.clearFocus()
                                onRefresh()
                            }
                        }
                    } else if (isLoading) {
                        item { QCLoadingState() }
                    } else if (pendingBatches.isEmpty()) {
                        item {
                            EmptyQCState(
                                "Tidak Ada Antrean",
                                "Belum ada barang dalam kelompok satuan ini."
                            )
                        }
                    } else {
                        items(pendingBatches, key = { it.id }) { batch ->
                            QCPendingCompactRow(batch) {
                                focusManager.clearFocus()
                                onSelectBatch(batch)
                            }
                        }

                        item {
                            PaginationControls(
                                currentPage = pendingPagination?.currentPage ?: 1,
                                lastPage = pendingPagination?.lastPage ?: 1,
                                from = pendingPagination?.from,
                                to = pendingPagination?.to,
                                total = pendingPagination?.total,
                                onPrevious = {
                                    focusManager.clearFocus()
                                    onPendingPageChange(
                                        ((pendingPagination?.currentPage ?: 1) - 1)
                                            .coerceAtLeast(1)
                                    )
                                },
                                onNext = {
                                    focusManager.clearFocus()
                                    onPendingPageChange(
                                        ((pendingPagination?.currentPage ?: 1) + 1)
                                            .coerceAtMost(pendingPagination?.lastPage ?: 1)
                                    )
                                }
                            )
                        }
                    }
                }

                if (successMessage != null) {
                    item {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .background(
                                    if (darkTheme) Color(0xFF293B36)
                                    else Color(0xFFEAF5EF),
                                    RoundedCornerShape(13.dp)
                                )
                                .border(
                                    1.dp,
                                    QCOutGreen.copy(alpha = 0.25f),
                                    RoundedCornerShape(13.dp)
                                )
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            QC3DIconTile("pass", Modifier.size(34.dp))
                            Spacer(Modifier.width(9.dp))

                            Text(
                                successMessage,
                                color = QCOutGreen,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            } else {
                item {
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        QCSectionTitle(
                            "Riwayat Pemeriksaan",
                            "Hasil pemeriksaan QC yang sudah disimpan."
                        )

                        QCRefreshButton(
                            enabled = !historyLoading,
                            onClick = {
                                focusManager.clearFocus()
                                onRefresh()
                            }
                        )
                    }
                }

                if (historyLoading) {
                    item { QCLoadingState() }
                } else if (inspections.isEmpty() && historyError != null) {
                    item {
                        QCErrorMessage(historyError) {
                            focusManager.clearFocus()
                            onRefresh()
                        }
                    }
                } else if (inspections.isEmpty()) {
                    item {
                        EmptyQCState(
                            "Belum Ada Riwayat QC",
                            "Hasil pemeriksaan yang sudah disimpan akan muncul di sini."
                        )
                    }
                } else {
                    if (historyError != null) {
                        item {
                            Text(
                                "Beberapa data riwayat belum berhasil dimuat: $historyError",
                                color = QCOutOrange,
                                fontSize = 10.sp
                            )
                        }
                    }

                    item {
                        QCSectionTitle(
                            "Filter Satuan",
                            "Pilih satuan untuk menyaring riwayat."
                        )
                    }

                    item {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val firstRowUnits = historyUnits.take(2)

                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                QCHistoryUnitCard(
                                    "Semua",
                                    "Semua satuan",
                                    inspections.size,
                                    selectedHistoryUnitId == null,
                                    Modifier.weight(1f)
                                ) {
                                    focusManager.clearFocus()
                                    onSelectHistoryUnit(null)
                                }

                                firstRowUnits.forEach { unit ->
                                    val count = inspections.count {
                                        it.batch?.product?.unit?.id == unit.id
                                    }

                                    QCHistoryUnitCard(
                                        unit.name ?: "Satuan",
                                        unit.symbol ?: "-",
                                        count,
                                        selectedHistoryUnitId == unit.id,
                                        Modifier.weight(1f)
                                    ) {
                                        focusManager.clearFocus()
                                        onSelectHistoryUnit(
                                            if (selectedHistoryUnitId == unit.id) null
                                            else unit.id
                                        )
                                    }
                                }

                                repeat((2 - firstRowUnits.size).coerceAtLeast(0)) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }

                            historyUnits.drop(2).chunked(3).forEach { rowUnits ->
                                Row(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    rowUnits.forEach { unit ->
                                        val count = inspections.count {
                                            it.batch?.product?.unit?.id == unit.id
                                        }

                                        QCHistoryUnitCard(
                                            unit.name ?: "Satuan",
                                            unit.symbol ?: "-",
                                            count,
                                            selectedHistoryUnitId == unit.id,
                                            Modifier.weight(1f)
                                        ) {
                                            focusManager.clearFocus()
                                            onSelectHistoryUnit(
                                                if (selectedHistoryUnitId == unit.id) null
                                                else unit.id
                                            )
                                        }
                                    }

                                    repeat(3 - rowUnits.size) {
                                        Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            QCSectionTitle(
                                if (selectedHistoryUnitId == null) {
                                    "Semua Riwayat"
                                } else {
                                    "Hasil Filter"
                                }
                            )

                            Text(
                                "${filteredHistory.size} data",
                                fontSize = 10.sp,
                                color = QCOutMuted
                            )
                        }
                    }

                    if (filteredHistory.isEmpty()) {
                        item {
                            EmptyQCState(
                                "Data Tidak Ditemukan",
                                "Tidak ada riwayat yang sesuai dengan pencarian atau satuan ini."
                            )
                        }
                    } else {
                        items(
                            filteredHistory.chunked(2),
                            key = { row ->
                                row.joinToString("-") { it.id.toString() }
                            }
                        ) { rowInspections ->
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(9.dp)
                            ) {
                                rowInspections.forEach { inspection ->
                                    QCHistoryCompactCard(
                                        inspection,
                                        Modifier.weight(1f)
                                    ) {
                                        focusManager.clearFocus()
                                        onSelectHistoryInspection(inspection)
                                    }
                                }

                                if (rowInspections.size == 1) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
