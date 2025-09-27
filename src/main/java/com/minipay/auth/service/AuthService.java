package com.minipay.auth.service;

import com.minipay.auth.dto.LoginRequest;
import com.minipay.auth.dto.LoginResponse;
import com.minipay.auth.dto.RegisterRequest;
import com.minipay.auth.dto.RefreshTokenRequest;

public interface AuthService {
    LoginResponse login(LoginRequest request);
    LoginResponse register(RegisterRequest request);
    LoginResponse refreshToken(RefreshTokenRequest request);
}
