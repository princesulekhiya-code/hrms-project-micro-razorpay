package com.taskmanager.user.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class CreateEmployeeRequest {
    @NotBlank @Email
    private String email;
    @NotBlank @Size(min = 4, max = 100)
    private String password;
    @NotBlank
    private String fullName;
    private String role;
    private String department;
    private String title;
    private Long managerId;
}
