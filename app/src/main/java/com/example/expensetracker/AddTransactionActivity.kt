package com.example.expensetracker

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider

class AddTransactionActivity : AppCompatActivity() {

    private lateinit var viewModel: TransactionViewModel
    private var isEditMode = false
    private var transactionIdToUpdate = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_transaction)

        viewModel = ViewModelProvider(this)[TransactionViewModel::class.java]

        // Connect to the XML UI elements
        val radioGroup = findViewById<RadioGroup>(R.id.radioGroupType)
        val radioExpense = findViewById<RadioButton>(R.id.radioExpense)
        val radioIncome = findViewById<RadioButton>(R.id.radioIncome)
        val editAmount = findViewById<EditText>(R.id.editAmount)
        val spinnerCategory = findViewById<Spinner>(R.id.spinnerCategory)
        val editNote = findViewById<EditText>(R.id.editNote)
        val buttonSave = findViewById<Button>(R.id.buttonSave)
        val buttonCancel = findViewById<Button>(R.id.buttonCancel) // FIX APPLIED: Link Cancel button
        val textTitle = findViewById<TextView>(R.id.textTitle)

        // Populate the Spinner using a native ArrayAdapter
        val categories = arrayOf("Food", "Transport", "Bills", "Salary", "Entertainment","Deposit","Shopping", "Other")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, categories)
        spinnerCategory.adapter = adapter

        // --- FIX APPLIED: Cancel button logic ---
        buttonCancel.setOnClickListener {
            finish() // Simply closes the activity without saving
        }

        // --- CHECK FOR EDIT MODE ---
        isEditMode = intent.getBooleanExtra("IS_EDIT_MODE", false)
        if (isEditMode) {
            textTitle.text = "Edit Transaction"
            buttonSave.text = "Update Transaction"

            transactionIdToUpdate = intent.getIntExtra("TRANSACTION_ID", 0)
            val passedType = intent.getStringExtra("TRANSACTION_TYPE")
            val passedAmount = intent.getDoubleExtra("TRANSACTION_AMOUNT", 0.0)
            val passedCategory = intent.getStringExtra("TRANSACTION_CATEGORY")
            val passedNote = intent.getStringExtra("TRANSACTION_NOTE")

            if (passedType == "INCOME") radioIncome.isChecked = true else radioExpense.isChecked = true
            editAmount.setText(passedAmount.toString())
            editNote.setText(passedNote)

            val spinnerPosition = adapter.getPosition(passedCategory)
            spinnerCategory.setSelection(spinnerPosition)
        }

        // --- SAVE BUTTON LOGIC & ERROR HANDLING ---
        buttonSave.setOnClickListener {
            val selectedRadioId = radioGroup.checkedRadioButtonId
            if (selectedRadioId == -1) {
                Toast.makeText(this, "Please select Income or Expense", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val type = if (selectedRadioId == R.id.radioIncome) "INCOME" else "EXPENSE"

            val amountString = editAmount.text.toString().trim()
            if (amountString.isEmpty()) {
                Toast.makeText(this, "Please enter an amount", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val amount = amountString.toDoubleOrNull()
            if (amount == null || amount <= 0) {
                Toast.makeText(this, "Please enter a valid positive number", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val category = spinnerCategory.selectedItem.toString()
            val note = editNote.text.toString().trim()
            val timestamp = System.currentTimeMillis()

            val newTransaction = Transaction(
                id = if (isEditMode) transactionIdToUpdate else 0,
                type = type,
                amount = amount,
                category = category,
                timestamp = timestamp,
                note = note
            )

            if (isEditMode) {
                viewModel.update(newTransaction)
                Toast.makeText(this, "Transaction Updated!", Toast.LENGTH_SHORT).show()
            } else {
                viewModel.insert(newTransaction)
                Toast.makeText(this, "Transaction Saved!", Toast.LENGTH_SHORT).show()
            }

            finish()
        }
    }
}