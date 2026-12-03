package com.cituccs.bhaus.repository;

import com.cituccs.bhaus.entity.Payment;
import com.cituccs.bhaus.entity.PaymentReceipt;
import com.cituccs.bhaus.entity.Role;
import com.cituccs.bhaus.entity.User;
import com.cituccs.bhaus.entity.MaintenanceRequest;
import com.cituccs.bhaus.entity.VisitorRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@DataJpaTest
class PaymentReceiptRepositoryTest {
    @Autowired private PaymentRepository payments;
    @Autowired private PaymentReceiptRepository receipts;
    @Autowired private UserRepository users;
    @Autowired private MaintenanceRequestRepository maintenance;
    @Autowired private VisitorRequestRepository visitors;

    @Test
    void storesReceiptImageWithItsPayment() {
        User tenant = new User();
        tenant.username = "receipt-tenant";
        tenant.passwordHash = "hash";
        tenant.fullName = "Receipt Tenant";
        tenant.role = Role.TENANT;
        users.saveAndFlush(tenant);

        Payment payment = new Payment();
        payment.tenant = tenant;
        payment.description = "Rent";
        payment.amount = new BigDecimal("100.00");
        payments.saveAndFlush(payment);

        PaymentReceipt receipt = new PaymentReceipt();
        receipt.payment = payment;
        receipt.image = new byte[]{1, 2, 3, 4};
        receipts.saveAndFlush(receipt);

        PaymentReceipt stored = receipts.findById(payment.id).orElseThrow();
        assertNotNull(stored.paymentId);
        assertArrayEquals(new byte[]{1, 2, 3, 4}, stored.image);

        receipts.deleteByPayment_Tenant_Id(tenant.id);
        assertFalse(receipts.existsById(payment.id));
    }

    @Test
    void deletingTenantCascadesThroughRequestsPaymentsAndReceipts() {
        User tenant = new User();
        tenant.username = "cascade-tenant";
        tenant.passwordHash = "hash";
        tenant.fullName = "Cascade Tenant";
        tenant.role = Role.TENANT;
        users.saveAndFlush(tenant);

        Payment payment = new Payment();
        payment.tenant = tenant;
        payment.description = "Rent";
        payment.amount = new BigDecimal("100.00");
        payments.saveAndFlush(payment);

        PaymentReceipt receipt = new PaymentReceipt();
        receipt.payment = payment;
        receipt.image = new byte[]{5, 6, 7};
        receipts.saveAndFlush(receipt);

        MaintenanceRequest maintenanceRequest = new MaintenanceRequest();
        maintenanceRequest.tenant = tenant;
        maintenanceRequest.title = "Repair";
        maintenance.saveAndFlush(maintenanceRequest);

        VisitorRequest visitorRequest = new VisitorRequest();
        visitorRequest.tenant = tenant;
        visitorRequest.visitorName = "Guest";
        visitorRequest.purpose = "Visit";
        visitors.saveAndFlush(visitorRequest);

        users.delete(tenant);
        users.flush();

        assertFalse(payments.existsById(payment.id));
        assertFalse(receipts.existsById(payment.id));
        assertFalse(maintenance.existsById(maintenanceRequest.id));
        assertFalse(visitors.existsById(visitorRequest.id));
    }
}
