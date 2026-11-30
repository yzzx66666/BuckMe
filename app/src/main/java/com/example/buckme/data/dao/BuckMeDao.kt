package com.example.buckme.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.buckme.data.entity.AccountSettingsEntity
import com.example.buckme.data.entity.SavingsGoalEntity
import com.example.buckme.data.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BuckMeDao {

    // Transactions
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC, id DESC")
    fun getAllTransactions(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE transactionType = :type ORDER BY timestamp DESC, id DESC")
    fun getTransactionsByType(type: String): Flow<List<TransactionEntity>>

    @Query("SELECT COALESCE(SUM(amountInCents), 0) FROM transactions WHERE transactionType = 'INCOME'")
    fun getTotalIncomeInCents(): Flow<Long>

    @Query("SELECT COALESCE(SUM(amountInCents), 0) FROM transactions WHERE transactionType = 'EXPENSE'")
    fun getTotalExpenseInCents(): Flow<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity): Long

    @Delete
    suspend fun deleteTransaction(transaction: TransactionEntity)

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteTransactionById(id: Long)

    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getTransactionById(id: Long): TransactionEntity?

    // Savings Goals
    @Query("SELECT * FROM savings_goals WHERE id = 1")
    fun getSavingsGoal(): Flow<SavingsGoalEntity?>

    @Query("SELECT * FROM savings_goals WHERE id = 1")
    suspend fun getSavingsGoalSync(): SavingsGoalEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateSavingsGoal(goal: SavingsGoalEntity)

    // Account Settings
    @Query("SELECT * FROM account_settings WHERE id = 1")
    fun getAccountSettings(): Flow<AccountSettingsEntity?>

    @Query("SELECT * FROM account_settings WHERE id = 1")
    suspend fun getAccountSettingsSync(): AccountSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateAccountSettings(settings: AccountSettingsEntity)
}
