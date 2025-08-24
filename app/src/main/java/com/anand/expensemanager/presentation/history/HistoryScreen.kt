package com.anand.expensemanager.presentation.history

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.anand.expensemanager.data.local.entities.Expense
import com.anand.expensemanager.data.local.entities.User
import org.koin.androidx.compose.koinViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HistoryScreen(viewModel: HistoryViewModel = koinViewModel()) {
    val expensesMap by viewModel.expensesWithPayers.collectAsState()
    val expenses = expensesMap.entries.sortedByDescending { it.key.timestamp }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Expense History", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(16.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(expenses) { (expense, payer) ->
                ExpenseHistoryItem(expense, payer)
            }
        }
    }
}

@Composable
fun ExpenseHistoryItem(expense: Expense, payer: User) {
    val date = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(expense.timestamp))
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(16.dp)) {
            Column(modifier = Modifier.weight(1f)) {
                Text(expense.description, style = MaterialTheme.typography.bodyLarge)
                Text("Paid by ${payer.name} on $date", style = MaterialTheme.typography.bodySmall)
            }
            Text("₹${"%.2f".format(expense.amount)}", style = MaterialTheme.typography.bodyLarge)
        }
    }
}