package com.example.buckme.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.buckme.data.database.BuckMeDatabase
import com.example.buckme.data.entity.TransactionEntity
import com.example.buckme.data.repository.BuckMeRepository
import com.example.buckme.utils.MascotStage
import com.example.buckme.utils.MascotUtils
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeScreenUiState(
    val accountName: String = "活期账户",
    val currencyCode: String = "$",
    val balanceInCents: Long = 10000L,
    val openingBalanceInCents: Long = 10000L,
    val goalName: String = "家庭储蓄",
    val targetAmountInCents: Long = 500000L,
    val savedAmountInCents: Long = 0L,
    val remainingAmountInCents: Long = 500000L,
    val surplusAmountInCents: Long = 0L,
    val progressPercentage: Float = 0f,
    val mascotStage: MascotStage = MascotStage.POOR,
    val playSplashVideo: Boolean = true,
    val customIncomeCategories: List<String> = emptyList(),
    val customExpenseCategories: List<String> = emptyList(),
    val isLoading: Boolean = false
)

data class TransactionScreenUiState(
    val selectedFilter: String = "ALL", // "ALL", "INCOME", "EXPENSE"
    val transactions: List<TransactionEntity> = emptyList(),
    val allTransactions: List<TransactionEntity> = emptyList(),
    val totalIncomeInCents: Long = 0L,
    val totalExpenseInCents: Long = 0L,
    val currentBalanceInCents: Long = 10000L,
    val isLoading: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class BuckMeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: BuckMeRepository

    val homeUiState: StateFlow<HomeScreenUiState>
    
    private val _selectedFilter = MutableStateFlow("ALL")
    val transactionUiState: StateFlow<TransactionScreenUiState>

    init {
        val dao = BuckMeDatabase.getDatabase(application).buckMeDao()
        repository = BuckMeRepository(dao)

        homeUiState = combine(
            repository.accountSettings,
            repository.currentBalanceInCents,
            repository.savingsGoal
        ) { settings, balanceCents, goal ->
            // 储蓄已存金额 = 账户余额（上下两块数据共享同一数据源）
            val savedCents = if (balanceCents < 0L) 0L else balanceCents

            val progress = MascotUtils.calculateProgressPercentage(
                savedAmountCents = savedCents,
                targetAmountCents = goal.targetAmountInCents
            )
            val stage = MascotUtils.getMascotStage(
                savedAmountCents = savedCents,
                targetAmountCents = goal.targetAmountInCents
            )
            val remaining = MascotUtils.calculateRemainingCents(
                savedAmountCents = savedCents,
                targetAmountCents = goal.targetAmountInCents
            )
            val surplus = MascotUtils.calculateSurplusCents(
                savedAmountCents = savedCents,
                targetAmountCents = goal.targetAmountInCents
            )

            val customIncome = settings.customIncomeCategories.split(",").map { it.trim() }.filter { it.isNotEmpty() }
            val customExpense = settings.customExpenseCategories.split(",").map { it.trim() }.filter { it.isNotEmpty() }

            HomeScreenUiState(
                accountName = settings.accountName,
                currencyCode = settings.currencyCode,
                balanceInCents = balanceCents,
                openingBalanceInCents = settings.openingBalanceInCents,
                goalName = goal.goalName,
                targetAmountInCents = goal.targetAmountInCents,
                savedAmountInCents = savedCents,
                remainingAmountInCents = remaining,
                surplusAmountInCents = surplus,
                progressPercentage = progress,
                mascotStage = stage,
                playSplashVideo = settings.playSplashVideo,
                customIncomeCategories = customIncome,
                customExpenseCategories = customExpense,
                isLoading = false
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = HomeScreenUiState()
        )

        val filteredTransactionsFlow = _selectedFilter.flatMapLatest { filter ->
            repository.getTransactionsByType(filter)
        }

        transactionUiState = combine(
            _selectedFilter,
            filteredTransactionsFlow,
            repository.allTransactions,
            repository.totalIncomeInCents,
            repository.totalExpenseInCents
        ) { filter, txList, allTx, income, expense ->
            TransactionScreenUiState(
                selectedFilter = filter,
                transactions = txList,
                allTransactions = allTx,
                totalIncomeInCents = income,
                totalExpenseInCents = expense,
                currentBalanceInCents = 0L,
                isLoading = false
            )
        }.combine(repository.currentBalanceInCents) { uiState, balance ->
            uiState.copy(currentBalanceInCents = balance)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = TransactionScreenUiState()
        )
    }

    fun setTransactionFilter(filter: String) {
        _selectedFilter.value = filter
    }

    fun addIncome(
        amountCents: Long,
        category: String,
        description: String,
        timestamp: Long,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val entity = TransactionEntity(
                amountInCents = amountCents,
                transactionType = "INCOME",
                category = category,
                description = description,
                timestamp = timestamp
            )
            repository.addTransaction(entity)
            onSuccess()
        }
    }

    fun addExpense(
        amountCents: Long,
        category: String,
        description: String,
        timestamp: Long,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val entity = TransactionEntity(
                amountInCents = amountCents,
                transactionType = "EXPENSE",
                category = category,
                description = description,
                timestamp = timestamp
            )
            repository.addTransaction(entity)
            onSuccess()
        }
    }

    fun deleteTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            repository.deleteTransaction(transaction)
        }
    }

    fun updateSavingsGoal(
        goalName: String,
        targetAmountCents: Long,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            repository.updateSavingsGoal(
                goalName = goalName,
                targetAmountCents = targetAmountCents
            )
            onSuccess()
        }
    }

    fun updateOpeningBalance(newOpeningBalanceCents: Long, onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.updateOpeningBalance(newOpeningBalanceCents)
            onSuccess()
        }
    }

    fun updateSplashVideoPreference(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateSplashVideoPreference(enabled)
        }
    }

    fun addCustomCategory(category: String, isIncome: Boolean) {
        viewModelScope.launch {
            repository.addCustomCategory(category, isIncome)
        }
    }
}
