package com.facevault.events.controller;

import com.facevault.events.dto.CreateUserRequest;
import com.facevault.events.dto.CreateUserResponse;

import com.facevault.events.dto.UpdateUserRequest;
import com.facevault.events.dto.UserResponse;
import com.facevault.events.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @PostMapping("/user")
    public ResponseEntity<CreateUserResponse> createUser(@RequestBody CreateUserRequest userRequest){
        CreateUserResponse createdUserResponse = userService.createUser(userRequest);
        return new ResponseEntity<>(createdUserResponse, HttpStatus.CREATED);
    }

    @PostMapping("/user/{id}")
    public ResponseEntity<UserResponse> updateUser(@PathVariable ("id")UUID uuid, @RequestBody UpdateUserRequest userRequest){
        UserResponse userResponse = userService.updateUser(uuid,userRequest);
        return ResponseEntity.ok(userResponse);
    }

    @GetMapping("/user/{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable("id") UUID uuid){
        return ResponseEntity.ok(userService.getUserById(uuid));
    }

    @GetMapping("/user")
    public ResponseEntity<List<UserResponse>> getAllUsers(){
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @DeleteMapping("/user/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable("id") UUID uuid){
        userService.deleteUser(uuid);
        return ResponseEntity.ok("User Deleted Successfully");
    }
}
