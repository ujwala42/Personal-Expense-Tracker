package com.example.personalexpensetracker;

import android.os.Bundle;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class AnalyticsActivity extends AppCompatActivity {

    DatabaseHelper dbHelper;

    Spinner spinnerMonth;

    TextView txtMonthlyIncome;
    TextView txtMonthlyExpense;
    TextView txtMonthlySavings;
    TextView txtAnalyticsMessage;

    PieChart pieExpenseChart;
    BarChart barMonthlyChart;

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

        pieExpenseChart = findViewById(R.id.pieExpenseChart);
        barMonthlyChart = findViewById(R.id.barMonthlyChart);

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
                android.R.layout.simple_spinner_dropdown_item);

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

        HashMap<String, Float> categoryExpenses = new HashMap<>();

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

                            if (type.equalsIgnoreCase("INCOME")) {
                                income += amount;

                            } else if (type.equalsIgnoreCase("EXPENSE")) {

                                expense += amount;

                                if (category == null || category.trim().isEmpty()) {
                                    category = "Other";
                                }

                                float previous =
                                        categoryExpenses.containsKey(category)
                                                ? categoryExpenses.get(category)
                                                : 0f;

                                categoryExpenses.put(
                                        category,
                                        previous + (float) amount
                                );
                            }
                        }

                    } catch (Exception e) {
                        // Skip invalid transaction dates.
                    }

                } while (cursor.moveToNext());
            }

        } finally {
            cursor.close();
        }

        double savings = income - expense;

        txtMonthlyIncome.setText(
                String.format(Locale.getDefault(), "₹%,.2f", income));

        txtMonthlyExpense.setText(
                String.format(Locale.getDefault(), "₹%,.2f", expense));

        txtMonthlySavings.setText(
                String.format(Locale.getDefault(), "₹%,.2f", savings));

        txtAnalyticsMessage.setText(
                "For the selected month:\n\n" +
                        "Total Income: ₹" + String.format(
                        Locale.getDefault(), "%,.2f", income) +
                        "\nTotal Expenses: ₹" + String.format(
                        Locale.getDefault(), "%,.2f", expense) +
                        "\nNet Savings: ₹" + String.format(
                        Locale.getDefault(), "%,.2f", savings)
        );

        setupPieChart(categoryExpenses);
        setupBarChart(income, expense);
    }

    private void setupPieChart(HashMap<String, Float> categoryExpenses) {

        ArrayList<PieEntry> entries = new ArrayList<>();

        for (Map.Entry<String, Float> item : categoryExpenses.entrySet()) {

            entries.add(new PieEntry(
                    item.getValue(),
                    item.getKey()
            ));
        }

        if (entries.isEmpty()) {

            pieExpenseChart.clear();
            pieExpenseChart.setNoDataText("No expenses for this month");
            pieExpenseChart.setNoDataTextColor(Color.GRAY);
            pieExpenseChart.invalidate();
            return;
        }

        PieDataSet dataSet = new PieDataSet(
                entries,
                "Expense Categories"
        );

        dataSet.setColors(
                Color.rgb(81, 70, 217),
                Color.rgb(21, 155, 105),
                Color.rgb(224, 82, 82),
                Color.rgb(255, 167, 38),
                Color.rgb(33, 150, 243),
                Color.rgb(156, 39, 176)
        );

        dataSet.setValueTextSize(12f);
        dataSet.setValueTextColor(Color.WHITE);
        dataSet.setSliceSpace(3f);

        PieData data = new PieData(dataSet);

        pieExpenseChart.setData(data);
        pieExpenseChart.setUsePercentValues(true);
        pieExpenseChart.getDescription().setEnabled(false);
        pieExpenseChart.setCenterText("Expenses");
        pieExpenseChart.setCenterTextSize(16f);
        pieExpenseChart.setDrawHoleEnabled(true);
        pieExpenseChart.setHoleRadius(45f);
        pieExpenseChart.getLegend().setEnabled(true);
        pieExpenseChart.animateY(800);
        pieExpenseChart.invalidate();
    }

    private void setupBarChart(double income, double expense) {

        ArrayList<BarEntry> entries = new ArrayList<>();

        entries.add(new BarEntry(0f, (float) income));
        entries.add(new BarEntry(1f, (float) expense));

        BarDataSet dataSet = new BarDataSet(
                entries,
                "Monthly Amount"
        );

        dataSet.setColors(
                Color.rgb(21, 155, 105),
                Color.rgb(224, 82, 82)
        );

        dataSet.setValueTextSize(12f);

        BarData data = new BarData(dataSet);
        data.setBarWidth(0.5f);

        barMonthlyChart.setData(data);

        barMonthlyChart.getDescription().setEnabled(false);

        barMonthlyChart.getXAxis().setValueFormatter(
                new IndexAxisValueFormatter(
                        new String[]{"Income", "Expenses"}
                )
        );

        barMonthlyChart.getXAxis().setGranularity(1f);
        barMonthlyChart.getXAxis().setGranularityEnabled(true);
        barMonthlyChart.getXAxis().setPosition(
                com.github.mikephil.charting.components.XAxis.XAxisPosition.BOTTOM
        );

        barMonthlyChart.getAxisRight().setEnabled(false);
        barMonthlyChart.getAxisLeft().setAxisMinimum(0f);

        barMonthlyChart.getLegend().setEnabled(false);

        barMonthlyChart.animateY(800);
        barMonthlyChart.invalidate();
    }
}