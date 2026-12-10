
package com.example.copera.ui.screens.products

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.copera.data.model.Product
import com.example.copera.data.model.ProductCategory

// Warna pink galaxy khusus ilustrasi ikon.
// Warna tampilan aplikasi tetap mengambil MaterialTheme dari tema KT.
private val ReferencePurple = Color(0xFFE6A0C4)
private val ReferencePurpleDark = Color(0xFFBE6F9A)
private val ReferenceLavender = Color(0xFFF8E5EF)

@Composable
internal fun ProductListPage(
    products: List<Product>,
    filteredProducts: List<Product>,
    categories: List<ProductCategory>,
    searchText: String,
    selectedFilter: String,
    selectedCategoryId: Int?,
    isLoading: Boolean,
    errorMessage: String,
    infoMessage: String,
    onSearchChange: (String) -> Unit,
    onFilterChange: (String) -> Unit,
    onCategoryChange: (Int?) -> Unit,
    onAdd: () -> Unit,
    onProductClick: (Product) -> Unit,
    onEdit: (Product) -> Unit,
    onDelete: (Product) -> Unit,
    onRefresh: () -> Unit
) {
    var showAllCategories by remember { mutableStateOf(false) }

    val selectedCategoryIndex = categories.indexOfFirst {
        it.id == selectedCategoryId
    }

    val displayAllCategories =
        showAllCategories || selectedCategoryIndex >= 4

    val colorScheme = MaterialTheme.colorScheme

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ProductGalaxyGradient())
    ) {
        ProductGalaxyBackdrop()

        Column(modifier = Modifier.fillMaxSize()) {

            // Search bar
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 11.dp, bottom = 5.dp)
                    .height(52.dp),
                shape = RoundedCornerShape(30.dp),
                color = colorScheme.surface,
                border = BorderStroke(
                    1.dp,
                    colorScheme.outlineVariant
                ),
                shadowElevation = 3.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 15.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ReferenceProductIcon(
                        type = ReferenceIcon.SEARCH,
                        modifier = Modifier.size(29.dp)
                    )

                    Spacer(Modifier.width(11.dp))

                    Box(Modifier.weight(1f)) {
                        if (searchText.isEmpty()) {
                            Text(
                                text = "Cari nama produk atau SKU...",
                                color = colorScheme.onSurfaceVariant,
                                fontSize = 13.sp
                            )
                        }

                        BasicTextField(
                            value = searchText,
                            onValueChange = onSearchChange,
                            singleLine = true,
                            textStyle = TextStyle(
                                fontSize = 13.sp,
                                color = colorScheme.onSurface
                            ),
                            cursorBrush = Brush.verticalGradient(
                                listOf(
                                    colorScheme.primary,
                                    ReferencePurple
                                )
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (searchText.isNotEmpty()) {
                        Text(
                            text = "×",
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { onSearchChange("") }
                                .padding(horizontal = 7.dp, vertical = 3.dp),
                            color = colorScheme.onSurfaceVariant,
                            fontSize = 19.sp
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 10.dp,
                    bottom = 28.dp
                ),
                verticalArrangement = Arrangement.spacedBy(15.dp)
            ) {

                // Header halaman
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ReferenceProductIcon(
                            type = ReferenceIcon.PRODUCT,
                            modifier = Modifier.size(54.dp)
                        )

                        Column {
                            Text(
                                text = "Produk",
                                fontSize = 23.sp,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.onSurface
                            )

                            Text(
                                text = "Kelola katalog dan informasi barang",
                                fontSize = 12.sp,
                                color = colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Ringkasan dan tombol tambah
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ReferenceSummaryCard(
                            title = "Total",
                            value = products.size.toString(),
                            icon = ReferenceIcon.PRODUCT,
                            modifier = Modifier
                                .weight(1f)
                                .height(88.dp)
                        )

                        ReferenceSummaryCard(
                            title = "Produk",
                            value = products.count { it.isActive }.toString(),
                            icon = ReferenceIcon.ACTIVE,
                            modifier = Modifier
                                .weight(1f)
                                .height(88.dp)
                        )

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(88.dp)
                                .clickable(
                                    interactionSource = remember {
                                        MutableInteractionSource()
                                    },
                                    indication = null,
                                    onClick = onAdd
                                ),
                            shape = RoundedCornerShape(20.dp),
                            color = colorScheme.primary,
                            border = BorderStroke(
                                1.dp,
                                colorScheme.primary.copy(alpha = 0.5f)
                            ),
                            shadowElevation = 5.dp
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(5.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                ReferenceProductIcon(
                                    type = ReferenceIcon.ADD,
                                    modifier = Modifier.size(43.dp)
                                )

                                Spacer(Modifier.height(3.dp))

                                Text(
                                    text = "Tambah Produk",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colorScheme.onPrimary,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // Filter status
                item {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Status Produk",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onSurface
                        )

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(30.dp),
                            color = colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                colorScheme.outlineVariant
                            ),
                            shadowElevation = 2.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                listOf("Semua", "Aktif", "Nonaktif").forEach { filter ->
                                    ProductStatusSegment(
                                        text = filter,
                                        selected = selectedFilter == filter,
                                        modifier = Modifier.weight(1f),
                                        onClick = { onFilterChange(filter) }
                                    )
                                }
                            }
                        }
                    }
                }

                // Kategori produk
                item {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Kategori Produk",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.onSurface
                            )

                            if (categories.size > 4) {
                                Text(
                                    text = if (displayAllCategories) {
                                        "Lebih sedikit  ‹"
                                    } else {
                                        "Lihat lainnya  ›"
                                    },
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable(
                                            interactionSource = remember {
                                                MutableInteractionSource()
                                            },
                                            indication = null
                                        ) {
                                            showAllCategories = !showAllCategories
                                        }
                                        .padding(
                                            start = 7.dp,
                                            top = 4.dp,
                                            bottom = 4.dp
                                        ),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = colorScheme.primary
                                )
                            }
                        }

                        if (displayAllCategories) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(9.dp)
                            ) {
                                categories.chunked(4).forEach { categoryRow ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        categoryRow.forEach { category ->
                                            CategoryFilterCard(
                                                text = category.name,
                                                icon = getReferenceCategoryIcon(category.name),
                                                selected = selectedCategoryId == category.id,
                                                modifier = Modifier.weight(1f),
                                                onClick = {
                                                    onCategoryChange(
                                                        if (selectedCategoryId == category.id) {
                                                            null
                                                        } else {
                                                            category.id
                                                        }
                                                    )
                                                }
                                            )
                                        }

                                        repeat(4 - categoryRow.size) {
                                            Spacer(Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(9.dp)
                            ) {
                                categories.take(4).forEach { category ->
                                    CategoryFilterCard(
                                        text = category.name,
                                        icon = getReferenceCategoryIcon(category.name),
                                        selected = selectedCategoryId == category.id,
                                        modifier = Modifier.width(91.dp),
                                        onClick = {
                                            onCategoryChange(
                                                if (selectedCategoryId == category.id) {
                                                    null
                                                } else {
                                                    category.id
                                                }
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // Pesan error
                if (errorMessage.isNotBlank()) {
                    item {
                        MessageCard(
                            message = errorMessage,
                            isError = true,
                            onRetry = onRefresh
                        )
                    }
                }

                // Pesan informasi
                if (infoMessage.isNotBlank()) {
                    item {
                        MessageCard(
                            message = infoMessage,
                            isError = false
                        )
                    }
                }

                // Judul daftar produk
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ReferenceProductIcon(
                                type = ReferenceIcon.CHART,
                                modifier = Modifier.size(46.dp)
                            )

                            Column {
                                Text(
                                    text = "Daftar Produk",
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colorScheme.onSurface
                                )

                                Text(
                                    text = "Pilih produk untuk melihat detail",
                                    fontSize = 11.sp,
                                    color = colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            color = colorScheme.surface,
                            shape = RoundedCornerShape(24.dp),
                            border = BorderStroke(
                                1.dp,
                                colorScheme.outlineVariant
                            )
                        ) {
                            Text(
                                text = "${filteredProducts.size} produk",
                                modifier = Modifier.padding(
                                    horizontal = 13.dp,
                                    vertical = 8.dp
                                ),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colorScheme.onSurface
                            )
                        }
                    }
                }

                // Loading dan daftar produk
                if (isLoading) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = colorScheme.primary,
                                strokeWidth = 3.dp
                            )
                        }
                    }
                } else if (filteredProducts.isEmpty()) {
                    item {
                        EmptyProductsState(
                            hasSearch = searchText.isNotBlank()
                        )
                    }
                } else {
                    items(
                        items = filteredProducts.chunked(2),
                        key = { row -> row.first().id }
                    ) { rowProducts ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(11.dp)
                        ) {
                            rowProducts.forEach { product ->
                                ProductCard(
                                    product = product,
                                    modifier = Modifier.weight(1f),
                                    onClick = { onProductClick(product) },
                                    onEdit = { onEdit(product) },
                                    onDelete = { onDelete(product) }
                                )
                            }

                            if (rowProducts.size == 1) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

private enum class ReferenceIcon {
    SEARCH,
    PRODUCT,
    ACTIVE,
    ADD,
    COMPONENT,
    MATERIAL,
    TOOLS,
    SUPPLIES,
    OTHER,
    CHART
}

private fun getReferenceCategoryIcon(categoryName: String): ReferenceIcon {
    val name = categoryName.trim().lowercase()

    return when {
        "komponen" in name -> ReferenceIcon.COMPONENT
        "material" in name || "bahan" in name -> ReferenceIcon.MATERIAL
        "peralatan" in name || "alat" in name -> ReferenceIcon.TOOLS
        "perlengkapan" in name || "kemasan" in name -> ReferenceIcon.SUPPLIES
        else -> ReferenceIcon.OTHER
    }
}

@Composable
private fun ReferenceSummaryCard(
    title: String,
    value: String,
    icon: ReferenceIcon,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = colorScheme.surface,
        border = BorderStroke(1.dp, colorScheme.outlineVariant),
        shadowElevation = 3.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(ReferenceLavender.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center
            ) {
                ReferenceProductIcon(
                    type = icon,
                    modifier = Modifier.size(39.dp)
                )
            }

            Spacer(Modifier.width(6.dp))

            Column(
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = title,
                    fontSize = 12.sp,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 1
                )

                Text(
                    text = value,
                    fontSize = 25.sp,
                    lineHeight = 27.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun ProductStatusSegment(
    text: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

    Surface(
        modifier = modifier
            .height(39.dp)
            .clickable(
                interactionSource = remember {
                    MutableInteractionSource()
                },
                indication = null,
                onClick = onClick
            ),
        shape = RoundedCornerShape(25.dp),
        color = if (selected) {
            colorScheme.primary
        } else {
            Color.Transparent
        },
        shadowElevation = if (selected) 2.dp else 0.dp
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                fontSize = 13.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = if (selected) {
                    colorScheme.onPrimary
                } else {
                    colorScheme.onSurface
                }
            )
        }
    }
}

@Composable
private fun CategoryFilterCard(
    text: String,
    icon: ReferenceIcon,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

    Surface(
        modifier = modifier
            .height(94.dp)
            .clickable(
                interactionSource = remember {
                    MutableInteractionSource()
                },
                indication = null,
                onClick = onClick
            ),
        shape = RoundedCornerShape(19.dp),
        color = if (selected) {
            colorScheme.primaryContainer
        } else {
            colorScheme.surface
        },
        border = BorderStroke(
            if (selected) 1.5.dp else 1.dp,
            if (selected) {
                colorScheme.primary
            } else {
                colorScheme.outlineVariant
            }
        ),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            ReferenceProductIcon(
                type = icon,
                modifier = Modifier.size(49.dp)
            )

            Spacer(Modifier.height(5.dp))

            Text(
                text = text,
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) {
                    colorScheme.onPrimaryContainer
                } else {
                    colorScheme.onSurface
                },
                maxLines = 1,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun ReferenceProductIcon(
    type: ReferenceIcon,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val sx = size.width / 100f
        val sy = size.height / 100f

        scale(sx, sy, pivot = Offset.Zero) {
            val white = Color.White

            fun packageBox(
                x: Float,
                y: Float,
                color: Color,
                width: Float = 60f,
                height: Float = 60f
            ) {
                val top = Path().apply {
                    moveTo(x + width / 2f, y)
                    lineTo(x + width, y + height * 0.24f)
                    lineTo(x + width / 2f, y + height * 0.49f)
                    lineTo(x, y + height * 0.24f)
                    close()
                }

                val left = Path().apply {
                    moveTo(x, y + height * 0.24f)
                    lineTo(x + width / 2f, y + height * 0.49f)
                    lineTo(x + width / 2f, y + height)
                    lineTo(x, y + height * 0.74f)
                    close()
                }

                val right = Path().apply {
                    moveTo(x + width / 2f, y + height * 0.49f)
                    lineTo(x + width, y + height * 0.24f)
                    lineTo(x + width, y + height * 0.74f)
                    lineTo(x + width / 2f, y + height)
                    close()
                }

                drawPath(left, color.copy(alpha = 0.78f))
                drawPath(
                    right,
                    Brush.linearGradient(
                        listOf(color, color.copy(alpha = 0.72f)),
                        start = Offset(x + width / 2f, y + height * 0.3f),
                        end = Offset(x + width, y + height)
                    )
                )
                drawPath(
                    top,
                    Brush.linearGradient(
                        listOf(color.copy(alpha = 0.72f), color),
                        start = Offset(x, y),
                        end = Offset(x + width, y + height / 2f)
                    )
                )

                drawLine(
                    white.copy(alpha = 0.75f),
                    Offset(x + width / 2f, y + 3f),
                    Offset(x + width / 2f, y + height * 0.46f),
                    2.5f
                )
            }

            when (type) {
                ReferenceIcon.SEARCH -> {
                    drawCircle(
                        ReferenceLavender.copy(alpha = 0.8f),
                        42f,
                        Offset(43f, 43f)
                    )
                    drawCircle(
                        Color(0xFFF078B8),
                        25f,
                        Offset(41f, 40f),
                        style = Stroke(8f)
                    )
                    drawCircle(
                        Color(0xFFF8B9D8),
                        19f,
                        Offset(41f, 40f),
                        style = Stroke(2f)
                    )
                    drawLine(
                        Color(0xFFB83D78),
                        Offset(60f, 60f),
                        Offset(82f, 82f),
                        10f,
                        cap = StrokeCap.Round
                    )
                }

                ReferenceIcon.PRODUCT -> {
                    drawCircle(
                        Color(0xFFFCE4F0),
                        47f,
                        Offset(50f, 52f)
                    )
                    packageBox(17f, 14f, Color(0xFFE987B8), 66f, 73f)
                    drawSparkle(Offset(18f, 15f), Color(0xFFF7B9D8), 5f)
                }

                ReferenceIcon.ACTIVE -> {
                    drawCircle(Color(0xFFE7F0E8), 46f, Offset(50f, 50f))
                    drawCircle(Color(0xFFB4D8B8), 37f, Offset(50f, 50f))
                    drawCircle(Color(0xFF75B77B), 31f, Offset(50f, 50f))
                    drawLine(
                        white,
                        Offset(31f, 51f),
                        Offset(44f, 64f),
                        9f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        white,
                        Offset(44f, 64f),
                        Offset(72f, 34f),
                        9f,
                        cap = StrokeCap.Round
                    )
                }

                ReferenceIcon.ADD -> {
                    drawCircle(
                        Color(0xFFE66BAA),
                        44f,
                        Offset(50f, 50f)
                    )
                    drawCircle(
                        Color(0xFFF6B3D2),
                        35f,
                        Offset(50f, 47f)
                    )
                    drawCircle(
                        Color(0xFFD94E98),
                        30f,
                        Offset(50f, 51f)
                    )
                    drawLine(
                        white,
                        Offset(50f, 29f),
                        Offset(50f, 71f),
                        9f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        white,
                        Offset(29f, 50f),
                        Offset(71f, 50f),
                        9f,
                        cap = StrokeCap.Round
                    )
                }

                ReferenceIcon.COMPONENT -> {
                    val purple = Color(0xFFD85B9B)
                    val darkPurple = Color(0xFFB83D78)

                    drawCircle(
                        Color(0xFFFCEAF3),
                        46f,
                        Offset(50f, 53f)
                    )

                    // Siluet puzzle dengan tonjolan khas kepingan puzzle.
                    val puzzle = Path().apply {
                        moveTo(25f, 27f)
                        lineTo(39f, 27f)
                        cubicTo(32f, 10f, 57f, 5f, 55f, 27f)
                        lineTo(75f, 27f)
                        lineTo(75f, 42f)
                        cubicTo(94f, 35f, 96f, 60f, 75f, 59f)
                        lineTo(75f, 76f)
                        lineTo(58f, 76f)
                        cubicTo(63f, 94f, 38f, 96f, 41f, 76f)
                        lineTo(25f, 76f)
                        lineTo(25f, 59f)
                        cubicTo(6f, 64f, 5f, 39f, 25f, 42f)
                        close()
                    }

                    drawPath(
                        puzzle,
                        Brush.linearGradient(
                            listOf(Color(0xFFF39AC7), purple, darkPurple),
                            start = Offset(20f, 15f),
                            end = Offset(80f, 90f)
                        )
                    )
                    drawPath(
                        puzzle,
                        Color(0xFFF7C4DD),
                        style = Stroke(2f)
                    )
                    drawSparkle(Offset(37f, 30f), Color(0xFFFCE0ED), 5f)
                }

                ReferenceIcon.MATERIAL -> {
                    drawCircle(
                        Color(0xFFFFEBED),
                        46f,
                        Offset(50f, 52f)
                    )

                    // Tiga balok material merah bertumpuk.
                    fun block(x: Float, y: Float, color: Color) {
                        val top = Path().apply {
                            moveTo(x, y + 9f)
                            lineTo(x + 17f, y)
                            lineTo(x + 34f, y + 9f)
                            lineTo(x + 17f, y + 18f)
                            close()
                        }
                        val left = Path().apply {
                            moveTo(x, y + 9f)
                            lineTo(x + 17f, y + 18f)
                            lineTo(x + 17f, y + 39f)
                            lineTo(x, y + 30f)
                            close()
                        }
                        val right = Path().apply {
                            moveTo(x + 17f, y + 18f)
                            lineTo(x + 34f, y + 9f)
                            lineTo(x + 34f, y + 30f)
                            lineTo(x + 17f, y + 39f)
                            close()
                        }
                        drawPath(left, color.copy(alpha = 0.82f))
                        drawPath(right, color.copy(alpha = 0.95f))
                        drawPath(
                            top,
                            Brush.linearGradient(
                                listOf(Color(0xFFFFA0A9), color)
                            )
                        )
                        drawLine(
                            white.copy(alpha = 0.65f),
                            Offset(x + 17f, y + 3f),
                            Offset(x + 17f, y + 17f),
                            1.7f
                        )
                    }

                    block(16f, 43f, Color(0xFFE96C7D))
                    block(49f, 43f, Color(0xFFD95770))
                    block(33f, 16f, Color(0xFFEF8790))
                }

                ReferenceIcon.TOOLS -> {
                    drawCircle(
                        Color(0xFFFCEAF3),
                        46f,
                        Offset(50f, 52f)
                    )

                    // Obeng dan kunci silang.
                    drawLine(
                        Color(0xFFD05A9A),
                        Offset(26f, 75f),
                        Offset(72f, 25f),
                        13f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        Color(0xFFF5B8D5),
                        Offset(26f, 75f),
                        Offset(72f, 25f),
                        5f,
                        cap = StrokeCap.Round
                    )
                    drawCircle(
                        Color(0xFFE18BB8),
                        10f,
                        Offset(24f, 77f)
                    )
                    drawCircle(
                        Color(0xFFF9D5E7),
                        5f,
                        Offset(24f, 77f)
                    )

                    drawLine(
                        Color(0xFFE4A04E),
                        Offset(36f, 34f),
                        Offset(77f, 76f),
                        13f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        Color(0xFFFFC477),
                        Offset(36f, 34f),
                        Offset(77f, 76f),
                        5f,
                        cap = StrokeCap.Round
                    )
                    drawCircle(
                        Color(0xFFB69BD8),
                        10f,
                        Offset(34f, 32f)
                    )
                    drawCircle(
                        Color(0xFFECE1F8),
                        4f,
                        Offset(34f, 32f)
                    )
                    drawCircle(
                        Color(0xFFD18A3C),
                        8f,
                        Offset(79f, 78f)
                    )
                }

                ReferenceIcon.SUPPLIES -> {
                    drawCircle(
                        Color(0xFFFFF0E5),
                        46f,
                        Offset(50f, 52f)
                    )

                    // Kardus dengan bidang atas, kiri, dan kanan.
                    val top = Path().apply {
                        moveTo(17f, 36f)
                        lineTo(50f, 18f)
                        lineTo(84f, 36f)
                        lineTo(50f, 55f)
                        close()
                    }
                    val left = Path().apply {
                        moveTo(17f, 36f)
                        lineTo(50f, 55f)
                        lineTo(50f, 86f)
                        lineTo(17f, 66f)
                        close()
                    }
                    val right = Path().apply {
                        moveTo(50f, 55f)
                        lineTo(84f, 36f)
                        lineTo(84f, 67f)
                        lineTo(50f, 86f)
                        close()
                    }

                    drawPath(left, Color(0xFFD99D79))
                    drawPath(right, Color(0xFFC98562))
                    drawPath(
                        top,
                        Brush.linearGradient(
                            listOf(
                                Color(0xFFFFD8B9),
                                Color(0xFFEAB994)
                            )
                        )
                    )

                    drawLine(
                        Color(0xFFB97959),
                        Offset(50f, 20f),
                        Offset(50f, 54f),
                        3f
                    )
                    drawLine(
                        Color(0xFFFFE7D0),
                        Offset(22f, 38f),
                        Offset(50f, 54f),
                        2f
                    )
                }

                ReferenceIcon.OTHER -> {
                    drawCircle(
                        Color(0xFFFCEAF3),
                        46f,
                        Offset(50f, 52f)
                    )
                    packageBox(20f, 19f, Color(0xFFE7A0C3), 60f, 65f)
                }

                ReferenceIcon.CHART -> {
                    drawCircle(
                        Color(0xFFFCEAF3),
                        47f,
                        Offset(50f, 52f)
                    )
                    drawRoundRect(
                        Color(0xFFE889B9),
                        Offset(15f, 54f),
                        Size(17f, 32f),
                        androidx.compose.ui.geometry.CornerRadius(8f)
                    )
                    drawRoundRect(
                        Color(0xFFD65A9A),
                        Offset(41f, 35f),
                        Size(18f, 51f),
                        androidx.compose.ui.geometry.CornerRadius(8f)
                    )
                    drawRoundRect(
                        Color(0xFFF2A6CB),
                        Offset(68f, 17f),
                        Size(17f, 69f),
                        androidx.compose.ui.geometry.CornerRadius(8f)
                    )
                    drawLine(
                        Color(0xFFF7C8DE),
                        Offset(23f, 60f),
                        Offset(23f, 80f),
                        2f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        Color(0xFFF7C8DE),
                        Offset(49f, 42f),
                        Offset(49f, 80f),
                        2f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        Color(0xFFFBE0ED),
                        Offset(76f, 25f),
                        Offset(76f, 80f),
                        2f,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSparkle(
    center: Offset,
    color: Color,
    radius: Float
) {
    drawLine(
        color,
        Offset(center.x, center.y - radius),
        Offset(center.x, center.y + radius),
        2.5f,
        cap = StrokeCap.Round
    )
    drawLine(
        color,
        Offset(center.x - radius, center.y),
        Offset(center.x + radius, center.y),
        2.5f,
        cap = StrokeCap.Round
    )
}
