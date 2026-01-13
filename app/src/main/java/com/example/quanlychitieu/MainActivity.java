package com.example.quanlychitieu;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quanlychitieu.database.DatabaseHelper;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private TextView txtNoPlans, txtProfileName, txtMonthlyIncome, txtFutureProjection,
            txtTotalIncomeAllTime, txtExpenseStatus, txtExpenseAlertDetail, txtLastUpdated;
    private LinearProgressIndicator expenseAlertProgress;
    private RecyclerView rvPlans;
    private FloatingActionButton fabAddPlan;
    private BottomNavigationView bottomNavigation;
    private ImageView btnRules, imgAvatar;
    private Chip btnChangePass, btnSupport, btnLogout;
    private MaterialCardView btnUpdateAvatar;
    private MaterialButton btnViewAllPlans;

    private DatabaseHelper db;
    private int userId;
    private PlanAdapter adapter;
    private static final DecimalFormat formatter = new DecimalFormat("#,###");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new DatabaseHelper(this);
        userId = getIntent().getIntExtra("USER_ID", -1);
        if (userId == -1) {
            Toast.makeText(this, "Không tìm thấy thông tin người dùng!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        setupNavigation();
        setupAccountActions();
        loadDashboardData();
        loadPlans();

        fabAddPlan.setOnClickListener(v -> showAddPlanDialog());

        // Thiết lập sự kiện cho nút xem tất cả kế hoạch
        if (btnViewAllPlans != null) {
            btnViewAllPlans.setOnClickListener(v -> {
                // Có thể thêm chức năng xem tất cả kế hoạch ở đây
                Toast.makeText(this, "Xem tất cả kế hoạch", Toast.LENGTH_SHORT).show();
            });
        }
    }

    private void initViews() {
        txtNoPlans = findViewById(R.id.txtNoPlans);
        txtProfileName = findViewById(R.id.txtProfileName);
        txtMonthlyIncome = findViewById(R.id.txtMonthlyIncome);
        txtFutureProjection = findViewById(R.id.txtFutureProjection);
        txtTotalIncomeAllTime = findViewById(R.id.txtTotalIncomeAllTime);
        txtExpenseStatus = findViewById(R.id.txtExpenseStatus);
        txtExpenseAlertDetail = findViewById(R.id.txtExpenseAlertDetail);
        txtLastUpdated = findViewById(R.id.txtLastUpdated);
        expenseAlertProgress = findViewById(R.id.expenseAlertProgress);

        rvPlans = findViewById(R.id.rvPlans);
        fabAddPlan = findViewById(R.id.fabAddPlan);
        bottomNavigation = findViewById(R.id.bottomNavigation);
        btnViewAllPlans = findViewById(R.id.btnViewAllPlans);

        btnRules = findViewById(R.id.btnRules);
        imgAvatar = findViewById(R.id.imgAvatar);
        btnChangePass = findViewById(R.id.btnChangePass);
        btnSupport = findViewById(R.id.btnSupport);
        btnLogout = findViewById(R.id.btnLogout);
        btnUpdateAvatar = findViewById(R.id.btnUpdateAvatar);

        rvPlans.setLayoutManager(new LinearLayoutManager(this));

        // Cập nhật thời gian
        if (txtLastUpdated != null) {
            String currentTime = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date());
            txtLastUpdated.setText("Cập nhật: " + currentTime);
        }
    }

    private void setupAccountActions() {
        // Sử dụng btnUpdateAvatar cho sự kiện click
        btnUpdateAvatar.setOnClickListener(v -> showProfileDialog());

        btnRules.setOnClickListener(v -> {
            new MaterialAlertDialogBuilder(this)
                    .setTitle("Điều khoản sử dụng")
                    .setMessage("1. Ghi chép chi tiêu mỗi ngày.\n2. Tiết kiệm trước khi chi tiêu.\n3. Quản lý ví cẩn thận.")
                    .setPositiveButton("Đã hiểu", null)
                    .show();
        });

        btnChangePass.setOnClickListener(v -> Toast.makeText(this, "Tính năng đổi mật khẩu", Toast.LENGTH_SHORT).show());

        btnSupport.setOnClickListener(v -> Toast.makeText(this, "Liên hệ hỗ trợ: support@quanlychitieu.vn", Toast.LENGTH_SHORT).show());

        btnLogout.setOnClickListener(v -> {
            new MaterialAlertDialogBuilder(this)
                    .setTitle("Đăng xuất")
                    .setMessage("Bạn có chắc chắn muốn đăng xuất?")
                    .setPositiveButton("Đăng xuất", (dialog, which) -> {
                        startActivity(new Intent(this, LoginActivity.class));
                        finish();
                    })
                    .setNegativeButton("Hủy", null)
                    .show();
        });
    }

    private void showProfileDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_profile, null);

        TextView txtUsername = dialogView.findViewById(R.id.txtProfileUsername);
        TextView txtBalance = dialogView.findViewById(R.id.txtProfileBalance);
        TextView txtWallets = dialogView.findViewById(R.id.txtProfileWallets);
        TextView txtPlans = dialogView.findViewById(R.id.txtProfilePlans);
        TextView txtTransactions = dialogView.findViewById(R.id.txtProfileTransactions);

        String username = db.getUsernameById(userId);
        int totalBalance = db.getTotalBalance(userId);
        int walletCount = db.getWalletsByUser(userId).size();
        int planCount = db.getPlansByUser(userId).size();
        int transactionCount = db.getTransactionsByUser(userId).size();

        txtUsername.setText(username);
        txtBalance.setText(formatter.format(totalBalance) + " VND");
        txtWallets.setText(String.valueOf(walletCount));
        txtPlans.setText(String.valueOf(planCount));
        txtTransactions.setText(String.valueOf(transactionCount));

        new MaterialAlertDialogBuilder(this)
                .setView(dialogView)
                .setPositiveButton("Đóng", null)
                .show();
    }

    private void setupNavigation() {
        bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_wallets) {
                navigateTo(WalletActivity.class);
                return true;
            } else if (id == R.id.nav_transactions) {
                navigateTo(TransactionActivity.class);
                return true;
            } else if (id == R.id.nav_categories) {
                navigateTo(CategoryActivity.class);
                return true;
            } else if (id == R.id.nav_reports) {
                navigateTo(ReportActivity.class);
                return true;
            }
            return false;
        });
    }

    private void navigateTo(Class<?> cls) {
        Intent intent = new Intent(this, cls);
        intent.putExtra("USER_ID", userId);
        startActivity(intent);
    }

    private void loadDashboardData() {
        String currentMonth = new SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(new Date());

        int monthlyIncome = db.getMonthlyAmountByType(userId, "Thu", currentMonth);
        int totalIncome = db.getTotalAmountByType(userId, "Thu");
        int totalExpense = db.getTotalAmountByType(userId, "Chi");

        String username = db.getUsernameById(userId);
        if (username != null && !username.isEmpty()) {
            txtProfileName.setText(username);
        }

        txtMonthlyIncome.setText(formatter.format(monthlyIncome) + "đ");
        txtTotalIncomeAllTime.setText(formatter.format(totalIncome) + "đ");

        // Cập nhật thời gian
        if (txtLastUpdated != null) {
            String currentTime = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date());
            txtLastUpdated.setText("Cập nhật: " + currentTime);
        }

        // Expense Alert Logic
        if (totalIncome > 0) {
            int percentage = (int) ((totalExpense * 100.0) / totalIncome);
            expenseAlertProgress.setProgress(percentage);
            txtExpenseAlertDetail.setText(percentage + "% chi tiêu");

            if (percentage < 50) {
                txtExpenseStatus.setText("An toàn");
                txtExpenseStatus.setTextColor(Color.parseColor("#4CAF50"));
                expenseAlertProgress.setIndicatorColor(Color.parseColor("#4CAF50"));
            } else if (percentage < 80) {
                txtExpenseStatus.setText("Cảnh báo");
                txtExpenseStatus.setTextColor(Color.parseColor("#FFC107"));
                expenseAlertProgress.setIndicatorColor(Color.parseColor("#FFC107"));
            } else {
                txtExpenseStatus.setText("Nguy hiểm");
                txtExpenseStatus.setTextColor(Color.parseColor("#F44336"));
                expenseAlertProgress.setIndicatorColor(Color.parseColor("#F44336"));
            }
        } else {
            expenseAlertProgress.setProgress(0);
            txtExpenseStatus.setText("N/A");
            txtExpenseAlertDetail.setText("Chưa có dữ liệu thu nhập");
        }

        // Future Projection (Sum of targets - Sum of saved)
        List<Plan> plans = db.getPlansByUser(userId);
        int totalGap = 0;
        for (Plan p : plans) {
            totalGap += (p.getTargetAmount() - p.getSavedAmount());
        }
        txtFutureProjection.setText(formatter.format(Math.max(0, totalGap)) + "đ");
    }

    private void loadPlans() {
        List<Plan> plans = db.getPlansByUser(userId);
        if (plans.isEmpty()) {
            txtNoPlans.setVisibility(View.VISIBLE);
            rvPlans.setVisibility(View.GONE);
        } else {
            txtNoPlans.setVisibility(View.GONE);
            rvPlans.setVisibility(View.VISIBLE);

            adapter = new PlanAdapter(plans, new PlanAdapter.OnPlanClickListener() {
                @Override
                public void onEdit(Plan plan) {
                    showEditPlanDialog(plan);
                }

                @Override
                public void onDelete(Plan plan) {
                    new MaterialAlertDialogBuilder(MainActivity.this)
                            .setTitle("Xóa kế hoạch")
                            .setMessage("Bạn có chắc chắn muốn xóa kế hoạch này?")
                            .setPositiveButton("Xóa", (dialog, which) -> {
                                if (db.deletePlan(plan.getId())) {
                                    Toast.makeText(MainActivity.this, "Đã xóa kế hoạch", Toast.LENGTH_SHORT).show();
                                    loadPlans();
                                    loadDashboardData();
                                }
                            })
                            .setNegativeButton("Hủy", null)
                            .show();
                }
            });
            rvPlans.setAdapter(adapter);
        }
    }

    private void showAddPlanDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_plan, null);
        TextInputEditText edtName = dialogView.findViewById(R.id.edtPlanName);
        TextInputEditText edtTarget = dialogView.findViewById(R.id.edtPlanTarget);
        TextInputEditText edtDate = dialogView.findViewById(R.id.edtPlanDate);

        new MaterialAlertDialogBuilder(this)
                .setTitle("Thêm kế hoạch mới")
                .setView(dialogView)
                .setPositiveButton("Thêm", (dialog, which) -> {
                    String name = edtName.getText().toString().trim();
                    String targetStr = edtTarget.getText().toString().trim();
                    String date = edtDate.getText().toString().trim();

                    if (name.isEmpty() || targetStr.isEmpty() || date.isEmpty()) {
                        Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int target = Integer.parseInt(targetStr);
                    if (db.addPlan(userId, name, target, date)) {
                        Toast.makeText(this, "Đã thêm kế hoạch", Toast.LENGTH_SHORT).show();
                        loadPlans();
                        loadDashboardData();
                    } else {
                        Toast.makeText(this, "Lỗi khi thêm kế hoạch", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void showEditPlanDialog(Plan plan) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_edit_plan, null);
        TextInputEditText edtName = dialogView.findViewById(R.id.edtEditPlanName);
        TextInputEditText edtTarget = dialogView.findViewById(R.id.edtEditPlanTarget);
        TextInputEditText edtSaved = dialogView.findViewById(R.id.edtEditPlanSaved);
        TextInputEditText edtDate = dialogView.findViewById(R.id.edtEditPlanDate);

        edtName.setText(plan.getName());
        edtTarget.setText(String.valueOf(plan.getTargetAmount()));
        edtSaved.setText(String.valueOf(plan.getSavedAmount()));
        edtDate.setText(plan.getEndDate());

        new MaterialAlertDialogBuilder(this)
                .setTitle("Chỉnh sửa kế hoạch")
                .setView(dialogView)
                .setPositiveButton("Lưu", (dialog, which) -> {
                    String name = edtName.getText().toString().trim();
                    String targetStr = edtTarget.getText().toString().trim();
                    String savedStr = edtSaved.getText().toString().trim();
                    String date = edtDate.getText().toString().trim();

                    if (name.isEmpty() || targetStr.isEmpty() || savedStr.isEmpty() || date.isEmpty()) {
                        Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int target = Integer.parseInt(targetStr);
                    int saved = Integer.parseInt(savedStr);

                    if (db.updatePlan(plan.getId(), name, target, saved, date)) {
                        Toast.makeText(this, "Đã cập nhật kế hoạch", Toast.LENGTH_SHORT).show();
                        loadPlans();
                        loadDashboardData();
                    } else {
                        Toast.makeText(this, "Lỗi khi cập nhật kế hoạch", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDashboardData();
        loadPlans();
    }
}