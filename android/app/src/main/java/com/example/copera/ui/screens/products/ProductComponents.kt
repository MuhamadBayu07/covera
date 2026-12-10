
package com.example.copera.ui.screens.products

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.example.copera.data.model.Product

@Composable
private fun productIsDarkTheme(): Boolean {
    return MaterialTheme.colorScheme.background.luminance() < 0.5f
}

@Composable
internal fun SummaryCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
    iconType: GalaxyIconType,
    iconColor: Color,
    iconBackground: Color
) {
    val isDark = productIsDarkTheme()

    val surfaceColor = if (isDark) Color(0xFF282332) else ProductSurface
    val borderColor = if (isDark) Color(0xFF494052) else ProductBorder
    val titleColor = if (isDark) Color(0xFFBDB3C9) else ProductMuted
    val valueColor = if (isDark) Color(0xFFF3EAF8) else ProductNavy

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(17.dp),
        color = surfaceColor.copy(alpha = 0.97f),
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = iconBackground
            ) {
                GalaxyIcon(
                    type = iconType,
                    modifier = Modifier
                        .size(39.dp)
                        .padding(2.dp),
                    accent = iconColor
                )
            }

            Column {
                Text(
                    title,
                    fontSize = 10.sp,
                    color = titleColor,
                    maxLines = 1
                )

                Text(
                    value,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = valueColor
                )
            }
        }
    }
}

@Composable
internal fun FilterSection(
    title: String,
    content: @Composable RowScope.() -> Unit
) {
    val isDark = productIsDarkTheme()
    val titleColor = if (isDark) Color(0xFFE9DDF2) else ProductNavy

    Column(
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Text(
            title,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = titleColor
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            content = content
        )
    }
}

@Composable
internal fun GalaxyFilterItem(
    text: String,
    selected: Boolean,
    iconType: GalaxyIconType,
    accent: Color,
    onClick: () -> Unit
) {
    val isDark = productIsDarkTheme()

    val surfaceColor = if (isDark) Color(0xFF282332) else ProductSurface
    val textColor = if (isDark) Color(0xFFECE3F2) else ProductNavy
    val borderColor = if (isDark) Color(0xFF494052) else ProductBorder

    Surface(
        modifier = Modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(13.dp),
        color = if (selected) {
            accent.copy(alpha = if (isDark) 0.25f else 0.17f)
        } else {
            surfaceColor.copy(alpha = 0.92f)
        },
        border = BorderStroke(
            1.dp,
            if (selected) accent.copy(alpha = 0.75f)
            else borderColor
        )
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = 10.dp,
                vertical = 8.dp
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            GalaxyIcon(
                type = iconType,
                modifier = Modifier.size(20.dp),
                accent = accent
            )

            Text(
                text,
                fontSize = 11.sp,
                fontWeight = if (selected) {
                    FontWeight.Bold
                } else {
                    FontWeight.Medium
                },
                color = textColor,
                maxLines = 1
            )
        }
    }
}

/*
 * Kartu produk:
 * - Area foto dibuat konsisten.
 * - Nama, SKU, kategori, dan status disusun lebih jelas.
 * - Menu edit dan hapus tetap tersedia.
 */
@Composable
internal fun ProductCard(
    product: Product,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    val isDark = productIsDarkTheme()

    val surfaceColor = if (isDark) Color(0xFF282332) else ProductSurface
    val borderColor = if (isDark) Color(0xFF494052) else ProductBorder
    val nameColor = if (isDark) Color(0xFFF1E9F7) else ProductNavy
    val mutedColor = if (isDark) Color(0xFFBDB3C9) else ProductMuted
    val categoryColor = if (isDark) Color(0xFFC2A9D4) else Color(0xFF8D7897)
    val imageBackground = if (isDark) {
        Brush.linearGradient(
            listOf(
                Color(0xFF332B40),
                Color(0xFF292536),
                Color(0xFF3A2D3B)
            )
        )
    } else {
        Brush.linearGradient(
            listOf(
                Color(0xFFFFF5F5),
                Color(0xFFF5EFF9),
                Color(0xFFFFF2EA)
            )
        )
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = surfaceColor
        ),
        shape = RoundedCornerShape(19.dp),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
                    .background(imageBackground),
                contentAlignment = Alignment.Center
            ) {
                if (!product.imageUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = product.imageUrl,
                        contentDescription = product.name,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(9.dp),
                        contentScale = ContentScale.Fit
                    )
                } else {
                    GalaxyIcon(
                        GalaxyIconType.IMAGE,
                        modifier = Modifier.size(58.dp),
                        accent = ProductPurple
                    )
                }
            }

            Column(
                modifier = Modifier.padding(
                    start = 11.dp,
                    end = 9.dp,
                    top = 11.dp,
                    bottom = 9.dp
                )
            ) {
                Text(
                    text = product.name,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = nameColor,
                    maxLines = 2,
                    minLines = 2,
                    lineHeight = 16.sp
                )

                Spacer(Modifier.height(5.dp))

                Text(
                    text = product.sku,
                    fontSize = 10.sp,
                    color = mutedColor,
                    maxLines = 1
                )

                Spacer(Modifier.height(5.dp))

                Text(
                    text = product.category?.name ?: "Tanpa kategori",
                    fontSize = 10.sp,
                    color = categoryColor,
                    maxLines = 1
                )

                Spacer(Modifier.height(9.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusBadge(product.isActive)

                    Box {
                        IconButton(
                            onClick = { menuExpanded = true },
                            modifier = Modifier.size(30.dp)
                        ) {
                            Text(
                                "•••",
                                fontSize = 16.sp,
                                color = mutedColor,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = {
                                menuExpanded = false
                            }
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Text("Edit produk")
                                },
                                leadingIcon = {
                                    GalaxyIcon(
                                        GalaxyIconType.EDIT,
                                        modifier = Modifier.size(23.dp),
                                        accent = ProductPurple
                                    )
                                },
                                onClick = {
                                    menuExpanded = false
                                    onEdit()
                                }
                            )

                            DropdownMenuItem(
                                text = {
                                    Text(
                                        "Hapus produk",
                                        color = ProductDanger
                                    )
                                },
                                leadingIcon = {
                                    GalaxyIcon(
                                        GalaxyIconType.DELETE,
                                        modifier = Modifier.size(23.dp),
                                        accent = ProductDanger
                                    )
                                },
                                onClick = {
                                    menuExpanded = false
                                    onDelete()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun EmptyProductsState(hasSearch: Boolean) {
    val isDark = productIsDarkTheme()

    val surfaceColor = if (isDark) Color(0xFF282332) else ProductSurface
    val borderColor = if (isDark) Color(0xFF494052) else ProductBorder
    val titleColor = if (isDark) Color(0xFFF0E7F6) else ProductNavy
    val mutedColor = if (isDark) Color(0xFFBDB3C9) else ProductMuted

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 5.dp),
        color = surfaceColor.copy(alpha = 0.96f),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(
                vertical = 36.dp,
                horizontal = 20.dp
            ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            GalaxyIcon(
                GalaxyIconType.EMPTY,
                modifier = Modifier.size(74.dp),
                accent = ProductPurple
            )

            Spacer(Modifier.height(13.dp))

            Text(
                if (hasSearch) {
                    "Produk tidak ditemukan"
                } else {
                    "Belum ada data produk"
                },
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = titleColor
            )

            Spacer(Modifier.height(5.dp))

            Text(
                "Coba ubah pencarian atau filter produk.",
                fontSize = 11.sp,
                color = mutedColor
            )
        }
    }
}

@Composable
internal fun MessageCard(
    message: String,
    isError: Boolean,
    onRetry: (() -> Unit)? = null
) {
    val isDark = productIsDarkTheme()

    val backgroundColor = when {
        isError && isDark -> Color(0xFF422D3A)
        isError -> Color(0xFFFFEEEE)
        isDark -> Color(0xFF293B36)
        else -> Color(0xFFE8F5ED)
    }

    val borderColor = when {
        isError && isDark -> Color(0xFF795060)
        isError -> Color(0xFFF2D3D7)
        isDark -> Color(0xFF466B59)
        else -> Color(0xFFD5EBDD)
    }

    val textColor = when {
        isError && isDark -> Color(0xFFFFB8C5)
        isError -> Color(0xFFB45D6A)
        isDark -> Color(0xFFB4E3C7)
        else -> Color(0xFF5C9475)
    }

    Surface(
        color = backgroundColor,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            Modifier.padding(12.dp)
        ) {
            Text(
                message,
                fontSize = 12.sp,
                color = textColor
            )

            if (isError && onRetry != null) {
                TextButton(
                    onClick = onRetry,
                    contentPadding = PaddingValues(
                        horizontal = 0.dp,
                        vertical = 2.dp
                    )
                ) {
                    Text(
                        "Coba lagi",
                        color = textColor,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
internal fun FormSection(
    title: String,
    iconType: GalaxyIconType,
    content: @Composable ColumnScope.() -> Unit
) {
    val isDark = productIsDarkTheme()

    val surfaceColor = if (isDark) Color(0xFF282332) else ProductSurface
    val borderColor = if (isDark) Color(0xFF494052) else ProductBorder
    val titleColor = if (isDark) Color(0xFFF0E7F6) else ProductNavy
    val iconBackground = if (isDark) {
        Color(0xFF493A56)
    } else {
        ProductLavender.copy(alpha = 0.45f)
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(19.dp),
        color = surfaceColor.copy(alpha = 0.97f),
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(13.dp),
                    color = iconBackground
                ) {
                    GalaxyIcon(
                        iconType,
                        modifier = Modifier
                            .size(40.dp)
                            .padding(3.dp),
                        accent = ProductPurple
                    )
                }

                Text(
                    title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = titleColor
                )
            }

            HorizontalDivider(color = borderColor)

            content()
        }
    }
}

/*
 * Ikon dekoratif pada label input dihilangkan.
 *
 * iconType tetap opsional agar pemanggilan FormLabel
 * dari halaman yang sudah ada tetap kompatibel.
 */
@Composable
internal fun FormLabel(
    text: String,
    iconType: GalaxyIconType? = null
) {
    val isDark = productIsDarkTheme()
    val labelColor = if (isDark) {
        Color(0xFFE4D8ED)
    } else {
        ProductNavy
    }

    Text(
        text = text,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        color = labelColor
    )
}

@Composable
internal fun productTextFieldColors() : TextFieldColors {
    val isDark = productIsDarkTheme()

    return OutlinedTextFieldDefaults.colors(
        focusedBorderColor = ProductTeal,
        unfocusedBorderColor = if (isDark) {
            Color(0xFF5B5265)
        } else {
            ProductBorder
        },
        focusedLabelColor = ProductTeal,
        cursorColor = ProductTeal,
        focusedTextColor = if (isDark) {
            Color(0xFFF0E8F6)
        } else {
            ProductNavy
        },
        unfocusedTextColor = if (isDark) {
            Color(0xFFE4DCEB)
        } else {
            ProductNavy
        },
        focusedContainerColor = if (isDark) {
            Color(0xFF211D2A)
        } else {
            Color(0xFFFFFCFD)
        },
        unfocusedContainerColor = if (isDark) {
            Color(0xFF211D2A)
        } else {
            Color(0xFFFFFCFD)
        }
    )
}
