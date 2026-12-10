
package com.example.copera.ui.screens.products

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.copera.data.model.Product
import com.example.copera.data.model.ProductCategory
import com.example.copera.data.model.ProductUnitConversion
import com.example.copera.data.model.ProductUnitConversionRequest
import com.example.copera.data.model.StockOutAvailableStockItem
import com.example.copera.data.model.UnitData
import com.example.copera.data.model.WarehouseData
import com.example.copera.data.repository.ProductRepository
import com.example.copera.data.repository.StockOutRepository
import com.example.copera.data.repository.WarehouseRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class ProductPage {
    LIST,
    DETAIL,
    FORM
}

@Composable
fun ProductsScreen() {
    val repository = remember { ProductRepository() }
    val warehouseRepository = remember { WarehouseRepository() }
    val stockOutRepository = remember { StockOutRepository() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme

    var products by remember { mutableStateOf<List<Product>>(emptyList()) }
    var categories by remember { mutableStateOf<List<ProductCategory>>(emptyList()) }
    var units by remember { mutableStateOf<List<UnitData>>(emptyList()) }
    var warehouses by remember { mutableStateOf<List<WarehouseData>>(emptyList()) }

    var stockSummaryByProduct by remember {
        mutableStateOf<Map<Int, String>>(emptyMap())
    }
    var isStockLoaded by remember { mutableStateOf(false) }

    var unitConversions by remember {
        mutableStateOf<List<ProductUnitConversion>>(emptyList())
    }

    var isLoadingConversions by remember { mutableStateOf(false) }
    var conversionLoadError by remember { mutableStateOf("") }

    var searchText by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("Semua") }
    var selectedCategoryId by remember { mutableStateOf<Int?>(null) }

    var currentPage by remember { mutableStateOf(ProductPage.LIST) }
    var selectedProduct by remember { mutableStateOf<Product?>(null) }
    var productToDelete by remember { mutableStateOf<Product?>(null) }

    var isLoading by remember { mutableStateOf(true) }
    var isSaving by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var infoMessage by remember { mutableStateOf("") }

    // Memuat data produk, kategori, satuan, gudang, dan stok tersedia.
    fun loadData() {
        scope.launch {
            isLoading = true
            errorMessage = ""

            val productResult = repository.getProducts()
            val categoryResult = repository.getCategories()
            val unitResult = repository.getUnits()
            val warehouseResult = warehouseRepository.getWarehouses()
            val stockResult = stockOutRepository.getAvailableStock()

            productResult
                .onSuccess {
                    products = it
                }
                .onFailure {
                    errorMessage = it.message
                        ?: "Gagal mengambil data produk."
                }

            categoryResult
                .onSuccess {
                    categories = it
                }
                .onFailure {
                    if (errorMessage.isBlank()) {
                        errorMessage = it.message
                            ?: "Gagal mengambil kategori."
                    }
                }

            unitResult
                .onSuccess {
                    units = it
                }
                .onFailure {
                    if (errorMessage.isBlank()) {
                        errorMessage = it.message
                            ?: "Gagal mengambil satuan."
                    }
                }

            warehouseResult
                .onSuccess {
                    warehouses = it
                }
                .onFailure {
                    warehouses = emptyList()
                }

            stockResult
                .onSuccess { stockItems ->
                    stockSummaryByProduct =
                        buildProductStockSummary(stockItems)

                    isStockLoaded = true
                }
                .onFailure {
                    stockSummaryByProduct = emptyMap()
                    isStockLoaded = false
                }

            isLoading = false
        }
    }

    fun loadUnitConversions(productId: Int) {
        scope.launch {
            isLoadingConversions = true
            conversionLoadError = ""
            unitConversions = emptyList()

            repository.getProductUnitConversions(productId)
                .onSuccess { data ->
                    unitConversions = data.conversions
                }
                .onFailure {
                    conversionLoadError =
                        it.message ?: "Gagal mengambil konversi satuan."
                }

            isLoadingConversions = false
        }
    }

    fun openEditForm(product: Product) {
        selectedProduct = product
        unitConversions = emptyList()
        conversionLoadError = ""
        isLoadingConversions = true
        currentPage = ProductPage.FORM

        loadUnitConversions(product.id)
    }

    LaunchedEffect(Unit) {
        loadData()
    }

    // Notifikasi sukses hilang otomatis setelah 2 detik.
    LaunchedEffect(infoMessage) {
        if (infoMessage.isNotBlank()) {
            delay(2000)
            infoMessage = ""
        }
    }

    val filteredProducts = products.filter { product ->
        val query = searchText.trim()

        val matchesSearch =
            product.name.contains(query, ignoreCase = true) ||
                    product.sku.contains(query, ignoreCase = true)

        val matchesStatus = when (selectedFilter) {
            "Aktif" -> product.isActive
            "Nonaktif" -> !product.isActive
            else -> true
        }

        val matchesCategory =
            selectedCategoryId == null ||
                    product.categoryId == selectedCategoryId

        matchesSearch && matchesStatus && matchesCategory
    }

    when (currentPage) {
        ProductPage.LIST -> {
            ProductListPage(
                products = products,
                filteredProducts = filteredProducts,
                categories = categories,
                searchText = searchText,
                selectedFilter = selectedFilter,
                selectedCategoryId = selectedCategoryId,
                isLoading = isLoading,
                errorMessage = errorMessage,
                infoMessage = infoMessage,

                onSearchChange = {
                    searchText = it
                },

                onFilterChange = {
                    selectedFilter = it
                },

                onCategoryChange = {
                    selectedCategoryId = it
                },

                onAdd = {
                    selectedProduct = null
                    unitConversions = emptyList()
                    conversionLoadError = ""
                    isLoadingConversions = false
                    currentPage = ProductPage.FORM
                },

                onProductClick = {
                    selectedProduct = it
                    currentPage = ProductPage.DETAIL
                },

                onEdit = {
                    openEditForm(it)
                },

                onDelete = {
                    productToDelete = it
                },

                onRefresh = {
                    loadData()
                }
            )
        }

        ProductPage.DETAIL -> {
            selectedProduct?.let { product ->
                ProductDetailPage(
                    product = product,

                    stockSummary = if (!isStockLoaded) {
                        "Stok tidak dapat dimuat"
                    } else {
                        stockSummaryByProduct[product.id]
                            ?: "0 ${product.unit?.symbol ?: "unit"}"
                    },

                    onBack = {
                        currentPage = ProductPage.LIST
                    },

                    onEdit = {
                        openEditForm(product)
                    }
                )
            }
        }

        ProductPage.FORM -> {
            ProductFormPage(
                product = selectedProduct,
                categories = categories,
                units = units,
                unitConversions = unitConversions,
                warehouses = warehouses,
                isLoadingConversions = isLoadingConversions,
                conversionLoadError = conversionLoadError,
                isSaving = isSaving,

                onBack = {
                    if (!isSaving) {
                        currentPage = if (selectedProduct == null) {
                            ProductPage.LIST
                        } else {
                            ProductPage.DETAIL
                        }
                    }
                },

                onSave = { request,
                           imageUri,
                           removeImage,
                           conversionDrafts,
                           initialStock ->

                    scope.launch {
                        isSaving = true
                        errorMessage = ""

                        val conversionRequests =
                            conversionDrafts.mapNotNull { draft ->
                                val factor =
                                    draft.conversionFactor.toDoubleOrNull()

                                if (factor == null || factor <= 0.0) {
                                    null
                                } else {
                                    ProductUnitConversionRequest(
                                        unitId = draft.unitId,
                                        conversionFactor = factor
                                    )
                                }
                            }

                        val hasInvalidConversion =
                            conversionRequests.size != conversionDrafts.size

                        if (hasInvalidConversion) {
                            errorMessage = "Faktor konversi tidak valid."
                            isSaving = false
                            return@launch
                        }

                        if (selectedProduct == null) {
                            val result =
                                repository.createProductWithInitialStock(
                                    context = context,
                                    request = request,
                                    imageUri = imageUri,
                                    unitConversions = conversionRequests,
                                    initialStock = initialStock
                                )

                            result.onSuccess { (_, message) ->
                                infoMessage = message

                                selectedProduct = null
                                unitConversions = emptyList()
                                conversionLoadError = ""
                                currentPage = ProductPage.LIST

                                loadData()
                            }.onFailure {
                                errorMessage = it.message
                                    ?: "Gagal menambahkan produk."
                            }
                        } else {
                            val result = repository.saveProductWithData(
                                context = context,
                                id = selectedProduct?.id,
                                request = request,
                                imageUri = imageUri,
                                removeImage = removeImage
                            )

                            result.onSuccess { (savedProduct, message) ->
                                var conversionError: String? = null

                                for (draft in conversionDrafts) {
                                    val factor =
                                        draft.conversionFactor.toDoubleOrNull()

                                    if (factor == null || factor <= 0.0) {
                                        conversionError =
                                            "Faktor konversi tidak valid."
                                        break
                                    }

                                    val conversionRequest =
                                        ProductUnitConversionRequest(
                                            unitId = draft.unitId,
                                            conversionFactor = factor
                                        )

                                    val conversionResult =
                                        if (draft.id != null) {
                                            repository.updateProductUnitConversion(
                                                productId = savedProduct.id,
                                                conversionId = draft.id,
                                                request = conversionRequest
                                            )
                                        } else {
                                            repository.createProductUnitConversion(
                                                productId = savedProduct.id,
                                                request = conversionRequest
                                            )
                                        }

                                    conversionResult.onFailure {
                                        conversionError = it.message
                                            ?: "Gagal menyimpan konversi satuan."
                                    }

                                    if (conversionError != null) break
                                }

                                if (conversionError == null) {
                                    val remainingIds = conversionDrafts
                                        .mapNotNull { it.id }
                                        .toSet()

                                    for (oldConversion in unitConversions) {
                                        if (oldConversion.id !in remainingIds) {
                                            repository.deleteProductUnitConversion(
                                                productId = savedProduct.id,
                                                conversionId = oldConversion.id
                                            ).onFailure {
                                                conversionError = it.message
                                                    ?: "Gagal menghapus konversi satuan."
                                            }

                                            if (conversionError != null) break
                                        }
                                    }
                                }

                                if (conversionError == null) {
                                    infoMessage = message
                                    selectedProduct = null
                                    unitConversions = emptyList()
                                    conversionLoadError = ""
                                    currentPage = ProductPage.LIST

                                    loadData()
                                } else {
                                    errorMessage =
                                        "Produk berhasil disimpan, tetapi konversi satuan bermasalah: $conversionError"

                                    loadUnitConversions(savedProduct.id)
                                }
                            }.onFailure {
                                errorMessage = it.message
                                    ?: "Gagal menyimpan produk."
                            }
                        }

                        isSaving = false
                    }
                }
            )
        }
    }

    // Dialog konfirmasi hapus produk.
    productToDelete?.let { product ->
        AlertDialog(
            onDismissRequest = {
                productToDelete = null
            },
            shape = RoundedCornerShape(22.dp),
            containerColor = colors.surface,
            titleContentColor = colors.onSurface,
            textContentColor = colors.onSurfaceVariant,

            title = {
                Text(
                    text = "Hapus Produk",
                    fontWeight = FontWeight.Bold
                )
            },

            text = {
                Text(
                    text = "Apakah kamu yakin ingin menghapus produk ${product.name}?"
                )
            },

            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            val result = repository.deleteProduct(product.id)

                            result.onSuccess {
                                productToDelete = null
                                infoMessage = it
                                loadData()
                            }.onFailure {
                                productToDelete = null
                                errorMessage = it.message
                                    ?: "Produk tidak dapat dihapus."
                            }
                        }
                    }
                ) {
                    Text(
                        text = "Hapus",
                        color = colors.error,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },

            dismissButton = {
                TextButton(
                    onClick = {
                        productToDelete = null
                    }
                ) {
                    Text(
                        text = "Batal",
                        color = colors.onSurfaceVariant
                    )
                }
            }
        )
    }
}

/**
 * Menggabungkan stok tersedia per produk dan per satuan.
 * Stok dengan satuan berbeda tidak dijumlahkan menjadi satu angka.
 */
private fun buildProductStockSummary(
    stockItems: List<StockOutAvailableStockItem>
): Map<Int, String> {

    data class UnitStock(
        val label: String,
        var quantity: Double
    )

    val result = mutableMapOf<Int, MutableMap<String, UnitStock>>()

    stockItems.forEach { item ->
        val productId = item.product_id
            ?: item.product?.id
            ?: return@forEach

        if (item.quantity <= 0.0) return@forEach

        val stockUnit = item.batch?.stock_in_detail?.unit
            ?: item.product?.unit

        val unitKey = stockUnit?.id?.toString()
            ?: "product-base-unit"

        val unitLabel = stockUnit?.symbol
            ?.takeIf { it.isNotBlank() }
            ?: stockUnit?.name
                ?.takeIf { it.isNotBlank() }
            ?: "unit"

        val productUnits = result.getOrPut(productId) {
            mutableMapOf()
        }

        val existing = productUnits[unitKey]

        if (existing == null) {
            productUnits[unitKey] = UnitStock(
                label = unitLabel,
                quantity = item.quantity
            )
        } else {
            existing.quantity += item.quantity
        }
    }

    return result.mapValues { (_, unitStocks) ->
        unitStocks.values.joinToString(" / ") { stock ->
            "${formatStockNumber(stock.quantity)} ${stock.label}"
        }
    }
}

/**
 * Menghilangkan angka nol yang tidak diperlukan di belakang desimal.
 * Contoh: 50.000000 menjadi 50, dan 50.500000 menjadi 50.5.
 */
private fun formatStockNumber(value: Double): String {
    return java.math.BigDecimal.valueOf(value)
        .stripTrailingZeros()
        .toPlainString()
}
