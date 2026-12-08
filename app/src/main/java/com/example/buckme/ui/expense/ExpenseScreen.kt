package com.example.buckme.ui.expense

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.buckme.ui.theme.CardBackground
import com.example.buckme.ui.theme.ExpenseRed
import com.example.buckme.ui.theme.LightPurple
import com.example.buckme.ui.theme.PageBackground
import com.example.buckme.ui.theme.PrimaryPurple
import com.example.buckme.ui.theme.TextPrimary
import com.example.buckme.ui.theme.TextSecondary
import com.example.buckme.utils.AmountFormatter

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ExpenseScreen(
    currentBalanceInCents: Long,
    customCategories: List<String> = emptyList(),
    onAddCustomCategory: (String) -> Unit,
    onNavigateBack: () -> Unit,
    onSaveExpense: (amountCents: Long, category: String, note: String, timestamp: Long) -> Unit
) {
    val context = LocalContext.current

    val defaultCategories = remember { listOf("餐饮", "交通", "购物", "娱乐", "学习", "生活", "医疗", "其他") }
    val allCategories = remember(customCategories) { defaultCategories + customCategories }
    var selectedCategory by remember(allCategories) { mutableStateOf(allCategories.firstOrNull() ?: "餐饮") }

    var amountText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }

    var selectedTimestamp by remember { mutableStateOf(System.currentTimeMillis()) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showOverdraftDialog by remember { mutableStateOf(false) }
    var pendingCentsToSave by remember { mutableStateOf(0L) }

    var showAddCategoryDialog by remember { mutableStateOf(false) }
    var newCategoryInput by remember { mutableStateOf("") }

    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = selectedTimestamp)

    fun executeSave(cents: Long) {
        onSaveExpense(cents, selectedCategory, noteText.trim(), selectedTimestamp)
        Toast.makeText(context, "支出记录保存成功！", Toast.LENGTH_SHORT).show()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "记录支出",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "返回",
                            tint = TextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PageBackground)
            )
        },
        containerColor = PageBackground
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Amount Input Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(CardBackground)
                    .padding(20.dp)
            ) {
                Column {
                    Text(
                        text = "支出金额 ($)",
                        fontSize = 13.sp,
                        color = TextSecondary,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { input ->
                            if (input.isEmpty() || input.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
                                amountText = input
                            }
                        },
                        placeholder = { Text("0.00", fontSize = 28.sp, color = TextSecondary.copy(alpha = 0.5f)) },
                        leadingIcon = {
                            Text(
                                text = "-$",
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = ExpenseRed
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ExpenseRed,
                            unfocusedBorderColor = LightPurple
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Category Selector Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(CardBackground)
                    .padding(20.dp)
            ) {
                Column {
                    Text(
                        text = "支出类别分类",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        allCategories.forEach { cat ->
                            val isSelected = cat == selectedCategory
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(if (isSelected) ExpenseRed else LightPurple.copy(alpha = 0.5f))
                                    .clickable { selectedCategory = cat }
                                    .padding(horizontal = 16.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = cat,
                                    fontSize = 14.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) Color.White else TextPrimary
                                )
                            }
                        }

                        // Add Custom Category Button Chip
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(PrimaryPurple.copy(alpha = 0.15f))
                                .clickable { showAddCategoryDialog = true }
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = "+ 自定义标签",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryPurple
                            )
                        }
                    }
                }
            }

            // Date & Note Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(CardBackground)
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    // Date picker trigger
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, LightPurple, RoundedCornerShape(12.dp))
                            .clickable { showDatePicker = true }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = "选择日期",
                            tint = PrimaryPurple
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "交易日期: " + AmountFormatter.formatDate(selectedTimestamp),
                            fontSize = 14.sp,
                            color = TextPrimary,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    // Note input
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        label = { Text("备注说明（选填）") },
                        placeholder = { Text("添加消费细节...") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryPurple,
                            unfocusedBorderColor = LightPurple
                        )
                    )
                }
            }

            // Save Button
            Button(
                onClick = {
                    val cents = AmountFormatter.parseCurrencyToCents(amountText)
                    if (cents == null || cents <= 0L) {
                        Toast.makeText(context, "请输入有效大于0的支出金额", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    if (cents > currentBalanceInCents) {
                        pendingCentsToSave = cents
                        showOverdraftDialog = true
                    } else {
                        executeSave(cents)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ExpenseRed),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = "保存支出",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        if (showAddCategoryDialog) {
            AlertDialog(
                onDismissRequest = { showAddCategoryDialog = false },
                title = { Text("新增自定义支出标签", fontWeight = FontWeight.Bold) },
                text = {
                    Column {
                        Text("请输入新的支出类型名称:", fontSize = 14.sp, color = TextSecondary)
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = newCategoryInput,
                            onValueChange = { newCategoryInput = it },
                            singleLine = true,
                            placeholder = { Text("例如：数码宠物") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PrimaryPurple,
                                unfocusedBorderColor = LightPurple
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            val trimmed = newCategoryInput.trim()
                            if (trimmed.isNotEmpty()) {
                                onAddCustomCategory(trimmed)
                                selectedCategory = trimmed
                                newCategoryInput = ""
                                showAddCategoryDialog = false
                                Toast.makeText(context, "自定义标签添加成功！", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "标签名称不能为空", Toast.LENGTH_SHORT).show()
                            }
                        }
                    ) {
                        Text("添加", color = PrimaryPurple, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddCategoryDialog = false }) {
                        Text("取消")
                    }
                }
            )
        }

        if (showOverdraftDialog) {
            AlertDialog(
                onDismissRequest = { showOverdraftDialog = false },
                title = { Text("余额不足提示", fontWeight = FontWeight.Bold) },
                text = {
                    Text(
                        "本次支出金额 (" +
                                AmountFormatter.formatCentsToCurrency(pendingCentsToSave) +
                                ") 已超过当前账户余额 (" +
                                AmountFormatter.formatCentsToCurrency(currentBalanceInCents) +
                                ")，是否仍要继续保存此笔真实支出？"
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showOverdraftDialog = false
                            executeSave(pendingCentsToSave)
                        }
                    ) {
                        Text("确认保存", color = ExpenseRed, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showOverdraftDialog = false }) {
                        Text("取消")
                    }
                }
            )
        }

        if (showDatePicker) {
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(
                        onClick = {
                            datePickerState.selectedDateMillis?.let {
                                selectedTimestamp = it
                            }
                            showDatePicker = false
                        }
                    ) {
                        Text("确定")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDatePicker = false }) {
                        Text("取消")
                    }
                }
            ) {
                DatePicker(state = datePickerState)
            }
        }
    }
}
