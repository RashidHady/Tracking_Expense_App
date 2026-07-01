package com.example.expenseapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class AddExpenseActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_expense);

        ImageView backBtn = findViewById(R.id.backBtn);
        Button saveButton = findViewById(R.id.saveButton);
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);

        bottomNav.setSelectedItemId(R.id.nav_add_expense);

        backBtn.setOnClickListener(v -> finish());

        saveButton.setOnClickListener(v -> {
            Toast.makeText(this, "Expense Saved Successfully", Toast.LENGTH_SHORT).show();
            finish();
        });

        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                Intent intent = new Intent(AddExpenseActivity.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                return true;
            } else if (itemId == R.id.nav_history) {
                startActivity(new Intent(AddExpenseActivity.this, HistoryActivity.class));
                return true;
            } else if (itemId == R.id.nav_tips) {
                startActivity(new Intent(AddExpenseActivity.this, TipsActivity.class));
                return true;
            } else if (itemId == R.id.nav_add_income) {
                startActivity(new Intent(AddExpenseActivity.this, AddIncomeActivity.class));
                return true;
            }
            return itemId == R.id.nav_add_expense;
        });
    }
}