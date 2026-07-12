package com.example.expensetracker

data class Transaction(
    var id: Int = 0, // Defaults to 0, database will auto-increment
    val type: String, // "INCOME" or "EXPENSE"
    val amount: Double,
    val category: String,
    val timestamp: Long, // Using Long for epoch time makes sorting incredibly fast
    val note: String
)