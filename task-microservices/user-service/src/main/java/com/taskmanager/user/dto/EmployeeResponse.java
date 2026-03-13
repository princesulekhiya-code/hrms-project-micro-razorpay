package com.taskmanager.user.dto;

import lombok.*;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class EmployeeResponse {
    private Long id;
    private Long userId;
    private String fullName;
    private String email;
    private String department;
    private String title;
    private String role;
    private Long managerId;
    private boolean active;
}
