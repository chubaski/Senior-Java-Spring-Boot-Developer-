package com.example.sample.user;

import java.util.List;

public record UserResponse(Long id, String username, List<String> roles) {
    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getUsername(), user.rolesAsList());
    }
}
