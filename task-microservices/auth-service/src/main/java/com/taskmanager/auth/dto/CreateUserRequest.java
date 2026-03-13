package com.taskmanager.auth.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class CreateUserRequest {
    @NotBlank @Email
    private String email;

    @NotBlank @Size(min = 4, max = 100)
    private String password;

    @NotBlank
    private String fullName;

    private String role;
}
