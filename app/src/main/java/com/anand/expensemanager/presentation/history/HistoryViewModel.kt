package com.anand.expensemanager.presentation.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anand.expensemanager.data.local.entities.Expense
import com.anand.expensemanager.data.local.entities.User
import com.anand.expensemanager.data.repo.ExpenseRepository
import kotlinx.coroutines.flow.*

class HistoryViewModel(private val repository: ExpenseRepository) : ViewModel() {
    val expensesWithPayers: StateFlow<Map<Expense, User>> = repository.getAllExpensesWithPayer()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())
}
