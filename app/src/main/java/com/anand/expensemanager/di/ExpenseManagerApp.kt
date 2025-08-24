package com.anand.expensemanager.di

import android.app.Application
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level // Import Level

class ExpenseManagerApp : Application(){
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger(Level.DEBUG) // Added logger
            androidContext(this@ExpenseManagerApp)
            modules(appModule)
        }
    }
}