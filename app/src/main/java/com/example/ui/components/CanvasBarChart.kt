package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ExpenseCoral
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.TextSecondary

data class BarChartGroup(
    val label: String,
    val income: Double,
    val expense: Double
)

@Composable
fun CanvasBarChart(
    groups: List<BarChartGroup>,
    modifier: Modifier = Modifier
) {
    val maxVal = groups.maxOfOrNull { maxOf(it.income, it.expense) }?.coerceAtLeast(100.0) ?: 1000.0

    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        // Legend
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Canvas(modifier = Modifier.padding(end = 6.dp).width(10.dp).height(10.dp)) {
                    drawCircle(color = IncomeGreen)
                }
                Text(text = "Income", color = TextSecondary, fontSize = 12.sp)
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Canvas(modifier = Modifier.padding(end = 6.dp).width(10.dp).height(10.dp)) {
                    drawCircle(color = ExpenseCoral)
                }
                Text(text = "Expenses", color = TextSecondary, fontSize = 12.sp)
            }
        }

        // Chart Bars Area
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.Bottom
        ) {
            groups.forEach { group ->
                val incomeRatio = (group.income / maxVal).coerceIn(0.05, 1.0).toFloat()
                val expenseRatio = (group.expense / maxVal).coerceIn(0.05, 1.0).toFloat()

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                    modifier = Modifier.fillMaxHeight()
                ) {
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        // Income Bar
                        Canvas(
                            modifier = Modifier
                                .width(12.dp)
                                .fillMaxHeight(incomeRatio)
                        ) {
                            drawRoundRect(
                                color = IncomeGreen,
                                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                            )
                        }

                        // Expense Bar
                        Canvas(
                            modifier = Modifier
                                .width(12.dp)
                                .fillMaxHeight(expenseRatio)
                        ) {
                            drawRoundRect(
                                color = ExpenseCoral,
                                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = group.label,
                        color = TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}
