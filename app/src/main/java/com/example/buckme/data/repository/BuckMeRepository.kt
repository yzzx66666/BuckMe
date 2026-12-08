package com.example.buckme.data.repository

import com.example.buckme.data.dao.BuckMeDao
import com.example.buckme.data.entity.AccountSettingsEntity
import com.example.buckme.data.entity.SavingsGoalEntity
import com.example.buckme.data.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class BuckMeRepository(private val dao: BuckMeDao) {

    val allTransactions: Flow<List<TransactionEntity>> = dao.getAllTransactions()
    val totalIncomeInCents: Flow<Long> = dao.getTotalIncomeInCents()
    val totalExpenseInCents: Flow<Long> = dao.getTotalExpenseInCents()

    val accountSettings: Flow<AccountSettingsEntity> = dao.getAccountSettings()
        .map { it ?: AccountSettingsEntity() }

    val savingsGoal: Flow<SavingsGoalEntity> = dao.getSavingsGoal()
        .map { it ?: SavingsGoalEntity() }

    // Calculated balance = Opening Balance + Total Income - Total Expense
    val currentBalanceInCents: Flow<Long> = combine(
        accountSettings,
        totalIncomeInCents,
        totalExpenseInCents
    ) { settings, income, expense ->
        settings.openingBalanceInCents + income - expense
    }

    /**
     * 储蓄已存金额完全由账户余额驱动（单一数据源），不再单独存储。
     * 负数余额视为 0，避免出现负的储蓄进度。
     */
    val savedAmountInCents: Flow<Long> = currentBalanceInCents
        .map { balance -> if (balance < 0L) 0L else balance }

    fun getTransactionsByType(type: String): Flow<List<TransactionEntity>> {
        return if (type == "ALL") {
            dao.getAllTransactions()
        } else {
            dao.getTransactionsByType(type)
        }
    }

    suspend fun addTransaction(transaction: TransactionEntity): Long {
        return dao.insertTransaction(transaction)
    }

    suspend fun deleteTransaction(transaction: TransactionEntity) {
        dao.deleteTransaction(transaction)
    }

    suspend fun deleteTransactionById(id: Long) {
        dao.deleteTransactionById(id)
    }

    suspend fun updateSavingsGoal(goalName: String, targetAmountCents: Long) {
        val current = dao.getSavingsGoalSync() ?: SavingsGoalEntity()
        dao.insertOrUpdateSavingsGoal(
            current.copy(
                goalName = goalName,
                targetAmountInCents = targetAmountCents,
                // 已存金额跟随账户余额，这里同步一份当前余额仅供展示/导出使用
                savedAmountInCents = 0L,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun updateOpeningBalance(newOpeningBalanceCents: Long) {
        val current = dao.getAccountSettingsSync() ?: AccountSettingsEntity()
        dao.insertOrUpdateAccountSettings(
            current.copy(openingBalanceInCents = newOpeningBalanceCents)
        )
    }

    suspend fun updateSplashVideoPreference(enabled: Boolean) {
        val current = dao.getAccountSettingsSync() ?: AccountSettingsEntity()
        dao.insertOrUpdateAccountSettings(
            current.copy(playSplashVideo = enabled)
        )
    }

    suspend fun addCustomCategory(category: String, isIncome: Boolean) {
        val current = dao.getAccountSettingsSync() ?: AccountSettingsEntity()
        val trimmed = category.trim()
        if (trimmed.isEmpty()) return
        if (isIncome) {
            val list = current.customIncomeCategories.split(",").map { it.trim() }.filter { it.isNotEmpty() }
            if (!list.contains(trimmed)) {
                val newList = (list + trimmed).joinToString(",")
                dao.insertOrUpdateAccountSettings(current.copy(customIncomeCategories = newList))
            }
        } else {
            val list = current.customExpenseCategories.split(",").map { it.trim() }.filter { it.isNotEmpty() }
            if (!list.contains(trimmed)) {
                val newList = (list + trimmed).joinToString(",")
                dao.insertOrUpdateAccountSettings(current.copy(customExpenseCategories = newList))
            }
        }
    }
}
