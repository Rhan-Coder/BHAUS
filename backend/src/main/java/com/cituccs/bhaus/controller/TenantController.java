package com.cituccs.bhaus.controller;

import com.cituccs.bhaus.dto.Dtos.UserDto;
import com.cituccs.bhaus.security.Access;
import com.cituccs.bhaus.service.AuthService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tenants")
public class TenantController {
    private final AuthService service;

    public TenantController(AuthService service) { this.service = service; }

    @GetMapping
    public List<UserDto> list(@RequestAttribute("role") String role) {
        Access.requireAdmin(role);
        return service.tenants();
    }
}
