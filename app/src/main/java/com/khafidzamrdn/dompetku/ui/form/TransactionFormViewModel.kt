package com.khafidzamrdn.dompetku.ui.form

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khafidzamrdn.dompetku.data.TransactionRepository
import com.khafidzamrdn.dompetku.domain.Money
import com.khafidzamrdn.dompetku.domain.model.Category
import com.khafidzamrdn.dompetku.domain.model.Transaction
import com.khafidzamrdn.dompetku.domain.model.TransactionType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

data class TransactionFormState(
    val isEditing: Boolean = false,
    val isLoading: Boolean = false,
    val type: TransactionType = TransactionType.EXPENSE,
    val amountDigits: String = "",
    val category: Category = Category.FOOD,
    val date: LocalDate = LocalDate.now(),
    val note: String = "",
    val amountError: String? = null,
    val formError: String? = null,
    val isSaving: Boolean = false,
    val isDeleting: Boolean = false,
    val isFinished: Boolean = false,
    val loadFailed: Boolean = false,
)

class TransactionFormViewModel(
    private val repository: TransactionRepository,
    private val transactionId: Long,
) : ViewModel() {

    private val _state = MutableStateFlow(TransactionFormState())
    val state: StateFlow<TransactionFormState> = _state.asStateFlow()

    private var loadedTransaction: Transaction? = null

    init {
        if (transactionId > 0L) {
            loadTransaction()
        }
    }

    private fun loadTransaction() {
        _state.update { it.copy(isLoading = true, isEditing = true) }
        viewModelScope.launch {
            try {
                val transaction = repository.getById(transactionId)
                if (transaction == null) {
                    _state.update { it.copy(isLoading = false, loadFailed = true) }
                } else {
                    loadedTransaction = transaction
                    _state.update {
                        it.copy(
                            isLoading = false,
                            isEditing = true,
                            type = transaction.type,
                            amountDigits = transaction.amount.toString(),
                            category = transaction.category,
                            date = LocalDate.ofEpochDay(transaction.dateEpochDay),
                            note = transaction.note,
                        )
                    }
                }
            } catch (error: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        loadFailed = true,
                        formError = error.message ?: "Gagal memuat transaksi",
                    )
                }
            }
        }
    }

    fun onTypeChange(newType: TransactionType) {
        if (_state.value.type == newType) return
        val categories = Category.forType(newType)
        _state.update { current ->
            val category = if (current.category in categories) current.category else categories.first()
            current.copy(type = newType, category = category, formError = null)
        }
    }

    fun onAmountChange(input: String) {
        val digits = Money.sanitizeDigits(input)
        _state.update { it.copy(amountDigits = digits, amountError = null, formError = null) }
    }

    fun onCategorySelected(category: Category) {
        _state.update { it.copy(category = category, formError = null) }
    }

    fun onDateSelected(date: LocalDate) {
        _state.update { it.copy(date = date, formError = null) }
    }

    fun onNoteChange(note: String) {
        _state.update { it.copy(note = note.take(200), formError = null) }
    }

    fun save() {
        val current = _state.value
        if (current.isSaving || current.isDeleting) return

        val amount = Money.parseDigits(current.amountDigits)
        if (amount == null) {
            _state.update { it.copy(amountError = "Nominal harus lebih dari Rp 0") }
            return
        }
        if (current.category !in Category.forType(current.type)) {
            _state.update { it.copy(formError = "Kategori tidak sesuai dengan jenis transaksi") }
            return
        }

        _state.update { it.copy(isSaving = true, amountError = null, formError = null) }
        viewModelScope.launch {
            try {
                val existing = loadedTransaction
                if (existing != null) {
                    repository.update(
                        existing.copy(
                            type = current.type,
                            category = current.category,
                            amount = amount,
                            note = current.note.trim(),
                            dateEpochDay = current.date.toEpochDay(),
                        ),
                    )
                } else {
                    repository.add(
                        Transaction(
                            type = current.type,
                            category = current.category,
                            amount = amount,
                            note = current.note.trim(),
                            dateEpochDay = current.date.toEpochDay(),
                            createdAt = System.currentTimeMillis(),
                        ),
                    )
                }
                _state.update { it.copy(isSaving = false, isFinished = true) }
            } catch (error: Exception) {
                _state.update {
                    it.copy(
                        isSaving = false,
                        formError = error.message ?: "Gagal menyimpan transaksi",
                    )
                }
            }
        }
    }

    fun delete() {
        val existing = loadedTransaction ?: return
        val current = _state.value
        if (current.isSaving || current.isDeleting) return

        _state.update { it.copy(isDeleting = true, formError = null) }
        viewModelScope.launch {
            try {
                repository.delete(existing.id)
                _state.update { it.copy(isDeleting = false, isFinished = true) }
            } catch (error: Exception) {
                _state.update {
                    it.copy(
                        isDeleting = false,
                        formError = error.message ?: "Gagal menghapus transaksi",
                    )
                }
            }
        }
    }
}
