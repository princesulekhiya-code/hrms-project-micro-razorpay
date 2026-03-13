package com.taskmanager.task.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "user-service")
public interface UserServiceClient {
    @GetMapping("/api/employees/{id}")
    EmployeeDto getEmployee(@PathVariable("id") Long id);

    @GetMapping("/api/employees/by-user/{userId}")
    EmployeeDto getEmployeeByUserId(@PathVariable("userId") Long userId);

    record EmployeeDto(Long id, Long userId, String fullName, String email, String department,
                       String title, String role, Long managerId, boolean active) {}
}
