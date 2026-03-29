package com.example.sample.auth;

public record LoginResponse(String token, long expiresIn) {
}
