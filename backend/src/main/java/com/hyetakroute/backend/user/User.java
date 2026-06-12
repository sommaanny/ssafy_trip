package com.hyetakroute.backend.user;

import java.time.LocalDateTime;

public record User(
        Long id,
        String email,
        String passwordHash,
        String nickname,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
