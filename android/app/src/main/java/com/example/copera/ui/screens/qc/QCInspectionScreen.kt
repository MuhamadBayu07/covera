
package com.example.copera.ui.screens.qc

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.copera.data.model.QCInspectionData
import com.example.copera.data.model.QCPendingData
import com.example.copera.data.model.QCPendingListResponse
import com.example.copera.data.model.QCUnitGroup
import com.example.copera.data.repository.QCRepository
import kotlinx.coroutines.launch

// ============================================================
// HALAMAN UTAMA QC
// Mengatur state, API, navigasi, dan penyimpanan pemeriksaan.
// ============================================================

@Composable
fun QCInspectionScreen() {

    val repository = remember { QCRepository() }
    val scope = rememberCoroutineScope()

    // --------------------------------------------------------
    // STATE DATA
    // --------------------------------------------------------

    var pendingResponse by remember {
        mutableStateOf<QCPendingListResponse?>(null)
    }

    var allInspections by remember {
        mutableStateOf<List<QCInspectionData>>(emptyList())
    }

    var unitGroups by remember {
        mutableStateOf<List<QCUnitGroup>>(emptyList())
    }

    // --------------------------------------------------------
    // STATE NAVIGASI
    // --------------------------------------------------------

    var selectedBatch by remember {
        mutableStateOf<QCPendingData?>(null)
    }

    var selectedHistoryInspection by remember {
        mutableStateOf<QCInspectionData?>(null)
    }

    var selectedSection by remember {
        mutableIntStateOf(0)
    }

    var selectedUnitId by remember {
        mutableStateOf<Int?>(null)
    }

    var selectedHistoryUnitId by remember {
        mutableStateOf<Int?>(null)
    }

    // --------------------------------------------------------
    // STATE FILTER DAN PAGINATION
    // --------------------------------------------------------

    var pendingPage by remember {
        mutableIntStateOf(1)
    }

    var searchInput by remember {
        mutableStateOf("")
    }

    var appliedSearch by remember {
        mutableStateOf("")
    }

    // null          = Semua antrean
    // awaiting_qc   = QC Awal
    // reinspection  = QC Ulang

    var selectedPendingStatus by remember {
        mutableStateOf<String?>(null)
    }

    // --------------------------------------------------------
    // STATE LOADING DAN ERROR
    // --------------------------------------------------------

    var pendingLoading by remember {
        mutableStateOf(true)
    }

    var historyLoading by remember {
        mutableStateOf(true)
    }

    var isSaving by remember {
        mutableStateOf(false)
    }

    var pendingError by remember {
        mutableStateOf<String?>(null)
    }

    var historyError by remember {
        mutableStateOf<String?>(null)
    }

    var detailError by remember {
        mutableStateOf<String?>(null)
    }

    var successMessage by remember {
        mutableStateOf<String?>(null)
    }

    var refreshKey by remember {
        mutableIntStateOf(0)
    }

    // --------------------------------------------------------
    // DATA YANG DITERUSKAN KE HALAMAN DAFTAR
    // --------------------------------------------------------

    val pendingBatches = pendingResponse?.data?.data.orEmpty()
    val inspections = allInspections

    // ========================================================
    // AMBIL DATA ANTREAN QC
    // ========================================================

    LaunchedEffect(
        refreshKey,
        pendingPage,
        appliedSearch,
        selectedUnitId,
        selectedPendingStatus
    ) {

        pendingLoading = true
        pendingError = null

        repository.getPendingBatches(
            page = pendingPage,
            search = appliedSearch,
            unitId = selectedUnitId,
            status = selectedPendingStatus
        ).onSuccess { response ->

            pendingResponse = response

            if (selectedUnitId == null) {
                unitGroups = response.unitGroups.distinctBy {
                    it.unitId
                }
            }

        }.onFailure {

            pendingError = it.message
                ?: "Gagal mengambil antrean QC."

        }

        pendingLoading = false
    }

    // ========================================================
    // AMBIL SELURUH DATA RIWAYAT QC
    // ========================================================

    LaunchedEffect(refreshKey) {

        historyLoading = true
        historyError = null

        val collected = mutableListOf<QCInspectionData>()

        val firstResult = repository.getQCInspections(page = 1)

        if (firstResult.isSuccess) {

            val firstResponse = firstResult.getOrNull()!!

            collected.addAll(firstResponse.data.data)

            val lastPage = firstResponse.data.lastPage

            if (lastPage > 1) {

                for (page in 2..lastPage) {

                    val result = repository.getQCInspections(
                        page = page
                    )

                    if (result.isSuccess) {

                        collected.addAll(
                            result.getOrNull()!!.data.data
                        )

                    } else {

                        historyError = result.exceptionOrNull()?.message
                            ?: "Sebagian riwayat QC gagal dimuat."

                        break
                    }
                }
            }

            allInspections = collected.distinctBy {
                it.id
            }

        } else {

            allInspections = emptyList()

            historyError = firstResult.exceptionOrNull()?.message
                ?: "Gagal mengambil riwayat QC."
        }

        historyLoading = false
    }

    // ========================================================
    // TAMPILAN DAN NAVIGASI
    // ========================================================

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {

        val currentBatch = selectedBatch
        val currentHistory = selectedHistoryInspection

        when {

            // ------------------------------------------------
            // DETAIL PEMERIKSAAN ANTREAN
            // ------------------------------------------------

            currentBatch != null -> {

                QCDetailPage(
                    batch = currentBatch,
                    isSaving = isSaving,
                    errorMessage = detailError,

                    onBack = {
                        if (!isSaving) {
                            selectedBatch = null
                            detailError = null
                        }
                    },

                    onSave = { request ->

                        scope.launch {

                            isSaving = true
                            detailError = null

                            repository.createQCInspection(request)
                                .onSuccess {

                                    selectedBatch = null
                                    selectedSection = 0

                                    selectedUnitId = null
                                    selectedPendingStatus = null

                                    pendingPage = 1

                                    successMessage =
                                        "Pemeriksaan QC berhasil disimpan."

                                    detailError = null

                                    refreshKey++

                                }
                                .onFailure {

                                    detailError = it.message
                                        ?: "Gagal menyimpan pemeriksaan."
                                }

                            isSaving = false
                        }
                    }
                )
            }

            // ------------------------------------------------
            // DETAIL RIWAYAT QC
            // ------------------------------------------------

            currentHistory != null -> {

                QCHistoryDetailPage(
                    inspection = currentHistory,

                    onBack = {
                        selectedHistoryInspection = null
                    }
                )
            }

            // ------------------------------------------------
            // DAFTAR ANTREAN DAN RIWAYAT QC
            // ------------------------------------------------

            else -> {

                QCListPage(
                    pendingBatches = pendingBatches,
                    inspections = inspections,
                    pendingResponse = pendingResponse,
                    unitGroups = unitGroups,

                    selectedSection = selectedSection,
                    selectedUnitId = selectedUnitId,
                    selectedHistoryUnitId = selectedHistoryUnitId,

                    selectedPendingStatus = selectedPendingStatus,

                    pendingLoading = pendingLoading,
                    historyLoading = historyLoading,

                    pendingError = pendingError,
                    historyError = historyError,
                    successMessage = successMessage,

                    searchInput = searchInput,
                    appliedSearch = appliedSearch,

                    onSearchInputChange = {
                        searchInput = it
                    },

                    onSearch = {
                        appliedSearch = searchInput.trim()
                        pendingPage = 1
                        successMessage = null
                    },

                    onSectionChange = {
                        selectedSection = it
                        successMessage = null
                    },

                    onSelectUnit = {
                        selectedUnitId = it
                        pendingPage = 1
                        successMessage = null
                    },

                    onSelectHistoryUnit = {
                        selectedHistoryUnitId = it
                    },

                    onBackToUnits = {
                        selectedUnitId = null
                        pendingPage = 1
                    },

                    onSelectPendingStatus = { status ->
                        selectedPendingStatus = status
                        pendingPage = 1
                        successMessage = null
                    },

                    onRefresh = {
                        successMessage = null
                        refreshKey++
                    },

                    onPendingPageChange = {
                        pendingPage = it
                    },

                    onSelectBatch = {
                        detailError = null
                        selectedBatch = it
                    },

                    onSelectHistoryInspection = {
                        selectedHistoryInspection = it
                    }
                )
            }
        }
    }
}
