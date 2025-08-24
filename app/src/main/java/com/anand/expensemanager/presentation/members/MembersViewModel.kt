package com.anand.expensemanager.presentation.members

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anand.expensemanager.data.local.entities.User
import com.anand.expensemanager.data.repo.ExpenseRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MembersViewModel(private val repository: ExpenseRepository) : ViewModel() {
    val users: StateFlow<List<User>> = repository.getAllUsers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addUser(name: String) {
        if (name.isNotBlank()) {
            viewModelScope.launch {
                repository.addUser(name)
            }
        }
    }
}