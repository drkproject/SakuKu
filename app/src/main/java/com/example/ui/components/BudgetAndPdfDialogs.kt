package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.local.TransactionEntity
import com.example.data.model.SakuKuCatalog
import com.example.ui.theme.LocalSakuKuColors
import com.example.ui.theme.StatusDangerRed
import com.example.util.Formatters
import com.example.util.ReportMetrics

@Composable
fun BudgetModalDialog(
    initialMonthlyLimit: Long,
    initialDailyLimit: Long,
    onSave: (Long, Long) -> Unit,
    onDismiss: () -> Unit
) {
    val ext = LocalSakuKuColors.current
    var monthlyText by remember { mutableStateOf(initialMonthlyLimit.toString()) }
    var dailyText by remember { mutableStateOf(initialDailyLimit.toString()) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = ext.card,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, ext.border, RoundedCornerShape(20.dp))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Atur Batas Anggaran",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = monthlyText,
                    onValueChange = {
                        monthlyText = it.filter { ch -> ch.isDigit() }.take(12)
                        errorMsg = null
                    },
                    label = { Text("Nominal Batas Bulanan (Rp)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("modal_monthly_budget_input")
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = dailyText,
                    onValueChange = {
                        dailyText = it.filter { ch -> ch.isDigit() }.take(12)
                        errorMsg = null
                    },
                    label = { Text("Nominal Batas Per Hari (Rp)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("modal_daily_budget_input")
                )

                if (errorMsg != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = errorMsg!!,
                        color = StatusDangerRed,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("cancel_budget_modal_button"),
                        shape = RoundedCornerShape(11.dp)
                    ) {
                        Text("Batal", fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = {
                            val m = monthlyText.toLongOrNull()
                            val d = dailyText.toLongOrNull()
                            if (m == null || d == null || m < 0L || d < 0L) {
                                errorMsg = "Masukkan angka batas anggaran yang valid."
                            } else {
                                onSave(m, d)
                                onDismiss()
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("save_budget_modal_button"),
                        shape = RoundedCornerShape(11.dp)
                    ) {
                        Text("Simpan", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun PdfPreviewDialog(
    transactions: List<TransactionEntity>,
    metrics: ReportMetrics,
    onSavePdf: () -> Unit,
    onSharePdf: () -> Unit,
    onPrintPdf: () -> Unit,
    onDismiss: () -> Unit
) {
    val ext = LocalSakuKuColors.current

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = ext.card,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, ext.border, RoundedCornerShape(20.dp))
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Laporan PDF Keuangan",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(ext.bg)
                            .testTag("close_pdf_preview_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Tutup",
                            tint = ext.muted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                // Hint bar
                Text(
                    text = "Pilih Simpan PDF untuk menyimpan file ke perangkat, Bagikan untuk mengirim, atau Cetak melalui printer.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.muted,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ext.bg)
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                )

                // Formal Paper Sheet Preview
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                        .background(Color(0xFFCBD5E1))
                        .verticalScroll(rememberScrollState())
                        .padding(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White)
                            .padding(14.dp)
                    ) {
                        Text(
                            text = "LAPORAN PENGELUARAN KEUANGAN — SAKUKU",
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = Color(0xFF111827),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = "Periode: ${metrics.periodTitle}",
                            fontFamily = FontFamily.Serif,
                            fontSize = 10.sp,
                            color = Color(0xFF374151),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        HorizontalDivider(color = Color(0xFF111827), thickness = 1.5.dp)
                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Filter: ${metrics.filterDescription}",
                            fontFamily = FontFamily.Serif,
                            fontSize = 9.sp,
                            color = Color(0xFF1F2937)
                        )
                        Text(
                            text = "Dicetak: ${metrics.printedAt}",
                            fontFamily = FontFamily.Serif,
                            fontSize = 9.sp,
                            color = Color(0xFF1F2937)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Summary Mini Table
                        FormalTableRow(
                            cells = listOf("Total", "Rata Harian", "Rata Bulanan", "Jumlah"),
                            weights = listOf(1.1f, 1f, 1f, 0.7f),
                            isHeader = true
                        )
                        FormalTableRow(
                            cells = listOf(
                                Formatters.formatRupiah(metrics.totalExpense),
                                Formatters.formatRupiah(metrics.dailyAvg),
                                Formatters.formatRupiah(metrics.monthlyAvg),
                                "${metrics.transactionCount}"
                            ),
                            weights = listOf(1.1f, 1f, 1f, 0.7f),
                            isTotal = true
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "I. RINGKASAN PER KATEGORI",
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = Color(0xFF111827)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        FormalTableRow(
                            cells = listOf("Kategori", "Porsi", "Jumlah"),
                            weights = listOf(1.5f, 0.6f, 1f),
                            isHeader = true
                        )
                        SakuKuCatalog.CATEGORIES.forEach { cat ->
                            val amt = transactions.filter { it.category == cat.name }.sumOf { it.amount }
                            val pct = if (metrics.totalExpense > 0L) {
                                String.format("%.1f%%", (amt.toDouble() / metrics.totalExpense) * 100.0)
                            } else "0.0%"
                            FormalTableRow(
                                cells = listOf(cat.name, pct, Formatters.formatRupiah(amt)),
                                weights = listOf(1.5f, 0.6f, 1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "II. DAFTAR TRANSAKSI (${transactions.size})",
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = Color(0xFF111827)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        FormalTableRow(
                            cells = listOf("Tanggal", "Keterangan", "Nominal"),
                            weights = listOf(0.9f, 1.4f, 1f),
                            isHeader = true
                        )
                        transactions.take(15).forEach { t ->
                            FormalTableRow(
                                cells = listOf(
                                    t.date,
                                    t.note.ifBlank { t.category },
                                    Formatters.formatRupiah(t.amount)
                                ),
                                weights = listOf(0.9f, 1.4f, 1f)
                            )
                        }
                        if (transactions.size > 15) {
                            Text(
                                text = "... dan ${transactions.size - 15} transaksi lainnya di file PDF lengkap.",
                                fontFamily = FontFamily.Serif,
                                fontSize = 8.5.sp,
                                color = Color(0xFF4B5563),
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }

                // Bottom actions
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onSavePdf,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("pdf_save_button"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.White
                        )
                    ) {
                        Text(text = "📥 Simpan", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onSharePdf,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("pdf_share_button"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(text = "📤 Bagikan", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onPrintPdf,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("pdf_print_button"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(text = "🖨️ Cetak", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun FormalTableRow(
    cells: List<String>,
    weights: List<Float>,
    isHeader: Boolean = false,
    isTotal: Boolean = false
) {
    val bg = when {
        isHeader -> Color(0xFFF3F4F6)
        isTotal -> Color(0xFFF9FAFB)
        else -> Color.White
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(bg)
            .border(0.6.dp, Color(0xFF374151))
    ) {
        cells.forEachIndexed { idx, text ->
            Text(
                text = text,
                fontFamily = FontFamily.Serif,
                fontWeight = if (isHeader || isTotal) FontWeight.Bold else FontWeight.Normal,
                fontSize = 8.5.sp,
                color = Color(0xFF111827),
                modifier = Modifier
                    .weight(weights[idx])
                    .padding(horizontal = 4.dp, vertical = 4.dp)
            )
        }
    }
}
