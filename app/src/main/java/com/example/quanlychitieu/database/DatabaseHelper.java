package com.example.quanlychitieu.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.quanlychitieu.Category;
import com.example.quanlychitieu.Plan;
import com.example.quanlychitieu.Transaction;
import com.example.quanlychitieu.Wallet;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "QuanLyChiTieu.db";
    private static final int DB_VERSION = 6;

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "username TEXT UNIQUE," +
                "password TEXT," +
                "salary INTEGER DEFAULT 0)");

        db.execSQL("CREATE TABLE wallets (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "user_id INTEGER," +
                "name TEXT," +
                "balance INTEGER)");

        db.execSQL("CREATE TABLE categories (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "user_id INTEGER," +
                "name TEXT," +
                "type TEXT)");

        db.execSQL("CREATE TABLE transactions (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "user_id INTEGER," +
                "wallet_id INTEGER," +
                "category_id INTEGER," +
                "type TEXT," +
                "amount INTEGER," +
                "note TEXT," +
                "date TEXT)");

        db.execSQL("CREATE TABLE plans (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "user_id INTEGER," +
                "name TEXT," +
                "target_amount INTEGER," +
                "saved_amount INTEGER DEFAULT 0," +
                "end_date TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 4) {
            db.execSQL("CREATE TABLE IF NOT EXISTS plans (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "user_id INTEGER," +
                    "name TEXT," +
                    "target_amount INTEGER," +
                    "saved_amount INTEGER DEFAULT 0," +
                    "end_date TEXT)");
        }
        if (oldVersion < 6) {
            db.execSQL("ALTER TABLE users ADD COLUMN salary INTEGER DEFAULT 0");
        }
    }

    // ================= USER =================
    public boolean register(String username, String password) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("username", username);
        cv.put("password", password);
        return db.insert("users", null, cv) != -1;
    }

    public int login(String username, String password) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT id FROM users WHERE username=? AND password=?",
                new String[]{username, password}
        );
        int id = -1;
        if (c.moveToFirst()) id = c.getInt(0);
        c.close();
        return id;
    }

    public String getUsernameById(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT username FROM users WHERE id=?",
                new String[]{String.valueOf(userId)});
        String name = "Người dùng";
        if (c.moveToFirst()) {
            name = c.getString(0);
        }
        c.close();
        return name;
    }

    public int getUserSalary(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT salary FROM users WHERE id=?", new String[]{String.valueOf(userId)});
        int salary = 0;
        if (c.moveToFirst()) salary = c.getInt(0);
        c.close();
        return salary;
    }

    public boolean updateUserSalary(int userId, int salary) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("salary", salary);
        return db.update("users", cv, "id=?", new String[]{String.valueOf(userId)}) > 0;
    }

    // ================= WALLET =================
    public boolean addWallet(int userId, String name, int balance) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("user_id", userId);
        cv.put("name", name);
        cv.put("balance", balance);
        return db.insert("wallets", null, cv) != -1;
    }

    public List<Wallet> getWalletsByUser(int userId) {
        List<Wallet> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT id, name, balance FROM wallets WHERE user_id=?",
                new String[]{String.valueOf(userId)}
        );
        while (c.moveToNext()) {
            list.add(new Wallet(
                    c.getInt(0),
                    userId,
                    c.getString(1),
                    c.getInt(2)
            ));
        }
        c.close();
        return list;
    }

    public int getWalletBalance(int walletId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT balance FROM wallets WHERE id=?",
                new String[]{String.valueOf(walletId)}
        );
        int balance = 0;
        if (c.moveToFirst()) balance = c.getInt(0);
        c.close();
        return balance;
    }

    public int getTotalBalance(int userId) {
        int total = 0;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT SUM(balance) FROM wallets WHERE user_id=?",
                new String[]{String.valueOf(userId)});
        if (c.moveToFirst() && !c.isNull(0)) {
            total = c.getInt(0);
        }
        c.close();
        return total;
    }

    // ================= CATEGORY =================
    public boolean addCategory(int userId, String name, String type) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("user_id", userId);
        cv.put("name", name);
        cv.put("type", type);
        return db.insert("categories", null, cv) != -1;
    }

    public List<Category> getCategoriesByUser(int userId) {
        List<Category> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT id, name, type FROM categories WHERE user_id=?",
                new String[]{String.valueOf(userId)}
        );
        while (c.moveToNext()) {
            list.add(new Category(
                    c.getInt(0),
                    userId,
                    c.getString(1),
                    c.getString(2)
            ));
        }
        c.close();
        return list;
    }

    // ================= TRANSACTION =================
    public boolean addTransaction(int userId, int walletId, int categoryId,
                                  String type, int amount, String note, String date) {

        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();

        try {
            ContentValues cv = new ContentValues();
            cv.put("user_id", userId);
            cv.put("wallet_id", walletId);
            cv.put("category_id", categoryId);
            cv.put("type", type);
            cv.put("amount", amount);
            cv.put("note", note);
            cv.put("date", date);

            long result = db.insert("transactions", null, cv);
            if (result == -1) return false;

            int balance = getWalletBalance(walletId);
            int newBalance = type.equals("Thu")
                    ? balance + amount
                    : balance - amount;

            ContentValues w = new ContentValues();
            w.put("balance", newBalance);
            db.update("wallets", w, "id=?",
                    new String[]{String.valueOf(walletId)});

            db.setTransactionSuccessful();
            return true;

        } finally {
            db.endTransaction();
        }
    }

    public int getTotalAmountByType(int userId, String type) {
        int total = 0;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT SUM(amount) FROM transactions WHERE user_id=? AND type=?",
                new String[]{String.valueOf(userId), type});
        if (c.moveToFirst() && !c.isNull(0)) {
            total = c.getInt(0);
        }
        c.close();
        return total;
    }

    public int getMonthlyAmountByType(int userId, String type, String monthPrefix) {
        int total = 0;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT SUM(amount) FROM transactions WHERE user_id=? AND type=? AND date LIKE ?",
                new String[]{String.valueOf(userId), type, monthPrefix + "%"});
        if (c.moveToFirst() && !c.isNull(0)) {
            total = c.getInt(0);
        }
        c.close();
        return total;
    }

    public boolean updateTransaction(int id, String type, int amount, String note, String date) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            Cursor c = db.rawQuery("SELECT wallet_id, amount, type FROM transactions WHERE id=?", new String[]{String.valueOf(id)});
            if (c.moveToFirst()) {
                int walletId = c.getInt(0);
                int oldAmount = c.getInt(1);
                String oldType = c.getString(2);
                c.close();

                int balance = getWalletBalance(walletId);
                if (oldType.equals("Thu")) balance -= oldAmount;
                else balance += oldAmount;

                if (type.equals("Thu")) balance += amount;
                else balance -= amount;

                ContentValues walletCv = new ContentValues();
                walletCv.put("balance", balance);
                db.update("wallets", walletCv, "id=?", new String[]{String.valueOf(walletId)});

                ContentValues cv = new ContentValues();
                cv.put("type", type);
                cv.put("amount", amount);
                cv.put("note", note);
                cv.put("date", date);
                db.update("transactions", cv, "id=?", new String[]{String.valueOf(id)});

                db.setTransactionSuccessful();
                return true;
            }
            c.close();
            return false;
        } catch (Exception e) {
            return false;
        } finally {
            db.endTransaction();
        }
    }

    public boolean deleteTransaction(int id) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            Cursor c = db.rawQuery("SELECT wallet_id, amount, type FROM transactions WHERE id=?", new String[]{String.valueOf(id)});
            if (c.moveToFirst()) {
                int walletId = c.getInt(0);
                int amount = c.getInt(1);
                String type = c.getString(2);
                c.close();

                int balance = getWalletBalance(walletId);
                if (type.equals("Thu")) balance -= amount;
                else balance += amount;

                ContentValues walletCv = new ContentValues();
                walletCv.put("balance", balance);
                db.update("wallets", walletCv, "id=?", new String[]{String.valueOf(walletId)});

                db.delete("transactions", "id=?", new String[]{String.valueOf(id)});
                db.setTransactionSuccessful();
                return true;
            }
            c.close();
            return false;
        } catch (Exception e) {
            return false;
        } finally {
            db.endTransaction();
        }
    }

    public List<Transaction> getTransactionsByUser(int userId) {
        List<Transaction> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        String query = "SELECT t.id, t.wallet_id, t.category_id, t.type, t.amount, t.note, t.date, " +
                "w.name as wallet_name, c.name as category_name " +
                "FROM transactions t " +
                "LEFT JOIN wallets w ON t.wallet_id = w.id " +
                "LEFT JOIN categories c ON t.category_id = c.id " +
                "WHERE t.user_id = ? " +
                "ORDER BY t.id DESC";

        Cursor c = db.rawQuery(query, new String[]{String.valueOf(userId)});

        while (c.moveToNext()) {
            list.add(new Transaction(
                    c.getInt(0),
                    userId,
                    c.getInt(1),
                    c.getInt(2),
                    c.getString(3),
                    c.getInt(4),
                    c.getString(5),
                    c.getString(6),
                    c.getString(7),
                    c.getString(8)
            ));
        }
        c.close();
        return list;
    }

    // ================= PLAN =================
    public boolean addPlan(int userId, String name, int target, String date) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("user_id", userId);
        cv.put("name", name);
        cv.put("target_amount", target);
        cv.put("end_date", date);
        cv.put("saved_amount", 0);
        return db.insert("plans", null, cv) != -1;
    }

    public boolean updatePlan(int id, String name, int target, int saved, String date) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("name", name);
        cv.put("target_amount", target);
        cv.put("saved_amount", saved);
        cv.put("end_date", date);
        return db.update("plans", cv, "id=?", new String[]{String.valueOf(id)}) > 0;
    }

    public boolean deletePlan(int id) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete("plans", "id=?", new String[]{String.valueOf(id)}) > 0;
    }

    public List<Plan> getPlansByUser(int userId) {
        List<Plan> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT id, name, target_amount, saved_amount, end_date FROM plans WHERE user_id=?",
                new String[]{String.valueOf(userId)});
        while (c.moveToNext()) {
            list.add(new Plan(c.getInt(0), userId, c.getString(1), c.getInt(2), c.getInt(3), c.getString(4)));
        }
        c.close();
        return list;
    }
}
