package com.example.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class DateParts(
    val year: Int,
    val month: Int, // 0-indexed (0 = Jan)
    val day: Int
)

object Formatters {
    val MONTHS_ID = listOf(
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    )

    val MONTHS_SHORT = listOf(
        "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
        "Jul", "Agt", "Sep", "Okt", "Nov", "Des"
    )

    private val idLocale = Locale("id", "ID")
    private val isoDateRegex = Regex("^(\\d{4})-(\\d{2})-(\\d{2})")

    fun formatRupiah(amount: Long): String {
        val nf = NumberFormat.getNumberInstance(idLocale)
        return if (amount < 0) {
            "-Rp ${nf.format(kotlin.math.abs(amount))}"
        } else {
            "Rp ${nf.format(amount)}"
        }
    }

    fun formatCompact(amount: Long): String {
        if (amount == 0L) return "-"
        if (amount >= 1_000_000L) {
            val formatted = String.format(Locale.US, "%.1f", amount / 1_000_000.0).replace(".", ",")
            return "${formatted}jt"
        }
        if (amount >= 1_000L) {
            val k = kotlin.math.round(amount / 1_000.0).toLong()
            return "${k}rb"
        }
        return amount.toString()
    }

    fun parseDateParts(dateStr: String?): DateParts? {
        if (dateStr.isNullOrBlank()) return null
        val match = isoDateRegex.find(dateStr.trim()) ?: return null
        val y = match.groupValues[1].toIntOrNull() ?: return null
        val m = (match.groupValues[2].toIntOrNull() ?: return null) - 1
        val d = match.groupValues[3].toIntOrNull() ?: return null
        if (m !in 0..11 || d !in 1..31) return null
        return DateParts(y, m, d)
    }

    fun formatIsoDate(year: Int, monthZeroBased: Int, day: Int): String =
        String.format(Locale.US, "%04d-%02d-%02d", year, monthZeroBased + 1, day)

    fun daysInMonth(year: Int, monthZeroBased: Int): Int {
        val cal = Calendar.getInstance()
        cal.set(Calendar.YEAR, year)
        cal.set(Calendar.MONTH, monthZeroBased)
        cal.set(Calendar.DAY_OF_MONTH, 1)
        return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    fun todayParts(): DateParts {
        val cal = Calendar.getInstance()
        return DateParts(
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH),
            day = cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun isToday(year: Int, monthZeroBased: Int, day: Int): Boolean {
        val t = todayParts()
        return t.year == year && t.month == monthZeroBased && t.day == day
    }

    fun isCurrentMonth(year: Int, monthZeroBased: Int): Boolean {
        val t = todayParts()
        return t.year == year && t.month == monthZeroBased
    }

    fun currentFormattedDateTime(): String {
        val sdf = SimpleDateFormat("dd MMM yyyy HH:mm", idLocale)
        return sdf.format(Date())
    }
}
