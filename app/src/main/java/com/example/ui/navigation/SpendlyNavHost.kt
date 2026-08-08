package com.example.ui.navigation

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.entities.TransactionEntity
import com.example.domain.models.Category
import com.example.domain.models.TransactionType
import com.example.ui.components.AtmosphericBackground
import com.example.ui.components.GlassNavigationBar
import com.example.ui.components.NavDestination
import com.example.ui.screens.addtransaction.AddEditTransactionDialog
import com.example.ui.screens.analytics.AnalyticsScreen
import com.example.ui.screens.budgets.BudgetsScreen
import com.example.ui.screens.dashboard.DashboardScreen
import com.example.ui.screens.transactions.TransactionsScreen
import com.example.viewmodel.SpendlyViewModel

@Composable
fun SpendlyNavHost(
    viewModel: SpendlyViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var currentDestination by remember { mutableStateOf(NavDestination.DASHBOARD) }

    var editingTransaction by remember { mutableStateOf<TransactionEntity?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.userMessage) {
        uiState.userMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearUserMessage()
        }
    }

    AtmosphericBackground {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                GlassNavigationBar(
                    currentRoute = currentDestination.route,
                    onNavigate = { destination ->
                        currentDestination = destination
                    }
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Crossfade(
                    targetState = currentDestination,
                    label = "navigation_crossfade"
                ) { destination ->
                    when (destination) {
                        NavDestination.DASHBOARD -> {
                            DashboardScreen(
                                transactions = uiState.transactions,
                                onAddTransactionClick = {
                                    editingTransaction = null
                                    showAddDialog = true
                                },
                                onSeeAllClick = {
                                    currentDestination = NavDestination.TRANSACTIONS
                                },
                                onTransactionClick = { tx ->
                                    editingTransaction = tx
                                    showAddDialog = true
                                }
                            )
                        }

                        NavDestination.TRANSACTIONS -> {
                            TransactionsScreen(
                                transactions = uiState.transactions,
                                searchQuery = uiState.searchQuery,
                                onSearchQueryChange = { viewModel.setSearchQuery(it) },
                                selectedFilterType = uiState.filterType,
                                onFilterTypeChange = { viewModel.setFilterType(it) },
                                selectedFilterCategory = uiState.filterCategory,
                                onFilterCategoryChange = { viewModel.setFilterCategory(it) },
                                onEditTransaction = { tx ->
                                    editingTransaction = tx
                                    showAddDialog = true
                                },
                                onDeleteTransaction = { tx ->
                                    viewModel.deleteTransaction(tx)
                                }
                            )
                        }

                        NavDestination.ANALYTICS -> {
                            AnalyticsScreen(
                                transactions = uiState.transactions
                            )
                        }

                        NavDestination.BUDGETS -> {
                            BudgetsScreen(
                                budgets = uiState.budgets,
                                transactions = uiState.transactions,
                                onSaveBudget = { category, limit ->
                                    viewModel.saveBudget(category, limit)
                                }
                            )
                        }
                    }
                }
            }
        }

        // Add / Edit Transaction Modal Dialog
        if (showAddDialog) {
            AddEditTransactionDialog(
                initialTransaction = editingTransaction,
                onDismiss = {
                    showAddDialog = false
                    editingTransaction = null
                },
                onSave = { title, amount, type, category, paymentMethod, notes ->
                    if (editingTransaction == null) {
                        viewModel.addTransaction(title, amount, type, category, paymentMethod, notes)
                    } else {
                        viewModel.updateTransaction(
                            editingTransaction!!.copy(
                                title = title,
                                amount = amount,
                                type = type,
                                category = category,
                                paymentMethod = paymentMethod,
                                notes = notes
                            )
                        )
                    }
                    showAddDialog = false
                    editingTransaction = null
                }
            )
        }
    }
}
