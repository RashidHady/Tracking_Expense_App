package com.example.expenseapp;

import static com.example.expenseapp.TransactionContract.TransactionEntry;
import static com.example.expenseapp.UserContract.UserEntry;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/** Creates the local SQLite database and exposes the CRUD operations used by the app. */
public class DatabaseHelper extends SQLiteOpenHelper {

    public static final int DATABASE_VERSION = 1;
    public static final String DATABASE_NAME = "ExpenseApp.db";

    private static final String SQL_CREATE_USERS =
            "CREATE TABLE " + UserEntry.TABLE_NAME + " (" +
                    UserEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    UserEntry.COLUMN_NAME + " TEXT NOT NULL, " +
                    UserEntry.COLUMN_EMAIL + " TEXT NOT NULL UNIQUE COLLATE NOCASE, " +
                    UserEntry.COLUMN_PASSWORD + " TEXT NOT NULL)";

    private static final String SQL_CREATE_TRANSACTIONS =
            "CREATE TABLE " + TransactionEntry.TABLE_NAME + " (" +
                    TransactionEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    TransactionEntry.COLUMN_USER_ID + " INTEGER NOT NULL, " +
                    TransactionEntry.COLUMN_TYPE + " TEXT NOT NULL CHECK (" +
                    TransactionEntry.COLUMN_TYPE + " IN ('" + TransactionEntry.TYPE_INCOME +
                    "','" + TransactionEntry.TYPE_EXPENSE + "')), " +
                    TransactionEntry.COLUMN_TITLE + " TEXT NOT NULL, " +
                    TransactionEntry.COLUMN_AMOUNT + " REAL NOT NULL CHECK (" +
                    TransactionEntry.COLUMN_AMOUNT + " > 0), " +
                    TransactionEntry.COLUMN_DATE + " TEXT NOT NULL, " +
                    TransactionEntry.COLUMN_LOCATION + " TEXT, " +
                    TransactionEntry.COLUMN_NOTES + " TEXT, " +
                    TransactionEntry.COLUMN_CREATED_AT + " INTEGER NOT NULL, " +
                    "FOREIGN KEY (" + TransactionEntry.COLUMN_USER_ID + ") REFERENCES " +
                    UserEntry.TABLE_NAME + "(" + UserEntry._ID + ") ON DELETE CASCADE)";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(SQL_CREATE_USERS);
        db.execSQL(SQL_CREATE_TRANSACTIONS);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TransactionEntry.TABLE_NAME);
        db.execSQL("DROP TABLE IF EXISTS " + UserEntry.TABLE_NAME);
        onCreate(db);
    }

    public long insertUser(User user) {
        ContentValues values = new ContentValues();
        values.put(UserEntry.COLUMN_NAME, user.getName());
        values.put(UserEntry.COLUMN_EMAIL, user.getEmail());
        values.put(UserEntry.COLUMN_PASSWORD, user.getPassword());
        return getWritableDatabase().insert(UserEntry.TABLE_NAME, null, values);
    }

    public boolean emailExists(String email) {
        try (Cursor cursor = getReadableDatabase().query(
                UserEntry.TABLE_NAME,
                new String[]{UserEntry._ID},
                UserEntry.COLUMN_EMAIL + " = ? COLLATE NOCASE",
                new String[]{email}, null, null, null, "1")) {
            return cursor.moveToFirst();
        }
    }

    public User authenticateUser(String email, String password) {
        String selection = UserEntry.COLUMN_EMAIL + " = ? COLLATE NOCASE AND " +
                UserEntry.COLUMN_PASSWORD + " = ?";
        try (Cursor cursor = getReadableDatabase().query(
                UserEntry.TABLE_NAME,
                new String[]{UserEntry._ID, UserEntry.COLUMN_NAME, UserEntry.COLUMN_EMAIL,
                        UserEntry.COLUMN_PASSWORD},
                selection, new String[]{email, password}, null, null, null, "1")) {
            if (!cursor.moveToFirst()) {
                return null;
            }
            User user = new User(
                    cursor.getString(cursor.getColumnIndexOrThrow(UserEntry.COLUMN_NAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(UserEntry.COLUMN_EMAIL)),
                    cursor.getString(cursor.getColumnIndexOrThrow(UserEntry.COLUMN_PASSWORD)));
            user.setId(cursor.getLong(cursor.getColumnIndexOrThrow(UserEntry._ID)));
            return user;
        }
    }

    public User getUserByEmail(String email) {
        try (Cursor cursor = getReadableDatabase().query(
                UserEntry.TABLE_NAME,
                new String[]{UserEntry._ID, UserEntry.COLUMN_NAME, UserEntry.COLUMN_EMAIL,
                        UserEntry.COLUMN_PASSWORD},
                UserEntry.COLUMN_EMAIL + " = ? COLLATE NOCASE",
                new String[]{email}, null, null, null, "1")) {
            if (!cursor.moveToFirst()) {
                return null;
            }
            User user = new User(
                    cursor.getString(cursor.getColumnIndexOrThrow(UserEntry.COLUMN_NAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(UserEntry.COLUMN_EMAIL)),
                    cursor.getString(cursor.getColumnIndexOrThrow(UserEntry.COLUMN_PASSWORD)));
            user.setId(cursor.getLong(cursor.getColumnIndexOrThrow(UserEntry._ID)));
            return user;
        }
    }

    public long insertTransaction(Transaction transaction) {
        ContentValues values = new ContentValues();
        values.put(TransactionEntry.COLUMN_USER_ID, transaction.getUserId());
        values.put(TransactionEntry.COLUMN_TYPE, transaction.getType());
        values.put(TransactionEntry.COLUMN_TITLE, transaction.getTitle());
        values.put(TransactionEntry.COLUMN_AMOUNT, transaction.getAmount());
        values.put(TransactionEntry.COLUMN_DATE, transaction.getDate());
        values.put(TransactionEntry.COLUMN_LOCATION, transaction.getLocation());
        values.put(TransactionEntry.COLUMN_NOTES, transaction.getNotes());
        values.put(TransactionEntry.COLUMN_CREATED_AT, System.currentTimeMillis());
        return getWritableDatabase().insert(TransactionEntry.TABLE_NAME, null, values);
    }

    public Transaction getTransaction(long transactionId, long userId) {
        String selection = TransactionEntry._ID + " = ? AND " +
                TransactionEntry.COLUMN_USER_ID + " = ?";
        try (Cursor cursor = getReadableDatabase().query(
                TransactionEntry.TABLE_NAME, null, selection,
                new String[]{String.valueOf(transactionId), String.valueOf(userId)},
                null, null, null, "1")) {
            if (!cursor.moveToFirst()) {
                return null;
            }
            Transaction transaction = readTransaction(cursor);
            transaction.setId(transactionId);
            return transaction;
        }
    }

    public boolean updateTransaction(Transaction transaction) {
        ContentValues values = new ContentValues();
        values.put(TransactionEntry.COLUMN_TITLE, transaction.getTitle());
        values.put(TransactionEntry.COLUMN_AMOUNT, transaction.getAmount());
        values.put(TransactionEntry.COLUMN_DATE, transaction.getDate());
        values.put(TransactionEntry.COLUMN_LOCATION, transaction.getLocation());
        values.put(TransactionEntry.COLUMN_NOTES, transaction.getNotes());
        int updated = getWritableDatabase().update(
                TransactionEntry.TABLE_NAME,
                values,
                TransactionEntry._ID + " = ? AND " + TransactionEntry.COLUMN_USER_ID + " = ?",
                new String[]{String.valueOf(transaction.getId()),
                        String.valueOf(transaction.getUserId())});
        return updated == 1;
    }

    public boolean deleteTransaction(long transactionId, long userId) {
        int deleted = getWritableDatabase().delete(
                TransactionEntry.TABLE_NAME,
                TransactionEntry._ID + " = ? AND " + TransactionEntry.COLUMN_USER_ID + " = ?",
                new String[]{String.valueOf(transactionId), String.valueOf(userId)});
        return deleted == 1;
    }

    public List<Transaction> getTransactions(long userId, String search, String type) {
        List<Transaction> transactions = new ArrayList<>();
        List<String> selectionParts = new ArrayList<>();
        List<String> selectionArgs = new ArrayList<>();

        selectionParts.add(TransactionEntry.COLUMN_USER_ID + " = ?");
        selectionArgs.add(String.valueOf(userId));

        if (type != null && !type.isEmpty()) {
            selectionParts.add(TransactionEntry.COLUMN_TYPE + " = ?");
            selectionArgs.add(type);
        }
        if (search != null && !search.trim().isEmpty()) {
            selectionParts.add("(" + TransactionEntry.COLUMN_TITLE + " LIKE ? OR " +
                    TransactionEntry.COLUMN_LOCATION + " LIKE ? OR " +
                    TransactionEntry.COLUMN_NOTES + " LIKE ?)");
            String term = "%" + search.trim() + "%";
            selectionArgs.add(term);
            selectionArgs.add(term);
            selectionArgs.add(term);
        }

        StringBuilder selectionBuilder = new StringBuilder();
        for (String part : selectionParts) {
            if (selectionBuilder.length() > 0) {
                selectionBuilder.append(" AND ");
            }
            selectionBuilder.append(part);
        }
        String selection = selectionBuilder.toString();
        String orderBy = TransactionEntry.COLUMN_DATE + " DESC, " +
                TransactionEntry.COLUMN_CREATED_AT + " DESC";

        try (Cursor cursor = getReadableDatabase().query(
                TransactionEntry.TABLE_NAME, null, selection,
                selectionArgs.toArray(new String[0]), null, null, orderBy)) {
            while (cursor.moveToNext()) {
                Transaction transaction = readTransaction(cursor);
                transaction.setId(cursor.getLong(cursor.getColumnIndexOrThrow(TransactionEntry._ID)));
                transactions.add(transaction);
            }
        }
        return transactions;
    }

    private Transaction readTransaction(Cursor cursor) {
        return new Transaction(
                cursor.getLong(cursor.getColumnIndexOrThrow(TransactionEntry.COLUMN_USER_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(TransactionEntry.COLUMN_TYPE)),
                cursor.getString(cursor.getColumnIndexOrThrow(TransactionEntry.COLUMN_TITLE)),
                cursor.getDouble(cursor.getColumnIndexOrThrow(TransactionEntry.COLUMN_AMOUNT)),
                cursor.getString(cursor.getColumnIndexOrThrow(TransactionEntry.COLUMN_DATE)),
                cursor.getString(cursor.getColumnIndexOrThrow(TransactionEntry.COLUMN_LOCATION)),
                cursor.getString(cursor.getColumnIndexOrThrow(TransactionEntry.COLUMN_NOTES)));
    }

    /** Returns [income, expense, balance] for one user. */
    public double[] getSummary(long userId) {
        double income = 0;
        double expense = 0;
        String sql = "SELECT " + TransactionEntry.COLUMN_TYPE + ", SUM(" +
                TransactionEntry.COLUMN_AMOUNT + ") AS total FROM " +
                TransactionEntry.TABLE_NAME + " WHERE " +
                TransactionEntry.COLUMN_USER_ID + " = ? GROUP BY " +
                TransactionEntry.COLUMN_TYPE;

        try (Cursor cursor = getReadableDatabase().rawQuery(sql,
                new String[]{String.valueOf(userId)})) {
            while (cursor.moveToNext()) {
                String type = cursor.getString(0);
                double total = cursor.getDouble(1);
                if (TransactionEntry.TYPE_INCOME.equals(type)) {
                    income = total;
                } else if (TransactionEntry.TYPE_EXPENSE.equals(type)) {
                    expense = total;
                }
            }
        }
        return new double[]{income, expense, income - expense};
    }
}
