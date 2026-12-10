
package com.example.copera.ui.screens.stockadjustments

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.*
import com.example.copera.data.model.StockAdjustment
import com.example.copera.data.model.StockAdjustmentRequest
import com.example.copera.data.repository.StockAdjustmentRepository
import com.example.copera.data.repository.StockOutRepository
import kotlinx.coroutines.launch

@Composable
fun StockAdjustmentsScreen(
    searchQuery: String,
    selectedCategory: Int,
    onCategorySelected: (Int) -> Unit,
    onTransactionClick: (Int) -> Unit = {},
    onFormVisibilityChanged: (Boolean) -> Unit = {}
) {
    val adjustmentRepository = remember { StockAdjustmentRepository() }
    val stockOutRepository = remember { StockOutRepository() }
    val scope = rememberCoroutineScope()

    var adjustments by remember {
        mutableStateOf<List<StockAdjustment>>(emptyList())
    }

    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showForm by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    var formError by remember { mutableStateOf<String?>(null) }
    var refreshKey by remember { mutableIntStateOf(0) }

    LaunchedEffect(showForm) {
        onFormVisibilityChanged(showForm)
    }

    BackHandler(enabled = showForm) {
        if (!isSaving) {
            showForm = false
            formError = null
        }
    }

    LaunchedEffect(refreshKey) {
        isLoading = true
        errorMessage = null

        adjustmentRepository.getStockAdjustments()
            .onSuccess {
                adjustments = it
            }
            .onFailure {
                errorMessage = it.message
                    ?: "Gagal mengambil riwayat penyesuaian stok."
            }

        isLoading = false
    }

    val sortedAdjustments = remember(adjustments) {
        adjustments.sortedWith(
            compareByDescending<StockAdjustment> { it.id }
                .thenByDescending { it.transaction_date }
        )
    }

    val filteredAdjustments = remember(sortedAdjustments, searchQuery) {
        val keyword = searchQuery.trim()

        if (keyword.isBlank()) {
            sortedAdjustments
        } else {
            sortedAdjustments.filter { transaction ->
                transaction.transaction_number.contains(keyword, true) ||
                        transaction.transaction_date.contains(keyword, true) ||
                        transaction.reason.contains(keyword, true) ||
                        transaction.details.any { detail ->
                            detail.product?.name.orEmpty().contains(keyword, true) ||
                                    detail.product?.sku.orEmpty().contains(keyword, true)
                        }
            }
        }
    }

    if (showForm) {
        StockAdjustmentFormPage(
            stockRepository = stockOutRepository,
            isSaving = isSaving,
            errorMessage = formError,
            onBack = {
                if (!isSaving) {
                    showForm = false
                    formError = null
                }
            },
            onSave = { request ->
                scope.launch {
                    isSaving = true
                    formError = null

                    adjustmentRepository.createStockAdjustment(request)
                        .onSuccess {
                            showForm = false
                            refreshKey++
                        }
                        .onFailure {
                            formError = it.message
                                ?: "Gagal menyimpan penyesuaian stok."
                        }

                    isSaving = false
                }
            }
        )
    } else {
        StockAdjustmentListPage(
            adjustments = filteredAdjustments,
            totalAdjustments = adjustments.size,
            searchQuery = searchQuery,
            selectedCategory = selectedCategory,
            onCategorySelected = onCategorySelected,
            isLoading = isLoading,
            errorMessage = errorMessage,
            onRefresh = { refreshKey++ },
            onAddClick = {
                formError = null
                showForm = true
            },
            onTransactionClick = onTransactionClick
        )
    }
}
