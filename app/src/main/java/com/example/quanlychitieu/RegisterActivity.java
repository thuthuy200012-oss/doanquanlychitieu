package com.example.quanlychitieu;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.quanlychitieu.database.DatabaseHelper;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class RegisterActivity extends AppCompatActivity {

    private TextInputEditText edtNewUser, edtNewPass, edtConfirmPass;
    private TextInputLayout tilNewUser, tilNewPass, tilConfirmPass;
    private MaterialButton btnRegister;
    private TextView txtLoginLink;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        initViews();
        db = new DatabaseHelper(this);

        btnRegister.setOnClickListener(v -> {
            if (validateInput()) {
                performRegistration();
            }
        });

        txtLoginLink.setOnClickListener(v -> {
            finish(); // Back to LoginActivity
        });
    }

    private void initViews() {
        edtNewUser = findViewById(R.id.edtNewUser);
        edtNewPass = findViewById(R.id.edtNewPass);
        edtConfirmPass = findViewById(R.id.edtConfirmPass);
        tilNewUser = findViewById(R.id.tilNewUser);
        tilNewPass = findViewById(R.id.tilNewPass);
        tilConfirmPass = findViewById(R.id.tilConfirmPass);
        btnRegister = findViewById(R.id.btnRegister);
        txtLoginLink = findViewById(R.id.txtLoginLink);
    }

    private boolean validateInput() {
        boolean isValid = true;
        String user = edtNewUser.getText().toString().trim();
        String pass = edtNewPass.getText().toString().trim();
        String confirmPass = edtConfirmPass.getText().toString().trim();

        if (user.isEmpty()) {
            tilNewUser.setError("Vui lòng nhập tên đăng nhập");
            isValid = false;
        } else {
            tilNewUser.setError(null);
        }

        if (pass.isEmpty()) {
            tilNewPass.setError("Vui lòng nhập mật khẩu");
            isValid = false;
        } else if (pass.length() < 6) {
            tilNewPass.setError("Mật khẩu phải có ít nhất 6 ký tự");
            isValid = false;
        } else {
            tilNewPass.setError(null);
        }

        if (confirmPass.isEmpty()) {
            tilConfirmPass.setError("Vui lòng xác nhận mật khẩu");
            isValid = false;
        } else if (!confirmPass.equals(pass)) {
            tilConfirmPass.setError("Mật khẩu xác nhận không khớp");
            isValid = false;
        } else {
            tilConfirmPass.setError(null);
        }

        return isValid;
    }

    private void performRegistration() {
        String user = edtNewUser.getText().toString().trim();
        String pass = edtNewPass.getText().toString().trim();

        boolean success = db.register(user, pass);
        if (success) {
            Toast.makeText(this, "Đăng ký thành công!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            tilNewUser.setError("Tên đăng nhập đã tồn tại");
        }
    }
}
