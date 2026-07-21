package com.example.expenseapp;

import android.content.Context;
import android.content.SharedPreferences;

/** Stores only the id and display name of the currently signed-in local user. */
public class SessionManager {

    private static final String PREFS_NAME = "expense_app_session";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USER_NAME = "user_name";

    private final SharedPreferences preferences;

    public SessionManager(Context context) {
        preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public void saveUser(User user) {
        preferences.edit()
                .putLong(KEY_USER_ID, user.getId())
                .putString(KEY_USER_NAME, user.getName())
                .apply();
    }

    public long getUserId() {
        return preferences.getLong(KEY_USER_ID, -1);
    }

    public String getUserName() {
        return preferences.getString(KEY_USER_NAME, "User");
    }

    public boolean isLoggedIn() {
        return getUserId() != -1;
    }

    public void clear() {
        preferences.edit().clear().apply();
    }
}
