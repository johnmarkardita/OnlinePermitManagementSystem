package com.example.onlinepermitmanagementsystem;

public class UserAccount {
    private final String fullName;
    private final String email;
    private final String phone;
    private final String dob;
    private final String civilStatus;
    private final String role;
    private final String citizenId;
    private final String address;
    private final String businessName;
    private final String businessLocation;
    private final String tin;
    private final String dti;
    private final String taxClearance;
    private final String password;

    public UserAccount(String fullName, String email, String phone, String dob, String civilStatus,
                       String role, String citizenId, String address, String businessName,
                       String businessLocation, String tin, String dti, String taxClearance, String password) {
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.dob = dob;
        this.civilStatus = civilStatus;
        this.role = role;
        this.citizenId = citizenId;
        this.address = address;
        this.businessName = businessName;
        this.businessLocation = businessLocation;
        this.tin = tin;
        this.dti = dti;
        this.taxClearance = taxClearance;
        this.password = password;
    }

    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getDob() { return dob; }
    public String getCivilStatus() { return civilStatus; }
    public String getRole() { return role; }
    public String getCitizenId() { return citizenId; }
    public String getAddress() { return address; }
    public String getBusinessName() { return businessName; }
    public String getBusinessLocation() { return businessLocation; }
    public String getTin() { return tin; }
    public String getDti() { return dti; }
    public String getTaxClearance() { return taxClearance; }
    public String getPassword() { return password; }
}