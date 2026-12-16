package com.example.finalproject10;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.finalproject10.db.DatabaseHelper;
import com.example.finalproject10.db.User;
import com.example.finalproject10.utils.PasswordUtils;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class RegisterActivity extends AppCompatActivity {

    private TextInputEditText etUsername, etPassword, etFullName, etEmail, etPhone;
    private MaterialButton btnRegisterSubmit;
    private TextView tvLoginPrompt;

    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        dbHelper = new DatabaseHelper(this);

        etUsername = findViewById(R.id.etRegisterUsername);
        etPassword = findViewById(R.id.etRegisterPassword);
        etFullName = findViewById(R.id.etRegisterFullName);
        etEmail = findViewById(R.id.etRegisterEmail);
        etPhone = findViewById(R.id.etRegisterPhone);

        btnRegisterSubmit = findViewById(R.id.btnRegisterSubmit);
        tvLoginPrompt = findViewById(R.id.tvLoginPrompt);

        btnRegisterSubmit.setOnClickListener(v -> handleRegister());
        tvLoginPrompt.setOnClickListener(v -> finish());
    }

    private void handleRegister() {
        String username = etUsername.getText() != null ? etUsername.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";
        String fullName = etFullName.getText() != null ? etFullName.getText().toString().trim() : "";
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String phone = etPhone.getText() != null ? etPhone.getText().toString().trim() : "";

        if (TextUtils.isEmpty(username)) {
            etUsername.setError("Username is required");
            etUsername.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Password is required");
            etPassword.requestFocus();
            return;
        }

        if (password.length() < 8) {
            etPassword.setError("Password must be at least 8 characters long");
            etPassword.requestFocus();
            return;
        }

        if (!TextUtils.isEmpty(email) && !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Invalid email address format");
            etEmail.requestFocus();
            return;
        }

        if (dbHelper.getUserByUsername(username) != null) {
            etUsername.setError("Username already exists. Choose another.");
            etUsername.requestFocus();
            return;
        }

        String salt = PasswordUtils.generateSalt();

        User newUser = new User();
        newUser.setUsername(username);
        newUser.setPassword(password); // Will be hashed inside DatabaseHelper.registerUser
        newUser.setSalt(salt);
        newUser.setFullName(fullName.isEmpty() ? username : fullName);
        newUser.setEmail(email);
        newUser.setPhone(phone);
        newUser.setBio("User Profile");

        boolean success = dbHelper.registerUser(newUser);
        if (success) {
            Toast.makeText(this, "Registration Successful! Please log in.", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Registration failed. Try again.", Toast.LENGTH_SHORT).show();
        }
    }
}
