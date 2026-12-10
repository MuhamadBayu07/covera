
package com.example.copera.ui.screens.warehouses

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.copera.data.model.WarehouseData
import com.example.copera.data.model.WarehouseRequest
import com.example.copera.data.repository.WarehouseRepository
import kotlinx.coroutines.launch

@Composable
fun WarehousesScreen() {
    val repository = remember { WarehouseRepository() }
    val scope = rememberCoroutineScope()

    var warehouses by remember { mutableStateOf<List<WarehouseData>>(emptyList()) }
    var searchText by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("Semua") }

    var showForm by remember { mutableStateOf(false) }
    var selectedWarehouse by remember { mutableStateOf<WarehouseData?>(null) }
    var detailWarehouse by remember { mutableStateOf<WarehouseData?>(null) }
    var warehouseToDelete by remember { mutableStateOf<WarehouseData?>(null) }

    var isLoading by remember { mutableStateOf(true) }
    var isSaving by remember { mutableStateOf(false) }
    var isDeleting by remember { mutableStateOf(false) }
    var updatingWarehouseIds by remember { mutableStateOf<Set<Int>>(emptySet()) }

    var errorMessage by remember { mutableStateOf("") }
    var infoMessage by remember { mutableStateOf("") }
    var saveError by remember { mutableStateOf("") }
    var detailLoading by remember { mutableStateOf(false) }
    var detailError by remember { mutableStateOf("") }

    fun loadData() {
        scope.launch {
            isLoading = true
            errorMessage = ""

            val result = repository.getWarehouses()

            result.onSuccess { warehouses = it }
            result.onFailure {
                errorMessage = it.message ?: "Gagal mengambil data gudang."
            }

            isLoading = false
        }
    }

    LaunchedEffect(Unit) {
        loadData()
    }

    LaunchedEffect(detailWarehouse?.id) {
        val warehouseId = detailWarehouse?.id ?: return@LaunchedEffect

        detailLoading = true
        detailError = ""

        val result = repository.getWarehouseDetail(warehouseId)

        result.onSuccess { latestWarehouse ->
            if (detailWarehouse?.id == warehouseId) {
                detailWarehouse = latestWarehouse
            }
        }

        result.onFailure {
            detailError = it.message ?: "Gagal mengambil detail gudang terbaru."
        }

        detailLoading = false
    }

    val filteredWarehouses = warehouses
        .filter { warehouse ->
            val query = searchText.trim()

            val matchesSearch =
                warehouse.name.contains(query, ignoreCase = true) ||
                        warehouse.code.contains(query, ignoreCase = true) ||
                        (warehouse.address ?: "").contains(query, ignoreCase = true)

            val matchesStatus = when (selectedFilter) {
                "Aktif" -> warehouse.isActive
                "Nonaktif" -> !warehouse.isActive
                else -> true
            }

            matchesSearch && matchesStatus
        }
        .sortedByDescending { it.id }

    if (showForm) {
        WarehouseFormPage(
            warehouse = selectedWarehouse,
            isSaving = isSaving,
            saveError = saveError,
            onClearSaveError = { saveError = "" },
            onBack = {
                if (!isSaving) {
                    showForm = false
                    saveError = ""
                }
            },
            onSave = { request ->
                if (!isSaving) {
                    scope.launch {
                        isSaving = true
                        saveError = ""

                        val editingWarehouse = selectedWarehouse

                        val result = if (editingWarehouse == null) {
                            repository.createWarehouse(request)
                        } else {
                            repository.updateWarehouse(editingWarehouse.id, request)
                        }

                        result.onSuccess {
                            showForm = false
                            selectedWarehouse = null
                            saveError = ""

                            infoMessage = if (editingWarehouse != null) {
                                "Data gudang berhasil diperbarui."
                            } else {
                                "Gudang baru berhasil ditambahkan."
                            }

                            loadData()
                        }

                        result.onFailure {
                            saveError = it.message ?: "Gagal menyimpan data gudang."
                        }

                        isSaving = false
                    }
                }
            }
        )
    } else if (detailWarehouse != null) {
        WarehouseDetailPage(
            warehouse = detailWarehouse!!,
            isLoading = detailLoading,
            errorMessage = detailError,
            onBack = {
                detailWarehouse = null
                detailError = ""
            },
            onEdit = {
                selectedWarehouse = detailWarehouse
                detailWarehouse = null
                saveError = ""
                showForm = true
            }
        )
    } else {
        GalaxyBackdrop {
            Column(Modifier.fillMaxSize()) {
                Column(
                    Modifier.fillMaxWidth()
                        .background(GalaxyHeaderGradient)
                        .padding(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 19.dp)
                ) {
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("Manajemen Gudang", fontSize = 22.sp,
                                fontWeight = FontWeight.Bold, color = GalaxyText)
                            Spacer(Modifier.height(5.dp))
                            Text("Kelola lokasi dan informasi penyimpanan barang",
                                fontSize = 12.sp, color = GalaxyRoseDark)
                        }

                        Warehouse3DIllustration(
                            Modifier.size(91.dp, 83.dp),
                            compact = true
                        )
                    }

                    Spacer(Modifier.height(15.dp))

                    Surface(
                        Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(17.dp),
                        color = GalaxySurface,
                        border = BorderStroke(1.dp, GalaxyBorder),
                        shadowElevation = 2.dp
                    ) {
                        Row(
                            Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Outlined.Search, "Cari gudang",
                                tint = GalaxyRoseDark, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(10.dp))

                            Box(Modifier.weight(1f)) {
                                if (searchText.isEmpty()) {
                                    Text("Cari nama, kode, atau alamat gudang...",
                                        color = GalaxyMuted, fontSize = 11.sp)
                                }

                                BasicTextField(
                                    value = searchText,
                                    onValueChange = { searchText = it },
                                    singleLine = true,
                                    textStyle = TextStyle(fontSize = 12.sp, color = GalaxyText),
                                    cursorBrush = SolidColor(GalaxyRoseDark),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            if (searchText.isNotEmpty()) {
                                IconButton(
                                    onClick = { searchText = "" },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(Icons.Outlined.Close, "Hapus pencarian",
                                        tint = GalaxyMuted, modifier = Modifier.size(17.dp))
                                }
                            }
                        }
                    }
                }

                LazyColumn(
                    Modifier.fillMaxWidth().weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(11.dp)
                        ) {
                            WarehouseSummaryCard(
                                "TOTAL GUDANG", warehouses.size.toString(),
                                Modifier.weight(1f), GalaxyPinkSoft, 0
                            )
                            WarehouseSummaryCard(
                                "GUDANG AKTIF",
                                warehouses.count { it.isActive }.toString(),
                                Modifier.weight(1f), GalaxyPeach, 1
                            )
                        }
                    }

                    item {
                        Button(
                            onClick = {
                                selectedWarehouse = null
                                saveError = ""
                                showForm = true
                            },
                            Modifier.fillMaxWidth().height(53.dp),
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GalaxyPink,
                                contentColor = Color.White
                            ),
                            elevation = ButtonDefaults.buttonElevation(
                                defaultElevation = 3.dp,
                                pressedElevation = 0.dp
                            )
                        ) {
                            Icon(Icons.Outlined.Add, null, modifier = Modifier.size(19.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Tambah Gudang", fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold)
                        }
                    }

                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            Text("Status Gudang", fontSize = 14.sp,
                                fontWeight = FontWeight.Bold, color = GalaxyText)

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                WarehouseFilterChip("Semua", selectedFilter == "Semua",
                                    GalaxyRoseDark, { selectedFilter = "Semua" },
                                    Modifier.weight(1f))
                                WarehouseFilterChip("Aktif", selectedFilter == "Aktif",
                                    GalaxyGreen, { selectedFilter = "Aktif" },
                                    Modifier.weight(1f))
                                WarehouseFilterChip("Nonaktif", selectedFilter == "Nonaktif",
                                    GalaxyRed, { selectedFilter = "Nonaktif" },
                                    Modifier.weight(1f))
                            }
                        }
                    }

                    if (errorMessage.isNotBlank()) {
                        item {
                            WarehouseMessageCard(errorMessage, true, "Coba lagi") {
                                loadData()
                            }
                        }
                    }

                    if (infoMessage.isNotBlank()) {
                        item {
                            WarehouseMessageCard(infoMessage, false, "Tutup") {
                                infoMessage = ""
                            }
                        }
                    }

                    item {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Daftar Gudang", fontSize = 17.sp,
                                fontWeight = FontWeight.Bold, color = GalaxyText)
                            Text("${filteredWarehouses.size} lokasi",
                                fontSize = 11.sp, color = GalaxyMuted)
                        }
                    }

                    if (isLoading) {
                        item {
                            Box(
                                Modifier.fillMaxWidth().height(170.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = GalaxyPink, strokeWidth = 3.dp)
                            }
                        }
                    } else if (filteredWarehouses.isEmpty()) {
                        item {
                            WarehouseEmptyState(
                                if (searchText.isNotBlank()) "Gudang tidak ditemukan"
                                else "Belum ada data gudang"
                            )
                        }
                    } else {
                        items(
                            count = filteredWarehouses.size,
                            key = { index -> filteredWarehouses[index].id }
                        ) { index ->
                            val warehouse = filteredWarehouses[index]

                            WarehouseCard(
                                warehouse = warehouse,
                                isUpdating = warehouse.id in updatingWarehouseIds,
                                onClick = { detailWarehouse = warehouse },
                                onEdit = {
                                    selectedWarehouse = warehouse
                                    saveError = ""
                                    showForm = true
                                },
                                onToggleStatus = {
                                    if (warehouse.id !in updatingWarehouseIds) {
                                        scope.launch {
                                            updatingWarehouseIds =
                                                updatingWarehouseIds + warehouse.id

                                            val request = WarehouseRequest(
                                                code = warehouse.code,
                                                name = warehouse.name,
                                                address = warehouse.address,
                                                description = warehouse.description,
                                                isActive = !warehouse.isActive
                                            )

                                            val result = repository.updateWarehouse(
                                                warehouse.id, request
                                            )

                                            result.onSuccess {
                                                infoMessage = if (it.isActive) {
                                                    "Gudang berhasil diaktifkan."
                                                } else {
                                                    "Gudang berhasil dinonaktifkan."
                                                }
                                                loadData()
                                            }

                                            result.onFailure {
                                                errorMessage = it.message
                                                    ?: "Gagal mengubah status gudang."
                                            }

                                            updatingWarehouseIds =
                                                updatingWarehouseIds - warehouse.id
                                        }
                                    }
                                },
                                onDelete = { warehouseToDelete = warehouse }
                            )
                        }
                    }
                }
            }
        }
    }

    warehouseToDelete?.let { warehouse ->
        AlertDialog(
            onDismissRequest = {
                if (!isDeleting) warehouseToDelete = null
            },
            title = {
                Text("Hapus Gudang", color = GalaxyText, fontWeight = FontWeight.Bold)
            },
            text = {
                Text(
                    "Apakah kamu yakin ingin menghapus gudang ${warehouse.name}? Data gudang yang memiliki riwayat transaksi atau stok tidak dapat dihapus.",
                    color = GalaxyMuted
                )
            },
            confirmButton = {
                TextButton(
                    enabled = !isDeleting,
                    onClick = {
                        if (!isDeleting) {
                            scope.launch {
                                isDeleting = true
                                val result = repository.deleteWarehouse(warehouse.id)

                                result.onSuccess {
                                    warehouseToDelete = null
                                    infoMessage = it
                                    loadData()
                                }

                                result.onFailure {
                                    warehouseToDelete = null
                                    errorMessage = it.message ?: "Gudang tidak dapat dihapus."
                                }

                                isDeleting = false
                            }
                        }
                    }
                ) {
                    if (isDeleting) {
                        CircularProgressIndicator(
                            Modifier.size(17.dp), strokeWidth = 2.dp, color = GalaxyPink
                        )
                    } else {
                        Text("Hapus", color = GalaxyRed)
                    }
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isDeleting,
                    onClick = { warehouseToDelete = null }
                ) {
                    Text("Batal", color = GalaxyMuted)
                }
            },
            containerColor = GalaxySurface,
            shape = RoundedCornerShape(23.dp)
        )
    }
}
