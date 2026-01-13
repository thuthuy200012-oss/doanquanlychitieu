package com.example.quanlychitieu;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quanlychitieu.database.DatabaseHelper;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TransactionActivity extends AppCompatActivity {

    private RecyclerView rv;
    private FloatingActionButton fab;
    private DatabaseHelper db;
    private int userId;
    private TransactionAdapter adapter;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_transaction);

        Toolbar tb = findViewById(R.id.toolbar);
        setSupportActionBar(tb);
        tb.setNavigationOnClickListener(v -> finish());

        rv = findViewById(R.id.rvTransactions);
        fab = findViewById(R.id.btnAddTransaction);
        rv.setLayoutManager(new LinearLayoutManager(this));

        db = new DatabaseHelper(this);
        userId = getIntent().getIntExtra("USER_ID", -1);

        load();

        fab.setOnClickListener(v -> showAddDialog());
    }

    private void load() {
        List<Transaction> data = db.getTransactionsByUser(userId);
        adapter = new TransactionAdapter(data, new TransactionAdapter.OnTransactionClickListener() {
            @Override
            public void onEdit(Transaction t) {
                showEditDialog(t);
            }

            @Override
            public void onDelete(Transaction t) {
                new MaterialAlertDialogBuilder(TransactionActivity.this)
                        .setTitle("Xóa giao dịch")
                        .setMessage("Bạn có chắc muốn xóa giao dịch này?")
                        .setPositiveButton("Xóa", (dialog, which) -> {
                            if (db.deleteTransaction(t.getId())) {
                                Toast.makeText(TransactionActivity.this, "Đã xóa", Toast.LENGTH_SHORT).show();
                                load();
                            }
                        })
                        .setNegativeButton("Hủy", null)
                        .show();
            }
        });
        rv.setAdapter(adapter);
    }

    private void showAddDialog() {
        View v = LayoutInflater.from(this).inflate(R.layout.dialog_add_transaction, null);
        
        AutoCompleteTextView typeSpinner = v.findViewById(R.id.spinnerType);
        AutoCompleteTextView walletSpinner = v.findViewById(R.id.spinnerWallet);
        AutoCompleteTextView categorySpinner = v.findViewById(R.id.spinnerCategory);
        TextInputEditText amountInput = v.findViewById(R.id.edtAmount);
        TextInputEditText noteInput = v.findViewById(R.id.edtNote);
        TextInputLayout tilCategory = v.findViewById(R.id.tilCategory);

        // Setup Type
        String[] types = {Transaction.TYPE_INCOME, Transaction.TYPE_EXPENSE};
        typeSpinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, types));

        // Setup Wallets
        List<Wallet> wallets = db.getWalletsByUser(userId);
        ArrayAdapter<Wallet> walletAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, wallets);
        walletSpinner.setAdapter(walletAdapter);

        // Setup Categories (dynamic based on type)
        typeSpinner.setOnItemClickListener((parent, view, position, id) -> {
            String selectedType = types[position];
            updateCategoryList(categorySpinner, selectedType);
        });

        new MaterialAlertDialogBuilder(this)
                .setTitle("Thêm giao dịch")
                .setView(v)
                .setPositiveButton("Thêm", (d, w) -> {
                    String selectedType = typeSpinner.getText().toString();
                    String amountStr = amountInput.getText().toString();
                    String walletName = walletSpinner.getText().toString();
                    String categoryName = categorySpinner.getText().toString();
                    String note = noteInput.getText().toString();

                    if (amountStr.isEmpty() || walletName.isEmpty() || categoryName.isEmpty()) {
                        Toast.makeText(this, "Vui lòng nhập đủ thông tin", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int walletId = -1;
                    for (Wallet wall : wallets) if (wall.name.equals(walletName)) walletId = wall.id;

                    int categoryId = -1;
                    List<Category> cats = db.getCategoriesByUser(userId);
                    for (Category cat : cats) if (cat.name.equals(categoryName)) categoryId = cat.id;

                    String date = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date());

                    if (db.addTransaction(userId, walletId, categoryId, selectedType, Integer.parseInt(amountStr), note, date)) {
                        Toast.makeText(this, "Đã thêm", Toast.LENGTH_SHORT).show();
                        load();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void showEditDialog(Transaction t) {
        View v = LayoutInflater.from(this).inflate(R.layout.dialog_add_transaction, null);
        
        AutoCompleteTextView typeSpinner = v.findViewById(R.id.spinnerType);
        AutoCompleteTextView walletSpinner = v.findViewById(R.id.spinnerWallet);
        AutoCompleteTextView categorySpinner = v.findViewById(R.id.spinnerCategory);
        TextInputEditText amountInput = v.findViewById(R.id.edtAmount);
        TextInputEditText noteInput = v.findViewById(R.id.edtNote);

        // Fill current data
        typeSpinner.setText(t.getType(), false);
        amountInput.setText(String.valueOf(t.getAmount()));
        noteInput.setText(t.getNote());
        walletSpinner.setText(t.getWalletName(), false);
        categorySpinner.setText(t.getCategoryName(), false);

        // Setup Spinners
        String[] types = {Transaction.TYPE_INCOME, Transaction.TYPE_EXPENSE};
        typeSpinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, types));
        
        List<Wallet> wallets = db.getWalletsByUser(userId);
        walletSpinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, wallets));
        
        updateCategoryList(categorySpinner, t.getType());
        typeSpinner.setOnItemClickListener((parent, view, position, id) -> updateCategoryList(categorySpinner, types[position]));

        new MaterialAlertDialogBuilder(this)
                .setTitle("Sửa giao dịch")
                .setView(v)
                .setPositiveButton("Lưu", (d, w) -> {
                    String selectedType = typeSpinner.getText().toString();
                    String amountStr = amountInput.getText().toString();
                    String note = noteInput.getText().toString();
                    String date = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date());

                    if (db.updateTransaction(t.getId(), selectedType, Integer.parseInt(amountStr), note, date)) {
                        Toast.makeText(this, "Đã cập nhật", Toast.LENGTH_SHORT).show();
                        load();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void updateCategoryList(AutoCompleteTextView spinner, String type) {
        // Map db types to display types
        String dbType = type.equals("Thu") ? "income" : "expense";
        List<Category> all = db.getCategoriesByUser(userId);
        List<String> filtered = new ArrayList<>();
        for (Category c : all) {
            if (c.type.equals(dbType)) filtered.add(c.name);
        }
        spinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, filtered));
        spinner.setText("", false); // Clear current selection when type changes
    }
}
