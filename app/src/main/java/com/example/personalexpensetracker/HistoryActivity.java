package com.example.personalexpensetracker;

import android.os.Bundle;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.app.AlertDialog;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    DatabaseHelper dbHelper;
    ListView listHistory;
    TextView txtEmptyHistory;

    Button btnAll, btnIncome, btnExpense;

    ArrayList<Transaction> transactions = new ArrayList<>();
    ArrayList<Transaction> filteredTransactions = new ArrayList<>();

    TransactionAdapter adapter;

    String currentFilter = "ALL";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        dbHelper = new DatabaseHelper(this);

        listHistory = findViewById(R.id.listHistory);
        txtEmptyHistory = findViewById(R.id.txtEmptyHistory);

        btnAll = findViewById(R.id.btnAll);
        btnIncome = findViewById(R.id.btnIncome);
        btnExpense = findViewById(R.id.btnExpense);

        adapter = new TransactionAdapter();
        listHistory.setAdapter(adapter);

        btnAll.setOnClickListener(v -> setFilter("ALL"));

        btnIncome.setOnClickListener(v -> setFilter("INCOME"));

        btnExpense.setOnClickListener(v -> setFilter("EXPENSE"));

        loadHistory();
    }

    private void loadHistory() {

        transactions.clear();

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM transactions ORDER BY id DESC",
                null
        );

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(
                        cursor.getColumnIndexOrThrow("id"));

                String type = cursor.getString(
                        cursor.getColumnIndexOrThrow("type"));

                double amount = cursor.getDouble(
                        cursor.getColumnIndexOrThrow("amount"));

                String category = cursor.getString(
                        cursor.getColumnIndexOrThrow("category"));

                String description = cursor.getString(
                        cursor.getColumnIndexOrThrow("description"));

                String date = cursor.getString(
                        cursor.getColumnIndexOrThrow("date"));

                transactions.add(new Transaction(
                        id, type, amount, category, description, date
                ));

            } while (cursor.moveToNext());
        }

        cursor.close();

        applyFilter();
    }

    private void setFilter(String filter) {

        currentFilter = filter;

        updateFilterButtonStyles();

        applyFilter();
    }

    private void applyFilter() {

        filteredTransactions.clear();

        for (Transaction item : transactions) {

            if (currentFilter.equals("ALL")
                    || item.type.equalsIgnoreCase(currentFilter)) {

                filteredTransactions.add(item);
            }
        }

        if (filteredTransactions.isEmpty()) {

            txtEmptyHistory.setVisibility(View.VISIBLE);
            listHistory.setVisibility(View.GONE);

            if (currentFilter.equals("ALL")) {
                txtEmptyHistory.setText(
                        "No transactions available yet.");
            } else if (currentFilter.equals("INCOME")) {
                txtEmptyHistory.setText(
                        "No income transactions found.");
            } else {
                txtEmptyHistory.setText(
                        "No expense transactions found.");
            }

        } else {

            txtEmptyHistory.setVisibility(View.GONE);
            listHistory.setVisibility(View.VISIBLE);
        }

        adapter.notifyDataSetChanged();
    }

    private void updateFilterButtonStyles() {

        int selectedColor;
        int unselectedColor = Color.rgb(226, 232, 240);

        btnAll.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                        currentFilter.equals("ALL")
                                ? Color.rgb(37, 99, 235)
                                : unselectedColor));

        btnIncome.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                        currentFilter.equals("INCOME")
                                ? Color.rgb(22, 163, 74)
                                : unselectedColor));

        btnExpense.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                        currentFilter.equals("EXPENSE")
                                ? Color.rgb(220, 38, 38)
                                : unselectedColor));

        btnAll.setTextColor(
                currentFilter.equals("ALL")
                        ? Color.WHITE : Color.DKGRAY);

        btnIncome.setTextColor(
                currentFilter.equals("INCOME")
                        ? Color.WHITE : Color.DKGRAY);

        btnExpense.setTextColor(
                currentFilter.equals("EXPENSE")
                        ? Color.WHITE : Color.DKGRAY);
    }

    private class Transaction {

        int id;
        String type;
        double amount;
        String category;
        String description;
        String date;

        Transaction(int id, String type, double amount,
                    String category, String description, String date) {

            this.id = id;
            this.type = type;
            this.amount = amount;
            this.category = category;
            this.description = description;
            this.date = date;
        }
    }

    private class TransactionAdapter extends BaseAdapter {

        @Override
        public int getCount() {
            return filteredTransactions.size();
        }

        @Override
        public Object getItem(int position) {
            return filteredTransactions.get(position);
        }

        @Override
        public long getItemId(int position) {
            return filteredTransactions.get(position).id;
        }

        private TextView createText(String value, int size, int color) {

            TextView text = new TextView(HistoryActivity.this);

            text.setText(value);
            text.setTextSize(size);
            text.setTextColor(color);
            text.setPadding(0, 6, 0, 6);

            return text;
        }

        @Override
        public View getView(int position, View convertView,
                            ViewGroup parent) {

            Transaction item = filteredTransactions.get(position);

            int amountColor = item.type.equalsIgnoreCase("INCOME")
                    ? Color.rgb(22, 163, 74)
                    : Color.rgb(220, 38, 38);

            LinearLayout card = new LinearLayout(
                    HistoryActivity.this);

            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(22, 18, 22, 18);

            GradientDrawable background = new GradientDrawable();
            background.setColor(Color.WHITE);
            background.setCornerRadius(22);
            background.setStroke(2, Color.rgb(230, 230, 230));

            card.setBackground(background);

            TextView type = createText(
                    item.type, 17, Color.DKGRAY);

            type.setTypeface(null, Typeface.BOLD);

            TextView amount = createText(
                    (item.type.equalsIgnoreCase("INCOME") ? "+ " : "- ")
                            + String.format(Locale.getDefault(),
                            "₹%,.2f", item.amount),
                    23, amountColor);

            amount.setTypeface(null, Typeface.BOLD);

            TextView category = createText(
                    "Category: " + item.category,
                    15, Color.DKGRAY);

            TextView description = createText(
                    "Description: " + item.description,
                    15, Color.DKGRAY);

            String formattedDate;

            try {
                long timestamp = Long.parseLong(item.date);

                formattedDate = new SimpleDateFormat(
                        "dd MMM yyyy, hh:mm a",
                        Locale.getDefault()
                ).format(new Date(timestamp));

            } catch (Exception e) {
                formattedDate = item.date;
            }

            TextView date = createText(
                    "Date: " + formattedDate,
                    13, Color.GRAY);

            Button editButton = new Button(
                    HistoryActivity.this);

            editButton.setText("Edit");
            editButton.setTextColor(Color.WHITE);
            editButton.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(
                            Color.rgb(37, 99, 235)));

            editButton.setOnClickListener(v -> {
                showEditDialog(item);
            });

            Button deleteButton = new Button(
                    HistoryActivity.this);

            deleteButton.setText("Delete");
            deleteButton.setTextColor(Color.WHITE);
            deleteButton.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(
                            Color.rgb(220, 38, 38)));

            deleteButton.setOnClickListener(v -> {
                showDeleteConfirmation(item);
            });

            LinearLayout buttonLayout = new LinearLayout(
                    HistoryActivity.this);

            buttonLayout.setOrientation(LinearLayout.HORIZONTAL);

            LinearLayout.LayoutParams buttonParams =
                    new LinearLayout.LayoutParams(
                            0,
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            1
                    );

            buttonParams.setMargins(4, 4, 4, 4);

            buttonLayout.addView(editButton, buttonParams);
            buttonLayout.addView(deleteButton, buttonParams);

            card.addView(type);
            card.addView(amount);
            card.addView(category);
            card.addView(description);
            card.addView(date);
            card.addView(buttonLayout);

            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                    );

            params.setMargins(0, 8, 0, 12);

            card.setLayoutParams(params);

            return card;
        }
    }

    private void showEditDialog(Transaction item) {

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(30, 10, 30, 10);

        Spinner typeSpinner = new Spinner(this);

        String[] types = {"INCOME", "EXPENSE"};

        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                types
        );

        typeAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);

        typeSpinner.setAdapter(typeAdapter);

        if (item.type.equalsIgnoreCase("EXPENSE")) {
            typeSpinner.setSelection(1);
        } else {
            typeSpinner.setSelection(0);
        }

        EditText amountInput = new EditText(this);
        amountInput.setHint("Enter amount");
        amountInput.setInputType(
                InputType.TYPE_CLASS_NUMBER |
                        InputType.TYPE_NUMBER_FLAG_DECIMAL
        );
        amountInput.setText(String.valueOf(item.amount));

        EditText categoryInput = new EditText(this);
        categoryInput.setHint("Enter category");
        categoryInput.setText(item.category);

        EditText descriptionInput = new EditText(this);
        descriptionInput.setHint("Enter description");
        descriptionInput.setText(item.description);

        layout.addView(typeSpinner);
        layout.addView(amountInput);
        layout.addView(categoryInput);
        layout.addView(descriptionInput);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Edit Transaction")
                .setView(layout)
                .setPositiveButton("Save Changes", null)
                .setNegativeButton("Cancel", null)
                .create();

        dialog.setOnShowListener(d -> {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(v -> {

                        String amountText =
                                amountInput.getText().toString().trim();

                        String category =
                                categoryInput.getText().toString().trim();

                        String description =
                                descriptionInput.getText().toString().trim();

                        if (amountText.isEmpty()) {
                            amountInput.setError("Enter amount");
                            return;
                        }

                        double amount;

                        try {
                            amount = Double.parseDouble(amountText);
                        } catch (NumberFormatException e) {
                            amountInput.setError("Enter a valid amount");
                            return;
                        }

                        if (amount <= 0) {
                            amountInput.setError(
                                    "Amount must be greater than zero");
                            return;
                        }

                        if (category.isEmpty()) {
                            categoryInput.setError("Enter category");
                            return;
                        }

                        String type =
                                typeSpinner.getSelectedItem().toString();

                        boolean updated = dbHelper.updateTransaction(
                                item.id,
                                type,
                                amount,
                                category,
                                description
                        );

                        if (updated) {

                            Toast.makeText(
                                    this,
                                    "Transaction updated successfully!",
                                    Toast.LENGTH_SHORT
                            ).show();

                            dialog.dismiss();
                            loadHistory();

                        } else {

                            Toast.makeText(
                                    this,
                                    "Unable to update transaction",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    });
        });

        dialog.show();
    }

    private void showDeleteConfirmation(Transaction item) {

        new AlertDialog.Builder(this)
                .setTitle("Delete Transaction")
                .setMessage(
                        "Are you sure you want to delete this transaction?"
                )
                .setPositiveButton("Delete", (dialog, which) -> {

                    boolean deleted =
                            dbHelper.deleteTransaction(item.id);

                    if (deleted) {

                        Toast.makeText(
                                this,
                                "Transaction deleted successfully!",
                                Toast.LENGTH_SHORT
                        ).show();

                        loadHistory();

                    } else {

                        Toast.makeText(
                                this,
                                "Unable to delete transaction",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}