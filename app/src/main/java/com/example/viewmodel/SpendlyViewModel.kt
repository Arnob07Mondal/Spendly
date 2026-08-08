package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.entities.BudgetEntity
import com.example.data.local.entities.TransactionEntity
import com.example.data.repository.ExpenseRepository
import com.example.domain.models.Category
import com.example.domain.models.PaymentMethod
import com.example.domain.models.TransactionType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

data class SpendlyUiState(
    val transactions: List<TransactionEntity> = emptyList(),
    val budgets: List<BudgetEntity> = emptyList(),
    val searchQuery: String = "",
    val filterType: TransactionType? = null,
    val filterCategory: Category? = null,
    val userMessage: String? = null
)

class SpendlyViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val repository = ExpenseRepository(database.transactionDao(), database.budgetDao())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _filterType = MutableStateFlow<TransactionType?>(null)
    val filterType: StateFlow<TransactionType?> = _filterType

    private val _filterCategory = MutableStateFlow<Category?>(null)
    val filterCategory: StateFlow<Category?> = _filterCategory

    private val _userMessage = MutableStateFlow<String?>(null)
    val userMessage: StateFlow<String?> = _userMessage

    init {
        viewModelScope.launch {
            repository.checkAndSeedSampleData()
        }
    }

    @Suppress("UNCHECKED_CAST")
    val uiState: StateFlow<SpendlyUiState> = combine(
        repository.allTransactions,
        repository.allBudgets,
        _searchQuery,
        _filterType,
        _filterCategory,
        _userMessage
    ) { flows ->
        val transactions = flows[0] as List<TransactionEntity>
        val budgets = flows[1] as List<BudgetEntity>
        val query = flows[2] as String
        val type = flows[3] as TransactionType?
        val category = flows[4] as Category?
        val message = flows[5] as String?

        val filtered = transactions.filter { tx ->
            val matchesQuery = query.isBlank() ||
                    tx.title.contains(query, ignoreCase = true) ||
                    (tx.notes?.contains(query, ignoreCase = true) == true) ||
                    tx.category.displayName.contains(query, ignoreCase = true)

            val matchesType = type == null || tx.type == type
            val matchesCategory = category == null || tx.category == category

            matchesQuery && matchesType && matchesCategory
        }

        SpendlyUiState(
            transactions = filtered,
            budgets = budgets,
            searchQuery = query,
            filterType = type,
            filterCategory = category,
            userMessage = message
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SpendlyUiState()
    )

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setFilterType(type: TransactionType?) {
        _filterType.value = type
    }

    fun setFilterCategory(category: Category?) {
        _filterCategory.value = category
    }

    fun clearUserMessage() {
        _userMessage.value = null
    }

    fun addTransaction(
        title: String,
        amount: Double,
        type: TransactionType,
        category: Category,
        paymentMethod: PaymentMethod,
        notes: String?
    ) {
        viewModelScope.launch {
            val entity = TransactionEntity(
                title = title,
                amount = amount,
                type = type,
                category = category,
                date = System.currentTimeMillis(),
                paymentMethod = paymentMethod,
                notes = notes
            )
            repository.insertTransaction(entity)
            _userMessage.value = "Transaction added successfully"
        }
    }

    fun updateTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            repository.updateTransaction(transaction)
            _userMessage.value = "Transaction updated"
        }
    }

    fun deleteTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            repository.deleteTransaction(transaction)
            _userMessage.value = "Transaction deleted"
        }
    }

    fun saveBudget(category: Category, limit: Double) {
        viewModelScope.launch {
            val calendar = Calendar.getInstance()
            val month = calendar.get(Calendar.MONTH) + 1
            val year = calendar.get(Calendar.YEAR)

            val existingBudgets = repository.allBudgets
            val entity = BudgetEntity(
                category = category,
                limit = limit,
                month = month,
                year = year
            )
            repository.insertBudget(entity)
            _userMessage.value = "Budget updated"
        }
    }
}
