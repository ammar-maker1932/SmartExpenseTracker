
package com.example.smartexpensetracker;

import android.app.AlertDialog;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.os.Build;
import android.os.Bundle;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

public class MainActivity extends AppCompatActivity {

    private static final String CHANNEL_ID = "budget_channel";
    private static final int NOTIFICATION_ID = 101;
    private static final int NOTIFICATION_PERMISSION_CODE = 101;

    Button btnAddExpense, btnHistory, btnSetBudget;

    TextView txtBalance;
    TextView txtExpenses;
    TextView txtRecentTransactions;

    TextView txtBudget;
    TextView txtRemaining;
    TextView txtBudgetWarning;

    ProgressBar progressBudget;

    DatabaseHelper databaseHelper;

    SharedPreferences preferences;

    double monthlyBudget = 0;

    double startingBalance = 50000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

        // Initialize buttons

        btnAddExpense = findViewById(R.id.btnAddExpense);
        btnHistory = findViewById(R.id.btnHistory);
        btnSetBudget = findViewById(R.id.btnSetBudget);

        // Initialize dashboard views

        txtBalance = findViewById(R.id.txtBalance);
        txtExpenses = findViewById(R.id.txtExpenses);

        txtRecentTransactions =
                findViewById(R.id.txtRecentTransactions);

        // Initialize budget views

        txtBudget = findViewById(R.id.txtBudget);
        txtRemaining = findViewById(R.id.txtRemaining);

        txtBudgetWarning =
                findViewById(R.id.txtBudgetWarning);

        progressBudget =
                findViewById(R.id.progressBudget);

        // Initialize database

        databaseHelper = new DatabaseHelper(this);

        // Initialize preferences

        preferences = getSharedPreferences(
                "BudgetData",
                MODE_PRIVATE
        );

        monthlyBudget = preferences.getFloat(
                "monthlyBudget",
                0
        );

        // Create notification channel

        createNotificationChannel();

        // Add Expense navigation

        btnAddExpense.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    AddExpenseActivity.class
            );

            startActivity(intent);

        });

        // History navigation

        btnHistory.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    HistoryActivity.class
            );

            startActivity(intent);

        });

        // Set Budget button

        btnSetBudget.setOnClickListener(v -> {

            showBudgetDialog();

        });

    }

    @Override
    protected void onResume() {

        super.onResume();

        updateDashboard();

    }

    // Update dashboard

    private void updateDashboard() {

        double totalExpenses =
                databaseHelper.getTotalExpenses();

        double monthlyExpenses =
                databaseHelper.getMonthlyExpenses();

        double balance =
                startingBalance - totalExpenses;

        txtBalance.setText(
                String.format(
                        java.util.Locale.US,
                        "Rs. %.2f",
                        balance
                )
        );

        txtExpenses.setText(
                String.format(
                        java.util.Locale.US,
                        "Rs. %.2f",
                        monthlyExpenses
                )
        );

        displayRecentTransactions();

        updateBudget();

    }

    // Display recent transactions

    private void displayRecentTransactions() {

        Cursor cursor = databaseHelper.getAllExpenses();

        StringBuilder recent = new StringBuilder();

        int count = 0;

        try {

            if (cursor.moveToFirst()) {

                do {

                    String category = cursor.getString(
                            cursor.getColumnIndexOrThrow("category")
                    );

                    String description = cursor.getString(
                            cursor.getColumnIndexOrThrow("description")
                    );

                    double amount = cursor.getDouble(
                            cursor.getColumnIndexOrThrow("amount")
                    );

                    String date = cursor.getString(
                            cursor.getColumnIndexOrThrow("date")
                    );

                    recent.append(category)
                            .append(" - ")
                            .append(description)
                            .append("\nRs. ")
                            .append(amount)
                            .append(" | ")
                            .append(date)
                            .append("\n\n");

                    count++;

                } while (cursor.moveToNext() && count < 3);

            }

        } finally {

            cursor.close();

        }

        if (count == 0) {

            txtRecentTransactions.setText(
                    "No transactions yet. Add your first expense!"
            );

        } else {

            txtRecentTransactions.setText(
                    recent.toString()
            );

        }

    }

    // Show budget dialog

    private void showBudgetDialog() {

        EditText input = new EditText(this);

        input.setInputType(
                InputType.TYPE_CLASS_NUMBER |
                        InputType.TYPE_NUMBER_FLAG_DECIMAL
        );

        input.setHint("Enter monthly budget");

        if (monthlyBudget > 0) {

            input.setText(
                    String.valueOf(monthlyBudget)
            );

        }

        new AlertDialog.Builder(this)

                .setTitle("Set Monthly Budget")

                .setMessage(
                        "Enter your monthly spending limit:"
                )

                .setView(input)

                .setPositiveButton("Save", (dialog, which) -> {

                    String value = input.getText()
                            .toString()
                            .trim();

                    if (value.isEmpty()) {

                        Toast.makeText(
                                this,
                                "Please enter a budget",
                                Toast.LENGTH_SHORT
                        ).show();

                        return;
                    }

                    try {

                        double budget =
                                Double.parseDouble(value);

                        if (!Double.isFinite(budget) ||
                                budget <= 0) {

                            throw new NumberFormatException();

                        }

                        monthlyBudget = budget;

                        preferences.edit()
                                .putFloat(
                                        "monthlyBudget",
                                        (float) monthlyBudget
                                )
                                .apply();

                        updateDashboard();

                        Toast.makeText(
                                this,
                                "Budget saved successfully!",
                                Toast.LENGTH_SHORT
                        ).show();

                    } catch (NumberFormatException e) {

                        Toast.makeText(
                                this,
                                "Enter a valid positive budget",
                                Toast.LENGTH_SHORT
                        ).show();

                    }

                })

                .setNegativeButton("Cancel", null)

                .show();

    }

    // Create notification channel

    private void createNotificationChannel() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            NotificationChannel channel =
                    new NotificationChannel(
                            CHANNEL_ID,
                            "Budget Alerts",
                            NotificationManager.IMPORTANCE_HIGH
                    );

            channel.setDescription(
                    "Notifications about monthly spending"
            );

            NotificationManager manager =
                    getSystemService(NotificationManager.class);

            if (manager != null) {
                manager.createNotificationChannel(channel);
            }

        }

    }

    // Update monthly budget

    private void updateBudget() {

        double spent =
                databaseHelper.getMonthlyExpenses();

        if (monthlyBudget <= 0) {

            txtBudget.setText("Budget: Not set");

            txtRemaining.setText(
                    "Set a monthly budget to get started."
            );

            progressBudget.setProgress(0);

            txtBudgetWarning.setText("");

            resetNotificationStatus();

            return;

        }

        double remaining = monthlyBudget - spent;

        int percentage = (int) Math.min(
                100,
                Math.max(0, (spent / monthlyBudget) * 100)
        );

        txtBudget.setText(
                String.format(
                        java.util.Locale.US,
                        "Budget: Rs. %.2f",
                        monthlyBudget
                )
        );

        txtRemaining.setText(
                String.format(
                        java.util.Locale.US,
                        "Remaining: Rs. %.2f",
                        remaining
                )
        );

        progressBudget.setProgress(percentage);

        if (remaining < 0) {

            txtBudgetWarning.setText(
                    "Warning! You have exceeded your monthly budget."
            );

            checkAndShowNotification(
                    2,
                    "You have exceeded your monthly budget!"
            );

        } else if (percentage >= 80) {

            txtBudgetWarning.setText(
                    "Warning! You have used 80% or more of your budget."
            );

            checkAndShowNotification(
                    1,
                    "You have used 80% of your monthly budget."
            );

        } else {

            txtBudgetWarning.setText(
                    "You are within your monthly budget."
            );

            resetNotificationStatus();

        }

    }

    // Prevent duplicate notifications

    private void checkAndShowNotification(
            int level,
            String message) {

        int previousLevel = preferences.getInt(
                "notificationLevel",
                0
        );

        if (previousLevel >= level) {
            return;
        }

        if (Build.VERSION.SDK_INT >= 33 &&
                checkSelfPermission(
                        android.Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{
                            android.Manifest.permission.POST_NOTIFICATIONS
                    },
                    NOTIFICATION_PERMISSION_CODE
            );

            return;
        }

        showBudgetNotification(message);

        preferences.edit()
                .putInt("notificationLevel", level)
                .apply();

    }

    // Show notification


    private void showBudgetNotification(String message) {

        // Check notification permission on Android 13+

        if (Build.VERSION.SDK_INT >= 33) {

            if (checkSelfPermission(
                    android.Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(
                        this,
                        new String[]{
                                android.Manifest.permission.POST_NOTIFICATIONS
                        },
                        NOTIFICATION_PERMISSION_CODE
                );

                return;
            }
        }

        try {

            NotificationCompat.Builder builder =
                    new NotificationCompat.Builder(
                            this,
                            CHANNEL_ID
                    )
                            .setSmallIcon(
                                    R.drawable.ic_launcher_foreground
                            )
                            .setContentTitle(
                                    "Smart Expense Tracker"
                            )
                            .setContentText(message)
                            .setStyle(
                                    new NotificationCompat.BigTextStyle()
                                            .bigText(message)
                            )
                            .setPriority(
                                    NotificationCompat.PRIORITY_HIGH
                            )
                            .setAutoCancel(true);

            NotificationManagerCompat.from(this)
                    .notify(NOTIFICATION_ID, builder.build());

        } catch (SecurityException e) {

            Toast.makeText(
                    this,
                    "Notification permission is required.",
                    Toast.LENGTH_SHORT
            ).show();

        }

    }


    // Reset notification status when spending goes below 80%

    private void resetNotificationStatus() {

        preferences.edit()
                .putInt("notificationLevel", 0)
                .apply();

    }

}
