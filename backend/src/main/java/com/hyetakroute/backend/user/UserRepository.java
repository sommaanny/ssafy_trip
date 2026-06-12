package com.hyetakroute.backend.user;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.util.Map;
import java.util.Optional;

@Repository
public class UserRepository {

    private final JdbcClient jdbcClient;
    private final JdbcTemplate jdbcTemplate;

    public UserRepository(JdbcClient jdbcClient, JdbcTemplate jdbcTemplate) {
        this.jdbcClient = jdbcClient;
        this.jdbcTemplate = jdbcTemplate;
    }

    public boolean existsByEmail(String email) {
        Integer count = jdbcClient.sql("SELECT COUNT(*) FROM users WHERE email = :email")
                .param("email", email)
                .query(Integer.class)
                .single();
        return count != null && count > 0;
    }

    public Long save(String email, String passwordHash, String nickname) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO users (email, password_hash, nickname) VALUES (?, ?, ?)",
                    new String[]{"id"}
            );
            statement.setString(1, email);
            statement.setString(2, passwordHash);
            statement.setString(3, nickname);
            return statement;
        }, keyHolder);
        Map<String, Object> keys = keyHolder.getKeys();
        Number key = keyHolder.getKey();
        if (key == null && keys != null) {
            key = (Number) keys.get("id");
        }
        if (key == null) {
            throw new IllegalStateException("사용자 ID 생성에 실패했습니다.");
        }
        return key.longValue();
    }

    public Optional<User> findByEmail(String email) {
        return jdbcClient.sql("SELECT * FROM users WHERE email = :email")
                .param("email", email)
                .query(User.class)
                .optional();
    }

    public Optional<User> findById(Long id) {
        return jdbcClient.sql("SELECT * FROM users WHERE id = :id")
                .param("id", id)
                .query(User.class)
                .optional();
    }
}
