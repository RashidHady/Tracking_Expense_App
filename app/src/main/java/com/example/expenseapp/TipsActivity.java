package com.example.expenseapp;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class TipsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tips);

        findViewById(R.id.backBtn).setOnClickListener(v -> onBackPressed());

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setSelectedItemId(R.id.nav_tips);

        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                Intent intent = new Intent(TipsActivity.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                return true;
            } else if (itemId == R.id.nav_history) {
                Intent intent = new Intent(TipsActivity.this, HistoryActivity.class);
                startActivity(intent);
                return true;
            } else if (itemId == R.id.nav_add_expense) {
                Intent intent = new Intent(TipsActivity.this, AddExpenseActivity.class);
                startActivity(intent);
                return true;
            } else if (itemId == R.id.nav_add_income) {
                Intent intent = new Intent(TipsActivity.this, AddIncomeActivity.class);
                startActivity(intent);
                return true;
            }
            return itemId == R.id.nav_tips;
        });
    }
}