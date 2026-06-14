package org.guvi.service;

import org.guvi.config.JwtUtil;
import org.guvi.dto.LogInRequest;
import org.guvi.dto.LogInResponse;
import org.guvi.dto.SignUpRequest;
import org.guvi.dto.SignUpResponse;
import org.guvi.error.DuplicateEmailException;
import org.guvi.error.InvalidCredentialsException;
import org.guvi.model.UserModel;
import org.guvi.repo.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthService authService;

    @Test
    void signUp_ShouldCreateUserSuccessfully() {

        SignUpRequest req = new SignUpRequest();
        req.setName("John");
        req.setEmail("john@test.com");
        req.setPassword("password123");

        UserModel savedUser = new UserModel(
                "1",
                "John",
                "john@test.com",
                true,
                "hashedPassword"
        );

        when(userRepository.existsByEmailIgnoreCase("john@test.com"))
                .thenReturn(false);

        when(userRepository.save(any(UserModel.class)))
                .thenReturn(savedUser);

        SignUpResponse response = authService.signUp(req);

        assertNotNull(response);
        assertEquals("1", response.getId());
        assertEquals("John", response.getName());
        assertEquals("john@test.com", response.getEmail());
        assertTrue(response.isActive());

        verify(userRepository).save(any(UserModel.class));
    }

    @Test
    void signUp_ShouldThrowException_WhenEmailAlreadyExists() {

        SignUpRequest req = new SignUpRequest();
        req.setName("John");
        req.setEmail("john@test.com");
        req.setPassword("password123");

        when(userRepository.existsByEmailIgnoreCase("john@test.com"))
                .thenReturn(true);

        assertThrows(
                DuplicateEmailException.class,
                () -> authService.signUp(req)
        );

        verify(userRepository, never()).save(any());
    }

    @Test
    void logIn_ShouldReturnToken_WhenCredentialsAreValid() {

        String rawPassword = "password123";

        UserModel user = new UserModel(
                "1",
                "John",
                "john@test.com",
                true,
                "$2a$10$7EqJtq98hPqEX7fNZaFWoOHi4bP7zQzQ1jM6ZP2gN3m5M8JQ3zN9W"
        );

        // Generate a valid BCrypt hash for testing
        org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder encoder =
                new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder();

        user.setPasswordHash(encoder.encode(rawPassword));

        LogInRequest req = new LogInRequest();
        req.setEmail("john@test.com");
        req.setPassword(rawPassword);

        when(userRepository.findByEmailIgnoreCase("john@test.com"))
                .thenReturn(Optional.of(user));

        when(jwtUtil.generateToken("1"))
                .thenReturn("jwt-token");

        LogInResponse response = authService.logIn(req);

        assertNotNull(response);
        assertEquals("Login succesful", response.getMessage());
        assertEquals("john@test.com", response.getEmail());
        assertEquals("jwt-token", response.getToken());

        verify(jwtUtil).generateToken("1");
    }

    @Test
    void logIn_ShouldThrowException_WhenUserNotFound() {

        LogInRequest req = new LogInRequest();
        req.setEmail("john@test.com");
        req.setPassword("password123");

        when(userRepository.findByEmailIgnoreCase("john@test.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                InvalidCredentialsException.class,
                () -> authService.logIn(req)
        );

        verify(jwtUtil, never()).generateToken(any());
    }

    @Test
    void logIn_ShouldThrowException_WhenPasswordIsIncorrect() {

        org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder encoder =
                new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder();

        UserModel user = new UserModel(
                "1",
                "John",
                "john@test.com",
                true,
                encoder.encode("correctPassword")
        );

        LogInRequest req = new LogInRequest();
        req.setEmail("john@test.com");
        req.setPassword("wrongPassword");

        when(userRepository.findByEmailIgnoreCase("john@test.com"))
                .thenReturn(Optional.of(user));

        assertThrows(
                InvalidCredentialsException.class,
                () -> authService.logIn(req)
        );

        verify(jwtUtil, never()).generateToken(any());
    }
}