package com.example.onlinepermitmanagementsystem;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class RegisterActivity extends AppCompatActivity {

    private EditText etFullName;
    private EditText etDob;
    private EditText etCivilStatus;
    private EditText etPhone;
    private EditText etEmail;
    private EditText etPassword;
    private EditText etBarangay;
    private EditText etBusinessName;
    private EditText etTin;
    private CheckBox cbTerms;
    private UserSessionManager sessionManager;
    private UserDatabaseManager databaseManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);

        sessionManager = new UserSessionManager(this);
        databaseManager = new UserDatabaseManager(this);

        View mainView = findViewById(android.R.id.content);
        ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        etFullName = findViewById(R.id.et_reg_fullname);
        etDob = findViewById(R.id.et_reg_dob);
        etCivilStatus = findViewById(R.id.et_reg_civil_status);
        etPhone = findViewById(R.id.et_reg_phone);
        etEmail = findViewById(R.id.et_reg_email);
        etPassword = findViewById(R.id.et_reg_password);
        etBarangay = findViewById(R.id.et_reg_barangay);
        etBusinessName = findViewById(R.id.et_reg_business_name);
        etTin = findViewById(R.id.et_reg_tin);
        cbTerms = findViewById(R.id.cb_reg_terms);

        Button btnSubmit = findViewById(R.id.btn_reg_submit);
        TextView btnLoginLink = findViewById(R.id.btn_reg_login_link);

        if (btnSubmit != null) {
            btnSubmit.setOnClickListener(v -> performRegistration());
        }

        if (btnLoginLink != null) {
            btnLoginLink.setOnClickListener(v -> {
                Intent intent = new Intent(this, LoginActivity.class);
                startActivity(intent);
                finish();
            });
        }
    }

    private void performRegistration() {
        String fullName = etFullName != null ? etFullName.getText().toString().trim() : "";
        String dob = etDob != null ? etDob.getText().toString().trim() : "";
        String civilStatus = etCivilStatus != null ? etCivilStatus.getText().toString().trim() : "";
        String phone = etPhone != null ? etPhone.getText().toString().trim() : "";
        String email = etEmail != null ? etEmail.getText().toString().trim() : "";
        String password = etPassword != null ? etPassword.getText().toString().trim() : "";
        String barangay = etBarangay != null ? etBarangay.getText().toString().trim() : "";
        String businessName = etBusinessName != null ? etBusinessName.getText().toString().trim() : "";
        String tin = etTin != null ? etTin.getText().toString().trim() : "";

        if (fullName.isEmpty()) {
            Toast.makeText(this, "Please enter your full name", Toast.LENGTH_SHORT).show();
            return;
        }

        if (phone.isEmpty()) {
            Toast.makeText(this, "Please enter your mobile phone number", Toast.LENGTH_SHORT).show();
            return;
        }

        if (email.isEmpty()) {
            Toast.makeText(this, "Please enter your email address", Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < 6) {
            Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
            return;
        }

        if (cbTerms != null && !cbTerms.isChecked()) {
            Toast.makeText(this, "Please agree to the Valencia LGU Data Privacy Policy", Toast.LENGTH_SHORT).show();
            return;
        }

        if (dob.isEmpty()) {
            dob = "Jan 02, 2000";
        }

        if (civilStatus.isEmpty()) {
            civilStatus = "Single";
        }

        if (barangay.isEmpty()) {
            barangay = "Barangay Poblacion, Valencia City, Bukidnon";
        }

        if (businessName.isEmpty()) {
            businessName = fullName + " Enterprise";
        }

        if (tin.isEmpty()) {
            tin = "123-456-789-000";
        }

        String citizenId = "VC-2025-" + (100000 + (int) (Math.random() * 899999));
        String businessLocation = "Sayre Highway, Poblacion, Valencia City, Bukidnon";
        String dti = "DTI-2025-" + (100000 + (int) (Math.random() * 899999));
        String taxClearance = "TC-2025-" + (10000 + (int) (Math.random() * 89999));

        UserAccount newAccount = new UserAccount(
                fullName, email, phone, dob, civilStatus,
                "Registered Citizen & Business Owner", citizenId,
                barangay, businessName, businessLocation, tin, dti, taxClearance, password
        );

        // Save to Registered Accounts Database
        if (databaseManager != null) {
            databaseManager.saveAccount(newAccount);
        }

        // Save to Active User Session
        if (sessionManager != null) {
            sessionManager.saveUserFullSession(
                    fullName, email, phone, dob, civilStatus,
                    "Registered Citizen & Business Owner", citizenId,
                    barangay, businessName, businessLocation, tin, dti, taxClearance
            );
        }

        Toast.makeText(this, "Welcome " + fullName + "! Registration successful.", Toast.LENGTH_LONG).show();

        Intent intent = new Intent(this, MainActivity.class);
        startActivity(intent);
        finish();
    }
}