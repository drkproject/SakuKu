package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AccentPalette
import com.example.data.model.ThemeMode
import com.example.ui.theme.LocalSakuKuColors
import com.example.ui.theme.StatusDangerLightText
import com.example.ui.theme.StatusDangerRed
import com.example.ui.theme.StatusDangerSoft
import com.example.ui.theme.StatusWarnBg
import com.example.ui.theme.StatusWarnText
import com.example.ui.viewmodel.SakuKuUiState
import com.example.util.Formatters

@Composable
fun SummaryScreen(
    state: SakuKuUiState,
    onSaveBudgets: (monthly: Long, daily: Long) -> Unit,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onSelectAccentId: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalSakuKuColors.current
    val sim = state.simulation
    val monthLabel = "${Formatters.MONTHS_ID[state.selectedMonth]} ${state.selectedYear}"
    val today = Formatters.todayParts()

    var monthlyText by remember { mutableStateOf(state.settings.monthlyLimit.toString()) }
    var dailyText by remember { mutableStateOf(state.settings.dailyLimit.toString()) }
    LaunchedEffect(state.settings.monthlyLimit, state.settings.dailyLimit) {
        monthlyText = state.settings.monthlyLimit.toString()
        dailyText = state.settings.dailyLimit.toString()
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // PENGATURAN ANGGARAN
            item {
                SectionHeaderRow(title = "Pengaturan Anggaran", badge = "")
                Spacer(modifier = Modifier.height(10.dp))
                SakuKuCard {
                    Text(
                        text = "Atur batas pengeluaran bulanan dan harian untuk menjaga keuangan tetap sehat.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.muted
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = monthlyText,
                        onValueChange = { monthlyText = it.filter { ch -> ch.isDigit() }.take(12) },
                        label = { Text("Batas Anggaran Bulanan (Rp)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tab_monthly_budget_input")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = dailyText,
                        onValueChange = { dailyText = it.filter { ch -> ch.isDigit() }.take(12) },
                        label = { Text("Batas Pengeluaran Per Hari (Rp)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tab_daily_budget_input")
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = {
                            val m = monthlyText.toLongOrNull() ?: 0L
                            val d = dailyText.toLongOrNull() ?: 0L
                            onSaveBudgets(m, d)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("tab_save_budget_button"),
                        shape = RoundedCornerShape(11.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.White
                        )
                    ) {
                        Text(text = "Simpan Batas Anggaran", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // SIMULASI & STATUS ANGGARAN
            item {
                SectionHeaderRow(title = "Simulasi & Status Anggaran", badge = monthLabel)
                Spacer(modifier = Modifier.height(10.dp))
                SakuKuCard {
                    val (bannerBg, bannerTextCol, bannerLabel) = when {
                        sim.monthlyLimit <= 0L -> Triple(ext.primaryLight, MaterialTheme.colorScheme.primary, "● Batas Bulanan Belum Diatur")
                        sim.monthlyPercentUsed >= 100.0 -> Triple(StatusDangerSoft, StatusDangerLightText, "● Status Bulanan: Melebihi Batas")
                        sim.monthlyPercentUsed >= 80.0 -> Triple(StatusWarnBg, StatusWarnText, "● Status Bulanan: Mendekati Batas")
                        else -> Triple(ext.primaryLight, MaterialTheme.colorScheme.primary, "● Status Bulanan: Anggaran Aman")
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(bannerBg)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = bannerLabel,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = bannerTextCol
                        )
                        Text(
                            text = if (sim.monthlyLimit > 0L) "${sim.monthlyPercentUsed.toInt()}% terpakai" else "-",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = bannerTextCol
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // 2x2 Metric Grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SimMetricBox(
                            title = "BATAS BULANAN",
                            value = Formatters.formatRupiah(sim.monthlyLimit),
                            sub = if (sim.monthlyRemaining >= 0L) {
                                "Sisa ${Formatters.formatRupiah(sim.monthlyRemaining)}"
                            } else {
                                "Lebih ${Formatters.formatRupiah(kotlin.math.abs(sim.monthlyRemaining))}"
                            },
                            isAccent = false,
                            modifier = Modifier.weight(1f)
                        )
                        SimMetricBox(
                            title = "BATAS HARIAN",
                            value = Formatters.formatRupiah(sim.dailyLimit),
                            sub = when {
                                sim.dailyLimit <= 0L -> "Belum diatur"
                                sim.dailyPercentUsed >= 100.0 -> "Tgl ${state.activeDay}: Melebihi batas"
                                sim.dailyPercentUsed >= 80.0 -> "Tgl ${state.activeDay}: Mendekati batas"
                                else -> "Tgl ${state.activeDay}: Aman (${sim.dailyPercentUsed.toInt()}%)"
                            },
                            isAccent = false,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SimMetricBox(
                            title = "RATA-RATA HARIAN",
                            value = Formatters.formatRupiah(sim.dailyAverage),
                            sub = "Rata-rata (${sim.elapsedDaysInMonth} hari berjalan)",
                            isAccent = true,
                            modifier = Modifier.weight(1f)
                        )
                        SimMetricBox(
                            title = "RATA-RATA BULANAN",
                            value = Formatters.formatRupiah(sim.monthlyAverage),
                            sub = "Tahun ${state.selectedYear} (${sim.elapsedMonthsInYear} bln)",
                            isAccent = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = ext.border)
                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "RINCIAN PEMAKAIAN",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.muted
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    SimDetailRow("Total Terpakai (Bulan Ini)", Formatters.formatRupiah(sim.monthlyTotalUsed), false)
                    HorizontalDivider(color = ext.border)
                    SimDetailRow(
                        label = "Sisa / Selisih Anggaran Bulanan",
                        value = Formatters.formatRupiah(sim.monthlyRemaining),
                        isAccent = sim.monthlyRemaining >= 0L,
                        isDanger = sim.monthlyRemaining < 0L
                    )
                    HorizontalDivider(color = ext.border)
                    SimDetailRow(
                        label = "Terpakai pada Tanggal Aktif",
                        value = "${Formatters.formatRupiah(sim.dailyTotalUsed)} (Tgl ${state.activeDay})",
                        isAccent = false
                    )
                    HorizontalDivider(color = ext.border)
                    SimDetailRow(
                        label = "Saran Batas Harian Sisa Bulan",
                        value = if (sim.monthlyRemaining > 0L) {
                            "${Formatters.formatRupiah(sim.recommendedDaily)} / hari (${sim.remainingDaysInMonth} hr tersisa)"
                        } else {
                            "Rp 0 / hari (Batas bulanan habis)"
                        },
                        isAccent = true
                    )
                }
            }

            // RINGKASAN TIAP BULAN PER KATEGORI MATRIX
            item {
                SectionHeaderRow(
                    title = "Ringkasan Tiap Bulan per Kategori",
                    badge = "Tahun ${state.selectedYear}"
                )
                Spacer(modifier = Modifier.height(10.dp))
                SakuKuCard {
                    Text(
                        text = "Perbandingan pengeluaran setiap kategori sepanjang tahun aktif (geser tabel ke samping bila perlu).",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.muted
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    val scrollState = rememberScrollState()
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(scrollState)
                    ) {
                        // Header row
                        Row(
                            modifier = Modifier
                                .border(0.dp, Color.Transparent)
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Kategori",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = ext.muted,
                                modifier = Modifier.width(142.dp)
                            )
                            Formatters.MONTHS_SHORT.forEachIndexed { mIdx, mShort ->
                                val isTodayCol = state.selectedYear == today.year && mIdx == today.month
                                val isSelectedMonth = mIdx == state.selectedMonth
                                Box(
                                    modifier = Modifier
                                        .width(56.dp)
                                        .background(if (isTodayCol) ext.todayBg else Color.Transparent)
                                        .padding(vertical = 4.dp, horizontal = 3.dp),
                                    contentAlignment = Alignment.CenterEnd
                                ) {
                                    Text(
                                        text = if (isTodayCol) "$mShort •" else mShort,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelectedMonth) MaterialTheme.colorScheme.primary else ext.muted,
                                        textDecoration = if (isSelectedMonth) TextDecoration.Underline else TextDecoration.None
                                    )
                                }
                            }
                            Text(
                                text = "Total",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = ext.muted,
                                textAlign = TextAlign.End,
                                modifier = Modifier
                                    .width(72.dp)
                                    .padding(end = 4.dp)
                            )
                        }
                        HorizontalDivider(color = ext.border)

                        // Category rows
                        state.matrixRows.forEach { row ->
                            Row(
                                modifier = Modifier.padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${row.category.emoji} ${row.category.name}",
                                    fontSize = 11.5.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.width(142.dp)
                                )
                                row.monthlyTotals.forEachIndexed { mIdx, amt ->
                                    val isTodayCol = state.selectedYear == today.year && mIdx == today.month
                                    Box(
                                        modifier = Modifier
                                            .width(56.dp)
                                            .background(if (isTodayCol) ext.todayBg else Color.Transparent)
                                            .padding(vertical = 4.dp, horizontal = 3.dp),
                                        contentAlignment = Alignment.CenterEnd
                                    ) {
                                        Text(
                                            text = Formatters.formatCompact(amt),
                                            fontSize = 11.5.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                                Text(
                                    text = Formatters.formatCompact(row.yearTotal),
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier
                                        .width(72.dp)
                                        .padding(end = 4.dp)
                                )
                            }
                            HorizontalDivider(color = ext.border)
                        }

                        // Total Bulanan row
                        Row(
                            modifier = Modifier.padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Total Bulanan",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.width(142.dp)
                            )
                            state.matrixMonthTotals.forEachIndexed { mIdx, amt ->
                                val isTodayCol = state.selectedYear == today.year && mIdx == today.month
                                Box(
                                    modifier = Modifier
                                        .width(56.dp)
                                        .background(if (isTodayCol) ext.todayBg else Color.Transparent)
                                        .padding(vertical = 4.dp, horizontal = 3.dp),
                                    contentAlignment = Alignment.CenterEnd
                                ) {
                                    Text(
                                        text = Formatters.formatCompact(amt),
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Text(
                                text = Formatters.formatRupiah(state.matrixGrandTotal),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.End,
                                modifier = Modifier
                                    .width(72.dp)
                                    .padding(end = 4.dp)
                            )
                        }
                    }
                }
            }

            // ATUR TEMA APLIKASI
            item {
                SectionHeaderRow(title = "Atur Tema Aplikasi", badge = "")
                Spacer(modifier = Modifier.height(10.dp))
                SakuKuCard {
                    Text(
                        text = "Mode Tampilan",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = ext.muted
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ThemeMode.entries.forEach { mode ->
                            val isActive = state.settings.themeMode == mode
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isActive) ext.primaryLight else ext.bg)
                                    .border(
                                        1.dp,
                                        if (isActive) MaterialTheme.colorScheme.primary else ext.border,
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable { onSelectThemeMode(mode) }
                                    .padding(vertical = 10.dp, horizontal = 6.dp)
                                    .testTag("theme_mode_${mode.key}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = mode.label,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Warna Aksen",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = ext.muted
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AccentPalette.ALL.forEach { palette ->
                            val isActive = state.settings.accentId == palette.id
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(palette.primary)
                                    .border(
                                        width = if (isActive) 2.5.dp else 0.dp,
                                        color = if (isActive) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable { onSelectAccentId(palette.id) }
                                    .testTag("accent_swatch_${palette.id}"),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isActive) {
                                    Text(
                                        text = "✓",
                                        color = Color.White,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SimMetricBox(
    title: String,
    value: String,
    sub: String,
    isAccent: Boolean,
    modifier: Modifier = Modifier
) {
    val ext = LocalSakuKuColors.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(ext.bg)
            .border(1.dp, ext.border, RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Text(
            text = title,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = ext.muted
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.ExtraBold,
            color = if (isAccent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = sub,
            fontSize = 11.sp,
            color = ext.muted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SimDetailRow(
    label: String,
    value: String,
    isAccent: Boolean,
    isDanger: Boolean = false
) {
    val ext = LocalSakuKuColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 12.5.sp,
            color = ext.muted,
            modifier = Modifier
                .weight(1f)
                .padding(end = 8.dp)
        )
        Text(
            text = value,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Bold,
            color = when {
                isDanger -> StatusDangerRed
                isAccent -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.onSurface
            },
            textAlign = TextAlign.End
        )
    }
}
