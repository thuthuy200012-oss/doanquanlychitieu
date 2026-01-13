package com.example.quanlychitieu;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quanlychitieu.database.DatabaseHelper;

import java.util.List;

public class CategoryActivity extends AppCompatActivity {

    RecyclerView rvCategories;
    Button btnAddCategory;
    DatabaseHelper db;
    int userId;
    CategoryAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category);

        rvCategories = findViewById(R.id.rvCategories);
        btnAddCategory = findViewById(R.id.btnAddCategory);

        db = new DatabaseHelper(this);
        userId = getIntent().getIntExtra("USER_ID", -1);

        if(userId == -1){
            Toast.makeText(this, "Không có User ID!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadCategories();

        btnAddCategory.setOnClickListener(v -> showAddCategoryDialog());
    }

    private void loadCategories() {
        List<Category> categories = db.getCategoriesByUser(userId);
        adapter = new CategoryAdapter(categories);
        rvCategories.setAdapter(adapter);
        rvCategories.setLayoutManager(new LinearLayoutManager(this));
    }

    private void showAddCategoryDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Thêm danh mục");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 20, 50, 10);

        final EditText edtName = new EditText(this);
        edtName.setHint("Tên danh mục");
        layout.addView(edtName);

        final EditText edtType = new EditText(this);
        edtType.setHint("Loại (income hoặc expense)");
        edtType.setInputType(InputType.TYPE_CLASS_TEXT);
        layout.addView(edtType);

        builder.setView(layout);

        builder.setPositiveButton("Thêm", (dialog, which) -> {
            String name = edtName.getText().toString().trim();
            String type = edtType.getText().toString().trim().toLowerCase();

            if(name.isEmpty() || (!type.equals("income") && !type.equals("expense"))){
                Toast.makeText(this, "Tên hoặc loại không hợp lệ", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean success = db.addCategory(userId, name, type);
            if(success){
                Toast.makeText(this, "Thêm danh mục thành công", Toast.LENGTH_SHORT).show();
                loadCategories();
            } else {
                Toast.makeText(this, "Lỗi thêm danh mục hoặc trùng tên", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Hủy", null);
        builder.show();
    }
}
