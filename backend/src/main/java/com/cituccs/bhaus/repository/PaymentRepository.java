package com.cituccs.bhaus.repository;

import com.cituccs.bhaus.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findAllByOrderByDueDateDesc();
    List<Payment> findByTenantIdOrderByDueDateDesc(Long tenantId);
    void deleteByTenantId(Long tenantId);
    boolean existsByTenantIdAndStatus(Long tenantId, String status);
}
