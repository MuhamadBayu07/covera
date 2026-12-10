
package com.example.copera.ui.screens.warehouses

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import com.example.copera.data.model.WarehouseData

@Composable
internal fun WarehouseSummaryCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
    accent: Color,
    illustration: Int
) {
    val green = GalaxyGreen

    Surface(
        modifier = modifier.height(118.dp),
        shape = RoundedCornerShape(23.dp),
        color = GalaxySurface,
        border = BorderStroke(1.dp, GalaxyBorder),
        shadowElevation = 2.dp
    ) {
        Column(
            Modifier.fillMaxSize().padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, fontSize = 9.sp, letterSpacing = 0.4.sp,
                    color = GalaxyMuted, fontWeight = FontWeight.SemiBold)

                Box(
                    Modifier.size(35.dp).background(
                        Brush.linearGradient(listOf(accent, GalaxySurface)),
                        RoundedCornerShape(12.dp)
                    ),
                    contentAlignment = Alignment.Center
                ) {
                    if (illustration == 0) {
                        Warehouse3DIllustration(Modifier.size(30.dp), compact = true)
                    } else {
                        androidx.compose.foundation.Canvas(Modifier.size(27.dp)) {
                            drawCircle(green.copy(alpha = 0.18f),
                                radius = size.minDimension * 0.48f)
                            drawCircle(green, radius = size.minDimension * 0.23f)
                            drawCircle(Color.White, radius = size.minDimension * 0.09f,
                                center = androidx.compose.ui.geometry.Offset(
                                    size.width * 0.42f, size.height * 0.38f
                                ))
                        }
                    }
                }
            }

            Text(value, fontSize = 30.sp, fontWeight = FontWeight.Bold,
                color = GalaxyText)
        }
    }
}

@Composable
internal fun WarehouseFilterChip(
    text: String,
    selected: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(42.dp),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) GalaxyPinkPale else GalaxySurface,
        border = BorderStroke(
            if (selected) 1.4.dp else 1.dp,
            if (selected) activeColor.copy(alpha = 0.55f) else GalaxyBorder
        )
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text,
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) activeColor else GalaxyMuted
            )
        }
    }
}

@Composable
internal fun WarehouseCard(
    warehouse: WarehouseData,
    isUpdating: Boolean,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onToggleStatus: () -> Unit,
    onDelete: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Surface(
        Modifier.fillMaxWidth().clickable(onClick = onClick),
        color = GalaxySurface,
        shape = RoundedCornerShape(23.dp),
        border = BorderStroke(1.dp, GalaxyBorder),
        shadowElevation = 2.dp
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                Box(
                    Modifier.size(57.dp).background(
                        GalaxyHeaderGradient, RoundedCornerShape(17.dp)
                    ),
                    contentAlignment = Alignment.Center
                ) {
                    Warehouse3DIllustration(Modifier.size(49.dp), compact = true)
                }

                Spacer(Modifier.width(12.dp))

                Column(
                    Modifier.weight(1f).padding(top = 3.dp)
                ) {
                    Text(warehouse.name, fontSize = 15.sp,
                        fontWeight = FontWeight.Bold, color = GalaxyText)
                    Spacer(Modifier.height(5.dp))
                    Text("Kode ${warehouse.code}", fontSize = 11.sp,
                        color = GalaxyMuted)
                }

                Box {
                    IconButton(
                        enabled = !isUpdating,
                        onClick = { menuExpanded = true },
                        modifier = Modifier.size(32.dp)
                    ) {
                        if (isUpdating) {
                            CircularProgressIndicator(
                                Modifier.size(17.dp),
                                strokeWidth = 2.dp,
                                color = GalaxyPink
                            )
                        } else {
                            Icon(Icons.Outlined.MoreVert, "Menu gudang",
                                tint = GalaxyMuted, modifier = Modifier.size(20.dp))
                        }
                    }

                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        shape = RoundedCornerShape(16.dp),
                        containerColor = GalaxySurface
                    ) {
                        DropdownMenuItem(
                            text = { Text("Edit gudang", color = GalaxyText, fontSize = 13.sp) },
                            leadingIcon = {
                                Icon(Icons.Outlined.Edit, null, tint = GalaxyRoseDark)
                            },
                            onClick = {
                                menuExpanded = false
                                onEdit()
                            }
                        )

                        DropdownMenuItem(
                            text = {
                                Text(
                                    if (warehouse.isActive) "Nonaktifkan gudang"
                                    else "Aktifkan gudang",
                                    color = GalaxyText,
                                    fontSize = 13.sp
                                )
                            },
                            leadingIcon = { WarehouseStatusDot(warehouse.isActive) },
                            onClick = {
                                menuExpanded = false
                                onToggleStatus()
                            }
                        )

                        DropdownMenuItem(
                            text = { Text("Hapus gudang", color = GalaxyRed, fontSize = 13.sp) },
                            leadingIcon = {
                                Icon(Icons.Outlined.Delete, null, tint = GalaxyRed)
                            },
                            onClick = {
                                menuExpanded = false
                                onDelete()
                            }
                        )
                    }
                }
            }

            if (!warehouse.address.isNullOrBlank()) {
                Spacer(Modifier.height(13.dp))
                Row(verticalAlignment = Alignment.Top) {
                    Icon(Icons.Outlined.LocationOn, null,
                        tint = GalaxyPeachDark, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(warehouse.address, fontSize = 11.sp, color = GalaxyMuted)
                }
            }

            Spacer(Modifier.height(14.dp))
            HorizontalDivider(color = GalaxyBorder)
            Spacer(Modifier.height(12.dp))

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Status gudang", fontSize = 11.sp, color = GalaxyMuted)
                WarehouseStatusBadge(warehouse.isActive)
            }
        }
    }
}

@Composable
internal fun WarehouseStatusDot(isActive: Boolean) {
    Box(
        Modifier.size(9.dp).background(
            if (isActive) GalaxyGreen else GalaxyRed,
            CircleShape
        )
    )
}

@Composable
internal fun WarehouseStatusBadge(isActive: Boolean) {
    val statusColor = if (isActive) GalaxyGreen else GalaxyRed
    val statusBackground = if (isActive) GalaxyGreenSoft else GalaxyPinkPale

    Surface(color = statusBackground, shape = RoundedCornerShape(30.dp)) {
        Row(
            Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            WarehouseStatusDot(isActive)
            Text(
                if (isActive) "Aktif" else "Nonaktif",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = statusColor
            )
        }
    }
}

@Composable
internal fun WarehouseMessageCard(
    message: String,
    isError: Boolean,
    actionText: String,
    onAction: () -> Unit
) {
    val accent = if (isError) GalaxyRed else GalaxyGreen
    val background = if (isError) GalaxyPinkPale else GalaxyGreenSoft

    Surface(
        Modifier.fillMaxWidth(),
        color = background,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.16f))
    ) {
        Row(
            Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(message, Modifier.weight(1f), color = accent, fontSize = 11.sp)
            TextButton(onClick = onAction) {
                Text(actionText, color = accent, fontSize = 11.sp)
            }
        }
    }
}

@Composable
internal fun WarehouseEmptyState(title: String) {
    Surface(
        Modifier.fillMaxWidth().padding(top = 4.dp),
        color = GalaxySurface,
        shape = RoundedCornerShape(23.dp),
        border = BorderStroke(1.dp, GalaxyBorder),
        shadowElevation = 1.dp
    ) {
        Column(
            Modifier.padding(horizontal = 20.dp, vertical = 27.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                Modifier.size(112.dp).background(GalaxyHeaderGradient, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Warehouse3DIllustration(Modifier.size(94.dp))
            }

            Spacer(Modifier.height(15.dp))
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold,
                color = GalaxyText)
            Spacer(Modifier.height(5.dp))
            Text(
                "Tambahkan gudang untuk mulai mengelola lokasi penyimpanan.",
                fontSize = 11.sp,
                color = GalaxyMuted
            )
        }
    }
}
