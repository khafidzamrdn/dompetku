package com.khafidzamrdn.dompetku.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.khafidzamrdn.dompetku.AppContainer
import com.khafidzamrdn.dompetku.data.TransactionRepository
import com.khafidzamrdn.dompetku.ui.budget.BudgetViewModel
import com.khafidzamrdn.dompetku.ui.dashboard.DashboardViewModel
import com.khafidzamrdn.dompetku.ui.form.TransactionFormViewModel
import com.khafidzamrdn.dompetku.ui.settings.SettingsViewModel
import com.khafidzamrdn.dompetku.ui.stats.StatsViewModel
import com.khafidzamrdn.dompetku.ui.transactions.TransactionsViewModel

class AppViewModelFactory(private val container: AppContainer) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(DashboardViewModel::class.java) ->
            DashboardViewModel(container.transactionRepository, container.settingsRepository) as T

        modelClass.isAssignableFrom(TransactionsViewModel::class.java) ->
            TransactionsViewModel(container.transactionRepository) as T

        modelClass.isAssignableFrom(StatsViewModel::class.java) ->
            StatsViewModel(container.transactionRepository) as T

        modelClass.isAssignableFrom(BudgetViewModel::class.java) ->
            BudgetViewModel(container.transactionRepository, container.settingsRepository) as T

        modelClass.isAssignableFrom(SettingsViewModel::class.java) ->
            SettingsViewModel(container.transactionRepository, container.settingsRepository) as T

        else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}

class TransactionFormViewModelFactory(
    private val repository: TransactionRepository,
    private val transactionId: Long,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TransactionFormViewModel::class.java)) {
            return TransactionFormViewModel(repository, transactionId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
