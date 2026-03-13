package com.taskmanager.user.service;

import com.taskmanager.user.client.AuthServiceClient;
import com.taskmanager.user.dto.*;
import com.taskmanager.user.entity.EmployeeProfile;
import com.taskmanager.user.repository.EmployeeProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeProfileRepository employeeRepository;
    private final AuthServiceClient authServiceClient;

    @Transactional
    public EmployeeResponse create(CreateEmployeeRequest request) {
        // Create user account in auth-service via Feign
        var userDto = authServiceClient.createUser(
            new AuthServiceClient.CreateUserRequest(
                request.getEmail(), request.getPassword(),
                request.getFullName(), request.getRole()
            )
        );

        // Validate manager if provided
        if (request.getManagerId() != null && !employeeRepository.existsById(request.getManagerId())) {
            throw new IllegalArgumentException("Manager not found");
        }

        EmployeeProfile profile = EmployeeProfile.builder()
                .userId(userDto.id())
                .fullName(request.getFullName())
                .department(request.getDepartment())
                .title(request.getTitle())
                .managerId(request.getManagerId())
                .build();

        EmployeeProfile saved = employeeRepository.save(profile);
        return toResponse(saved, userDto.email(), userDto.role(), userDto.active());
    }

    public EmployeeResponse get(Long id) {
        EmployeeProfile profile = employeeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found"));
        var user = authServiceClient.getUserById(profile.getUserId());
        return toResponse(profile, user.email(), user.role(), user.active());
    }

    public EmployeeResponse getByUserId(Long userId) {
        EmployeeProfile profile = employeeRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Employee profile not found"));
        var user = authServiceClient.getUserById(userId);
        return toResponse(profile, user.email(), user.role(), user.active());
    }

    public List<EmployeeResponse> list() {
        return employeeRepository.findAll().stream().map(p -> {
            try {
                var user = authServiceClient.getUserById(p.getUserId());
                return toResponse(p, user.email(), user.role(), user.active());
            } catch (Exception e) {
                return toResponse(p, "unknown", "EMPLOYEE", false);
            }
        }).toList();
    }

    @Transactional
    public void delete(Long id) {
        EmployeeProfile profile = employeeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found"));
        authServiceClient.deleteUser(profile.getUserId());
        employeeRepository.deleteById(id);
    }

    private EmployeeResponse toResponse(EmployeeProfile p, String email, String role, boolean active) {
        return EmployeeResponse.builder()
                .id(p.getId())
                .userId(p.getUserId())
                .fullName(p.getFullName())
                .email(email)
                .department(p.getDepartment())
                .title(p.getTitle())
                .role(role)
                .managerId(p.getManagerId())
                .active(active)
                .build();
    }
}
