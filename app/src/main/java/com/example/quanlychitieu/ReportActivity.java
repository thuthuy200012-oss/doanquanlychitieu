package com.example.quanlychitieu;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quanlychitieu.database.DatabaseHelper;

import java.text.DecimalFormat;
import java.util.List;

public class ReportActivity extends AppCompatActivity {

    private TextView txtTotalIncome, txtTotalExpense;
    private RecyclerView rvTransactions;
    private DatabaseHelper db;
    private int userId;
    private TransactionAdapter adapter;
    private static final DecimalFormat formatter = new DecimalFormat("#,###");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report);

        initViews();
        db = new DatabaseHelper(this);
        userId = getIntent().getIntExtra("USER_ID", -1);

        if (userId == -1) {
            Toast.makeText(this, "Không tìm thấy User ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadReport();
    }

    private void initViews() {
        txtTotalIncome = findViewById(R.id.txtTotalIncome);
        txtTotalExpense = findViewById(R.id.txtTotalExpense);
        rvTransactions = findViewById(R.id.rvTransactions);
        rvTransactions.setLayoutManager(new LinearLayoutManager(this));
    }

    private void loadReport() {
        // Tổng thu/chi - Sử dụng "Thu" và "Chi" để khớp với database
        int totalIncome = db.getTotalAmountByType(userId, "Thu");
        int totalExpense = db.getTotalAmountByType(userId, "Chi");

        txtTotalIncome.setText("Tổng thu: " + formatter.format(totalIncome) + " VND");
        txtTotalExpense.setText("Tổng chi: " + formatter.format(totalExpense) + " VND");

        // Lấy danh sách giao dịch
        List<Transaction> transactions = db.getTransactionsByUser(userId);

        // Khởi tạo adapter với listener rỗng (vì ở báo cáo thường chỉ xem)
        adapter = new TransactionAdapter(transactions, new TransactionAdapter.OnTransactionClickListener() {
            @Override
            public void onEdit(Transaction t) {
                // Có thể thêm tính năng sửa nếu cần
            }

            @Override
            public void onDelete(Transaction t) {
                // Có thể thêm tính năng xóa nếu cần
            }
        });
        
        rvTransactions.setAdapter(adapter);
    }
}
