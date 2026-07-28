package com.example.expenseapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.Calendar;

public class TipsActivity extends AppCompatActivity {

    private TipsRepository tipsRepository;
    private TextView todayTipContent;
    private TextView motivationContent;
    private int financialTipOffset;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!new SessionManager(this).isLoggedIn()) {
            Intent login = new Intent(this, LoginActivity.class);
            login.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(login);
            return;
        }

        setContentView(R.layout.activity_tips);

        tipsRepository = new TipsRepository(this);
        todayTipContent = findViewById(R.id.todayTipContent);
        motivationContent = findViewById(R.id.motivationContent);
        findViewById(R.id.backBtn).setOnClickListener(v -> onBackPressed());
        findViewById(R.id.refreshBtn).setOnClickListener(v -> {
            financialTipOffset++;
            showFinancialTip();
            loadMotivation(true);
        });
        showFinancialTip();
        loadMotivation(false);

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

    private void showFinancialTip() {
        String[] tips = getResources().getStringArray(R.array.financial_tips);
        int day = Calendar.getInstance().get(Calendar.DAY_OF_YEAR);
        todayTipContent.setText(tips[(day + financialTipOffset) % tips.length]);
    }

    private void loadMotivation(boolean forceRefresh) {
        motivationContent.setText(R.string.tip_loading);
        findViewById(R.id.refreshBtn).setEnabled(false);
        tipsRepository.loadDaily(forceRefresh, new TipsRepository.Callback() {
            @Override
            public void onLoaded(String quote, String author) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                String displayed = quote;
                if (author != null && !author.trim().isEmpty()) {
                    displayed += "\n\n" + getString(R.string.tip_author, author);
                }
                motivationContent.setText(displayed);
                findViewById(R.id.refreshBtn).setEnabled(true);
            }

            @Override
            public void onError() {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                motivationContent.setText(R.string.motivation_content);
                findViewById(R.id.refreshBtn).setEnabled(true);
                Toast.makeText(TipsActivity.this, R.string.tip_offline, Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    protected void onDestroy() {
        if (tipsRepository != null) {
            tipsRepository.close();
        }
        super.onDestroy();
    }
}
