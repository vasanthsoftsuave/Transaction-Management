package com.example.transactionmanagement.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.transactionmanagement.data.model.DashboardData
import com.example.transactionmanagement.data.model.Transaction
import com.example.transactionmanagement.data.model.TransactionType
import com.example.transactionmanagement.data.repository.DashboardRepository
import com.example.transactionmanagement.data.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val dashboardRepository: DashboardRepository,
    private val transactionRepository: TransactionRepository
) : ViewModel() {

    private val _dashboardData = MutableStateFlow<DashboardData?>(null)
    val dashboardData: StateFlow<DashboardData?> = _dashboardData.asStateFlow()

    private val _currentAccountId = MutableStateFlow<String?>(null)
    val currentAccountId: StateFlow<String?> = _currentAccountId.asStateFlow()

    private val _dashboardState = MutableStateFlow<DashboardState>(DashboardState.Loading)
    val dashboardState: StateFlow<DashboardState> = _dashboardState.asStateFlow()

    // Transactions for the current account only
    val transactions: StateFlow<List<Transaction>> = _currentAccountId
        .flatMapLatest { accountId ->
            if (accountId != null) {
                transactionRepository.getTransactionsByAccountId(accountId)
            } else {
                kotlinx.coroutines.flow.flowOf(emptyList())
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Get current account data
    val currentAccount: StateFlow<com.example.transactionmanagement.data.model.Account?> = combine(
        _dashboardData,
        _currentAccountId
    ) { data, accountId ->
        data?.accounts?.find { it.id == accountId }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    // Calculated balance that updates in real-time based on transactions
    val currentBalance: StateFlow<Double> = combine(
        currentAccount,
        transactions
    ) { account, transactionList ->
        val initialBalance = account?.balance?.totalBalance ?: 0.0

        // Calculate balance: initial balance + IN transactions - OUT transactions
        val transactionBalance = transactionList.fold(0.0) { acc, transaction ->
            when (transaction.type) {
                TransactionType.IN -> acc + transaction.amount
                TransactionType.OUT -> acc - transaction.amount
            }
        }

        initialBalance + transactionBalance
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0.0
    )

    init {
        loadDashboardData()
    }

    private fun loadDashboardData() {
        viewModelScope.launch {
            _dashboardState.value = DashboardState.Loading
            dashboardRepository.getDashboardData()
                .onSuccess { data ->
                    _dashboardData.value = data
                    _dashboardState.value = DashboardState.Success(data)

                    // Process API transactions and insert into database
                    processApiTransactions(data.accounts)

                    if (data.accounts.isNotEmpty()) {
                        // Set first account (Primary) as default
                        switchAccount(data.accounts[0].id)
                    }
                }
                .onFailure { error ->
                    _dashboardState.value = DashboardState.Error(error.message ?: "Unknown error")
                }
        }
    }

    private suspend fun processApiTransactions(accounts: List<com.example.transactionmanagement.data.model.Account>) {
        accounts.forEach { account ->
            account.transactions?.let { apiTransactions ->
                if (apiTransactions.isNotEmpty()) {
                    // Convert API transactions to Room entities
                    val roomTransactions = apiTransactions.map { apiTransaction ->
                        com.example.transactionmanagement.data.model.TransactionMapper.apiTransactionToEntity(
                            apiTransaction,
                            account.id
                        )
                    }
                    // Clear existing transactions for this account and insert new ones
                    transactionRepository.deleteTransactionsByAccountId(account.id)
                    transactionRepository.insertTransactions(roomTransactions)
                }
            }
        }
    }

    fun switchAccount(accountId: String) {
        _currentAccountId.value = accountId
    }
}

sealed class DashboardState {
    data object Loading : DashboardState()
    data class Success(val data: DashboardData) : DashboardState()
    data class Error(val message: String) : DashboardState()
}
