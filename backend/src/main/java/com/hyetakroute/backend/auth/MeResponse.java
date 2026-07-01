package com.hyetakroute.backend.auth;

public record MeResponse(Long id, String email, String nickname, String role) {
}
