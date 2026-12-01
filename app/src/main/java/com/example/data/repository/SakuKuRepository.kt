package com.example.data.repository

import com.example.data.local.AppSettings
import com.example.data.local.SettingsDataStore
import com.example.data.local.TransactionDao
import com.example.data.local.TransactionEntity
import com.example.data.model.ThemeMode
import kotlinx.coroutines.flow.Flow

data class ImportResult(
    val insertedCount: Int,
    val skippedDuplicates: Int
)

class SakuKuRepository(
    private val dao: TransactionDao,
    private val settingsStore: SettingsDataStore
) {
    fun observeTransactions(): Flow<List<TransactionEntity>> = dao.observeAllTransactions()

    fun observeSettings(): Flow<AppSettings> = settingsStore.settingsFlow

    suspend fun saveTransaction(
        editingId: Long?,
        amount: Long,
        category: String,
        note: String,
        location: String,
        method: String,
        date: String
    ) {
        val entity = TransactionEntity(
            id = editingId ?: System.currentTimeMillis(),
            amount = amount,
            category = category,
            note = note.trim(),
            location = location.trim(),
            method = method.ifBlank { "Tunai" },
            date = date,
            updatedAtMillis = System.currentTimeMillis()
        )
        dao.upsertTransaction(entity)
    }

    suspend fun deleteTransaction(id: Long) {
        dao.deleteById(id)
    }

    suspend fun importTransactionsDedup(candidates: List<TransactionEntity>): ImportResult {
        val existing = dao.getAllTransactionsOnce()
        val existingKeys = existing.mapTo(HashSet()) { dedupKey(it) }
        val toInsert = ArrayList<TransactionEntity>()
        var skipped = 0
        val baseTime = System.currentTimeMillis()

        candidates.forEachIndexed { idx, item ->
            val key = dedupKey(item)
            if (existingKeys.contains(key)) {
                skipped++
            } else {
                existingKeys.add(key)
                toInsert.add(
                    item.copy(
                        id = if (item.id > 0L) item.id else baseTime + idx,
                        updatedAtMillis = baseTime
                    )
                )
            }
        }

        if (toInsert.isNotEmpty()) {
            dao.upsertTransactions(toInsert)
        }
        return ImportResult(insertedCount = toInsert.size, skippedDuplicates = skipped)
    }

    private fun dedupKey(t: TransactionEntity): String =
        "${t.date}|${t.category}|${t.note.trim()}|${t.amount}"

    suspend fun updateBudgets(monthlyLimit: Long, dailyLimit: Long) {
        settingsStore.updateBudgets(monthlyLimit, dailyLimit)
    }

    suspend fun updateThemeMode(mode: ThemeMode) {
        settingsStore.updateThemeMode(mode)
    }

    suspend fun updateAccentId(accentId: String) {
        settingsStore.updateAccentId(accentId)
    }
}
