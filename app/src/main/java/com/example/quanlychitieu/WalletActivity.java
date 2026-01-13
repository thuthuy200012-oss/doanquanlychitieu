package com.example.quanlychitieu;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quanlychitieu.database.DatabaseHelper;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.List;

public class WalletActivity extends AppCompatActivity {

    private RecyclerView rvWallets;
    private FloatingActionButton btnAddWallet;
    private DatabaseHelper db;
    private int userId;
    private WalletAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_wallet);

        initViews();
        db = new DatabaseHelper(this);

        userId = getIntent().getIntExtra("USER_ID", -1);
        if (userId == -1) {
            Toast.makeText(this, "Không có User ID!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadWallets();

        btnAddWallet.setOnClickListener(v -> showAddWalletDialog());
    }

    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        rvWallets = findViewById(R.id.rvWallets);
        btnAddWallet = findViewById(R.id.btnAddWallet);
        rvWallets.setLayoutManager(new LinearLayoutManager(this));
    }

    private void loadWallets() {
        List<Wallet> wallets = db.getWalletsByUser(userId);
        adapter = new WalletAdapter(wallets);
        rvWallets.setAdapter(adapter);
    }

    private void showAddWalletDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_wallet, null);
        TextInputLayout tilName = dialogView.findViewById(R.id.tilWalletName);
        TextInputLayout tilBalance = dialogView.findViewById(R.id.tilWalletBalance);
        TextInputEditText edtName = dialogView.findViewById(R.id.edtWalletName);
        TextInputEditText edtBalance = dialogView.findViewById(R.id.edtWalletBalance);

        new MaterialAlertDialogBuilder(this)
                .setTitle("Thêm ví mới")
                .setView(dialogView)
                .setPositiveButton("Thêm", (dialog, which) -> {
                    String name = edtName.getText().toString().trim();
                    String balanceStr = edtBalance.getText().toString().trim();

                    if (name.isEmpty()) {
                        Toast.makeText(this, "Tên ví không được để trống", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int balance = 0;
                    try {
                        if (!balanceStr.isEmpty()) {
                            balance = Integer.parseInt(balanceStr);
                        }
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Số dư không hợp lệ", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (db.addWallet(userId, name, balance)) {
                        Toast.makeText(this, "Thêm ví thành công", Toast.LENGTH_SHORT).show();
                        loadWallets();
                    } else {
                        Toast.makeText(this, "Lỗi khi thêm ví", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
}
