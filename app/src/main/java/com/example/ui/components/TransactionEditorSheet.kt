package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.TransactionEntity
import com.example.data.model.SakuKuCatalog
import com.example.ui.theme.LocalSakuKuColors
import com.example.ui.theme.StatusDangerRed
import com.example.util.Formatters
import java.util.Calendar
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TransactionEditorSheet(
    editingTransaction: TransactionEntity?,
    defaultYear: Int,
    defaultMonth: Int,
    defaultDay: Int,
    allTransactions: List<TransactionEntity>,
    onSave: (editingId: Long?, amount: Long, category: String, note: String, location: String, method: String, date: String) -> Unit,
    onDismiss: () -> Unit
) {
    val ext = LocalSakuKuColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var amountText by remember(editingTransaction) {
        mutableStateOf(editingTransaction?.amount?.toString() ?: "")
    }
    var selectedCategory by remember(editingTransaction) {
        mutableStateOf(editingTransaction?.category ?: SakuKuCatalog.CATEGORIES.first().name)
    }
    var noteText by remember(editingTransaction) {
        mutableStateOf(editingTransaction?.note ?: "")
    }
    var locationText by remember(editingTransaction) {
        mutableStateOf(editingTransaction?.location ?: "")
    }
    var selectedMethod by remember(editingTransaction) {
        mutableStateOf(editingTransaction?.method?.ifBlank { "Tunai" } ?: "Tunai")
    }
    var selectedDate by remember(editingTransaction) {
        mutableStateOf(
            editingTransaction?.date ?: Formatters.formatIsoDate(defaultYear, defaultMonth, defaultDay)
        )
    }
    var showDatePicker by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val amountNumeric = amountText.toLongOrNull() ?: 0L
    val activeCatInfo = SakuKuCatalog.categoryByName(selectedCategory)

    val noteSuggestions = remember(selectedCategory, allTransactions) {
        val recentForCat = allTransactions
            .filter { it.category == selectedCategory && it.note.isNotBlank() }
            .map { it.note.trim() }
            .distinct()
            .take(3)
        (recentForCat + activeCatInfo.suggestions).distinct().take(6)
    }

    val recentLocations = remember(allTransactions) {
        allTransactions
            .map { it.location.trim() }
            .filter { it.isNotBlank() }
            .distinct()
            .take(6)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ext.card,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (editingTransaction != null) "Edit Transaksi" else "Catat Pengeluaran",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(ext.bg)
                        .testTag("close_trx_sheet_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Tutup",
                        tint = ext.muted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            HorizontalDivider(color = ext.border)

            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                // Amount Hero Box
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(ext.bg)
                        .border(1.5.dp, ext.border, RoundedCornerShape(14.dp))
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "NOMINAL PENGELUARAN",
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.muted
                        )
                        Text(
                            text = Formatters.formatRupiah(amountNumeric),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Rp",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        BasicTextField(
                            value = amountText,
                            onValueChange = { raw ->
                                amountText = raw.filter { it.isDigit() }.take(12)
                                validationError = null
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            textStyle = TextStyle(
                                fontSize = 26.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("trx_amount_input"),
                            decorationBox = { inner ->
                                if (amountText.isEmpty()) {
                                    Text(
                                        text = "0",
                                        fontSize = 26.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = ext.muted.copy(alpha = 0.5f)
                                    )
                                }
                                inner()
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = ext.border)
                    Spacer(modifier = Modifier.height(8.dp))

                    // Quick amounts row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            10_000L to "+10rb",
                            25_000L to "+25rb",
                            50_000L to "+50rb",
                            100_000L to "+100rb"
                        ).forEach { (addVal, label) ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ext.card)
                                    .border(1.dp, ext.border, RoundedCornerShape(8.dp))
                                    .clickable {
                                        amountText = (amountNumeric + addVal).toString()
                                        validationError = null
                                    }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(ext.card)
                                .border(1.dp, ext.border, RoundedCornerShape(8.dp))
                                .clickable { amountText = "" }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "↺",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = StatusDangerRed
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Category Picker 4-column grid
                Text(
                    text = "PILIH KATEGORI",
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.muted
                )
                Spacer(modifier = Modifier.height(6.dp))

                val catChunks = SakuKuCatalog.CATEGORIES.chunked(4)
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    catChunks.forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            rowItems.forEach { cat ->
                                val isActive = cat.name == selectedCategory
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isActive) ext.primaryLight else ext.bg)
                                        .border(
                                            1.5.dp,
                                            if (isActive) MaterialTheme.colorScheme.primary else ext.border,
                                            RoundedCornerShape(12.dp)
                                        )
                                        .clickable { selectedCategory = cat.name }
                                        .padding(vertical = 8.dp, horizontal = 4.dp)
                                        .testTag("pick_category_${cat.shortName}"),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(text = cat.emoji, fontSize = 18.sp)
                                    Text(
                                        text = cat.shortName,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        lineHeight = 12.sp
                                    )
                                }
                            }
                            repeat(4 - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Detail Transaksi Box
                Text(
                    text = "DETAIL TRANSAKSI",
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.muted
                )
                Spacer(modifier = Modifier.height(6.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ext.bg)
                        .border(1.dp, ext.border, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Note field
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(text = "📝", fontSize = 16.sp, modifier = Modifier.padding(top = 2.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "CATATAN (${activeCatInfo.name.uppercase()})",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = ext.muted
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                BasicTextField(
                                    value = noteText,
                                    onValueChange = { noteText = it },
                                    singleLine = true,
                                    textStyle = TextStyle(
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    ),
                                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("trx_note_input"),
                                    decorationBox = { inner ->
                                        if (noteText.isEmpty()) {
                                            Text(
                                                text = activeCatInfo.placeholder,
                                                fontSize = 13.sp,
                                                color = ext.muted.copy(alpha = 0.7f),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        inner()
                                    }
                                )
                                if (noteText.isNotEmpty()) {
                                    Text(
                                        text = "✕",
                                        color = ext.muted,
                                        fontSize = 13.sp,
                                        modifier = Modifier
                                            .clickable { noteText = "" }
                                            .padding(4.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(7.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                noteSuggestions.forEach { sug ->
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(ext.card)
                                            .border(1.dp, ext.border, RoundedCornerShape(8.dp))
                                            .clickable {
                                                val cur = noteText.trim()
                                                noteText = when {
                                                    cur.isEmpty() -> sug
                                                    cur.contains(sug, ignoreCase = true) -> cur
                                                    else -> "$cur, ${sug.lowercase()}"
                                                }
                                            }
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = "+ $sug",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = ext.muted
                                        )
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = ext.border)

                    // Location field
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(text = "📍", fontSize = 16.sp, modifier = Modifier.padding(top = 2.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "LOKASI TRANSAKSI",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = ext.muted
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            BasicTextField(
                                value = locationText,
                                onValueChange = { locationText = it },
                                singleLine = true,
                                textStyle = TextStyle(
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                ),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("trx_location_input"),
                                decorationBox = { inner ->
                                    if (locationText.isEmpty()) {
                                        Text(
                                            text = "Contoh: Surabaya, Indomaret...",
                                            fontSize = 13.sp,
                                            color = ext.muted.copy(alpha = 0.7f)
                                        )
                                    }
                                    inner()
                                }
                            )
                            if (recentLocations.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    recentLocations.forEach { loc ->
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(ext.card)
                                                .border(1.dp, ext.border, RoundedCornerShape(8.dp))
                                                .clickable { locationText = loc }
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = loc,
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = ext.muted
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = ext.border)

                    // Date selector row
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showDatePicker = true }
                            .testTag("trx_date_picker_trigger")
                    ) {
                        Text(text = "📅", fontSize = 16.sp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "TANGGAL",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = ext.muted
                            )
                            Text(
                                text = selectedDate,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = "Ubah",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Payment Method 3-column chips
                Text(
                    text = "METODE PEMBAYARAN",
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.muted
                )
                Spacer(modifier = Modifier.height(6.dp))

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    SakuKuCatalog.PAYMENT_METHODS.chunked(3).forEach { rowMethods ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            rowMethods.forEach { method ->
                                val isActive = method.value == selectedMethod
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(if (isActive) ext.primaryLight else ext.bg)
                                        .border(
                                            1.5.dp,
                                            if (isActive) MaterialTheme.colorScheme.primary else ext.border,
                                            RoundedCornerShape(9.dp)
                                        )
                                        .clickable { selectedMethod = method.value }
                                        .padding(vertical = 8.dp, horizontal = 4.dp)
                                        .testTag("pick_method_${method.value}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${method.emoji} ${method.shortLabel}",
                                        fontSize = 11.sp,
                                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.SemiBold,
                                        color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                if (validationError != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = validationError!!,
                        color = StatusDangerRed,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            // Footer actions
            HorizontalDivider(color = ext.border)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("cancel_trx_button"),
                    shape = RoundedCornerShape(11.dp)
                ) {
                    Text(text = "Batal", fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = {
                        if (amountNumeric <= 0L) {
                            validationError = "Harap isi nominal pengeluaran yang valid."
                            return@Button
                        }
                        onSave(
                            editingTransaction?.id,
                            amountNumeric,
                            selectedCategory,
                            noteText,
                            locationText,
                            selectedMethod,
                            selectedDate
                        )
                        onDismiss()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("save_trx_button"),
                    shape = RoundedCornerShape(11.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White
                    )
                ) {
                    Text(text = "Simpan Transaksi", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showDatePicker) {
        val parts = Formatters.parseDateParts(selectedDate)
        val initialMillis = remember(selectedDate) {
            val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
            if (parts != null) {
                cal.set(parts.year, parts.month, parts.day, 12, 0, 0)
            }
            cal.timeInMillis
        }
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    val millis = datePickerState.selectedDateMillis
                    if (millis != null) {
                        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
                        cal.timeInMillis = millis
                        selectedDate = Formatters.formatIsoDate(
                            cal.get(Calendar.YEAR),
                            cal.get(Calendar.MONTH),
                            cal.get(Calendar.DAY_OF_MONTH)
                        )
                    }
                    showDatePicker = false
                }) {
                    Text("Pilih")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Batal")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
