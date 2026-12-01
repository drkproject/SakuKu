package com.example.ui.screens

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.TransactionEntity
import com.example.data.model.HistoryScope
import com.example.data.model.SakuKuCatalog
import com.example.ui.components.TransactionRowItem
import com.example.ui.theme.LocalSakuKuColors
import com.example.ui.viewmodel.SakuKuUiState
import com.example.util.Formatters

@Composable
fun HistoryScreen(
    state: SakuKuUiState,
    filterDescription: String,
    onSetScope: (HistoryScope) -> Unit,
    onSearchChange: (String) -> Unit,
    onCategoryFilterChange: (String) -> Unit,
    onMethodFilterChange: (String) -> Unit,
    onLocationFilterChange: (String) -> Unit,
    onResetFilters: () -> Unit,
    onOpenPdfPreview: () -> Unit,
    onExportCsv: () -> Unit,
    onExportExcel: () -> Unit,
    onExportJson: () -> Unit,
    onShareJsonSync: () -> Unit,
    onImportFile: () -> Unit,
    onDownloadTemplateCsv: () -> Unit,
    onPageChange: (Int) -> Unit,
    onPageSizeChange: (Int) -> Unit,
    onEditTransaction: (TransactionEntity) -> Unit,
    onDeleteTransaction: (TransactionEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalSakuKuColors.current
    val today = Formatters.todayParts()
    val monthName = Formatters.MONTHS_ID[state.selectedMonth]

    val hasSubFilter = state.searchQuery.isNotBlank() ||
        state.selectedCategoryFilter != "ALL" ||
        state.selectedMethodFilter != "ALL" ||
        state.selectedLocationFilter != "ALL"

    val countLabel = if (hasSubFilter) {
        "${state.filteredHistoryTransactions.size} dari ${state.historyBaseCount} Transaksi"
    } else {
        "${state.historyBaseCount} Transaksi"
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                SectionHeaderRow(title = "Riwayat Transaksi", badge = countLabel)
            }

            // FILTER CARD
            item {
                SakuKuCard {
                    // Scope toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "RENTANG WAKTU:",
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.muted
                        )
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(ext.bg)
                                .border(1.dp, ext.border, RoundedCornerShape(10.dp))
                                .padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            ScopePillButton(
                                label = "Bulanan ($monthName)",
                                isActive = state.historyScope == HistoryScope.MONTH,
                                isTodayPeriod = Formatters.isCurrentMonth(state.selectedYear, state.selectedMonth),
                                onClick = { onSetScope(HistoryScope.MONTH) },
                                tag = "history_scope_month"
                            )
                            ScopePillButton(
                                label = "Tahunan (${state.selectedYear})",
                                isActive = state.historyScope == HistoryScope.YEAR,
                                isTodayPeriod = state.selectedYear == today.year,
                                onClick = { onSetScope(HistoryScope.YEAR) },
                                tag = "history_scope_year"
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Search box
                    OutlinedTextField(
                        value = state.searchQuery,
                        onValueChange = onSearchChange,
                        placeholder = {
                            Text(
                                text = "Cari catatan, lokasi, metode, atau nominal...",
                                fontSize = 12.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = "Cari",
                                tint = ext.muted
                            )
                        },
                        trailingIcon = {
                            if (state.searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { onSearchChange("") },
                                    modifier = Modifier.testTag("clear_search_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "Hapus pencarian",
                                        tint = ext.muted
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("history_search_input")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Category & Method Dropdowns
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val catOptions = listOf("ALL" to "Semua Kategori") +
                            SakuKuCatalog.CATEGORIES.map { it.name to "${it.emoji} ${it.name}" }
                        FilterDropdownBox(
                            selectedValue = state.selectedCategoryFilter,
                            options = catOptions,
                            onSelect = onCategoryFilterChange,
                            modifier = Modifier.weight(1f),
                            testTag = "filter_category_dropdown"
                        )

                        val methodOptions = listOf("ALL" to "Semua Metode") +
                            SakuKuCatalog.PAYMENT_METHODS.map { it.value to "${it.emoji} ${it.value}" }
                        FilterDropdownBox(
                            selectedValue = state.selectedMethodFilter,
                            options = methodOptions,
                            onSelect = onMethodFilterChange,
                            modifier = Modifier.weight(1f),
                            testTag = "filter_method_dropdown"
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Location Dropdown + Reset button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val locOptions = listOf("ALL" to "Semua Lokasi") +
                            state.availableLocations.map { it to "📍 $it" }
                        FilterDropdownBox(
                            selectedValue = state.selectedLocationFilter,
                            options = locOptions,
                            onSelect = onLocationFilterChange,
                            modifier = Modifier.weight(1f),
                            testTag = "filter_location_dropdown"
                        )

                        if (hasSubFilter) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(ext.primaryLight)
                                    .clickable(onClick = onResetFilters)
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                                    .testTag("reset_filters_button")
                            ) {
                                Text(
                                    text = "Reset",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Filter Summary Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (!hasSubFilter) {
                                if (state.historyScope == HistoryScope.YEAR) {
                                    "Menampilkan semua transaksi tahun ${state.selectedYear}"
                                } else {
                                    "Menampilkan semua transaksi $monthName ${state.selectedYear}"
                                }
                            } else {
                                "Filter: $filterDescription"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.muted,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp)
                        )
                        Text(
                            text = Formatters.formatRupiah(state.filteredSubtotal),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // DATA & REPORT CENTER CARD
            item {
                SakuKuCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Laporan PDF, Ekspor & Sinkronisasi",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${state.filteredHistoryTransactions.size} data terpilih",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Row 1: PDF, CSV, Excel, JSON
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Button(
                            onClick = onOpenPdfPreview,
                            modifier = Modifier
                                .weight(1.2f)
                                .height(42.dp)
                                .testTag("export_pdf_button"),
                            contentPadding = PaddingValues(horizontal = 6.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = Color.White
                            )
                        ) {
                            Text("🖨️ PDF", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                        SecondaryActionBtn(
                            label = "📥 CSV",
                            onClick = onExportCsv,
                            modifier = Modifier.weight(1f),
                            testTag = "export_csv_button"
                        )
                        SecondaryActionBtn(
                            label = "📊 Excel",
                            onClick = onExportExcel,
                            modifier = Modifier.weight(1f),
                            testTag = "export_excel_button"
                        )
                        SecondaryActionBtn(
                            label = "📄 JSON",
                            onClick = onExportJson,
                            modifier = Modifier.weight(1f),
                            testTag = "export_json_button"
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Row 2: Import CSV/JSON & Fast Share Sync
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SecondaryActionBtn(
                            label = "⬆️ Impor CSV / JSON",
                            onClick = onImportFile,
                            modifier = Modifier.weight(1f),
                            testTag = "import_data_button"
                        )
                        SecondaryActionBtn(
                            label = "🔄 Bagikan Sync JSON",
                            onClick = onShareJsonSync,
                            modifier = Modifier.weight(1f),
                            testTag = "share_sync_json_button"
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Format Guide Box
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(ext.bg)
                            .border(1.dp, ext.border, RoundedCornerShape(10.dp))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "Format Kolom Impor CSV (pemisah koma):",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(7.dp))
                                .background(ext.card)
                                .border(1.dp, ext.border, RoundedCornerShape(7.dp))
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "Tanggal,Kategori,Catatan,Lokasi,Metode,Nominal",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.5.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Contoh: 2026-11-05,Makanan & Minuman,Makan Siang,Surabaya,QRIS,25000\n• Tanggal wajib format YYYY-MM-DD, Nominal angka tanpa titik/huruf.",
                            fontSize = 10.5.sp,
                            color = ext.muted,
                            lineHeight = 14.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(ext.primaryLight)
                                .clickable(onClick = onDownloadTemplateCsv)
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("download_template_csv_button")
                        ) {
                            Text(
                                text = "📄 Unduh Contoh Format CSV",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // PAGINATED TRANSACTIONS LIST
            item {
                SakuKuCard {
                    if (state.pagedHistoryTransactions.isEmpty()) {
                        val emptyMsg = if (hasSubFilter) {
                            "Tidak ada transaksi yang cocok dengan filter atau pencarian."
                        } else if (state.historyScope == HistoryScope.YEAR) {
                            "Belum ada transaksi pada tahun ${state.selectedYear}."
                        } else {
                            "Belum ada transaksi pada $monthName ${state.selectedYear}."
                        }
                        Text(
                            text = emptyMsg,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ext.muted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp)
                        )
                    } else {
                        state.pagedHistoryTransactions.forEachIndexed { idx, trx ->
                            TransactionRowItem(
                                transaction = trx,
                                onEdit = { onEditTransaction(trx) },
                                onDelete = { onDeleteTransaction(trx) }
                            )
                            if (idx < state.pagedHistoryTransactions.lastIndex) {
                                HorizontalDivider(color = ext.border)
                            }
                        }

                        // Pagination footer
                        val totalItems = state.filteredHistoryTransactions.size
                        val startIdx = (state.historyPage - 1) * state.historyPageSize + 1
                        val endIdx = kotlin.math.min(startIdx + state.pagedHistoryTransactions.size - 1, totalItems)

                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = ext.border)
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Menampilkan $startIdx–$endIdx dari $totalItems transaksi",
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.muted
                            )
                            PageSizeDropdown(
                                currentSize = state.historyPageSize,
                                onSelectSize = onPageSizeChange
                            )
                        }

                        if (state.historyTotalPages > 1) {
                            Spacer(modifier = Modifier.height(10.dp))
                            PaginationButtonsRow(
                                currentPage = state.historyPage,
                                totalPages = state.historyTotalPages,
                                onPageChange = onPageChange
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScopePillButton(
    label: String,
    isActive: Boolean,
    isTodayPeriod: Boolean,
    onClick: () -> Unit,
    tag: String
) {
    val ext = LocalSakuKuColors.current
    val bg = when {
        isActive -> MaterialTheme.colorScheme.primary
        isTodayPeriod -> ext.todayBg
        else -> Color.Transparent
    }
    val textColor = when {
        isActive -> Color.White
        isTodayPeriod -> ext.todayText
        else -> ext.muted
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag(tag)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = textColor,
            maxLines = 1
        )
    }
}

@Composable
private fun FilterDropdownBox(
    selectedValue: String,
    options: List<Pair<String, String>>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    val ext = LocalSakuKuColors.current
    var expanded by remember { mutableStateOf(false) }
    val selectedLabel = options.firstOrNull { it.first == selectedValue }?.second ?: options.first().second

    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(ext.bg)
                .border(1.dp, ext.border, RoundedCornerShape(10.dp))
                .clickable { expanded = true }
                .padding(horizontal = 10.dp, vertical = 10.dp)
                .testTag(testTag),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = selectedLabel,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Filled.KeyboardArrowDown,
                contentDescription = "Buka filter",
                tint = ext.muted,
                modifier = Modifier.size(16.dp)
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { (value, label) ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = label,
                            fontWeight = if (value == selectedValue) FontWeight.Bold else FontWeight.Normal,
                            color = if (value == selectedValue) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    },
                    onClick = {
                        expanded = false
                        onSelect(value)
                    }
                )
            }
        }
    }
}

@Composable
private fun SecondaryActionBtn(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .height(42.dp)
            .testTag(testTag),
        contentPadding = PaddingValues(horizontal = 6.dp),
        shape = RoundedCornerShape(10.dp)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun PageSizeDropdown(
    currentSize: Int,
    onSelectSize: (Int) -> Unit
) {
    val ext = LocalSakuKuColors.current
    var expanded by remember { mutableStateOf(false) }

    Box {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(7.dp))
                .background(ext.bg)
                .border(1.dp, ext.border, RoundedCornerShape(7.dp))
                .clickable { expanded = true }
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "Per hal: $currentSize",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Icon(
                imageVector = Icons.Filled.KeyboardArrowDown,
                contentDescription = "Ubah jumlah per halaman",
                tint = ext.muted,
                modifier = Modifier.size(14.dp)
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            listOf(10, 20, 50).forEach { sz ->
                DropdownMenuItem(
                    text = { Text("$sz per halaman") },
                    onClick = {
                        expanded = false
                        onSelectSize(sz)
                    }
                )
            }
        }
    }
}

@Composable
private fun PaginationButtonsRow(
    currentPage: Int,
    totalPages: Int,
    onPageChange: (Int) -> Unit
) {
    val ext = LocalSakuKuColors.current
    val pages = (1..totalPages).filter { p ->
        p == 1 || p == totalPages || (p >= currentPage - 1 && p <= currentPage + 1)
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        PageNavButton(
            text = "‹",
            enabled = currentPage > 1,
            isActive = false,
            onClick = { onPageChange(currentPage - 1) }
        )

        var prev = 0
        pages.forEach { p ->
            if (prev > 0 && p - prev > 1) {
                Text(
                    text = "…",
                    color = ext.muted,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
            PageNavButton(
                text = p.toString(),
                enabled = true,
                isActive = p == currentPage,
                onClick = { onPageChange(p) }
            )
            prev = p
        }

        PageNavButton(
            text = "›",
            enabled = currentPage < totalPages,
            isActive = false,
            onClick = { onPageChange(currentPage + 1) }
        )
    }
}

@Composable
private fun PageNavButton(
    text: String,
    enabled: Boolean,
    isActive: Boolean,
    onClick: () -> Unit
) {
    val ext = LocalSakuKuColors.current
    val bg = if (isActive) MaterialTheme.colorScheme.primary else ext.bg
    val border = if (isActive) MaterialTheme.colorScheme.primary else ext.border
    val textColor = when {
        isActive -> Color.White
        !enabled -> ext.muted.copy(alpha = 0.4f)
        else -> MaterialTheme.colorScheme.onSurface
    }
    Box(
        modifier = Modifier
            .padding(horizontal = 2.dp)
            .size(34.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(9.dp))
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = textColor
        )
    }
}
