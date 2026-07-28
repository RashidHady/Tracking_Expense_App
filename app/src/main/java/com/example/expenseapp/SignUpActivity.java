package com.example.expenseapp;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.util.Patterns;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

public class SignUpActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private EditText nameEditText;
    private EditText emailEditText;
    private EditText passwordEditText;
    private EditText confirmPasswordEditText;
    private Button signUpButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);

        dbHelper = new DatabaseHelper(this);
        nameEditText = findViewById(R.id.nameEditText);
        emailEditText = findViewById(R.id.emailEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        confirmPasswordEditText = findViewById(R.id.confirmPasswordEditText);

        signUpButton = findViewById(R.id.signUpButton);
        TextView loginText = findViewById(R.id.loginText);

        signUpButton.setOnClickListener(v -> createAccount());

        setupLoginText(loginText);
    }

    private void createAccount() {
        String name = nameEditText.getText().toString().trim();
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString();
        String confirmPassword = confirmPasswordEditText.getText().toString();

        if (name.isEmpty()) {
            nameEditText.setError("Enter your full name");
            nameEditText.requestFocus();
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailEditText.setError("Enter a valid email address");
            emailEditText.requestFocus();
            return;
        }
        if (password.length() < 6) {
            passwordEditText.setError("Password must contain at least 6 characters");
            passwordEditText.requestFocus();
            return;
        }
        if (!password.equals(confirmPassword)) {
            confirmPasswordEditText.setError("Passwords do not match");
            confirmPasswordEditText.requestFocus();
            return;
        }
        if (dbHelper.emailExists(email)) {
            emailEditText.setError("An account with this email already exists");
            emailEditText.requestFocus();
            return;
        }

        if (FirebaseAuthGateway.isConfigured(this)) {
            signUpButton.setEnabled(false);
            FirebaseAuthGateway.createAccount(this, name, email, password,
                    new FirebaseAuthGateway.Callback() {
                        @Override
                        public void onSuccess() {
                            signUpButton.setEnabled(true);
                            saveLocalAccount(name, email, password);
                        }

                        @Override
                        public void onFailure(String message) {
                            signUpButton.setEnabled(true);
                            Toast.makeText(SignUpActivity.this, message, Toast.LENGTH_LONG).show();
                        }
                    });
            return;
        }

        saveLocalAccount(name, email, password);
    }

    private void saveLocalAccount(String name, String email, String password) {
        User user = new User(name, email, password);
        long newUserId = dbHelper.insertUser(user);
        if (newUserId == -1) {
            Toast.makeText(this, "Could not create account", Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(this, R.string.account_created, Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.putExtra("email", email);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(intent);
        finish();
    }

    private void setupLoginText(TextView loginText) {
        String fullText = getString(R.string.already_have_account) + getString(R.string.login_link);
        SpannableString spannableString = new SpannableString(fullText);

        int start = fullText.indexOf(getString(R.string.login_link));
        int end = start + getString(R.string.login_link).length();

        ClickableSpan clickableSpan = new ClickableSpan() {
            @Override
            public void onClick(@NonNull View widget) {
                onBackPressed();
            }

            @Override
            public void updateDrawState(@NonNull TextPaint ds) {
                super.updateDrawState(ds);
                ds.setColor(getResources().getColor(R.color.primary_green));
                ds.setUnderlineText(false);
            }
        };

        spannableString.setSpan(clickableSpan, start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        loginText.setText(spannableString);
        loginText.setMovementMethod(LinkMovementMethod.getInstance());
        loginText.setHighlightColor(Color.TRANSPARENT);
    }

    @Override
    protected void onDestroy() {
        dbHelper.close();
        super.onDestroy();
    }
}
