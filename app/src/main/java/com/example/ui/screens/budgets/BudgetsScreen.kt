package com.example.ui.screens.budgets

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.local.entities.BudgetEntity
import com.example.data.local.entities.TransactionEntity
import com.example.domain.models.Category
import com.example.domain.models.TransactionType
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassChip
import com.example.ui.components.GlassCircularProgress
import com.example.ui.components.GlassGradientButton
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.DarkBgSecondary
import com.example.ui.theme.ExpenseCoral
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningYellow
import java.util.Locale

@Composable
fun BudgetsScreen(
    budgets: List<BudgetEntity>,
    transactions: List<TransactionEntity>,
    onSaveBudget: (Category, Double) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddBudgetDialog by remember { mutableStateOf(false) }

    // Calculate total monthly budget limit
    val totalBudgetLimit = remember(budgets) {
        val total = budgets.sumOf { it.limit }
        if (total > 0) total else 50000.0
    }

    // Calculate total expenses for current month
    val totalSpent = remember(transactions) {
        transactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Header
            item {
                Text(
                    text = "Budget Overview",
                    color = TextPrimary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Main Budget Circular Card
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 28.dp
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Total Monthly Budget",
                            color = TextSecondary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "₹${String.format(Locale.getDefault(), "%,.0f", totalBudgetLimit)}",
                            color = PrimaryBlue,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        GlassCircularProgress(
                            spent = totalSpent,
                            budget = totalBudgetLimit
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "₹0", color = TextSecondary, fontSize = 12.sp)
                            Text(
                                text = "₹${String.format(Locale.getDefault(), "%,.0f", totalBudgetLimit)}",
                                color = TextSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            // Category Budgets Header
            item {
                Text(
                    text = "Category Budgets",
                    color = TextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Category Budgets List
            if (budgets.isEmpty()) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "No category budgets configured yet. Tap below to create one!",
                            color = TextSecondary,
                            fontSize = 14.sp
                        )
                    }
                }
            } else {
                items(budgets, key = { it.id }) { budget ->
                    val spentForCategory = remember(transactions, budget.category) {
                        transactions
                            .filter { it.type == TransactionType.EXPENSE && it.category == budget.category }
                            .sumOf { it.amount }
                    }

                    CategoryBudgetRowItem(
                        budget = budget,
                        spent = spentForCategory
                    )
                }
            }

            // Create Budget Button
            item {
                Spacer(modifier = Modifier.height(8.dp))
                GlassGradientButton(
                    text = "Create / Update Budget",
                    icon = Icons.Default.Add,
                    onClick = { showAddBudgetDialog = true },
                    modifier = Modifier.testTag("create_budget_btn")
                )
            }
        }

        // Add / Edit Budget Dialog
        if (showAddBudgetDialog) {
            AddBudgetDialog(
                onDismiss = { showAddBudgetDialog = false },
                onSave = { cat, limit ->
                    onSaveBudget(cat, limit)
                    showAddBudgetDialog = false
                }
            )
        }
    }
}

@Composable
fun CategoryBudgetRowItem(
    budget: BudgetEntity,
    spent: Double
) {
    val ratio = if (budget.limit > 0) (spent / budget.limit).coerceIn(0.0, 1.0) else 0.0
    val percentage = (ratio * 100).toInt()

    val progressColor = when {
        percentage >= 90 -> ExpenseCoral
        percentage >= 75 -> WarningYellow
        else -> IncomeGreen
    }

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 18.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(budget.category.color.copy(alpha = 0.20f))
                            .border(1.dp, budget.category.color.copy(alpha = 0.40f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = budget.category.icon,
                            contentDescription = budget.category.displayName,
                            tint = budget.category.color,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = budget.category.displayName,
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "₹${String.format(Locale.getDefault(), "%,.0f", spent)} / ₹${String.format(Locale.getDefault(), "%,.0f", budget.limit)}",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }

                Text(
                    text = "$percentage%",
                    color = progressColor,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Glass track progress bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.08f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(ratio.toFloat().coerceAtLeast(0.02f))
                        .clip(CircleShape)
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(progressColor, AccentCyan)
                            )
                        )
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddBudgetDialog(
    onDismiss: () -> Unit,
    onSave: (Category, Double) -> Unit
) {
    var selectedCategory by remember { mutableStateOf(Category.FOOD_DINING) }
    var limitText by remember { mutableStateOf("15000") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val dialogShape = RoundedCornerShape(24.dp)

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(dialogShape)
                .border(1.dp, Color.White.copy(alpha = 0.15f), dialogShape),
            shape = dialogShape,
            colors = CardDefaults.cardColors(containerColor = DarkBgSecondary)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Set Category Budget", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = TextSecondary)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text("Category", color = TextSecondary, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(6.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Category.values().forEach { cat ->
                        GlassChip(
                            text = cat.displayName,
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = limitText,
                    onValueChange = {
                        limitText = it
                        errorMsg = null
                    },
                    label = { Text("Monthly Limit (₹)", color = TextSecondary) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("budget_limit_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = PrimaryBlue,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.15f)
                    )
                )

                if (errorMsg != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(errorMsg!!, color = ExpenseCoral, fontSize = 12.sp)
                }

                Spacer(modifier = Modifier.height(20.dp))

                GlassGradientButton(
                    text = "Save Budget",
                    onClick = {
                        val limit = limitText.toDoubleOrNull()
                        if (limit == null || limit <= 0) {
                            errorMsg = "Please enter a valid amount > 0"
                        } else {
                            onSave(selectedCategory, limit)
                        }
                    },
                    modifier = Modifier.testTag("save_budget_confirm")
                )
            }
        }
    }
}
