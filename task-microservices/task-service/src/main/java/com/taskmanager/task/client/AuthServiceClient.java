package com.taskmanager.task.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@FeignClient(name = "auth-service")
public interface AuthServiceClient {
    @GetMapping("/api/auth/internal/user-by-email")
    UserDto getUserByEmail(@RequestParam("email") String email);

    @GetMapping("/api/auth/internal/user/{id}")
    UserDto getUserById(@PathVariable("id") Long id);

    @GetMapping("/api/auth/internal/users-by-role")
    List<UserDto> getUsersByRole(@RequestParam("role") String role);

    record UserDto(Long id, String email, String fullName, String role, boolean active) {}
}
