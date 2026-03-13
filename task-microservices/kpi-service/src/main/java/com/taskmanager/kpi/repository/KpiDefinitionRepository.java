package com.taskmanager.kpi.repository;

import com.taskmanager.kpi.entity.KpiDefinition;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KpiDefinitionRepository extends JpaRepository<KpiDefinition, Long> {
}
