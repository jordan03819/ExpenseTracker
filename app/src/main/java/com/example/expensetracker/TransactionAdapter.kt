package com.example.expensetracker

import android.content.Intent
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TransactionAdapter : RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder>() {

    // This holds the list of data locally for the adapter to draw
    private var transactions: List<Transaction> = emptyList()

    // --- 1. View Holder (Connects to the XML layout) ---
    class TransactionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val categoryText: TextView = itemView.findViewById(R.id.textCategory)
        val amountText: TextView = itemView.findViewById(R.id.textAmount)
        val dateText: TextView = itemView.findViewById(R.id.textDate)
        val noteText: TextView = itemView.findViewById(R.id.textNote)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        // Inflates the individual row layout (This will show red until we create the XML file!)
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_transaction, parent, false)
        return TransactionViewHolder(view)
    }

    // --- 2. Data Binding (Maps the data to the UI) ---
    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        val currentTransaction = transactions[position]

        // Set the basic text fields
        holder.categoryText.text = currentTransaction.category
        holder.noteText.text = currentTransaction.note

        // Format the Date from the Long timestamp safely
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        holder.dateText.text = sdf.format(Date(currentTransaction.timestamp))

        // Format the Amount and apply colors dynamically using native Color class
        if (currentTransaction.type == "EXPENSE") {
            holder.amountText.text = "- RM ${String.format("%.2f", currentTransaction.amount)}"
            holder.amountText.setTextColor(Color.parseColor("#D32F2F")) // Native Red
        } else {
            holder.amountText.text = "+ RM ${String.format("%.2f", currentTransaction.amount)}"
            holder.amountText.setTextColor(Color.parseColor("#388E3C")) // Native Green
        }

        // --- THE UPDATE TRIGGER ---
        // Tapping a row packages the data into an Intent and opens the Add Screen in "Edit Mode"
        holder.itemView.setOnClickListener {
            val intent = Intent(holder.itemView.context, AddTransactionActivity::class.java).apply {
                putExtra("IS_EDIT_MODE", true)
                putExtra("TRANSACTION_ID", currentTransaction.id)
                putExtra("TRANSACTION_TYPE", currentTransaction.type)
                putExtra("TRANSACTION_AMOUNT", currentTransaction.amount)
                putExtra("TRANSACTION_CATEGORY", currentTransaction.category)
                putExtra("TRANSACTION_NOTE", currentTransaction.note)
            }
            holder.itemView.context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int {
        return transactions.size
    }

    // --- 3. Helper Methods (Crucial for UI Updates & Gestures) ---

    // Called by the Main Dashboard when LiveData changes
    fun setTransactions(newTransactions: List<Transaction>) {
        this.transactions = newTransactions
        notifyDataSetChanged() // Refreshes the list safely
    }

    // Called later when we implement the Swipe-to-Delete gesture
    fun getTransactionAt(position: Int): Transaction {
        return transactions[position]
    }
}