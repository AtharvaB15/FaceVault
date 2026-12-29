package com.facevault.events.service;

import com.facevault.events.dto.CreateUserRequest;
import com.facevault.events.dto.CreateUserResponse;
import com.facevault.events.dto.LoginRequest;
import com.facevault.events.dto.LoginResponse;

public interface AuthService {
    CreateUserResponse register(CreateUserRequest request);
    LoginResponse login(LoginRequest request);
}
