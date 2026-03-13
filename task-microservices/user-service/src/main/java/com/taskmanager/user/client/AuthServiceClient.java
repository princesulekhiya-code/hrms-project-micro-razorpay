package com.taskmanager.user.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "auth-service")
public interface AuthServiceClient {

    @PostMapping("/api/auth/internal/create-user")
    UserDto createUser(@RequestBody CreateUserRequest request);

    @GetMapping("/api/auth/internal/user/{id}")
    UserDto getUserById(@PathVariable("id") Long id);

    @GetMapping("/api/auth/internal/user-by-email")
    UserDto getUserByEmail(@RequestParam("email") String email);

    @DeleteMapping("/api/auth/internal/user/{id}")
    void deleteUser(@PathVariable("id") Long id);

    // DTOs inline for Feign
    record UserDto(Long id, String email, String fullName, String role, boolean active) {}
    record CreateUserRequest(String email, String password, String fullName, String role) {}
}
