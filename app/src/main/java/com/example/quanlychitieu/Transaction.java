package com.example.quanlychitieu;

import androidx.annotation.NonNull;

public class Transaction {

    public static final String TYPE_INCOME = "Thu";
    public static final String TYPE_EXPENSE = "Chi";

    private final int id;
    private final int userId;
    private final int walletId;
    private final int categoryId;
    private final String type;
    private final int amount;
    private final String note;
    private final String date;

    // Extra fields for better UI display (fetched via JOIN)
    private String walletName;
    private String categoryName;

    public Transaction(int id, int userId, int walletId, int categoryId,
                       String type, int amount, String note, String date) {
        this.id = id;
        this.userId = userId;
        this.walletId = walletId;
        this.categoryId = categoryId;
        this.type = type;
        this.amount = amount;
        this.note = note;
        this.date = date;
    }

    // Extended constructor for joined data
    public Transaction(int id, int userId, int walletId, int categoryId,
                       String type, int amount, String note, String date,
                       String walletName, String categoryName) {
        this(id, userId, walletId, categoryId, type, amount, note, date);
        this.walletName = walletName;
        this.categoryName = categoryName;
    }

    // Getters
    public int getId() { return id; }
    public int getUserId() { return userId; }
    public int getWalletId() { return walletId; }
    public int getCategoryId() { return categoryId; }
    public int getAmount() { return amount; }
    public String getType() { return type == null ? TYPE_EXPENSE : type; }
    public String getNote() { return note == null ? "" : note; }
    public String getDate() { return date == null ? "" : date; }
    public String getWalletName() { return walletName == null ? "Ví không xác định" : walletName; }
    public String getCategoryName() { return categoryName == null ? "Danh mục khác" : categoryName; }

    public boolean isIncome() { return TYPE_INCOME.equals(getType()); }
    public boolean isExpense() { return TYPE_EXPENSE.equals(getType()); }

    @NonNull
    @Override
    public String toString() {
        return "Transaction{" +
                "id=" + id +
                ", amount=" + amount +
                ", type='" + type + '\'' +
                ", category='" + categoryName + '\'' +
                '}';
    }
}
