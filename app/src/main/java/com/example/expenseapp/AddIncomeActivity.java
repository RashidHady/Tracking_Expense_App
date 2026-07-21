package com.example.expenseapp;

import android.content.Intent;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class AddIncomeActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private EditText sourceEt;
    private EditText amountEt;
    private EditText dateEt;
    private EditText locationEt;
    private EditText notesEt;
    private final Calendar selectedDate = Calendar.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_income);

        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        dbHelper = new DatabaseHelper(this);
        sourceEt = findViewById(R.id.sourceEt);
        amountEt = findViewById(R.id.amountEt);
        dateEt = findViewById(R.id.dateEt);
        locationEt = findViewById(R.id.locationEt);
        notesEt = findViewById(R.id.notesEt);
        updateDateText();

        ImageView backBtn = findViewById(R.id.backBtn);
        Button saveButton = findViewById(R.id.saveButton);
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);

        bottomNav.setSelectedItemId(R.id.nav_add_income);

        backBtn.setOnClickListener(v -> finish());

        saveButton.setOnClickListener(v -> saveIncome());
        findViewById(R.id.saveIcon).setOnClickListener(v -> saveIncome());
        dateEt.setOnClickListener(v -> showDatePicker());
        findViewById(R.id.targetBtn).setOnClickListener(v -> locationEt.requestFocus());

        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                Intent intent = new Intent(AddIncomeActivity.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                return true;
            } else if (itemId == R.id.nav_history) {
                startActivity(new Intent(AddIncomeActivity.this, HistoryActivity.class));
                return true;
            } else if (itemId == R.id.nav_tips) {
                startActivity(new Intent(AddIncomeActivity.this, TipsActivity.class));
                return true;
            } else if (itemId == R.id.nav_add_expense) {
                startActivity(new Intent(AddIncomeActivity.this, AddExpenseActivity.class));
                return true;
            }
            return itemId == R.id.nav_add_income;
        });
    }

    private void showDatePicker() {
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            selectedDate.set(year, month, dayOfMonth);
            updateDateText();
        }, selectedDate.get(Calendar.YEAR), selectedDate.get(Calendar.MONTH),
                selectedDate.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void updateDateText() {
        dateEt.setText(new SimpleDateFormat("dd MMM yyyy", Locale.US)
                .format(selectedDate.getTime()));
    }

    private void saveIncome() {
        String source = sourceEt.getText().toString().trim();
        String amountText = amountEt.getText().toString().trim();
        if (source.isEmpty()) {
            sourceEt.setError("Enter an income source");
            sourceEt.requestFocus();
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountText);
        } catch (NumberFormatException exception) {
            amountEt.setError("Enter a valid amount");
            amountEt.requestFocus();
            return;
        }
        if (amount <= 0) {
            amountEt.setError("Amount must be greater than zero");
            amountEt.requestFocus();
            return;
        }

        String databaseDate = new SimpleDateFormat("yyyy-MM-dd", Locale.US)
                .format(selectedDate.getTime());
        Transaction transaction = new Transaction(
                sessionManager.getUserId(),
                TransactionContract.TransactionEntry.TYPE_INCOME,
                source,
                amount,
                databaseDate,
                locationEt.getText().toString().trim(),
                notesEt.getText().toString().trim());

        if (dbHelper.insertTransaction(transaction) == -1) {
            Toast.makeText(this, "Could not save income", Toast.LENGTH_SHORT).show();
            return;
        }
        Toast.makeText(this, "Income saved successfully", Toast.LENGTH_SHORT).show();
        finish();
    }

    @Override
    protected void onDestroy() {
        if (dbHelper != null) {
            dbHelper.close();
        }
        super.onDestroy();
    }
}
