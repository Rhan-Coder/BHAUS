package com.cituccs.bhaus.controller;

import com.cituccs.bhaus.dto.Dtos.*;
import com.cituccs.bhaus.security.Access;
import com.cituccs.bhaus.service.MaintenanceService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/maintenance")
public class MaintenanceController {
    private final MaintenanceService service;

    public MaintenanceController(MaintenanceService service) { this.service = service; }

    @GetMapping
    public List<MaintenanceDto> list(@RequestAttribute("userId") Long userId, @RequestAttribute("role") String role) {
        return service.list(userId, role);
    }

    @PostMapping
    public Map<String, Boolean> create(@RequestAttribute("userId") Long userId,
                                       @RequestAttribute("role") String role, @RequestBody MaintenanceForm form) {
        Access.requireTenant(role);
        service.create(userId, form);
        return Map.of("ok", true);
    }

    @PatchMapping("/{id}/status")
    public Map<String, Boolean> status(@PathVariable Long id, @RequestAttribute("userId") Long userId,
                                       @RequestAttribute("role") String role, @RequestBody StatusChange body) {
        service.updateStatus(id, userId, role, body);
        return Map.of("ok", true);
    }
}
