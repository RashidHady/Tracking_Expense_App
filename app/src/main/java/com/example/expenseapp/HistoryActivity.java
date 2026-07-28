package com.example.expenseapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private LinearLayout historyContainer;
    private EditText searchBar;
    private String selectedType;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        dbHelper = new DatabaseHelper(this);
        historyContainer = findViewById(R.id.historyContainer);
        searchBar = findViewById(R.id.searchBar);

        findViewById(R.id.backBtn).setOnClickListener(v -> finish());
        findViewById(R.id.filterBtn).setOnClickListener(v -> changeFilter());
        searchBar.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                loadTransactions();
            }
            @Override public void afterTextChanged(Editable s) { }
        });

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setSelectedItemId(R.id.nav_history);

        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                Intent intent = new Intent(HistoryActivity.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                return true;
            } else if (itemId == R.id.nav_tips) {
                startActivity(new Intent(HistoryActivity.this, TipsActivity.class));
                return true;
            } else if (itemId == R.id.nav_add_expense) {
                startActivity(new Intent(HistoryActivity.this, AddExpenseActivity.class));
                return true;
            } else if (itemId == R.id.nav_add_income) {
                startActivity(new Intent(HistoryActivity.this, AddIncomeActivity.class));
                return true;
            }
            return itemId == R.id.nav_history;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (dbHelper != null) {
            loadTransactions();
        }
    }

    private void changeFilter() {
        if (selectedType == null) {
            selectedType = TransactionContract.TransactionEntry.TYPE_EXPENSE;
            Toast.makeText(this, "Showing expenses", Toast.LENGTH_SHORT).show();
        } else if (TransactionContract.TransactionEntry.TYPE_EXPENSE.equals(selectedType)) {
            selectedType = TransactionContract.TransactionEntry.TYPE_INCOME;
            Toast.makeText(this, "Showing income", Toast.LENGTH_SHORT).show();
        } else {
            selectedType = null;
            Toast.makeText(this, "Showing all transactions", Toast.LENGTH_SHORT).show();
        }
        loadTransactions();
    }

    private void loadTransactions() {
        String search = searchBar.getText().toString();
        List<Transaction> transactions = dbHelper.getTransactions(
                sessionManager.getUserId(), search, selectedType);

        historyContainer.removeAllViews();
        if (transactions.isEmpty()) {
            TextView emptyView = new TextView(this);
            emptyView.setText(R.string.no_transactions);
            emptyView.setTextSize(16);
            emptyView.setGravity(android.view.Gravity.CENTER);
            int padding = (int) (32 * getResources().getDisplayMetrics().density);
            emptyView.setPadding(padding, padding, padding, padding);
            historyContainer.addView(emptyView);
            return;
        }

        LayoutInflater inflater = LayoutInflater.from(this);
        for (Transaction transaction : transactions) {
            View item = inflater.inflate(R.layout.item_history, historyContainer, false);
            bindTransaction(item, transaction);
            item.setOnClickListener(v -> editTransaction(transaction));
            item.setOnLongClickListener(v -> {
                confirmDelete(transaction);
                return true;
            });
            historyContainer.addView(item);
        }
    }

    private void editTransaction(Transaction transaction) {
        Class<?> activityClass = TransactionContract.TransactionEntry.TYPE_INCOME
                .equals(transaction.getType())
                ? AddIncomeActivity.class : AddExpenseActivity.class;
        Intent intent = new Intent(this, activityClass);
        intent.putExtra(AddExpenseActivity.EXTRA_TRANSACTION_ID, transaction.getId());
        startActivity(intent);
    }

    private void confirmDelete(Transaction transaction) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_transaction)
                .setMessage(getString(R.string.delete_transaction_question, transaction.getTitle()))
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    if (dbHelper.deleteTransaction(transaction.getId(),
                            sessionManager.getUserId())) {
                        Toast.makeText(this, R.string.transaction_deleted,
                                Toast.LENGTH_SHORT).show();
                        loadTransactions();
                    }
                })
                .show();
    }

    private void bindTransaction(View item, Transaction transaction) {
        ImageView icon = item.findViewById(R.id.itemIcon);
        TextView name = item.findViewById(R.id.itemName);
        TextView date = item.findViewById(R.id.itemDate);
        TextView amount = item.findViewById(R.id.itemAmount);

        boolean isIncome = TransactionContract.TransactionEntry.TYPE_INCOME
                .equals(transaction.getType());
        name.setText(transaction.getTitle());
        date.setText(formatDateAndLocation(transaction));
        amount.setText(getString(isIncome ? R.string.income_amount : R.string.expense_amount,
                formatNumber(transaction.getAmount())));
        amount.setTextColor(ContextCompat.getColor(this,
                isIncome ? R.color.income_green : R.color.expense_red));

        if (isIncome) {
            icon.setImageResource(R.drawable.ic_salary);
            icon.setBackgroundResource(R.drawable.bg_icon_salary);
        } else {
            setExpenseIcon(icon, transaction.getTitle());
        }
    }

    private void setExpenseIcon(ImageView icon, String title) {
        String lowerTitle = title.toLowerCase(Locale.US);
        if (lowerTitle.contains("food") || lowerTitle.contains("meal")) {
            icon.setImageResource(R.drawable.ic_food);
            icon.setBackgroundResource(R.drawable.bg_icon_food);
        } else if (lowerTitle.contains("transport") || lowerTitle.contains("bus") ||
                lowerTitle.contains("fuel")) {
            icon.setImageResource(R.drawable.ic_transport);
            icon.setBackgroundResource(R.drawable.bg_icon_transport);
        } else {
            icon.setImageResource(R.drawable.ic_shopping);
            icon.setBackgroundResource(R.drawable.bg_icon_shopping);
        }
    }

    private String formatDateAndLocation(Transaction transaction) {
        String displayDate = transaction.getDate();
        try {
            Date parsed = new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(transaction.getDate());
            if (parsed != null) {
                displayDate = new SimpleDateFormat("dd MMM yyyy", Locale.US).format(parsed);
            }
        } catch (ParseException ignored) {
            // Keep the stored value if it cannot be parsed.
        }
        if (transaction.getLocation() != null && !transaction.getLocation().isEmpty()) {
            displayDate += " • " + transaction.getLocation();
        }
        return displayDate;
    }

    private String formatNumber(double amount) {
        NumberFormat format = NumberFormat.getNumberInstance(Locale.US);
        format.setMinimumFractionDigits(0);
        format.setMaximumFractionDigits(2);
        return format.format(amount);
    }

    @Override
    protected void onDestroy() {
        if (dbHelper != null) {
            dbHelper.close();
        }
        super.onDestroy();
    }
}
