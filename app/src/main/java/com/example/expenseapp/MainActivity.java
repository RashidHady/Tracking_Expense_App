package com.example.expenseapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.PopupMenu;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.text.NumberFormat;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private TextView totalBalanceValue;
    private TextView totalIncomeValue;
    private TextView totalExpensesValue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            openLogin();
            return;
        }

        dbHelper = new DatabaseHelper(this);
        TextView helloUser = findViewById(R.id.helloUser);
        totalBalanceValue = findViewById(R.id.totalBalanceValue);
        totalIncomeValue = findViewById(R.id.totalIncomeValue);
        totalExpensesValue = findViewById(R.id.totalExpensesValue);
        helloUser.setText(getString(R.string.hello_user, sessionManager.getUserName()));
        findViewById(R.id.menuBtn).setOnClickListener(this::showNavigationMenu);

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

    @Override
    protected void onResume() {
        super.onResume();
        if (dbHelper != null && sessionManager.isLoggedIn()) {
            loadSummary();
        }
    }

    private void loadSummary() {
        double[] summary = dbHelper.getSummary(sessionManager.getUserId());
        totalIncomeValue.setText(formatMoney(summary[0]));
        totalExpensesValue.setText(formatMoney(summary[1]));
        totalBalanceValue.setText(formatMoney(summary[2]));
    }

    private String formatMoney(double amount) {
        NumberFormat format = NumberFormat.getNumberInstance(Locale.US);
        format.setMinimumFractionDigits(0);
        format.setMaximumFractionDigits(2);
        return "TZS " + format.format(amount);
    }

    private void openLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

    private void showNavigationMenu(View anchor) {
        PopupMenu popup = new PopupMenu(this, anchor);
        popup.getMenuInflater().inflate(R.menu.main_options_menu, popup.getMenu());
        popup.setOnMenuItemClickListener(this::onNavigationItemSelected);
        popup.show();
    }

    private boolean onNavigationItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.nav_home) {
            return true;
        }
        if (id == R.id.nav_add_expense) {
            startActivity(new Intent(this, AddExpenseActivity.class));
            return true;
        }
        if (id == R.id.nav_add_income) {
            startActivity(new Intent(this, AddIncomeActivity.class));
            return true;
        }
        if (id == R.id.nav_history) {
            startActivity(new Intent(this, HistoryActivity.class));
            return true;
        }
        if (id == R.id.nav_tips) {
            startActivity(new Intent(this, TipsActivity.class));
            return true;
        }
        if (id == R.id.nav_logout) {
            confirmLogout();
            return true;
        }
        return false;
    }

    private void confirmLogout() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.logout)
                .setMessage(R.string.logout_question)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.logout, (dialog, which) -> logout())
                .show();
    }

    private void logout() {
        FirebaseAuthGateway.signOut(this);
        sessionManager.clear();
        openLogin();
    }

    @Override
    protected void onDestroy() {
        if (dbHelper != null) {
            dbHelper.close();
        }
        super.onDestroy();
    }
}
