package com.khafidzamrdn.dompetku.ui.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.lifecycle.viewmodel.compose.viewModel
import com.khafidzamrdn.dompetku.AppContainer
import com.khafidzamrdn.dompetku.ui.AppViewModelFactory
import com.khafidzamrdn.dompetku.ui.TransactionFormViewModelFactory
import com.khafidzamrdn.dompetku.ui.budget.BudgetScreen
import com.khafidzamrdn.dompetku.ui.budget.BudgetViewModel
import com.khafidzamrdn.dompetku.ui.dashboard.DashboardScreen
import com.khafidzamrdn.dompetku.ui.dashboard.DashboardViewModel
import com.khafidzamrdn.dompetku.ui.form.TransactionFormScreen
import com.khafidzamrdn.dompetku.ui.form.TransactionFormViewModel
import com.khafidzamrdn.dompetku.ui.settings.SettingsScreen
import com.khafidzamrdn.dompetku.ui.settings.SettingsViewModel
import com.khafidzamrdn.dompetku.ui.stats.StatsScreen
import com.khafidzamrdn.dompetku.ui.stats.StatsViewModel
import com.khafidzamrdn.dompetku.ui.transactions.TransactionsScreen
import com.khafidzamrdn.dompetku.ui.transactions.TransactionsViewModel

sealed class Screen(val route: String) {
    data object Dashboard : Screen("dashboard")
    data object Transactions : Screen("transactions")
    data object Stats : Screen("stats")
    data object Settings : Screen("settings")
    data object Budget : Screen("budget")
    data object TransactionForm : Screen("transaction_form/{transactionId}") {
        const val ARG_ID = "transactionId"
        fun createRoute(transactionId: Long = 0L): String = "transaction_form/$transactionId"
    }
}

private data class BottomNavItem(
    val screen: Screen,
    val label: String,
    val icon: ImageVector,
)

private val bottomNavItems = listOf(
    BottomNavItem(Screen.Dashboard, "Beranda", Icons.Rounded.Home),
    BottomNavItem(Screen.Transactions, "Transaksi", Icons.Rounded.ReceiptLong),
    BottomNavItem(Screen.Stats, "Statistik", Icons.Rounded.BarChart),
    BottomNavItem(Screen.Settings, "Pengaturan", Icons.Rounded.Settings),
)

@Composable
fun DompetkuNavHost(
    container: AppContainer,
    settingsViewModel: SettingsViewModel,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = bottomNavItems.any { it.screen.route == currentRoute }
    val factory = remember(container) { AppViewModelFactory(container) }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(Screen.Dashboard.route) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun openAddTransaction() {
        navController.navigate(Screen.TransactionForm.createRoute())
    }

    fun openEditTransaction(id: Long) {
        navController.navigate(Screen.TransactionForm.createRoute(id))
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp,
                ) {
                    bottomNavItems.forEach { item ->
                        val selected = currentRoute == item.screen.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (!selected) navigateToTab(item.screen.route)
                            },
                            icon = {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.label,
                                )
                            },
                            label = { Text(item.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            ),
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(Screen.Dashboard.route) {
                val viewModel: DashboardViewModel = viewModel(factory = factory)
                DashboardScreen(
                    viewModel = viewModel,
                    onAddTransaction = { openAddTransaction() },
                    onSeeAllTransactions = { navigateToTab(Screen.Transactions.route) },
                    onOpenBudget = { navController.navigate(Screen.Budget.route) },
                    onTransactionClick = { id -> openEditTransaction(id) },
                )
            }

            composable(Screen.Transactions.route) {
                val viewModel: TransactionsViewModel = viewModel(factory = factory)
                TransactionsScreen(
                    viewModel = viewModel,
                    onAddTransaction = { openAddTransaction() },
                    onTransactionClick = { id -> openEditTransaction(id) },
                )
            }

            composable(Screen.Stats.route) {
                val viewModel: StatsViewModel = viewModel(factory = factory)
                StatsScreen(viewModel = viewModel)
            }

            composable(Screen.Settings.route) {
                SettingsScreen(
                    viewModel = settingsViewModel,
                    onOpenBudget = { navController.navigate(Screen.Budget.route) },
                )
            }

            composable(Screen.Budget.route) {
                val viewModel: BudgetViewModel = viewModel(factory = factory)
                BudgetScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                )
            }

            composable(
                route = Screen.TransactionForm.route,
                arguments = listOf(
                    navArgument(Screen.TransactionForm.ARG_ID) {
                        type = NavType.LongType
                    },
                ),
            ) { entry ->
                val transactionId = entry.arguments?.getLong(Screen.TransactionForm.ARG_ID) ?: 0L
                val formFactory = remember(transactionId) {
                    TransactionFormViewModelFactory(container.transactionRepository, transactionId)
                }
                val viewModel: TransactionFormViewModel = viewModel(factory = formFactory)
                TransactionFormScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onFinished = { navController.popBackStack() },
                )
            }
        }
    }
}
