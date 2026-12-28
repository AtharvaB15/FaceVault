package com.facevault.events.service.impl;

import com.facevault.events.dto.*;
import com.facevault.events.entity.User;
import com.facevault.events.mapper.UserMapper;
import com.facevault.events.repository.UserRepo;
import com.facevault.events.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepo userRepo;
    @Override
    public CreateUserResponse createUser(CreateUserRequest userRequest) {
        User user = UserMapper.mapToUser(userRequest);
        LocalDateTime now = LocalDateTime.now();
        user.setCreatedAt(now);
        user.setUpdatedAt(now);
        User savedUser = userRepo.save(user);
        return UserMapper.mapToCreateUserResponse(savedUser);
    }

    @Override
    public UserResponse updateUser(UUID uuid, UpdateUserRequest userRequest) {
        User user = userRepo.findById(uuid)
                .orElseThrow(()->
                    new RuntimeException("User Not founc")
                );
        user.setName(userRequest.getName());
        user.setEmail(userRequest.getEmail());
        LocalDateTime now = LocalDateTime.now();
        user.setUpdatedAt(now);
        User updatedUser = userRepo.save(user);
        return UserMapper.mapToUserResponse(updatedUser);
    }

    @Override
    public UserResponse getUserById(UUID uuid) {
        User user = userRepo.findById(uuid)
                .orElseThrow(() ->
                        new RuntimeException("User not found " + uuid));
        return UserMapper.mapToUserResponse(user);
    }

    @Override
    public List<UserResponse> getAllUsers() {
        return userRepo.findAll().stream()
                .map(UserMapper::mapToUserResponse)
                .toList();
    }

    @Override
    public void deleteUser(UUID uuid) {
        User user = userRepo.findById(uuid)
                .orElseThrow(() ->
                        new RuntimeException("User not found " + uuid));
        userRepo.delete(user);
    }
}
