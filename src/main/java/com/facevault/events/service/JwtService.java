package com.facevault.events.service;

import com.facevault.events.entity.User;

public interface JwtService {
    String generateToken(User user);
    long getExpirySeconds();
}
