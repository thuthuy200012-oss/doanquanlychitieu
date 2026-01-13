package com.example.quanlychitieu;

public class Category {
    public int id;
    public int userId;
    public String name;
    public String type; // "income" hoặc "expense"

    public Category(int id, int userId, String name, String type) {
        this.id = id;
        this.userId = userId;
        this.name = name;
        this.type = type;
    }
}
