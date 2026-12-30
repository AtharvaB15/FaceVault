package com.facevault.events.service;

import com.facevault.events.dto.*;

import java.util.UUID;

public interface UserService {
    UserResponse updateUser(UUID uuid, UpdateUserRequest userRequest);
    UserResponse getUserById(UUID uuid);
    void deleteUser(UUID uuid);
    UserResponse getCurrentUser();
}
