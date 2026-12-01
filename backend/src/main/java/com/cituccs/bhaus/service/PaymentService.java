package com.cituccs.bhaus.service;

import com.cituccs.bhaus.dto.Dtos.*;
import com.cituccs.bhaus.entity.*;
import com.cituccs.bhaus.exception.ApiException;
import com.cituccs.bhaus.repository.*;
import com.cituccs.bhaus.security.Access;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PaymentService {
    private final PaymentRepository repo;
    private final UserRepository users;

    public PaymentService(PaymentRepository repo, UserRepository users) {
        this.repo = repo;
        this.users = users;
    }

    public List<PaymentDto> list(Long userId, String role) {
        List<Payment> rows = Access.isAdmin(role)
                ? repo.findAllByOrderByDueDateDesc()
                : repo.findByTenantIdOrderByDueDateDesc(userId);
        return rows.stream().map(PaymentDto::from).toList();
    }

    public void create(BillForm f) {
        if (f.tenantId() == null || Access.blank(f.description()) || f.amount() == null || f.dueDate() == null)
            throw ApiException.bad("Tenant, description, amount and due date are required");
        if (f.amount().compareTo(BigDecimal.ZERO) <= 0) throw ApiException.bad("Amount must be more than 0");
        User t = users.findById(f.tenantId()).filter(u -> u.role == Role.TENANT)
                .orElseThrow(() -> ApiException.bad("Tenant not found"));
        Payment p = new Payment();
        p.tenant = t;
        p.description = f.description().trim();
        p.amount = f.amount();
        p.dueDate = f.dueDate();
        repo.save(p);
    }

    public void pay(Long id, Long userId, String role, String method) {
        if (!"Cash".equals(method) && !"GCash".equals(method)) throw ApiException.bad("Choose Cash or GCash");
        Payment p = repo.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Not found"));
        if (!Access.isAdmin(role) && !p.tenant.id.equals(userId))
            throw new ApiException(HttpStatus.FORBIDDEN, "Not allowed");
        if ("Paid".equals(p.status)) throw ApiException.bad("Already paid");
        p.status = "Paid";
        p.method = method;
        p.paidAt = LocalDateTime.now();
        repo.save(p);
    }
}
