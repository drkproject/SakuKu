package com.example.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.TransactionEntity
import com.example.data.model.PeriodFilter
import com.example.ui.components.DayDropdownSelector
import com.example.ui.components.DonutChartContent
import com.example.ui.components.PeriodFilterBar
import com.example.ui.components.TransactionRowItem
import com.example.ui.theme.LocalSakuKuColors
import com.example.ui.theme.StatusSafeGreen
import com.example.ui.theme.StatusSafeMint
import com.example.ui.theme.StatusWarnAmber
import com.example.ui.theme.StatusWarnYellow
import com.example.ui.viewmodel.SakuKuUiState
import com.example.util.Formatters

@Composable
fun HomeScreen(
    state: SakuKuUiState,
    onOpenBudgetModal: () -> Unit,
    onSelectDay: (Int) -> Unit,
    onSelectChartPeriod: (PeriodFilter) -> Unit,
    onSelectCategoryPeriod: (PeriodFilter) -> Unit,
    onViewAllHistory: () -> Unit,
    onEditTransaction: (TransactionEntity) -> Unit,
    onDeleteTransaction: (TransactionEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalSakuKuColors.current
    val monthLabel = "${Formatters.MONTHS_ID[state.selectedMonth]} ${state.selectedYear}"
    val sim = state.simulation

    val monthlyPctClamped = sim.monthlyPercentUsed.coerceIn(0.0, 100.0).toFloat() / 100f
    val dailyPctClamped = sim.dailyPercentUsed.coerceIn(0.0, 100.0).toFloat() / 100f

    val monthlyBarColor = when {
        sim.monthlyPercentUsed >= 100.0 -> Color(0xFFEF4444)
        sim.monthlyPercentUsed >= 80.0 -> StatusWarnAmber
        else -> StatusSafeGreen
    }
    val monthlyStatusText = when {
        sim.monthlyPercentUsed >= 100.0 -> "● Melebihi Batas"
        sim.monthlyPercentUsed >= 80.0 -> "● Mendekati Batas"
        else -> "● Anggaran Aman"
    }

    val dailyBarColor = when {
        sim.dailyPercentUsed >= 100.0 -> Color(0xFFFCA5A5)
        sim.dailyPercentUsed >= 80.0 -> StatusWarnYellow
        else -> StatusSafeMint
    }
    val dailyStatusText = when {
        sim.dailyLimit <= 0L -> "● Batas Harian Belum Diatur"
        sim.dailyPercentUsed >= 100.0 -> "● Harian Melebihi Batas"
        sim.dailyPercentUsed >= 80.0 -> "● Harian Mendekati Batas"
        else -> "● Harian Aman"
    }
    val dailyRemaining = sim.dailyLimit - sim.dailyTotalUsed

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // HERO CARD
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(8.dp, RoundedCornerShape(18.dp))
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(MaterialTheme.colorScheme.primary, ext.primaryDark)
                            )
                        )
                        .padding(20.dp)
                        .animateContentSize()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "TOTAL PENGELUARAN",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.8.sp,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color.White.copy(alpha = 0.18f))
                                .clickable(onClick = onOpenBudgetModal)
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                .testTag("hero_budget_button")
                        ) {
                            Text(
                                text = "⚙️ Atur Batas",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = Formatters.formatRupiah(sim.monthlyTotalUsed),
                        style = MaterialTheme.typography.displaySmall.copy(fontSize = 31.sp),
                        color = Color.White,
                        modifier = Modifier.testTag("hero_total_expense")
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Terpakai ${sim.monthlyPercentUsed.toInt()}%",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                        Text(
                            text = "Batas: ${Formatters.formatRupiah(sim.monthlyLimit)}",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White.copy(alpha = 0.2f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(monthlyPctClamped)
                                .height(8.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(monthlyBarColor)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.2f))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = monthlyStatusText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }
                        Text(
                            text = if (sim.monthlyRemaining >= 0L) {
                                "Sisa ${Formatters.formatRupiah(sim.monthlyRemaining)}"
                            } else {
                                "Lebih ${Formatters.formatRupiah(kotlin.math.abs(sim.monthlyRemaining))}"
                            },
                            fontSize = 12.sp,
                            color = Color.White
                        )
                    }

                    // Daily Budget Section inside Hero
                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = Color.White.copy(alpha = 0.2f))
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Harian: ${Formatters.formatRupiah(sim.dailyTotalUsed)} / ${Formatters.formatRupiah(sim.dailyLimit)}",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White.copy(alpha = 0.95f),
                            modifier = Modifier.weight(1f)
                        )
                        DayDropdownSelector(
                            selectedYear = state.selectedYear,
                            selectedMonth = state.selectedMonth,
                            activeDay = state.activeDay,
                            onSelectDay = onSelectDay,
                            isHeroLightStyle = true,
                            testTag = "hero_day_select"
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White.copy(alpha = 0.2f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(dailyPctClamped)
                                .height(6.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(dailyBarColor)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = dailyStatusText,
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                        Text(
                            text = when {
                                sim.dailyLimit <= 0L -> "Atur batas harian di menu"
                                dailyRemaining >= 0L -> "Sisa hari ini ${Formatters.formatRupiah(dailyRemaining)}"
                                else -> "Lebih hari ini ${Formatters.formatRupiah(kotlin.math.abs(dailyRemaining))}"
                            },
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                    }
                }
            }

            // GRAFIK PENGELUARAN PER KATEGORI
            item {
                val chartPeriodLabel = periodDisplayLabel(state.chartPeriod, state)
                SectionHeaderRow(title = "Grafik Pengeluaran per Kategori", badge = monthLabel)
                Spacer(modifier = Modifier.height(10.dp))
                SakuKuCard {
                    PeriodFilterBar(
                        selectedPeriod = state.chartPeriod,
                        selectedYear = state.selectedYear,
                        selectedMonth = state.selectedMonth,
                        activeDay = state.activeDay,
                        onSelectPeriod = onSelectChartPeriod,
                        onSelectDay = onSelectDay,
                        tagPrefix = "chart_period"
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = when (state.chartPeriod) {
                            PeriodFilter.DAY -> "Proporsi nominal tiap kategori pada tanggal $chartPeriodLabel"
                            PeriodFilter.MONTH -> "Proporsi nominal tiap kategori pada bulan $chartPeriodLabel"
                            PeriodFilter.YEAR -> "Proporsi nominal tiap kategori sepanjang $chartPeriodLabel"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.muted
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    DonutChartContent(
                        totalExpense = state.chartTotal,
                        breakdown = state.chartBreakdown,
                        periodLabel = chartPeriodLabel
                    )
                }
            }

            // RINCIAN KATEGORI
            item {
                val catPeriodLabel = periodDisplayLabel(state.categoryPeriod, state)
                SectionHeaderRow(title = "Rincian Kategori", badge = monthLabel)
                Spacer(modifier = Modifier.height(10.dp))
                SakuKuCard {
                    PeriodFilterBar(
                        selectedPeriod = state.categoryPeriod,
                        selectedYear = state.selectedYear,
                        selectedMonth = state.selectedMonth,
                        activeDay = state.activeDay,
                        onSelectPeriod = onSelectCategoryPeriod,
                        onSelectDay = onSelectDay,
                        tagPrefix = "cat_period"
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = when (state.categoryPeriod) {
                            PeriodFilter.DAY -> "Distribusi pengeluaran tanggal $catPeriodLabel"
                            PeriodFilter.MONTH -> "Distribusi pengeluaran bulan $catPeriodLabel"
                            PeriodFilter.YEAR -> "Distribusi pengeluaran sepanjang $catPeriodLabel"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.muted
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    state.categoryBreakdown.forEachIndexed { idx, item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(ext.bg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = item.category.emoji, fontSize = 18.sp)
                                }
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 10.dp)
                                ) {
                                    Text(
                                        text = item.category.name,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(5.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(ext.bg)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth((item.percentage.toFloat() / 100f).coerceIn(0f, 1f))
                                                .height(5.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(MaterialTheme.colorScheme.primary)
                                        )
                                    }
                                }
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = Formatters.formatRupiah(item.amount),
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = String.format("%.1f%%", item.percentage),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.muted
                                )
                            }
                        }
                        if (idx < state.categoryBreakdown.lastIndex) {
                            HorizontalDivider(color = ext.border)
                        }
                    }
                }
            }

            // TRANSAKSI TERBARU
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Transaksi Terbaru",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Lihat Semua",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onViewAllHistory)
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                            .testTag("view_all_history_button")
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                SakuKuCard {
                    if (state.recentTransactions.isEmpty()) {
                        Text(
                            text = "Belum ada transaksi di bulan ini.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ext.muted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 20.dp)
                        )
                    } else {
                        state.recentTransactions.forEachIndexed { idx, trx ->
                            TransactionRowItem(
                                transaction = trx,
                                onEdit = { onEditTransaction(trx) },
                                onDelete = { onDeleteTransaction(trx) }
                            )
                            if (idx < state.recentTransactions.lastIndex) {
                                HorizontalDivider(color = ext.border)
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "SakuKu Android • Penyimpanan Lokal Cepat (Offline-First)",
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.muted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun SectionHeaderRow(
    title: String,
    badge: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = badge,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
fun SakuKuCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val ext = LocalSakuKuColors.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(ext.card)
            .border(1.dp, ext.border, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        content()
    }
}

private fun periodDisplayLabel(period: PeriodFilter, state: SakuKuUiState): String {
    val monthName = Formatters.MONTHS_ID[state.selectedMonth]
    return when (period) {
        PeriodFilter.DAY -> {
            val todayTag = if (Formatters.isToday(state.selectedYear, state.selectedMonth, state.activeDay)) " (Hari Ini)" else ""
            "${state.activeDay} $monthName ${state.selectedYear}$todayTag"
        }
        PeriodFilter.MONTH -> "$monthName ${state.selectedYear}"
        PeriodFilter.YEAR -> "Tahun ${state.selectedYear}"
    }
}
