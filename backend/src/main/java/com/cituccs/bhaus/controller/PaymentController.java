package com.cituccs.bhaus.controller;

import com.cituccs.bhaus.dto.Dtos.*;
import com.cituccs.bhaus.security.Access;
import com.cituccs.bhaus.service.PaymentService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    private final PaymentService service;

    public PaymentController(PaymentService service) { this.service = service; }

    @GetMapping
    public List<PaymentDto> list(@RequestAttribute("userId") Long userId, @RequestAttribute("role") String role) {
        return service.list(userId, role);
    }

    // admin creates a bill for a tenant
    @PostMapping
    public Map<String, Boolean> create(@RequestAttribute("role") String role, @RequestBody BillForm form) {
        Access.requireAdmin(role);
        service.create(form);
        return Map.of("ok", true);
    }

    @PatchMapping("/{id}/pay")
    public Map<String, Boolean> pay(@PathVariable Long id, @RequestAttribute("userId") Long userId,
                                    @RequestAttribute("role") String role, @RequestBody PayRequest body) {
        service.pay(id, userId, role, body.method());
        return Map.of("ok", true);
    }
}
