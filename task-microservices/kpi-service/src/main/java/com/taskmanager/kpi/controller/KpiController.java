package com.taskmanager.kpi.controller;

import com.taskmanager.kpi.entity.*;
import com.taskmanager.kpi.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/kpi")
@RequiredArgsConstructor
public class KpiController {
    private final KpiDefinitionRepository definitionRepo;
    private final KpiResultRepository resultRepo;

    @GetMapping("/definitions")
    public List<KpiDefinition> allDefinitions() { return definitionRepo.findAll(); }

    @PostMapping("/definitions")
    @ResponseStatus(HttpStatus.CREATED)
    public KpiDefinition createDefinition(@RequestBody KpiDefinition def) { return definitionRepo.save(def); }

    @GetMapping("/results/user/{userId}")
    public List<KpiResult> resultsByUser(@PathVariable Long userId) { return resultRepo.findByUserId(userId); }

    @PostMapping("/results")
    @ResponseStatus(HttpStatus.CREATED)
    public KpiResult createResult(@RequestBody KpiResult result) { return resultRepo.save(result); }
}
