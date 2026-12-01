package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import androidx.core.content.FileProvider
import com.example.data.local.TransactionEntity
import com.example.data.model.SakuKuCatalog
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream

data class ReportMetrics(
    val periodTitle: String,
    val filterDescription: String,
    val totalExpense: Long,
    val dailyAvg: Long,
    val monthlyAvg: Long,
    val transactionCount: Int,
    val printedAt: String
)

object ReportExportHelper {

    fun generateCsv(transactions: List<TransactionEntity>): String {
        val sb = StringBuilder("\uFEFF")
        sb.appendLine("ID,Tanggal,Kategori,Catatan,Lokasi,Metode Transaksi,Nominal (Rp)")
        transactions.forEach { t ->
            sb.append(t.id).append(',')
            sb.append(t.date).append(',')
            sb.append(csvEscape(t.category)).append(',')
            sb.append(csvEscape(t.note)).append(',')
            sb.append(csvEscape(t.location)).append(',')
            sb.append(csvEscape(t.method)).append(',')
            sb.appendLine(t.amount)
        }
        return sb.toString()
    }

    fun generateImportTemplateCsv(): String {
        return buildString {
            append("\uFEFF")
            appendLine("\"Tanggal\",\"Kategori\",\"Catatan\",\"Lokasi\",\"Metode\",\"Nominal\"")
            appendLine("\"2026-11-05\",\"Makanan & Minuman\",\"Makan Siang\",\"Surabaya\",\"QRIS\",25000")
            appendLine("\"2026-11-06\",\"Transportasi\",\"Isi Bensin\",\"SPBU Pertamina\",\"Tunai\",35000")
            appendLine("\"2026-11-07\",\"Belanja\",\"Belanja Bulanan\",\"Supermarket\",\"Kartu Debit\",150000")
        }
    }

    fun generateExcelXml(transactions: List<TransactionEntity>, sheetTitle: String): String {
        val headers = listOf("ID", "Tanggal", "Kategori", "Catatan", "Lokasi", "Metode Transaksi", "Nominal (Rp)")
        val headerCells = headers.joinToString("") { h ->
            "<Cell><Data ss:Type=\"String\">${xmlEscape(h)}</Data></Cell>"
        }
        val rows = transactions.joinToString("\n") { t ->
            """
            <Row>
              <Cell><Data ss:Type="String">${xmlEscape(t.id.toString())}</Data></Cell>
              <Cell><Data ss:Type="String">${xmlEscape(t.date)}</Data></Cell>
              <Cell><Data ss:Type="String">${xmlEscape(t.category.ifBlank { "Lainnya" })}</Data></Cell>
              <Cell><Data ss:Type="String">${xmlEscape(t.note)}</Data></Cell>
              <Cell><Data ss:Type="String">${xmlEscape(t.location)}</Data></Cell>
              <Cell><Data ss:Type="String">${xmlEscape(t.method.ifBlank { "Tunai" })}</Data></Cell>
              <Cell><Data ss:Type="Number">${t.amount}</Data></Cell>
            </Row>
            """.trimIndent()
        }
        val total = transactions.sumOf { it.amount }
        val safeTitle = xmlEscape(sheetTitle.take(31))

        return """
            <?xml version="1.0"?>
            <?mso-application progid="Excel.Sheet"?>
            <Workbook xmlns="urn:schemas-microsoft-com:office:spreadsheet"
              xmlns:ss="urn:schemas-microsoft-com:office:spreadsheet">
              <Worksheet ss:Name="$safeTitle">
                <Table>
                  <Row>$headerCells</Row>
                  $rows
                  <Row>
                    <Cell><Data ss:Type="String"></Data></Cell>
                    <Cell><Data ss:Type="String"></Data></Cell>
                    <Cell><Data ss:Type="String"></Data></Cell>
                    <Cell><Data ss:Type="String"></Data></Cell>
                    <Cell><Data ss:Type="String"></Data></Cell>
                    <Cell><Data ss:Type="String">Total</Data></Cell>
                    <Cell><Data ss:Type="Number">$total</Data></Cell>
                  </Row>
                </Table>
              </Worksheet>
            </Workbook>
        """.trimIndent()
    }

    fun generateJson(transactions: List<TransactionEntity>): String {
        val arr = JSONArray()
        transactions.forEach { t ->
            arr.put(JSONObject().apply {
                put("id", t.id)
                put("amount", t.amount)
                put("category", t.category)
                put("note", t.note)
                put("location", t.location)
                put("method", t.method)
                put("date", t.date)
            })
        }
        return arr.toString(2)
    }

    fun parseCsvTransactions(rawText: String): List<TransactionEntity> {
        val cleanText = rawText.removePrefix("\uFEFF")
        val rows = mutableListOf<List<String>>()
        val currentLine = mutableListOf<String>()
        val currentField = StringBuilder()
        var inQuotes = false
        var i = 0

        while (i < cleanText.length) {
            val ch = cleanText[i]
            val next = if (i + 1 < cleanText.length) cleanText[i + 1] else '\u0000'
            if (inQuotes) {
                if (ch == '"' && next == '"') {
                    currentField.append('"')
                    i++
                } else if (ch == '"') {
                    inQuotes = false
                } else {
                    currentField.append(ch)
                }
            } else {
                when {
                    ch == '"' -> inQuotes = true
                    ch == ',' -> {
                        currentLine.add(currentField.toString().trim())
                        currentField.clear()
                    }
                    ch == '\r' && next == '\n' -> {
                        currentLine.add(currentField.toString().trim())
                        rows.add(currentLine.toList())
                        currentLine.clear()
                        currentField.clear()
                        i++
                    }
                    ch == '\n' || ch == '\r' -> {
                        currentLine.add(currentField.toString().trim())
                        rows.add(currentLine.toList())
                        currentLine.clear()
                        currentField.clear()
                    }
                    else -> currentField.append(ch)
                }
            }
            i++
        }

        if (currentField.isNotEmpty() || currentLine.isNotEmpty()) {
            currentLine.add(currentField.toString().trim())
            rows.add(currentLine.toList())
        }

        val nonEmpty = rows.filter { row -> row.any { it.isNotEmpty() } }
        if (nonEmpty.isEmpty()) return emptyList()

        val firstLower = nonEmpty.first().map { it.lowercase() }
        val hasHeader = firstLower.any {
            it.contains("tanggal") || it.contains("nominal") || it.contains("kategori") || it.contains("catatan")
        }
        val dataRows = if (hasHeader) nonEmpty.drop(1) else nonEmpty
        val baseTime = System.currentTimeMillis()
        val result = mutableListOf<TransactionEntity>()

        dataRows.forEachIndexed { idx, cols ->
            var dateVal = ""
            var catVal = "Lainnya"
            var noteVal = ""
            var locVal = ""
            var methodVal = "Tunai"
            var amtVal = 0L

            when {
                cols.size >= 7 -> {
                    dateVal = cols[1]
                    catVal = SakuKuCatalog.normalizeCategoryName(cols[2])
                    noteVal = cols[3]
                    locVal = cols[4]
                    methodVal = cols[5].ifBlank { "Tunai" }
                    amtVal = parseAmount(cols[6])
                }
                cols.size == 6 -> {
                    dateVal = cols[0]
                    catVal = SakuKuCatalog.normalizeCategoryName(cols[1])
                    noteVal = cols[2]
                    locVal = cols[3]
                    methodVal = cols[4].ifBlank { "Tunai" }
                    amtVal = parseAmount(cols[5])
                }
                cols.size >= 3 -> {
                    dateVal = cols[0]
                    catVal = SakuKuCatalog.normalizeCategoryName(cols[1])
                    noteVal = cols[2]
                    amtVal = parseAmount(cols.last())
                }
            }

            if (Formatters.parseDateParts(dateVal) != null && amtVal > 0L) {
                result.add(
                    TransactionEntity(
                        id = baseTime + idx,
                        amount = amtVal,
                        category = catVal,
                        note = noteVal,
                        location = locVal,
                        method = methodVal,
                        date = dateVal
                    )
                )
            }
        }
        return result
    }

    fun parseJsonTransactions(rawText: String): List<TransactionEntity> {
        val trimmed = rawText.trim().removePrefix("\uFEFF")
        if (trimmed.isEmpty()) return emptyList()
        val arr = JSONArray(trimmed)
        val baseTime = System.currentTimeMillis()
        val result = mutableListOf<TransactionEntity>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val dateVal = obj.optString("date", "")
            val amountVal = obj.optLong("amount", 0L)
            if (Formatters.parseDateParts(dateVal) != null && amountVal > 0L) {
                result.add(
                    TransactionEntity(
                        id = obj.optLong("id", 0L).let { if (it > 0L) it else baseTime + i },
                        amount = amountVal,
                        category = SakuKuCatalog.normalizeCategoryName(obj.optString("category", "Lainnya")),
                        note = obj.optString("note", ""),
                        location = obj.optString("location", ""),
                        method = obj.optString("method", "Tunai").ifBlank { "Tunai" },
                        date = dateVal
                    )
                )
            }
        }
        return result
    }

    fun buildA4PdfBytes(transactions: List<TransactionEntity>, metrics: ReportMetrics): ByteArray {
        val pageWidth = 595
        val pageHeight = 842
        val marginX = 36f
        val contentWidth = pageWidth - marginX * 2
        val bottomLimit = pageHeight - 52f

        val doc = PdfDocument()
        var pageNum = 1
        var pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create()
        var page = doc.startPage(pageInfo)
        var canvas = page.canvas
        var y = 48f

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(17, 24, 39)
            textSize = 13.5f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val subTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(55, 65, 81)
            textSize = 10f
            typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
            textAlign = Paint.Align.CENTER
        }
        val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(17, 24, 39)
            textSize = 10f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val cellTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(17, 24, 39)
            textSize = 8.5f
            typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
        }
        val cellBoldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(17, 24, 39)
            textSize = 8.5f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(55, 65, 81)
            textSize = 8.5f
            typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
        }
        val borderPaint = Paint().apply {
            color = Color.rgb(75, 85, 99)
            style = Paint.Style.STROKE
            strokeWidth = 0.7f
        }
        val headerBgPaint = Paint().apply {
            color = Color.rgb(243, 244, 246)
            style = Paint.Style.FILL
        }
        val totalBgPaint = Paint().apply {
            color = Color.rgb(249, 250, 251)
            style = Paint.Style.FILL
        }

        fun drawFooter(c: Canvas, pNum: Int) {
            val fPaint = Paint(metaPaint).apply { textSize = 8f }
            c.drawText("SakuKu - Catatan Keuangan", marginX, pageHeight - 28f, fPaint)
            val rightPaint = Paint(fPaint).apply { textAlign = Paint.Align.RIGHT }
            c.drawText("Hal. $pNum", pageWidth - marginX, pageHeight - 28f, rightPaint)
        }

        fun ensureSpace(needed: Float) {
            if (y + needed > bottomLimit) {
                drawFooter(canvas, pageNum)
                doc.finishPage(page)
                pageNum++
                pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create()
                page = doc.startPage(pageInfo)
                canvas = page.canvas
                y = 44f
            }
        }

        fun truncateText(text: String, maxWidth: Float, paint: Paint): String {
            if (paint.measureText(text) <= maxWidth) return text
            var s = text
            while (s.length > 2 && paint.measureText("$s..") > maxWidth) {
                s = s.dropLast(1)
            }
            return "$s.."
        }

        fun drawTableRow(
            values: List<Pair<String, Paint.Align>>,
            widths: List<Float>,
            rowHeight: Float = 19f,
            isHeader: Boolean = false,
            isTotal: Boolean = false
        ) {
            ensureSpace(rowHeight)
            var curX = marginX
            val paintToUse = if (isHeader || isTotal) cellBoldPaint else cellTextPaint
            values.forEachIndexed { idx, (raw, align) ->
                val w = widths[idx]
                if (isHeader) {
                    canvas.drawRect(curX, y, curX + w, y + rowHeight, headerBgPaint)
                } else if (isTotal) {
                    canvas.drawRect(curX, y, curX + w, y + rowHeight, totalBgPaint)
                }
                canvas.drawRect(curX, y, curX + w, y + rowHeight, borderPaint)

                val effectiveAlign = if (isHeader) Paint.Align.CENTER else align
                val drawPaint = Paint(paintToUse).apply { textAlign = effectiveAlign }
                val safeText = truncateText(raw, w - 8f, drawPaint)
                val textY = y + rowHeight - 6f
                val textX = when (effectiveAlign) {
                    Paint.Align.CENTER -> curX + w / 2f
                    Paint.Align.RIGHT -> curX + w - 4f
                    else -> curX + 4f
                }
                canvas.drawText(safeText, textX, textY, drawPaint)
                curX += w
            }
            y += rowHeight
        }

        // Header Kop Dokumen
        canvas.drawText("LAPORAN PENGELUARAN KEUANGAN — SAKUKU", pageWidth / 2f, y, titlePaint)
        y += 15f
        canvas.drawText("Periode: ${metrics.periodTitle}", pageWidth / 2f, y, subTitlePaint)
        y += 8f
        val thickLine = Paint().apply { color = Color.rgb(17, 24, 39); strokeWidth = 1.6f }
        canvas.drawLine(marginX, y, pageWidth - marginX, y, thickLine)
        y += 14f

        canvas.drawText("Filter: ${truncateText(metrics.filterDescription, contentWidth * 0.62f, metaPaint)}", marginX, y, metaPaint)
        val rightMetaPaint = Paint(metaPaint).apply { textAlign = Paint.Align.RIGHT }
        canvas.drawText("Dicetak: ${metrics.printedAt}", pageWidth - marginX, y, rightMetaPaint)
        y += 10f

        // Ringkasan Utama
        val sumWidths = listOf(contentWidth * 0.28f, contentWidth * 0.25f, contentWidth * 0.25f, contentWidth * 0.22f)
        drawTableRow(
            listOf(
                "Total Pengeluaran" to Paint.Align.CENTER,
                "Rata-rata Harian" to Paint.Align.CENTER,
                "Rata-rata Bulanan" to Paint.Align.CENTER,
                "Jumlah Transaksi" to Paint.Align.CENTER
            ),
            sumWidths,
            isHeader = true
        )
        drawTableRow(
            listOf(
                Formatters.formatRupiah(metrics.totalExpense) to Paint.Align.CENTER,
                Formatters.formatRupiah(metrics.dailyAvg) to Paint.Align.CENTER,
                Formatters.formatRupiah(metrics.monthlyAvg) to Paint.Align.CENTER,
                "${metrics.transactionCount} Catatan" to Paint.Align.CENTER
            ),
            sumWidths,
            isTotal = true
        )

        y += 14f
        ensureSpace(44f)
        canvas.drawText("I. RINGKASAN PENGELUARAN PER KATEGORI", marginX, y, sectionPaint)
        y += 6f

        val catWidths = listOf(28f, contentWidth - 28f - 62f - 125f, 62f, 125f)
        drawTableRow(
            listOf(
                "No" to Paint.Align.CENTER,
                "Kategori" to Paint.Align.LEFT,
                "Porsi" to Paint.Align.CENTER,
                "Jumlah (Rp)" to Paint.Align.RIGHT
            ),
            catWidths,
            isHeader = true
        )

        SakuKuCatalog.CATEGORIES.forEachIndexed { idx, cat ->
            val catAmt = transactions.filter { it.category == cat.name }.sumOf { it.amount }
            val pct = if (metrics.totalExpense > 0L) {
                String.format("%.1f%%", (catAmt.toDouble() / metrics.totalExpense) * 100.0)
            } else "0.0%"
            drawTableRow(
                listOf(
                    (idx + 1).toString() to Paint.Align.CENTER,
                    cat.name to Paint.Align.LEFT,
                    pct to Paint.Align.CENTER,
                    Formatters.formatRupiah(catAmt) to Paint.Align.RIGHT
                ),
                catWidths
            )
        }
        drawTableRow(
            listOf(
                "" to Paint.Align.CENTER,
                "Total Keseluruhan" to Paint.Align.LEFT,
                "100%" to Paint.Align.CENTER,
                Formatters.formatRupiah(metrics.totalExpense) to Paint.Align.RIGHT
            ),
            catWidths,
            isTotal = true
        )

        y += 14f
        ensureSpace(44f)
        canvas.drawText("II. RINCIAN DAFTAR TRANSAKSI", marginX, y, sectionPaint)
        y += 6f

        val trxWidths = listOf(24f, 62f, 88f, 130f, 72f, 54f, contentWidth - (24f + 62f + 88f + 130f + 72f + 54f))
        drawTableRow(
            listOf(
                "No" to Paint.Align.CENTER,
                "Tanggal" to Paint.Align.CENTER,
                "Kategori" to Paint.Align.LEFT,
                "Catatan" to Paint.Align.LEFT,
                "Lokasi" to Paint.Align.LEFT,
                "Metode" to Paint.Align.CENTER,
                "Nominal" to Paint.Align.RIGHT
            ),
            trxWidths,
            isHeader = true
        )

        transactions.forEachIndexed { idx, t ->
            drawTableRow(
                listOf(
                    (idx + 1).toString() to Paint.Align.CENTER,
                    t.date to Paint.Align.CENTER,
                    t.category.ifBlank { "Lainnya" } to Paint.Align.LEFT,
                    t.note.ifBlank { "-" } to Paint.Align.LEFT,
                    t.location.ifBlank { "-" } to Paint.Align.LEFT,
                    t.method.ifBlank { "Tunai" } to Paint.Align.CENTER,
                    Formatters.formatRupiah(t.amount) to Paint.Align.RIGHT
                ),
                trxWidths
            )
        }

        drawTableRow(
            listOf(
                "" to Paint.Align.CENTER,
                "" to Paint.Align.CENTER,
                "Total Terfilter" to Paint.Align.LEFT,
                "" to Paint.Align.LEFT,
                "" to Paint.Align.LEFT,
                "" to Paint.Align.CENTER,
                Formatters.formatRupiah(metrics.totalExpense) to Paint.Align.RIGHT
            ),
            trxWidths,
            isTotal = true
        )

        drawFooter(canvas, pageNum)
        doc.finishPage(page)

        return ByteArrayOutputStream().use { out ->
            doc.writeTo(out)
            doc.close()
            out.toByteArray()
        }
    }

    fun shareFileBytes(context: Context, bytes: ByteArray, fileName: String, mimeType: String) {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val outFile = File(dir, fileName)
        outFile.writeBytes(bytes)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, fileName)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Bagikan $fileName"))
    }

    fun printPdfBytes(context: Context, pdfBytes: ByteArray, jobName: String) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val adapter = object : PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes?,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback,
                extras: Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback.onLayoutCancelled()
                    return
                }
                val info = PrintDocumentInfo.Builder("$jobName.pdf")
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(PrintDocumentInfo.PAGE_COUNT_UNKNOWN)
                    .build()
                callback.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback
            ) {
                try {
                    FileOutputStream(destination.fileDescriptor).use { out ->
                        out.write(pdfBytes)
                    }
                    callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback.onWriteFailed(e.message)
                }
            }
        }
        printManager.print(jobName, adapter, PrintAttributes.Builder().build())
    }

    private fun parseAmount(raw: String): Long {
        val cleaned = raw.replace(Regex("[^\\d-]"), "")
        return cleaned.toLongOrNull() ?: 0L
    }

    private fun csvEscape(value: String): String {
        val escaped = value.replace("\"", "\"\"")
        return "\"$escaped\""
    }

    private fun xmlEscape(value: String): String {
        return value
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&apos;")
    }
}
