
package com.example.personalexpensetracker;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "ExpenseTracker.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_TRANSACTIONS = "transactions";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String createTable = "CREATE TABLE " + TABLE_TRANSACTIONS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "type TEXT, " +
                "amount REAL, " +
                "category TEXT, " +
                "description TEXT, " +
                "date TEXT)";

        db.execSQL(createTable);

        // Initial dashboard values from the original app
        insertInitialTransaction(db, "INCOME", 30000,
                "Salary", "Opening income");

        insertInitialTransaction(db, "EXPENSE", 5000,
                "Other", "Opening expense");
    }

    private void insertInitialTransaction(SQLiteDatabase db,
                                          String type,
                                          double amount,
                                          String category,
                                          String description) {

        ContentValues values = new ContentValues();

        values.put("type", type);
        values.put("amount", amount);
        values.put("category", category);
        values.put("description", description);
        values.put("date", String.valueOf(System.currentTimeMillis()));

        db.insert(TABLE_TRANSACTIONS, null, values);
    }

    public boolean addTransaction(String type,
                                  double amount,
                                  String category,
                                  String description) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("type", type);
        values.put("amount", amount);
        values.put("category", category);
        values.put("description", description);
        values.put("date", String.valueOf(System.currentTimeMillis()));

        long result = db.insert(TABLE_TRANSACTIONS, null, values);

        return result != -1;
    }

    public double getTotal(String type) {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT SUM(amount) FROM " + TABLE_TRANSACTIONS +
                        " WHERE type = ?",
                new String[]{type}
        );

        double total = 0;

        if (cursor.moveToFirst() && !cursor.isNull(0)) {
            total = cursor.getDouble(0);
        }

        cursor.close();

        return total;
    }

    public android.database.Cursor getAllTransactions() {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT id, type, amount, category, description, date " +
                        "FROM transactions ORDER BY id DESC",
                null
        );
    }

    public boolean deleteTransaction(int id) {

        SQLiteDatabase db = this.getWritableDatabase();

        int result = db.delete(
                "transactions",
                "id = ?",
                new String[]{String.valueOf(id)}
        );

        return result > 0;
    }
    public boolean updateTransaction(int id,
                                     String type,
                                     double amount,
                                     String category,
                                     String description) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("type", type);
        values.put("amount", amount);
        values.put("category", category);
        values.put("description", description);

        int result = db.update(
                "transactions",
                values,
                "id = ?",
                new String[]{String.valueOf(id)}
        );

        return result > 0;
    }
    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion,
                          int newVersion) {
        // Add database migration code here when needed.
    }
}


