package com.hyetakroute.backend.auth;

import com.hyetakroute.backend.global.security.JwtTokenProvider;
import com.hyetakroute.backend.user.User;
import com.hyetakroute.backend.user.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtTokenProvider tokenProvider) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
    }

    @Transactional
    public AuthResponse signup(SignupRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("이미 가입된 이메일입니다.");
        }
        Long userId = userRepository.save(request.email(), passwordEncoder.encode(request.password()), request.nickname());
        String token = tokenProvider.createToken(userId, request.email());
        return new AuthResponse(token, new MeResponse(userId, request.email(), request.nickname(), "USER"));
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new IllegalArgumentException("이메일 또는 비밀번호가 올바르지 않습니다."));
        if (!passwordEncoder.matches(request.password(), user.passwordHash())) {
            throw new IllegalArgumentException("이메일 또는 비밀번호가 올바르지 않습니다.");
        }
        String token = tokenProvider.createToken(user.id(), user.email());
        return new AuthResponse(token, new MeResponse(user.id(), user.email(), user.nickname(), user.role()));
    }
}
