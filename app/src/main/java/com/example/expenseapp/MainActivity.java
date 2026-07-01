package com.example.expenseapp;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setSelectedItemId(R.id.nav_home);

        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_history) {
                startActivity(new Intent(MainActivity.this, HistoryActivity.class));
                return true;
            } else if (itemId == R.id.nav_tips) {
                startActivity(new Intent(MainActivity.this, TipsActivity.class));
                return true;
            } else if (itemId == R.id.nav_add_expense) {
                startActivity(new Intent(MainActivity.this, AddExpenseActivity.class));
                return true;
            } else if (itemId == R.id.nav_add_income) {
                startActivity(new Intent(MainActivity.this, AddIncomeActivity.class));
                return true;
            }
            return itemId == R.id.nav_home;
        });
    }
}