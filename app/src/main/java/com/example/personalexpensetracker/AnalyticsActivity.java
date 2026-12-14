package com.example.personalexpensetracker;

import android.os.Bundle;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public class AnalyticsActivity extends AppCompatActivity {

    DatabaseHelper dbHelper;

    Spinner spinnerMonth;

    TextView txtMonthlyIncome;
    TextView txtMonthlyExpense;
    TextView txtMonthlySavings;
    TextView txtAnalyticsMessage;

    LinearLayout chartContainer;
    LinearLayout categoryContainer;

    ArrayList<Calendar> monthList = new ArrayList<>();
    ArrayList<String> monthNames = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_analytics);

        dbHelper = new DatabaseHelper(this);

        spinnerMonth = findViewById(R.id.spinnerMonth);

        txtMonthlyIncome = findViewById(R.id.txtMonthlyIncome);
        txtMonthlyExpense = findViewById(R.id.txtMonthlyExpense);
        txtMonthlySavings = findViewById(R.id.txtMonthlySavings);
        txtAnalyticsMessage = findViewById(R.id.txtAnalyticsMessage);

        chartContainer = findViewById(R.id.chartContainer);
        categoryContainer = findViewById(R.id.categoryContainer);

        setupMonths();
    }

    private void setupMonths() {

        SimpleDateFormat formatter =
                new SimpleDateFormat("MMMM yyyy", Locale.getDefault());

        Calendar currentMonth = Calendar.getInstance();

        for (int i = 0; i < 12; i++) {

            Calendar month = (Calendar) currentMonth.clone();
            month.add(Calendar.MONTH, -i);

            monthList.add(month);
            monthNames.add(formatter.format(month.getTime()));
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                monthNames
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerMonth.setAdapter(adapter);

        spinnerMonth.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {

                        loadMonthlyAnalytics(monthList.get(position));
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                    }
                }
        );
    }

    private void loadMonthlyAnalytics(Calendar selectedMonth) {

        double income = 0;
        double expense = 0;

        LinkedHashMap<String, Double> categories =
                new LinkedHashMap<>();

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT type, amount, category, date FROM transactions",
                null
        );

        Calendar transactionDate = Calendar.getInstance();

        try {

            if (cursor.moveToFirst()) {

                do {

                    String type = cursor.getString(0);
                    double amount = cursor.getDouble(1);
                    String category = cursor.getString(2);
                    String date = cursor.getString(3);

                    try {

                        long timestamp = Long.parseLong(date);
                        transactionDate.setTimeInMillis(timestamp);

                        boolean sameMonth =
                                transactionDate.get(Calendar.MONTH)
                                        == selectedMonth.get(Calendar.MONTH)
                                        &&
                                        transactionDate.get(Calendar.YEAR)
                                                == selectedMonth.get(Calendar.YEAR);

                        if (sameMonth) {

                            if ("INCOME".equalsIgnoreCase(type)) {
                                income += amount;
                            }

                            else if ("EXPENSE".equalsIgnoreCase(type)) {

                                expense += amount;

                                if (category == null ||
                                        category.trim().isEmpty()) {
                                    category = "Other";
                                }

                                Double oldAmount = categories.get(category);

                                categories.put(
                                        category,
                                        (oldAmount == null ? 0 : oldAmount)
                                                + amount
                                );
                            }
                        }

                    } catch (Exception e) {
                        // Ignore invalid transaction dates.
                    }

                } while (cursor.moveToNext());
            }

        } finally {
            cursor.close();
        }

        double savings = income - expense;

        txtMonthlyIncome.setText(formatMoney(income));
        txtMonthlyExpense.setText(formatMoney(expense));
        txtMonthlySavings.setText(formatMoney(savings));

        txtAnalyticsMessage.setText(
                "Selected Month: " +
                        new SimpleDateFormat(
                                "MMMM yyyy",
                                Locale.getDefault()
                        ).format(selectedMonth.getTime()) +

                        "\n\nTotal Income: " + formatMoney(income) +

                        "\nTotal Expenses: " + formatMoney(expense) +

                        "\nNet Savings: " + formatMoney(savings)
        );

        showIncomeExpenseChart(income, expense);
        showCategoryChart(categories);
    }

    private String formatMoney(double amount) {

        return String.format(
                Locale.getDefault(),
                "₹%,.2f",
                amount
        );
    }

    // Income vs Expense chart
    private void showIncomeExpenseChart(
            double income,
            double expense) {

        chartContainer.removeAllViews();

        double maximum = Math.max(income, expense);

        if (maximum == 0) {
            addMessage(chartContainer, "No transactions for this month.");
            return;
        }

        addBarRow(
                chartContainer,
                "Income",
                income,
                maximum,
                Color.rgb(21, 155, 105)
        );

        addBarRow(
                chartContainer,
                "Expenses",
                expense,
                maximum,
                Color.rgb(224, 82, 82)
        );
    }

    // Category-wise expense chart
    private void showCategoryChart(
            LinkedHashMap<String, Double> categories) {

        categoryContainer.removeAllViews();

        if (categories.isEmpty()) {
            addMessage(
                    categoryContainer,
                    "No expenses recorded for this month."
            );
            return;
        }

        double maximum = 0;

        for (double amount : categories.values()) {
            maximum = Math.max(maximum, amount);
        }

        for (Map.Entry<String, Double> entry
                : categories.entrySet()) {

            addBarRow(
                    categoryContainer,
                    entry.getKey(),
                    entry.getValue(),
                    maximum,
                    Color.rgb(81, 70, 217)
            );
        }
    }

    // Creates a bar row
    private void addBarRow(
            LinearLayout container,
            String label,
            double amount,
            double maximum,
            int barColor) {

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);

        row.setPadding(0, dp(10), 0, dp(10));

        TextView title = new TextView(this);

        title.setText(
                label + "     " + formatMoney(amount)
        );

        title.setTextColor(Color.rgb(51, 65, 85));
        title.setTextSize(14);
        title.setPadding(0, 0, 0, dp(7));

        row.addView(title);

        // Background bar
        LinearLayout track = new LinearLayout(this);

        track.setOrientation(LinearLayout.HORIZONTAL);
        track.setBackgroundColor(Color.rgb(229, 231, 235));

        LinearLayout.LayoutParams trackParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(13)
                );

        track.setLayoutParams(trackParams);

        // Colored bar
        View fill = new View(this);
        fill.setBackgroundColor(barColor);

        track.addView(fill);

        row.addView(track);

        container.addView(row);

        // Set bar width according to actual amount
        track.post(() -> {

            int totalWidth = track.getWidth();

            if (totalWidth > 0 && maximum > 0) {

                float ratio = (float) (amount / maximum);

                int barWidth = Math.max(
                        amount > 0 ? dp(3) : 0,
                        (int) (totalWidth * ratio)
                );

                barWidth = Math.min(barWidth, totalWidth);

                LinearLayout.LayoutParams params =
                        new LinearLayout.LayoutParams(
                                barWidth,
                                LinearLayout.LayoutParams.MATCH_PARENT
                        );

                fill.setLayoutParams(params);
            }
        });
    }

    private void addMessage(
            LinearLayout container,
            String message) {

        TextView text = new TextView(this);

        text.setText(message);
        text.setTextColor(Color.GRAY);
        text.setTextSize(14);
        text.setGravity(Gravity.CENTER);
        text.setPadding(10, dp(20), 10, dp(20));

        container.addView(text);
    }

    private int dp(int value) {

        return (int) (
                value * getResources()
                        .getDisplayMetrics().density
        );
    }
}