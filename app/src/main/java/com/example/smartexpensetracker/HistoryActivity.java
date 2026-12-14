package com.example.smartexpensetracker;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;


import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class HistoryActivity extends AppCompatActivity {

    RecyclerView recyclerExpenses;
    TextView txtEmpty;

    DatabaseHelper databaseHelper;

    ArrayList<Expense> expenseList;
    ExpenseAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_history);

        recyclerExpenses = findViewById(R.id.recyclerExpenses);
        txtEmpty = findViewById(R.id.txtEmpty);

        databaseHelper = new DatabaseHelper(this);

        recyclerExpenses.setLayoutManager(
                new LinearLayoutManager(this)
        );

        expenseList = new ArrayList<>();


        adapter = new ExpenseAdapter(
                expenseList,
                expense -> showDeleteDialog(expense)
        );

        recyclerExpenses.setAdapter(adapter);


        recyclerExpenses.setAdapter(adapter);

        loadExpenses();
    }

    private void loadExpenses() {

        expenseList.clear();

        Cursor cursor = databaseHelper.getAllExpenses();

        try {

            if (cursor.moveToFirst()) {

                do {

                    int id = cursor.getInt(
                            cursor.getColumnIndexOrThrow("id")
                    );

                    double amount = cursor.getDouble(
                            cursor.getColumnIndexOrThrow("amount")
                    );

                    String category = cursor.getString(
                            cursor.getColumnIndexOrThrow("category")
                    );

                    String description = cursor.getString(
                            cursor.getColumnIndexOrThrow("description")
                    );

                    String date = cursor.getString(
                            cursor.getColumnIndexOrThrow("date")
                    );

                    Expense expense = new Expense(
                            id,
                            amount,
                            category,
                            description,
                            date
                    );

                    expenseList.add(expense);

                } while (cursor.moveToNext());
            }

        } finally {
            cursor.close();
        }

        adapter.notifyDataSetChanged();

        if (expenseList.isEmpty()) {

            txtEmpty.setVisibility(View.VISIBLE);
            recyclerExpenses.setVisibility(View.GONE);

        } else {

            txtEmpty.setVisibility(View.GONE);
            recyclerExpenses.setVisibility(View.VISIBLE);
        }
    }


    private void showDeleteDialog(Expense expense) {

        new android.app.AlertDialog.Builder(this)

                .setTitle("Delete Expense")

                .setMessage(
                        "Are you sure you want to delete this expense?"
                )

                .setPositiveButton("Yes, Delete", (dialog, which) -> {

                    boolean deleted =
                            databaseHelper.deleteExpense(
                                    expense.getId()
                            );

                    if (deleted) {

                        android.widget.Toast.makeText(
                                this,
                                "Expense deleted successfully",
                                android.widget.Toast.LENGTH_SHORT
                        ).show();

                        loadExpenses();

                    } else {

                        android.widget.Toast.makeText(
                                this,
                                "Unable to delete expense",
                                android.widget.Toast.LENGTH_SHORT
                        ).show();

                    }

                })

                .setNegativeButton("Cancel", (dialog, which) -> {
                    dialog.dismiss();
                })

                .show();
    }


}
