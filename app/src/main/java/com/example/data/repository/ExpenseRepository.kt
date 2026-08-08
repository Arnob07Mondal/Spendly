package com.example.data.repository

import com.example.data.local.dao.BudgetDao
import com.example.data.local.dao.TransactionDao
import com.example.data.local.entities.BudgetEntity
import com.example.data.local.entities.TransactionEntity
import com.example.domain.models.Category
import com.example.domain.models.PaymentMethod
import com.example.domain.models.TransactionType
import kotlinx.coroutines.flow.Flow
import java.util.Calendar

class ExpenseRepository(
    private val transactionDao: TransactionDao,
    private val budgetDao: BudgetDao
) {
    val allTransactions: Flow<List<TransactionEntity>> = transactionDao.getAllTransactions()
    val allBudgets: Flow<List<BudgetEntity>> = budgetDao.getAllBudgets()

    suspend fun insertTransaction(transaction: TransactionEntity): Long {
        return transactionDao.insertTransaction(transaction)
    }

    suspend fun updateTransaction(transaction: TransactionEntity) {
        transactionDao.updateTransaction(transaction)
    }

    suspend fun deleteTransaction(transaction: TransactionEntity) {
        transactionDao.deleteTransaction(transaction)
    }

    suspend fun deleteTransactionById(id: Long) {
        transactionDao.deleteTransactionById(id)
    }

    suspend fun insertBudget(budget: BudgetEntity): Long {
        return budgetDao.insertBudget(budget)
    }

    suspend fun updateBudget(budget: BudgetEntity) {
        budgetDao.updateBudget(budget)
    }

    suspend fun deleteBudget(budget: BudgetEntity) {
        budgetDao.deleteBudget(budget)
    }

    suspend fun checkAndSeedSampleData() {
        if (transactionDao.getCount() == 0) {
            val now = System.currentTimeMillis()
            val dayMs = 24 * 60 * 60 * 1000L

            val sampleTransactions = listOf(
                TransactionEntity(
                    title = "Starbucks",
                    amount = 420.0,
                    type = TransactionType.EXPENSE,
                    category = Category.FOOD_DINING,
                    date = now - (2 * 60 * 60 * 1000L), // Today, 2 hrs ago
                    paymentMethod = PaymentMethod.UPI,
                    notes = "Morning coffee & bagel"
                ),
                TransactionEntity(
                    title = "Uber Ride",
                    amount = 285.0,
                    type = TransactionType.EXPENSE,
                    category = Category.TRANSPORTATION,
                    date = now - dayMs + (4 * 60 * 60 * 1000L), // Yesterday
                    paymentMethod = PaymentMethod.CREDIT_CARD,
                    notes = "Ride to office"
                ),
                TransactionEntity(
                    title = "Amazon Shopping",
                    amount = 2499.0,
                    type = TransactionType.EXPENSE,
                    category = Category.SHOPPING,
                    date = now - (2 * dayMs),
                    paymentMethod = PaymentMethod.CREDIT_CARD,
                    notes = "Headphones & accessories"
                ),
                TransactionEntity(
                    title = "Spotify Premium",
                    amount = 119.0,
                    type = TransactionType.EXPENSE,
                    category = Category.ENTERTAINMENT,
                    date = now - (3 * dayMs),
                    paymentMethod = PaymentMethod.UPI,
                    notes = "Monthly music subscription"
                ),
                TransactionEntity(
                    title = "Freelance Project Payment",
                    amount = 15000.0,
                    type = TransactionType.INCOME,
                    category = Category.OTHER,
                    date = now - (4 * dayMs),
                    paymentMethod = PaymentMethod.BANK_TRANSFER,
                    notes = "UI Design Consultation"
                ),
                TransactionEntity(
                    title = "Whole Foods Grocery",
                    amount = 4250.0,
                    type = TransactionType.EXPENSE,
                    category = Category.FOOD_DINING,
                    date = now - (5 * dayMs),
                    paymentMethod = PaymentMethod.DEBIT_CARD,
                    notes = "Weekly grocery stock"
                ),
                TransactionEntity(
                    title = "Tech Corp Salary",
                    amount = 105000.0,
                    type = TransactionType.INCOME,
                    category = Category.OTHER,
                    date = now - (10 * dayMs),
                    paymentMethod = PaymentMethod.BANK_TRANSFER,
                    notes = "Monthly salary credit"
                ),
                TransactionEntity(
                    title = "Electricity & Utility Bill",
                    amount = 3200.0,
                    type = TransactionType.EXPENSE,
                    category = Category.BILLS,
                    date = now - (12 * dayMs),
                    paymentMethod = PaymentMethod.UPI,
                    notes = "Power bill"
                ),
                TransactionEntity(
                    title = "Cinema & Snacks",
                    amount = 1850.0,
                    type = TransactionType.EXPENSE,
                    category = Category.ENTERTAINMENT,
                    date = now - (14 * dayMs),
                    paymentMethod = PaymentMethod.CASH,
                    notes = "Weekend movie outing"
                )
            )

            transactionDao.insertTransactions(sampleTransactions)
        }

        if (budgetDao.getCount() == 0) {
            val calendar = Calendar.getInstance()
            val month = calendar.get(Calendar.MONTH) + 1
            val year = calendar.get(Calendar.YEAR)

            val sampleBudgets = listOf(
                BudgetEntity(category = Category.FOOD_DINING, limit = 15000.0, month = month, year = year),
                BudgetEntity(category = Category.SHOPPING, limit = 10000.0, month = month, year = year),
                BudgetEntity(category = Category.TRANSPORTATION, limit = 5000.0, month = month, year = year),
                BudgetEntity(category = Category.ENTERTAINMENT, limit = 8000.0, month = month, year = year),
                BudgetEntity(category = Category.BILLS, limit = 12000.0, month = month, year = year)
            )

            budgetDao.insertBudgets(sampleBudgets)
        }
    }
}
