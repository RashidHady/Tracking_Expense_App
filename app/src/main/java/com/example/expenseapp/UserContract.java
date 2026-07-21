package com.example.expenseapp;

import android.provider.BaseColumns;

/** Defines the users table and its columns in one place. */
public final class UserContract {

    private UserContract() {
    }

    public static final class UserEntry implements BaseColumns {
        public static final String TABLE_NAME = "users";
        public static final String COLUMN_NAME = "name";
        public static final String COLUMN_EMAIL = "email";
        public static final String COLUMN_PASSWORD = "password";

        private UserEntry() {
        }
    }
}
