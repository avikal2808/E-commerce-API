package com.ecommerce.api.service;

import com.ecommerce.api.dto.RegisterRequest;
import com.ecommerce.api.dto.LoginRequest;
import com.ecommerce.api.dto.JwtResponse;

public interface AuthService {
    JwtResponse register(RegisterRequest request);
    JwtResponse login(LoginRequest request);
} 