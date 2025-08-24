package com.anand.expensemanager.presentation.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.anand.expensemanager.data.local.entities.Balance
import com.anand.expensemanager.data.local.entities.User
import org.koin.androidx.compose.koinViewModel

@Composable
fun HomeScreen(viewModel: HomeViewModel = koinViewModel()) {
    val uiState by viewModel.uiState.collectAsState()

    if (uiState.isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item { Text("Dashboard", style = MaterialTheme.typography.headlineMedium) }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    SummaryCard("You Owe", uiState.totalYouOwe, Modifier.weight(1f))
                    SummaryCard("You Are Owed", uiState.totalOwedToYou, Modifier.weight(1f))
                }
            }

            item { AddExpenseCard(uiState.users, viewModel::addExpense) }

            item {
                Text("Your Balances", style = MaterialTheme.typography.titleMedium, modifier = Modifier.fillMaxWidth())
            }

            items(uiState.balances) { balance ->
                val user = uiState.users.find { it.id.toInt() == balance.userId } // Find user by userId
                if (user != null) {
                    BalanceItem(balance, user) // Pass the User object
                }
            }
        }
    }
}

@Composable
fun SummaryCard(title: String, amount: Double, modifier: Modifier = Modifier) {
    Card(modifier = modifier) {
        Column(Modifier.padding(16.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, style = MaterialTheme.typography.labelMedium)
            Text("₹${"%.2f".format(amount)}", style = MaterialTheme.typography.titleLarge)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseCard(users: List<User>, onAddExpense: (String, Double, Long) -> Unit) {
    var description by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    var selectedUser by remember { mutableStateOf(users.firstOrNull()) }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Add New Expense", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("Amount") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())

            ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                OutlinedTextField(
                    readOnly = true,
                    value = selectedUser?.name ?: "Select Payer",
                    onValueChange = {},
                    label = { Text("Paid By") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    users.forEach { user ->
                        DropdownMenuItem(text = { Text(user.name) }, onClick = {
                            selectedUser = user
                            expanded = false
                        })
                    }
                }
            }

            Button(
                onClick = {
                    val finalAmount = amount.toDoubleOrNull() ?: 0.0
                    val payerId = selectedUser?.id
                    if (payerId != null && finalAmount > 0) {
                        onAddExpense(description, finalAmount, payerId)
                        description = ""
                        amount = ""
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = amount.toDoubleOrNull() != null && selectedUser != null && description.isNotBlank()
            ) {
                Text("Add Expense")
            }
        }
    }
}

@Composable
fun BalanceItem(balance: Balance, user: User) { // Added User parameter
    val amountColor = if (balance.amount > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
    val text = if (balance.amount > 0) "${user.name} owes you" else "You owe ${user.name}" // Used user.name

    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(text, modifier = Modifier.weight(1f))
        Text("₹${"%.2f".format(kotlin.math.abs(balance.amount))}", color = amountColor)
    }
}
