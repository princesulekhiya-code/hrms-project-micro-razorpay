package com.taskmanager.auth.controller;

import com.taskmanager.auth.dto.*;
import com.taskmanager.auth.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    // Internal API: called by other services via Feign
    @PostMapping("/internal/create-user")
    @ResponseStatus(HttpStatus.CREATED)
    public UserDto createUserInternal(@Valid @RequestBody CreateUserRequest request) {
        return authService.createUserInternal(request);
    }

    @GetMapping("/internal/user/{id}")
    public UserDto getUserById(@PathVariable Long id) {
        return authService.getUserById(id);
    }

    @GetMapping("/internal/user-by-email")
    public UserDto getUserByEmail(@RequestParam String email) {
        return authService.getUserByEmail(email);
    }

    @GetMapping("/internal/users-by-role")
    public java.util.List<UserDto> getUsersByRole(@RequestParam String role) {
        return authService.getUsersByRole(role);
    }

    @DeleteMapping("/internal/user/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(@PathVariable Long id) {
        authService.deleteUser(id);
    }

    @GetMapping("/validate")
    public java.util.Map<String, String> validateToken(@RequestHeader("Authorization") String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new IllegalArgumentException("Invalid token");
        }
        return java.util.Map.of("status", "valid");
    }
}
