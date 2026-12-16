package com.example.onlinepermitmanagementsystem;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Map;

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
    private static final String KEY_SUBMITTED_BUSINESS_NAME = "submittedBusinessName";
    private static final String KEY_SUBMITTED_PERMIT_TYPE = "submittedPermitType";
    private static final String KEY_SUBMITTED_APP_NO = "submittedAppNo";
    private static final String KEY_SUBMITTED_DATE = "submittedDate";
    private static final String KEY_HAS_SUBMITTED_PERMIT = "hasSubmittedPermit";

    private final SharedPreferences pref;
    private final Context context;

    public UserSessionManager(Context context) {
        this.context = context.getApplicationContext();
        this.pref = this.context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        seedDefaultApplicationsIfNeeded();
    }

    private void seedDefaultApplicationsIfNeeded() {
        try {
            SharedPreferences globalPref = context.getSharedPreferences("ValenciaPermitGlobalStore", Context.MODE_PRIVATE);
            String historyStr = globalPref.getString("permitApplicationHistory", "[]");
            JSONArray array = new JSONArray(historyStr);
            if (array.length() == 0) {
                JSONArray seeded = new JSONArray();

                JSONObject obj1 = new JSONObject();
                obj1.put("businessName", "Flores Meat Shop");
                obj1.put("permitType", "Business Permit Renewal");
                obj1.put("appNo", "VC-2025-50579");
                obj1.put("date", "Today, 9:53 AM");
                obj1.put("status", "Pending");
                seeded.put(obj1);

                JSONObject obj2 = new JSONObject();
                obj2.put("businessName", "juan store");
                obj2.put("permitType", "Building Construction Permit");
                obj2.put("appNo", "VC-2025-22894");
                obj2.put("date", "Today, 9:53 AM");
                obj2.put("status", "Pending");
                seeded.put(obj2);

                globalPref.edit().putString("permitApplicationHistory", seeded.toString()).apply();
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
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

    public void saveSubmittedPermit(String businessName, String permitType, String appNo, String date) {
        pref.edit()
                .putBoolean(KEY_HAS_SUBMITTED_PERMIT, true)
                .putString(KEY_SUBMITTED_BUSINESS_NAME, businessName)
                .putString(KEY_SUBMITTED_PERMIT_TYPE, permitType)
                .putString(KEY_SUBMITTED_APP_NO, appNo)
                .putString(KEY_SUBMITTED_DATE, date)
                .apply();
    }

    public boolean hasSubmittedPermit() {
        return pref.getBoolean(KEY_HAS_SUBMITTED_PERMIT, false);
    }

    public String getSubmittedBusinessName() {
        return pref.getString(KEY_SUBMITTED_BUSINESS_NAME, "Valencia Fresh Mart");
    }

    public String getSubmittedPermitType() {
        return pref.getString(KEY_SUBMITTED_PERMIT_TYPE, "Business Permit Renewal");
    }

    public String getSubmittedAppNo() {
        return pref.getString(KEY_SUBMITTED_APP_NO, "VC-2025-089");
    }

    public String getSubmittedDate() {
        return pref.getString(KEY_SUBMITTED_DATE, "Feb 20, 2025");
    }

    public void addPermitApplication(String businessName, String permitType, String appNo, String date, String status) {
        try {
            SharedPreferences globalPref = context.getSharedPreferences("ValenciaPermitGlobalStore", Context.MODE_PRIVATE);
            String citizenKey = "permitHistory_" + getEmail().toLowerCase().trim();
            String historyStr = globalPref.getString(citizenKey, "[]");
            JSONArray array = new JSONArray(historyStr);

            JSONObject obj = new JSONObject();
            obj.put("businessName", businessName);
            obj.put("permitType", permitType);
            obj.put("appNo", appNo);
            obj.put("date", date);
            obj.put("status", status);
            obj.put("citizenEmail", getEmail());

            // Put new item at the beginning for citizen
            JSONArray newArray = new JSONArray();
            newArray.put(obj);
            for (int i = 0; i < array.length(); i++) {
                newArray.put(array.get(i));
            }
            globalPref.edit().putString(citizenKey, newArray.toString()).apply();

            // Also add to global master queue for admins & inspectors
            String masterStr = globalPref.getString("permitApplicationHistory_all", "[]");
            JSONArray masterArray = new JSONArray(masterStr);
            JSONArray newMasterArray = new JSONArray();
            newMasterArray.put(obj);
            for (int i = 0; i < masterArray.length(); i++) {
                newMasterArray.put(masterArray.get(i));
            }
            globalPref.edit().putString("permitApplicationHistory_all", newMasterArray.toString()).apply();

            saveSubmittedPermit(businessName, permitType, appNo, date);
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    public JSONArray getPermitHistory() {
        try {
            SharedPreferences globalPref = context.getSharedPreferences("ValenciaPermitGlobalStore", Context.MODE_PRIVATE);
            String role = getRole().toLowerCase();
            String email = getEmail().toLowerCase().trim();

            // If user is Admin or Inspector, return global master queue
            if (role.contains("admin") || role.contains("administrator") || role.contains("inspector") || email.contains("admin") || email.contains("henry")) {
                String masterStr = globalPref.getString("permitApplicationHistory_all", "[]");
                JSONArray masterArray = new JSONArray(masterStr);
                if (masterArray.length() == 0) {
                    return new JSONArray(globalPref.getString("permitApplicationHistory", "[]"));
                }
                return masterArray;
            }

            // Otherwise, strictly isolate and return only this citizen's records
            String citizenKey = "permitHistory_" + email;
            String historyStr = globalPref.getString(citizenKey, "[]");
            JSONArray array = new JSONArray(historyStr);
            if (array.length() == 0 && hasSubmittedPermit()) {
                JSONObject obj = new JSONObject();
                obj.put("businessName", getSubmittedBusinessName());
                obj.put("permitType", getSubmittedPermitType());
                obj.put("appNo", getSubmittedAppNo());
                obj.put("date", getSubmittedDate());
                obj.put("status", "Pending");
                obj.put("citizenEmail", email);
                array.put(obj);
            }
            return array;
        } catch (JSONException e) {
            return new JSONArray();
        }
    }

    public void updatePermitStatus(int index, String newStatus) {
        try {
            SharedPreferences globalPref = context.getSharedPreferences("ValenciaPermitGlobalStore", Context.MODE_PRIVATE);

            // 1. Update master list ("permitApplicationHistory_all") and get target appNo
            String masterStr = globalPref.getString("permitApplicationHistory_all", "[]");
            JSONArray masterArray = new JSONArray(masterStr);
            String targetAppNo = null;
            if (index >= 0 && index < masterArray.length()) {
                JSONObject obj = masterArray.getJSONObject(index);
                obj.put("status", newStatus);
                targetAppNo = obj.optString("appNo", null);
                globalPref.edit().putString("permitApplicationHistory_all", masterArray.toString()).apply();
            }

            // Fallback if index came from single list view
            if (targetAppNo == null) {
                String historyStr = globalPref.getString("permitApplicationHistory", "[]");
                JSONArray array = new JSONArray(historyStr);
                if (index >= 0 && index < array.length()) {
                    JSONObject obj = array.getJSONObject(index);
                    obj.put("status", newStatus);
                    targetAppNo = obj.optString("appNo", null);
                    globalPref.edit().putString("permitApplicationHistory", array.toString()).apply();
                }
            }

            // 2. Synchronize status update across ALL lists (master, legacy global, and per-citizen permitHistory_*)
            if (targetAppNo != null) {
                // Update legacy global
                String legacyStr = globalPref.getString("permitApplicationHistory", "[]");
                JSONArray legacyArray = new JSONArray(legacyStr);
                boolean legModified = false;
                for (int i = 0; i < legacyArray.length(); i++) {
                    JSONObject obj = legacyArray.getJSONObject(i);
                    if (obj.optString("appNo", "").equals(targetAppNo)) {
                        obj.put("status", newStatus);
                        legModified = true;
                    }
                }
                if (legModified) {
                    globalPref.edit().putString("permitApplicationHistory", legacyArray.toString()).apply();
                }

                // Update master all
                String mastStr2 = globalPref.getString("permitApplicationHistory_all", "[]");
                JSONArray mastArray2 = new JSONArray(mastStr2);
                boolean mastModified = false;
                for (int i = 0; i < mastArray2.length(); i++) {
                    JSONObject obj = mastArray2.getJSONObject(i);
                    if (obj.optString("appNo", "").equals(targetAppNo)) {
                        obj.put("status", newStatus);
                        mastModified = true;
                    }
                }
                if (mastModified) {
                    globalPref.edit().putString("permitApplicationHistory_all", mastArray2.toString()).apply();
                }

                // Update all per-citizen keys
                Map<String, ?> allEntries = globalPref.getAll();
                for (Map.Entry<String, ?> entry : allEntries.entrySet()) {
                    String key = entry.getKey();
                    if (key.startsWith("permitHistory_")) {
                        String citStr = globalPref.getString(key, "[]");
                        JSONArray citArray = new JSONArray(citStr);
                        boolean citModified = false;
                        for (int i = 0; i < citArray.length(); i++) {
                            JSONObject obj = citArray.getJSONObject(i);
                            if (obj.optString("appNo", "").equals(targetAppNo)) {
                                obj.put("status", newStatus);
                                citModified = true;
                            }
                        }
                        if (citModified) {
                            globalPref.edit().putString(key, citArray.toString()).apply();
                        }
                    }
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    public void logoutUser() {
        pref.edit().clear().apply();
    }

    public void savePermitAssessment(String appNo, String newStatus, String maintenanceState, boolean electrical, boolean water, boolean fire, String notes) {
        try {
            SharedPreferences globalPref = context.getSharedPreferences("ValenciaPermitGlobalStore", Context.MODE_PRIVATE);

            // 1. Update master list ("permitApplicationHistory_all")
            String masterStr = globalPref.getString("permitApplicationHistory_all", "[]");
            JSONArray masterArray = new JSONArray(masterStr);
            for (int i = 0; i < masterArray.length(); i++) {
                JSONObject obj = masterArray.getJSONObject(i);
                if (obj.optString("appNo", "").equals(appNo)) {
                    obj.put("status", newStatus);
                    obj.put("maintenanceState", maintenanceState);
                    obj.put("electricalPass", electrical);
                    obj.put("waterPass", water);
                    obj.put("firePass", fire);
                    obj.put("inspectorNotes", notes);
                }
            }
            globalPref.edit().putString("permitApplicationHistory_all", masterArray.toString()).apply();

            // 2. Update legacy global ("permitApplicationHistory")
            String legacyStr = globalPref.getString("permitApplicationHistory", "[]");
            JSONArray legacyArray = new JSONArray(legacyStr);
            for (int i = 0; i < legacyArray.length(); i++) {
                JSONObject obj = legacyArray.getJSONObject(i);
                if (obj.optString("appNo", "").equals(appNo)) {
                    obj.put("status", newStatus);
                    obj.put("maintenanceState", maintenanceState);
                    obj.put("electricalPass", electrical);
                    obj.put("waterPass", water);
                    obj.put("firePass", fire);
                    obj.put("inspectorNotes", notes);
                }
            }
            globalPref.edit().putString("permitApplicationHistory", legacyArray.toString()).apply();

            // 3. Update all per-citizen keys ("permitHistory_*")
            Map<String, ?> allEntries = globalPref.getAll();
            for (Map.Entry<String, ?> entry : allEntries.entrySet()) {
                String key = entry.getKey();
                if (key.startsWith("permitHistory_")) {
                    String citStr = globalPref.getString(key, "[]");
                    JSONArray citArray = new JSONArray(citStr);
                    boolean modified = false;
                    for (int i = 0; i < citArray.length(); i++) {
                        JSONObject obj = citArray.getJSONObject(i);
                        if (obj.optString("appNo", "").equals(appNo)) {
                            obj.put("status", newStatus);
                            obj.put("maintenanceState", maintenanceState);
                            obj.put("electricalPass", electrical);
                            obj.put("waterPass", water);
                            obj.put("firePass", fire);
                            obj.put("inspectorNotes", notes);
                            modified = true;
                        }
                    }
                    if (modified) {
                        globalPref.edit().putString(key, citArray.toString()).apply();
                    }
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
}