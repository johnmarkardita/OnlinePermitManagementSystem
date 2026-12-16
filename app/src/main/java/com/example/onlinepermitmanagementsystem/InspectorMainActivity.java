package com.example.onlinepermitmanagementsystem;

import android.content.Intent;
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
                JSONObject obj = history.getJSONObject(i);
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
                if (tvStatus != null) {
                    if (status.equalsIgnoreCase("Re-Inspection Required") || status.equalsIgnoreCase("Re-Inspection Needed")) {
                        tvStatus.setText("Re-Inspection Required");
                        tvStatus.setBackgroundResource(R.drawable.bg_amber_banner);
                        tvStatus.setTextColor(getResources().getColor(R.color.navy_primary));
                    } else {
                        tvStatus.setText("Inspection: " + status);
                    }
                }

                boolean isReadOnly = status.equalsIgnoreCase("Inspected - Passed") || status.equalsIgnoreCase("Accepted") || status.equalsIgnoreCase("Approved");
                itemView.setOnClickListener(v -> showInspectionReviewDialog(obj, isReadOnly));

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

                    boolean isReadOnly = status.equalsIgnoreCase("Inspected - Passed") || status.equalsIgnoreCase("Accepted") || status.equalsIgnoreCase("Approved");
                    itemView.setOnClickListener(v -> showInspectionReviewDialog(obj, isReadOnly));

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

    private void showInspectionReviewDialog(JSONObject obj, boolean isReadOnly) {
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

        Button btnPassCertify = dialogView.findViewById(R.id.btn_pass_certify);
        Button btnRequireReinspection = dialogView.findViewById(R.id.btn_require_reinspection);
        Button btnCancelReview = dialogView.findViewById(R.id.btn_cancel_review);

        if (tvReviewBusiness != null) tvReviewBusiness.setText(business);
        if (tvReviewPermitType != null) tvReviewPermitType.setText(permitType + " (Status: " + obj.optString("status", "Pending") + ")");
        if (tvReviewAppNo != null) tvReviewAppNo.setText("App No: " + appNo);

        // Pre-fill if saved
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
        if (notes.trim().isEmpty() && isReadOnly) {
            notes = "None";
        }
        if (etNotes != null) etNotes.setText(notes);

        if (isReadOnly) {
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
            if (btnPassCertify != null) btnPassCertify.setVisibility(View.GONE);
            if (btnRequireReinspection != null) btnRequireReinspection.setVisibility(View.GONE);
            if (btnCancelReview != null) {
                btnCancelReview.setText("Close");
            }
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();

        if (btnCancelReview != null) {
            btnCancelReview.setOnClickListener(v -> dialog.dismiss());
        }

        if (!isReadOnly) {
            if (btnPassCertify != null) {
                btnPassCertify.setOnClickListener(v -> {
                    boolean electrical = cbElectrical != null && cbElectrical.isChecked();
                    boolean water = cbWater != null && cbWater.isChecked();
                    boolean fire = cbFire != null && cbFire.isChecked();
                    boolean isPoor = rbPoor != null && rbPoor.isChecked();

                    if (!electrical || !water || !fire || isPoor) {
                        new AlertDialog.Builder(this)
                                .setTitle("Certification Blocked")
                                .setMessage("Cannot certify: One or more facility standards failed or building state is Poor. Select 'Require Re-Inspection' instead.")
                                .setPositiveButton("OK", null)
                                .show();
                        return;
                    }

                    String maintState = (rbFair != null && rbFair.isChecked()) ? "Fair / Needs Minor Repair" : "Good / Well-Maintained";
                    String reviewNotes = etNotes != null ? etNotes.getText().toString().trim() : "";

                    sessionManager.savePermitAssessment(appNo, "Inspected - Passed", maintState, electrical, water, fire, reviewNotes);
                    dialog.dismiss();
                    loadInspectorQueue();
                    showToast("Site inspection for '" + business + "' certified as PASSED!");
                });
            }

            if (btnRequireReinspection != null) {
                btnRequireReinspection.setOnClickListener(v -> {
                    String reviewNotes = etNotes != null ? etNotes.getText().toString().trim() : "";
                    if (reviewNotes.isEmpty()) {
                        if (etNotes != null) {
                            etNotes.setError("Please specify findings or corrective instructions for re-inspection");
                            etNotes.requestFocus();
                        }
                        showToast("Inspector Notes / Findings are mandatory for re-inspection.");
                        return;
                    }

                    boolean electrical = cbElectrical != null && cbElectrical.isChecked();
                    boolean water = cbWater != null && cbWater.isChecked();
                    boolean fire = cbFire != null && cbFire.isChecked();
                    boolean isPoor = rbPoor != null && rbPoor.isChecked();
                    String maintState = isPoor ? "Poor / Hazardous" : ((rbFair != null && rbFair.isChecked()) ? "Fair / Needs Minor Repair" : "Good / Well-Maintained");

                    sessionManager.savePermitAssessment(appNo, "Re-Inspection Required", maintState, electrical, water, fire, reviewNotes);
                    dialog.dismiss();
                    loadInspectorQueue();
                    showToast("Marked as requiring re-inspection.");
                });
            }
        }

        dialog.show();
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
