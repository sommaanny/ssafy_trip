package com.hyetakroute.backend.user;

import java.time.LocalDateTime;

public record User(
        Long id,
        String email,
        String passwordHash,
        String nickname,
        String role,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
