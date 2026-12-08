package com.example.buckme.ui.transaction

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.buckme.data.entity.TransactionEntity
import com.example.buckme.ui.theme.CardBackground
import com.example.buckme.ui.theme.LightPurple
import com.example.buckme.ui.theme.TextPrimary
import com.example.buckme.ui.theme.TextSecondary
import com.example.buckme.utils.AmountFormatter
import java.util.Locale

data class CategoryStat(
    val category: String,
    val totalCents: Long,
    val percentage: Float,
    val color: Color
)

object CategoryColorPalette {
    private val expenseColorMap = mapOf(
        "餐饮" to Color(0xFFF04444), // Coral Red
        "交通" to Color(0xFF3B82F6), // Blue
        "购物" to Color(0xFFF59E0B), // Amber/Orange
        "娱乐" to Color(0xFFEC4899), // Pink
        "学习" to Color(0xFF8B5CF6), // Purple
        "生活" to Color(0xFF10B981), // Green
        "医疗" to Color(0xFF14B8A6), // Teal
        "其他" to Color(0xFF6B7280)  // Gray
    )

    private val incomeColorMap = mapOf(
        "工资" to Color(0xFF27AE60), // Emerald Green
        "奖金" to Color(0xFFF1C40F), // Gold / Yellow
        "零花钱" to Color(0xFF2980B9), // Royal Blue
        "兼职" to Color(0xFF8E44AD), // Dark Purple
        "其他" to Color(0xFF16A085)  // Green Teal
    )

    private val fallbackColors = listOf(
        Color(0xFF6A3DF5), Color(0xFFE11D48), Color(0xFF0284C7),
        Color(0xFFD97706), Color(0xFF059669), Color(0xFF7C3AED)
    )

    fun getColorForCategory(category: String, isIncome: Boolean, index: Int = 0): Color {
        val map = if (isIncome) incomeColorMap else expenseColorMap
        return map[category] ?: fallbackColors[index % fallbackColors.size]
    }
}

@Composable
fun CategoryPieChartCard(
    transactions: List<TransactionEntity>,
    isIncome: Boolean,
    modifier: Modifier = Modifier
) {
    val targetType = if (isIncome) "INCOME" else "EXPENSE"
    val filteredTransactions = transactions.filter { it.transactionType == targetType }
    val totalCents = filteredTransactions.sumOf { it.amountInCents }

    val categoryStats = if (totalCents <= 0L) {
        emptyList()
    } else {
        filteredTransactions
            .groupBy { it.category }
            .mapValues { (_, txList) -> txList.sumOf { it.amountInCents } }
            .entries
            .sortedByDescending { it.value }
            .mapIndexed { index, entry ->
                val category = entry.key
                val cents = entry.value
                val pct = (cents.toDouble() / totalCents.toDouble() * 100.0).toFloat()
                val color = CategoryColorPalette.getColorForCategory(category, isIncome, index)
                CategoryStat(
                    category = category,
                    totalCents = cents,
                    percentage = pct,
                    color = color
                )
            }
    }

    val titleText = if (isIncome) "收入类别占比" else "支出类别占比"
    val totalLabel = if (isIncome) "总收入" else "总支出"

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = titleText,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (categoryStats.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(LightPurple.copy(alpha = 0.3f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isIncome) "暂无收入明细，记一笔收入即可生成分类占比图" else "暂无支出明细，记一笔支出即可生成分类占比图",
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Donut / Pie Chart Canvas
                    val animProgress = remember { Animatable(0f) }
                    LaunchedEffect(categoryStats) {
                        animProgress.snapTo(0f)
                        animProgress.animateTo(1f, animationSpec = tween(durationMillis = 800))
                    }

                    Box(
                        modifier = Modifier.size(110.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(100.dp)) {
                            var startAngle = -90f
                            val strokeWidth = 20.dp.toPx()

                            categoryStats.forEach { stat ->
                                val sweepAngle = (stat.percentage / 100f) * 360f * animProgress.value
                                if (sweepAngle > 0f) {
                                    drawArc(
                                        color = stat.color,
                                        startAngle = startAngle,
                                        sweepAngle = sweepAngle,
                                        useCenter = false,
                                        style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                                    )
                                    startAngle += sweepAngle
                                }
                            }
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = totalLabel,
                                fontSize = 10.sp,
                                color = TextSecondary
                            )
                            Text(
                                text = AmountFormatter.formatCentsToCurrency(totalCents),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    // Legend List
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        categoryStats.forEach { stat ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(stat.color)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = stat.category,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = TextPrimary
                                    )
                                }

                                Text(
                                    text = String.format(Locale.getDefault(), "%.1f%%", stat.percentage),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = stat.color
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
