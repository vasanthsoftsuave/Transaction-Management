package com.example.transactionmanagement.ui.addtransaction

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.transactionmanagement.data.model.Transaction
import com.example.transactionmanagement.data.model.TransactionType
import com.example.transactionmanagement.data.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddTransactionViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository
) : ViewModel() {

    private val _accountId = MutableStateFlow<String?>(null)

    private val _description = MutableStateFlow("")
    val description: StateFlow<String> = _description.asStateFlow()

    private val _amount = MutableStateFlow("")
    val amount: StateFlow<String> = _amount.asStateFlow()

    private val _transactionType = MutableStateFlow(TransactionType.IN)
    val transactionType: StateFlow<TransactionType> = _transactionType.asStateFlow()

    private val _addTransactionState = MutableStateFlow<AddTransactionState>(AddTransactionState.Idle)
    val addTransactionState: StateFlow<AddTransactionState> = _addTransactionState.asStateFlow()

    fun setAccountId(accountId: String) {
        _accountId.value = accountId
    }

    fun updateDescription(value: String) {
        _description.value = value
    }

    fun updateAmount(value: String) {
        _amount.value = value
    }

    fun updateTransactionType(type: TransactionType) {
        _transactionType.value = type
    }

    fun addTransaction() {
        viewModelScope.launch {
            // Check if accountId is set
            val currentAccountId = _accountId.value
            if (currentAccountId == null) {
                _addTransactionState.value = AddTransactionState.Error("Account not selected")
                return@launch
            }

            // Validate inputs
            if (_description.value.isBlank()) {
                _addTransactionState.value = AddTransactionState.Error("Description cannot be empty")
                return@launch
            }

            val amountValue = _amount.value.toDoubleOrNull()
            if (amountValue == null || amountValue <= 0) {
                _addTransactionState.value = AddTransactionState.Error("Please enter a valid amount")
                return@launch
            }

            _addTransactionState.value = AddTransactionState.Loading

            try {
                val transaction = Transaction(
                    accountId = currentAccountId,
                    description = _description.value,
                    amount = amountValue,
                    date = System.currentTimeMillis(),
                    type = _transactionType.value
                )

                transactionRepository.insertTransaction(transaction)
                _addTransactionState.value = AddTransactionState.Success

                // Reset form
                _description.value = ""
                _amount.value = ""
                _transactionType.value = TransactionType.IN
            } catch (e: Exception) {
                _addTransactionState.value = AddTransactionState.Error(e.message ?: "Failed to add transaction")
            }
        }
    }

    fun resetState() {
        _addTransactionState.value = AddTransactionState.Idle
    }
}

sealed class AddTransactionState {
    data object Idle : AddTransactionState()
    data object Loading : AddTransactionState()
    data object Success : AddTransactionState()
    data class Error(val message: String) : AddTransactionState()
}
