
package com.example.copera.ui.screens.stockouts

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.copera.TransactionCategorySelector
import com.example.copera.data.model.StockOutData
import com.example.copera.data.repository.StockOutRepository
import kotlinx.coroutines.launch

// =====================================================
// MAIN STOCK OUT SCREEN
// =====================================================

@Composable
fun StockOutsScreen(
    searchQuery: String,
    selectedCategory: Int,
    onCategorySelected: (Int) -> Unit,
    onTransactionClick: (Int) -> Unit,
    onCreateFormVisibilityChanged: (Boolean) -> Unit = {}
) {
    val repository = remember {
        StockOutRepository()
    }

    val viewModel = remember(repository) {
        StockOutViewModel(repository)
    }

    val scope = rememberCoroutineScope()

    var showForm by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(showForm) {
        onCreateFormVisibilityChanged(showForm)
    }

    LaunchedEffect(viewModel) {
        viewModel.loadStockOuts()
    }

    val sortedStockOuts = remember(viewModel.stockOuts) {
        viewModel.stockOuts.sortedWith(
            compareByDescending<StockOutData> { it.id }
                .thenByDescending { it.transaction_date ?: "" }
        )
    }

    val filteredStockOuts = remember(
        sortedStockOuts,
        searchQuery
    ) {
        val keyword = searchQuery.trim()

        if (keyword.isBlank()) {
            sortedStockOuts
        } else {
            sortedStockOuts.filter { transaction ->
                val number = transaction.transaction_number.orEmpty()

                val date = transaction.transaction_date
                    .orEmpty()
                    .replace("T", " ")

                val productMatches = transaction.details.any { detail ->
                    detail.product?.name.orEmpty()
                        .contains(keyword, ignoreCase = true) ||
                            detail.product?.sku.orEmpty()
                                .contains(keyword, ignoreCase = true)
                }

                number.contains(keyword, ignoreCase = true) ||
                        date.contains(keyword, ignoreCase = true) ||
                        productMatches
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = OutBackground
    ) {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            GalaxyBackground(
                modifier = Modifier.matchParentSize()
            )

            if (showForm) {
                StockOutCreatePage(
                    repository = repository,
                    isSaving = viewModel.isSaving,
                    errorMessage = viewModel.formError,
                    onBack = {
                        if (!viewModel.isSaving) {
                            viewModel.clearError()
                            showForm = false
                        }
                    },
                    onSave = { request ->
                        scope.launch {
                            val success = viewModel.createStockOut(request)

                            if (success) {
                                showForm = false
                                viewModel.clearError()
                            }
                        }
                    }
                )
            } else {
                StockOutHistoryPage(
                    stockOuts = filteredStockOuts,
                    totalTransactions = viewModel.stockOuts.size,
                    isLoading = viewModel.isLoading,
                    errorMessage = viewModel.errorMessage,
                    searchQuery = searchQuery,
                    selectedCategory = selectedCategory,
                    onCategorySelected = onCategorySelected,
                    onAddClick = {
                        viewModel.clearError()
                        showForm = true
                    },
                    onRefresh = {
                        scope.launch {
                            viewModel.loadStockOuts()
                        }
                    },
                    onTransactionClick = onTransactionClick
                )
            }
        }
    }
}

// =====================================================
// STOCK OUT HISTORY PAGE
// =====================================================

@Composable
private fun StockOutHistoryPage(
    stockOuts: List<StockOutData>,
    totalTransactions: Int,
    isLoading: Boolean,
    errorMessage: String?,
    searchQuery: String,
    selectedCategory: Int,
    onCategorySelected: (Int) -> Unit,
    onAddClick: () -> Unit,
    onRefresh: () -> Unit,
    onTransactionClick: (Int) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val isDark = colors.background.luminance() < 0.5f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(
                horizontal = 18.dp,
                vertical = 16.dp
            )
    ) {
        // CATEGORY SELECTOR
        TransactionCategorySelector(
            selectedCategory = selectedCategory,
            onCategorySelected = onCategorySelected,
            isDarkTheme = isDark
        )

        Spacer(Modifier.height(20.dp))

        // =================================================
        // INVENTORY OVERVIEW CARD
        // =================================================

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 174.dp),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.Transparent
            ),
            elevation = CardDefaults.cardElevation(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(OutCardBrush)
            ) {
                GalaxySparkles(
                    modifier = Modifier.matchParentSize()
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .background(
                                        colors.primary,
                                        RoundedCornerShape(50)
                                    )
                            )

                            Spacer(Modifier.size(7.dp))

                            Text(
                                text = "INVENTORY OVERVIEW",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.3.sp,
                                color = colors.primary
                            )
                        }

                        Spacer(Modifier.height(12.dp))

                        Text(
                            text = if (isLoading) {
                                "..."
                            } else {
                                totalTransactions.toString()
                            },
                            fontSize = 39.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = colors.onSurface
                        )

                        Text(
                            text = "Total transaksi barang keluar",
                            fontSize = 11.sp,
                            color = colors.onSurfaceVariant
                        )

                        Spacer(Modifier.height(14.dp))

                        Row(
                            modifier = Modifier
                                .background(
                                    colors.surfaceVariant.copy(
                                        alpha = if (isDark) 0.95f else 0.72f
                                    ),
                                    RoundedCornerShape(50)
                                )
                                .padding(
                                    horizontal = 12.dp,
                                    vertical = 7.dp
                                ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "STOCK OUT",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp,
                                color = colors.primary
                            )

                            Spacer(Modifier.size(6.dp))

                            Text(
                                text = "•",
                                color = colors.tertiary,
                                fontSize = 12.sp
                            )

                            Spacer(Modifier.size(5.dp))

                            Text(
                                text = "Inventory",
                                fontSize = 9.sp,
                                color = colors.onSurfaceVariant
                            )
                        }
                    }

                    InventoryRackIllustration(
                        modifier = Modifier.size(116.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // =================================================
        // ADD TRANSACTION BUTTON
        // =================================================

        Button(
            onClick = onAddClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(57.dp),
            shape = RoundedCornerShape(19.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                contentColor = Color.White
            ),
            contentPadding = PaddingValues(0.dp),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 4.dp,
                pressedElevation = 1.dp
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(OutButtonBrush),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AddTransactionIcon(
                        modifier = Modifier.size(22.dp)
                    )

                    Spacer(Modifier.size(11.dp))

                    Text(
                        text = "Tambah Barang Keluar",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }

        Spacer(Modifier.height(29.dp))

        // =================================================
        // HISTORY HEADER
        // =================================================

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Riwayat Transaksi",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = "Daftar pengeluaran barang dari gudang",
                    fontSize = 11.sp,
                    color = colors.onSurfaceVariant
                )
            }

            Surface(
                onClick = onRefresh,
                enabled = !isLoading,
                shape = RoundedCornerShape(13.dp),
                color = colors.surface.copy(alpha = 0.92f),
                border = BorderStroke(
                    1.dp,
                    colors.outlineVariant
                )
            ) {
                Row(
                    modifier = Modifier.padding(
                        horizontal = 11.dp,
                        vertical = 9.dp
                    ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RefreshGlyph(
                        modifier = Modifier.size(14.dp)
                    )

                    Spacer(Modifier.size(6.dp))

                    Text(
                        text = "Muat ulang",
                        color = colors.primary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // =================================================
        // HISTORY CONTENT
        // =================================================

        when {
            isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(
                            color = colors.primary,
                            modifier = Modifier.size(31.dp),
                            strokeWidth = 2.5.dp
                        )

                        Spacer(Modifier.height(10.dp))

                        Text(
                            text = "Memuat riwayat transaksi...",
                            color = colors.onSurfaceVariant,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            errorMessage != null -> {
                EmptyStockOutState(
                    title = "Data belum dapat dimuat",
                    description = errorMessage,
                    actionLabel = "Coba lagi",
                    onAction = onRefresh
                )
            }

            stockOuts.isEmpty() -> {
                EmptyStockOutState(
                    title = if (searchQuery.isBlank()) {
                        "Belum Ada Transaksi"
                    } else {
                        "Transaksi Tidak Ditemukan"
                    },
                    description = if (searchQuery.isBlank()) {
                        "Transaksi barang keluar yang tercatat akan ditampilkan di sini."
                    } else {
                        "Coba kata kunci nama barang, nomor transaksi, atau tanggal lainnya."
                    }
                )
            }

            else -> {
                Column(
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    stockOuts.forEach { transaction ->
                        StockOutTransactionCard(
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
