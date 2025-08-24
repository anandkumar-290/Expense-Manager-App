package com.anand.expensemanager.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
//import com.anand.expensemanager.data.local.dao.ExpenseDao // Assuming ExpenseDao is in this package
import com.anand.expensemanager.data.local.entities.Balance // Import your Balance entity
import com.anand.expensemanager.data.local.entities.Expense // Import your Expense entity
import com.anand.expensemanager.data.local.entities.User    // Import your User entity

@Database(entities = [User::class, Expense::class, Balance::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun expenseDao(): ExpenseDao
}