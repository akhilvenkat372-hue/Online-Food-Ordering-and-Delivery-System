package com.wipro.auth.service;

import com.wipro.auth.dto.AuthRequest;
import com.wipro.auth.dto.AuthResponse;
import com.wipro.auth.entity.UserEntity;
import com.wipro.auth.entity.UserEntity.Role;
import com.wipro.auth.repository.UserRepository;
import com.wipro.common.exception.BusinessException;
import com.wipro.common.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;

    @Value("${jwt.secret:WiproCapstoneSecretKeyChangeMeInProduction0123456789}")
    private String jwtSecret;

    @Value("${jwt.expiration-ms:86400000}")
    private long jwtExpirationMs;

    public AuthResponse register(AuthRequest request) {
        if (repository.existsByEmail(request.email())) {
            throw new BusinessException("User already registered with this email");
        }
        UserEntity user = new UserEntity();
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setName(request.name() != null ? request.name() : request.email());
        user.setRole(Role.CUSTOMER);
        user.setCreatedAt(Instant.now());
        repository.save(user);
        return buildTokenResponse(user);
    }

    public AuthResponse login(AuthRequest request) {
        UserEntity user = repository.findByEmail(request.email())
                .orElseThrow(() -> new BusinessException("Invalid credentials"));
        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new BusinessException("Invalid credentials");
        }
        return buildTokenResponse(user);
    }

    private AuthResponse buildTokenResponse(UserEntity user) {
        String token = JwtUtil.generate(
                String.valueOf(user.getId()), user.getEmail(),
                List.of(user.getRole().name()), jwtSecret, jwtExpirationMs);
        return new AuthResponse(token, user.getEmail(), user.getName(), user.getRole().name(), user.getId());
    }
}
