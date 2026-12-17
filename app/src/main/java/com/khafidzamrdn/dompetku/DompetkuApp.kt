package com.khafidzamrdn.dompetku

import android.app.Application
import android.content.Context
import com.khafidzamrdn.dompetku.data.TransactionRepository
import com.khafidzamrdn.dompetku.data.local.AppDatabase
import com.khafidzamrdn.dompetku.data.settings.SettingsRepository

class DompetkuApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    private val database = AppDatabase.getInstance(appContext)

    val transactionRepository = TransactionRepository(database.transactionDao())
    val settingsRepository = SettingsRepository(appContext)
}
