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

public class InspectorMainActivity extends AppCompatActivity {

    private UserSessionManager sessionManager;
    private LinearLayout containerQueue, containerHistory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_inspector);

        sessionManager = new UserSessionManager(this);

        View mainView = findViewById(android.R.id.content);
        ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        containerQueue = findViewById(R.id.container_inspector_queue);
        containerHistory = findViewById(R.id.container_inspector_history);

        findViewById(R.id.btn_inspector_logout).setOnClickListener(v -> performSignOut());
        findViewById(R.id.btn_inspector_menu).setOnClickListener(v -> showToast("City Inspector Portal • Field Inspection Unit"));

        loadInspectorQueue();
    }

    private void loadInspectorQueue() {
        if (sessionManager == null || containerQueue == null) return;
        containerQueue.removeAllViews();

        JSONArray history = sessionManager.getPermitHistory();
        int activeCount = 0;
        int completedCount = 0;

        for (int i = 0; i < history.length(); i++) {
            try {
                JSONObject obj = history.getJSONObject(i);
                String status = obj.optString("status", "Pending");
                if (status.equalsIgnoreCase("Accepted") ||
                    status.equalsIgnoreCase("Approved") ||
                    status.equalsIgnoreCase("Inspected - Passed")) {
                    completedCount++;
                } else {
                    activeCount++;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        TextView tvScheduled = findViewById(R.id.tv_inspector_scheduled);
        TextView tvCompleted = findViewById(R.id.tv_inspector_completed);
        if (tvScheduled != null) tvScheduled.setText(String.valueOf(activeCount));
        if (tvCompleted != null) tvCompleted.setText(String.valueOf(completedCount));

        // 1. Populate Active Queue
        for (int i = 0; i < history.length(); i++) {
            try {
                final int index = i;
                JSONObject obj = history.getJSONObject(index);
                String status = obj.optString("status", "Pending");

                if (status.equalsIgnoreCase("Accepted") ||
                    status.equalsIgnoreCase("Approved") ||
                    status.equalsIgnoreCase("Inspected - Passed")) {
                    continue;
                }

                View itemView = LayoutInflater.from(this).inflate(R.layout.item_permit_history, containerQueue, false);

                TextView tvBusiness = itemView.findViewById(R.id.tv_history_business);
                TextView tvType = itemView.findViewById(R.id.tv_history_type);
                TextView tvAppNo = itemView.findViewById(R.id.tv_history_appno);
                TextView tvDate = itemView.findViewById(R.id.tv_history_date);
                TextView tvStatus = itemView.findViewById(R.id.tv_history_status);

                String business = obj.optString("businessName", "Business");
                String permitType = obj.optString("permitType", "Permit");
                String appNo = obj.optString("appNo", "VC-2025-000");
                String date = obj.optString("date", "Just now");

                if (tvBusiness != null) tvBusiness.setText(business);
                if (tvType != null) tvType.setText(permitType);
                if (tvAppNo != null) tvAppNo.setText("App No: " + appNo);
                if (tvDate != null) tvDate.setText("Submitted: " + date);
                if (tvStatus != null) tvStatus.setText("Inspection: " + status);

                itemView.setOnClickListener(v -> {
                    new AlertDialog.Builder(this)
                            .setTitle("Site Inspection Review")
                            .setMessage("Establishment: " + business + "\nType: " + permitType + "\nApp No: " + appNo + "\n\nMark inspection result:")
                            .setPositiveButton("Pass & Certify", (dialog, which) -> {
                                sessionManager.updatePermitStatus(index, "Inspected - Passed");
                                loadInspectorQueue();
                                showToast("Site inspection for '" + business + "' certified as PASSED!");
                            })
                            .setNegativeButton("Require Re-Inspection", (dialog, which) -> {
                                sessionManager.updatePermitStatus(index, "Re-Inspection Needed");
                                loadInspectorQueue();
                                showToast("Marked as requiring re-inspection.");
                            })
                            .setNeutralButton("Cancel", null)
                            .show();
                });

                containerQueue.addView(itemView);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if (activeCount == 0) {
            TextView tvEmpty = new TextView(this);
            tvEmpty.setText("No active site inspections queued.");
            tvEmpty.setTextColor(getResources().getColor(R.color.text_secondary));
            tvEmpty.setPadding(16, 16, 16, 16);
            containerQueue.addView(tvEmpty);
        }

        // 2. Populate Completed History
        if (containerHistory != null) {
            containerHistory.removeAllViews();
            int historyCount = 0;
            for (int i = 0; i < history.length(); i++) {
                try {
                    JSONObject obj = history.getJSONObject(i);
                    String status = obj.optString("status", "Pending");

                    if (!status.equalsIgnoreCase("Accepted") &&
                        !status.equalsIgnoreCase("Approved") &&
                        !status.equalsIgnoreCase("Inspected - Passed")) {
                        continue;
                    }

                    historyCount++;
                    View itemView = LayoutInflater.from(this).inflate(R.layout.item_permit_history, containerHistory, false);

                    TextView tvBusiness = itemView.findViewById(R.id.tv_history_business);
                    TextView tvType = itemView.findViewById(R.id.tv_history_type);
                    TextView tvAppNo = itemView.findViewById(R.id.tv_history_appno);
                    TextView tvDate = itemView.findViewById(R.id.tv_history_date);
                    TextView tvStatus = itemView.findViewById(R.id.tv_history_status);

                    String business = obj.optString("businessName", "Business");
                    String permitType = obj.optString("permitType", "Permit");
                    String appNo = obj.optString("appNo", "VC-2025-000");
                    String date = obj.optString("date", "Just now");

                    if (tvBusiness != null) tvBusiness.setText(business);
                    if (tvType != null) tvType.setText(permitType);
                    if (tvAppNo != null) tvAppNo.setText("App No: " + appNo);
                    if (tvDate != null) tvDate.setText("Submitted: " + date);
                    if (tvStatus != null) {
                        tvStatus.setText(status);
                        tvStatus.setBackgroundResource(R.drawable.bg_green_banner);
                        tvStatus.setTextColor(getResources().getColor(R.color.accent_green));
                    }

                    containerHistory.addView(itemView);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            if (historyCount == 0) {
                TextView tvEmpty = new TextView(this);
                tvEmpty.setText("No completed inspection history yet.");
                tvEmpty.setTextColor(getResources().getColor(R.color.text_secondary));
                tvEmpty.setPadding(16, 16, 16, 16);
                containerHistory.addView(tvEmpty);
            }
        }
    }

    private void performSignOut() {
        if (sessionManager != null) {
            sessionManager.logoutUser();
        }
        showToast("Inspector signed out successfully");
        Intent intent = new Intent(this, LoginActivity.class);
        startActivity(intent);
        finish();
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
