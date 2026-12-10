package com.example.digitalwalletmicro;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "DigitalWallet.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_TRANSACTIONS = "Transactions";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_TYPE = "type";
    public static final String COLUMN_TITLE = "title";
    public static final String COLUMN_AMOUNT = "amount";
    public static final String COLUMN_CATEGORY = "category";
    public static final String COLUMN_DATE = "date";
    public static final String COLUMN_NOTES = "notes";

    private static final String TABLE_CREATE =
            "CREATE TABLE " + TABLE_TRANSACTIONS + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_TYPE + " TEXT, " +
                    COLUMN_TITLE + " TEXT, " +
                    COLUMN_AMOUNT + " REAL, " +
                    COLUMN_CATEGORY + " TEXT, " +
                    COLUMN_DATE + " TEXT, " +
                    COLUMN_NOTES + " TEXT" +
                    ");";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(TABLE_CREATE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TRANSACTIONS);
        onCreate(db);
    }

    // CREATE: Insert a new transaction
    public long insertTransaction(TransactionModel transaction) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TYPE, transaction.getType());
        values.put(COLUMN_TITLE, transaction.getTitle());
        values.put(COLUMN_AMOUNT, transaction.getAmount());
        values.put(COLUMN_CATEGORY, transaction.getCategory());
        values.put(COLUMN_DATE, transaction.getDate());
        values.put(COLUMN_NOTES, transaction.getNotes());

        long result = db.insert(TABLE_TRANSACTIONS, null, values);
        db.close();
        return result;
    }

    // READ: Get all transactions ordered by date descending and id descending
    public List<TransactionModel> getAllTransactions() {
        List<TransactionModel> transactionList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String selectQuery = "SELECT * FROM " + TABLE_TRANSACTIONS + " ORDER BY " + COLUMN_DATE + " DESC, " + COLUMN_ID + " DESC";
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String type = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TYPE));
                String title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE));
                double amount = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_AMOUNT));
                String category = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY));
                String date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE));
                String notes = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTES));

                TransactionModel transaction = new TransactionModel(id, type, title, amount, category, date, notes);
                transactionList.add(transaction);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return transactionList;
    }

    // READ: Get a single transaction by ID
    public TransactionModel getTransactionById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        TransactionModel transaction = null;

        Cursor cursor = db.query(TABLE_TRANSACTIONS, null, COLUMN_ID + "=?",
                new String[]{String.valueOf(id)}, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            String type = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TYPE));
            String title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE));
            double amount = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_AMOUNT));
            String category = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY));
            String date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE));
            String notes = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTES));

            transaction = new TransactionModel(id, type, title, amount, category, date, notes);
            cursor.close();
        }

        db.close();
        return transaction;
    }

    // UPDATE: Update an existing transaction
    public int updateTransaction(TransactionModel transaction) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TYPE, transaction.getType());
        values.put(COLUMN_TITLE, transaction.getTitle());
        values.put(COLUMN_AMOUNT, transaction.getAmount());
        values.put(COLUMN_CATEGORY, transaction.getCategory());
        values.put(COLUMN_DATE, transaction.getDate());
        values.put(COLUMN_NOTES, transaction.getNotes());

        int rowsAffected = db.update(TABLE_TRANSACTIONS, values, COLUMN_ID + "=?",
                new String[]{String.valueOf(transaction.getId())});
        db.close();
        return rowsAffected;
    }

    // DELETE: Delete a transaction by ID
    public int deleteTransaction(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rowsDeleted = db.delete(TABLE_TRANSACTIONS, COLUMN_ID + "=?",
                new String[]{String.valueOf(id)});
        db.close();
        return rowsDeleted;
    }

    // CALCULATE: Get Total Income
    public double getTotalIncome() {
        double total = 0.0;
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT SUM(" + COLUMN_AMOUNT + ") FROM " + TABLE_TRANSACTIONS + " WHERE " + COLUMN_TYPE + " = 'Income'";
        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0);
        }
        cursor.close();
        db.close();
        return total;
    }

    // CALCULATE: Get Total Expenses
    public double getTotalExpenses() {
        double total = 0.0;
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT SUM(" + COLUMN_AMOUNT + ") FROM " + TABLE_TRANSACTIONS + " WHERE " + COLUMN_TYPE + " = 'Expense'";
        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0);
        }
        cursor.close();
        db.close();
        return total;
    }

    // CALCULATE: Get Total Wallet Balance
    public double getWalletBalance() {
        return getTotalIncome() - getTotalExpenses();
    }

    // MONTHLY REPORT: Get Monthly Transactions for yearMonth (format: YYYY-MM)
    public List<TransactionModel> getMonthlyTransactions(String yearMonth) {
        List<TransactionModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_TRANSACTIONS + " WHERE " + COLUMN_DATE + " LIKE ? ORDER BY " + COLUMN_DATE + " DESC, " + COLUMN_ID + " DESC";
        Cursor cursor = db.rawQuery(query, new String[]{yearMonth + "%"});

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String type = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TYPE));
                String title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE));
                double amount = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_AMOUNT));
                String category = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY));
                String date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE));
                String notes = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTES));

                list.add(new TransactionModel(id, type, title, amount, category, date, notes));
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return list;
    }

    // MONTHLY REPORT: Get Total Income for a specific Month (YYYY-MM)
    public double getMonthlyIncome(String yearMonth) {
        double total = 0.0;
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT SUM(" + COLUMN_AMOUNT + ") FROM " + TABLE_TRANSACTIONS +
                " WHERE " + COLUMN_TYPE + " = 'Income' AND " + COLUMN_DATE + " LIKE ?";
        Cursor cursor = db.rawQuery(query, new String[]{yearMonth + "%"});

        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0);
        }
        cursor.close();
        db.close();
        return total;
    }

    // MONTHLY REPORT: Get Total Expenses for a specific Month (YYYY-MM)
    public double getMonthlyExpense(String yearMonth) {
        double total = 0.0;
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT SUM(" + COLUMN_AMOUNT + ") FROM " + TABLE_TRANSACTIONS +
                " WHERE " + COLUMN_TYPE + " = 'Expense' AND " + COLUMN_DATE + " LIKE ?";
        Cursor cursor = db.rawQuery(query, new String[]{yearMonth + "%"});

        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0);
        }
        cursor.close();
        db.close();
        return total;
    }
}
