package com.example.personalexpensetracker;

import android.os.Bundle;
import android.content.Intent;
import android.content.SharedPreferences;
import android.text.InputType;
import android.graphics.Color;
import android.content.res.ColorStateList;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ProgressBar;
import android.database.Cursor;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import java.util.Locale;
import java.util.Calendar;

public class MainActivity extends AppCompatActivity {

    TextView txtBalance, txtIncome, txtExpense;

    TextView txtBudgetLimit, txtBudgetSpent;
    TextView txtBudgetRemaining, txtBudgetPercentage;

    ProgressBar progressBudget;

    DatabaseHelper databaseHelper;

    double income = 0;
    double expense = 0;

    private static final String PREFS_NAME = "ThemePrefs";
    private static final String DARK_MODE = "dark_mode";

    private static final String BUDGET_PREFS = "BudgetPrefs";

    private static final String BALANCE_PREFS = "BalancePrefs";

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        SharedPreferences preferences =
                getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        boolean isDark =
                preferences.getBoolean(DARK_MODE, false);

        AppCompatDelegate.setDefaultNightMode(
                isDark
                        ? AppCompatDelegate.MODE_NIGHT_YES
                        : AppCompatDelegate.MODE_NIGHT_NO
        );

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        databaseHelper = new DatabaseHelper(this);

        txtBalance = findViewById(R.id.txtBalance);
        txtIncome = findViewById(R.id.txtIncome);
        txtExpense = findViewById(R.id.txtExpense);

        txtBudgetLimit = findViewById(R.id.txtBudgetLimit);
        txtBudgetSpent = findViewById(R.id.txtBudgetSpent);
        txtBudgetRemaining = findViewById(R.id.txtBudgetRemaining);
        txtBudgetPercentage = findViewById(R.id.txtBudgetPercentage);

        progressBudget = findViewById(R.id.progressBudget);

        Button btnAddExpense = findViewById(R.id.btnAddExpense);
        Button btnAddIncome = findViewById(R.id.btnAddIncome);
        Button btnViewHistory = findViewById(R.id.btnViewHistory);
        Button btnAnalytics = findViewById(R.id.btnAnalytics);
        Button btnTheme = findViewById(R.id.btnTheme);
        Button btnSetBudget = findViewById(R.id.btnSetBudget);
        Button btnSetBalance = findViewById(R.id.btnSetBalance);

        // App Lock Button
        Button btnAppLock = findViewById(R.id.btnAppLock);

        updateThemeButton();

        btnTheme.setOnClickListener(v -> toggleTheme());

        btnSetBalance.setOnClickListener(v ->
                showOpeningBalanceDialog());

        updateDashboard();
        updateBudget();

        btnAddExpense.setOnClickListener(v ->
                showTransactionDialog(false));

        btnAddIncome.setOnClickListener(v ->
                showTransactionDialog(true));

        btnViewHistory.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    HistoryActivity.class
            );
            startActivity(intent);
        });

        btnAnalytics.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    AnalyticsActivity.class
            );
            startActivity(intent);
        });

        btnSetBudget.setOnClickListener(v ->
                showBudgetDialog());

        // Open App Lock Screen
        btnAppLock.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    LockActivity.class
            );
            startActivity(intent);
        });
    }

    // Dark Mode

    private void toggleTheme() {

        SharedPreferences preferences =
                getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        boolean currentMode =
                preferences.getBoolean(DARK_MODE, false);

        boolean newMode = !currentMode;

        preferences.edit()
                .putBoolean(DARK_MODE, newMode)
                .apply();

        AppCompatDelegate.setDefaultNightMode(
                newMode
                        ? AppCompatDelegate.MODE_NIGHT_YES
                        : AppCompatDelegate.MODE_NIGHT_NO
        );
    }

    private void updateThemeButton() {

        SharedPreferences preferences =
                getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        boolean isDark =
                preferences.getBoolean(DARK_MODE, false);

        Button btnTheme = findViewById(R.id.btnTheme);

        btnTheme.setText(
                isDark
                        ? "Switch to Light Mode ☀️"
                        : "Switch to Dark Mode 🌙"
        );
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (databaseHelper != null) {
            updateDashboard();
            updateBudget();
        }
    }

    // Total Balance and Dashboard

    private void updateDashboard() {

        income = databaseHelper.getTotal("INCOME");
        expense = databaseHelper.getTotal("EXPENSE");

        SharedPreferences preferences =
                getSharedPreferences(BALANCE_PREFS, MODE_PRIVATE);

        boolean isOpeningBalanceSet =
                preferences.getBoolean("has_opening_balance", false);

        double balance;

        if (isOpeningBalanceSet) {

            double openingBalance = Double.longBitsToDouble(
                    preferences.getLong("opening_balance", 0)
            );

            double baselineIncome = Double.longBitsToDouble(
                    preferences.getLong("baseline_income", 0)
            );

            double baselineExpense = Double.longBitsToDouble(
                    preferences.getLong("baseline_expense", 0)
            );

            balance = openingBalance
                    + (income - baselineIncome)
                    - (expense - baselineExpense);

        } else {

            balance = income - expense;
        }

        txtBalance.setText(String.format(
                Locale.getDefault(),
                "₹%,.2f",
                balance
        ));

        txtIncome.setText(String.format(
                Locale.getDefault(),
                "₹%,.2f",
                income
        ));

        txtExpense.setText(String.format(
                Locale.getDefault(),
                "₹%,.2f",
                expense
        ));
    }

    // Set Opening Balance

    private void showOpeningBalanceDialog() {

        EditText balanceInput = new EditText(this);

        balanceInput.setHint("Enter your actual balance");

        balanceInput.setInputType(
                InputType.TYPE_CLASS_NUMBER |
                        InputType.TYPE_NUMBER_FLAG_DECIMAL
        );

        SharedPreferences preferences =
                getSharedPreferences(BALANCE_PREFS, MODE_PRIVATE);

        boolean alreadySet =
                preferences.getBoolean("has_opening_balance", false);

        if (alreadySet) {

            double currentBalance = Double.longBitsToDouble(
                    preferences.getLong("opening_balance", 0)
            );

            balanceInput.setText(String.valueOf(currentBalance));
        }

        LinearLayout layout = new LinearLayout(this);

        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 10);

        layout.addView(balanceInput);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Set Your Opening Balance")
                .setMessage("Enter the actual money you currently have.")
                .setView(layout)
                .setPositiveButton("Save", null)
                .setNegativeButton("Cancel", null)
                .create();

        dialog.setOnShowListener(d -> {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(v -> {

                        String value =
                                balanceInput.getText().toString().trim();

                        if (value.isEmpty()) {

                            balanceInput.setError(
                                    "Enter your balance"
                            );

                            return;
                        }

                        double amount;

                        try {

                            amount = Double.parseDouble(value);

                        } catch (NumberFormatException e) {

                            balanceInput.setError(
                                    "Enter a valid amount"
                            );

                            return;
                        }

                        if (!Double.isFinite(amount) || amount < 0) {

                            balanceInput.setError(
                                    "Enter a valid non-negative amount"
                            );

                            return;
                        }

                        double currentIncome =
                                databaseHelper.getTotal("INCOME");

                        double currentExpense =
                                databaseHelper.getTotal("EXPENSE");

                        preferences.edit()

                                .putBoolean(
                                        "has_opening_balance",
                                        true
                                )

                                .putLong(
                                        "opening_balance",
                                        Double.doubleToLongBits(amount)
                                )

                                .putLong(
                                        "baseline_income",
                                        Double.doubleToLongBits(currentIncome)
                                )

                                .putLong(
                                        "baseline_expense",
                                        Double.doubleToLongBits(currentExpense)
                                )

                                .apply();

                        updateDashboard();

                        Toast.makeText(
                                this,
                                "Opening balance saved successfully!",
                                Toast.LENGTH_SHORT
                        ).show();

                        dialog.dismiss();
                    });
        });

        dialog.show();
    }

    // Monthly Budget Key

    private String getCurrentMonthKey() {

        Calendar calendar = Calendar.getInstance();

        return String.format(
                Locale.US,
                "%04d-%02d",
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH) + 1
        );
    }

    private double getMonthlyBudget() {

        SharedPreferences preferences =
                getSharedPreferences(BUDGET_PREFS, MODE_PRIVATE);

        return Double.longBitsToDouble(
                preferences.getLong(
                        "budget_" + getCurrentMonthKey(),
                        Double.doubleToLongBits(0)
                )
        );
    }

    private void saveMonthlyBudget(double amount) {

        SharedPreferences preferences =
                getSharedPreferences(BUDGET_PREFS, MODE_PRIVATE);

        preferences.edit()
                .putLong(
                        "budget_" + getCurrentMonthKey(),
                        Double.doubleToLongBits(amount)
                )
                .apply();
    }

    // Current Month Expenses

    private double getCurrentMonthExpenses() {

        double total = 0;

        Calendar currentCalendar = Calendar.getInstance();

        int currentMonth =
                currentCalendar.get(Calendar.MONTH);

        int currentYear =
                currentCalendar.get(Calendar.YEAR);

        Cursor cursor = databaseHelper.getAllTransactions();

        try {

            if (cursor.moveToFirst()) {

                do {

                    String type =
                            cursor.getString(
                                    cursor.getColumnIndexOrThrow("type")
                            );

                    String date =
                            cursor.getString(
                                    cursor.getColumnIndexOrThrow("date")
                            );

                    double amount =
                            cursor.getDouble(
                                    cursor.getColumnIndexOrThrow("amount")
                            );

                    if (!"EXPENSE".equalsIgnoreCase(type)
                            || date == null) {
                        continue;
                    }

                    try {

                        long timestamp = Long.parseLong(date);

                        Calendar transactionCalendar =
                                Calendar.getInstance();

                        transactionCalendar.setTimeInMillis(timestamp);

                        if (transactionCalendar.get(Calendar.MONTH)
                                == currentMonth
                                && transactionCalendar.get(Calendar.YEAR)
                                == currentYear) {

                            total += amount;
                        }

                    } catch (NumberFormatException e) {
                        // Ignore invalid transaction dates
                    }

                } while (cursor.moveToNext());
            }

        } finally {
            cursor.close();
        }

        return total;
    }

    // Update Monthly Budget

    private void updateBudget() {

        double budget = getMonthlyBudget();

        double spent = getCurrentMonthExpenses();

        double remaining = budget - spent;

        txtBudgetLimit.setText(String.format(
                Locale.getDefault(),
                "Monthly Limit: ₹%,.2f",
                budget
        ));

        txtBudgetSpent.setText(String.format(
                Locale.getDefault(),
                "Total Spent: ₹%,.2f",
                spent
        ));

        txtBudgetRemaining.setText(String.format(
                Locale.getDefault(),
                "Remaining: ₹%,.2f",
                remaining
        ));

        if (budget <= 0) {

            progressBudget.setProgress(0);

            txtBudgetPercentage.setText(
                    "Set your monthly budget to start tracking."
            );

            progressBudget.setProgressTintList(
                    ColorStateList.valueOf(Color.GRAY)
            );

            return;
        }

        int percentage = (int) Math.min(
                100,
                Math.round((spent / budget) * 100)
        );

        progressBudget.setProgress(percentage);

        txtBudgetPercentage.setText(
                percentage + "% used"
        );

        if (spent > budget) {

            txtBudgetRemaining.setText(String.format(
                    Locale.getDefault(),
                    "Exceeded by: ₹%,.2f",
                    Math.abs(remaining)
            ));

            txtBudgetRemaining.setTextColor(Color.RED);

            txtBudgetPercentage.setText(
                    "⚠ Budget exceeded!"
            );

            progressBudget.setProgressTintList(
                    ColorStateList.valueOf(Color.RED)
            );

        } else {

            txtBudgetRemaining.setTextColor(
                    getColor(R.color.app_text_primary)
            );

            progressBudget.setProgressTintList(
                    ColorStateList.valueOf(
                            percentage >= 80
                                    ? Color.rgb(255, 152, 0)
                                    : Color.rgb(21, 155, 105)
                    )
            );

            if (percentage >= 80) {

                txtBudgetPercentage.setText(
                        percentage + "% used - Near budget limit!"
                );
            }
        }
    }

    // Set Monthly Budget Dialog

    private void showBudgetDialog() {

        EditText budgetInput = new EditText(this);

        budgetInput.setHint("Enter monthly budget");

        budgetInput.setInputType(
                InputType.TYPE_CLASS_NUMBER |
                        InputType.TYPE_NUMBER_FLAG_DECIMAL
        );

        double currentBudget = getMonthlyBudget();

        if (currentBudget > 0) {
            budgetInput.setText(String.valueOf(currentBudget));
        }

        LinearLayout layout = new LinearLayout(this);

        layout.setOrientation(LinearLayout.VERTICAL);

        layout.setPadding(40, 20, 40, 10);

        layout.addView(budgetInput);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Set Monthly Budget")
                .setView(layout)
                .setPositiveButton("Save", null)
                .setNegativeButton("Cancel", null)
                .create();

        dialog.setOnShowListener(d -> {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(v -> {

                        String budgetText =
                                budgetInput.getText().toString().trim();

                        if (budgetText.isEmpty()) {

                            budgetInput.setError(
                                    "Enter your budget"
                            );

                            return;
                        }

                        double amount;

                        try {
                            amount = Double.parseDouble(budgetText);
                        } catch (NumberFormatException e) {

                            budgetInput.setError(
                                    "Enter a valid amount"
                            );

                            return;
                        }

                        if (!Double.isFinite(amount) || amount <= 0) {

                            budgetInput.setError(
                                    "Budget must be greater than zero"
                            );

                            return;
                        }

                        saveMonthlyBudget(amount);

                        updateBudget();

                        Toast.makeText(
                                this,
                                "Monthly budget saved successfully!",
                                Toast.LENGTH_SHORT
                        ).show();

                        dialog.dismiss();
                    });
        });

        dialog.show();
    }

    // Add Income and Expense

    private void showTransactionDialog(boolean isIncome) {

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 10);

        EditText amountInput = new EditText(this);
        amountInput.setHint("Enter amount");
        amountInput.setInputType(
                InputType.TYPE_CLASS_NUMBER |
                        InputType.TYPE_NUMBER_FLAG_DECIMAL
        );

        layout.addView(amountInput);

        Spinner categorySpinner = new Spinner(this);

        String[] categories;

        if (isIncome) {

            categories = new String[]{
                    "Salary", "Business", "Allowance", "Other"
            };

        } else {

            categories = new String[]{
                    "Food", "Travel", "Shopping",
                    "Education", "Entertainment", "Other"
            };
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                categories
        );

        categorySpinner.setAdapter(adapter);
        layout.addView(categorySpinner);

        EditText descriptionInput = new EditText(this);
        descriptionInput.setHint("Enter description");

        layout.addView(descriptionInput);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(isIncome ? "Add Income" : "Add Expense")
                .setView(layout)
                .setPositiveButton("Save", null)
                .setNegativeButton("Cancel", null)
                .create();

        dialog.setOnShowListener(d -> {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(v -> {

                        String amountText =
                                amountInput.getText().toString().trim();

                        if (amountText.isEmpty()) {

                            amountInput.setError("Enter amount");

                            return;
                        }

                        double amount;

                        try {

                            amount = Double.parseDouble(amountText);

                        } catch (NumberFormatException e) {

                            amountInput.setError(
                                    "Enter a valid amount"
                            );

                            return;
                        }

                        if (!Double.isFinite(amount) || amount <= 0) {

                            amountInput.setError(
                                    "Enter a valid positive amount"
                            );

                            return;
                        }

                        String type =
                                isIncome ? "INCOME" : "EXPENSE";

                        String category =
                                categorySpinner.getSelectedItem().toString();

                        String description =
                                descriptionInput.getText().toString().trim();

                        boolean saved = databaseHelper.addTransaction(
                                type,
                                amount,
                                category,
                                description
                        );

                        if (saved) {

                            updateDashboard();
                            updateBudget();

                            String message = isIncome
                                    ? "Income saved successfully!"
                                    : "Expense saved successfully!";

                            Toast.makeText(
                                    this,
                                    message,
                                    Toast.LENGTH_SHORT
                            ).show();

                            dialog.dismiss();

                        } else {

                            Toast.makeText(
                                    this,
                                    "Unable to save transaction",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    });
        });

        dialog.show();
    }
}