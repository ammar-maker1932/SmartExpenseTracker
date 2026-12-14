package com.example.smartexpensetracker;


import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import android.app.DatePickerDialog;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;

public class AddExpenseActivity extends AppCompatActivity {

    EditText edtAmount, edtDescription;
    Spinner spnCategory;
    Button btnSaveExpense, btnDate;

    String selectedDate = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_add_expense);

        edtAmount = findViewById(R.id.edtAmount);
        edtDescription = findViewById(R.id.edtDescription);
        spnCategory = findViewById(R.id.spnCategory);

        btnSaveExpense = findViewById(R.id.btnSaveExpense);
        btnDate = findViewById(R.id.btnDate);

        // Create expense categories

        String[] categories = {
                "Food",
                "Transport",
                "Education",
                "Shopping",
                "Entertainment",
                "Bills",
                "Other"
        };

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        categories
                );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spnCategory.setAdapter(adapter);

        // Select date

        btnDate.setOnClickListener(v -> {

            Calendar calendar = Calendar.getInstance();

            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog dialog = new DatePickerDialog(
                    this,
                    (view, selectedYear, selectedMonth, selectedDay) -> {

                        selectedDate = String.format(
                                java.util.Locale.US,
                                "%02d/%02d/%04d",
                                selectedDay,
                                selectedMonth + 1,
                                selectedYear
                        );

                        btnDate.setText(selectedDate);
                    },
                    year, month, day
            );

            dialog.show();
        });

        // Save button


// Database object
        DatabaseHelper databaseHelper =
                new DatabaseHelper(AddExpenseActivity.this);

// Save button
        btnSaveExpense.setOnClickListener(v -> {

            String amountText =
                    edtAmount.getText().toString().trim();

            String description =
                    edtDescription.getText().toString().trim();

            String category =
                    spnCategory.getSelectedItem().toString();

            if (amountText.isEmpty()
                    || description.isEmpty()
                    || selectedDate.isEmpty()) {

                Toast.makeText(
                        this,
                        "Please fill all fields",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            double amount;

            try {
                amount = Double.parseDouble(amountText);
            } catch (NumberFormatException e) {
                Toast.makeText(
                        this,
                        "Enter a valid amount",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }

            if (amount <= 0) {
                Toast.makeText(
                        this,
                        "Amount must be greater than zero",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }

            boolean inserted = databaseHelper.insertExpense(
                    amount,
                    category,
                    description,
                    selectedDate
            );

            if (inserted) {

                Toast.makeText(
                        this,
                        "Expense saved successfully!",
                        Toast.LENGTH_SHORT
                ).show();

                finish();

            } else {

                Toast.makeText(
                        this,
                        "Error saving expense",
                        Toast.LENGTH_SHORT
                ).show();

            }

        });

    }
}
