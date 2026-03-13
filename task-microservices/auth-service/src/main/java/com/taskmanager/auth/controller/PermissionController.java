package com.taskmanager.auth.controller;

import com.taskmanager.auth.entity.Permission;
import com.taskmanager.auth.repository.PermissionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/permissions")
@RequiredArgsConstructor
public class PermissionController {

    private final PermissionRepository permissionRepository;

    @GetMapping
    public List<Permission> getAll() { return permissionRepository.findAll(); }

    @PostMapping
    public Permission create(@RequestBody Permission permission) { return permissionRepository.save(permission); }
}
