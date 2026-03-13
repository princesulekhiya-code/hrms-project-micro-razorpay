package com.taskmanager.auth.controller;

import com.taskmanager.auth.entity.Role;
import com.taskmanager.auth.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
public class RoleController {

    private final RoleRepository roleRepository;

    @GetMapping
    public List<Role> getAll() { return roleRepository.findAll(); }

    @PostMapping
    public Role create(@RequestBody Role role) { return roleRepository.save(role); }
}
