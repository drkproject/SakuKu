package com.example

import com.example.data.local.TransactionEntity
import com.example.data.model.SakuKuCatalog
import com.example.util.Formatters
import com.example.util.ReportExportHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SakuKuLogicTest {

    @Test
    fun formatters_formatCompactAndParseDate() {
        assertEquals("-", Formatters.formatCompact(0L))
        assertEquals("25rb", Formatters.formatCompact(25_000L))
        assertEquals("1,5jt", Formatters.formatCompact(1_500_000L))

        val parsed = Formatters.parseDateParts("2026-11-05")
        assertNotNull(parsed)
        assertEquals(2026, parsed?.year)
        assertEquals(10, parsed?.month)
        assertEquals(5, parsed?.day)
    }

    @Test
    fun csvAndJson_roundTripAndNormalization() {
        val sample = listOf(
            TransactionEntity(
                id = 1001L,
                amount = 25000L,
                category = "Makanan & Minuman",
                note = "Makan Siang, Soto",
                location = "Surabaya",
                method = "QRIS",
                date = "2026-11-05"
            ),
            TransactionEntity(
                id = 1002L,
                amount = 35000L,
                category = "Transportasi",
                note = "Isi Bensin",
                location = "SPBU",
                method = "Tunai",
                date = "2026-11-06"
            )
        )

        val csv = ReportExportHelper.generateCsv(sample)
        val parsedFromCsv = ReportExportHelper.parseCsvTransactions(csv)
        assertEquals(2, parsedFromCsv.size)
        assertEquals("Makan Siang, Soto", parsedFromCsv[0].note)
        assertEquals(25000L, parsedFromCsv[0].amount)
        assertEquals("QRIS", parsedFromCsv[0].method)

        val templateCsv = ReportExportHelper.generateImportTemplateCsv()
        val parsedTemplate = ReportExportHelper.parseCsvTransactions(templateCsv)
        assertEquals(3, parsedTemplate.size)

        assertEquals("Makanan & Minuman", SakuKuCatalog.normalizeCategoryName("🍴 Makanan & Minuman"))
        assertTrue(ReportExportHelper.generateExcelXml(sample, "Nov 2026").contains("60000"))
    }
}
