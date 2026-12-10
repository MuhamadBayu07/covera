package com.example.copera.ui.screens.products

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.copera.data.model.Product

internal data class ProductDetailField(
    val label: String,
    val value: String,
    val icon: GalaxyIconType,
    val accent: Color
)

@Composable
internal fun ProductDetailPage(
    product: Product,
    stockSummary: String,
    onBack: () -> Unit,
    onEdit: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val isDark = colors.background.red < 0.5f

    val detailFields = listOf(
        ProductDetailField(
            "Nama Produk",
            product.name,
            GalaxyIconType.PRODUCT,
            colors.primary
        ),
        ProductDetailField(
            "SKU",
            product.sku,
            GalaxyIconType.SKU,
            colors.secondary
        ),
        ProductDetailField(
            "Kategori",
            product.category?.name ?: "-",
            GalaxyIconType.CATEGORY,
            colors.tertiary
        ),
        ProductDetailField(
            "Satuan",
            product.unit?.name ?: "-",
            GalaxyIconType.UNIT,
            if (isDark) Color(0xFF83C9A0) else Color(0xFF679B7D)
        ),
        ProductDetailField(
            "Simbol Satuan",
            product.unit?.symbol ?: "-",
            GalaxyIconType.SYMBOL,
            colors.secondary
        ),
        ProductDetailField(
            "Stok Tersedia",
            stockSummary,
            GalaxyIconType.UNIT,
            if (isDark) Color(0xFF83C9A0) else Color(0xFF679B7D)
        ),
        ProductDetailField(
            "Status",
            if (product.isActive) "Aktif" else "Nonaktif",
            if (product.isActive) {
                GalaxyIconType.ACTIVE
            } else {
                GalaxyIconType.INACTIVE
            },
            if (product.isActive) {
                if (isDark) Color(0xFF83C9A0) else Color(0xFF679B7D)
            } else {
                colors.error
            }
        )
    )

    val pageGradient = Brush.linearGradient(
        listOf(
            colors.background,
            colors.surfaceVariant,
            colors.background
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(pageGradient)
    ) {
        ProductGalaxyBackdrop()

        Column(Modifier.fillMaxSize()) {
            ProductPageHeader(
                title = "Detail Produk",
                onBack = onBack
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(Modifier.height(14.dp))

                // Foto Produk
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(235.dp),
                    shape = RoundedCornerShape(22.dp),
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.outline),
                    shadowElevation = 2.dp
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        colors.surfaceVariant,
                                        colors.surface,
                                        colors.background
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!product.imageUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = product.imageUrl,
                                contentDescription = product.name,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(18.dp),
                                contentScale = ContentScale.Fit
                            )
                        } else {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                GalaxyIcon(
                                    GalaxyIconType.IMAGE,
                                    modifier = Modifier.size(70.dp),
                                    accent = colors.tertiary
                                )

                                Text(
                                    "Tidak ada foto produk",
                                    color = colors.onSurfaceVariant,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Identitas Produk
                DetailCard {
                    StatusBadge(product.isActive)

                    Spacer(Modifier.height(12.dp))

                    Text(
                        product.name,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface,
                        lineHeight = 28.sp
                    )

                    Spacer(Modifier.height(5.dp))

                    Text(
                        "SKU: ${product.sku}",
                        fontSize = 13.sp,
                        color = colors.onSurfaceVariant
                    )

                    Spacer(Modifier.height(7.dp))

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = colors.primary.copy(alpha = 0.13f)
                    ) {
                        Text(
                            product.category?.name ?: "Tanpa kategori",
                            modifier = Modifier.padding(
                                horizontal = 11.dp,
                                vertical = 6.dp
                            ),
                            fontSize = 12.sp,
                            color = colors.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Informasi Produk
                DetailCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(11.dp)
                    ) {
                        ProductInfoBubble()

                        Column(
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                "Informasi Produk",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.onSurface
                            )

                            Text(
                                "Rincian identitas, satuan, dan stok produk",
                                fontSize = 11.sp,
                                color = colors.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(Modifier.height(18.dp))

                    detailFields.chunked(2).forEach { rowFields ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            rowFields.forEach { field ->
                                ProductDetailInfoCard(
                                    field = field,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            if (rowFields.size == 1) {
                                Spacer(Modifier.weight(1f))
                            }
                        }

                        Spacer(Modifier.height(17.dp))
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Deskripsi Produk
                DetailCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GalaxyIcon(
                            GalaxyIconType.DESCRIPTION,
                            modifier = Modifier.size(34.dp),
                            accent = colors.tertiary
                        )

                        Text(
                            "Deskripsi Produk",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurface
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    Text(
                        product.description?.takeIf {
                            it.isNotBlank()
                        } ?: "Tidak ada deskripsi produk.",
                        fontSize = 13.sp,
                        color = colors.onSurfaceVariant,
                        lineHeight = 21.sp
                    )
                }

                Spacer(Modifier.height(20.dp))
            }

            // Tombol Edit tanpa ikon
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = colors.surface.copy(alpha = 0.98f),
                shadowElevation = 5.dp
            ) {
                Button(
                    onClick = onEdit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .height(51.dp),
                    shape = RoundedCornerShape(15.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primary,
                        contentColor = colors.onPrimary
                    )
                ) {
                    Text(
                        "Edit Produk",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun ProductInfoBubble() {
    val colors = MaterialTheme.colorScheme

    Box(
        modifier = Modifier.size(42.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(29.dp)
                .align(Alignment.BottomStart)
                .background(
                    colors.tertiary.copy(alpha = 0.22f),
                    CircleShape
                )
        )

        Box(
            modifier = Modifier
                .size(23.dp)
                .align(Alignment.TopEnd)
                .background(
                    colors.secondary.copy(alpha = 0.25f),
                    CircleShape
                )
        )

        Box(
            modifier = Modifier
                .size(13.dp)
                .align(Alignment.Center)
                .background(
                    colors.primary.copy(alpha = 0.55f),
                    CircleShape
                )
        )
    }
}

@Composable
private fun ProductDetailInfoCard(
    field: ProductDetailField,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = modifier
            .defaultMinSize(minHeight = 104.dp)
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(37.dp)
                .background(
                    field.accent.copy(alpha = 0.15f),
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            GalaxyIcon(
                type = field.icon,
                modifier = Modifier.size(27.dp),
                accent = field.accent
            )
        }

        Text(
            field.label,
            fontSize = 10.sp,
            color = colors.onSurfaceVariant,
            fontWeight = FontWeight.Medium
        )

        Text(
            field.value,
            fontSize = 12.sp,
            color = colors.onSurface,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            lineHeight = 16.sp
        )
    }
}

@Composable
private fun DetailCard(
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = colors.surface.copy(alpha = 0.98f),
        border = BorderStroke(1.dp, colors.outline),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(17.dp),
            content = content
        )
    }
}

@Composable
internal fun StatusBadge(isActive: Boolean) {
    val colors = MaterialTheme.colorScheme
    val isDark = colors.background.red < 0.5f

    val activeBackground = if (isDark) {
        Color(0xFF294237)
    } else {
        Color(0xFFE7F4EC)
    }

    val activeText = if (isDark) {
        Color(0xFFB4E3C7)
    } else {
        Color(0xFF679B7D)
    }

    val inactiveBackground = colors.errorContainer
    val inactiveText = colors.onErrorContainer

    val badgeBackground = if (isActive) {
        activeBackground
    } else {
        inactiveBackground
    }

    val badgeText = if (isActive) {
        activeText
    } else {
        inactiveText
    }

    val badgeAccent = if (isActive) {
        if (isDark) Color(0xFF83C9A0) else Color(0xFF679B7D)
    } else {
        colors.error
    }

    Surface(
        color = badgeBackground,
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = 11.dp,
                vertical = 6.dp
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            GalaxyIcon(
                if (isActive) GalaxyIconType.ACTIVE
                else GalaxyIconType.INACTIVE,
                modifier = Modifier.size(19.dp),
                accent = badgeAccent
            )

            Text(
                if (isActive) "Produk Aktif" else "Produk Nonaktif",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = badgeText
            )
        }
    }
}

@Composable
internal fun ProductPageHeader(
    title: String,
    onBack: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = colors.surface.copy(alpha = 0.97f),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                GalaxyIcon(
                    GalaxyIconType.BACK,
                    modifier = Modifier.size(30.dp),
                    accent = colors.primary
                )
            }

            Spacer(Modifier.width(7.dp))

            Text(
                title,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = colors.onSurface
            )
        }
    }
}