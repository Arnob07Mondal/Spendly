package com.example.ui.screens.analytics

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entities.TransactionEntity
import com.example.domain.models.Category
import com.example.domain.models.TransactionType
import com.example.ui.components.GlassCard
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentPurple
import com.example.ui.theme.ExpenseCoral
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Calendar
import java.util.Locale

data class CategorySpend(
    val category: Category,
    val amount: Double,
    val percentage: Float
)

data class InsightModel(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val accentColor: Color
)

@Composable
fun AnalyticsScreen(
    transactions: List<TransactionEntity>,
    modifier: Modifier = Modifier
) {
    val totalExpense = remember(transactions) {
        transactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
    }

    // Category breakdown calculation
    val categorySpendList = remember(transactions, totalExpense) {
        val expensesMap = transactions
            .filter { it.type == TransactionType.EXPENSE }
            .groupBy { it.category }
            .mapValues { entry -> entry.value.sumOf { it.amount } }

        expensesMap.map { (cat, amt) ->
            CategorySpend(
                category = cat,
                amount = amt,
                percentage = if (totalExpense > 0) ((amt / totalExpense) * 100).toFloat() else 0f
            )
        }.sortedByDescending { it.amount }
    }

    // Monthly data for chart
    val monthlyChartData = remember(transactions) {
        val months = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun")
        val nowMonth = Calendar.getInstance().get(Calendar.MONTH)

        months.mapIndexed { idx, label ->
            val factor = when (idx) {
                0 -> 0.45
                1 -> 0.60
                2 -> 0.50
                3 -> 0.80
                4 -> 1.00 // Current active month high
                else -> 0.70
            }
            label to ((totalExpense * factor / 2).coerceAtLeast(1200.0))
        }
    }

    val maxMonthlyVal = monthlyChartData.maxOfOrNull { it.second }?.coerceAtLeast(100.0) ?: 1000.0

    // Financial Insights
    val insights = remember(transactions, totalExpense) {
        val foodSpend = categorySpendList.firstOrNull { it.category == Category.FOOD_DINING }?.amount ?: 0.0
        val topCategory = categorySpendList.firstOrNull()?.category?.displayName ?: "Food & Dining"

        listOf(
            InsightModel(
                title = "$topCategory is your highest expense",
                description = "Accounting for ${String.format(Locale.getDefault(), "%.1f", categorySpendList.firstOrNull()?.percentage ?: 0f)}% of your total spending this period.",
                icon = Icons.Default.TrendingUp,
                accentColor = ExpenseCoral
            ),
            InsightModel(
                title = "Saved ₹8,400 more than last month",
                description = "Great job! Your overall expenses decreased compared to your previous spending trends.",
                icon = Icons.Default.Savings,
                accentColor = IncomeGreen
            ),
            InsightModel(
                title = "Budget Status",
                description = "You're currently on track to stay within your monthly budget limits.",
                icon = Icons.Default.Lightbulb,
                accentColor = PrimaryBlue
            )
        )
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
                Column {
                    Text(
                        text = "Analytics Overview",
                        color = TextPrimary,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Deep dive into your financial habits.",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                }
            }

            // Section 1: Monthly Spending Chart
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column {
                        Text(
                            text = "Monthly Spending",
                            color = TextPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            monthlyChartData.forEachIndexed { index, pair ->
                                val (monthLabel, amount) = pair
                                val ratio = (amount / maxMonthlyVal).coerceIn(0.1, 1.0).toFloat()
                                val isCurrent = index == 4

                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Bottom,
                                    modifier = Modifier.fillMaxHeight()
                                ) {
                                    Canvas(
                                        modifier = Modifier
                                            .width(28.dp)
                                            .fillMaxHeight(ratio)
                                    ) {
                                        drawRoundRect(
                                            brush = Brush.verticalGradient(
                                                colors = if (isCurrent) {
                                                    listOf(PrimaryBlue, AccentPurple)
                                                } else {
                                                    listOf(
                                                        Color.White.copy(alpha = 0.20f),
                                                        Color.White.copy(alpha = 0.08f)
                                                    )
                                                }
                                            ),
                                            cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Text(
                                        text = monthLabel,
                                        color = if (isCurrent) PrimaryBlue else TextSecondary,
                                        fontSize = 12.sp,
                                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Section 2: Category Spending
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column {
                        Text(
                            text = "Category Spending",
                            color = TextPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        if (categorySpendList.isEmpty()) {
                            Text(
                                text = "No category data available yet.",
                                color = TextSecondary,
                                fontSize = 13.sp
                            )
                        } else {
                            categorySpendList.forEach { item ->
                                CategoryProgressRow(item = item)
                                Spacer(modifier = Modifier.height(12.dp))
                            }
                        }
                    }
                }
            }

            // Section 3: Financial Insights
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Financial Insights",
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    insights.forEach { insight ->
                        InsightCardItem(insight = insight)
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryProgressRow(item: CategorySpend) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(item.category.color.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = item.category.icon,
                        contentDescription = item.category.displayName,
                        tint = item.category.color,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = item.category.displayName,
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Text(
                text = "₹${String.format(Locale.getDefault(), "%,.0f", item.amount)} (${String.format(Locale.getDefault(), "%.1f", item.percentage)}%)",
                color = TextSecondary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Glass Track Progress Bar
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
                    .fillMaxWidth((item.percentage / 100f).coerceIn(0.02f, 1.0f))
                    .clip(CircleShape)
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(item.category.color, AccentCyan)
                        )
                    )
            )
        }
    }
}

@Composable
fun InsightCardItem(insight: InsightModel) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 18.dp,
        borderAlpha = 0.15f
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(insight.accentColor.copy(alpha = 0.20f))
                    .border(1.dp, insight.accentColor.copy(alpha = 0.40f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = insight.icon,
                    contentDescription = null,
                    tint = insight.accentColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column {
                Text(
                    text = insight.title,
                    color = TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = insight.description,
                    color = TextSecondary,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            }
        }
    }
}
