package com.taskmanager.user.controller;

import com.taskmanager.user.client.AuthServiceClient;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final AuthServiceClient authServiceClient;

    @GetMapping("/me")
    public AuthServiceClient.UserDto getCurrentUser(@RequestHeader("X-User-Email") String email) {
        return authServiceClient.getUserByEmail(email);
    }

    @GetMapping("/{id}")
    public AuthServiceClient.UserDto getUser(@PathVariable Long id) {
        return authServiceClient.getUserById(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(@PathVariable Long id) {
        authServiceClient.deleteUser(id);
    }
}
