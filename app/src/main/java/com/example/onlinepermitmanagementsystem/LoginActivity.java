package com.example.onlinepermitmanagementsystem;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail;
    private EditText etPassword;
    private UserSessionManager sessionManager;
    private UserDatabaseManager databaseManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        sessionManager = new UserSessionManager(this);
        databaseManager = new UserDatabaseManager(this);

        View mainView = findViewById(android.R.id.content);
        ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        etEmail = findViewById(R.id.et_login_email);
        etPassword = findViewById(R.id.et_login_password);

        Button btnSubmit = findViewById(R.id.btn_login_submit);
        Button btnDemoCitizen = findViewById(R.id.btn_demo_citizen);
        Button btnDemoInspector = findViewById(R.id.btn_demo_inspector);
        Button btnDemoAdmin = findViewById(R.id.btn_demo_admin);
        TextView btnForgotPassword = findViewById(R.id.btn_forgot_password);
        TextView btnRegister = findViewById(R.id.btn_register);

        if (btnSubmit != null) {
            btnSubmit.setOnClickListener(v -> performLogin());
        }

        if (btnDemoCitizen != null) {
            btnDemoCitizen.setOnClickListener(v -> loginWithDemoAccount("juan.delacruz@valencia.gov.ph"));
        }

        if (btnDemoInspector != null) {
            btnDemoInspector.setOnClickListener(v -> loginWithDemoAccount("henry.curtis@valencia.gov.ph"));
        }

        if (btnDemoAdmin != null) {
            btnDemoAdmin.setOnClickListener(v -> loginWithDemoAccount("admin@valenciacity.gov.ph"));
        }

        if (btnForgotPassword != null) {
            btnForgotPassword.setOnClickListener(v -> showForgotPasswordDialog());
        }

        if (btnRegister != null) {
            btnRegister.setOnClickListener(v -> {
                Intent intent = new Intent(this, RegisterActivity.class);
                startActivity(intent);
            });
        }
    }

    private void loginWithDemoAccount(String demoEmail) {
        UserAccount account = databaseManager.getAccount(demoEmail);
        if (account == null && demoEmail.equals("admin@valenciacity.gov.ph")) {
            account = new UserAccount(
                    "Valencia Super Administrator",
                    "admin@valenciacity.gov.ph",
                    "+63 917 000 0000",
                    "Jan 01, 1980",
                    "Single",
                    "Super Administrator",
                    "VC-ADMIN-001",
                    "Valencia City Hall, Poblacion, Valencia City",
                    "LGU Administration Office",
                    "City Hall, Valencia City",
                    "000-000-000-000",
                    "LGU-2025-000",
                    "TC-2025-00000",
                    "admin123"
            );
            databaseManager.saveAccount(account);
        }

        if (account != null) {
            if (etEmail != null) etEmail.setText(account.getEmail());
            if (etPassword != null) etPassword.setText(account.getPassword());
            Toast.makeText(this, "Filled credentials. Click Sign In to continue.", Toast.LENGTH_SHORT).show();
        }
    }

    private void performLogin() {
        String inputStr = etEmail != null ? etEmail.getText().toString().trim() : "";
        String password = etPassword != null ? etPassword.getText().toString().trim() : "";

        if (inputStr.isEmpty()) {
            Toast.makeText(this, "Please enter your Email or Citizen ID", Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.isEmpty()) {
            Toast.makeText(this, "Please enter your password", Toast.LENGTH_SHORT).show();
            return;
        }

        // Strict Check: Verify if account exists in database
        if (!databaseManager.isRegistered(inputStr)) {
            new AlertDialog.Builder(this)
                    .setTitle("Account Not Found ⚠️")
                    .setMessage("No registered record found for '" + inputStr + "'.\n\nPlease click 'Register Here' below to create a new account first.")
                    .setPositiveButton("Register Now", (dialog, which) -> {
                        Intent intent = new Intent(this, RegisterActivity.class);
                        startActivity(intent);
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
            return;
        }

        UserAccount account = databaseManager.getAccount(inputStr);
        if (account != null) {
            // Verify password if set
            if (!account.getPassword().isEmpty() && !account.getPassword().equals(password)) {
                Toast.makeText(this, "Incorrect password. Please try again.", Toast.LENGTH_SHORT).show();
                return;
            }

            sessionManager.saveUserFullSession(
                    account.getFullName(),
                    account.getEmail(),
                    account.getPhone(),
                    account.getDob(),
                    account.getCivilStatus(),
                    account.getRole(),
                    account.getCitizenId(),
                    account.getAddress(),
                    account.getBusinessName(),
                    account.getBusinessLocation(),
                    account.getTin(),
                    account.getDti(),
                    account.getTaxClearance()
            );

            navigateToDashboard(account.getFullName());
        }
    }

    private void navigateToDashboard(String userName) {
        Toast.makeText(this, "Welcome, " + userName + "!", Toast.LENGTH_SHORT).show();
        Intent intent;
        String email = sessionManager != null ? sessionManager.getEmail() : "";
        String role = sessionManager != null ? sessionManager.getRole() : "";

        if (email.equalsIgnoreCase("admin@valenciacity.gov.ph") || role.toLowerCase().contains("admin") || role.toLowerCase().contains("administrator")) {
            intent = new Intent(this, AdminMainActivity.class);
        } else if (email.contains("henry") || email.contains("inspector") || role.toLowerCase().contains("inspector")) {
            intent = new Intent(this, InspectorMainActivity.class);
        } else {
            intent = new Intent(this, MainActivity.class);
        }
        startActivity(intent);
        finish();
    }

    private void showForgotPasswordDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Password Recovery")
                .setMessage("To reset your account password, please contact Valencia City Hall IT Support:\n\n📧 Email: support@valenciacity.gov.ph\n📞 Hotline: (088) 828-0000")
                .setPositiveButton("OK", null)
                .show();
    }
}