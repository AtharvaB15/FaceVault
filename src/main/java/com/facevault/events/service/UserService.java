package com.facevault.events.service;

import com.facevault.events.dto.*;

import java.util.List;
import java.util.UUID;

public interface UserService {
    CreateUserResponse createUser(CreateUserRequest userRequest);
    UserResponse updateUser(UUID uuid, UpdateUserRequest userRequest);
    UserResponse getUserById(UUID uuid);
    List<UserResponse> getAllUsers();
    void deleteUser(UUID uuid);
}
