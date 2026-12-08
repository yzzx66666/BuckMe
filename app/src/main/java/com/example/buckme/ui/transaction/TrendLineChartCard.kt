package com.example.buckme.ui.transaction

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.buckme.data.entity.TransactionEntity
import com.example.buckme.ui.theme.CardBackground
import com.example.buckme.ui.theme.DarkPurple
import com.example.buckme.ui.theme.ExpenseRed
import com.example.buckme.ui.theme.IncomeGreen
import com.example.buckme.ui.theme.LightPurple
import com.example.buckme.ui.theme.PrimaryPurple
import com.example.buckme.ui.theme.TextPrimary
import com.example.buckme.ui.theme.TextSecondary
import com.example.buckme.utils.AmountFormatter
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

data class ChartPointData(
    val label: String,
    val netCents: Long,
    val transactions: List<TransactionEntity>
)

enum class TimeScale(val title: String) {
    WEEK("周"),
    MONTH("月"),
    YEAR("年")
}

@Composable
fun TrendLineChartCard(
    transactions: List<TransactionEntity>,
    modifier: Modifier = Modifier
) {
    var selectedScaleIndex by remember { mutableIntStateOf(0) }
    val scales = TimeScale.entries.toTypedArray()
    val currentScale = scales[selectedScaleIndex]

    var selectedPointIndex by remember { mutableStateOf<Int?>(null) }

    // Calculate chart points based on scale
    val chartPoints = remember(transactions, currentScale) {
        selectedPointIndex = null
        calculateTrendData(transactions, currentScale)
    }

    val totalNetCents = chartPoints.sumOf { it.netCents }
    val averageNetCents = if (chartPoints.isNotEmpty()) totalNetCents / chartPoints.size else 0L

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
            // Header Title & Scale Selector Tabs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "结余变化趋势",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                // Scale Selector Segmented Control
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(LightPurple.copy(alpha = 0.5f))
                        .padding(3.dp)
                ) {
                    scales.forEachIndexed { index, scale ->
                        val isSelected = index == selectedScaleIndex
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) PrimaryPurple else Color.Transparent)
                                .clickable {
                                    selectedScaleIndex = index
                                    selectedPointIndex = null
                                }
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = scale.title,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else TextPrimary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Summary & Average metrics or Tapped Point Tooltip with Top 3 Transactions
            if (selectedPointIndex != null && selectedPointIndex!! in chartPoints.indices) {
                val pt = chartPoints[selectedPointIndex!!]
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = LightPurple.copy(alpha = 0.3f)),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "最大3笔交易 (${pt.label})",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryPurple
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "净结余: ${AmountFormatter.formatCentsToCurrency(pt.netCents)}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "×",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextSecondary,
                                    modifier = Modifier
                                        .clickable { selectedPointIndex = null }
                                        .padding(4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        val topTxs = pt.transactions.sortedByDescending { abs(it.amountInCents) }.take(3)
                        if (topTxs.isEmpty()) {
                            Text(
                                text = "该时间段无交易记录",
                                fontSize = 12.sp,
                                color = TextSecondary,
                                modifier = Modifier.padding(vertical = 2.dp)
                            )
                        } else {
                            topTxs.forEach { tx ->
                                val isIncome = tx.transactionType == "INCOME"
                                val prefix = if (isIncome) "+" else "-"
                                val color = if (isIncome) IncomeGreen else ExpenseRed
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 3.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${tx.category}${if (tx.description.isNotEmpty()) " (${tx.description})" else ""}",
                                        fontSize = 12.sp,
                                        color = TextPrimary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = prefix + AmountFormatter.formatCentsToCurrency(tx.amountInCents),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = color
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "总结余: " + AmountFormatter.formatCentsToCurrency(totalNetCents),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "平均值: " + AmountFormatter.formatCentsToCurrency(averageNetCents),
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Line Chart Canvas with Tap Detection
            val animProgress = remember { Animatable(0f) }
            LaunchedEffect(chartPoints, currentScale) {
                animProgress.snapTo(0f)
                animProgress.animateTo(1f, animationSpec = tween(durationMillis = 800))
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .pointerInput(chartPoints) {
                        detectTapGestures { offset ->
                            if (chartPoints.isEmpty()) return@detectTapGestures
                            val width = size.width
                            val stepX = if (chartPoints.size > 1) width / (chartPoints.size - 1) else width / 2
                            var closestIndex = 0
                            var minDst = Float.MAX_VALUE
                            chartPoints.forEachIndexed { index, _ ->
                                val ptX = if (chartPoints.size == 1) width / 2 else index * stepX
                                val dst = abs(offset.x - ptX)
                                if (dst < minDst) {
                                    minDst = dst
                                    closestIndex = index
                                }
                            }
                            selectedPointIndex = if (minDst < 40.dp.toPx() || chartPoints.size <= 7) closestIndex else null
                        }
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxWidth().height(160.dp)) {
                    if (chartPoints.isEmpty()) return@Canvas

                    val width = size.width
                    val height = size.height
                    val bottomPadding = 30.dp.toPx()
                    val topPadding = 25.dp.toPx()
                    val usableHeight = height - bottomPadding - topPadding

                    val maxVal = (chartPoints.maxOfOrNull { it.netCents } ?: 0L).coerceAtLeast(100L)
                    val minVal = (chartPoints.minOfOrNull { it.netCents } ?: 0L).coerceAtMost(0L)
                    val valRange = (maxVal - minVal).coerceAtLeast(100L)

                    val stepX = if (chartPoints.size > 1) width / (chartPoints.size - 1) else width / 2

                    // Calculate point offsets
                    val points = chartPoints.mapIndexed { index, data ->
                        val x = if (chartPoints.size == 1) width / 2 else index * stepX
                        val normalizedY = (data.netCents - minVal).toFloat() / valRange.toFloat()
                        val y = height - bottomPadding - (normalizedY * usableHeight * animProgress.value)
                        Offset(x, y)
                    }

                    // 1. Draw Average Dotted Line
                    val avgNormalizedY = (averageNetCents - minVal).toFloat() / valRange.toFloat()
                    val avgY = height - bottomPadding - (avgNormalizedY * usableHeight)
                    val dashPathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)

                    drawLine(
                        color = TextSecondary.copy(alpha = 0.4f),
                        start = Offset(0f, avgY),
                        end = Offset(width, avgY),
                        strokeWidth = 2f,
                        pathEffect = dashPathEffect
                    )

                    // 2. Draw Trend Line
                    if (points.size > 1) {
                        val path = Path().apply {
                            moveTo(points[0].x, points[0].y)
                            for (i in 1 until points.size) {
                                val p1 = points[i - 1]
                                val p2 = points[i]
                                val controlPoint1 = Offset(p1.x + (p2.x - p1.x) / 2f, p1.y)
                                val controlPoint2 = Offset(p1.x + (p2.x - p1.x) / 2f, p2.y)
                                cubicTo(controlPoint1.x, controlPoint1.y, controlPoint2.x, controlPoint2.y, p2.x, p2.y)
                            }
                        }

                        drawPath(
                            path = path,
                            color = PrimaryPurple,
                            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }

                    // 3. Draw Point Nodes
                    points.forEachIndexed { index, pt ->
                        val isSelected = selectedPointIndex == index
                        val radius = if (isSelected) 6.dp.toPx() else 4.dp.toPx()
                        drawCircle(
                            color = if (isSelected) DarkPurple else PrimaryPurple,
                            radius = radius,
                            center = pt
                        )
                        drawCircle(
                            color = CardBackground,
                            radius = radius - 2.dp.toPx(),
                            center = pt
                        )
                    }
                }

                // X-Axis Labels Row below chart
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    chartPoints.forEachIndexed { index, point ->
                        val showLabel = when (currentScale) {
                            TimeScale.MONTH -> index % 4 == 0 || index == chartPoints.size - 1
                            else -> true
                        }
                        if (showLabel) {
                            Text(
                                text = point.label,
                                fontSize = 10.sp,
                                color = TextSecondary,
                                fontWeight = FontWeight.Medium
                            )
                        } else {
                            Spacer(modifier = Modifier.width(1.dp))
                        }
                    }
                }
            }
        }
    }
}

private fun calculateTrendData(
    transactions: List<TransactionEntity>,
    scale: TimeScale
): List<ChartPointData> {
    val cal = Calendar.getInstance()
    val sdfDay = SimpleDateFormat("MM-dd", Locale.getDefault())

    return when (scale) {
        TimeScale.WEEK -> {
            cal.firstDayOfWeek = Calendar.MONDAY
            cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)

            val result = mutableListOf<ChartPointData>()
            for (i in 0..6) {
                val dayStart = cal.timeInMillis
                cal.add(Calendar.DAY_OF_YEAR, 1)
                val dayEnd = cal.timeInMillis

                val label = sdfDay.format(Date(dayStart))
                val dayTxs = transactions.filter { it.timestamp in dayStart until dayEnd }
                val income = dayTxs.filter { it.transactionType == "INCOME" }.sumOf { it.amountInCents }
                val expense = dayTxs.filter { it.transactionType == "EXPENSE" }.sumOf { it.amountInCents }
                val net = income - expense

                result.add(ChartPointData(label, net, dayTxs))
            }
            result
        }

        TimeScale.MONTH -> {
            cal.set(Calendar.DAY_OF_MONTH, 1)
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)

            val maxDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
            val result = mutableListOf<ChartPointData>()

            for (d in 1..maxDays) {
                val dayStart = cal.timeInMillis
                cal.add(Calendar.DAY_OF_YEAR, 1)
                val dayEnd = cal.timeInMillis

                val label = String.format(Locale.getDefault(), "%02d", d)
                val dayTxs = transactions.filter { it.timestamp in dayStart until dayEnd }
                val income = dayTxs.filter { it.transactionType == "INCOME" }.sumOf { it.amountInCents }
                val expense = dayTxs.filter { it.transactionType == "EXPENSE" }.sumOf { it.amountInCents }
                val net = income - expense

                result.add(ChartPointData(label, net, dayTxs))
            }
            result
        }

        TimeScale.YEAR -> {
            cal.set(Calendar.DAY_OF_YEAR, 1)
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)

            val result = mutableListOf<ChartPointData>()
            for (m in 0..11) {
                val monthStart = cal.timeInMillis
                cal.add(Calendar.MONTH, 1)
                val monthEnd = cal.timeInMillis

                val label = "${m + 1}月"
                val monthTxs = transactions.filter { it.timestamp in monthStart until monthEnd }
                val income = monthTxs.filter { it.transactionType == "INCOME" }.sumOf { it.amountInCents }
                val expense = monthTxs.filter { it.transactionType == "EXPENSE" }.sumOf { it.amountInCents }
                val net = income - expense

                result.add(ChartPointData(label, net, monthTxs))
            }
            result
        }
    }
}
