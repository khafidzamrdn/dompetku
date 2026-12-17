package com.khafidzamrdn.dompetku.ui.settings

import android.content.ContentResolver
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khafidzamrdn.dompetku.data.CsvExporter
import com.khafidzamrdn.dompetku.data.TransactionRepository
import com.khafidzamrdn.dompetku.data.backup.BackupCodec
import com.khafidzamrdn.dompetku.data.settings.SettingsRepository
import com.khafidzamrdn.dompetku.data.settings.ThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class SettingsUiState(
    val isLoading: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val monthlyBudget: Long = 0L,
    val isBusy: Boolean = false,
    val message: String? = null,
)

class SettingsViewModel(
    private val transactionRepository: TransactionRepository,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    private val message = MutableStateFlow<String?>(null)
    private val isBusy = MutableStateFlow(false)

    val uiState: StateFlow<SettingsUiState> = combine(
        settingsRepository.settings,
        message,
        isBusy,
    ) { settings, currentMessage, busy ->
        SettingsUiState(
            isLoading = false,
            themeMode = settings.themeMode,
            monthlyBudget = settings.monthlyBudget,
            isBusy = busy,
            message = currentMessage,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState(),
    )

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            settingsRepository.setThemeMode(mode)
        }
    }

    fun consumeMessage() {
        message.value = null
    }

    fun exportCsv(resolver: ContentResolver, uri: Uri) {
        if (isBusy.value) return
        viewModelScope.launch {
            isBusy.value = true
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val transactions = transactionRepository.getAll()
                    val csv = CsvExporter.export(transactions)
                    val output = resolver.openOutputStream(uri, "wt")
                        ?: error("Tidak dapat membuka file tujuan")
                    output.use { stream ->
                        stream.write(("\uFEFF" + csv).toByteArray(Charsets.UTF_8))
                    }
                    transactions.size
                }
            }
            isBusy.value = false
            message.value = result.fold(
                onSuccess = { count ->
                    if (count == 0) "CSV berhasil diekspor (belum ada transaksi)"
                    else "Berhasil mengekspor $count transaksi ke CSV"
                },
                onFailure = { error ->
                    "Gagal mengekspor CSV: ${error.message ?: "kesalahan tidak diketahui"}"
                },
            )
        }
    }

    fun backup(resolver: ContentResolver, uri: Uri) {
        if (isBusy.value) return
        viewModelScope.launch {
            isBusy.value = true
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val transactions = transactionRepository.getAll()
                    val settings = settingsRepository.settings.first()
                    val content = BackupCodec.encode(transactions, settings.monthlyBudget)
                    val output = resolver.openOutputStream(uri, "wt")
                        ?: error("Tidak dapat membuka file tujuan")
                    output.use { stream ->
                        stream.write(content.toByteArray(Charsets.UTF_8))
                    }
                    transactions.size
                }
            }
            isBusy.value = false
            message.value = result.fold(
                onSuccess = { count -> "Backup berhasil disimpan ($count transaksi)" },
                onFailure = { error ->
                    "Gagal membuat backup: ${error.message ?: "kesalahan tidak diketahui"}"
                },
            )
        }
    }

    fun restore(resolver: ContentResolver, uri: Uri) {
        if (isBusy.value) return
        viewModelScope.launch {
            isBusy.value = true
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val content = resolver.openInputStream(uri)
                        ?.bufferedReader(Charsets.UTF_8)
                        ?.use { it.readText() }
                        ?: error("Tidak dapat membaca file backup")
                    val restoreData = BackupCodec.decode(content).getOrElse { error -> throw error }
                    transactionRepository.replaceAll(restoreData.transactions)
                    settingsRepository.setMonthlyBudget(restoreData.monthlyBudget)
                    restoreData.transactions.size
                }
            }
            isBusy.value = false
            message.value = result.fold(
                onSuccess = { count -> "Restore selesai: $count transaksi dipulihkan" },
                onFailure = { error ->
                    "Gagal restore data: ${error.message ?: "file backup tidak valid"}"
                },
            )
        }
    }
}
