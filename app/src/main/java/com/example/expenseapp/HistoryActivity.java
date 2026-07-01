package com.example.expenseapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class HistoryActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        findViewById(R.id.backBtn).setOnClickListener(v -> onBackPressed());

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

        setupHistoryItems();
    }

    private void setupHistoryItems() {
        // Item 1: Salary
        View item1 = findViewById(R.id.item1);
        ((ImageView) item1.findViewById(R.id.itemIcon)).setImageResource(R.drawable.ic_salary);
        item1.findViewById(R.id.itemIcon).setBackgroundResource(R.drawable.bg_icon_salary);
        ((TextView) item1.findViewById(R.id.itemName)).setText("Salary");
        ((TextView) item1.findViewById(R.id.itemDate)).setText("20 May 2026, 09:00 AM");
        ((TextView) item1.findViewById(R.id.itemAmount)).setText("+ TZS 200,000");
        ((TextView) item1.findViewById(R.id.itemAmount)).setTextColor(getResources().getColor(R.color.income_green));

        // Item 2: Food
        View item2 = findViewById(R.id.item2);
        ((ImageView) item2.findViewById(R.id.itemIcon)).setImageResource(R.drawable.ic_food);
        item2.findViewById(R.id.itemIcon).setBackgroundResource(R.drawable.bg_icon_food);
        ((TextView) item2.findViewById(R.id.itemName)).setText("Food");
        ((TextView) item2.findViewById(R.id.itemDate)).setText("20 May 2026, 10:30 AM");
        ((TextView) item2.findViewById(R.id.itemAmount)).setText("- TZS 15,000");
        ((TextView) item2.findViewById(R.id.itemAmount)).setTextColor(getResources().getColor(R.color.expense_red));
    }
}