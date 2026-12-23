package com.wipro.auth.service;

import com.wipro.auth.dto.AuthRequest;
import com.wipro.auth.dto.AuthResponse;
import com.wipro.auth.entity.UserEntity;
import com.wipro.auth.repository.UserRepository;
import com.wipro.common.exception.BusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository repository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(authService, "jwtSecret",
                "WiproCapstoneSecretKeyChangeMeInProduction0123456789");
        ReflectionTestUtils.setField(authService, "jwtExpirationMs", 86400000L);
    }

    @Test
    void register_success() {
        AuthRequest request = new AuthRequest("test@example.com", "password123", "Test User");
        when(repository.existsByEmail("test@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("$2a$10$hashed");
        when(repository.save(any(UserEntity.class))).thenAnswer(invocation -> {
            UserEntity u = invocation.getArgument(0);
            u.setId(1L);
            return u;
        });

        AuthResponse response = authService.register(request);

        assertNotNull(response);
        assertNotNull(response.token());
        assertEquals("test@example.com", response.email());
        assertEquals("CUSTOMER", response.role());
        verify(repository).save(any(UserEntity.class));
    }

    @Test
    void register_duplicate_email_throws() {
        AuthRequest request = new AuthRequest("dup@example.com", "password123", null);
        when(repository.existsByEmail("dup@example.com")).thenReturn(true);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> authService.register(request));
        assertTrue(ex.getMessage().contains("already registered"));
    }

    @Test
    void login_invalid_email_throws() {
        AuthRequest request = new AuthRequest("nope@example.com", "password");
        when(repository.findByEmail("nope@example.com")).thenReturn(Optional.empty());

        assertThrows(BusinessException.class, () -> authService.login(request));
    }

    @Test
    void login_wrong_password_throws() {
        AuthRequest request = new AuthRequest("test@example.com", "wrongpass");
        UserEntity user = new UserEntity();
        user.setId(1L);
        user.setEmail("test@example.com");
        user.setPassword("$2a$10$hashed");
        user.setName("Test");
        user.setRole(UserEntity.Role.CUSTOMER);
        when(repository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrongpass", "$2a$10$hashed")).thenReturn(false);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> authService.login(request));
        assertEquals("Invalid credentials", ex.getMessage());
    }

    @Test
    void login_success() {
        AuthRequest request = new AuthRequest("test@example.com", "correctpass");
        UserEntity user = new UserEntity();
        user.setId(1L);
        user.setEmail("test@example.com");
        user.setPassword("$2a$10$hashed");
        user.setName("Test");
        user.setRole(UserEntity.Role.CUSTOMER);
        when(repository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("correctpass", "$2a$10$hashed")).thenReturn(true);

        AuthResponse response = authService.login(request);

        assertNotNull(response.token());
        assertEquals(1L, response.userId());
    }
}
