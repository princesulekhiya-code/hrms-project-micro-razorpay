package com.taskmanager.audit.controller;

import com.taskmanager.audit.entity.AuditLog;
import com.taskmanager.audit.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/audit-logs")
@RequiredArgsConstructor
public class AuditLogController {
    private final AuditLogRepository auditLogRepository;

    @GetMapping("/user/{userId}")
    public List<AuditLog> getByUser(@PathVariable Long userId) {
        return auditLogRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AuditLog create(@RequestBody AuditLog auditLog) {
        return auditLogRepository.save(auditLog);
    }
}
