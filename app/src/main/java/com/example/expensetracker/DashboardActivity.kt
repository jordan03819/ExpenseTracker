package com.example.expensetracker

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class DashboardActivity : AppCompatActivity() {

    private lateinit var viewModel: TransactionViewModel
    private lateinit var adapter: TransactionAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        // 1. Initialize UI Components
        val textTotalBalance = findViewById<TextView>(R.id.textTotalBalance)
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerViewTransactions)
        val buttonAdd = findViewById<Button>(R.id.buttonAddTransaction)
        val buttonReports = findViewById<Button>(R.id.buttonViewReports)

        // 2. Set up the RecyclerView and Adapter
        adapter = TransactionAdapter()
        recyclerView.adapter = adapter
        recyclerView.layoutManager = LinearLayoutManager(this)

        // 3. Initialize the ViewModel
        viewModel = ViewModelProvider(this)[TransactionViewModel::class.java]

        // 4. Observe LiveData
        viewModel.allTransactions.observe(this) { transactions ->
            adapter.setTransactions(transactions)
        }

        viewModel.totalBalance.observe(this) { balance ->
            textTotalBalance.text = "RM ${String.format("%.2f", balance ?: 0.0)}"
        }

        // 5. EVENT HANDLING: Swipe to Delete with Confirmation
        val swipeCallback = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(rv: RecyclerView, vh: RecyclerView.ViewHolder, target: RecyclerView.ViewHolder): Boolean = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                val transactionToDelete = adapter.getTransactionAt(position)

                // Confirmation Dialog
                AlertDialog.Builder(this@DashboardActivity)
                    .setTitle("Delete Transaction")
                    .setMessage("Are you sure you want to delete this transaction?")
                    .setPositiveButton("Yes") { _, _ ->
                        viewModel.delete(transactionToDelete.id)
                    }
                    .setNegativeButton("No") { _, _ ->
                        adapter.notifyItemChanged(position) // Snap item back
                    }
                    .setCancelable(false)
                    .show()
            }
        }
        ItemTouchHelper(swipeCallback).attachToRecyclerView(recyclerView)

        // 6. INTENT & NAVIGATION
        buttonAdd.setOnClickListener {
            startActivity(Intent(this, AddTransactionActivity::class.java))
        }

        buttonReports.setOnClickListener {
            startActivity(Intent(this, ReportsActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshData()
    }
}