package com.example.onlinepermitmanagementsystem;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomsheet.BottomSheetDialog;

import org.json.JSONArray;
import org.json.JSONObject;

public class AdminMainActivity extends AppCompatActivity {

    private UserSessionManager sessionManager;
    private TextView tvStatPending, tvStatApproved, tvStatRejected, tvStatTotal;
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
        tvStatRejected = findViewById(R.id.tv_stat_rejected);
        tvStatTotal = findViewById(R.id.tv_stat_total);
        containerApplications = findViewById(R.id.container_admin_applications);

        findViewById(R.id.btn_admin_logout).setOnClickListener(v -> performSignOut());
        findViewById(R.id.btn_admin_menu).setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("LGU Admin Navigation")
                    .setMessage("Authorized Administrator Access\n\nWould you like to access the LGU Citizen Portal view?")
                    .setPositiveButton("Open LGU Citizen Portal", (dialog, which) -> {
                        Intent intent = new Intent(this, MainActivity.class);
                        startActivity(intent);
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        findViewById(R.id.btn_admin_manage_permits).setOnClickListener(v -> showManagePermitsDialog());
        findViewById(R.id.btn_admin_inspectors).setOnClickListener(v -> showInspectorsDialog());
        findViewById(R.id.btn_admin_analytics).setOnClickListener(v -> showAnalyticsDialog());

        loadAdminData();
    }

    private void showManagePermitsDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Manage & Review Permit Applications")
                .setMessage("Review all active permit applications from the queue below. Tap any application card to inspect details and approve or reject submissions.")
                .setPositiveButton("OK", null)
                .show();
    }

    private void showInspectorsDialog() {
        new AlertDialog.Builder(this)
                .setTitle("City Inspector Directory")
                .setMessage("Authorized LGU Inspectors:\n\n• Engr. Henry Curtis\n  Building Inspector (₱450 / inspection)\n\n• Engr. Michael Harvey\n  Electrical Inspector (₱550 / inspection)\n\n• Arch. Craig Arnold\n  Zoning Administrator (₱400 / inspection)\n\n• Engr. Ortiz Wheeler\n  Sanitary Inspector (₱600 / inspection)\n\n• Engr. Curtis Michael\n  Fire Safety Officer (₱450 / inspection)")
                .setPositiveButton("Close", null)
                .show();
    }

    private void showAnalyticsDialog() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_analytics_dashboard, null);
        dialog.setContentView(view);

        view.findViewById(R.id.btn_close_analytics).setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void loadAdminData() {
        if (sessionManager == null) return;
        JSONArray history = sessionManager.getPermitHistory();

        int total = history.length();
        int pending = 0;
        int approved = 0;
        int rejected = 0;

        for (int i = 0; i < total; i++) {
            try {
                JSONObject obj = history.getJSONObject(i);
                String status = obj.optString("status", "Pending");
                if (status.equalsIgnoreCase("Accepted") || status.equalsIgnoreCase("Approved") || status.equalsIgnoreCase("Inspected - Passed")) {
                    approved++;
                } else if (status.equalsIgnoreCase("Rejected")) {
                    rejected++;
                } else {
                    pending++;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if (tvStatPending != null) tvStatPending.setText(String.valueOf(pending));
        if (tvStatApproved != null) tvStatApproved.setText(String.valueOf(approved));
        if (tvStatRejected != null) tvStatRejected.setText(String.valueOf(rejected));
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
                            if (status.equalsIgnoreCase("Accepted") || status.equalsIgnoreCase("Approved") || status.equalsIgnoreCase("Inspected - Passed")) {
                                tvStatus.setBackgroundResource(R.drawable.bg_green_banner);
                                tvStatus.setTextColor(ContextCompat.getColor(this, R.color.accent_green));
                            } else if (status.equalsIgnoreCase("Rejected")) {
                                tvStatus.setBackgroundResource(R.drawable.bg_amber_banner);
                                tvStatus.setTextColor(Color.parseColor("#D32F2F"));
                            } else {
                                tvStatus.setBackgroundResource(R.drawable.bg_amber_banner);
                                tvStatus.setTextColor(ContextCompat.getColor(this, R.color.navy_primary));
                            }
                        }

                        // Admin Action on Tap: Review Application & Site Inspection Assessment Summary
                        itemView.setOnClickListener(v -> showAdminReviewDialog(obj, index));

                        containerApplications.addView(itemView);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        }
    }

    private void showAdminReviewDialog(JSONObject obj, int index) {
        if (obj == null) return;
        String business = obj.optString("businessName", "Business");
        String permitType = obj.optString("permitType", "Permit");
        String appNo = obj.optString("appNo", "VC-2025-000");

        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_site_inspection_review, null);

        TextView tvReviewBusiness = dialogView.findViewById(R.id.tv_review_business);
        TextView tvReviewPermitType = dialogView.findViewById(R.id.tv_review_permit_type);
        TextView tvReviewAppNo = dialogView.findViewById(R.id.tv_review_app_no);

        RadioButton rbGood = dialogView.findViewById(R.id.rb_maint_good);
        RadioButton rbFair = dialogView.findViewById(R.id.rb_maint_fair);
        RadioButton rbPoor = dialogView.findViewById(R.id.rb_maint_poor);

        CheckBox cbElectrical = dialogView.findViewById(R.id.cb_electrical);
        CheckBox cbWater = dialogView.findViewById(R.id.cb_water);
        CheckBox cbFire = dialogView.findViewById(R.id.cb_fire);

        EditText etNotes = dialogView.findViewById(R.id.et_inspector_notes);

        Button btnAccept = dialogView.findViewById(R.id.btn_pass_certify);
        Button btnReject = dialogView.findViewById(R.id.btn_require_reinspection);
        Button btnCancel = dialogView.findViewById(R.id.btn_cancel_review);

        if (tvReviewBusiness != null) tvReviewBusiness.setText(business);
        if (tvReviewPermitType != null) tvReviewPermitType.setText(permitType + " (Status: " + obj.optString("status", "Pending") + ")");
        if (tvReviewAppNo != null) tvReviewAppNo.setText("App No: " + appNo);

        // Pre-fill inspection assessment summary if available
        String savedMaint = obj.optString("maintenanceState", "");
        if (savedMaint.contains("Fair")) {
            if (rbFair != null) rbFair.setChecked(true);
        } else if (savedMaint.contains("Poor")) {
            if (rbPoor != null) rbPoor.setChecked(true);
        } else {
            if (rbGood != null) rbGood.setChecked(true);
        }

        if (cbElectrical != null) cbElectrical.setChecked(obj.optBoolean("electricalPass", false));
        if (cbWater != null) cbWater.setChecked(obj.optBoolean("waterPass", false));
        if (cbFire != null) cbFire.setChecked(obj.optBoolean("firePass", false));

        String notes = obj.optString("inspectorNotes", "");
        if (notes.trim().isEmpty()) {
            notes = "None";
        }
        if (etNotes != null) etNotes.setText(notes);

        // Disable all editing controls for Admin review
        if (rbGood != null) rbGood.setEnabled(false);
        if (rbFair != null) rbFair.setEnabled(false);
        if (rbPoor != null) rbPoor.setEnabled(false);
        if (cbElectrical != null) cbElectrical.setEnabled(false);
        if (cbWater != null) cbWater.setEnabled(false);
        if (cbFire != null) cbFire.setEnabled(false);
        if (etNotes != null) {
            etNotes.setEnabled(false);
            etNotes.setFocusable(false);
            etNotes.setFocusableInTouchMode(false);
        }

        // Configure Admin buttons
        if (btnAccept != null) {
            btnAccept.setText("Accept / Approve");
            btnAccept.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.accent_green)));
        }
        if (btnReject != null) {
            btnReject.setText("Reject");
            btnReject.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#D32F2F")));
        }
        if (btnCancel != null) {
            btnCancel.setText("Cancel");
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();

        if (btnCancel != null) {
            btnCancel.setOnClickListener(v -> dialog.dismiss());
        }

        if (btnAccept != null) {
            btnAccept.setOnClickListener(v -> {
                sessionManager.updatePermitStatus(index, "Accepted");
                dialog.dismiss();
                loadAdminData();
                showToast("Application for '" + business + "' APPROVED by LGU Admin.");
            });
        }

        if (btnReject != null) {
            btnReject.setOnClickListener(v -> {
                sessionManager.updatePermitStatus(index, "Rejected");
                dialog.dismiss();
                loadAdminData();
                showToast("Application for '" + business + "' REJECTED by LGU Admin.");
            });
        }

        dialog.show();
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
