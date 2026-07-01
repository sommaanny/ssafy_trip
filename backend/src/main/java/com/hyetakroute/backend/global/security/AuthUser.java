package com.hyetakroute.backend.global.security;

public record AuthUser(Long id, String email, String nickname, String role) {
}
