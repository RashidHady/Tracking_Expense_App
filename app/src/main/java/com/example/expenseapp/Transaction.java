package com.example.expenseapp;

/** Simple model class for income and expense rows. */
public class Transaction {

    private long id;
    private final long userId;
    private final String type;
    private final String title;
    private final double amount;
    private final String date;
    private final String location;
    private final String notes;

    public Transaction(long userId, String type, String title, double amount,
                       String date, String location, String notes) {
        this.userId = userId;
        this.type = type;
        this.title = title;
        this.amount = amount;
        this.date = date;
        this.location = location;
        this.notes = notes;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getUserId() { return userId; }
    public String getType() { return type; }
    public String getTitle() { return title; }
    public double getAmount() { return amount; }
    public String getDate() { return date; }
    public String getLocation() { return location; }
    public String getNotes() { return notes; }
}
