package com.facevault.events.service.impl;

import com.facevault.events.dto.*;
import com.facevault.events.entity.User;
import com.facevault.events.mapper.UserMapper;
import com.facevault.events.repository.EventMemberRepo;
import com.facevault.events.repository.EventRepo;
import com.facevault.events.repository.PhotoRepo;
import com.facevault.events.repository.UserRepo;
import com.facevault.events.service.UserService;
import com.facevault.events.util.EmailNormalizer;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepo userRepo;
    private final EventRepo eventRepo;
    private final PhotoRepo photoRepo;
    private final EventMemberRepo eventMemberRepo;

    @Override
    public UserResponse updateUser(UUID uuid, UpdateUserRequest userRequest) {
        User user = userRepo.findById(uuid)
                .orElseThrow(()->
                    new RuntimeException("User not found " + uuid)
                );
        String email = EmailNormalizer.normalize(userRequest.getEmail());
        if (!email.equals(user.getEmail()) && userRepo.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already registered");
        }
        user.setName(userRequest.getName());
        user.setEmail(email);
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
    @Transactional
    public void deleteUser(UUID uuid) {
        User user = userRepo.findById(uuid)
                .orElseThrow(() ->
                        new RuntimeException("User not found " + uuid));
        if (eventRepo.existsByOrganiser_Uuid(uuid) || photoRepo.existsByUploadedBy_Uuid(uuid)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Delete your events and photos first");
        }
        eventMemberRepo.deleteByUser_Uuid(uuid);
        userRepo.delete(user);
    }

    @Override
    public UserResponse getCurrentUser() {
        String id = SecurityContextHolder.getContext().getAuthentication().getName();
        return getUserById(UUID.fromString(id));
    }


}
