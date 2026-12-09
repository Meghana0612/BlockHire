package com.blockhire.desktop.service;

import com.blockhire.desktop.model.AuthResponse;
import com.blockhire.desktop.model.LoginRequest;
import com.blockhire.desktop.model.RegisterRequest;

public class AuthService {
    private final ApiService api = new ApiService();

    public AuthResponse register(RegisterRequest request) {
        return api.post("/auth/register", request, AuthResponse.class);
    }

    public AuthResponse login(LoginRequest request) {
        return api.post("/auth/login", request, AuthResponse.class);
    }
}