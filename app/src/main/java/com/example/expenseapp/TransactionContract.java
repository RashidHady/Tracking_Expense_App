package com.example.expenseapp;

import android.provider.BaseColumns;

/** Defines the transactions table used by income, expense, history and dashboard pages. */
public final class TransactionContract {

    private TransactionContract() {
    }

    public static final class TransactionEntry implements BaseColumns {
        public static final String TABLE_NAME = "transactions";
        public static final String COLUMN_USER_ID = "user_id";
        public static final String COLUMN_TYPE = "type";
        public static final String COLUMN_TITLE = "title";
        public static final String COLUMN_AMOUNT = "amount";
        public static final String COLUMN_DATE = "transaction_date";
        public static final String COLUMN_LOCATION = "location";
        public static final String COLUMN_NOTES = "notes";
        public static final String COLUMN_CREATED_AT = "created_at";

        public static final String TYPE_INCOME = "income";
        public static final String TYPE_EXPENSE = "expense";

        private TransactionEntry() {
        }
    }
}
