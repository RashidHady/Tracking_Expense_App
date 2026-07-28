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

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private EditText emailEditText;
    private EditText passwordEditText;
    private Button loginButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        dbHelper = new DatabaseHelper(this);
        emailEditText = findViewById(R.id.emailEditText);
        passwordEditText = findViewById(R.id.passwordEditText);

        String emailFromSignUp = getIntent().getStringExtra("email");
        if (emailFromSignUp != null) {
            emailEditText.setText(emailFromSignUp);
        }

        loginButton = findViewById(R.id.loginButton);
        TextView signUpText = findViewById(R.id.signUpText);

        loginButton.setOnClickListener(v -> login());

        setupSignUpText(signUpText);
    }

    private void login() {
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString();

        if (email.isEmpty()) {
            emailEditText.setError("Enter your email");
            emailEditText.requestFocus();
            return;
        }
        if (password.isEmpty()) {
            passwordEditText.setError("Enter your password");
            passwordEditText.requestFocus();
            return;
        }

        if (FirebaseAuthGateway.isConfigured(this)) {
            loginButton.setEnabled(false);
            FirebaseAuthGateway.signIn(this, email, password, new FirebaseAuthGateway.Callback() {
                @Override
                public void onSuccess() {
                    loginButton.setEnabled(true);
                    completeFirebaseLogin(email, password);
                }

                @Override
                public void onFailure(String message) {
                    loginButton.setEnabled(true);
                    Toast.makeText(LoginActivity.this, message, Toast.LENGTH_LONG).show();
                }
            });
            return;
        }

        User user = dbHelper.authenticateUser(email, password);
        if (user == null) {
            Toast.makeText(this, "Incorrect email or password", Toast.LENGTH_SHORT).show();
            return;
        }

        openHome(user);
    }

    private void completeFirebaseLogin(String email, String password) {
        User user = dbHelper.getUserByEmail(email);
        if (user == null) {
            String name = FirebaseAuthGateway.getDisplayName();
            if (name == null || name.trim().isEmpty()) {
                int at = email.indexOf('@');
                name = at > 0 ? email.substring(0, at) : "User";
            }
            user = new User(name, email, password);
            long id = dbHelper.insertUser(user);
            if (id == -1) {
                Toast.makeText(this, R.string.auth_failed, Toast.LENGTH_SHORT).show();
                return;
            }
            user.setId(id);
        }
        openHome(user);
    }

    private void openHome(User user) {
        new SessionManager(this).saveUser(user);
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

    private void setupSignUpText(TextView signUpText) {
        String fullText = getString(R.string.dont_have_account) + getString(R.string.sign_up);
        SpannableString spannableString = new SpannableString(fullText);

        int start = fullText.indexOf(getString(R.string.sign_up));
        int end = start + getString(R.string.sign_up).length();

        ClickableSpan clickableSpan = new ClickableSpan() {
            @Override
            public void onClick(@NonNull View widget) {
                Intent intent = new Intent(LoginActivity.this, SignUpActivity.class);
                startActivity(intent);
            }

            @Override
            public void updateDrawState(@NonNull TextPaint ds) {
                super.updateDrawState(ds);
                ds.setColor(getResources().getColor(R.color.primary_green));
                ds.setUnderlineText(false);
            }
        };

        spannableString.setSpan(clickableSpan, start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        signUpText.setText(spannableString);
        signUpText.setMovementMethod(LinkMovementMethod.getInstance());
        signUpText.setHighlightColor(Color.TRANSPARENT);
    }

    @Override
    protected void onDestroy() {
        dbHelper.close();
        super.onDestroy();
    }
}
