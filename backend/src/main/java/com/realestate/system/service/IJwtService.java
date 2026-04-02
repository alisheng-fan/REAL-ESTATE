package com.realestate.system.service;

public interface IJwtService {
    String generateAccessToken(Long userId, String username);
    String generateRefreshToken(Long userId, String username);
    Long getUserIdFromToken(String token);
    String getUsernameFromToken(String token);
    boolean validateToken(String token);
}