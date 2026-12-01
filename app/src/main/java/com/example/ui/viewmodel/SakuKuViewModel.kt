package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppSettings
import com.example.data.local.TransactionEntity
import com.example.data.model.CategoryInfo
import com.example.data.model.HistoryScope
import com.example.data.model.MainTab
import com.example.data.model.PeriodFilter
import com.example.data.model.SakuKuCatalog
import com.example.data.model.ThemeMode
import com.example.data.repository.SakuKuRepository
import com.example.util.Formatters
import com.example.util.ReportExportHelper
import com.example.util.ReportMetrics
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CategoryBreakdownItem(
    val category: CategoryInfo,
    val amount: Long,
    val percentage: Double
)

data class MonthlyCategoryMatrixRow(
    val category: CategoryInfo,
    val monthlyTotals: List<Long>,
    val yearTotal: Long
)

data class SimulationMetrics(
    val monthlyTotalUsed: Long,
    val monthlyLimit: Long,
    val monthlyRemaining: Long,
    val monthlyPercentUsed: Double,
    val dailyTotalUsed: Long,
    val dailyLimit: Long,
    val dailyPercentUsed: Double,
    val dailyAverage: Long,
    val elapsedDaysInMonth: Int,
    val monthlyAverage: Long,
    val elapsedMonthsInYear: Int,
    val recommendedDaily: Long,
    val remainingDaysInMonth: Int
)

data class SakuKuUiState(
    val isLoading: Boolean = true,
    val currentTab: MainTab = MainTab.HOME,
    val selectedYear: Int = Formatters.todayParts().year,
    val selectedMonth: Int = Formatters.todayParts().month, // 0..11
    val activeDay: Int = Formatters.todayParts().day,
    val settings: AppSettings = AppSettings(),
    val allTransactions: List<TransactionEntity> = emptyList(),
    val monthTransactions: List<TransactionEntity> = emptyList(),
    val activeDayTransactions: List<TransactionEntity> = emptyList(),
    val recentTransactions: List<TransactionEntity> = emptyList(),
    val chartPeriod: PeriodFilter = PeriodFilter.MONTH,
    val categoryPeriod: PeriodFilter = PeriodFilter.MONTH,
    val chartTotal: Long = 0L,
    val chartBreakdown: List<CategoryBreakdownItem> = emptyList(),
    val categoryPeriodTotal: Long = 0L,
    val categoryBreakdown: List<CategoryBreakdownItem> = emptyList(),
    val historyScope: HistoryScope = HistoryScope.MONTH,
    val searchQuery: String = "",
    val selectedCategoryFilter: String = "ALL",
    val selectedMethodFilter: String = "ALL",
    val selectedLocationFilter: String = "ALL",
    val availableLocations: List<String> = emptyList(),
    val historyBaseCount: Int = 0,
    val filteredHistoryTransactions: List<TransactionEntity> = emptyList(),
    val filteredSubtotal: Long = 0L,
    val historyPage: Int = 1,
    val historyPageSize: Int = 10,
    val historyTotalPages: Int = 1,
    val pagedHistoryTransactions: List<TransactionEntity> = emptyList(),
    val simulation: SimulationMetrics = SimulationMetrics(0L, 3_000_000L, 3_000_000L, 0.0, 0L, 100_000L, 0.0, 0L, 1, 0L, 1, 100_000L, 1),
    val matrixRows: List<MonthlyCategoryMatrixRow> = emptyList(),
    val matrixMonthTotals: List<Long> = List(12) { 0L },
    val matrixGrandTotal: Long = 0L
)

private data class FilterNavState(
    val currentTab: MainTab = MainTab.HOME,
    val selectedYear: Int = Formatters.todayParts().year,
    val selectedMonth: Int = Formatters.todayParts().month,
    val activeDay: Int = Formatters.todayParts().day,
    val chartPeriod: PeriodFilter = PeriodFilter.MONTH,
    val categoryPeriod: PeriodFilter = PeriodFilter.MONTH,
    val historyScope: HistoryScope = HistoryScope.MONTH,
    val searchQuery: String = "",
    val selectedCategoryFilter: String = "ALL",
    val selectedMethodFilter: String = "ALL",
    val selectedLocationFilter: String = "ALL",
    val historyPage: Int = 1,
    val historyPageSize: Int = 10
)

class SakuKuViewModel(
    private val repository: SakuKuRepository
) : ViewModel() {

    private val navState = MutableStateFlow(FilterNavState())

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastEvents: SharedFlow<String> = _toastEvents.asSharedFlow()

    val uiState: StateFlow<SakuKuUiState> = combine(
        repository.observeTransactions(),
        repository.observeSettings(),
        navState
    ) { allTrx, settings, nav ->
        buildUiState(allTrx, settings, nav)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = SakuKuUiState()
    )

    private fun buildUiState(
        allTrx: List<TransactionEntity>,
        settings: AppSettings,
        nav: FilterNavState
    ): SakuKuUiState {
        val y = nav.selectedYear
        val m = nav.selectedMonth
        val maxDays = Formatters.daysInMonth(y, m)
        val clampedDay = nav.activeDay.coerceIn(1, maxDays)

        val monthTrx = allTrx.filter {
            val p = Formatters.parseDateParts(it.date)
            p != null && p.year == y && p.month == m
        }
        val dayTrx = monthTrx.filter {
            val p = Formatters.parseDateParts(it.date)
            p != null && p.day == clampedDay
        }
        val yearTrx = allTrx.filter {
            val p = Formatters.parseDateParts(it.date)
            p != null && p.year == y
        }

        fun trxForPeriod(period: PeriodFilter): List<TransactionEntity> = when (period) {
            PeriodFilter.DAY -> dayTrx
            PeriodFilter.MONTH -> monthTrx
            PeriodFilter.YEAR -> yearTrx
        }

        fun computeBreakdown(list: List<TransactionEntity>, sortDescAndFilterPositive: Boolean): Pair<Long, List<CategoryBreakdownItem>> {
            val total = list.sumOf { it.amount }
            val items = SakuKuCatalog.CATEGORIES.map { cat ->
                val amt = list.filter { it.category == cat.name }.sumOf { it.amount }
                val pct = if (total > 0L) (amt.toDouble() / total.toDouble()) * 100.0 else 0.0
                CategoryBreakdownItem(cat, amt, pct)
            }
            val finalItems = if (sortDescAndFilterPositive) {
                items.filter { it.amount > 0L }.sortedByDescending { it.amount }
            } else {
                items
            }
            return total to finalItems
        }

        val (chartTotal, chartBreakdown) = computeBreakdown(trxForPeriod(nav.chartPeriod), true)
        val (catTotal, catBreakdown) = computeBreakdown(trxForPeriod(nav.categoryPeriod), false)

        // History scope & filters
        val historyBase = if (nav.historyScope == HistoryScope.YEAR) yearTrx else monthTrx
        val availableLocs = historyBase
            .map { it.location.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .sorted()

        val activeLocFilter = if (nav.selectedLocationFilter != "ALL" && !availableLocs.contains(nav.selectedLocationFilter)) {
            "ALL"
        } else {
            nav.selectedLocationFilter
        }

        val q = nav.searchQuery.trim().lowercase()
        val filteredHistory = historyBase.filter { t ->
            val matchCat = nav.selectedCategoryFilter == "ALL" || t.category == nav.selectedCategoryFilter
            val matchMethod = nav.selectedMethodFilter == "ALL" || t.method.ifBlank { "Tunai" } == nav.selectedMethodFilter
            val matchLoc = activeLocFilter == "ALL" || t.location.trim() == activeLocFilter
            if (!matchCat || !matchMethod || !matchLoc) return@filter false
            if (q.isEmpty()) return@filter true
            t.note.lowercase().contains(q) ||
                t.category.lowercase().contains(q) ||
                t.location.lowercase().contains(q) ||
                t.method.lowercase().contains(q) ||
                t.amount.toString().contains(q) ||
                Formatters.formatRupiah(t.amount).lowercase().contains(q)
        }

        val totalItems = filteredHistory.size
        val pageSize = nav.historyPageSize.coerceAtLeast(1)
        val totalPages = kotlin.math.max(1, (totalItems + pageSize - 1) / pageSize)
        val safePage = nav.historyPage.coerceIn(1, totalPages)
        val startIdx = (safePage - 1) * pageSize
        val endIdx = kotlin.math.min(startIdx + pageSize, totalItems)
        val pagedHistory = if (totalItems == 0) emptyList() else filteredHistory.subList(startIdx, endIdx)

        // Simulation metrics
        val totalExpense = monthTrx.sumOf { it.amount }
        val dayExpense = dayTrx.sumOf { it.amount }
        val remaining = settings.monthlyLimit - totalExpense
        val monthlyPct = if (settings.monthlyLimit > 0L) (totalExpense.toDouble() / settings.monthlyLimit) * 100.0 else 0.0
        val dailyPct = if (settings.dailyLimit > 0L) (dayExpense.toDouble() / settings.dailyLimit) * 100.0 else 0.0

        val today = Formatters.todayParts()
        val isCurrentMonth = today.year == y && today.month == m
        val elapsedDaysInMonth = if (isCurrentMonth) kotlin.math.max(1, today.day) else maxDays
        val dailyAvg = kotlin.math.round(totalExpense.toDouble() / elapsedDaysInMonth).toLong()

        val yearTotal = yearTrx.sumOf { it.amount }
        val monthsWithData = yearTrx.mapNotNull { Formatters.parseDateParts(it.date)?.month }.toSet()
        val elapsedMonthsInYear = if (today.year == y) {
            kotlin.math.max(1, today.month + 1)
        } else {
            kotlin.math.max(1, if (monthsWithData.isNotEmpty()) monthsWithData.size else 12)
        }
        val monthlyAvg = kotlin.math.round(yearTotal.toDouble() / elapsedMonthsInYear).toLong()
        val remainingDays = if (isCurrentMonth) kotlin.math.max(1, maxDays - today.day + 1) else maxDays
        val recommendedDaily = if (remaining > 0L) remaining / remainingDays else 0L

        // Monthly category matrix for selectedYear
        val monthTotalsArr = LongArray(12)
        val matrixRows = SakuKuCatalog.CATEGORIES.map { cat ->
            val perMonth = LongArray(12)
            yearTrx.filter { it.category == cat.name }.forEach { t ->
                val p = Formatters.parseDateParts(t.date)
                if (p != null && p.month in 0..11) {
                    perMonth[p.month] += t.amount
                    monthTotalsArr[p.month] += t.amount
                }
            }
            MonthlyCategoryMatrixRow(
                category = cat,
                monthlyTotals = perMonth.toList(),
                yearTotal = perMonth.sum()
            )
        }

        return SakuKuUiState(
            isLoading = false,
            currentTab = nav.currentTab,
            selectedYear = y,
            selectedMonth = m,
            activeDay = clampedDay,
            settings = settings,
            allTransactions = allTrx,
            monthTransactions = monthTrx,
            activeDayTransactions = dayTrx,
            recentTransactions = monthTrx.take(5),
            chartPeriod = nav.chartPeriod,
            categoryPeriod = nav.categoryPeriod,
            chartTotal = chartTotal,
            chartBreakdown = chartBreakdown,
            categoryPeriodTotal = catTotal,
            categoryBreakdown = catBreakdown,
            historyScope = nav.historyScope,
            searchQuery = nav.searchQuery,
            selectedCategoryFilter = nav.selectedCategoryFilter,
            selectedMethodFilter = nav.selectedMethodFilter,
            selectedLocationFilter = activeLocFilter,
            availableLocations = availableLocs,
            historyBaseCount = historyBase.size,
            filteredHistoryTransactions = filteredHistory,
            filteredSubtotal = filteredHistory.sumOf { it.amount },
            historyPage = safePage,
            historyPageSize = pageSize,
            historyTotalPages = totalPages,
            pagedHistoryTransactions = pagedHistory,
            simulation = SimulationMetrics(
                monthlyTotalUsed = totalExpense,
                monthlyLimit = settings.monthlyLimit,
                monthlyRemaining = remaining,
                monthlyPercentUsed = monthlyPct,
                dailyTotalUsed = dayExpense,
                dailyLimit = settings.dailyLimit,
                dailyPercentUsed = dailyPct,
                dailyAverage = dailyAvg,
                elapsedDaysInMonth = elapsedDaysInMonth,
                monthlyAverage = monthlyAvg,
                elapsedMonthsInYear = elapsedMonthsInYear,
                recommendedDaily = recommendedDaily,
                remainingDaysInMonth = remainingDays
            ),
            matrixRows = matrixRows,
            matrixMonthTotals = monthTotalsArr.toList(),
            matrixGrandTotal = monthTotalsArr.sum()
        )
    }

    fun switchTab(tab: MainTab) {
        navState.value = navState.value.copy(currentTab = tab)
    }

    fun changeMonth(offset: Int) {
        val curr = navState.value
        var newMonth = curr.selectedMonth + offset
        var newYear = curr.selectedYear
        while (newMonth < 0) {
            newMonth += 12
            newYear -= 1
        }
        while (newMonth > 11) {
            newMonth -= 12
            newYear += 1
        }
        val today = Formatters.todayParts()
        val newDay = if (newYear == today.year && newMonth == today.month) today.day else 1
        navState.value = curr.copy(
            selectedYear = newYear,
            selectedMonth = newMonth,
            activeDay = newDay,
            historyPage = 1
        )
    }

    fun selectMonthYear(year: Int, monthZeroBased: Int) {
        val today = Formatters.todayParts()
        val newDay = if (year == today.year && monthZeroBased == today.month) today.day else 1
        navState.value = navState.value.copy(
            selectedYear = year,
            selectedMonth = monthZeroBased,
            activeDay = newDay,
            historyPage = 1
        )
    }

    fun jumpToToday() {
        val today = Formatters.todayParts()
        navState.value = navState.value.copy(
            selectedYear = today.year,
            selectedMonth = today.month,
            activeDay = today.day,
            historyPage = 1
        )
    }

    fun setActiveDay(day: Int) {
        navState.value = navState.value.copy(activeDay = day)
    }

    fun setChartPeriod(period: PeriodFilter) {
        navState.value = navState.value.copy(chartPeriod = period)
    }

    fun setCategoryPeriod(period: PeriodFilter) {
        navState.value = navState.value.copy(categoryPeriod = period)
    }

    fun setHistoryScope(scope: HistoryScope) {
        navState.value = navState.value.copy(historyScope = scope, historyPage = 1)
    }

    fun updateSearchQuery(query: String) {
        navState.value = navState.value.copy(searchQuery = query, historyPage = 1)
    }

    fun updateCategoryFilter(cat: String) {
        navState.value = navState.value.copy(selectedCategoryFilter = cat, historyPage = 1)
    }

    fun updateMethodFilter(method: String) {
        navState.value = navState.value.copy(selectedMethodFilter = method, historyPage = 1)
    }

    fun updateLocationFilter(location: String) {
        navState.value = navState.value.copy(selectedLocationFilter = location, historyPage = 1)
    }

    fun resetHistoryFilters() {
        navState.value = navState.value.copy(
            searchQuery = "",
            selectedCategoryFilter = "ALL",
            selectedMethodFilter = "ALL",
            selectedLocationFilter = "ALL",
            historyPage = 1
        )
    }

    fun setHistoryPage(page: Int) {
        navState.value = navState.value.copy(historyPage = page)
    }

    fun setHistoryPageSize(size: Int) {
        navState.value = navState.value.copy(historyPageSize = size, historyPage = 1)
    }

    fun saveTransaction(
        editingId: Long?,
        amount: Long,
        category: String,
        note: String,
        location: String,
        method: String,
        date: String
    ) {
        viewModelScope.launch {
            repository.saveTransaction(editingId, amount, category, note, location, method, date)
            val parsed = Formatters.parseDateParts(date)
            if (parsed != null) {
                navState.value = navState.value.copy(
                    selectedYear = parsed.year,
                    selectedMonth = parsed.month,
                    activeDay = parsed.day
                )
            }
            _toastEvents.tryEmit(if (editingId != null) "Transaksi diperbarui" else "Transaksi tersimpan di perangkat")
        }
    }

    fun deleteTransaction(id: Long) {
        viewModelScope.launch {
            repository.deleteTransaction(id)
            _toastEvents.tryEmit("Transaksi dihapus")
        }
    }

    fun saveBudgets(monthlyLimit: Long, dailyLimit: Long) {
        viewModelScope.launch {
            repository.updateBudgets(monthlyLimit, dailyLimit)
            _toastEvents.tryEmit("Batas anggaran berhasil disimpan!")
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            repository.updateThemeMode(mode)
        }
    }

    fun setAccentId(accentId: String) {
        viewModelScope.launch {
            repository.updateAccentId(accentId)
        }
    }

    fun importFileText(fileName: String, content: String) {
        viewModelScope.launch {
            try {
                val parsed = if (fileName.lowercase().endsWith(".json") || content.trimStart().startsWith("[")) {
                    ReportExportHelper.parseJsonTransactions(content)
                } else {
                    ReportExportHelper.parseCsvTransactions(content)
                }
                if (parsed.isEmpty()) {
                    _toastEvents.tryEmit("Tidak ditemukan data transaksi yang valid pada file.")
                    return@launch
                }
                val result = repository.importTransactionsDedup(parsed)
                val msg = when {
                    result.insertedCount == 0 && result.skippedDuplicates > 0 ->
                        "Semua ${result.skippedDuplicates} baris sudah ada sebelumnya."
                    result.skippedDuplicates > 0 ->
                        "Berhasil impor ${result.insertedCount} transaksi baru (${result.skippedDuplicates} duplikat dilewati)."
                    else ->
                        "Berhasil mengimpor ${result.insertedCount} transaksi ke perangkat!"
                }
                _toastEvents.tryEmit(msg)
            } catch (e: Exception) {
                _toastEvents.tryEmit("Gagal mengimpor file: ${e.message ?: "Format tidak valid"}")
            }
        }
    }

    fun getMonthsWithDataForYear(year: Int): Set<Int> {
        return uiState.value.allTransactions
            .mapNotNull { Formatters.parseDateParts(it.date) }
            .filter { it.year == year }
            .map { it.month }
            .toSet()
    }

    fun getHistoryFilterDescription(state: SakuKuUiState): String {
        val monthName = Formatters.MONTHS_ID[state.selectedMonth]
        val baseLabel = if (state.historyScope == HistoryScope.YEAR) {
            "Tahun ${state.selectedYear}"
        } else {
            "$monthName ${state.selectedYear}"
        }
        val parts = mutableListOf(baseLabel)
        if (state.selectedCategoryFilter != "ALL") parts.add("Kategori: ${state.selectedCategoryFilter}")
        if (state.selectedMethodFilter != "ALL") parts.add("Metode: ${state.selectedMethodFilter}")
        if (state.selectedLocationFilter != "ALL") parts.add("Lokasi: ${state.selectedLocationFilter}")
        if (state.searchQuery.isNotBlank()) parts.add("Cari: \"${state.searchQuery.trim()}\"")
        return parts.joinToString(" | ")
    }

    fun getExportFilePrefix(state: SakuKuUiState): String {
        val monthName = Formatters.MONTHS_ID[state.selectedMonth]
        val base = if (state.historyScope == HistoryScope.YEAR) {
            "SakuKu_Tahun_${state.selectedYear}"
        } else {
            "SakuKu_${monthName}_${state.selectedYear}"
        }
        val hasSubFilter = state.searchQuery.isNotBlank() ||
            state.selectedCategoryFilter != "ALL" ||
            state.selectedMethodFilter != "ALL" ||
            state.selectedLocationFilter != "ALL"
        return if (hasSubFilter) "${base}_Terfilter" else base
    }

    fun buildReportMetrics(state: SakuKuUiState): ReportMetrics {
        val target = state.filteredHistoryTransactions
        val monthName = Formatters.MONTHS_ID[state.selectedMonth]
        val periodTitle = if (state.historyScope == HistoryScope.YEAR) {
            "Tahun ${state.selectedYear}"
        } else {
            "$monthName ${state.selectedYear}"
        }
        val total = target.sumOf { it.amount }
        val today = Formatters.todayParts()

        val (daysCount, monthsCount) = if (state.historyScope == HistoryScope.YEAR) {
            val isCurrYear = today.year == state.selectedYear
            val dCount = if (isCurrYear) {
                val cal = java.util.Calendar.getInstance()
                cal.get(java.util.Calendar.DAY_OF_YEAR).coerceAtLeast(1)
            } else {
                val isLeap = (state.selectedYear % 4 == 0 && state.selectedYear % 100 != 0) || (state.selectedYear % 400 == 0)
                if (isLeap) 366 else 365
            }
            val mCount = if (isCurrYear) {
                (today.month + 1).coerceAtLeast(1)
            } else {
                val activeMonths = target.mapNotNull { Formatters.parseDateParts(it.date)?.month }.toSet()
                if (activeMonths.isNotEmpty()) activeMonths.size else 12
            }
            dCount to mCount
        } else {
            val daysInM = Formatters.daysInMonth(state.selectedYear, state.selectedMonth)
            val isCurrMonth = today.year == state.selectedYear && today.month == state.selectedMonth
            val dCount = if (isCurrMonth) today.day.coerceAtLeast(1) else daysInM
            dCount to 1
        }

        return ReportMetrics(
            periodTitle = periodTitle,
            filterDescription = getHistoryFilterDescription(state),
            totalExpense = total,
            dailyAvg = kotlin.math.round(total.toDouble() / daysCount).toLong(),
            monthlyAvg = kotlin.math.round(total.toDouble() / monthsCount).toLong(),
            transactionCount = target.size,
            printedAt = Formatters.currentFormattedDateTime()
        )
    }

    companion object {
        fun factory(repository: SakuKuRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return SakuKuViewModel(repository) as T
                }
            }
    }
}
