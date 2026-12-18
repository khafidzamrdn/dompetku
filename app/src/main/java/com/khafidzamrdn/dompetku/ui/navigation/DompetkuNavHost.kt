package com.khafidzamrdn.dompetku.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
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
                DompetkuBottomBar(
                    currentRoute = currentRoute,
                    onSelect = { item -> navigateToTab(item.screen.route) },
                )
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

@Composable
private fun DompetkuBottomBar(
    currentRoute: String?,
    onSelect: (BottomNavItem) -> Unit,
) {
    Surface(color = MaterialTheme.colorScheme.background) {
        Column(modifier = Modifier.navigationBarsPadding()) {
            HorizontalDivider(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
            ) {
                bottomNavItems.forEach { item ->
                    val selected = currentRoute == item.screen.route
                    val contentColor = if (selected) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .selectable(
                                selected = selected,
                                onClick = { if (!selected) onSelect(item) },
                                role = Role.Tab,
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .width(18.dp)
                                .height(2.dp)
                                .background(
                                    if (selected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                ),
                        )
                        Spacer(Modifier.height(7.dp))
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.label,
                            tint = contentColor,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = contentColor,
                        )
                    }
                }
            }
        }
    }
}
