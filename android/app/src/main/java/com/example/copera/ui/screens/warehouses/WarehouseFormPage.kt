
package com.example.copera.ui.screens.warehouses

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import com.example.copera.data.model.WarehouseData
import com.example.copera.data.model.WarehouseRequest

@Composable
internal fun WarehouseFormPage(
    warehouse: WarehouseData?,
    isSaving: Boolean,
    saveError: String,
    onClearSaveError: () -> Unit,
    onBack: () -> Unit,
    onSave: (WarehouseRequest) -> Unit
) {
    var code by remember(warehouse?.id) { mutableStateOf(warehouse?.code ?: "") }
    var name by remember(warehouse?.id) { mutableStateOf(warehouse?.name ?: "") }
    var address by remember(warehouse?.id) { mutableStateOf(warehouse?.address ?: "") }
    var description by remember(warehouse?.id) { mutableStateOf(warehouse?.description ?: "") }
    var isActive by remember(warehouse?.id) { mutableStateOf(warehouse?.isActive ?: true) }
    var validationMessage by remember(warehouse?.id) { mutableStateOf("") }

    GalaxyBackdrop {
        Column(Modifier.fillMaxSize()) {
            WarehousePageHeader(
                title = if (warehouse == null) "Tambah Gudang" else "Edit Gudang",
                subtitle = "Lengkapi informasi lokasi penyimpanan",
                onBack = onBack
            )

            Column(
                Modifier.weight(1f).fillMaxWidth()
                    .verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    Modifier.fillMaxWidth(),
                    color = GalaxySurface,
                    shape = RoundedCornerShape(23.dp),
                    border = BorderStroke(1.dp, GalaxyBorder),
                    shadowElevation = 2.dp
                ) {
                    Column(
                        Modifier.padding(17.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier.size(53.dp).background(
                                    GalaxyHeaderGradient, RoundedCornerShape(16.dp)
                                ),
                                contentAlignment = Alignment.Center
                            ) {
                                Warehouse3DIllustration(Modifier.size(47.dp), compact = true)
                            }

                            Spacer(Modifier.width(11.dp))
                            Column {
                                Text("Informasi Gudang", fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold, color = GalaxyText)
                                Text("Masukkan data utama gudang", fontSize = 10.sp,
                                    color = GalaxyMuted)
                            }
                        }

                        OutlinedTextField(
                            value = code,
                            onValueChange = {
                                code = it
                                validationMessage = ""
                                if (saveError.isNotBlank()) onClearSaveError()
                            },
                            label = { Text("Kode Gudang") },
                            placeholder = { Text("Contoh: WH-001") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            enabled = !isSaving,
                            shape = RoundedCornerShape(15.dp),
                            colors = galaxyTextFieldColors()
                        )

                        OutlinedTextField(
                            value = name,
                            onValueChange = {
                                name = it
                                validationMessage = ""
                                if (saveError.isNotBlank()) onClearSaveError()
                            },
                            label = { Text("Nama Gudang") },
                            placeholder = { Text("Masukkan nama gudang") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            enabled = !isSaving,
                            shape = RoundedCornerShape(15.dp),
                            colors = galaxyTextFieldColors()
                        )

                        OutlinedTextField(
                            value = address,
                            onValueChange = {
                                address = it
                                if (saveError.isNotBlank()) onClearSaveError()
                            },
                            label = { Text("Alamat Gudang (opsional)") },
                            placeholder = { Text("Masukkan alamat lengkap gudang") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2,
                            enabled = !isSaving,
                            shape = RoundedCornerShape(15.dp),
                            colors = galaxyTextFieldColors()
                        )

                        OutlinedTextField(
                            value = description,
                            onValueChange = {
                                description = it
                                if (saveError.isNotBlank()) onClearSaveError()
                            },
                            label = { Text("Deskripsi (opsional)") },
                            placeholder = { Text("Tambahkan keterangan tentang gudang") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 3,
                            enabled = !isSaving,
                            shape = RoundedCornerShape(15.dp),
                            colors = galaxyTextFieldColors()
                        )
                    }
                }

                Surface(
                    Modifier.fillMaxWidth(),
                    color = GalaxySurface,
                    shape = RoundedCornerShape(23.dp),
                    border = BorderStroke(1.dp, GalaxyBorder),
                    shadowElevation = 2.dp
                ) {
                    Column(Modifier.padding(17.dp)) {
                        Text("Status Gudang", fontSize = 14.sp,
                            fontWeight = FontWeight.Bold, color = GalaxyText)
                        Spacer(Modifier.height(5.dp))
                        Text("Tentukan apakah gudang dapat digunakan.",
                            fontSize = 11.sp, color = GalaxyMuted)
                        Spacer(Modifier.height(13.dp))

                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(9.dp)
                        ) {
                            Surface(
                                onClick = { if (!isSaving) isActive = true },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(15.dp),
                                color = if (isActive) GalaxyGreenSoft else GalaxyCream,
                                border = BorderStroke(1.dp,
                                    if (isActive) GalaxyGreen else GalaxyBorder)
                            ) {
                                Box(Modifier.padding(13.dp),
                                    contentAlignment = Alignment.Center) {
                                    Text("Aktif", fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isActive) GalaxyGreen else GalaxyMuted)
                                }
                            }

                            Surface(
                                onClick = { if (!isSaving) isActive = false },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(15.dp),
                                color = if (!isActive) GalaxyPinkPale else GalaxyCream,
                                border = BorderStroke(1.dp,
                                    if (!isActive) GalaxyRed else GalaxyBorder)
                            ) {
                                Box(Modifier.padding(13.dp),
                                    contentAlignment = Alignment.Center) {
                                    Text("Nonaktif", fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (!isActive) GalaxyRed else GalaxyMuted)
                                }
                            }
                        }
                    }
                }

                if (validationMessage.isNotBlank()) {
                    Text(validationMessage, color = GalaxyRed, fontSize = 11.sp)
                }

                if (saveError.isNotBlank()) {
                    WarehouseMessageCard(
                        saveError, true, "Tutup", onAction = onClearSaveError
                    )
                }
            }

            Surface(
                Modifier.fillMaxWidth(),
                color = GalaxySurface,
                shadowElevation = 4.dp
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onBack,
                        enabled = !isSaving,
                        modifier = Modifier.weight(1f).height(51.dp),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, GalaxyBorder),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = GalaxyText)
                    ) {
                        Text("Batal", color = GalaxyText)
                    }

                    Button(
                        onClick = {
                            when {
                                code.isBlank() -> validationMessage = "Kode gudang wajib diisi."
                                name.isBlank() -> validationMessage = "Nama gudang wajib diisi."
                                else -> {
                                    validationMessage = ""
                                    onClearSaveError()
                                    onSave(
                                        WarehouseRequest(
                                            code = code.trim(),
                                            name = name.trim(),
                                            address = address.trim().ifBlank { null },
                                            description = description.trim().ifBlank { null },
                                            isActive = isActive
                                        )
                                    )
                                }
                            }
                        },
                        enabled = !isSaving,
                        modifier = Modifier.weight(1.35f).height(51.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GalaxyPink,
                            contentColor = Color.White
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = Color.White
                            )
                        } else {
                            Text("Simpan Gudang", fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun galaxyTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = GalaxyPink,
    unfocusedBorderColor = GalaxyBorder,
    focusedLabelColor = GalaxyRoseDark,
    unfocusedLabelColor = GalaxyMuted,
    cursorColor = GalaxyRoseDark,
    focusedTextColor = GalaxyText,
    unfocusedTextColor = GalaxyText,
    focusedContainerColor = GalaxySurface,
    unfocusedContainerColor = GalaxySurface,
    disabledContainerColor = GalaxyCream,
    disabledTextColor = GalaxyMuted,
    disabledLabelColor = GalaxyMuted
)
