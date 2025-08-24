package com.anand.expensemanager.data.repo

import com.anand.expensemanager.data.local.ExpenseDao
import com.anand.expensemanager.data.local.entities.Balance
import com.anand.expensemanager.data.local.entities.Expense
import com.anand.expensemanager.data.local.entities.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine


class ExpenseRepository(private val dao: ExpenseDao) {

    fun getAllUsers(): Flow<List<User>> = dao.getAllUsers()
    fun getAllExpensesWithPayer(): Flow<Map<Expense, User>> {
        return dao.getAllExpenses().combine(dao.getAllUsers()) { expenses, users ->
            val userMap = users.associateBy { it.id }
            expenses.mapNotNull { expense ->
                userMap[expense.payerId]?.let { payer -> expense to payer }
            }.toMap()
        }
    }

    fun getBalances(currentUserId: Long): Flow<List<Balance>> {
        return dao.getAllExpenses().combine(dao.getAllUsers()) { expenses, users ->
            if (users.size < 2) return@combine emptyList()

            val balances = mutableMapOf<Long, Double>()
            users.forEach { user ->
                if (user.id != currentUserId) balances[user.id] = 0.0
            }

            expenses.forEach { expense ->
                val share = expense.amount / users.size
                if (expense.payerId == currentUserId) {
                    // You paid, so others owe you
                    users.forEach { user ->
                        if (user.id != currentUserId) {
                            balances[user.id] = (balances[user.id] ?: 0.0) + share
                        }
                    }
                } else {
                    // Someone else paid, you owe them
                    balances[expense.payerId] = (balances[expense.payerId] ?: 0.0) - share
                }
            }

            val userMap = users.associateBy { it.id }
            balances.mapNotNull { (userId, amount) ->
                // Assuming User.id is Long and Balance.userId is Int
                userMap[userId]?.let { user -> Balance(userId = user.id.toInt(), amount = amount) }
            }
        }
    }

    suspend fun addUser(name: String) {
        dao.insertUser(User(name = name))
    }

    suspend fun addExpense(expense: Expense) {
        dao.insertExpense(expense)
    }
}