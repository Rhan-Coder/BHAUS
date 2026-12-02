package com.cituccs.bhaus.repository;

import com.cituccs.bhaus.entity.VisitorRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface VisitorRequestRepository extends JpaRepository<VisitorRequest, Long> {
    List<VisitorRequest> findAllByOrderByCreatedAtDesc();
    List<VisitorRequest> findByTenantIdOrderByCreatedAtDesc(Long tenantId);
    void deleteByTenantId(Long tenantId);
}
