package com.cituccs.bhaus.controller;

import com.cituccs.bhaus.dto.Dtos.UserDto;
import com.cituccs.bhaus.security.Access;
import com.cituccs.bhaus.service.AuthService;
import com.cituccs.bhaus.service.TenantService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tenants")
public class TenantController {
    private final AuthService service;
    private final TenantService tenantService;

    public TenantController(AuthService service, TenantService tenantService) {
        this.service = service;
        this.tenantService = tenantService;
    }

    @GetMapping
    public List<UserDto> list(@RequestAttribute("role") String role) {
        Access.requireAdmin(role);
        return service.tenants();
    }

    @DeleteMapping("/{id}")
    public Map<String, Boolean> delete(@PathVariable Long id, @RequestAttribute("role") String role) {
        Access.requireAdmin(role);
        tenantService.delete(id);
        return Map.of("ok", true);
    }
}
