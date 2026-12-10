package com.example.onlinepermitmanagementsystem;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONArray;
import org.json.JSONObject;

public class AdminMainActivity extends AppCompatActivity {

    private UserSessionManager sessionManager;
    private TextView tvStatPending, tvStatApproved, tvStatTotal;
    private LinearLayout containerApplications;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin);

        sessionManager = new UserSessionManager(this);

        View mainView = findViewById(android.R.id.content);
        ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tvStatPending = findViewById(R.id.tv_stat_pending);
        tvStatApproved = findViewById(R.id.tv_stat_approved);
        tvStatTotal = findViewById(R.id.tv_stat_total);
        containerApplications = findViewById(R.id.container_admin_applications);

        findViewById(R.id.btn_admin_logout).setOnClickListener(v -> performSignOut());
        findViewById(R.id.btn_admin_menu).setOnClickListener(v -> showToast("LGU Admin Portal • Authorized Access Only"));

        findViewById(R.id.btn_admin_manage_permits).setOnClickListener(v -> {
            showToast("Reviewing active permit queue");
            loadAdminData();
        });

        findViewById(R.id.btn_admin_inspectors).setOnClickListener(v -> {
            showToast("Managing City Inspectors Directory");
        });

        findViewById(R.id.btn_admin_analytics).setOnClickListener(v -> {
            showToast("Loading LGU Revenue & Analytics Reports");
        });

        loadAdminData();
    }

    private void loadAdminData() {
        if (sessionManager == null) return;
        JSONArray history = sessionManager.getPermitHistory();

        int total = history.length();
        int pending = 0;
        int approved = 0;

        for (int i = 0; i < total; i++) {
            try {
                JSONObject obj = history.getJSONObject(i);
                String status = obj.optString("status", "Pending");
                if (status.equalsIgnoreCase("Accepted") || status.equalsIgnoreCase("Approved")) {
                    approved++;
                } else {
                    pending++;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if (tvStatPending != null) tvStatPending.setText(String.valueOf(pending));
        if (tvStatApproved != null) tvStatApproved.setText(String.valueOf(approved));
        if (tvStatTotal != null) tvStatTotal.setText(String.valueOf(total));

        if (containerApplications != null) {
            containerApplications.removeAllViews();
            if (total == 0) {
                TextView tvEmpty = new TextView(this);
                tvEmpty.setText("No permit applications submitted yet.");
                tvEmpty.setTextColor(getResources().getColor(R.color.text_secondary));
                tvEmpty.setPadding(16, 16, 16, 16);
                containerApplications.addView(tvEmpty);
            } else {
                for (int i = 0; i < total; i++) {
                    try {
                        final int index = i;
                        JSONObject obj = history.getJSONObject(index);
                        View itemView = LayoutInflater.from(this).inflate(R.layout.item_permit_history, containerApplications, false);

                        TextView tvBusiness = itemView.findViewById(R.id.tv_history_business);
                        TextView tvType = itemView.findViewById(R.id.tv_history_type);
                        TextView tvAppNo = itemView.findViewById(R.id.tv_history_appno);
                        TextView tvDate = itemView.findViewById(R.id.tv_history_date);
                        TextView tvStatus = itemView.findViewById(R.id.tv_history_status);

                        String business = obj.optString("businessName", "Business");
                        String permitType = obj.optString("permitType", "Permit");
                        String appNo = obj.optString("appNo", "VC-2025-000");
                        String date = obj.optString("date", "Just now");
                        String status = obj.optString("status", "Pending");

                        if (tvBusiness != null) tvBusiness.setText(business);
                        if (tvType != null) tvType.setText(permitType);
                        if (tvAppNo != null) tvAppNo.setText("App No: " + appNo);
                        if (tvDate != null) tvDate.setText("Submitted: " + date);

                        if (tvStatus != null) {
                            tvStatus.setText(status);
                            if (status.equalsIgnoreCase("Accepted") || status.equalsIgnoreCase("Approved")) {
                                tvStatus.setBackgroundResource(R.drawable.bg_green_banner);
                                tvStatus.setTextColor(getResources().getColor(R.color.accent_green));
                            } else {
                                tvStatus.setBackgroundResource(R.drawable.bg_amber_banner);
                                tvStatus.setTextColor(getResources().getColor(R.color.navy_primary));
                            }
                        }

                        // Admin Action on Tap: Approve or Reject
                        itemView.setOnClickListener(v -> {
                            new AlertDialog.Builder(this)
                                    .setTitle("Admin Permit Review")
                                    .setMessage("Reviewing Application:\n\nBusiness: " + business + "\nType: " + permitType + "\nApp No: " + appNo + "\nCurrent Status: " + status + "\n\nSelect action:")
                                    .setPositiveButton("Accept / Approve", (dialog, which) -> {
                                        sessionManager.updatePermitStatus(index, "Accepted");
                                        loadAdminData();
                                        showToast("Application for '" + business + "' APPROVED by LGU Admin.");
                                    })
                                    .setNegativeButton("Reject", (dialog, which) -> {
                                        sessionManager.updatePermitStatus(index, "Rejected");
                                        loadAdminData();
                                        showToast("Application for '" + business + "' REJECTED by LGU Admin.");
                                    })
                                    .setNeutralButton("Cancel", null)
                                    .show();
                        });

                        containerApplications.addView(itemView);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        }
    }

    private void performSignOut() {
        if (sessionManager != null) {
            sessionManager.logoutUser();
        }
        showToast("Admin signed out successfully");
        Intent intent = new Intent(this, LoginActivity.class);
        startActivity(intent);
        finish();
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
