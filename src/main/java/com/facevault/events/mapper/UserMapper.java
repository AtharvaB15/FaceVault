package com.facevault.events.mapper;

import com.facevault.events.dto.CreateEventRequest;
import com.facevault.events.dto.CreateUserRequest;
import com.facevault.events.dto.CreateUserResponse;
import com.facevault.events.dto.UserResponse;
import com.facevault.events.entity.User;
import com.facevault.events.repository.UserRepo;

public class UserMapper {
    public static User mapToUser(CreateUserRequest userRequest){
        return new User(
                userRequest.getName(),
                userRequest.getEmail(),
                userRequest.getPassword()
        );
    }

    public static CreateUserResponse mapToCreateUserResponse(User user){
        return new CreateUserResponse(
                user.getUuid(),
                user.getName(),
                user.getEmail(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
    public static UserResponse mapToUserResponse(User user){
        return new UserResponse(
                user.getUuid(),
                user.getName(),
                user.getEmail(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}
