package com.example.expensetracker

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "ExpenseTrackerDB"
        private const val DATABASE_VERSION = 1
        private const val TABLE_TRANSACTIONS = "transactions"

        // Column Names
        private const val COLUMN_ID = "id"
        private const val COLUMN_TYPE = "type"
        private const val COLUMN_AMOUNT = "amount"
        private const val COLUMN_CATEGORY = "category"
        private const val COLUMN_TIMESTAMP = "timestamp"
        private const val COLUMN_NOTE = "note"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTableQuery = ("CREATE TABLE " + TABLE_TRANSACTIONS + "("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_TYPE + " TEXT,"
                + COLUMN_AMOUNT + " REAL,"
                + COLUMN_CATEGORY + " TEXT,"
                + COLUMN_TIMESTAMP + " INTEGER,"
                + COLUMN_NOTE + " TEXT" + ")")
        db.execSQL(createTableQuery)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_TRANSACTIONS")
        onCreate(db)
    }

    // --- 1. CREATE ---
    fun insertTransaction(transaction: Transaction): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_TYPE, transaction.type)
            put(COLUMN_AMOUNT, transaction.amount)
            put(COLUMN_CATEGORY, transaction.category)
            put(COLUMN_TIMESTAMP, transaction.timestamp)
            put(COLUMN_NOTE, transaction.note)
        }
        val success = db.insert(TABLE_TRANSACTIONS, null, values)
        db.close()
        return success
    }

    // --- 2. READ (Basic) ---
    fun getAllTransactions(): List<Transaction> {
        val transactionList = ArrayList<Transaction>()
        val db = this.readableDatabase
        // Order by timestamp DESC to show newest first
        val cursor: Cursor = db.rawQuery("SELECT * FROM $TABLE_TRANSACTIONS ORDER BY $COLUMN_TIMESTAMP DESC", null)

        if (cursor.moveToFirst()) {
            do {
                val transaction = Transaction(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                    type = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TYPE)),
                    amount = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_AMOUNT)),
                    category = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY)),
                    timestamp = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_TIMESTAMP)),
                    note = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTE))
                )
                transactionList.add(transaction)
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return transactionList
    }

    // --- 3. READ (Advanced Analytics) ---
    fun getTotalBalance(): Double {
        val db = this.readableDatabase
        var balance = 0.0
        // Calculate (Income - Expense) natively in SQL
        val query = "SELECT SUM(CASE WHEN $COLUMN_TYPE = 'INCOME' THEN $COLUMN_AMOUNT ELSE -$COLUMN_AMOUNT END) FROM $TABLE_TRANSACTIONS"
        val cursor = db.rawQuery(query, null)
        if (cursor.moveToFirst()) {
            balance = cursor.getDouble(0)
        }
        cursor.close()
        db.close()
        return balance
    }

    fun getTotalExpenseByCategory(categoryName: String): Double {
        val db = this.readableDatabase
        var total = 0.0
        val query = "SELECT SUM($COLUMN_AMOUNT) FROM $TABLE_TRANSACTIONS WHERE $COLUMN_TYPE = 'EXPENSE' AND $COLUMN_CATEGORY = ?"
        val cursor = db.rawQuery(query, arrayOf(categoryName))
        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0)
        }
        cursor.close()
        db.close()
        return total
    }

    // --- 4. UPDATE ---
    fun updateTransaction(transaction: Transaction): Int {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_TYPE, transaction.type)
            put(COLUMN_AMOUNT, transaction.amount)
            put(COLUMN_CATEGORY, transaction.category)
            put(COLUMN_TIMESTAMP, transaction.timestamp)
            put(COLUMN_NOTE, transaction.note)
        }
        val rowsAffected = db.update(TABLE_TRANSACTIONS, values, "$COLUMN_ID = ?", arrayOf(transaction.id.toString()))
        db.close()
        return rowsAffected
    }

    // --- 5. DELETE ---
    fun deleteTransaction(id: Int) {
        val db = this.writableDatabase
        db.delete(TABLE_TRANSACTIONS, "$COLUMN_ID = ?", arrayOf(id.toString()))
        db.close()
    }
}