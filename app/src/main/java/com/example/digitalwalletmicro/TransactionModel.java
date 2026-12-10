package com.example.digitalwalletmicro;

public class TransactionModel {
    private int id;
    private String type;     // "Income" or "Expense"
    private String title;
    private double amount;
    private String category;
    private String date;     // Format: YYYY-MM-DD
    private String notes;

    // Constructor without id (for creating new transaction before DB insertion)
    public TransactionModel(String type, String title, double amount, String category, String date, String notes) {
        this.type = type;
        this.title = title;
        this.amount = amount;
        this.category = category;
        this.date = date;
        this.notes = notes;
    }

    // Constructor with id (for reading/updating from DB)
    public TransactionModel(int id, String type, String title, double amount, String category, String date, String notes) {
        this.id = id;
        this.type = type;
        this.title = title;
        this.amount = amount;
        this.category = category;
        this.date = date;
        this.notes = notes;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
