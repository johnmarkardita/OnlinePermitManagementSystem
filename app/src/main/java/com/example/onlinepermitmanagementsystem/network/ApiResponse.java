package com.example.onlinepermitmanagementsystem.network;

public class ApiResponse {
    private boolean success;
    private String message;
    private String token;

    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public String getToken() { return token; }
}