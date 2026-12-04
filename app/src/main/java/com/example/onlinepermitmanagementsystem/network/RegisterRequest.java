package com.example.onlinepermitmanagementsystem.network;

public class RegisterRequest {
    private final String fullName;
    private final String email;
    private final String phone;
    private final String dob;
    private final String civilStatus;
    private final String homeAddress;
    private final String businessName;
    private final String tin;
    private final String password;

    public RegisterRequest(String fullName, String email, String phone, String dob,
                           String civilStatus, String homeAddress, String businessName,
                           String tin, String password) {
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.dob = dob;
        this.civilStatus = civilStatus;
        this.homeAddress = homeAddress;
        this.businessName = businessName;
        this.tin = tin;
        this.password = password;
    }

    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getDob() { return dob; }
    public String getCivilStatus() { return civilStatus; }
    public String getHomeAddress() { return homeAddress; }
    public String getBusinessName() { return businessName; }
    public String getTin() { return tin; }
    public String getPassword() { return password; }
}