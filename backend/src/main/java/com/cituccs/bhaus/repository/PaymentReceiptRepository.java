package com.cituccs.bhaus.repository;

import com.cituccs.bhaus.entity.PaymentReceipt;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentReceiptRepository extends JpaRepository<PaymentReceipt, Long> {
    void deleteByPayment_Tenant_Id(Long tenantId);
}
