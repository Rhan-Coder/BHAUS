package com.cituccs.bhaus.service;

import com.cituccs.bhaus.entity.Role;
import com.cituccs.bhaus.entity.User;
import com.cituccs.bhaus.exception.ApiException;
import com.cituccs.bhaus.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TenantService {
    private final UserRepository users;
    private final MaintenanceRequestRepository maintenance;
    private final VisitorRequestRepository visitors;
    private final PaymentRepository payments;

    public TenantService(UserRepository users, MaintenanceRequestRepository maintenance,
                         VisitorRequestRepository visitors, PaymentRepository payments) {
        this.users = users;
        this.maintenance = maintenance;
        this.visitors = visitors;
        this.payments = payments;
    }

    // end of contract: remove the tenant so the slot in the room is free again
    @Transactional
    public void delete(Long id) {
        User t = users.findById(id).filter(u -> u.role == Role.TENANT)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Tenant not found"));
        if (payments.existsByTenantIdAndStatus(id, "Unpaid"))
            throw ApiException.bad(t.fullName + " still has unpaid bills. Mark them paid first");
        maintenance.deleteByTenantId(id);
        visitors.deleteByTenantId(id);
        payments.deleteByTenantId(id);
        users.delete(t);
    }
}
