package com.example.ui.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entities.TransactionEntity
import com.example.domain.models.TransactionType
import com.example.ui.components.BarChartGroup
import com.example.ui.components.CanvasBarChart
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassChip
import com.example.ui.theme.AccentPurple
import com.example.ui.theme.ExpenseCoral
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
    transactions: List<TransactionEntity>,
    onAddTransactionClick: () -> Unit,
    onSeeAllClick: () -> Unit,
    onTransactionClick: (TransactionEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTimeframe by remember { mutableStateOf("This Month") }

    // Computations from Room data
    val totalIncome = transactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
    val totalExpense = transactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
    val balance = totalIncome - totalExpense
    val savings = (totalIncome - totalExpense).coerceAtLeast(0.0)

    val recentTransactions = remember(transactions) {
        transactions.take(5)
    }

    // Chart groups based on data
    val chartGroups = remember(transactions, selectedTimeframe) {
        listOf(
            BarChartGroup("W1", (totalIncome * 0.22).coerceAtLeast(2000.0), (totalExpense * 0.20).coerceAtLeast(800.0)),
            BarChartGroup("W2", (totalIncome * 0.28).coerceAtLeast(4000.0), (totalExpense * 0.35).coerceAtLeast(1500.0)),
            BarChartGroup("W3", (totalIncome * 0.20).coerceAtLeast(1500.0), (totalExpense * 0.15).coerceAtLeast(600.0)),
            BarChartGroup("W4", (totalIncome * 0.30).coerceAtLeast(5000.0), (totalExpense * 0.30).coerceAtLeast(2000.0))
        )
    }

    val dateFormat = remember { SimpleDateFormat("MMM dd, h:mm a", Locale.getDefault()) }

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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(PrimaryBlue.copy(alpha = 0.2f))
                                .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "User avatar",
                                tint = PrimaryBlue,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = "Good afternoon, Arnob 👋",
                                color = TextPrimary,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Here's your spending overview for this month.",
                                color = TextSecondary,
                                fontSize = 13.sp
                            )
                        }
                    }

                    IconButton(
                        onClick = {},
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.05f))
                            .border(1.dp, Color.White.copy(alpha = 0.1f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Notifications",
                            tint = TextPrimary
                        )
                    }
                }
            }

            // Horizontally Scrollable Summary Cards
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    item {
                        SummaryCard(
                            title = "Total Balance",
                            amount = balance,
                            trend = "+8.2% vs last month",
                            icon = Icons.Default.AccountBalanceWallet,
                            iconBgColor = PrimaryBlue.copy(alpha = 0.25f),
                            iconColor = PrimaryBlue,
                            trendColor = IncomeGreen
                        )
                    }
                    item {
                        SummaryCard(
                            title = "Total Income",
                            amount = totalIncome,
                            trend = "+12.5%",
                            icon = Icons.Default.ArrowDownward,
                            iconBgColor = IncomeGreen.copy(alpha = 0.25f),
                            iconColor = IncomeGreen,
                            trendColor = IncomeGreen
                        )
                    }
                    item {
                        SummaryCard(
                            title = "Total Expenses",
                            amount = totalExpense,
                            trend = "-4.8%",
                            icon = Icons.Default.ArrowUpward,
                            iconBgColor = ExpenseCoral.copy(alpha = 0.25f),
                            iconColor = ExpenseCoral,
                            trendColor = ExpenseCoral
                        )
                    }
                    item {
                        SummaryCard(
                            title = "Savings",
                            amount = savings,
                            trend = if (totalIncome > 0) "${String.format(Locale.getDefault(), "%.1f", (savings / totalIncome) * 100)}% of Income" else "0% of Income",
                            icon = Icons.Default.Savings,
                            iconBgColor = AccentPurple.copy(alpha = 0.25f),
                            iconColor = AccentPurple,
                            trendColor = AccentPurple
                        )
                    }
                }
            }

            // Spending Overview Card
            item {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("spending_overview_card")
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Spending Overview",
                                color = TextPrimary,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("This Week", "This Month", "3 Months", "This Year").forEach { tf ->
                                    if (tf == "This Week" || tf == "This Month") {
                                        GlassChip(
                                            text = tf,
                                            selected = selectedTimeframe == tf,
                                            onClick = { selectedTimeframe = tf }
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        CanvasBarChart(
                            groups = chartGroups,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Recent Transactions Section Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Transactions",
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    TextButton(
                        onClick = onSeeAllClick,
                        modifier = Modifier.testTag("view_all_transactions")
                    ) {
                        Text(
                            text = "View All",
                            color = PrimaryBlue,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Recent Transactions List
            if (recentTransactions.isEmpty()) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "No transactions yet. Tap '+' to add your first expense!",
                            color = TextSecondary,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            } else {
                items(recentTransactions, key = { it.id }) { tx ->
                    TransactionRowItem(
                        transaction = tx,
                        dateFormat = dateFormat,
                        onClick = { onTransactionClick(tx) }
                    )
                }
            }
        }

        // Floating Action Button
        FloatingActionButton(
            onClick = onAddTransactionClick,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 24.dp, end = 20.dp)
                .testTag("add_transaction_fab"),
            shape = CircleShape,
            containerColor = Color.Transparent,
            contentColor = TextPrimary
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .shadow(elevation = 12.dp, shape = CircleShape, spotColor = PrimaryBlue)
                    .clip(CircleShape)
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(PrimaryBlue, AccentPurple)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Transaction",
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

@Composable
fun SummaryCard(
    title: String,
    amount: Double,
    trend: String,
    icon: ImageVector,
    iconBgColor: Color,
    iconColor: Color,
    trendColor: Color
) {
    val formattedAmount = "₹${String.format(Locale.getDefault(), "%,.0f", amount)}"

    GlassCard(
        modifier = Modifier
            .width(200.dp)
            .height(130.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(iconBgColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = iconColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = title,
                    color = TextSecondary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Column {
                Text(
                    text = formattedAmount,
                    color = TextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.TrendingUp,
                        contentDescription = null,
                        tint = trendColor,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = trend,
                        color = trendColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
fun TransactionRowItem(
    transaction: TransactionEntity,
    dateFormat: SimpleDateFormat,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        cornerRadius = 16.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(transaction.category.color.copy(alpha = 0.20f))
                        .border(1.dp, transaction.category.color.copy(alpha = 0.40f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = transaction.category.icon,
                        contentDescription = transaction.category.displayName,
                        tint = transaction.category.color,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = transaction.title,
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "${transaction.category.displayName} • ${dateFormat.format(Date(transaction.date))}",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }

            val sign = if (transaction.type == TransactionType.INCOME) "+" else "-"
            val amountColor = if (transaction.type == TransactionType.INCOME) IncomeGreen else ExpenseCoral

            Text(
                text = "$sign₹${String.format(Locale.getDefault(), "%,.0f", transaction.amount)}",
                color = amountColor,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
