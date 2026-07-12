package com.example.expensetracker

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class TransactionViewModel(application: Application) : AndroidViewModel(application) {

    // 1. Initialize the Database Helper and a single background thread
    private val dbHelper = DatabaseHelper(application)
    private val executorService: ExecutorService = Executors.newSingleThreadExecutor()

    // 2. Set up LiveData to hold the UI state
    // MutableLiveData allows us to change the value, LiveData is read-only for the UI
    private val _allTransactions = MutableLiveData<List<Transaction>>()
    val allTransactions: LiveData<List<Transaction>> get() = _allTransactions

    private val _totalBalance = MutableLiveData<Double>()
    val totalBalance: LiveData<Double> get() = _totalBalance

    init {
        // Load data immediately when the ViewModel is created
        refreshData()
    }

    // --- Core Operations (Running on Background Threads) ---

    // FIX APPLIED: Removed 'private' so DashboardActivity can call this when waking up
    fun refreshData() {
        // executorService.execute moves this work off the main UI thread
        executorService.execute {
            val transactions = dbHelper.getAllTransactions()
            val balance = dbHelper.getTotalBalance()

            // postValue() safely pushes the result back to the main UI thread
            _allTransactions.postValue(transactions)
            _totalBalance.postValue(balance)
        }
    }

    fun insert(transaction: Transaction) {
        executorService.execute {
            dbHelper.insertTransaction(transaction)
            refreshData() // Instantly triggers a UI update after saving
        }
    }

    fun update(transaction: Transaction) {
        executorService.execute {
            dbHelper.updateTransaction(transaction)
            refreshData() // Instantly triggers a UI update after updating
        }
    }

    fun delete(id: Int) {
        executorService.execute {
            dbHelper.deleteTransaction(id)
            refreshData() // Instantly triggers a UI update after deleting
        }
    }

    // --- Analytics Operation ---

    // We use a callback function here to return the calculated total to the Reports Fragment
    fun getExpenseByCategory(category: String, onResult: (Double) -> Unit) {
        executorService.execute {
            val total = dbHelper.getTotalExpenseByCategory(category)
            onResult(total)
        }
    }
}