package com.example.copera.ui.screens.qc

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.copera.data.model.QCInspectionData

// ============================================================
// DETAIL RIWAYAT QC
// Khusus menampilkan hasil pemeriksaan QC yang sudah tersimpan.
// ============================================================

@Composable
fun QCHistoryDetailPage(
    inspection: QCInspectionData,
    onBack: () -> Unit
) {
    val product = inspection.batch?.product

    val unitName = product?.unit?.name
        ?: product?.unit?.symbol
        ?: "unit"

    val resultText = when {
        inspection.failedQuantity > 0 && inspection.passedQuantity > 0 ->
            "Sebagian gagal"

        inspection.failedQuantity > 0 -> "Gagal"
        inspection.reinspectionQuantity > 0 -> "QC ulang"
        inspection.passedQuantity > 0 -> "Lolos"
        else -> "Belum ada hasil"
    }

    val resultColor = when {
        inspection.failedQuantity > 0 -> DetailRed
        inspection.reinspectionQuantity > 0 -> DetailOrange
        inspection.passedQuantity > 0 -> DetailGreen
        else -> DetailMuted
    }

    val resultType = when {
        inspection.failedQuantity > 0 && inspection.passedQuantity > 0 ->
            "warning"

        inspection.failedQuantity > 0 -> "fail"
        inspection.reinspectionQuantity > 0 -> "reinspection"
        inspection.passedQuantity > 0 -> "pass"
        else -> "history"
    }

    val resultBackground = when {
        inspection.failedQuantity > 0 -> DetailSoftRed
        inspection.reinspectionQuantity > 0 -> DetailSoftYellow
        inspection.passedQuantity > 0 -> DetailSoftGreen
        else -> DetailSoftLavender
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DetailBackground)
    ) {
        QCDetailHeader(
            title = "Detail Riwayat QC",
            subtitle = "Informasi hasil pemeriksaan",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            QCDetailIntro(
                title = "Rincian Pemeriksaan QC",
                description = "Informasi produk, hasil pemeriksaan, dan petugas yang melakukan pengecekan.",
                iconType = "history"
            )

            // INFORMASI PRODUK DAN GAMBAR
            QCDetailCard {
                Box {
                    QCPhoto(
                        name = product?.name,
                        modifier = Modifier.fillMaxWidth(),
                        height = 185.dp,
                        imageUrl = product?.imageUrl ?: product?.image
                    )

                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(10.dp)
                    ) {
                        QCStatusBadge(
                            text = resultText,
                            type = resultType,
                            color = resultColor,
                            backgroundColor = resultBackground
                        )
                    }
                }

                Spacer(Modifier.height(15.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    QCDetailIconTile(
                        "product",
                        size = 47.dp
                    )

                    Spacer(Modifier.width(11.dp))

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            product?.name
                                ?.takeIf { it.isNotBlank() }
                                ?: "Produk tidak diketahui",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DetailText
                        )

                        Spacer(Modifier.height(5.dp))

                        Text(
                            "SKU: ${product?.sku?.takeIf { it.isNotBlank() } ?: "-"}",
                            fontSize = 10.sp,
                            color = DetailMuted
                        )

                        Spacer(Modifier.height(4.dp))

                        Text(
                            "Batch: ${inspection.batch?.batchNumber?.takeIf { it.isNotBlank() } ?: "-"}",
                            fontSize = 10.sp,
                            color = DetailMuted
                        )
                    }
                }
            }

            // RINGKASAN HASIL QC
            QCDetailCard {
                Column(
                    verticalArrangement = Arrangement.spacedBy(13.dp)
                ) {
                    QCDetailSectionHeading(
                        "Ringkasan Hasil QC",
                        "Rekap jumlah barang berdasarkan hasil pemeriksaan."
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QCDetailSummaryCard(
                            modifier = Modifier.weight(1f),
                            title = "Lolos",
                            value = formatQuantity(inspection.passedQuantity),
                            type = "pass",
                            color = DetailGreen
                        )

                        QCDetailSummaryCard(
                            modifier = Modifier.weight(1f),
                            title = "Gagal",
                            value = formatQuantity(inspection.failedQuantity),
                            type = "fail",
                            color = DetailRed
                        )

                        QCDetailSummaryCard(
                            modifier = Modifier.weight(1f),
                            title = "QC Ulang",
                            value = formatQuantity(inspection.reinspectionQuantity),
                            type = "reinspection",
                            color = DetailOrange
                        )
                    }

                    HorizontalDivider(color = DetailBorder)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                DetailSoftBrush,
                                RoundedCornerShape(16.dp)
                            )
                            .border(
                                1.dp,
                                DetailBorder,
                                RoundedCornerShape(16.dp)
                            )
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                "Jumlah diperiksa",
                                fontSize = 10.sp,
                                color = DetailMuted
                            )

                            Spacer(Modifier.height(5.dp))

                            Text(
                                "${formatQuantity(inspection.inspectedQuantity)} $unitName",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DetailText
                            )
                        }

                        QCDetailIconTile(
                            "summary",
                            size = 49.dp
                        )
                    }
                }
            }

            // INFORMASI PEMERIKSAAN
            QCDetailCard {
                Column(
                    verticalArrangement = Arrangement.spacedBy(13.dp)
                ) {
                    QCDetailSectionHeading(
                        "Informasi Pemeriksaan",
                        "Detail waktu, tahap, dan petugas pemeriksa."
                    )

                    QCDetailInfoRow(
                        "Tanggal",
                        inspection.inspectionDate
                            ?.takeIf { it.isNotBlank() }
                            ?.replace("T", " ")
                            ?.take(16)
                            ?: "-",
                        "date"
                    )

                    QCDetailInfoRow(
                        "Tahap pemeriksaan",
                        if (inspection.inspectionStage == "reinspection") {
                            "QC Ulang"
                        } else {
                            "QC Awal"
                        },
                        "repeat"
                    )

                    QCDetailInfoRow(
                        "Petugas pemeriksa",
                        inspection.user?.name
                            ?.takeIf { it.isNotBlank() }
                            ?: "-",
                        "detail"
                    )

                    HorizontalDivider(color = DetailBorder)

                    QCDetailInfoRow(
                        "Jumlah diperiksa",
                        "${formatQuantity(inspection.inspectedQuantity)} $unitName",
                        "product"
                    )

                    QCDetailInfoRow(
                        "Gudang",
                        "Informasi gudang tidak tersedia",
                        "warehouse"
                    )
                }
            }

            // CATATAN PEMERIKSAAN
            QCDetailCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    QCDetailIconTile(
                        "note",
                        size = 43.dp
                    )

                    Spacer(Modifier.width(11.dp))

                    Column {
                        Text(
                            "Catatan Pemeriksaan",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = DetailText
                        )

                        Text(
                            "Keterangan tambahan dari petugas",
                            fontSize = 10.sp,
                            color = DetailMuted
                        )
                    }
                }

                Spacer(Modifier.height(13.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            DetailSoftBrush,
                            RoundedCornerShape(14.dp)
                        )
                        .padding(13.dp)
                ) {
                    Text(
                        inspection.notes
                            ?.takeIf { it.isNotBlank() }
                            ?: "Tidak ada catatan pemeriksaan.",
                        fontSize = 12.sp,
                        color = DetailText,
                        lineHeight = 19.sp
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}