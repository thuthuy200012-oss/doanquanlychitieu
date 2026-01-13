package com.example.quanlychitieu;

public class Plan {
    private int id;
    private int userId;
    private String name;
    private int targetAmount;
    private int savedAmount;
    private String endDate;

    public Plan(int id, int userId, String name, int targetAmount, int savedAmount, String endDate) {
        this.id = id;
        this.userId = userId;
        this.name = name;
        this.targetAmount = targetAmount;
        this.savedAmount = savedAmount;
        this.endDate = endDate;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getTargetAmount() { return targetAmount; }
    public int getSavedAmount() { return savedAmount; }
    public String getEndDate() { return endDate; }
    
    public int getProgress() {
        if (targetAmount <= 0) return 0;
        int progress = (int) ((savedAmount * 100.0f) / targetAmount);
        return Math.min(progress, 100);
    }
}
