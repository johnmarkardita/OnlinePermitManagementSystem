package com.example.onlinepermitmanagementsystem.network;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface ApiService {

    @POST("api/v1/auth/register")
    Call<ApiResponse> registerUser(@Body RegisterRequest request);

    @POST("api/v1/auth/login")
    Call<ApiResponse> loginUser(@Body LoginRequest request);
}