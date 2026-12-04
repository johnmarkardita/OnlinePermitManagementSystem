package com.example.onlinepermitmanagementsystem;

import android.content.Context;
import android.content.SharedPreferences;

public class UserSessionManager {

    private static final String PREF_NAME = "ValenciaPermitUserSession";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    private static final String KEY_NAME = "userName";
    private static final String KEY_EMAIL = "userEmail";
    private static final String KEY_PHONE = "userPhone";
    private static final String KEY_DOB = "userDob";
    private static final String KEY_CIVIL_STATUS = "userCivilStatus";
    private static final String KEY_ROLE = "userRole";
    private static final String KEY_CITIZEN_ID = "userCitizenId";
    private static final String KEY_ADDRESS = "userAddress";
    private static final String KEY_BUSINESS_NAME = "userBusinessName";
    private static final String KEY_BUSINESS_LOCATION = "userBusinessLocation";
    private static final String KEY_TIN = "userTin";
    private static final String KEY_DTI = "userDti";
    private static final String KEY_TAX_CLEARANCE = "userTaxClearance";

    private final SharedPreferences pref;

    public UserSessionManager(Context context) {
        pref = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void saveUserFullSession(String name, String email, String phone, String dob, String civilStatus,
                                    String role, String citizenId, String address, String businessName,
                                    String businessLocation, String tin, String dti, String taxClearance) {
        pref.edit()
                .putBoolean(KEY_IS_LOGGED_IN, true)
                .putString(KEY_NAME, name)
                .putString(KEY_EMAIL, email)
                .putString(KEY_PHONE, phone)
                .putString(KEY_DOB, dob)
                .putString(KEY_CIVIL_STATUS, civilStatus)
                .putString(KEY_ROLE, role)
                .putString(KEY_CITIZEN_ID, citizenId)
                .putString(KEY_ADDRESS, address)
                .putString(KEY_BUSINESS_NAME, businessName)
                .putString(KEY_BUSINESS_LOCATION, businessLocation)
                .putString(KEY_TIN, tin)
                .putString(KEY_DTI, dti)
                .putString(KEY_TAX_CLEARANCE, taxClearance)
                .apply();
    }

    public void saveUserSession(String name, String email, String phone, String role,
                                String citizenId, String address, String businessName, String tin) {
        saveUserFullSession(
                name,
                email,
                phone,
                "Oct 15, 1990",
                "Married",
                role,
                citizenId,
                address,
                businessName,
                "Sayre Highway, Poblacion, Valencia City, Bukidnon",
                tin,
                "DTI-2024-984321",
                "TC-2025-00482"
        );
    }

    public boolean isLoggedIn() {
        return pref.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public String getName() {
        return pref.getString(KEY_NAME, "Juan Dela Cruz");
    }

    public String getEmail() {
        return pref.getString(KEY_EMAIL, "juan.delacruz@valencia.gov.ph");
    }

    public String getPhone() {
        return pref.getString(KEY_PHONE, "+63 917 123 4567");
    }

    public String getDob() {
        return pref.getString(KEY_DOB, "Oct 15, 1990");
    }

    public String getCivilStatus() {
        return pref.getString(KEY_CIVIL_STATUS, "Married");
    }

    public String getRole() {
        return pref.getString(KEY_ROLE, "Registered Citizen & Business Owner");
    }

    public String getCitizenId() {
        return pref.getString(KEY_CITIZEN_ID, "VC-2025-883921");
    }

    public String getAddress() {
        return pref.getString(KEY_ADDRESS, "Zone 3, Barangay Poblacion, Valencia City, Bukidnon");
    }

    public String getBusinessName() {
        return pref.getString(KEY_BUSINESS_NAME, "Valencia Fresh Mart & General Merchandise");
    }

    public String getBusinessLocation() {
        return pref.getString(KEY_BUSINESS_LOCATION, "Sayre Highway, Poblacion, Valencia City, Bukidnon");
    }

    public String getTin() {
        return pref.getString(KEY_TIN, "123-456-789-000");
    }

    public String getDti() {
        return pref.getString(KEY_DTI, "DTI-2024-984321");
    }

    public String getTaxClearance() {
        return pref.getString(KEY_TAX_CLEARANCE, "TC-2025-00482");
    }

    public void logoutUser() {
        pref.edit().clear().apply();
    }
}