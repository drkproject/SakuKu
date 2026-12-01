package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PeriodFilter
import com.example.data.model.SakuKuCatalog
import com.example.ui.theme.LocalSakuKuColors
import com.example.ui.viewmodel.CategoryBreakdownItem
import com.example.util.Formatters

@Composable
fun PeriodFilterBar(
    selectedPeriod: PeriodFilter,
    selectedYear: Int,
    selectedMonth: Int,
    activeDay: Int,
    onSelectPeriod: (PeriodFilter) -> Unit,
    onSelectDay: (Int) -> Unit,
    tagPrefix: String,
    modifier: Modifier = Modifier
) {
    val ext = LocalSakuKuColors.current
    val today = Formatters.todayParts()

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(ext.bg)
                .border(1.dp, ext.border, RoundedCornerShape(10.dp))
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            listOf(
                PeriodFilter.DAY to "Hari",
                PeriodFilter.MONTH to "Bulan",
                PeriodFilter.YEAR to "Tahun"
            ).forEach { (period, label) ->
                val isActive = selectedPeriod == period
                val isTodayPill = when (period) {
                    PeriodFilter.DAY -> Formatters.isToday(selectedYear, selectedMonth, activeDay)
                    PeriodFilter.MONTH -> Formatters.isCurrentMonth(selectedYear, selectedMonth)
                    PeriodFilter.YEAR -> selectedYear == today.year
                }
                val bg = when {
                    isActive -> MaterialTheme.colorScheme.primary
                    isTodayPill -> ext.todayBg
                    else -> Color.Transparent
                }
                val textColor = when {
                    isActive -> Color.White
                    isTodayPill -> ext.todayText
                    else -> ext.muted
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(bg)
                        .clickable { onSelectPeriod(period) }
                        .padding(horizontal = 11.dp, vertical = 6.dp)
                        .testTag("${tagPrefix}_${period.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = textColor
                    )
                }
            }
        }

        if (selectedPeriod == PeriodFilter.DAY) {
            DayDropdownSelector(
                selectedYear = selectedYear,
                selectedMonth = selectedMonth,
                activeDay = activeDay,
                onSelectDay = onSelectDay,
                isHeroLightStyle = false,
                testTag = "${tagPrefix}_day_select"
            )
        }
    }
}

@Composable
fun DayDropdownSelector(
    selectedYear: Int,
    selectedMonth: Int,
    activeDay: Int,
    onSelectDay: (Int) -> Unit,
    isHeroLightStyle: Boolean,
    testTag: String
) {
    val ext = LocalSakuKuColors.current
    var expanded by remember { mutableStateOf(false) }
    val daysCount = Formatters.daysInMonth(selectedYear, selectedMonth)
    val monthShort = Formatters.MONTHS_SHORT[selectedMonth]
    val isTodaySelected = Formatters.isToday(selectedYear, selectedMonth, activeDay)

    val bg = when {
        isHeroLightStyle && isTodaySelected -> Color.White.copy(alpha = 0.92f)
        isHeroLightStyle -> Color.White.copy(alpha = 0.16f)
        isTodaySelected -> ext.todayBg
        else -> ext.bg
    }
    val border = when {
        isHeroLightStyle && isTodaySelected -> Color.White
        isHeroLightStyle -> Color.White.copy(alpha = 0.30f)
        isTodaySelected -> ext.todayBorder
        else -> ext.border
    }
    val textColor = when {
        isHeroLightStyle && isTodaySelected -> ext.primaryDark
        isHeroLightStyle -> Color.White
        isTodaySelected -> ext.todayText
        else -> MaterialTheme.colorScheme.onSurface
    }

    Box {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(bg)
                .border(1.dp, border, RoundedCornerShape(8.dp))
                .clickable { expanded = true }
                .padding(horizontal = 8.dp, vertical = 5.dp)
                .testTag(testTag),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = "$activeDay $monthShort${if (isTodaySelected) " (Hari Ini)" else ""}",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = textColor,
                maxLines = 1
            )
            Icon(
                imageVector = Icons.Filled.KeyboardArrowDown,
                contentDescription = "Pilih Tanggal",
                tint = textColor,
                modifier = Modifier.size(14.dp)
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            for (d in 1..daysCount) {
                val itemIsToday = Formatters.isToday(selectedYear, selectedMonth, d)
                DropdownMenuItem(
                    text = {
                        Text(
                            text = "$d $monthShort${if (itemIsToday) " (Hari Ini)" else ""}",
                            fontWeight = if (d == activeDay || itemIsToday) FontWeight.Bold else FontWeight.Normal,
                            color = if (itemIsToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    },
                    onClick = {
                        expanded = false
                        onSelectDay(d)
                    }
                )
            }
        }
    }
}

@Composable
fun DonutChartContent(
    totalExpense: Long,
    breakdown: List<CategoryBreakdownItem>,
    periodLabel: String,
    modifier: Modifier = Modifier
) {
    val ext = LocalSakuKuColors.current
    val primaryColor = MaterialTheme.colorScheme.primary

    if (totalExpense <= 0L || breakdown.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = 22.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Belum ada pengeluaran pada $periodLabel untuk ditampilkan dalam grafik.",
                style = MaterialTheme.typography.bodyMedium,
                color = ext.muted,
                textAlign = TextAlign.Center
            )
        }
        return
    }

    val firstCatName = SakuKuCatalog.CATEGORIES.first().name
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier.size(144.dp),
            contentAlignment = Alignment.Center
        ) {
            val borderCol = ext.border.copy(alpha = 0.45f)
            Canvas(modifier = Modifier.size(144.dp)) {
                val strokePx = 18.dp.toPx()
                drawArc(
                    color = borderCol,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = strokePx)
                )
                var startAngle = -90f
                breakdown.forEach { item ->
                    val sweep = (item.percentage.toFloat() / 100f) * 360f
                    val segColor = if (item.category.name == firstCatName) primaryColor else item.category.color
                    drawArc(
                        color = segColor,
                        startAngle = startAngle,
                        sweepAngle = sweep,
                        useCenter = false,
                        style = Stroke(width = strokePx, cap = StrokeCap.Butt)
                    )
                    startAngle += sweep
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "TOTAL",
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = ext.muted
                )
                Text(
                    text = Formatters.formatCompact(totalExpense),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            breakdown.forEach { item ->
                val segColor = if (item.category.name == firstCatName) primaryColor else item.category.color
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(segColor)
                        )
                        Text(
                            text = "${item.category.emoji} ${item.category.shortName}",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${Formatters.formatCompact(item.amount)} (${item.percentage.toInt()}%)",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
