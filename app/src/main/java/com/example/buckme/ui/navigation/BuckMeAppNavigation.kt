package com.example.buckme.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.buckme.ui.expense.ExpenseScreen
import com.example.buckme.ui.goal.SavingsGoalScreen
import com.example.buckme.ui.home.HomeScreen
import com.example.buckme.ui.income.IncomeScreen
import com.example.buckme.ui.settings.SettingsScreen
import com.example.buckme.ui.splash.SplashVideoScreen
import com.example.buckme.ui.theme.CardBackground
import com.example.buckme.ui.theme.LightPurple
import com.example.buckme.ui.theme.PrimaryPurple
import com.example.buckme.ui.theme.TextSecondary
import com.example.buckme.ui.transaction.TransactionScreen
import com.example.buckme.viewmodel.BuckMeViewModel

private sealed class BottomNavItem(val title: String, val icon: ImageVector) {
    object Home : BottomNavItem("首页", Icons.Default.Home)
    object Transactions : BottomNavItem("交易", Icons.AutoMirrored.Filled.ReceiptLong)
    object Settings : BottomNavItem("设置", Icons.Default.Settings)
}

@Composable
fun BuckMeAppNavigation(viewModel: BuckMeViewModel) {
    val navController = rememberNavController()

    val homeUiState by viewModel.homeUiState.collectAsState()
    val transactionUiState by viewModel.transactionUiState.collectAsState()

    NavHost(
        navController = navController,
        startDestination = "splash"
    ) {
        composable("splash") {
            SplashVideoScreen(
                playSplashVideo = homeUiState.playSplashVideo,
                onSplashFinished = {
                    navController.navigate("main") {
                        popUpTo("splash") { inclusive = true }
                    }
                }
            )
        }

        composable("main") {
            var selectedTab by remember { mutableIntStateOf(0) }
            val navItems = remember {
                listOf(
                    BottomNavItem.Home,
                    BottomNavItem.Transactions,
                    BottomNavItem.Settings
                )
            }

            Scaffold(
                bottomBar = {
                    NavigationBar(
                        containerColor = CardBackground,
                        contentColor = PrimaryPurple
                    ) {
                        navItems.forEachIndexed { index, item ->
                            NavigationBarItem(
                                selected = selectedTab == index,
                                onClick = { selectedTab = index },
                                label = {
                                    Text(
                                        text = item.title,
                                        color = if (selectedTab == index) PrimaryPurple else TextSecondary
                                    )
                                },
                                icon = {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = item.title,
                                        tint = if (selectedTab == index) PrimaryPurple else TextSecondary
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    indicatorColor = LightPurple
                                )
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier.padding(innerPadding)
                ) {
                    when (selectedTab) {
                        0 -> HomeScreen(
                            uiState = homeUiState,
                            onNavigateToExpense = { navController.navigate("expense") },
                            onNavigateToIncome = { navController.navigate("income") },
                            onNavigateToGoal = { navController.navigate("goal") }
                        )

                        1 -> TransactionScreen(
                            uiState = transactionUiState,
                            onFilterSelected = { viewModel.setTransactionFilter(it) },
                            onDeleteTransaction = { viewModel.deleteTransaction(it) },
                            onNavigateBack = { selectedTab = 0 }
                        )

                        2 -> SettingsScreen(
                            uiState = homeUiState,
                            onUpdateOpeningBalance = { cents ->
                                viewModel.updateOpeningBalance(cents) {}
                            },
                            onTogglePlayVideo = { enabled ->
                                viewModel.updateSplashVideoPreference(enabled)
                            },
                            onNavigateToGoal = { navController.navigate("goal") }
                        )
                    }
                }
            }
        }

        composable("income") {
            IncomeScreen(
                customCategories = homeUiState.customIncomeCategories,
                onAddCustomCategory = { cat -> viewModel.addCustomCategory(cat, true) },
                onNavigateBack = { navController.popBackStack() },
                onSaveIncome = { cents, category, note, timestamp ->
                    viewModel.addIncome(cents, category, note, timestamp) {
                        navController.popBackStack()
                    }
                }
            )
        }

        composable("expense") {
            ExpenseScreen(
                currentBalanceInCents = homeUiState.balanceInCents,
                customCategories = homeUiState.customExpenseCategories,
                onAddCustomCategory = { cat -> viewModel.addCustomCategory(cat, false) },
                onNavigateBack = { navController.popBackStack() },
                onSaveExpense = { cents, category, note, timestamp ->
                    viewModel.addExpense(cents, category, note, timestamp) {
                        navController.popBackStack()
                    }
                }
            )
        }

        composable("goal") {
            SavingsGoalScreen(
                uiState = homeUiState,
                onSaveGoal = { name, targetCents ->
                    viewModel.updateSavingsGoal(name, targetCents) {}
                },
                onNavigateToExpense = { navController.navigate("expense") },
                onNavigateToIncome = { navController.navigate("income") },
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
