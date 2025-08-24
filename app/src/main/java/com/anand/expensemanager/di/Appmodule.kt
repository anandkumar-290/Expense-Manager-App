package com.anand.expensemanager.di

import androidx.room.Room
import com.anand.expensemanager.data.local.AppDatabase
import com.anand.expensemanager.data.local.ExpenseDao
import com.anand.expensemanager.data.repo.ExpenseRepository
import com.anand.expensemanager.presentation.history.HistoryViewModel
import com.anand.expensemanager.presentation.home.HomeViewModel
import com.anand.expensemanager.presentation.members.MembersViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single<AppDatabase> {
        Room.databaseBuilder(androidContext(), AppDatabase::class.java, "expense_manager_db")
            .fallbackToDestructiveMigration(false) // Use only for development
            .build()
    }
    single<ExpenseDao> { get<AppDatabase>().expenseDao() }
    single<ExpenseRepository> { ExpenseRepository(get()) }

    viewModel { HomeViewModel(get()) }
    viewModel { MembersViewModel(get()) }
    viewModel { HistoryViewModel(get()) }
}