package com.cituccs.bhaus.service;

import com.cituccs.bhaus.entity.Role;
import com.cituccs.bhaus.entity.User;
import com.cituccs.bhaus.repository.MaintenanceRequestRepository;
import com.cituccs.bhaus.repository.PaymentReceiptRepository;
import com.cituccs.bhaus.repository.PaymentRepository;
import com.cituccs.bhaus.repository.UserRepository;
import com.cituccs.bhaus.repository.VisitorRequestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TenantServiceTest {
    @Mock private UserRepository users;
    @Mock private MaintenanceRequestRepository maintenance;
    @Mock private VisitorRequestRepository visitors;
    @Mock private PaymentRepository payments;
    @Mock private PaymentReceiptRepository receipts;
    private TenantService service;

    @BeforeEach
    void setUp() {
        service = new TenantService(users, maintenance, visitors, payments, receipts);
    }

    @Test
    void deletesTenantAndAllLinkedRecordsInForeignKeyOrder() {
        User tenant = new User();
        tenant.id = 2L;
        tenant.role = Role.TENANT;
        when(users.findById(2L)).thenReturn(Optional.of(tenant));

        service.delete(2L);

        InOrder deletionOrder = inOrder(maintenance, visitors, receipts, payments, users);
        deletionOrder.verify(maintenance).deleteByTenantId(2L);
        deletionOrder.verify(visitors).deleteByTenantId(2L);
        deletionOrder.verify(receipts).deleteByPayment_Tenant_Id(2L);
        deletionOrder.verify(payments).deleteByTenantId(2L);
        deletionOrder.verify(users).delete(tenant);
        verify(payments, never()).existsByTenantIdAndStatus(2L, "Unpaid");
    }
}
