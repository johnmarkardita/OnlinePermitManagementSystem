package com.example.onlinepermitmanagementsystem;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ViewFlipper;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialog;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private ViewFlipper viewFlipper;
    private InspectorAdapter inspectorAdapter;
    private UserSessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        sessionManager = new UserSessionManager(this);

        View mainView = findViewById(R.id.main);
        ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            return insets;
        });

        viewFlipper = findViewById(R.id.view_flipper);

        setupHeaderDashboardSubtitle();
        setupInspectorRecyclerView();
        setupHeaderActions();
        setupDashboardActions();
        setupWorkplaceActions();
        setupNavigation();
    }

    private void setupHeaderDashboardSubtitle() {
        TextView tvSubtitle = findViewById(R.id.tv_dashboard_subtitle);
        if (tvSubtitle != null && sessionManager != null) {
            tvSubtitle.setText("Logged in as: " + sessionManager.getName());
        }
    }

    private void setupHeaderActions() {
        View btnMenu1 = findViewById(R.id.btn_menu);
        View btnMenu2 = findViewById(R.id.btn_menu_inspectors);
        View btnAvatar = findViewById(R.id.btn_profile_avatar);
        View btnNotification = findViewById(R.id.btn_bell_notification);

        if (btnMenu1 != null) btnMenu1.setOnClickListener(v -> showMenuDrawer());
        if (btnMenu2 != null) btnMenu2.setOnClickListener(v -> showMenuDrawer());
        if (btnAvatar != null) btnAvatar.setOnClickListener(v -> showProfileDialog());
        if (btnNotification != null) btnNotification.setOnClickListener(v -> showNotificationsDialog());
    }

    private void setupInspectorRecyclerView() {
        RecyclerView rvInspectors = findViewById(R.id.rv_inspectors_list);
        if (rvInspectors != null) {
            rvInspectors.setLayoutManager(new LinearLayoutManager(this));

            List<Inspector> inspectorList = new ArrayList<>();
            inspectorList.add(new Inspector("Engr. Henry Curtis", "Building Inspector", "₱450 / inspection", R.drawable.ic_profile_avatar, true));
            inspectorList.add(new Inspector("Engr. Michael Harvey", "Electrical Inspector", "₱550 / inspection", R.drawable.ic_profile_avatar, false));
            inspectorList.add(new Inspector("Arch. Craig Arnold", "Zoning Administrator", "₱400 / inspection", R.drawable.ic_profile_avatar, true));
            inspectorList.add(new Inspector("Engr. Ortiz Wheeler", "Sanitary Inspector", "₱600 / inspection", R.drawable.ic_profile_avatar, true));
            inspectorList.add(new Inspector("Engr. Curtis Michael", "Fire Safety Officer", "₱450 / inspection", R.drawable.ic_profile_avatar, false));

            inspectorAdapter = new InspectorAdapter(inspectorList, this::showInspectorDetailsDialog);
            rvInspectors.setAdapter(inspectorAdapter);
        }

        EditText etSearch = findViewById(R.id.et_search_inspector);
        if (etSearch != null) {
            etSearch.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    if (inspectorAdapter != null) {
                        inspectorAdapter.filter(s.toString());
                    }
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
        }
    }

    private void setupDashboardActions() {
        View btnNewRequest = findViewById(R.id.btn_dash_new_request);
        View btnInspectors = findViewById(R.id.btn_dash_inspectors);
        View btnAnalytics = findViewById(R.id.btn_dash_analytics);
        View btnPermits = findViewById(R.id.btn_dash_permits);

        if (btnNewRequest != null) {
            btnNewRequest.setOnClickListener(v -> showNewPermitRequestDialog());
        }
        if (btnInspectors != null) {
            btnInspectors.setOnClickListener(v -> {
                viewFlipper.setDisplayedChild(1);
                showToast("City Inspector Directory");
            });
        }
        if (btnAnalytics != null) {
            btnAnalytics.setOnClickListener(v -> showAnalyticsDialog());
        }
        if (btnPermits != null) {
            btnPermits.setOnClickListener(v -> showPermitProgressDialog());
        }

        loadDashboardHistory();
    }

    private void loadDashboardHistory() {
        LinearLayout containerHistory = findViewById(R.id.container_dashboard_history);
        if (containerHistory != null && sessionManager != null) {
            containerHistory.removeAllViews();
            JSONArray history = sessionManager.getPermitHistory();
            if (history.length() == 0) {
                TextView tvEmpty = new TextView(this);
                tvEmpty.setText("No permit applications submitted yet.");
                tvEmpty.setTextColor(getResources().getColor(R.color.text_secondary));
                tvEmpty.setPadding(8, 8, 8, 8);
                containerHistory.addView(tvEmpty);
            } else {
                for (int i = 0; i < history.length(); i++) {
                    try {
                        final int index = i;
                        JSONObject obj = history.getJSONObject(index);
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

                        // Clicking card lets you view/simulate status approval
                        itemView.setOnClickListener(v -> {
                            new AlertDialog.Builder(this)
                                    .setTitle("Permit Application Review")
                                    .setMessage("Business: " + business + "\nType: " + permitType + "\nApp No: " + appNo + "\nCurrent Status: " + status + "\n\nWould you like to simulate LGU approval and mark this application as ACCEPTED?")
                                    .setPositiveButton("Accept Application", (dialog, which) -> {
                                        sessionManager.updatePermitStatus(index, "Accepted");
                                        loadDashboardHistory();
                                        showToast("Application for '" + business + "' has been ACCEPTED by Valencia LGU!");
                                    })
                                    .setNegativeButton("Close", null)
                                    .show();
                        });

                        containerHistory.addView(itemView);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        }
    }

    private void setupWorkplaceActions() {
        View bannerLocation = findViewById(R.id.banner_location);
        View bannerInventory = findViewById(R.id.banner_inventory);
        View btnSchedule = findViewById(R.id.btn_action_schedule);
        View btnProgress = findViewById(R.id.btn_action_progress);
        View btnInvoice = findViewById(R.id.btn_action_invoice);

        if (bannerLocation != null) {
            bannerLocation.setOnClickListener(v -> showLocationDialog());
        }
        if (bannerInventory != null) {
            bannerInventory.setOnClickListener(v -> showFilterBottomSheet());
        }
        if (btnSchedule != null) {
            btnSchedule.setOnClickListener(v -> {
                viewFlipper.setDisplayedChild(1);
                showToast("Select an Inspector below to book site inspection");
            });
        }
        if (btnProgress != null) {
            btnProgress.setOnClickListener(v -> showPermitProgressDialog());
        }
        if (btnInvoice != null) {
            btnInvoice.setOnClickListener(v -> showInvoiceDialog());
        }
    }

    private void setupNavigation() {
        View navLeft = findViewById(R.id.nav_btn_left);
        View navFab = findViewById(R.id.nav_fab_container);
        View navRight = findViewById(R.id.nav_btn_right);

        if (navLeft != null) {
            navLeft.setOnClickListener(v -> {
                viewFlipper.setDisplayedChild(0);
                showToast("Dashboard Screen");
            });
        }

        if (navFab != null) {
            navFab.setOnClickListener(v -> showFilterBottomSheet());
        }

        if (navRight != null) {
            navRight.setOnClickListener(v -> showProfileDialog());
        }
    }

    // --- Interactive Menu Drawer & Dialog Handlers ---

    private void showNotificationsDialog() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_notifications, null);
        dialog.setContentView(view);

        View btnClear = view.findViewById(R.id.btn_clear_notifications);
        View btnClose = view.findViewById(R.id.btn_close_notifications);

        if (btnClear != null) {
            btnClear.setOnClickListener(v -> {
                showToast("All notifications marked as read");
                dialog.dismiss();
            });
        }
        if (btnClose != null) {
            btnClose.setOnClickListener(v -> dialog.dismiss());
        }

        dialog.show();
    }

    private void showMenuDrawer() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_menu_drawer, null);
        dialog.setContentView(view);

        // 1. Citizen Portal Home
        view.findViewById(R.id.menu_item_home).setOnClickListener(v -> {
            viewFlipper.setDisplayedChild(0);
            showToast("Valencia LGU Citizen Portal Home");
            dialog.dismiss();
        });

        // 2. My Citizen Profile
        view.findViewById(R.id.menu_item_profile).setOnClickListener(v -> {
            dialog.dismiss();
            showProfileDialog();
        });

        // 3. My Active Permit Applications
        view.findViewById(R.id.menu_item_permits).setOnClickListener(v -> {
            dialog.dismiss();
            showPermitProgressDialog();
        });

        // 4. Submit New Permit Request
        view.findViewById(R.id.menu_item_new_request).setOnClickListener(v -> {
            dialog.dismiss();
            showNewPermitRequestDialog();
        });

        // 5. City Inspector Directory
        view.findViewById(R.id.menu_item_inspectors).setOnClickListener(v -> {
            viewFlipper.setDisplayedChild(1);
            EditText etSearch = findViewById(R.id.et_search_inspector);
            if (etSearch != null) etSearch.requestFocus();
            showToast("City Inspector Directory");
            dialog.dismiss();
        });

        // 6. LGU Analytics Dashboard
        view.findViewById(R.id.menu_item_analytics).setOnClickListener(v -> {
            dialog.dismiss();
            showAnalyticsDialog();
        });

        // 7. App Settings & Preferences
        view.findViewById(R.id.menu_item_settings).setOnClickListener(v -> {
            dialog.dismiss();
            showSettingsDialog();
        });

        // 8. LGU Help Desk & Hotline
        view.findViewById(R.id.menu_item_help).setOnClickListener(v -> {
            dialog.dismiss();
            showHelpDeskDialog();
        });

        // 9. Sign Out
        View btnSignout = view.findViewById(R.id.menu_item_signout);
        if (btnSignout != null) {
            btnSignout.setOnClickListener(v -> {
                dialog.dismiss();
                performSignOut();
            });
        }

        dialog.show();
    }

    private void showSettingsDialog() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_settings, null);
        dialog.setContentView(view);

        Button btnClearCache = view.findViewById(R.id.btn_clear_cache);
        Button btnClose = view.findViewById(R.id.btn_close_settings);

        if (btnClearCache != null) {
            btnClearCache.setOnClickListener(v -> {
                showToast("Local offline cache cleared successfully!");
                dialog.dismiss();
            });
        }

        if (btnClose != null) {
            btnClose.setOnClickListener(v -> dialog.dismiss());
        }

        dialog.show();
    }

    private void showHelpDeskDialog() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_helpdesk, null);
        dialog.setContentView(view);

        Button btnCall = view.findViewById(R.id.btn_call_hotline);
        Button btnClose = view.findViewById(R.id.btn_close_helpdesk);

        if (btnCall != null) {
            btnCall.setOnClickListener(v -> {
                try {
                    Intent intent = new Intent(Intent.ACTION_DIAL);
                    intent.setData(Uri.parse("tel:0888280000"));
                    startActivity(intent);
                } catch (Exception e) {
                    showToast("Calling Valencia City Hall Hotline: (088) 828-0000");
                }
                dialog.dismiss();
            });
        }

        if (btnClose != null) {
            btnClose.setOnClickListener(v -> dialog.dismiss());
        }

        dialog.show();
    }

    private void showProfileDialog() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_profile_full, null);
        dialog.setContentView(view);

        TextView tvName = view.findViewById(R.id.tv_profile_name);
        TextView tvRole = view.findViewById(R.id.tv_profile_role);
        TextView tvId = view.findViewById(R.id.tv_profile_id);
        TextView tvPhone = view.findViewById(R.id.tv_profile_phone);
        TextView tvEmail = view.findViewById(R.id.tv_profile_email);
        TextView tvCivilDob = view.findViewById(R.id.tv_profile_civil_dob);
        TextView tvAddress = view.findViewById(R.id.tv_profile_address);
        TextView tvBusiness = view.findViewById(R.id.tv_profile_business);
        TextView tvBusinessLocation = view.findViewById(R.id.tv_profile_business_location);
        TextView tvTin = view.findViewById(R.id.tv_profile_tin);
        TextView tvDti = view.findViewById(R.id.tv_profile_dti);
        TextView tvTaxClearance = view.findViewById(R.id.tv_profile_tax_clearance);

        if (sessionManager != null) {
            if (tvName != null) tvName.setText(sessionManager.getName());
            if (tvRole != null) tvRole.setText(sessionManager.getRole());
            if (tvId != null) tvId.setText("LGU Citizen ID: " + sessionManager.getCitizenId());
            if (tvPhone != null) tvPhone.setText(sessionManager.getPhone());
            if (tvEmail != null) tvEmail.setText(sessionManager.getEmail());
            if (tvCivilDob != null) tvCivilDob.setText(sessionManager.getCivilStatus() + " • Date of Birth: " + sessionManager.getDob());
            if (tvAddress != null) tvAddress.setText(sessionManager.getAddress());
            if (tvBusiness != null) tvBusiness.setText(sessionManager.getBusinessName());
            if (tvBusinessLocation != null) tvBusinessLocation.setText(sessionManager.getBusinessLocation());
            if (tvTin != null) tvTin.setText(sessionManager.getTin());
            if (tvDti != null) tvDti.setText(sessionManager.getDti());
            if (tvTaxClearance != null) tvTaxClearance.setText(sessionManager.getTaxClearance());
        }

        Button btnEdit = view.findViewById(R.id.btn_edit_profile);
        Button btnDownloadId = view.findViewById(R.id.btn_download_citizen_id);
        Button btnClose = view.findViewById(R.id.btn_close_full_profile);

        if (btnEdit != null) {
            btnEdit.setOnClickListener(v -> {
                dialog.dismiss();
                showEditProfileDialog();
            });
        }

        if (btnDownloadId != null) {
            btnDownloadId.setOnClickListener(v -> {
                showToast("Downloading Valencia City Digital Citizen ID...");
                dialog.dismiss();
            });
        }

        if (btnClose != null) {
            btnClose.setOnClickListener(v -> dialog.dismiss());
        }

        dialog.show();
    }

    private void showEditProfileDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_edit_profile, null);
        builder.setView(view);

        AlertDialog dialog = builder.create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        EditText etName = view.findViewById(R.id.edit_fullname);
        EditText etEmail = view.findViewById(R.id.edit_email);
        EditText etPhone = view.findViewById(R.id.edit_phone);
        EditText etDob = view.findViewById(R.id.edit_dob);
        EditText etCivilStatus = view.findViewById(R.id.edit_civil_status);
        EditText etAddress = view.findViewById(R.id.edit_address);
        EditText etBusiness = view.findViewById(R.id.edit_business_name);
        EditText etBusinessLocation = view.findViewById(R.id.edit_business_location);
        EditText etTin = view.findViewById(R.id.edit_tin);
        EditText etDti = view.findViewById(R.id.edit_dti);
        EditText etTaxClearance = view.findViewById(R.id.edit_tax_clearance);

        Button btnSave = view.findViewById(R.id.btn_save_edit_profile);
        Button btnCancel = view.findViewById(R.id.btn_cancel_edit_profile);

        if (sessionManager != null) {
            if (etName != null) etName.setText(sessionManager.getName());
            if (etEmail != null) etEmail.setText(sessionManager.getEmail());
            if (etPhone != null) etPhone.setText(sessionManager.getPhone());
            if (etDob != null) etDob.setText(sessionManager.getDob());
            if (etCivilStatus != null) etCivilStatus.setText(sessionManager.getCivilStatus());
            if (etAddress != null) etAddress.setText(sessionManager.getAddress());
            if (etBusiness != null) etBusiness.setText(sessionManager.getBusinessName());
            if (etBusinessLocation != null) etBusinessLocation.setText(sessionManager.getBusinessLocation());
            if (etTin != null) etTin.setText(sessionManager.getTin());
            if (etDti != null) etDti.setText(sessionManager.getDti());
            if (etTaxClearance != null) etTaxClearance.setText(sessionManager.getTaxClearance());
        }

        if (btnCancel != null) btnCancel.setOnClickListener(v -> dialog.dismiss());

        if (btnSave != null) {
            btnSave.setOnClickListener(v -> {
                String name = etName != null ? etName.getText().toString().trim() : sessionManager.getName();
                String email = etEmail != null ? etEmail.getText().toString().trim() : sessionManager.getEmail();
                String phone = etPhone != null ? etPhone.getText().toString().trim() : sessionManager.getPhone();
                String dob = etDob != null ? etDob.getText().toString().trim() : sessionManager.getDob();
                String civilStatus = etCivilStatus != null ? etCivilStatus.getText().toString().trim() : sessionManager.getCivilStatus();
                String address = etAddress != null ? etAddress.getText().toString().trim() : sessionManager.getAddress();
                String business = etBusiness != null ? etBusiness.getText().toString().trim() : sessionManager.getBusinessName();
                String businessLocation = etBusinessLocation != null ? etBusinessLocation.getText().toString().trim() : sessionManager.getBusinessLocation();
                String tin = etTin != null ? etTin.getText().toString().trim() : sessionManager.getTin();
                String dti = etDti != null ? etDti.getText().toString().trim() : sessionManager.getDti();
                String taxClearance = etTaxClearance != null ? etTaxClearance.getText().toString().trim() : sessionManager.getTaxClearance();

                if (sessionManager != null) {
                    sessionManager.saveUserFullSession(
                            name.isEmpty() ? sessionManager.getName() : name,
                            email.isEmpty() ? sessionManager.getEmail() : email,
                            phone.isEmpty() ? sessionManager.getPhone() : phone,
                            dob.isEmpty() ? sessionManager.getDob() : dob,
                            civilStatus.isEmpty() ? sessionManager.getCivilStatus() : civilStatus,
                            sessionManager.getRole(),
                            sessionManager.getCitizenId(),
                            address.isEmpty() ? sessionManager.getAddress() : address,
                            business.isEmpty() ? sessionManager.getBusinessName() : business,
                            businessLocation.isEmpty() ? sessionManager.getBusinessLocation() : businessLocation,
                            tin.isEmpty() ? sessionManager.getTin() : tin,
                            dti.isEmpty() ? sessionManager.getDti() : dti,
                            taxClearance.isEmpty() ? sessionManager.getTaxClearance() : taxClearance
                    );
                }

                setupHeaderDashboardSubtitle();
                showToast("Citizen profile details updated successfully!");
                dialog.dismiss();
                showProfileDialog();
            });
        }

        dialog.show();
    }

    private void showNewPermitRequestDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_new_permit_request, null);
        builder.setView(view);

        AlertDialog dialog = builder.create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        EditText etApplicant = view.findViewById(R.id.et_applicant_name);
        EditText etBusiness = view.findViewById(R.id.et_business_name);
        RadioGroup rgPermitType = view.findViewById(R.id.rg_permit_type);
        Button btnSubmit = view.findViewById(R.id.btn_submit_request);
        Button btnCancel = view.findViewById(R.id.btn_cancel_request);

        if (etApplicant != null && sessionManager != null) {
            etApplicant.setText(sessionManager.getName());
        }

        if (btnCancel != null) btnCancel.setOnClickListener(v -> dialog.dismiss());
        if (btnSubmit != null) {
            btnSubmit.setOnClickListener(v -> {
                String applicant = etApplicant != null ? etApplicant.getText().toString().trim() : "";
                String business = etBusiness != null ? etBusiness.getText().toString().trim() : "";

                String permitType = "Business Permit Renewal";
                if (rgPermitType != null) {
                    int checkedId = rgPermitType.getCheckedRadioButtonId();
                    if (checkedId == R.id.rb_building) permitType = "Building Construction Permit";
                    else if (checkedId == R.id.rb_zoning) permitType = "Zoning & Locational Clearance";
                }

                if (business.isEmpty()) {
                    showToast("Please enter business or structure name");
                } else {
                    String appNo = "VC-2025-" + (10000 + new Random().nextInt(90000));
                    if (sessionManager != null) {
                        sessionManager.addPermitApplication(business, permitType, appNo, "Just now", "Pending");
                    }
                    showToast("Application for '" + business + "' submitted successfully!");
                    loadDashboardHistory();
                    dialog.dismiss();
                    showPermitProgressDialog();
                }
            });
        }

        dialog.show();
    }

    private void showInspectorDetailsDialog(Inspector inspector) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_inspector_detail, null);
        builder.setView(view);

        AlertDialog dialog = builder.create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        TextView tvName = view.findViewById(R.id.dialog_inspector_name);
        TextView tvRole = view.findViewById(R.id.dialog_inspector_role);
        TextView tvFee = view.findViewById(R.id.dialog_inspector_fee);
        ImageView imgAvatar = view.findViewById(R.id.dialog_inspector_avatar);
        Button btnBook = view.findViewById(R.id.btn_book_inspection);
        Button btnClose = view.findViewById(R.id.btn_close_inspector_dialog);

        if (tvName != null) tvName.setText(inspector.getName());
        if (tvRole != null) tvRole.setText(inspector.getRole());
        if (tvFee != null) tvFee.setText(inspector.getFeeOrRate());
        if (imgAvatar != null) imgAvatar.setImageResource(inspector.getAvatarResId());

        if (btnClose != null) btnClose.setOnClickListener(v -> dialog.dismiss());
        if (btnBook != null) {
            btnBook.setOnClickListener(v -> {
                showToast("Inspection appointment booked with " + inspector.getName());
                dialog.dismiss();
            });
        }

        dialog.show();
    }

    private void showPermitProgressDialog() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_permit_progress, null);
        dialog.setContentView(view);

        LinearLayout containerHistory = view.findViewById(R.id.container_application_history);
        if (containerHistory != null && sessionManager != null) {
            containerHistory.removeAllViews();
            JSONArray history = sessionManager.getPermitHistory();
            if (history.length() == 0) {
                TextView tvEmpty = new TextView(this);
                tvEmpty.setText("No permit applications submitted yet.");
                tvEmpty.setTextColor(getResources().getColor(R.color.text_secondary));
                tvEmpty.setPadding(16, 16, 16, 16);
                containerHistory.addView(tvEmpty);
            } else {
                for (int i = 0; i < history.length(); i++) {
                    try {
                        JSONObject obj = history.getJSONObject(i);
                        View itemView = LayoutInflater.from(this).inflate(R.layout.item_permit_history, containerHistory, false);

                        TextView tvBusiness = itemView.findViewById(R.id.tv_history_business);
                        TextView tvType = itemView.findViewById(R.id.tv_history_type);
                        TextView tvAppNo = itemView.findViewById(R.id.tv_history_appno);
                        TextView tvDate = itemView.findViewById(R.id.tv_history_date);
                        TextView tvStatus = itemView.findViewById(R.id.tv_history_status);

                        if (tvBusiness != null) tvBusiness.setText(obj.optString("businessName", "Business"));
                        if (tvType != null) tvType.setText(obj.optString("permitType", "Permit"));
                        if (tvAppNo != null) tvAppNo.setText("App No: " + obj.optString("appNo", "VC-2025-000"));
                        if (tvDate != null) tvDate.setText("Submitted: " + obj.optString("date", "Just now"));
                        if (tvStatus != null) tvStatus.setText(obj.optString("status", "Pending"));

                        containerHistory.addView(itemView);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        }

        view.findViewById(R.id.btn_close_progress).setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void showInvoiceDialog() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_invoice, null);
        dialog.setContentView(view);

        Button btnPay = view.findViewById(R.id.btn_pay_online);
        Button btnClose = view.findViewById(R.id.btn_close_invoice);

        if (btnPay != null) {
            btnPay.setOnClickListener(v -> {
                showToast("Redirecting to Valencia City Hall Online Payment Gateway...");
                dialog.dismiss();
            });
        }
        if (btnClose != null) btnClose.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    private void showFilterBottomSheet() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_filter_bottom_sheet, null);
        dialog.setContentView(view);

        RadioGroup rgCategories = view.findViewById(R.id.rg_filter_categories);
        Button btnApply = view.findViewById(R.id.btn_apply_filter);

        if (btnApply != null) {
            btnApply.setOnClickListener(v -> {
                int checkedId = rgCategories != null ? rgCategories.getCheckedRadioButtonId() : -1;
                String selectedCategory = "All";

                if (checkedId == R.id.filter_building) selectedCategory = "Building";
                else if (checkedId == R.id.filter_business) selectedCategory = "Business";
                else if (checkedId == R.id.filter_zoning) selectedCategory = "Zoning";
                else if (checkedId == R.id.filter_sanitary) selectedCategory = "Sanitary";

                if (inspectorAdapter != null) {
                    inspectorAdapter.filterCategory(selectedCategory);
                }

                viewFlipper.setDisplayedChild(1);
                showToast("Filtered by category: " + selectedCategory);
                dialog.dismiss();
            });
        }

        dialog.show();
    }

    private void showLocationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Valencia Permit Office Location")
                .setMessage("📍 Location: Ground Floor, Valencia City Hall, Sayre Highway, Poblacion, Valencia City, Bukidnon\n\n⏰ Operating Hours: Monday to Friday (8:00 AM - 5:00 PM)")
                .setPositiveButton("OK", null)
                .show();
    }

    private void showAnalyticsDialog() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_analytics_dashboard, null);
        dialog.setContentView(view);

        view.findViewById(R.id.btn_close_analytics).setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void performSignOut() {
        if (sessionManager != null) {
            sessionManager.logoutUser();
        }
        showToast("Signed out successfully");
        Intent intent = new Intent(this, LoginActivity.class);
        startActivity(intent);
        finish();
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}