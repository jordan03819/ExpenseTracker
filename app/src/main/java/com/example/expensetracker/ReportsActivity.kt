package com.example.expensetracker

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import java.util.concurrent.Executors

class ReportsActivity : AppCompatActivity() {

    private lateinit var viewModel: TransactionViewModel
    private val categoryTotals = mutableMapOf<String, Double>()
    private val categories = listOf("Food", "Transport", "Bills", "Entertainment", "Shopping", "Other")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reports)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        viewModel = ViewModelProvider(this)[TransactionViewModel::class.java]

        // UI Components: Maps for dynamic access
        val progressBars = mapOf(
            "Food" to findViewById<ProgressBar>(R.id.progressFood),
            "Transport" to findViewById<ProgressBar>(R.id.progressTransport),
            "Bills" to findViewById<ProgressBar>(R.id.progressBills),
            "Entertainment" to findViewById<ProgressBar>(R.id.progressEntertainment),
            "Shopping" to findViewById<ProgressBar>(R.id.progressShopping),
            "Other" to findViewById<ProgressBar>(R.id.progressOther)
        )

        val valueViews = mapOf(
            "Food" to findViewById<TextView>(R.id.textFoodValue),
            "Transport" to findViewById<TextView>(R.id.textTransportValue),
            "Bills" to findViewById<TextView>(R.id.textBillsValue),
            "Entertainment" to findViewById<TextView>(R.id.textEntertainmentValue),
            "Shopping" to findViewById<TextView>(R.id.textShoppingValue),
            "Other" to findViewById<TextView>(R.id.textOtherValue)
        )

        val textBalance = findViewById<TextView>(R.id.textBalance)
        val textExchangeRate = findViewById<TextView>(R.id.textExchangeRate)
        val buttonShareReport = findViewById<Button>(R.id.buttonShareReport)
        val buttonBack = findViewById<Button>(R.id.buttonBack) // New Back Button

        // Logic to update all progress bars and value labels
        fun updateCharts() {
            val totalExpense = categoryTotals.values.sum()
            categories.forEach { cat ->
                val total = categoryTotals[cat] ?: 0.0
                valueViews[cat]?.text = "RM ${String.format("%.2f", total)}"
                if (totalExpense > 0) {
                    progressBars[cat]?.progress = ((total / totalExpense) * 100).toInt()
                } else {
                    progressBars[cat]?.progress = 0
                }
            }
        }

        // Fetch analytics
        categories.forEach { category ->
            viewModel.getExpenseByCategory(category) { total ->
                categoryTotals[category] = total
                runOnUiThread { updateCharts() }
            }
        }

        viewModel.totalBalance.observe(this) { balance ->
            textBalance.text = "Balance: RM ${String.format("%.2f", balance ?: 0.0)}"
        }

        // Live API: Inverted rate
        Executors.newSingleThreadExecutor().execute {
            val rateFromApi = NetworkUtils.fetchUsdExchangeRate()
            Handler(Looper.getMainLooper()).post {
                if (rateFromApi != null && rateFromApi > 0) {
                    val usdToMyrRate = 1.0 / rateFromApi
                    textExchangeRate.text = "1 USD = ${String.format("%.2f", usdToMyrRate)} MYR"
                } else {
                    textExchangeRate.text = "Exchange rate unavailable"
                }
            }
        }

        // Share & Back Buttons
        buttonShareReport.setOnClickListener {
            val reportText = "📊 Expense Summary: " + categoryTotals.entries.joinToString { "${it.key}: RM ${String.format("%.2f", it.value)}" }
            val sendIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, reportText)
                type = "text/plain"
            }
            startActivity(Intent.createChooser(sendIntent, "Share Report via..."))
        }

        buttonBack.setOnClickListener {
            finish()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}