package com.anand.expensemanager.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anand.expensemanager.data.local.entities.Balance
import com.anand.expensemanager.data.local.entities.Expense
import com.anand.expensemanager.data.local.entities.User
import com.anand.expensemanager.data.repo.ExpenseRepository
//import com.google.firebase.firestore.auth.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn // Import launchIn
import kotlinx.coroutines.flow.onEach // Import onEach
import kotlinx.coroutines.launch

data class HomeUiState(
    val users: List<User> = emptyList(),
    val balances: List<Balance> = emptyList(),
    val totalOwedToYou: Double = 0.0,
    val totalYouOwe: Double = 0.0,
    val isLoading: Boolean = true
)

class HomeViewModel(private val repository: ExpenseRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        // Assuming current user is always ID 1 for this prototype
        val currentUserId = 1L

        combine(
            repository.getAllUsers(),
            repository.getBalances(currentUserId)
        ) { users, balances -> // Explicitly type the lambda parameters if needed
            val totalOwedToYou = balances.filter { it.amount > 0 }.sumOf { it.amount }
            val totalYouOwe = balances.filter { it.amount < 0 }.sumOf { -it.amount }

            HomeUiState(
                users = users,
                balances = balances,
                totalOwedToYou = totalOwedToYou,
                totalYouOwe = totalYouOwe,
                isLoading = false
            )
        }.onEach { homeUiState -> // Rename 'it' to 'homeUiState' for clarity
            _uiState.value = homeUiState
        }
            .launchIn(viewModelScope)
    }

    fun addExpense(description: String, amount: Double, payerId: Long) {
        if (description.isBlank() || amount <= 0) return
        viewModelScope.launch {
            repository.addExpense(
                Expense(
                    description = description,
                    amount = amount,
                    payerId = payerId
                )
            )
        }
    }
}