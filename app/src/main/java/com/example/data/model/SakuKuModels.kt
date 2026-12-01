package com.example.data.model

import androidx.compose.ui.graphics.Color

data class CategoryInfo(
    val name: String,
    val shortName: String,
    val emoji: String,
    val color: Color,
    val placeholder: String,
    val suggestions: List<String>
)

data class PaymentMethodInfo(
    val value: String,
    val emoji: String,
    val shortLabel: String
)

data class AccentPalette(
    val id: String,
    val label: String,
    val primary: Color,
    val dark: Color,
    val light: Color,
    val todayBgLight: Color,
    val todayTextLight: Color,
    val todayBorderLight: Color,
    val todayBgDark: Color,
    val todayTextDark: Color,
    val todayBorderDark: Color
) {
    companion object {
        val ALL = listOf(
            AccentPalette(
                id = "teal",
                label = "Teal",
                primary = Color(0xFF0F6856),
                dark = Color(0xFF0A4D3F),
                light = Color(0xFFE6F2EF),
                todayBgLight = Color(0xFFEDF7F4),
                todayTextLight = Color(0xFF0F6856),
                todayBorderLight = Color(0xFF9FD0C4),
                todayBgDark = Color(0x1F2DD4BF),
                todayTextDark = Color(0xFF5EEAD4),
                todayBorderDark = Color(0x522DD4BF)
            ),
            AccentPalette(
                id = "blue",
                label = "Biru",
                primary = Color(0xFF1D4ED8),
                dark = Color(0xFF1E3A8A),
                light = Color(0xFFDBEAFE),
                todayBgLight = Color(0xFFEFF6FF),
                todayTextLight = Color(0xFF1D4ED8),
                todayBorderLight = Color(0xFFBFDBFE),
                todayBgDark = Color(0x2460A5FA),
                todayTextDark = Color(0xFF93C5FD),
                todayBorderDark = Color(0x5760A5FA)
            ),
            AccentPalette(
                id = "indigo",
                label = "Indigo",
                primary = Color(0xFF4338CA),
                dark = Color(0xFF312E81),
                light = Color(0xFFE0E7FF),
                todayBgLight = Color(0xFFEEF2FF),
                todayTextLight = Color(0xFF4338CA),
                todayBorderLight = Color(0xFFC7D2FE),
                todayBgDark = Color(0x24818CF8),
                todayTextDark = Color(0xFFA5B4FC),
                todayBorderDark = Color(0x57818CF8)
            ),
            AccentPalette(
                id = "purple",
                label = "Ungu",
                primary = Color(0xFF7E22CE),
                dark = Color(0xFF581C87),
                light = Color(0xFFF3E8FF),
                todayBgLight = Color(0xFFFAF5FF),
                todayTextLight = Color(0xFF7E22CE),
                todayBorderLight = Color(0xFFE9D5FF),
                todayBgDark = Color(0x24C084FC),
                todayTextDark = Color(0xFFD8B4FE),
                todayBorderDark = Color(0x57C084FC)
            ),
            AccentPalette(
                id = "rose",
                label = "Rose",
                primary = Color(0xFFBE123C),
                dark = Color(0xFF881337),
                light = Color(0xFFFFE4E6),
                todayBgLight = Color(0xFFFFF1F2),
                todayTextLight = Color(0xFFBE123C),
                todayBorderLight = Color(0xFFFECDD3),
                todayBgDark = Color(0x24FB7185),
                todayTextDark = Color(0xFFFDA4AF),
                todayBorderDark = Color(0x57FB7185)
            )
        )

        fun findById(id: String): AccentPalette =
            ALL.firstOrNull { it.id == id } ?: ALL.first()
    }
}

enum class ThemeMode(val key: String, val label: String) {
    LIGHT("light", "☀️ Terang"),
    DARK("dark", "🌙 Gelap"),
    AUTO("auto", "📱 Otomatis");

    companion object {
        fun fromKey(key: String): ThemeMode =
            entries.firstOrNull { it.key == key } ?: LIGHT
    }
}

enum class PeriodFilter {
    DAY, MONTH, YEAR
}

enum class HistoryScope {
    MONTH, YEAR
}

enum class MainTab {
    HOME, HISTORY, SUMMARY
}

object SakuKuCatalog {
    val CATEGORIES = listOf(
        CategoryInfo(
            name = "Tagihan & Utilitas",
            shortName = "Tagihan",
            emoji = "⚡",
            color = Color(0xFFF59E0B),
            placeholder = "Contoh: Token listrik, WiFi, air PDAM",
            suggestions = listOf("Token Listrik", "Tagihan WiFi", "Air PDAM", "Pulsa / Paket Data")
        ),
        CategoryInfo(
            name = "Belanja",
            shortName = "Belanja",
            emoji = "🛍️",
            color = Color(0xFFEC4899),
            placeholder = "Contoh: Kebutuhan harian, sabun, pakaian",
            suggestions = listOf("Belanja Bulanan", "Kebutuhan Rumah", "Minimarket", "Belanja Online")
        ),
        CategoryInfo(
            name = "Transportasi",
            shortName = "Transport",
            emoji = "🚗",
            color = Color(0xFF3B82F6),
            placeholder = "Contoh: Bensin motor, ojek online, parkir",
            suggestions = listOf("Isi Bensin", "Ojek Online", "Parkir & Tol", "Transportasi Umum")
        ),
        CategoryInfo(
            name = "Kesehatan",
            shortName = "Kesehatan",
            emoji = "🩺",
            color = Color(0xFF10B981),
            placeholder = "Contoh: Vitamin, obat apotek, periksa dokter",
            suggestions = listOf("Obat & Vitamin", "Periksa Dokter", "Skincare / Perawatan", "Olahraga")
        ),
        CategoryInfo(
            name = "Hiburan",
            shortName = "Hiburan",
            emoji = "🎬",
            color = Color(0xFF8B5CF6),
            placeholder = "Contoh: Nonton bioskop, langganan streaming",
            suggestions = listOf("Nonton Bioskop", "Langganan Streaming", "Nongkrong", "Hobi & Game")
        ),
        CategoryInfo(
            name = "Makanan & Minuman",
            shortName = "Makan & Minum",
            emoji = "🍴",
            color = Color(0xFFF97316),
            placeholder = "Contoh: Makan siang nasi padang, es kopi susu",
            suggestions = listOf("Makan Siang", "Makan Malam", "Sarapan", "Kopi / Minuman", "Jajan / Camilan")
        ),
        CategoryInfo(
            name = "Lainnya",
            shortName = "Lainnya",
            emoji = "📦",
            color = Color(0xFF64748B),
            placeholder = "Contoh: Sedekah, hadiah, keperluan mendadak",
            suggestions = listOf("Sedekah / Donasi", "Hadiah / Kado", "Administrasi", "Keperluan Lain")
        )
    )

    val PAYMENT_METHODS = listOf(
        PaymentMethodInfo("Tunai", "💵", "Tunai"),
        PaymentMethodInfo("QRIS", "📱", "QRIS"),
        PaymentMethodInfo("Transfer Bank", "🏦", "Transfer"),
        PaymentMethodInfo("E-Wallet", "👛", "E-Wallet"),
        PaymentMethodInfo("Kartu Debit", "💳", "Debit"),
        PaymentMethodInfo("Kartu Kredit", "💎", "Kredit")
    )

    fun categoryByName(name: String): CategoryInfo =
        CATEGORIES.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: CATEGORIES.last()

    fun normalizeCategoryName(raw: String?): String {
        if (raw.isNullOrBlank()) return "Lainnya"
        val cleaned = raw.replace(Regex("^[^\\p{L}\\p{N}&]+\\s*"), "").trim().lowercase()
        val matched = CATEGORIES.firstOrNull {
            it.name.lowercase() == cleaned || it.name.lowercase().contains(cleaned)
        }
        return matched?.name ?: "Lainnya"
    }
}
