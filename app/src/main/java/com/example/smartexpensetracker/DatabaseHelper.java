package com.example.smartexpensetracker;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.Calendar;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "ExpenseDB.db";
    private static final int DATABASE_VERSION = 1;
    private static final String TABLE_NAME = "expenses";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String query = "CREATE TABLE " + TABLE_NAME + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "amount REAL, " +
                "category TEXT, " +
                "description TEXT, " +
                "date TEXT)";

        db.execSQL(query);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion, int newVersion) {

        // No database migration implemented yet.
    }

    // Insert expense

    public boolean insertExpense(double amount,
                                 String category,
                                 String description,
                                 String date) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("amount", amount);
        values.put("category", category);
        values.put("description", description);
        values.put("date", date);

        long result = db.insert(TABLE_NAME, null, values);

        return result != -1;
    }

    // Get all expenses

    public Cursor getAllExpenses() {

        SQLiteDatabase db = getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM " + TABLE_NAME +
                        " ORDER BY id DESC",
                null
        );
    }

    // Calculate total expenses

    public double getTotalExpenses() {

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT SUM(amount) FROM " + TABLE_NAME,
                null
        );

        double total = 0;

        try {
            if (cursor.moveToFirst()) {
                total = cursor.getDouble(0);
            }
        } finally {
            cursor.close();
        }

        return total;
    }

    // Calculate current month expenses

    public double getMonthlyExpenses() {

        Calendar calendar = Calendar.getInstance();

        int currentYear =
                calendar.get(Calendar.YEAR);

        int currentMonth =
                calendar.get(Calendar.MONTH) + 1;

        String month = String.format(
                java.util.Locale.US, "%02d", currentMonth
        );

        String year = String.valueOf(currentYear);

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT SUM(amount) FROM " + TABLE_NAME +
                        " WHERE date LIKE ?",
                new String[]{"%/" + month + "/" + year}
        );

        double total = 0;

        try {
            if (cursor.moveToFirst()) {
                total = cursor.getDouble(0);
            }
        } finally {
            cursor.close();
        }

        return total;
    }


// Delete an expense using its ID

    public boolean deleteExpense(int id) {

        SQLiteDatabase db = this.getWritableDatabase();

        int result = db.delete(
                "expenses",
                "id = ?",
                new String[]{String.valueOf(id)}
        );

        return result > 0;
    }



}
