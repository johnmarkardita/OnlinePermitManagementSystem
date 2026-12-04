package com.example.onlinepermitmanagementsystem.network;

public class LoginRequest {
    private final String emailOrId;
    private final String password;

    public LoginRequest(String emailOrId, String password) {
        this.emailOrId = emailOrId;
        this.password = password;
    }

    public String getEmailOrId() { return emailOrId; }
    public String getPassword() { return password; }
}