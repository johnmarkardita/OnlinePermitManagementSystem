package com.example.onlinepermitmanagementsystem;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Map;

public class UserDatabaseManager {

    private static final String PREF_NAME = "ValenciaPermitRegisteredAccounts";
    private final SharedPreferences pref;

    public UserDatabaseManager(Context context) {
        pref = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        seedDefaultAccounts();
    }

    private void seedDefaultAccounts() {
        if (!pref.contains("juan.delacruz@valencia.gov.ph")) {
            saveAccount(new UserAccount(
                    "Juan Dela Cruz",
                    "juan.delacruz@valencia.gov.ph",
                    "+63 917 123 4567",
                    "Oct 15, 1990",
                    "Married",
                    "Registered Citizen & Business Owner",
                    "VC-2025-883921",
                    "Zone 3, Barangay Poblacion, Valencia City, Bukidnon",
                    "Valencia Fresh Mart & General Merchandise",
                    "Sayre Highway, Poblacion, Valencia City, Bukidnon",
                    "123-456-789-000",
                    "DTI-2024-984321",
                    "TC-2025-00482",
                    "citizen123"
            ));
        }

        if (!pref.contains("henry.curtis@valencia.gov.ph")) {
            saveAccount(new UserAccount(
                    "Engr. Henry Curtis",
                    "henry.curtis@valencia.gov.ph",
                    "+63 920 888 9999",
                    "May 20, 1985",
                    "Married",
                    "City Building Inspector (CBO)",
                    "INS-2025-001",
                    "Valencia City Hall Annex, Sayre Highway, Bukidnon",
                    "City Building Official Division",
                    "Ground Floor, Valencia City Hall",
                    "987-654-321-000",
                    "CBO-2025-0012",
                    "TC-2025-00001",
                    "inspector123"
            ));
        }

        if (!pref.contains("admin@valenciacity.gov.ph")) {
            saveAccount(new UserAccount(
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
            ));
        }
    }

    public void saveAccount(UserAccount account) {
        try {
            JSONObject json = new JSONObject();
            json.put("fullName", account.getFullName());
            json.put("email", account.getEmail());
            json.put("phone", account.getPhone());
            json.put("dob", account.getDob());
            json.put("civilStatus", account.getCivilStatus());
            json.put("role", account.getRole());
            json.put("citizenId", account.getCitizenId());
            json.put("address", account.getAddress());
            json.put("businessName", account.getBusinessName());
            json.put("businessLocation", account.getBusinessLocation());
            json.put("tin", account.getTin());
            json.put("dti", account.getDti());
            json.put("taxClearance", account.getTaxClearance());
            json.put("password", account.getPassword());

            SharedPreferences.Editor editor = pref.edit();
            // Store by email
            editor.putString(account.getEmail().toLowerCase().trim(), json.toString());
            // Store by Citizen ID
            editor.putString(account.getCitizenId().toLowerCase().trim(), json.toString());
            editor.apply();
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    public boolean isRegistered(String emailOrId) {
        if (emailOrId == null || emailOrId.trim().isEmpty()) return false;
        String key = emailOrId.toLowerCase().trim();
        return pref.contains(key);
    }

    public UserAccount getAccount(String emailOrId) {
        if (emailOrId == null || emailOrId.trim().isEmpty()) return null;
        String key = emailOrId.toLowerCase().trim();
        String jsonStr = pref.getString(key, null);
        if (jsonStr == null) return null;

        try {
            JSONObject json = new JSONObject(jsonStr);
            return new UserAccount(
                    json.optString("fullName", "Juan Dela Cruz"),
                    json.optString("email", key),
                    json.optString("phone", "+63 917 123 4567"),
                    json.optString("dob", "Jan 02, 2000"),
                    json.optString("civilStatus", "Single"),
                    json.optString("role", "Registered Citizen & Business Owner"),
                    json.optString("citizenId", "VC-2025-883921"),
                    json.optString("address", "Barangay Poblacion, Valencia City, Bukidnon"),
                    json.optString("businessName", "Valencia Store"),
                    json.optString("businessLocation", "Sayre Highway, Valencia City"),
                    json.optString("tin", "123-456-789-000"),
                    json.optString("dti", "DTI-2025-104928"),
                    json.optString("taxClearance", "TC-2025-00482"),
                    json.optString("password", "")
            );
        } catch (JSONException e) {
            e.printStackTrace();
            return null;
        }
    }
}