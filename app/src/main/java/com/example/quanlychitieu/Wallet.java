package com.example.quanlychitieu;

public class Wallet {
    public int id;
    public int userId;
    public String name;
    public int balance;

    public Wallet(int id, int userId, String name, int balance) {
        this.id = id;
        this.userId = userId;
        this.name = name;
        this.balance = balance;
    }
}
