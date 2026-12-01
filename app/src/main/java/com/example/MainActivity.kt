package com.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.SakuKuDatabase
import com.example.data.local.SettingsDataStore
import com.example.data.local.TransactionEntity
import com.example.data.model.MainTab
import com.example.data.repository.SakuKuRepository
import com.example.ui.components.BudgetModalDialog
import com.example.ui.components.MonthPickerDialog
import com.example.ui.components.PdfPreviewDialog
import com.example.ui.components.TopHeaderBar
import com.example.ui.components.TransactionEditorSheet
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SummaryScreen
import com.example.ui.theme.LocalSakuKuColors
import com.example.ui.theme.SakuKuTheme
import com.example.ui.viewmodel.SakuKuViewModel
import com.example.util.Formatters
import com.example.util.ReportExportHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = SakuKuDatabase.getInstance(applicationContext)
        val settingsStore = SettingsDataStore(applicationContext)
        val repository = SakuKuRepository(db.transactionDao(), settingsStore)

        setContent {
            val viewModel: SakuKuViewModel = viewModel(
                factory = SakuKuViewModel.factory(repository)
            )
            SakuKuApp(viewModel = viewModel)
        }
    }
}

@Composable
fun SakuKuApp(viewModel: SakuKuViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var showMonthPicker by remember { mutableStateOf(false) }
    var showBudgetModal by remember { mutableStateOf(false) }
    var showTrxEditor by remember { mutableStateOf(false) }
    var editingTrx by remember { mutableStateOf<TransactionEntity?>(null) }
    var pendingDeleteTrx by remember { mutableStateOf<TransactionEntity?>(null) }
    var showPdfPreview by remember { mutableStateOf(false) }

    // Pending export bytes for SAF CreateDocument
    var pendingExportBytes by remember { mutableStateOf<ByteArray?>(null) }

    val createExportDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val uri: Uri? = result.data?.data
        val bytes = pendingExportBytes
        pendingExportBytes = null
        if (uri != null && bytes != null) {
            scope.launch {
                val ok = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(bytes)
                        }
                    }.isSuccess
                }
                snackbarHostState.showSnackbar(
                    if (ok) "File berhasil disimpan ke perangkat!" else "Gagal menyimpan file."
                )
            }
        }
    }

    val openImportDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val (fileName, text) = withContext(Dispatchers.IO) {
                    val name = queryFileName(context, uri) ?: "import.csv"
                    val content = context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                        it.readText()
                    } ?: ""
                    name to content
                }
                viewModel.importFileText(fileName, text)
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.toastEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Handle system back on non-Home tabs
    BackHandler(enabled = state.currentTab != MainTab.HOME) {
        viewModel.switchTab(MainTab.HOME)
    }

    fun launchSaveDocument(fileName: String, mimeType: String, bytes: ByteArray) {
        pendingExportBytes = bytes
        val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = mimeType
            putExtra(Intent.EXTRA_TITLE, fileName)
        }
        createExportDocLauncher.launch(intent)
    }

    SakuKuTheme(
        themeMode = state.settings.themeMode,
        accentId = state.settings.accentId
    ) {
        val ext = LocalSakuKuColors.current

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = ext.bg,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    TopHeaderBar(
                        selectedYear = state.selectedYear,
                        selectedMonth = state.selectedMonth,
                        onPreviousMonth = { viewModel.changeMonth(-1) },
                        onNextMonth = { viewModel.changeMonth(1) },
                        onOpenMonthPicker = { showMonthPicker = true }
                    )
                },
                floatingActionButton = {
                    ExtendedFloatingActionButton(
                        onClick = {
                            editingTrx = null
                            showTrxEditor = true
                        },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White,
                        shape = RoundedCornerShape(30.dp),
                        modifier = Modifier.testTag("fab_add_transaction")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "Catat Pengeluaran"
                        )
                        Text(
                            text = "Catat",
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(start = 6.dp)
                        )
                    }
                },
                bottomBar = {
                    if (!useNavRail) {
                        NavigationBar(
                            containerColor = ext.card,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            MainNavItems.forEach { (tab, label, selectedIcon, unselectedIcon) ->
                                val selected = state.currentTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.switchTab(tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) selectedIcon else unselectedIcon,
                                            contentDescription = label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = label,
                                            fontWeight = FontWeight.Bold
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = ext.primaryLight,
                                        unselectedIconColor = ext.muted,
                                        unselectedTextColor = ext.muted
                                    ),
                                    modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useNavRail) {
                        NavigationRail(containerColor = ext.card) {
                            MainNavItems.forEach { (tab, label, selectedIcon, unselectedIcon) ->
                                val selected = state.currentTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.switchTab(tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) selectedIcon else unselectedIcon,
                                            contentDescription = label
                                        )
                                    },
                                    label = { Text(label, fontWeight = FontWeight.Bold) },
                                    modifier = Modifier.testTag("rail_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        when (state.currentTab) {
                            MainTab.HOME -> HomeScreen(
                                state = state,
                                onOpenBudgetModal = { showBudgetModal = true },
                                onSelectDay = { viewModel.setActiveDay(it) },
                                onSelectChartPeriod = { viewModel.setChartPeriod(it) },
                                onSelectCategoryPeriod = { viewModel.setCategoryPeriod(it) },
                                onViewAllHistory = { viewModel.switchTab(MainTab.HISTORY) },
                                onEditTransaction = { trx ->
                                    editingTrx = trx
                                    showTrxEditor = true
                                },
                                onDeleteTransaction = { trx -> pendingDeleteTrx = trx }
                            )

                            MainTab.HISTORY -> HistoryScreen(
                                state = state,
                                filterDescription = viewModel.getHistoryFilterDescription(state),
                                onSetScope = { viewModel.setHistoryScope(it) },
                                onSearchChange = { viewModel.updateSearchQuery(it) },
                                onCategoryFilterChange = { viewModel.updateCategoryFilter(it) },
                                onMethodFilterChange = { viewModel.updateMethodFilter(it) },
                                onLocationFilterChange = { viewModel.updateLocationFilter(it) },
                                onResetFilters = { viewModel.resetHistoryFilters() },
                                onOpenPdfPreview = {
                                    if (state.filteredHistoryTransactions.isEmpty()) {
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Tidak ada data transaksi pada filter saat ini.")
                                        }
                                    } else {
                                        showPdfPreview = true
                                    }
                                },
                                onExportCsv = {
                                    val list = state.filteredHistoryTransactions
                                    if (list.isEmpty()) {
                                        scope.launch { snackbarHostState.showSnackbar("Tidak ada transaksi untuk diekspor ke CSV.") }
                                    } else {
                                        val csv = ReportExportHelper.generateCsv(list)
                                        val name = "${viewModel.getExportFilePrefix(state)}.csv"
                                        launchSaveDocument(name, "text/csv", csv.toByteArray(Charsets.UTF_8))
                                    }
                                },
                                onExportExcel = {
                                    val list = state.filteredHistoryTransactions
                                    if (list.isEmpty()) {
                                        scope.launch { snackbarHostState.showSnackbar("Tidak ada transaksi untuk diekspor ke Excel.") }
                                    } else {
                                        val sheetTitle = "${Formatters.MONTHS_ID[state.selectedMonth]} ${state.selectedYear}"
                                        val xml = ReportExportHelper.generateExcelXml(list, sheetTitle)
                                        val name = "${viewModel.getExportFilePrefix(state)}.xls"
                                        launchSaveDocument(name, "application/vnd.ms-excel", xml.toByteArray(Charsets.UTF_8))
                                    }
                                },
                                onExportJson = {
                                    val list = state.filteredHistoryTransactions
                                    if (list.isEmpty()) {
                                        scope.launch { snackbarHostState.showSnackbar("Tidak ada transaksi untuk diekspor ke JSON.") }
                                    } else {
                                        val json = ReportExportHelper.generateJson(list)
                                        val name = "${viewModel.getExportFilePrefix(state)}.json"
                                        launchSaveDocument(name, "application/json", json.toByteArray(Charsets.UTF_8))
                                    }
                                },
                                onShareJsonSync = {
                                    val list = state.allTransactions
                                    if (list.isEmpty()) {
                                        scope.launch { snackbarHostState.showSnackbar("Belum ada transaksi untuk dibagikan.") }
                                    } else {
                                        val json = ReportExportHelper.generateJson(list)
                                        ReportExportHelper.shareFileBytes(
                                            context = context,
                                            bytes = json.toByteArray(Charsets.UTF_8),
                                            fileName = "SakuKu_Sync_Backup.json",
                                            mimeType = "application/json"
                                        )
                                    }
                                },
                                onImportFile = {
                                    openImportDocLauncher.launch(
                                        arrayOf("text/csv", "text/comma-separated-values", "application/csv", "application/json", "*/*")
                                    )
                                },
                                onDownloadTemplateCsv = {
                                    val tpl = ReportExportHelper.generateImportTemplateCsv()
                                    launchSaveDocument("Contoh_Format_Impor_SakuKu.csv", "text/csv", tpl.toByteArray(Charsets.UTF_8))
                                },
                                onPageChange = { viewModel.setHistoryPage(it) },
                                onPageSizeChange = { viewModel.setHistoryPageSize(it) },
                                onEditTransaction = { trx ->
                                    editingTrx = trx
                                    showTrxEditor = true
                                },
                                onDeleteTransaction = { trx -> pendingDeleteTrx = trx }
                            )

                            MainTab.SUMMARY -> SummaryScreen(
                                state = state,
                                onSaveBudgets = { monthly, daily -> viewModel.saveBudgets(monthly, daily) },
                                onSelectThemeMode = { viewModel.setThemeMode(it) },
                                onSelectAccentId = { viewModel.setAccentId(it) }
                            )
                        }
                    }
                }
            }
        }

        // MODALS
        if (showMonthPicker) {
            MonthPickerDialog(
                initialYear = state.selectedYear,
                activeYear = state.selectedYear,
                activeMonth = state.selectedMonth,
                monthsWithDataForYear = { yr -> viewModel.getMonthsWithDataForYear(yr) },
                onSelectMonthYear = { yr, m -> viewModel.selectMonthYear(yr, m) },
                onJumpToday = { viewModel.jumpToToday() },
                onDismiss = { showMonthPicker = false }
            )
        }

        if (showBudgetModal) {
            BudgetModalDialog(
                initialMonthlyLimit = state.settings.monthlyLimit,
                initialDailyLimit = state.settings.dailyLimit,
                onSave = { monthly, daily -> viewModel.saveBudgets(monthly, daily) },
                onDismiss = { showBudgetModal = false }
            )
        }

        if (showTrxEditor) {
            TransactionEditorSheet(
                editingTransaction = editingTrx,
                defaultYear = state.selectedYear,
                defaultMonth = state.selectedMonth,
                defaultDay = state.activeDay,
                allTransactions = state.allTransactions,
                onSave = { id, amt, cat, note, loc, method, date ->
                    viewModel.saveTransaction(id, amt, cat, note, loc, method, date)
                },
                onDismiss = {
                    showTrxEditor = false
                    editingTrx = null
                }
            )
        }

        if (pendingDeleteTrx != null) {
            val target = pendingDeleteTrx!!
            AlertDialog(
                onDismissRequest = { pendingDeleteTrx = null },
                title = { Text("Hapus Transaksi?") },
                text = {
                    Text("Hapus \"${target.note.ifBlank { target.category }}\" (${Formatters.formatRupiah(target.amount)})?")
                },
                confirmButton = {
                    TextButton(onClick = {
                        viewModel.deleteTransaction(target.id)
                        pendingDeleteTrx = null
                    }) {
                        Text("Hapus", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { pendingDeleteTrx = null }) {
                        Text("Batal")
                    }
                }
            )
        }

        if (showPdfPreview) {
            val metrics = remember(state.filteredHistoryTransactions, state.historyScope, state.selectedYear, state.selectedMonth) {
                viewModel.buildReportMetrics(state)
            }
            val filePrefix = viewModel.getExportFilePrefix(state)
            PdfPreviewDialog(
                transactions = state.filteredHistoryTransactions,
                metrics = metrics,
                onSavePdf = {
                    val bytes = ReportExportHelper.buildA4PdfBytes(state.filteredHistoryTransactions, metrics)
                    showPdfPreview = false
                    launchSaveDocument("$filePrefix.pdf", "application/pdf", bytes)
                },
                onSharePdf = {
                    val bytes = ReportExportHelper.buildA4PdfBytes(state.filteredHistoryTransactions, metrics)
                    showPdfPreview = false
                    ReportExportHelper.shareFileBytes(context, bytes, "$filePrefix.pdf", "application/pdf")
                },
                onPrintPdf = {
                    val bytes = ReportExportHelper.buildA4PdfBytes(state.filteredHistoryTransactions, metrics)
                    showPdfPreview = false
                    ReportExportHelper.printPdfBytes(context, bytes, filePrefix)
                },
                onDismiss = { showPdfPreview = false }
            )
        }
    }
}

private data class NavItemSpec(
    val tab: MainTab,
    val label: String,
    val selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector
)

private val MainNavItems = listOf(
    NavItemSpec(MainTab.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home),
    NavItemSpec(MainTab.HISTORY, "Riwayat", Icons.AutoMirrored.Filled.List, Icons.AutoMirrored.Filled.List),
    NavItemSpec(MainTab.SUMMARY, "Ringkasan", Icons.Filled.PieChart, Icons.Outlined.PieChart)
)

private fun queryFileName(context: android.content.Context, uri: Uri): String? {
    return context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (idx >= 0 && cursor.moveToFirst()) cursor.getString(idx) else null
    }
}
