package com.hyetakroute.backend.auth;

public record AuthResponse(String accessToken, MeResponse user) {
}
