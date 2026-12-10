
package com.example.copera.ui.screens.stockins

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.copera.TransactionCategorySelector
import com.example.copera.data.model.StockInData
import com.example.copera.data.repository.ProductRepository
import com.example.copera.data.repository.StockInRepository
import com.example.copera.data.repository.WarehouseRepository
import kotlinx.coroutines.launch

// =====================================================
// MAIN STOCK IN SCREEN
// =====================================================

@Composable
fun StockInsScreen(
    searchQuery: String,
    selectedCategory: Int,
    onCategorySelected: (Int) -> Unit,
    onTransactionClick: (Int) -> Unit,
    onCreateFormVisibilityChanged: (Boolean) -> Unit = {}
) {
    val stockInRepository = remember {
        StockInRepository()
    }

    val productRepository = remember {
        ProductRepository()
    }

    val warehouseRepository = remember {
        WarehouseRepository()
    }

    val viewModel = remember {
        StockInViewModel(
            stockInRepository = stockInRepository,
            productRepository = productRepository,
            warehouseRepository = warehouseRepository
        )
    }

    val scope = rememberCoroutineScope()

    var showForm by remember {
        mutableStateOf(false)
    }

    // =====================================================
    // INITIAL DATA LOADING
    // =====================================================

    LaunchedEffect(Unit) {
        launch {
            viewModel.loadStockIns()
        }

        launch {
            viewModel.loadOptions()
        }
    }

    LaunchedEffect(showForm) {
        onCreateFormVisibilityChanged(showForm)
    }

    // =====================================================
    // SORT STOCK IN
    // =====================================================

    val sortedStockIns = remember(viewModel.stockIns) {
        viewModel.stockIns.sortedWith(
            compareByDescending<StockInData> {
                it.id
            }.thenByDescending {
                it.transactionDate ?: ""
            }
        )
    }

    // =====================================================
    // SEARCH FILTER
    // =====================================================

    val filteredStockIns = remember(
        sortedStockIns,
        searchQuery
    ) {
        val keyword = searchQuery.trim()

        if (keyword.isBlank()) {
            sortedStockIns
        } else {
            sortedStockIns.filter { transaction ->

                val transactionNumber =
                    transaction.transactionNumber.orEmpty()

                val transactionDate =
                    transaction.transactionDate.orEmpty()
                        .replace("T", " ")

                val productMatches = transaction.details.any { detail ->
                    detail.product?.name.orEmpty()
                        .contains(keyword, ignoreCase = true) ||
                            detail.product?.sku.orEmpty()
                                .contains(keyword, ignoreCase = true)
                }

                transactionNumber.contains(
                    keyword,
                    ignoreCase = true
                ) ||
                        transactionDate.contains(
                            keyword,
                            ignoreCase = true
                        ) ||
                        productMatches
            }
        }
    }

    // =====================================================
    // MAIN LAYOUT
    // =====================================================

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = InBackground
    ) {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            InGalaxyBackground()

            if (showForm) {

                // =====================================================
                // STOCK IN FORM
                // =====================================================

                StockInCreatePage(
                    products = viewModel.products,
                    warehouses = viewModel.warehouses,
                    isLoadingOptions = viewModel.isLoadingOptions,
                    optionsError = viewModel.optionsError,
                    isSaving = viewModel.isSaving,
                    errorMessage = viewModel.formError,

                    productUnitConversions = viewModel.productUnitConversions,
                    isLoadingConversions = viewModel.isLoadingConversions,
                    conversionError = viewModel.conversionError,

                    onProductSelected = { productId ->
                        scope.launch {
                            viewModel.loadProductUnitConversions(productId)
                        }
                    },

                    onBack = {
                        if (!viewModel.isSaving) {
                            scope.launch {
                                viewModel.loadProductUnitConversions(null)
                            }

                            showForm = false
                            viewModel.clearFormError()
                        }
                    },

                    onSave = { request ->
                        scope.launch {
                            val success = viewModel.createStockIn(request)

                            if (success) {
                                viewModel.loadProductUnitConversions(null)
                                showForm = false
                                viewModel.clearFormError()
                            }
                        }
                    }
                )

            } else {

                // =====================================================
                // STOCK IN HISTORY PAGE
                // =====================================================

                StockInListPage(
                    stockIns = filteredStockIns,
                    totalTransactions = viewModel.stockIns.size,
                    searchQuery = searchQuery,
                    selectedCategory = selectedCategory,
                    onCategorySelected = onCategorySelected,
                    isLoading = viewModel.isLoading,
                    errorMessage = viewModel.errorMessage,

                    onRefresh = {
                        scope.launch {
                            viewModel.loadStockIns()
                        }
                    },

                    onAdd = {
                        viewModel.clearFormError()
                        showForm = true
                    },

                    onTransactionClick = onTransactionClick
                )
            }
        }
    }
}

// =====================================================
// STOCK IN LIST PAGE
// =====================================================

@Composable
private fun StockInListPage(
    stockIns: List<StockInData>,
    totalTransactions: Int,
    searchQuery: String,
    selectedCategory: Int,
    onCategorySelected: (Int) -> Unit,
    isLoading: Boolean,
    errorMessage: String?,
    onRefresh: () -> Unit,
    onAdd: () -> Unit,
    onTransactionClick: (Int) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val isDark = colors.background.luminance() < 0.5f

    val addButtonColor = if (isDark) {
        colors.surfaceVariant
    } else {
        InPink
    }

    val addButtonContentColor = if (isDark) {
        colors.onSurface
    } else {
        colors.onSecondary
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 16.dp)
    ) {

        // =====================================================
        // CATEGORY SELECTOR
        // =====================================================

        TransactionCategorySelector(
            selectedCategory = selectedCategory,
            onCategorySelected = onCategorySelected
        )

        Spacer(Modifier.height(20.dp))

        // =====================================================
        // SUMMARY CARD
        // =====================================================

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    InCardBrush,
                    RoundedCornerShape(25.dp)
                )
                .padding(20.dp)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 22.dp, y = (-25).dp)
                    .size(135.dp)
                    .background(
                        colors.onSurface.copy(
                            alpha = if (isDark) 0.035f else 0.06f
                        ),
                        CircleShape
                    )
            )

            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 17.dp, y = 30.dp)
                    .size(85.dp)
                    .background(
                        InLavender.copy(
                            alpha = if (isDark) 0.07f else 0.18f
                        ),
                        CircleShape
                    )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "RINGKASAN INVENTARIS",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.1.sp,
                            color = InRoseDark
                        )

                        Spacer(Modifier.width(7.dp))

                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .background(
                                    InPink,
                                    CircleShape
                                )
                        )
                    }

                    Spacer(Modifier.height(13.dp))

                    Text(
                        text = if (isLoading) {
                            "..."
                        } else {
                            totalTransactions.toString()
                        },
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                        color = InText
                    )

                    Text(
                        text = "Total transaksi barang masuk",
                        fontSize = 11.sp,
                        color = InText.copy(alpha = 0.7f)
                    )

                    Spacer(Modifier.height(13.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .background(
                                    colors.surface.copy(
                                        alpha = if (isDark) 0.65f else 0.85f
                                    ),
                                    RoundedCornerShape(20.dp)
                                )
                                .padding(
                                    horizontal = 11.dp,
                                    vertical = 7.dp
                                )
                        ) {
                            Text(
                                text = "STOCK IN",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.7.sp,
                                color = InRoseDark
                            )
                        }

                        Spacer(Modifier.width(7.dp))

                        Text(
                            text = "Penerimaan barang",
                            fontSize = 10.sp,
                            color = InText.copy(alpha = 0.65f)
                        )
                    }
                }

                Spacer(Modifier.width(5.dp))

                StockInIllustration(
                    modifier = Modifier.size(100.dp)
                )
            }
        }

        Spacer(Modifier.height(15.dp))

        // =====================================================
        // ADD BUTTON
        // =====================================================

        Button(
            onClick = onAdd,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(17.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = addButtonColor,
                contentColor = addButtonContentColor
            ),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 3.dp,
                pressedElevation = 1.dp
            )
        ) {
            Text(
                text = "+",
                fontSize = 23.sp,
                fontWeight = FontWeight.Normal
            )

            Spacer(Modifier.width(9.dp))

            Text(
                text = "Tambah Barang Masuk",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(Modifier.height(27.dp))

        // =====================================================
        // HISTORY HEADER
        // =====================================================

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Riwayat Transaksi",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = InText
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = "Daftar penerimaan barang dari pemasok",
                    fontSize = 11.sp,
                    color = InMuted
                )
            }

            TextButton(
                onClick = onRefresh,
                enabled = !isLoading
            ) {
                Text(
                    text = "Muat ulang",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = InRoseDark
                )
            }
        }

        Spacer(Modifier.height(13.dp))

        // =====================================================
        // HISTORY CONTENT
        // =====================================================

        when {
            isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = InPink,
                        modifier = Modifier.size(30.dp),
                        strokeWidth = 2.5.dp
                    )
                }
            }

            errorMessage != null -> {
                EmptyStateCard(
                    title = "Data belum dapat dimuat",
                    description = errorMessage,
                    actionLabel = "Coba lagi",
                    onAction = onRefresh,
                    iconColor = InPeachDark
                )
            }

            stockIns.isEmpty() -> {
                EmptyStateCard(
                    title = if (searchQuery.isBlank()) {
                        "Belum Ada Transaksi"
                    } else {
                        "Transaksi Tidak Ditemukan"
                    },
                    description = if (searchQuery.isBlank()) {
                        "Transaksi barang masuk yang tercatat akan ditampilkan di sini."
                    } else {
                        "Coba kata kunci nama barang, nomor transaksi, atau tanggal lainnya."
                    },
                    iconColor = InRoseDark
                )
            }

            else -> {
                Column(
                    verticalArrangement = Arrangement.spacedBy(13.dp)
                ) {
                    stockIns.forEach { transaction ->
                        StockInTransactionCard(
                            transaction = transaction,
                            onClick = {
                                onTransactionClick(transaction.id)
                            }
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}
