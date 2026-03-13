package com.taskmanager.kpi.repository;

import com.taskmanager.kpi.entity.KpiResult;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface KpiResultRepository extends JpaRepository<KpiResult, Long> {
    List<KpiResult> findByUserId(Long userId);
}
