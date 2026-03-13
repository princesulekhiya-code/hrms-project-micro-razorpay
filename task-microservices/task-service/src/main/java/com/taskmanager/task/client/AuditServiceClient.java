package com.taskmanager.task.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "audit-service")
public interface AuditServiceClient {
    @PostMapping("/api/audit-logs")
    void logAudit(@RequestBody AuditLogRequest request);

    record AuditLogRequest(Long userId, String action, String entity, Long entityId, String details) {}
}
