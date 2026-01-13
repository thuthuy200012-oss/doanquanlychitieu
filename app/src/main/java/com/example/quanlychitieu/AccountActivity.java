package com.example.quanlychitieu;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.quanlychitieu.database.DatabaseHelper;

public class AccountActivity extends AppCompatActivity {

    TextView txtUsername, txtTotalBalance;
    DatabaseHelper db;
    int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_account);

        txtUsername = findViewById(R.id.txtUsername);
        txtTotalBalance = findViewById(R.id.txtTotalBalance);

        db = new DatabaseHelper(this);
        userId = getIntent().getIntExtra("USER_ID", -1);

        if(userId == -1){
            finish();
            return;
        }

        loadAccountInfo();
    }

    private void loadAccountInfo() {
        String username = db.getUsernameById(userId);
        int totalBalance = db.getTotalBalance(userId);

        txtUsername.setText("Tên tài khoản: " + username);
        txtTotalBalance.setText("Tổng số dư: " + totalBalance + " VND");
    }
}
