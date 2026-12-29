package com.facevault.events.service.impl;

import com.facevault.events.dto.CreateUserRequest;
import com.facevault.events.dto.CreateUserResponse;
import com.facevault.events.dto.LoginRequest;
import com.facevault.events.dto.LoginResponse;
import com.facevault.events.entity.User;
import com.facevault.events.mapper.UserMapper;
import com.facevault.events.repository.UserRepo;
import com.facevault.events.service.AuthService;
import com.facevault.events.service.JwtService;
import com.facevault.events.util.EmailNormalizer;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Override
    public CreateUserResponse register(CreateUserRequest request) {
        // BCrypt's limit is 72 bytes, and some characters take more than one
        if (request.getPassword().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password is too long");
        }
        String email = EmailNormalizer.normalize(request.getEmail());
        if (userRepo.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already registered");
        }
        User user = UserMapper.mapToUser(request);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        LocalDateTime now = LocalDateTime.now();
        user.setCreatedAt(now);
        user.setUpdatedAt(now);
        return UserMapper.mapToCreateUserResponse(userRepo.save(user));
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        // Same error for a wrong email and a wrong password, so neither is revealed
        User user = userRepo.findByEmail(EmailNormalizer.normalize(request.getEmail()))
                .filter(found -> passwordEncoder.matches(request.getPassword(), found.getPassword()))
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));
        return new LoginResponse(jwtService.generateToken(user), "Bearer", jwtService.getExpirySeconds());
    }
}
